package biblioteca.ui;

import biblioteca.exceptii.ValidareExceptie;
import biblioteca.model.Carte;
import biblioteca.servicii.GestiuneBiblioteca;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class InterfataSwing extends JFrame {
    private GestiuneBiblioteca gestiune;

    // Componente GUI
    private JTextField titluField, autorField, anField, colectieField, isbnField;
    private JButton adaugaButton;

    public InterfataSwing(GestiuneBiblioteca gestiune) {
        this.gestiune = gestiune;
        setTitle("Adauga Carte (Swing)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); //Inchide doar fereastra
        setSize(400, 300);
        setLocationRelativeTo(null); //Centrarea ferestrei

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new GridLayout(6, 2, 10, 10)); // 6 randuri, 2 coloane, spatii de 10px

        add(new JLabel("ISBN:"));
        isbnField = new JTextField();
        add(isbnField);

        add(new JLabel("Titlu:"));
        titluField = new JTextField();
        add(titluField);

        add(new JLabel("Autor:"));
        autorField = new JTextField();
        add(autorField);

        add(new JLabel("An Publicatie:"));
        anField = new JTextField();
        add(anField);

        add(new JLabel("Colectie:"));
        colectieField = new JTextField();
        add(colectieField);

        adaugaButton = new JButton("Adauga Carte");
        adaugaButton.addActionListener(new AdaugaCarteListener());
        add(adaugaButton);
        add(new JLabel("")); // Spatiu gol
    }

    // Listener pentru butonul Adauga
    private class AdaugaCarteListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String isbn = isbnField.getText().trim();
                String titlu = titluField.getText().trim();
                String autor = titluField.getText().trim();
                int an = Integer.parseInt(anField.getText().trim());
                String colectie = colectieField.getText().trim();

                Carte carteNoua = new Carte(titlu, autor, an, colectie, isbn);
                gestiune.adaugaCarte(carteNoua);

                JOptionPane.showMessageDialog(InterfataSwing.this, "Cartea \"" + titlu + "\" a fost adaugata cu succes!",
                        "Succes", JOptionPane.INFORMATION_MESSAGE);

                // Goleste campurile
                isbnField.setText("");
                titluField.setText("");
                autorField.setText("");
                anField.setText("");
                colectieField.setText("");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(InterfataSwing.this,
                        "Eroare: Anul publicatiei trebuie sa fie un numar valid.",
                        "Eroare", JOptionPane.ERROR_MESSAGE);
            } catch (ValidareExceptie | IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(InterfataSwing.this,
                        "Eroare de Validare: " + ex.getMessage(),
                        "Eroare", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
