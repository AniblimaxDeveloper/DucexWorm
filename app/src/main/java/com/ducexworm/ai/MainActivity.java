package com.ducexworm.ai;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TextView responseView;
    private EditText inputField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 96, 48, 48);
        root.setBackgroundColor(Color.parseColor("#0D0D0D")); 

        TextView title = new TextView(this);
        title.setText("DucexWorm AI");
        title.setTextColor(Color.parseColor("#E50914")); 
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        inputField = new EditText(this);
        inputField.setHint("Tanyakan apa saja...");
        inputField.setHintTextColor(Color.GRAY);
        inputField.setTextColor(Color.WHITE);
        inputField.setPadding(32, 24, 32, 24);
        
        GradientDrawable glassBg = new GradientDrawable();
        glassBg.setColor(Color.parseColor("#1A1A1A"));
        glassBg.setCornerRadius(40f);
        glassBg.setStroke(2, Color.parseColor("#33FFFFFF"));
        inputField.setBackground(glassBg);
        
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 48, 0, 24);
        root.addView(inputField, lp);

        Button sendBtn = new Button(this);
        sendBtn.setText("Kirim ke AI");
        sendBtn.setTextColor(Color.WHITE);
        sendBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#E50914")));
        sendBtn.setOnClickListener(v -> processAI(inputField.getText().toString()));
        root.addView(sendBtn);

        responseView = new TextView(this);
        responseView.setTextColor(Color.parseColor("#E0E0E0"));
        responseView.setTextSize(16);
        responseView.setPadding(32, 32, 32, 32);
        GradientDrawable respBg = new GradientDrawable();
        respBg.setColor(Color.parseColor("#1A1A1A"));
        respBg.setCornerRadius(32f);
        responseView.setBackground(respBg);
        lp.setMargins(0, 48, 0, 0);
        root.addView(responseView, lp);

        setContentView(root);
    }

    private void processAI(String query) {
        if (query.isEmpty()) return;
        responseView.setText("DucexWorm sedang berpikir...");
        
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            responseView.setText("DucexWorm: Saya siap membantu. Pemikiran mendalam untuk \"" + query + "\" sedang diproses.");
        }, 1200);
    }
}
