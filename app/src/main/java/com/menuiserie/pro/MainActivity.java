
package com.menuiserie.pro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;

public class MainActivity extends Activity {

    boolean arabic = false;
    LinearLayout layout, rows;
    EditText boardL, boardW, price, waste;
    TextView result;
    ArrayList<EditText[]> pieces = new ArrayList<>();

    int green = Color.rgb(35, 90, 65);

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        showHome();
    }

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.BLACK);
        t.setPadding(8, 12, 8, 12);
        return t;
    }

    EditText field(String hint, boolean decimal) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setTextSize(16);
        e.setInputType(decimal ? 8194 : 2);
        return e;
    }

    Button button(String value, Runnable action) {
        Button b = new Button(this);
        b.setText(value);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    void prepare(String title) {
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(18, 20, 18, 20);
        layout.setBackgroundColor(Color.WHITE);
        layout.setLayoutDirection(
            arabic ? View.LAYOUT_DIRECTION_RTL :
            View.LAYOUT_DIRECTION_LTR
        );

        layout.addView(text(title, 27));
        scroll.addView(layout);
        setContentView(scroll);
    }

    void showHome() {
        prepare("Menuiserie Pro");

        layout.addView(button(
            arabic ? "Français" : "العربية",
            () -> {
                arabic = !arabic;
                showHome();
            }
        ));

        layout.addView(button(
            arabic ? "إدارة الزبائن" : "Gestion des clients",
            () -> Toast.makeText(this,
                arabic ? "قريباً" : "Bientôt",
                Toast.LENGTH_SHORT).show()
        ));

        layout.addView(button(
            arabic ? "حساب ألواح MDF" : "Calcul MDF",
            () -> showCalculator()
        ));

        layout.addView(button(
            arabic ? "قائمة التقطيع" : "Liste de débit",
            () -> showCutList()
        ));

        layout.addView(button(
            arabic ? "الفواتير وعروض الأسعار" :
            "Devis et factures",
            () -> Toast.makeText(this, "Bientôt",
                Toast.LENGTH_SHORT).show()
        ));

        layout.addView(button(
            arabic ? "حساب الأرباح" :
            "Calcul des bénéfices",
            () -> Toast.makeText(this, "Bientôt",
                Toast.LENGTH_SHORT).show()
        ));
layout.addView(button(
    arabic ? "التقطيع الأولي" : "Découpe primaire",
    () -> showPrimaryCut()
));
    }

    void showCalculator() {
        pieces.clear();

        prepare(arabic ? "حساب ألواح MDF" : "Calcul MDF");

        layout.addView(button(
            arabic ? "العودة" : "Retour",
            () -> showHome()
        ));

        layout.addView(text(
            arabic ? "أبعاد اللوح (سم)" :
            "Dimensions du panneau (cm)", 19));

        boardL = field("Longueur / الطول", true);
        boardL.setText("280");
        layout.addView(boardL);

        boardW = field("Largeur / العرض", true);
        boardW.setText("207");
        layout.addView(boardW);

        layout.addView(text(
            arabic ? "سعر اللوح بالدينار" :
            "Prix du panneau en DA", 18));

        price = field("Prix / السعر", true);
        price.setText("0");
        layout.addView(price);

        layout.addView(text(
            arabic ? "نسبة الهدر (%)" :
            "Pourcentage de perte (%)", 18));

        waste = field("10", true);
        waste.setText("10");
        layout.addView(waste);

        layout.addView(text(
            arabic ? "القطع المطلوبة (سم)" :
            "Pièces à découper (cm)", 20));

        rows = new LinearLayout(this);
        rows.setOrientation(1);
        layout.addView(rows);

        addPiece();

        layout.addView(button(
            arabic ? "+ إضافة قطعة" : "+ Ajouter une pièce",
            () -> addPiece()
        ));

        layout.addView(button(
            arabic ? "احسب النتيجة" : "Calculer",
            () -> calculate()
        ));

        result = text("", 19);
        layout.addView(result);
    }

    void addPiece() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);

        EditText l = field(
            arabic ? "الطول (سم)" : "Longueur (cm)", true);

        EditText w = field(
            arabic ? "العرض (سم)" : "Largeur (cm)", true);

        EditText q = field(
            arabic ? "الكمية" : "Quantité", false);

        row.addView(l);
        row.addView(w);
        row.addView(q);

        rows.addView(row);
        pieces.add(new EditText[]{l, w, q});
    }

    double number(EditText e) {
        try {
            return Double.parseDouble(
                e.getText().toString().replace(',', '.')
            );
        } catch (Exception ex) {
            return 0;
        }
    }

    void calculate() {
        double bl = number(boardL);
        double bw = number(boardW);
        double p = number(price);
        double loss = number(waste);

        if (bl <= 0 || bw <= 0 || loss < 0 ||
            loss >= 100 || p < 0) {
            result.setText(arabic ?
                "تحقق من أبعاد اللوح والسعر والهدر." :
                "Vérifiez les dimensions, le prix et les pertes.");
            return;
        }

        double total = 0;

        for (EditText[] piece : pieces) {
            double l = number(piece[0]);
            double w = number(piece[1]);
            double q = number(piece[2]);

            if (l <= 0 || w <= 0 || q <= 0 ||
                q != Math.floor(q)) {
                result.setText(arabic ?
                    "أدخل قياسات وكمية صحيحة لكل قطعة." :
                    "Entrez des dimensions et quantités valides.");
                return;
            }

            total += l * w * q;
        }

        double boardArea = bl * bw;
        double area = total / 10000.0;
        double needed = area * (1 + loss / 100.0);
        int count = (int)Math.ceil(needed /
            (boardArea / 10000.0));

        double cost = count * p;

        result.setText(
            (arabic ? "النتيجة:\n" : "Résultat :\n") +
            (arabic ? "المساحة الصافية: " :
                "Surface nette : ") +
            String.format("%.2f m²\n", area) +
            (arabic ? "مع الهدر: " :
                "Avec pertes : ") +
            String.format("%.2f m²\n", needed) +
            (arabic ? "عدد الألواح التقديري: " :
                "Nombre estimé de panneaux : ") +
            count + "\n" +
            (arabic ? "التكلفة: " : "Coût : ") +
            String.format("%.2f DA", cost) +
            "\n\n" +
            (arabic ?
                "ملاحظة: تقدير حسب المساحة، وليس مخطط تقطيع فعلياً." :
                "Note : estimation par surface, pas un plan de découpe optimisé.")
        );
    }
void showPrimaryCut() {
    prepare(arabic ? "التقطيع الأولي" : "Découpe primaire");

    layout.addView(text("366 × 183 cm", 24));
    layout.addView(text(
        arabic ? "عرض الجزء ثابت: 183 سم" :
        "Largeur fixe : 183 cm", 18));

    layout.addView(text(
        arabic ? "سماكة المنشار: 3 ملم" :
        "Lame de scie : 3 mm", 18));

    LinearLayout lengths = new LinearLayout(this);
    lengths.setOrientation(1);
    layout.addView(lengths);

    ArrayList<EditText> inputs = new ArrayList<>();

    Runnable addLength = () -> {
        EditText e = field(
            arabic ? "طول الجزء بالسم" :
            "Longueur en cm", true);
        lengths.addView(e);
        inputs.add(e);
    };

    addLength.run();

    layout.addView(button(
        arabic ? "+ إضافة جزء" : "+ Ajouter une section",
        addLength
    ));

    TextView output = text("", 19);

    layout.addView(button(
        arabic ? "احسب التقطيع" : "Calculer la découpe",
        () -> {
            double sum = 0;
            int n = 0;

            for (EditText e : inputs) {
                String s = e.getText().toString().trim();
                if (s.isEmpty()) continue;

                double v;
                try {
                    v = Double.parseDouble(s.replace(',', '.'));
                } catch (Exception ex) {
                    output.setText("Valeur invalide");
                    return;
                }

                if (v <= 0) {
                    output.setText("Longueur invalide");
                    return;
                }

                sum += v;
                n++;
            }

            if (n == 0) {
                output.setText("Ajoutez une longueur");
                return;
            }

            double loss = (n - 1) * 0.3;
            double remaining = 366 - sum - loss;

            if (remaining < 0) {
                output.setText(arabic ?
                    "الأطوال لا تناسب اللوح." :
                    "Les longueurs dépassent le panneau.");
                return;
            }

            output.setText(
                (arabic ? "عدد الأجزاء: " :
                "Nombre de sections : ") + n +
                "\n" +
                (arabic ? "مجموع الأطوال: " :
                "Longueur totale : ") +
                String.format("%.1f cm\n", sum) +
                (arabic ? "خسارة المنشار: " :
                "Perte de scie : ") +
                String.format("%.1f cm\n", loss) +
                (arabic ? "الباقي: " :
                "Reste : ") +
                String.format("%.1f cm", remaining) +
                "\n183 cm largeur fixe"
            );
        }
    ));

    layout.addView(output);
}
void showCutList() {
    prepare(arabic ? "قائمة التقطيع" : "Liste de débit");

    layout.addView(button(
        arabic ? "العودة" : "Retour",
        () -> showHome()
    ));

    layout.addView(text(
        arabic ? "أبعاد القطع بالسنتيمتر" :
        "Dimensions des pièces en cm", 20));

    LinearLayout list = new LinearLayout(this);
    list.setOrientation(1);
    layout.addView(list);

    ArrayList<EditText[]> items = new ArrayList<>();

    Runnable addPiece = () -> {
        EditText length = field(
            arabic ? "الطول cm" : "Longueur cm", true);
        EditText width = field(
            arabic ? "العرض cm" : "Largeur cm", true);
        EditText quantity = field(
            arabic ? "الكمية" : "Quantité", true);

        list.addView(length);
        list.addView(width);
        list.addView(quantity);

        items.add(new EditText[]{
            length, width, quantity
        });
    };

    addPiece.run();

    layout.addView(button(
        arabic ? "+ إضافة قطعة" : "+ Ajouter une pièce",
        addPiece
    ));

    TextView output = text("", 19);

    layout.addView(button(
        arabic ? "احسب المساحة" : "Calculer la surface",
        () -> {
            double total = 0;
            int count = 0;

            for (EditText[] item : items) {
                try {
                    double l = Double.parseDouble(
                        item[0].getText().toString().replace(',', '.'));
                    double w = Double.parseDouble(
                        item[1].getText().toString().replace(',', '.'));
                    int q = Integer.parseInt(
                        item[2].getText().toString());

                    if (l <= 0 || w <= 0 || q <= 0) {
                        output.setText("Valeurs invalides");
                        return;
                    }

                    total += l * w * q / 10000.0;
                    count += q;

                } catch (Exception e) {
                    output.setText(
                        arabic ? "أكمل جميع الخانات" :
                        "Remplissez tous les champs");
                    return;
                }
double totalWithWaste = total * 1.10;

output.setText(
    (arabic ? "مجموع القطع: " : "Nombre total de pièces : ") + count +
    "\n" +
    (arabic ? "المساحة بدون هدر: " : "Surface sans perte : ") +
    String.format("%.3f m²", total) +
    "\n" +
    (arabic ? "هدر 10%: " : "Perte 10% : ") +
    String.format("%.3f m²", total * 0.10) +
    "\n" +
    (arabic ? "المساحة مع الهدر: " : "Surface avec perte : ") +
    String.format("%.3f m²", totalWithWaste)
);
        }
    ));

    layout.addView(output);
}
}
