package com.ododyuk.gskeyboard;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private EditText input;
    private TextView report;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad,pad,pad,pad);

        TextView title = new TextView(this);
        title.setText("GS Keyboard — diagnostic test");
        title.setTextSize(20);
        root.addView(title);

        TextView info = new TextView(this);
        info.setText("1) Enable GS Keyboard in Android settings.\n2) Select it as current keyboard.\n3) Scan the sample code into this field.\n4) Check whether @ became U+001D.");
        root.addView(info);

        Button settings = new Button(this);
        settings.setText("Enable / manage keyboards");
        settings.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        root.addView(settings);

        Button picker = new Button(this);
        picker.setText("Choose current keyboard");
        picker.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        root.addView(picker);

        input = new EditText(this);
        input.setSingleLine(false);
        input.setMinLines(4);
        input.setHint("Tap here, then scan");
        root.addView(input);

        Button inspect = new Button(this);
        inspect.setText("Show code points");
        inspect.setOnClickListener(v -> inspect());
        root.addView(inspect);

        Button clear = new Button(this);
        clear.setText("Clear");
        clear.setOnClickListener(v -> { input.setText(""); report.setText(""); });
        root.addView(clear);

        report = new TextView(this);
        report.setTextIsSelectable(true);
        root.addView(report);
        setContentView(root);
    }

    private void inspect() {
        String s = input.getText().toString();
        StringBuilder b = new StringBuilder("Length: ").append(s.length()).append("\n");
        for (int i=0; i<s.length(); i++) {
            char c=s.charAt(i);
            b.append(i).append(": U+").append(String.format("%04X",(int)c));
            if (c >= 32 && c != 127) b.append("  '").append(c).append("'");
            b.append("\n");
        }
        report.setText(b.toString());
    }
}
