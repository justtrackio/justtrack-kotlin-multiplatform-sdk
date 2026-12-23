#!/usr/bin/env bash
# Builds the static libraries that the cinterop klib embeds for each iOS target: JustTrackSDK from the
# iOS SDK's release tag, with the user ID salt, and the JustTrackKmpShim facade over it.
# The salt comes from JUSTTRACK_USER_ID_SALT in the environment or in the repo's local.properties.
# Usage: build-libraries.sh <iOS SDK version> <Xcode version> <output dir> <work dir> <is publishing: true|false>
set -euo pipefail

SDK_VERSION="$1"
XCODE_VERSION="$2"
OUT="$3"
WORK="$4"
IS_PUBLISHING="$5"
HERE="$(cd "$(dirname "$0")" && pwd)"
LOCAL_PROPERTIES="${HERE}/../../local.properties"
IOS_SDK_GIT_URL="https://gitlab.justtrack.io/justtrack/SDK/justtrack-ios-sdk.git"
# The minimum iOS version of the iOS SDK and of Kotlin/Native.
MIN_IOS="12.0"
# Kotlin/Native links dynamic frameworks and test binaries without the toolchain's Swift library path, so it can't
# find Swift's runtime compatibility libraries (https://youtrack.jetbrains.com/issue/KT-69793). The Swift runtime only
# reads the fixes in swiftCompatibility50, 51 and 56 from the app's executable, which links them for the app's own
# Swift code. The other ones only add functions for older iOS versions, and our libraries don't call them.
# Remove the flags when KT-69793 is fixed or MIN_IOS is 17.0 or higher: from there swiftc autolinks none of them.
NO_COMPATIBILITY_AUTOLINKING=(
	-disable-autolinking-runtime-compatibility
	-disable-autolinking-runtime-compatibility-concurrency
	-disable-autolinking-runtime-compatibility-dynamic-replacements
)

fail() {
	printf 'error: %s\n' "$*" >&2
	exit 1
}

read_salt() {
	if [[ -n "${JUSTTRACK_USER_ID_SALT:-}" ]]; then
		printf '%s' "${JUSTTRACK_USER_ID_SALT}"
	elif [[ -f "${LOCAL_PROPERTIES}" ]]; then
		grep '^JUSTTRACK_USER_ID_SALT=' "${LOCAL_PROPERTIES}" | cut -d'=' -f2- | tr -d '\r' || true
	fi
}

# The salt is right if it gives the user ID that the iOS SDK's testComputeUserId expects
# (computeUserId in DTO/DTOAttribution.swift): the SHA-256 of "<salt>-<bundle ID>-<unique ID>",
# folded to 16 bytes by XOR-ing byte pairs, as a version 4 UUID.
is_salt_right() {
	local hash folded="" i version variant
	hash="$(printf '%s-io.justtrack.app-c3c4b7c7-0668-4662-9023-6a53e99efdde' "$1" | shasum -a 256 | cut -c1-64)"
	for ((i = 0; i < 64; i += 4)); do
		folded+="$(printf '%02x' $((16#${hash:i:2} ^ 16#${hash:i+2:2})))"
	done
	version="$(printf '%02x' $(((16#${folded:12:2} & 0x0F) | 0x40)))"
	variant="$(printf '%02x' $(((16#${folded:16:2} & 0x3F) | 0x80)))"
	folded="${folded:0:12}${version}${folded:14:2}${variant}${folded:18}"
	[[ "${folded:0:8}-${folded:8:4}-${folded:12:4}-${folded:16:4}-${folded:20}" == "73fbcde5-7e03-4135-986c-14f41c8774a4" ]]
}

[[ "$(xcodebuild -version | head -1)" == "Xcode ${XCODE_VERSION}" ]] ||
	fail "The iOS libraries must be built with Xcode ${XCODE_VERSION}: apps can't link libraries from a newer Xcode. Select it with DEVELOPER_DIR or xcode-select."
command -v xcodegen >/dev/null || fail "xcodegen is missing: brew install xcodegen"

SALT="$(read_salt)"
[[ -n "${SALT}" ]] || fail "JUSTTRACK_USER_ID_SALT is missing: set it in local.properties or the environment."
is_salt_right "${SALT}" || fail "JUSTTRACK_USER_ID_SALT is wrong: it doesn't give the iOS SDK's known user ID."

SRC="${WORK}/justtrack-ios-sdk"
rm -rf "${WORK}" "${OUT}"
git -c advice.detachedHead=false clone --quiet --depth 1 --branch "v${SDK_VERSION}" "${IOS_SDK_GIT_URL}" "${SRC}"
printf 'enum LocalCredentials {\n\tstatic let userIdSalt = "%s"\n}\n' "${SALT}" \
	>"${SRC}/JustTrackSDK/JustTrackSDK/LocalCredentials.generated.swift"
# The SwiftLint and swift-format build phases only lint the SDK, and SwiftLint may not be installed.
cat >"${SRC}/JustTrackSDK/kmp-project.yml" <<'EOF'
include: [project.yml]
targets:
  JustTrackSDK:
    postCompileScripts:REPLACE: []
EOF
(cd "${SRC}/JustTrackSDK" && xcodegen generate --quiet --spec kmp-project.yml)

for SDK in iphoneos iphonesimulator; do
	printf 'Building JustTrackSDK %s and JustTrackKmpShim for %s\n' "${SDK_VERSION}" "${SDK}"
	# The single-object prelink puts the whole SDK into one object file. Linking the shim pulls it in with
	# the ATT and SKAN swizzling categories, which no symbol references: without the prelink, the linker
	# drops them unless the app links with -ObjC.
	xcodebuild build -quiet \
		-project "${SRC}/JustTrackSDK/JustTrackSDK.xcodeproj" -target JustTrackSDK \
		-configuration Release -sdk "${SDK}" ARCHS=arm64 \
		SYMROOT="${WORK}/products" OBJROOT="${WORK}/objects" \
		MACH_O_TYPE=staticlib GENERATE_MASTER_OBJECT_FILE=YES CODE_SIGNING_ALLOWED=NO \
		OTHER_SWIFT_FLAGS="${NO_COMPATIBILITY_AUTOLINKING[*]}"

	TRIPLE="arm64-apple-ios${MIN_IOS}"
	[[ "${SDK}" == iphonesimulator ]] && TRIPLE="${TRIPLE}-simulator"
	PRODUCTS="${WORK}/products/Release-${SDK}"
	mkdir -p "${OUT}/${SDK}/include"
	xcrun --sdk "${SDK}" swiftc \
		-target "${TRIPLE}" -sdk "$(xcrun --sdk "${SDK}" --show-sdk-path)" \
		-module-name JustTrackKmpShim -parse-as-library -swift-version 5 -O -whole-module-optimization \
		"${NO_COMPATIBILITY_AUTOLINKING[@]}" \
		-F "${PRODUCTS}" -Xfrontend -disable-autolink-framework -Xfrontend JustTrackSDK \
		-emit-objc-header -emit-objc-header-path "${OUT}/${SDK}/include/JustTrackKmpShim-Swift.h" \
		-emit-object -o "${WORK}/JustTrackKmpShim-${SDK}.o" \
		"${HERE}"/JustTrackKmpShim/*.swift
	xcrun --sdk "${SDK}" libtool -static -o "${OUT}/${SDK}/libJustTrackKmpShim.a" "${WORK}/JustTrackKmpShim-${SDK}.o"
	cp "${PRODUCTS}/JustTrackSDK.framework/JustTrackSDK" "${OUT}/${SDK}/libJustTrackSDK.a"
	if [[ "${IS_PUBLISHING}" == true ]]; then
		# The library has no debug info, only the paths of its object files on this Mac. Without stripping them,
		# apps get a dsymutil warning for each one.
		xcrun strip -S "${OUT}/${SDK}/libJustTrackSDK.a"
	fi
done
