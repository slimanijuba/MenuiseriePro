package com.menuiserie.pro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout layout;
    boolean arabic = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    void showHome() {
        layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(24, 30, 24, 24);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("Menuiserie Pro");
        title.setTextSize(30);
        title.setTextColor(Color.rgb(35, 90, 65));
        layout.addView(title);

        Button language = new Button(this);
        language.setText(arabic ? "Français" : "العربية");
        language.setOnClickListener(v -> {
            arabic = !arabic;
            showHome();
        });
        layout.addView(language);

        String[] fr = {
            "Gestion des clients",
            "Calcul MDF",
            "Liste de débit",
            "Devis et factures",
            "Calcul des bénéfices"
        };

        String[] ar = {
            "إدارة الزبائن",
            "حساب ألواح MDF",
            "قائمة التقطيع",
            "الفواتير وعروض الأسعار",
            "حساب الأرباح"
        };

        String[] items = arabic ? ar : fr;

        for (String item : items) {
            Button button = new Button(this);
            button.setText(item);
            layout.addView(button);
        }

        layout.setLayoutDirection(
            arabic ? 1 : 0
        );

        setContentView(layout);
    }
}