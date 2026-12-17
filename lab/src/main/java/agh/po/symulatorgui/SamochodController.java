package agh.po.symulatorgui;

import agh.po.symulator.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public class SamochodController implements SamochodListener {

    @FXML private TextField modelTextField;
    @FXML private TextField registrationTextField;
    @FXML private TextField carWeightTextField;
    @FXML private TextField speedTextField;
    @FXML private Button startButton;
    @FXML private Button stopButton;

    @FXML private TextField gearboxNameTextField;
    @FXML private TextField gearboxPriceTextField;
    @FXML private TextField gearboxWeightTextField;
    @FXML private TextField gearTextField;
    @FXML private Button gearUpButton;
    @FXML private Button gearDownButton;

    @FXML private TextField engineNameTextField;
    @FXML private TextField enginePriceTextField;
    @FXML private TextField engineWeightTextField;
    @FXML private TextField rpmTextField;
    @FXML private Button gasUpButton;
    @FXML private Button gasDownButton;

    @FXML private TextField clutchNameTextField;
    @FXML private TextField clutchPriceTextField;
    @FXML private TextField clutchWeightTextField;
    @FXML private TextField clutchStateTextField;
    @FXML private Button pressClutchButton;
    @FXML private Button releaseClutchButton;

    @FXML private ComboBox<Samochod> carComboBox;
    @FXML private Button addCarButton;
    @FXML private Button deleteCarButton;
    @FXML private Pane mapPane;
    @FXML private ImageView carImageView;

    private final ObservableList<Samochod> samochody = FXCollections.observableArrayList();
    private Samochod samochod;

    @FXML
    public void initialize() {
        Samochod s1 = new Samochod(
                new Silnik("Fiat", "1.4 Turbo", 6500),
                new SkrzyniaBiegow("Fiat", "Manualna 6", 6),
                new Sprzeglo("Sachs", "Standard"),
                new Pozycja(0, 0),
                "Fiat Tipo", "KR 12345", 1280
        );

        Samochod s2 = new Samochod(
                new Silnik("Audi", "3.0 V6", 7500),
                new SkrzyniaBiegow("ZF", "Automat 8", 8),
                new Sprzeglo("LuK", "Sport"),
                new Pozycja(50, 40),
                "Audi S4", "KR 67890", 1650
        );

        samochody.addAll(s1, s2);
        carComboBox.setItems(samochody);

        carComboBox.setOnAction(event ->
                ustawAktywny(carComboBox.getSelectionModel().getSelectedItem()));

        carComboBox.getSelectionModel().selectFirst();
        ustawAktywny(carComboBox.getSelectionModel().getSelectedItem());

        // Kliknięcie na mapie ustawia cel jazdy
        mapPane.setOnMouseClicked(event -> {
            if (samochod != null) {
                Pozycja cel = new Pozycja(event.getX(), event.getY());
                samochod.jedzDo(cel);
            }
        });
    }

    private void ustawAktywny(Samochod nowy) {
        if (samochod != null) {
            samochod.removeListener(this);
        }
        samochod = nowy;
        if (samochod != null) {
            samochod.addListener(this);
        }
        refresh();
    }

    @Override
    public void update() {
        Platform.runLater(this::refresh);
    }

    private void refresh() {
        if (samochod == null) {
            wyczyscPola();
            return;
        }

        // Samochód
        modelTextField.setText(samochod.getModel());
        registrationTextField.setText(samochod.getNrRejestracyjny());
        carWeightTextField.setText(String.valueOf(samochod.getWaga()));
        speedTextField.setText(String.format("%.1f", samochod.getPredkosc()));

        // Skrzynia biegów
        SkrzyniaBiegow skrzynia = samochod.getSkrzynia();
        gearboxNameTextField.setText(skrzynia.getProducent() + " " + skrzynia.getModel());
        gearboxPriceTextField.setText("-");
        gearboxWeightTextField.setText("-");
        gearTextField.setText(String.valueOf(skrzynia.getAktualnyBieg()));

        // Silnik
        Silnik silnik = samochod.getSilnik();
        engineNameTextField.setText(silnik.getProducent() + " " + silnik.getModel());
        enginePriceTextField.setText("-");
        engineWeightTextField.setText("-");
        rpmTextField.setText(String.valueOf(silnik.getObroty()));

        // Sprzęgło
        Sprzeglo sprzeglo = samochod.getSprzeglo();
        clutchNameTextField.setText(sprzeglo.getProducent() + " " + sprzeglo.getModel());
        clutchPriceTextField.setText("-");
        clutchWeightTextField.setText("-");
        clutchStateTextField.setText(sprzeglo.getStanSprzegla() ? "Wciśnięte" : "Zwolnione");

        // Pozycja ikony na mapie
        if (samochod.getPozycja() != null) {
            carImageView.setTranslateX(samochod.getPozycja().getX());
            carImageView.setTranslateY(samochod.getPozycja().getY());
        }
    }

    private void wyczyscPola() {
        modelTextField.clear();
        registrationTextField.clear();
        carWeightTextField.clear();
        speedTextField.clear();
        gearboxNameTextField.clear();
        gearboxPriceTextField.clear();
        gearboxWeightTextField.clear();
        gearTextField.clear();
        engineNameTextField.clear();
        enginePriceTextField.clear();
        engineWeightTextField.clear();
        rpmTextField.clear();
        clutchNameTextField.clear();
        clutchPriceTextField.clear();
        clutchWeightTextField.clear();
        clutchStateTextField.clear();
    }

    private void pokazBlad(String wiadomosc) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(wiadomosc);
        alert.showAndWait();
    }

    @FXML
    private void onStartButton() {
        if (samochod == null) return;
        samochod.wlacz();
    }

    @FXML
    private void onStopButton() {
        if (samochod == null) return;
        samochod.wylacz();
    }

    @FXML
    private void onGearUpButton() {
        if (samochod == null) return;
        try {
            samochod.zwiekszBieg();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
    }

    @FXML
    private void onGearDownButton() {
        if (samochod == null) return;
        try {
            samochod.zmniejszBieg();
        } catch (Exception e) {
            pokazBlad(e.getMessage());
        }
    }

    @FXML
    private void onGasUpButton() {
        if (samochod == null) return;
        samochod.zwiekszObroty();
    }

    @FXML
    private void onGasDownButton() {
        if (samochod == null) return;
        samochod.zmniejszObroty();
    }

    @FXML
    private void onPressClutchButton() {
        if (samochod == null) return;
        samochod.wcisnijSprzeglo();
    }

    @FXML
    private void onReleaseClutchButton() {
        if (samochod == null) return;
        samochod.zwolnijSprzeglo();
    }

    @FXML
    private void onDeleteCarButton() {
        if (samochod == null) return;
        samochody.remove(samochod);
        if (!samochody.isEmpty()) {
            carComboBox.getSelectionModel().selectFirst();
            ustawAktywny(carComboBox.getSelectionModel().getSelectedItem());
        } else {
            ustawAktywny(null);
        }
    }
}