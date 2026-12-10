# Selective Call Forwarder — Android 9 starter

Native Kotlin + Jetpack Compose starter targeting Android 9 (API 28) and newer.

## Implemented
- Save a forwarding destination locally.
- Maintain an exception/allowlist of phone numbers.
- Register an Android `CallScreeningService` scaffold.
- The screening service currently allows every call. It does not block or pretend to forward calls.

## Critical carrier limitation
Android's public `CallScreeningService` API can allow or disallow an incoming call; it cannot redirect an individual cellular call to an arbitrary phone number. Standard GSM unconditional forwarding (`**21*number#`) is network-side and forwards all calls, including exception contacts.

The desired behavior requires Ethio Telecom to support carrier-side selective/per-caller forwarding, or a carrier/enterprise routing product. This project intentionally does not automatically send USSD codes or reject non-whitelisted calls.

## Android 9 setup
1. Open the project in Android Studio and sync Gradle.
2. Install on the Galaxy S9.
3. Grant Contacts permission if/when contact-picker functionality is added.
4. If Android offers a caller-ID/call-screening app setting, select this app to enable the screening service. The exact settings label can vary by Samsung firmware.
5. Confirm that normal incoming calls still ring.

## Build an APK
A GitHub Actions workflow builds a debug APK on every push to `main`. Open the repository's **Actions** tab, select the latest successful workflow run, and download the `selective-forwarder-debug-apk` artifact.

## Next milestone
Ask Ethio Telecom whether selective forwarding by caller number is provisioned on your line. Request official instructions/API or a test SIM/line. Only after carrier support is confirmed should a carrier adapter be implemented and tested with controlled numbers.
