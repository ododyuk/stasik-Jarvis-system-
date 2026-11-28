package com.ododyuk.gskeyboard;

import android.inputmethodservice.InputMethodService;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class GsInputMethodService extends InputMethodService {
    private final StringBuilder burst = new StringBuilder();
    private final HandlerHolder handlerHolder = new HandlerHolder();
    // Safe default: never rewrite ordinary @ characters until the user enables correction.
    private boolean correctionEnabled = false;
    private TextView status;

    private static class HandlerHolder {
        final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        Runnable flush;
    }

    @Override public View onCreateInputView() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(8,8,8,8);

        status = new TextView(this);
        status.setText("GS Keyboard active — scan into the focused field");
        panel.addView(status);

        Button toggle = new Button(this);
        toggle.setText("Correction: OFF (tap to enable)");
        toggle.setOnClickListener(v -> {
            correctionEnabled = !correctionEnabled;
            toggle.setText(correctionEnabled ? "Correction: ON (tap to disable)" : "Correction: OFF (tap to enable)");
        });
        panel.addView(toggle);

        Button flush = new Button(this);
        flush.setText("Send buffered text");
        flush.setOnClickListener(v -> flushBurst());
        panel.addView(flush);

        Button back = new Button(this);
        back.setText("Hide keyboard");
        back.setOnClickListener(v -> requestHideSelf(0));
        panel.addView(back);
        return panel;
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() > 0) return true;
        if (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_TAB) {
            flushBurst();
            return true;
        }
        int unicode = event.getUnicodeChar();
        if (unicode == 0) return super.onKeyDown(keyCode, event);
        char ch = (char) unicode;
        if (Character.isISOControl(ch)) return true;

        burst.append(ch);
        scheduleFlush();
        if (status != null) status.setText("Buffered " + burst.length() + " characters");
        return true;
    }

    @Override public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_TAB) return true;
        return true;
    }

    private void scheduleFlush() {
        if (handlerHolder.flush != null) handlerHolder.handler.removeCallbacks(handlerHolder.flush);
        handlerHolder.flush = this::flushBurst;
        handlerHolder.handler.postDelayed(handlerHolder.flush, 180);
    }

    private void flushBurst() {
        if (handlerHolder.flush != null) handlerHolder.handler.removeCallbacks(handlerHolder.flush);
        if (burst.length() == 0) return;
        String value = burst.toString();
        burst.setLength(0);
        if (correctionEnabled) value = value.replace('@', '\u001D');
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.commitText(value, 1);
            if (status != null) status.setText("Sent " + value.length() + " characters");
        } else if (status != null) {
            status.setText("No active input field — scan was not sent");
        }
    }

    @Override public void onFinishInput() {
        flushBurst();
        super.onFinishInput();
    }
}
