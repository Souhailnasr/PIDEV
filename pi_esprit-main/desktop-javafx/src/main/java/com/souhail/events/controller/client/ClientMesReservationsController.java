package com.souhail.events.controller.client;

import com.souhail.events.dao.ReservationDAO;
import com.souhail.events.model.Reservation;
import com.souhail.events.service.PdfService;
import com.souhail.events.service.QrCodeService;
import com.souhail.events.util.SceneRouter;
import com.souhail.events.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;

public class ClientMesReservationsController {

    @FXML private TableView<Reservation> table;
    @FXML private TableColumn<Reservation,Number> colId;
    @FXML private TableColumn<Reservation,String> colEvent;
    @FXML private TableColumn<Reservation,String> colDateEvent;
    @FXML private TableColumn<Reservation,Number> colPlaces;
    @FXML private TableColumn<Reservation,String> colStatut;
    @FXML private Label errorLabel;

    private final ReservationDAO dao = new ReservationDAO();
    private final QrCodeService qrService = new QrCodeService();
    private final PdfService pdfService = new PdfService();
    private final ObservableList<Reservation> items = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getId()));
        colEvent.setCellValueFactory(new PropertyValueFactory<>("evenementTitre"));
        colDateEvent.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getEvenementDate() == null ? "" : d.getValue().getEvenementDate().toString().replace('T',' ')));
        colPlaces.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getNbPlaces()));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        table.setItems(items);
        reload();
    }

    private void reload() {
        try { items.setAll(dao.findByUser(Session.getCurrentUser().getId())); errorLabel.setText(""); }
        catch (Exception e) { errorLabel.setText(e.getMessage()); }
    }

    @FXML public void onShowQr() {
        Reservation r = table.getSelectionModel().getSelectedItem();
        if (r == null) { errorLabel.setText("Selectionnez une reservation."); return; }
        if (!"PAYEE".equals(r.getStatut())) { errorLabel.setText("Seules les reservations payees ont un billet QR."); return; }
        try {
            String payload = qrService.buildPayload(r.getId());
            byte[] png = qrService.generatePng(payload, 280);
            ImageView iv = new ImageView(new Image(new ByteArrayInputStream(png)));
            Label info = new Label("Reservation #" + r.getId() + " - " + r.getEvenementTitre());
            VBox box = new VBox(12, info, iv);
            box.setAlignment(Pos.CENTER);
            box.setStyle("-fx-padding: 20; -fx-background-color: white;");
            Stage dlg = new Stage();
            dlg.initOwner(SceneRouter.stage());
            dlg.initModality(Modality.APPLICATION_MODAL);
            dlg.setTitle("Billet QR");
            dlg.setScene(new Scene(box, 380, 380));
            dlg.showAndWait();
        } catch (Exception e) { errorLabel.setText(e.getMessage()); }
    }

    @FXML public void onDownloadPdf() {
        Reservation r = table.getSelectionModel().getSelectedItem();
        if (r == null) { errorLabel.setText("Selectionnez une reservation."); return; }
        if (!"PAYEE".equals(r.getStatut())) { errorLabel.setText("Le billet PDF est disponible une fois paye."); return; }
        try {
            String payload = qrService.buildPayload(r.getId());
            byte[] qr = qrService.generatePng(payload, 400);
            byte[] pdf = pdfService.generateTicket(r, qr);
            FileChooser fc = new FileChooser();
            fc.setInitialFileName("billet_" + r.getId() + ".pdf");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF","*.pdf"));
            File f = fc.showSaveDialog(SceneRouter.stage());
            if (f != null) { Files.write(f.toPath(), pdf); errorLabel.setText("Billet enregistre: " + f.getAbsolutePath()); }
        } catch (Exception e) { errorLabel.setText(e.getMessage()); }
    }

    @FXML public void onCancel() {
        Reservation r = table.getSelectionModel().getSelectedItem();
        if (r == null) { errorLabel.setText("Selectionnez une reservation."); return; }
        if ("ANNULEE".equals(r.getStatut())) return;
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Annuler cette reservation ?", ButtonType.YES, ButtonType.NO);
        a.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> {
            try { dao.updateStatut(r.getId(), "ANNULEE", r.getStripePaymentId()); reload(); }
            catch (Exception e) { errorLabel.setText(e.getMessage()); }
        });
    }

    @FXML public void goHome()       throws Exception { SceneRouter.goTo("/com/souhail/events/view/client/home.fxml"); }
    @FXML public void goMesResas()   throws Exception { SceneRouter.goTo("/com/souhail/events/view/client/mes_reservations.fxml"); }
    @FXML public void logout()       throws Exception { Session.logout(); SceneRouter.goTo("/com/souhail/events/view/login.fxml"); }
}
