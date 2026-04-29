package com.souhail.events.controller.admin;

import com.souhail.events.dao.EvenementDAO;
import com.souhail.events.model.Evenement;
import com.souhail.events.util.SceneRouter;
import com.souhail.events.util.Session;
import com.souhail.events.util.Validators;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class AdminEvenementsController {

    @FXML private TableView<Evenement> table;
    @FXML private TableColumn<Evenement,Number> colId;
    @FXML private TableColumn<Evenement,String> colTitre;
    @FXML private TableColumn<Evenement,String> colLieu;
    @FXML private TableColumn<Evenement,String> colDate;
    @FXML private TableColumn<Evenement,String> colPrix;
    @FXML private TableColumn<Evenement,Number> colCapacite;

    @FXML private TextField titreField, lieuField, prixField, capaciteField, heureField, imagePathField;
    @FXML private TextArea descField;
    @FXML private DatePicker dateField;
    @FXML private Label errorLabel;

    private final EvenementDAO dao = new EvenementDAO();
    private final ObservableList<Evenement> items = FXCollections.observableArrayList();
    private Evenement selected;

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getId()));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colLieu.setCellValueFactory(new PropertyValueFactory<>("lieu"));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getDateEvent() == null ? "" : d.getValue().getDateEvent().toString().replace('T',' ')));
        colPrix.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getPrix() == null ? "0" : d.getValue().getPrix().toPlainString() + " EUR"));
        colCapacite.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getCapacite()));
        table.setItems(items);
        table.getSelectionModel().selectedItemProperty().addListener((obs,o,n) -> fillForm(n));
        reload();
    }

    private void reload() {
        try { items.setAll(dao.findAll()); errorLabel.setText(""); }
        catch (Exception e) { errorLabel.setText(e.getMessage()); }
    }

    private void fillForm(Evenement e) {
        selected = e;
        if (e == null) { clearForm(); return; }
        titreField.setText(e.getTitre());
        lieuField.setText(e.getLieu());
        descField.setText(e.getDescription());
        prixField.setText(e.getPrix() == null ? "0" : e.getPrix().toPlainString());
        capaciteField.setText(String.valueOf(e.getCapacite()));
        imagePathField.setText(e.getImagePath());
        if (e.getDateEvent() != null) {
            dateField.setValue(e.getDateEvent().toLocalDate());
            heureField.setText(e.getDateEvent().toLocalTime().format(TIME));
        }
    }

    private void clearForm() {
        selected = null;
        titreField.clear(); lieuField.clear(); descField.clear();
        prixField.clear(); capaciteField.clear(); imagePathField.clear();
        dateField.setValue(null); heureField.clear();
        errorLabel.setText("");
    }

    @FXML public void onNew() { table.getSelectionModel().clearSelection(); clearForm(); }

    @FXML public void onSave() {
        errorLabel.setText("");
        if (!Validators.isNotBlank(titreField.getText())) { errorLabel.setText("Titre requis."); return; }
        if (!Validators.isNotBlank(lieuField.getText()))  { errorLabel.setText("Lieu requis."); return; }
        if (!Validators.isNonNegativeDecimal(prixField.getText())) { errorLabel.setText("Prix invalide (>= 0)."); return; }
        if (!Validators.isPositiveInt(capaciteField.getText()))    { errorLabel.setText("Capacite doit etre > 0."); return; }

        LocalDate date = dateField.getValue();
        LocalTime time;
        try { time = LocalTime.parse(heureField.getText(), TIME); }
        catch (Exception ex) { errorLabel.setText("Heure invalide (HH:mm)."); return; }
        if (date == null) { errorLabel.setText("Date requise."); return; }
        LocalDateTime dt = LocalDateTime.of(date, time);
        if (!Validators.isFutureDate(dt)) { errorLabel.setText("La date doit etre future."); return; }

        try {
            if (selected == null) selected = new Evenement();
            selected.setTitre(titreField.getText().trim());
            selected.setLieu(lieuField.getText().trim());
            selected.setDescription(descField.getText());
            selected.setPrix(new BigDecimal(prixField.getText().trim()));
            selected.setCapacite(Integer.parseInt(capaciteField.getText().trim()));
            selected.setDateEvent(dt);
            selected.setImagePath(imagePathField.getText());
            if (selected.getId() == 0) dao.create(selected);
            else                       dao.update(selected);
            reload(); clearForm();
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML public void onDelete() {
        if (selected == null) { errorLabel.setText("Aucun evenement selectionne."); return; }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer \"" + selected.getTitre() + "\" ?", ButtonType.YES, ButtonType.NO);
        a.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> {
            try { dao.delete(selected.getId()); reload(); clearForm(); }
            catch (Exception e) { errorLabel.setText(e.getMessage()); }
        });
    }

    @FXML public void onPickImage() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images","*.png","*.jpg","*.jpeg"));
        File f = fc.showOpenDialog(SceneRouter.stage());
        if (f == null) return;
        try {
            Path dir = Paths.get("uploads","events");
            Files.createDirectories(dir);
            Path dst = dir.resolve(System.currentTimeMillis() + "_" + f.getName());
            Files.copy(f.toPath(), dst, StandardCopyOption.REPLACE_EXISTING);
            imagePathField.setText(dst.toString());
        } catch (Exception e) { errorLabel.setText("Copie image: " + e.getMessage()); }
    }

    @FXML public void goDashboard()    throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/dashboard.fxml"); }
    @FXML public void goClients()      throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/clients.fxml"); }
    @FXML public void goEvenements()   throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/evenements.fxml"); }
    @FXML public void goReservations() throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/reservations.fxml"); }
    @FXML public void logout()         throws Exception { Session.logout(); SceneRouter.goTo("/com/souhail/events/view/login.fxml"); }
}
