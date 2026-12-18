
package com.menuiserie.pro;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    LinearLayout layout;
    boolean isArabic = true;

    ArrayList<Piece> pieces = new ArrayList<>();
    ArrayList<Double> cutLengths = new ArrayList<>();
    ArrayList<String> clients = new ArrayList<>();

    static class Piece {
        double length, width;
        int quantity;

        Piece(double l, double w, int q) {
            length = l;
            width = w;
            quantity = q;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextSize(16);
        e.setInputType(decimal ? 8194 : 2);
        return e;
    }

    Button button(String title, Runnable action) {
        Button b = new Button(this);
        b.setText(title);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    double number(EditText e) {
        return Double.parseDouble(
                e.getText().toString().trim().replace(",", "."));
    }

    void prepare(String title) {
        ScrollView scroll = new ScrollView(this);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 16);
        layout.setBackgroundColor(Color.WHITE);

        TextView heading = text(title, 24);
        heading.setGravity(Gravity.CENTER);
        heading.setTextColor(Color.rgb(25, 100, 65));
        layout.addView(heading);

        scroll.addView(layout);
        setContentView(scroll);
    }

    // PAGE PRINCIPALE

    void showHome() {
        prepare("Menuiserie Pro");

        layout.addView(button(
                isArabic ? "Français" : "العربية",
                () -> {
                    isArabic = !isArabic;
                    showHome();
                }
        ));

        layout.addView(text(
                isArabic ? "برنامج احترافي للنجارة والمطابخ" :
                "Gestion professionnelle de menuiserie", 18));

        layout.addView(button(
                isArabic ? "تصميم المطابخ 3D" : "Conception Cuisine 3D",
                () -> openKitchenDesigner()));

        layout.addView(button(
                isArabic ? "حساب MDF" : "Calcul MDF",
                () -> showCalculator()));

        layout.addView(button(
                isArabic ? "قائمة القطع" : "Liste de débit",
                () -> showCutList()));

        layout.addView(button(
                isArabic ? "الفواتير وعروض الأسعار" : "Devis et factures",
                () -> showInvoice()));

        layout.addView(button(
                isArabic ? "القطع الأولي للألواح" : "Découpe primaire",
                () -> showPrimaryCut()));

        layout.addView(button(
                isArabic ? "إدارة الزبائن" : "Gestion des clients",
                () -> showClients()));

        layout.addView(button(
                isArabic ? "حساب الأرباح" : "Calcul des bénéfices",
                () -> showProfit()));
    }

    void openKitchenDesigner() {
        try {
            Intent intent = new Intent(
                    MainActivity.this,
                    KitchenDesignerActivity.class
            );
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this,
                    "Erreur d'ouverture du concepteur",
                    Toast.LENGTH_LONG).show();
        }
    }

    // CALCUL MDF

    void showCalculator() {
        pieces.clear();
        prepare("Calcul MDF");

        layout.addView(button("Retour", () -> showHome()));

        layout.addView(text("STRUCTURE MDF", 20));
        layout.addView(text(
                "Panneau : 366 x 183 cm - épaisseur 17 mm", 16));

        layout.addView(text("FAÇADES HG", 20));
        layout.addView(text(
                "Panneau : 280 x 122 cm - épaisseur 18 mm", 16));

        Spinner material = new Spinner(this);
        String[] materials = {"Structure MDF", "Façades HG"};

        material.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                materials
        ));

        layout.addView(material);

        EditText boardLength = field("Longueur panneau (cm)", true);
        EditText boardWidth = field("Largeur panneau (cm)", true);

        boardLength.setText("366");
        boardWidth.setText("183");

        material.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {}

                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id) {

                        if (position == 0) {
                            boardLength.setText("366");
                            boardWidth.setText("183");
                        } else {
                            boardLength.setText("280");
                            boardWidth.setText("122");
                        }
                    }
                }
        );

        EditText boardPrice = field("Prix du panneau (DA)", true);
        EditText waste = field("Perte (%)", true);
        waste.setText("10");

        layout.addView(boardLength);
        layout.addView(boardWidth);
        layout.addView(boardPrice);
        layout.addView(waste);

        layout.addView(text("Ajouter les pièces", 18));

        EditText l = field("Longueur pièce (cm)", true);
        EditText w = field("Largeur pièce (cm)", true);
        EditText q = field("Quantité", false);

        layout.addView(l);
        layout.addView(w);
        layout.addView(q);

        TextView list = text("Aucune pièce ajoutée", 16);
        layout.addView(list);

        layout.addView(button("Ajouter pièce", () -> {
            try {
                double length = number(l);
                double width = number(w);
                int quantity = Integer.parseInt(q.getText().toString());

                if (length <= 0 || width <= 0 || quantity <= 0)
                    throw new Exception();

                pieces.add(new Piece(length, width, quantity));

                if (pieces.size() == 1) list.setText("");

                list.append("\n" + length + " x " + width +
                        " cm - Quantité : " + quantity);

                l.setText("");
                w.setText("");
                q.setText("");

            } catch (Exception e) {
                Toast.makeText(this, "Valeurs invalides",
                        Toast.LENGTH_SHORT).show();
            }
        }));

        TextView result = text("", 18);

        layout.addView(button("Calculer les panneaux", () -> {
            try {
                double bl = number(boardLength);
                double bw = number(boardWidth);
                double price = number(boardPrice);
                double loss = number(waste);

                if (bl <= 0 || bw <= 0 || price < 0 ||
                        loss < 0 || pieces.isEmpty())
                    throw new Exception();

                double total = 0;

                for (Piece p : pieces) {
                    total += p.length * p.width * p.quantity;
                }

                double needed = total * (1 + loss / 100);
                int count = (int) Math.ceil(needed / (bl * bw));

                result.setText(
                        "Surface nette : " +
                        String.format(Locale.US, "%.3f", total / 10000) +
                        " m²\nSurface avec perte : " +
                        String.format(Locale.US, "%.3f", needed / 10000) +
                        " m²\nNombre de panneaux estimé : " + count +
                        "\nCoût total : " +
                        String.format(Locale.US, "%.2f", count * price) +
                        " DA\n\nCalcul par surface, sans optimisation du placement."
                );

            } catch (Exception e) {
                result.setText("Vérifiez les valeurs saisies.");
            }
        }));

        layout.addView(result);
    }

    // LISTE DE DEBIT

    void showCutList() {
        prepare("Liste de débit");

        layout.addView(button("Retour", () -> showHome()));

        EditText l = field("Longueur (cm)", true);
        EditText w = field("Largeur (cm)", true);
        EditText q = field("Quantité", false);

        layout.addView(l);
        layout.addView(w);
        layout.addView(q);

        ArrayList<Piece> items = new ArrayList<>();
        TextView list = text("Aucune pièce", 16);
        layout.addView(list);

        layout.addView(button("Ajouter à la liste", () -> {
            try {
                double length = number(l);
                double width = number(w);
                int quantity = Integer.parseInt(q.getText().toString());

                if (length <= 0 || width <= 0 || quantity <= 0)
                    throw new Exception();

                items.add(new Piece(length, width, quantity));

                if (items.size() == 1) list.setText("");

                list.append("\n" + length + " x " + width +
                        " cm - Quantité : " + quantity);

                l.setText("");
                w.setText("");
                q.setText("");

            } catch (Exception e) {
                list.setText("Valeurs invalides.");
            }
        }));

        TextView output = text("", 18);

        layout.addView(button("Calculer la surface", () -> {
            if (items.isEmpty()) {
                output.setText("Ajoutez des pièces.");
                return;
            }

            double total = 0;
            int count = 0;

            for (Piece p : items) {
                total += p.length * p.width * p.quantity;
                count += p.quantity;
            }

            output.setText(
                    "Nombre de pièces : " + count +
                    "\nSurface nette : " +
                    String.format(Locale.US, "%.3f", total / 10000) +
                    " m²\nSurface avec perte 10% : " +
                    String.format(Locale.US, "%.3f",
                            total * 1.10 / 10000) + " m²"
            );
        }));

        layout.addView(output);
    }

    // FACTURES

    void showInvoice() {
        prepare("Devis et factures");

        layout.addView(button("Retour", () -> showHome()));

        layout.addView(text("FACTURE", 22));

        EditText client = field("Nom du client", false);
        EditText phone = field("Téléphone", false);
        EditText designation = field("Désignation", false);
        EditText quantity = field("Quantité", true);
        EditText price = field("Prix unitaire (DA)", true);
        EditText paid = field("Montant payé (DA)", true);

        layout.addView(client);
        layout.addView(phone);
        layout.addView(designation);
        layout.addView(quantity);
        layout.addView(price);
        layout.addView(paid);

        TextView result = text("", 18);

        layout.addView(button("Calculer la facture", () -> {
            try {
                double q = number(quantity);
                double p = number(price);
                double payment = number(paid);

                if (q <= 0 || p < 0 || payment < 0)
                    throw new Exception();

                double total = q * p;
                double remaining = total - payment;

                result.setText(
                        "FACTURE\n\nClient : " +
                        client.getText().toString() +
                        "\nTéléphone : " + phone.getText().toString() +
                        "\nDésignation : " +
                        designation.getText().toString() +
                        "\nQuantité : " + q +
                        "\nPrix unitaire : " + p + " DA" +
                        "\nTOTAL : " + total + " DA" +
                        "\nMontant payé : " + payment + " DA" +
                        "\nReste à payer : " + remaining + " DA"
                );

            } catch (Exception e) {
                result.setText("Remplissez correctement les champs.");
            }
        }));

        layout.addView(result);
    }

    // DECOUPE PRIMAIRE

    void showPrimaryCut() {
        cutLengths.clear();
        prepare("Découpe primaire");

        layout.addView(button("Retour", () -> showHome()));

        layout.addView(text("Panneau MDF : 366 x 183 cm", 18));
        layout.addView(text("Perte de scie : 0,3 cm", 16));

        EditText length = field("Longueur à couper (cm)", true);
        layout.addView(length);

        TextView list = text("Longueurs :", 16);
        layout.addView(list);

        layout.addView(button("Ajouter longueur", () -> {
            try {
                double value = number(length);

                if (value <= 0 || value > 366)
                    throw new Exception();

                cutLengths.add(value);
                list.setText("Longueurs :");

                for (double item : cutLengths) {
                    list.append("\n" + item + " cm");
                }

                length.setText("");

            } catch (Exception e) {
                Toast.makeText(this, "Longueur invalide",
                        Toast.LENGTH_SHORT).show();
            }
        }));

        TextView result = text("", 18);

        layout.addView(button("Calculer", () -> {
            if (cutLengths.isEmpty()) {
                result.setText("Ajoutez des longueurs.");
                return;
            }

            double total = 0;

            for (double item : cutLengths) total += item;

            double loss = (cutLengths.size() - 1) * 0.3;
            double remaining = 366 - total - loss;

            if (remaining < 0) {
                result.setText("Les longueurs dépassent le panneau.");
                return;
            }

            result.setText(
                    "Longueur totale : " + total + " cm\n" +
                    "Perte de scie : " + loss + " cm\n" +
                    "Reste : " + remaining + " cm"
            );
        }));

        layout.addView(result);
    }

    // GESTION CLIENTS

    void showClients() {
        prepare("Gestion des clients");

        layout.addView(button("Retour", () -> showHome()));

        EditText name = field("Nom du client", false);
        EditText phone = field("Téléphone", false);

        layout.addView(name);
        layout.addView(phone);

        TextView list = text("", 17);
        layout.addView(list);

        Runnable refresh = () -> {
            list.setText("Liste des clients :");

            if (clients.isEmpty()) {
                list.append("\nAucun client enregistré.");
            } else {
                for (int i = 0; i < clients.size(); i++) {
                    list.append("\n" + (i + 1) + ". " + clients.get(i));
                }
            }
        };

        refresh.run();

        layout.addView(button("Ajouter client", () -> {
            String n = name.getText().toString().trim();
            String p = phone.getText().toString().trim();

            if (n.isEmpty()) {
                Toast.makeText(this, "Entrez le nom",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            clients.add(n + " - " + p);
            name.setText("");
            phone.setText("");
            refresh.run();
        }));

        layout.addView(button("Effacer la liste", () -> {
            clients.clear();
            refresh.run();
        }));
    }

    // CALCUL BENEFICES

    void showProfit() {
        prepare("Calcul des bénéfices");

        layout.addView(button("Retour", () -> showHome()));

        EditText sale = field("Prix de vente (DA)", true);
        EditText materials = field("Coût des matériaux (DA)", true);
        EditText labor = field("Main-d'œuvre (DA)", true);
        EditText other = field("Autres dépenses (DA)", true);

        layout.addView(sale);
        layout.addView(materials);
        layout.addView(labor);
        layout.addView(other);

        TextView result = text("", 18);

        layout.addView(button("Calculer le bénéfice", () -> {
            try {
                double s = number(sale);
                double m = number(materials);
                double l = number(labor);
                double o = number(other);

                if (s < 0 || m < 0 || l < 0 || o < 0)
                    throw new Exception();

                double expenses = m + l + o;
                double profit = s - expenses;

                result.setText(
                        "Prix de vente : " + s + " DA\n" +
                        "Matériaux : " + m + " DA\n" +
                        "Main-d'œuvre : " + l + " DA\n" +
                        "Autres dépenses : " + o + " DA\n" +
                        "Total dépenses : " + expenses + " DA\n\n" +
                        "BÉNÉFICE : " + profit + " DA"
                );

            } catch (Exception e) {
                result.setText("Vérifiez les montants.");
            }
        }));

        layout.addView(result);
    }
}
