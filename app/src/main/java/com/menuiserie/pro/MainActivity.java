
package com.menuiserie.pro;

import android.app.Activity;
import android.os.Bundle;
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
        double length;
        double width;
        int quantity;

        Piece(double length, double width, int quantity) {
            this.length = length;
            this.width = width;
            this.quantity = quantity;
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
        e.setTextSize(16);
        e.setSingleLine(true);
        e.setInputType(decimal ? 8194 : 2);
        return e;
    }

    Button button(String value, Runnable action) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextSize(16);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    double number(EditText e) {
        String value = e.getText().toString().trim().replace(",", ".");
        if (value.isEmpty()) {
            throw new NumberFormatException();
        }
        return Double.parseDouble(value);
    }

    void prepare(String title) {
        ScrollView scroll = new ScrollView(this);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(16, 16, 16, 16);
        layout.setBackgroundColor(Color.WHITE);

        TextView heading = text(title, 24);
        heading.setGravity(Gravity.CENTER);
        heading.setTextColor(Color.rgb(25, 90, 60));
        layout.addView(heading);

        scroll.addView(layout);
        setContentView(scroll);
    }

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
                isArabic ? "تطبيق تسيير ورشة النجارة" :
                "Application de gestion de menuiserie", 18));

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

    // CALCUL MDF

    void showCalculator() {
        pieces.clear();
        prepare("Calcul MDF");

        layout.addView(button("Retour", () -> showHome()));

        layout.addView(text("Dimensions du panneau MDF (cm)", 18));

        EditText boardLength = field("Longueur du panneau", true);
        boardLength.setText("366");
        layout.addView(boardLength);

        EditText boardWidth = field("Largeur du panneau", true);
        boardWidth.setText("183");
        layout.addView(boardWidth);

        EditText boardPrice = field("Prix d'un panneau (DA)", true);
        layout.addView(boardPrice);

        EditText waste = field("Pourcentage de perte (%)", true);
        waste.setText("10");
        layout.addView(waste);

        layout.addView(text("Ajouter les pièces à découper", 18));

        EditText pieceLength = field("Longueur de la pièce (cm)", true);
        EditText pieceWidth = field("Largeur de la pièce (cm)", true);
        EditText quantity = field("Quantité", false);

        layout.addView(pieceLength);
        layout.addView(pieceWidth);
        layout.addView(quantity);

        TextView pieceList = text("Aucune pièce ajoutée", 16);
        layout.addView(pieceList);

        layout.addView(button("Ajouter la pièce", () -> {
            try {
                double l = number(pieceLength);
                double w = number(pieceWidth);
                int q = Integer.parseInt(quantity.getText().toString().trim());

                if (l <= 0 || w <= 0 || q <= 0) {
                    throw new Exception();
                }

                pieces.add(new Piece(l, w, q));

                if (pieces.size() == 1) {
                    pieceList.setText("");
                }

                pieceList.append("\n" + l + " x " + w +
                        " cm - Quantité : " + q);

                pieceLength.setText("");
                pieceWidth.setText("");
                quantity.setText("");

            } catch (Exception e) {
                Toast.makeText(this, "Vérifiez les dimensions et la quantité",
                        Toast.LENGTH_SHORT).show();
            }
        }));

        TextView result = text("", 18);

        layout.addView(button("Calculer le nombre de panneaux", () -> {
            try {
                double bl = number(boardLength);
                double bw = number(boardWidth);
                double price = number(boardPrice);
                double loss = number(waste);

                if (bl <= 0 || bw <= 0 || pieces.isEmpty()
                        || price < 0 || loss < 0) {
                    throw new Exception();
                }

                double totalArea = 0;

                for (Piece p : pieces) {
                    totalArea += p.length * p.width * p.quantity;
                }

                double areaWithWaste = totalArea * (1 + loss / 100);
                double boardArea = bl * bw;

                int boardCount = (int) Math.ceil(areaWithWaste / boardArea);
                double totalCost = boardCount * price;

                result.setText(
                        "Surface des pièces : " +
                        String.format(Locale.US, "%.2f", totalArea / 10000) +
                        " m²\n" +
                        "Surface avec pertes : " +
                        String.format(Locale.US, "%.2f", areaWithWaste / 10000) +
                        " m²\n" +
                        "Nombre de panneaux estimé : " + boardCount + "\n" +
                        "Prix total estimé : " +
                        String.format(Locale.US, "%.2f", totalCost) + " DA\n\n" +
                        "Calcul par surface, sans optimisation du placement."
                );

            } catch (Exception e) {
                result.setText("Vérifiez les valeurs et ajoutez des pièces.");
            }
        }));

        layout.addView(result);
    }

    // LISTE DE DEBIT

    void showCutList() {
        prepare("Liste de débit");

        layout.addView(button("Retour", () -> showHome()));

        EditText length = field("Longueur (cm)", true);
        EditText width = field("Largeur (cm)", true);
        EditText quantity = field("Quantité", false);

        layout.addView(length);
        layout.addView(width);
        layout.addView(quantity);

        ArrayList<Piece> cutPieces = new ArrayList<>();

        TextView list = text("Aucune pièce ajoutée", 16);
        layout.addView(list);

        layout.addView(button("Ajouter à la liste", () -> {
            try {
                double l = number(length);
                double w = number(width);
                int q = Integer.parseInt(quantity.getText().toString().trim());

                if (l <= 0 || w <= 0 || q <= 0) {
                    throw new Exception();
                }

                cutPieces.add(new Piece(l, w, q));

                if (cutPieces.size() == 1) {
                    list.setText("");
                }

                list.append("\n" + l + " x " + w +
                        " cm - Quantité : " + q);

                length.setText("");
                width.setText("");
                quantity.setText("");

            } catch (Exception e) {
                Toast.makeText(this, "Vérifiez les valeurs saisies",
                        Toast.LENGTH_SHORT).show();
            }
        }));

        TextView output = text("", 18);

        layout.addView(button("Calculer la surface", () -> {
            if (cutPieces.isEmpty()) {
                output.setText("Ajoutez des pièces avant le calcul.");
                return;
            }

            double total = 0;
            int totalPieces = 0;

            for (Piece p : cutPieces) {
                total += p.length * p.width * p.quantity;
                totalPieces += p.quantity;
            }

            double totalWithWaste = total * 1.10;

            output.setText(
                    "Nombre total de pièces : " + totalPieces + "\n" +
                    "Surface nette : " +
                    String.format(Locale.US, "%.3f", total / 10000) +
                    " m²\n" +
                    "Perte estimée : 10 %\n" +
                    "Surface avec perte : " +
                    String.format(Locale.US, "%.3f", totalWithWaste / 10000) +
                    " m²"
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

                if (q <= 0 || p < 0 || payment < 0) {
                    throw new Exception();
                }

                double total = q * p;
                double remaining = total - payment;

                result.setText(
                        "FACTURE\n\n" +
                        "Client : " + client.getText().toString() + "\n" +
                        "Téléphone : " + phone.getText().toString() + "\n" +
                        "Désignation : " + designation.getText().toString() + "\n" +
                        "Quantité : " + q + "\n" +
                        "Prix unitaire : " + p + " DA\n" +
                        "TOTAL : " +
                        String.format(Locale.US, "%.2f", total) + " DA\n" +
                        "Montant payé : " +
                        String.format(Locale.US, "%.2f", payment) + " DA\n" +
                        "Reste à payer : " +
                        String.format(Locale.US, "%.2f", remaining) + " DA"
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
        layout.addView(text("Largeur fixe : 183 cm", 16));
        layout.addView(text("Perte de scie : 0,3 cm par coupe", 16));

        EditText length = field("Longueur à couper (cm)", true);
        layout.addView(length);

        TextView list = text("Longueurs à couper :", 16);
        layout.addView(list);

        layout.addView(button("Ajouter une longueur", () -> {
            try {
                double value = number(length);

                if (value <= 0 || value > 366) {
                    throw new Exception();
                }

                cutLengths.add(value);

                list.setText("Longueurs à couper :");

                for (double item : cutLengths) {
                    list.append("\n" + item + " cm");
                }

                length.setText("");

            } catch (Exception e) {
                Toast.makeText(this, "La longueur doit être entre 0 et 366 cm",
                        Toast.LENGTH_SHORT).show();
            }
        }));

        TextView result = text("", 18);

        layout.addView(button("Calculer la découpe", () -> {
            if (cutLengths.isEmpty()) {
                result.setText("Ajoutez au moins une longueur.");
                return;
            }

            double total = 0;

            for (double item : cutLengths) {
                total += item;
            }

            double sawLoss = (cutLengths.size() - 1) * 0.3;
            double remaining = 366 - total - sawLoss;

            if (remaining < 0) {
                result.setText("Les longueurs dépassent la longueur du panneau.");
                return;
            }

            result.setText(
                    "Longueur totale : " +
                    String.format(Locale.US, "%.2f", total) + " cm\n" +
                    "Perte de scie : " +
                    String.format(Locale.US, "%.2f", sawLoss) + " cm\n" +
                    "Reste : " +
                    String.format(Locale.US, "%.2f", remaining) + " cm"
            );
        }));

        layout.addView(result);
    }

    // GESTION DES CLIENTS

    void showClients() {
        prepare("Gestion des clients");

        layout.addView(button("Retour", () -> showHome()));

        EditText name = field("Nom du client", false);
        EditText phone = field("Téléphone", false);

        layout.addView(name);
        layout.addView(phone);

        TextView clientList = text("", 17);
        layout.addView(clientList);

        Runnable refreshList = () -> {
            clientList.setText("Liste des clients :");

            if (clients.isEmpty()) {
                clientList.append("\nAucun client enregistré.");
            } else {
                for (int i = 0; i < clients.size(); i++) {
                    clientList.append("\n" + (i + 1) + ". " + clients.get(i));
                }
            }
        };

        refreshList.run();

        layout.addView(button("Ajouter le client", () -> {
            String n = name.getText().toString().trim();
            String p = phone.getText().toString().trim();

            if (n.isEmpty()) {
                Toast.makeText(this, "Entrez le nom du client",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            clients.add(n + " - " + p);
            name.setText("");
            phone.setText("");
            refreshList.run();

            Toast.makeText(this, "Client ajouté",
                    Toast.LENGTH_SHORT).show();
        }));

        layout.addView(button("Effacer la liste", () -> {
            clients.clear();
            refreshList.run();
        }));
    }

    // CALCUL DES BENEFICES

    void showProfit() {
        prepare("Calcul des bénéfices");

        layout.addView(button("Retour", () -> showHome()));

        EditText salePrice = field("Prix de vente (DA)", true);
        EditText materialCost = field("Coût des matériaux (DA)", true);
        EditText laborCost = field("Coût de la main-d'œuvre (DA)", true);
        EditText otherCost = field("Autres dépenses (DA)", true);

        layout.addView(salePrice);
        layout.addView(materialCost);
        layout.addView(laborCost);
        layout.addView(otherCost);

        TextView result = text("", 18);

        layout.addView(button("Calculer le bénéfice", () -> {
            try {
                double sale = number(salePrice);
                double material = number(materialCost);
                double labor = number(laborCost);
                double other = number(otherCost);

                if (sale < 0 || material < 0 || labor < 0 || other < 0) {
                    throw new Exception();
                }

                double expenses = material + labor + other;
                double profit = sale - expenses;

                result.setText(
                        "Prix de vente : " +
                        String.format(Locale.US, "%.2f", sale) + " DA\n" +
                        "Coût des matériaux : " +
                        String.format(Locale.US, "%.2f", material) + " DA\n" +
                        "Main-d'œuvre : " +
                        String.format(Locale.US, "%.2f", labor) + " DA\n" +
                        "Autres dépenses : " +
                        String.format(Locale.US, "%.2f", other) + " DA\n" +
                        "Total des dépenses : " +
                        String.format(Locale.US, "%.2f", expenses) + " DA\n\n" +
                        "BÉNÉFICE : " +
                        String.format(Locale.US, "%.2f", profit) + " DA"
                );

            } catch (Exception e) {
                result.setText("Vérifiez les montants saisis.");
            }
        }));

        layout.addView(result);
    }
}
