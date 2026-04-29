package com.souhail.events.controller.admin;

import com.souhail.events.dao.ReservationDAO;
import com.souhail.events.model.Reservation;
import com.souhail.events.service.PdfService;
import com.souhail.events.util.SceneRouter;
import com.souhail.events.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Files;

public class AdminReservationsController {

    @FXML private TableView<Reservation> table;
    @FXML private TableColumn<Reservation,Number> colId;
    @FXML private TableColumn<Reservation,String> colClient;
    @FXML private TableColumn<Reservation,String> colEmail;
    @FXML private TableColumn<Reservation,String> colEvent;
    @FXML private TableColumn<Reservation,String> colDateEvent;
    @FXML private TableColumn<Reservation,Number> colPlaces;
    @FXML private TableColumn<Reservation,String> colStatut;
    @FXML private ComboBox<String> filterStatut;
    @FXML private Label errorLabel;

    private final ReservationDAO dao = new ReservationDAO();
    private final PdfService pdf = new PdfService();
    private final ObservableList<Reservation> items = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getId()));
        colClient.setCellValueFactory(new PropertyValueFactory<>("userNom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("userEmail"));
        colEvent.setCellValueFactory(new PropertyValueFactory<>("evenementTitre"));
        colDateEvent.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getEvenementDate() == null ? "" : d.getValue().getEvenementDate().toString().replace('T',' ')));
        colPlaces.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getNbPlaces()));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        filterStatut.setItems(FXCollections.observableArrayList("TOUS","EN_ATTENTE","PAYEE","ANNULEE"));
        filterStatut.getSelectionModel().select("TOUS");
        table.setItems(items);
        reload();
    }

    private void reload() {
        try {
            String f = filterStatut.getValue();
            if (f == null || "TOUS".equals(f)) items.setAll(dao.findAllWithUserAndEvent());
            else items.setAll(dao.findByStatut(f));
            errorLabel.setText("");
        } catch (Exception e) { errorLabel.setText(e.getMessage()); }
    }

    @FXML public void onFilter() { reload(); }

    @FXML public void onCancel() {
        Reservation r = table.getSelectionModel().getSelectedItem();
        if (r == null) { errorLabel.setText("Aucune reservation selectionnee."); return; }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Annuler la reservation #" + r.getId() + " ?", ButtonType.YES, ButtonType.NO);
        a.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> {
            try { dao.updateStatut(r.getId(), "ANNULEE", r.getStripePaymentId()); reload(); }
            catch (Exception e) { errorLabel.setText(e.getMessage()); }
        });
    }

    @FXML public void onDelete() {
        Reservation r = table.getSelectionModel().getSelectedItem();
        if (r == null) { errorLabel.setText("Aucune reservation selectionnee."); return; }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer definitivement ?", ButtonType.YES, ButtonType.NO);
        a.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> {
            try { dao.delete(r.getId()); reload(); }
            catch (Exception e) { errorLabel.setText(e.getMessage()); }
        });
    }

    @FXML public void onExportPdf() {
        try {
            byte[] pdfBytes = pdf.generateReservationsReport(items);
            FileChooser fc = new FileChooser();
            fc.setInitialFileName("reservations_" + System.currentTimeMillis() + ".pdf");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF","*.pdf"));
            File f = fc.showSaveDialog(SceneRouter.stage());
            if (f != null) { Files.write(f.toPath(), pdfBytes); errorLabel.setText("Export OK: " + f.getAbsolutePath()); }
        } catch (Exception e) { errorLabel.setText("Export: " + e.getMessage()); }
    }

    @FXML public void goDashboard()    throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/dashboard.fxml"); }
    @FXML public void goClients()      throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/clients.fxml"); }
    @FXML public void goEvenements()   throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/evenements.fxml"); }
    @FXML public void goReservations() throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/reservations.fxml"); }
    @FXML public void logout()         throws Exception { Session.logout(); SceneRouter.goTo("/com/souhail/events/view/login.fxml"); }
}
