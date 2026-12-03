# WVRCLIENT GILLA Control Center V2 (Quest)

This is an updated standalone Android/Quest prototype.

## What's new
- Checks whether the GILLA Android package `com.playgilla.gilla` is installed.
- Provides a Connect button that launches GILLA when detected.
- Refreshes detection when the app resumes.
- Includes a demo menu toggle and handles Android `KEYCODE_BUTTON_Y` while this app is focused.

## Important technical limitation
This is **not an in-game GILLA mod**. Android apps cannot simply attach to another app's private process or receive its controller input while another app is in the foreground. The Y-button handler only works while this app itself has focus. A real in-game menu that appears inside GILLA when the left controller's Y button is pressed requires an authorized GILLA plugin/mod API or integration into an authorized developer build/source project.

The Connect button detects and launches GILLA; it does not establish an in-process mod connection or inject code.

## Build with GitHub Actions
1. Upload/replace the project files in your repository, preserving the `.github/workflows/build-apk.yml` workflow.
2. Commit to `main`.
3. Open Actions > Build GILLA Menu APK.
4. Run workflow (or wait for the push build).
5. Download the `GILLA-Menu-debug-APK` artifact and extract `app-debug.apk`.

Package: `com.wvrclient.gillamenu`
GILLA package checked: `com.playgilla.gilla`
