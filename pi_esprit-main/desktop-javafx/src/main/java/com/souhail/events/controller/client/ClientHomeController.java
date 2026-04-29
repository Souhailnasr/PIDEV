package com.souhail.events.controller.client;

import com.souhail.events.dao.EvenementDAO;
import com.souhail.events.model.Evenement;
import com.souhail.events.util.SceneRouter;
import com.souhail.events.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ClientHomeController {

    @FXML private Label welcomeLabel;
    @FXML private TableView<Evenement> table;
    @FXML private TableColumn<Evenement,Number> colId;
    @FXML private TableColumn<Evenement,String> colTitre;
    @FXML private TableColumn<Evenement,String> colLieu;
    @FXML private TableColumn<Evenement,String> colDate;
    @FXML private TableColumn<Evenement,String> colPrix;
    @FXML private TableColumn<Evenement,Number> colPlaces;
    @FXML private TextField searchField;
    @FXML private Label errorLabel;

    private final EvenementDAO dao = new EvenementDAO();
    private final ObservableList<Evenement> items = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        if (Session.getCurrentUser() != null) welcomeLabel.setText("Bonjour " + Session.getCurrentUser().getNom());
        colId.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getId()));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colLieu.setCellValueFactory(new PropertyValueFactory<>("lieu"));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getDateEvent() == null ? "" : d.getValue().getDateEvent().toString().replace('T',' ')));
        colPrix.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getPrix() == null ? "0" : d.getValue().getPrix().toPlainString() + " EUR"));
        colPlaces.setCellValueFactory(d -> {
            try { return new javafx.beans.property.SimpleIntegerProperty(dao.placesRestantes(d.getValue().getId())); }
            catch (Exception e) { return new javafx.beans.property.SimpleIntegerProperty(0); }
        });
        table.setItems(items);
        reload();
    }

    private void reload() {
        try { items.setAll(dao.findUpcoming()); errorLabel.setText(""); }
        catch (Exception e) { errorLabel.setText(e.getMessage()); }
    }

    @FXML public void onSearch() {
        try {
            String k = searchField.getText();
            if (k == null || k.isBlank()) items.setAll(dao.findUpcoming());
            else items.setAll(dao.search(k));
        } catch (Exception e) { errorLabel.setText(e.getMessage()); }
    }

    @FXML public void onReserver() {
        Evenement sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { errorLabel.setText("Selectionnez un evenement."); return; }
        try {
            ClientReservationController.targetEvent = sel;
            SceneRouter.goTo("/com/souhail/events/view/client/reservation.fxml");
        } catch (Exception e) { errorLabel.setText(e.getMessage()); }
    }

    @FXML public void goHome()       throws Exception { SceneRouter.goTo("/com/souhail/events/view/client/home.fxml"); }
    @FXML public void goMesResas()   throws Exception { SceneRouter.goTo("/com/souhail/events/view/client/mes_reservations.fxml"); }
    @FXML public void logout()       throws Exception { Session.logout(); SceneRouter.goTo("/com/souhail/events/view/login.fxml"); }
}
