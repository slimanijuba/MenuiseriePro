
package com.menuiserie.pro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class KitchenDesignerActivity extends Activity {

    LinearLayout layout;
    EditText wallA, wallB, height, depth;
    Spinner kitchenType;
    TextView result;
    KitchenView kitchenView;

    int green = Color.rgb(25, 100, 65);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showDesigner();
    }

    TextView makeText(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.BLACK);
        t.setPadding(8, 12, 8, 12);
        return t;
    }

    EditText makeField(String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setTextSize(16);
        e.setInputType(8194);
        return e;
    }

    Button makeButton(String title, Runnable action) {
        Button b = new Button(this);
        b.setText(title);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    void showDesigner() {
        ScrollView scroll = new ScrollView(this);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 16);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = makeText("KITCHEN DESIGNER 3D", 24);
        title.setTextColor(green);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        layout.addView(makeButton("Retour", () -> finish()));

        layout.addView(makeText("Forme du cuisine", 18));

        kitchenType = new Spinner(this);
        String[] types = {
                "Cuisine droite",
                "Cuisine en L",
                "Cuisine en U"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                types
        );

        kitchenType.setAdapter(adapter);
        layout.addView(kitchenType);

        layout.addView(makeText("Dimensions des murs (cm)", 20));

        wallA = makeField("Longueur du mur principal", "280");
        wallB = makeField("Longueur du deuxième mur", "255");
        height = makeField("Hauteur du mur", "260");
        depth = makeField("Profondeur des meubles", "60");

        layout.addView(wallA);
        layout.addView(wallB);
        layout.addView(height);
        layout.addView(depth);

        layout.addView(makeText("Matériaux utilisés", 20));

        layout.addView(makeText(
                "Structure MDF : 366 x 183 cm - 17 mm", 16));

        layout.addView(makeText(
                "Façades HG : 280 x 122 cm - 18 mm", 16));

        kitchenView = new KitchenView(this);

        layout.addView(makeText("Aperçu 3D du projet", 20));

        layout.addView(kitchenView);

        result = makeText("", 17);

        layout.addView(makeButton(
                "Générer le dessin 3D",
                () -> calculateKitchen()
        ));

        layout.addView(result);

        scroll.addView(layout);
        setContentView(scroll);
    }

    void calculateKitchen() {
        try {
            double a = Double.parseDouble(
                    wallA.getText().toString().trim());

            double b = Double.parseDouble(
                    wallB.getText().toString().trim());

            double h = Double.parseDouble(
                    height.getText().toString().trim());

            double d = Double.parseDouble(
                    depth.getText().toString().trim());

            if (a <= 0 || b <= 0 || h <= 0 || d <= 0) {
                throw new Exception();
            }

            String type = kitchenType.getSelectedItem().toString();

            kitchenView.setDimensions(a, b, h, d, type);

            result.setText(
                    "PROJET CUISINE\n\n" +
                    "Type : " + type + "\n" +
                    "Mur principal : " + a + " cm\n" +
                    "Deuxième mur : " + b + " cm\n" +
                    "Hauteur : " + h + " cm\n" +
                    "Profondeur : " + d + " cm\n\n" +
                    "Structure MDF : 17 mm\n" +
                    "Façades HG : 18 mm\n\n" +
                    "Dimensions enregistrées pour l'aperçu."
            );

        } catch (Exception e) {
            result.setText("Veuillez vérifier toutes les dimensions.");
        }
    }

    class KitchenView extends View {

        android.graphics.Paint paint =
                new android.graphics.Paint(
                        android.graphics.Paint.ANTI_ALIAS_FLAG);

        double a = 280;
        double b = 255;
        double h = 260;
        double d = 60;

        String type = "Cuisine droite";

        KitchenView(Activity activity) {
            super(activity);
            setBackgroundColor(Color.rgb(245, 245, 245));
        }

        void setDimensions(
                double a,
                double b,
                double h,
                double d,
                String type) {

            this.a = a;
            this.b = b;
            this.h = h;
            this.d = d;
            this.type = type;
            invalidate();
        }

        void drawRect(
                android.graphics.Canvas canvas,
                float left,
                float top,
                float right,
                float bottom,
                int color) {

            paint.setColor(color);
            paint.setStyle(android.graphics.Paint.Style.FILL);
            canvas.drawRect(left, top, right, bottom, paint);

            paint.setColor(Color.DKGRAY);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(2);
            canvas.drawRect(left, top, right, bottom, paint);

            paint.setStyle(android.graphics.Paint.Style.FILL);
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            super.onDraw(canvas);

            float scale = Math.min(
                    getWidth() / 500f,
                    getHeight() / 300f
            );

            canvas.save();
            canvas.scale(scale, scale);

            paint.setColor(Color.DKGRAY);
            paint.setTextSize(20);
            canvas.drawText("Vue simplifiée", 15, 25, paint);

            float x = 35;
            float y = 70;

            float cabinetWidth = (float) (a / 3.5);
            float cabinetHeight = (float) (h / 3.8);

            drawRect(
                    canvas,
                    x,
                    y,
                    x + cabinetWidth,
                    y + cabinetHeight,
                    Color.rgb(205, 190, 165)
            );

            drawRect(
                    canvas,
                    x + 5,
                    y + 8,
                    x + cabinetWidth - 5,
                    y + cabinetHeight - 8,
                    Color.rgb(230, 215, 190)
            );

            paint.setColor(Color.BLACK);
            paint.setTextSize(15);

            canvas.drawText(
                    String.format(Locale.US, "%.0f cm", a),
                    x,
                    y + cabinetHeight + 25,
                    paint
            );

            if (type.equals("Cuisine en L") ||
                    type.equals("Cuisine en U")) {

                drawRect(
                        canvas,
                        x + cabinetWidth - 15,
                        y,
                        x + cabinetWidth + 45,
                        y + cabinetHeight,
                        Color.rgb(205, 190, 165)
                );
            }

            if (type.equals("Cuisine en U")) {
                drawRect(
                        canvas,
                        x + cabinetWidth + 25,
                        y,
                        x + cabinetWidth + 85,
                        y + cabinetHeight,
                        Color.rgb(205, 190, 165)
                );
            }

            canvas.restore();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(
                    MeasureSpec.getSize(widthMeasureSpec),
                    320
            );
        }
    }
}
