package org.example.demo;

import javafx.fxml.FXML;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.stage.FileChooser;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

public class HelloController {
    @FXML private ListView<String> balLista;
    @FXML
    private TextArea jobbAdatok;
    @FXML private RadioButton rbEszkoz;
    @FXML private ToggleGroup csoport;

    private List<Rekord> adatok = new ArrayList<>();

    record Rekord(String eszkoz, String nev, String adat) {}

    @FXML
    void onOpen() {
        FileChooser fc = new FileChooser();
        File f = fc.showOpenDialog(null);
        if (f != null) {
            adatok.clear();
            try (Scanner sc = new Scanner(f, java.nio.charset.StandardCharsets.UTF_8)) {
                if (sc.hasNextLine()) sc.nextLine();
                while (sc.hasNextLine()) {
                    String[] sor = sc.nextLine().split(",", -1);
                    if (sor.length < 11) continue;
                    String eszkoz = sor[1].trim();
                    String ar = sor[2].trim();
                    String tolvajNev = (sor[9].trim() + " " + sor[10].trim()).trim();
                    if ("1".equals(sor[3].trim()) && !tolvajNev.isBlank()) {
                        adatok.add(new Rekord(eszkoz, tolvajNev, ar.isEmpty() ? "ismeretlen" : ar));
                    }
                }
                frissitBalLista();
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    @FXML
    void frissitBalLista() {
        balLista.getItems().clear();
        Set<String> nevek = new TreeSet<>(); 
        for (Rekord r : adatok) {
            nevek.add(rbEszkoz.isSelected() ? r.eszkoz() : r.nev());
        }
        balLista.getItems().addAll(nevek);
    }

    @FXML
    void onListaKattintas() {
        String kijelolt = balLista.getSelectionModel().getSelectedItem();
        if (kijelolt == null) return;

        StringBuilder sb = new StringBuilder();
        for (Rekord r : adatok) {
            if (rbEszkoz.isSelected() && r.eszkoz().equals(kijelolt)) {
                sb.append("Tolvaj: ").append(r.nev()).append(" (").append(r.adat()).append(")\n");
            } else if (!rbEszkoz.isSelected() && r.nev().equals(kijelolt)) {
                sb.append("Ellopott eszköz: ").append(r.eszkoz()).append("\n");
            }
        }
        jobbAdatok.setText(sb.toString());
    }

    @FXML void onExit() { System.exit(0); }

    @FXML void onAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Program verzió: 1.0\nKészítette: [Nigger]");
        alert.setTitle("Névjegy");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}