# GS Keyboard (Android 11 prototype)

Experimental Android IME for testing whether M3 SL20/Xcheng E5 Key Emulation events can be buffered and re-committed as text with GS (U+001D).

## Important limitations

- This is a diagnostic prototype, not a confirmed Wildberries-compatible fix.
- Android IMEs do not necessarily receive every hardware scanner key event. The test on the actual SL20 determines whether this approach works.
- Replacing every `@` with GS can corrupt legitimate at-signs. The prototype therefore has a visible ON/OFF toggle and is intended only for controlled barcode tests.
- The IME buffers a burst of printable key events and commits it after a short idle gap. It maps `@` to U+001D when enabled.
- It does not request network, storage, accessibility, or other privileged permissions.

## Build

GitHub Actions builds a debug APK with Android Gradle Plugin. Download the `gs-keyboard-debug-apk` artifact from the workflow run.

## Test on M3 SL20

1. Install the APK.
2. Open GS Keyboard and use **Enable GS Keyboard** in Android input-method settings.
3. Select GS Keyboard as the current keyboard.
4. In GS Keyboard's test field, scan the sample Data Matrix.
5. Tap **Show code points**. Both GS separators should appear as `U+001D` in the output.
6. If the test field receives no scan or the code points remain `U+0040`, the SL20 routes the scanner events outside the IME and this approach is not viable as an IME-only workaround.
7. Do not use the correction in Wildberries until the diagnostic test passes.

To return to the original keyboard, use Android Settings → Languages & input → Virtual keyboard / On-screen keyboard and select the previous keyboard.
