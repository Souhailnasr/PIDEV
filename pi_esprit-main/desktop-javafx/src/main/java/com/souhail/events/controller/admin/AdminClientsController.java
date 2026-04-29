package com.souhail.events.controller.admin;

import com.souhail.events.dao.UserDAO;
import com.souhail.events.model.User;
import com.souhail.events.service.AuthService;
import com.souhail.events.util.SceneRouter;
import com.souhail.events.util.Session;
import com.souhail.events.util.Validators;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class AdminClientsController {

    @FXML private TableView<User> table;
    @FXML private TableColumn<User,Number> colId;
    @FXML private TableColumn<User,String> colNom;
    @FXML private TableColumn<User,String> colEmail;
    @FXML private TableColumn<User,String> colTel;
    @FXML private TableColumn<User,String> colDate;

    @FXML private TextField nomField, emailField, telField, searchField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final UserDAO userDAO = new UserDAO();
    private final AuthService authService = new AuthService();
    private final ObservableList<User> items = FXCollections.observableArrayList();
    private User selected;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getId()));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getCreatedAt() == null ? "" : d.getValue().getCreatedAt().toLocalDate().toString()));
        table.setItems(items);
        table.getSelectionModel().selectedItemProperty().addListener((obs,o,n) -> fillForm(n));
        reload();
    }

    private void reload() {
        try { items.setAll(userDAO.findAllClients()); errorLabel.setText(""); }
        catch (Exception e) { errorLabel.setText(e.getMessage()); }
    }

    private void fillForm(User u) {
        selected = u;
        if (u == null) { clearForm(); return; }
        nomField.setText(u.getNom());
        emailField.setText(u.getEmail());
        telField.setText(u.getTelephone());
        passwordField.setText("");
    }

    private void clearForm() {
        selected = null;
        nomField.clear(); emailField.clear(); telField.clear(); passwordField.clear();
        errorLabel.setText("");
    }

    @FXML public void onNew() { table.getSelectionModel().clearSelection(); clearForm(); }

    @FXML public void onSave() {
        errorLabel.setText("");
        if (!Validators.isNotBlank(nomField.getText())) { errorLabel.setText("Nom requis."); return; }
        if (!Validators.isEmail(emailField.getText()))  { errorLabel.setText("Email invalide."); return; }

        try {
            if (selected == null) {
                if (!Validators.isStrongPassword(passwordField.getText())) {
                    errorLabel.setText("Mot de passe fort requis pour un nouveau client.");
                    return;
                }
                authService.register(nomField.getText().trim(), emailField.getText().trim(),
                    passwordField.getText(), telField.getText().trim());
            } else {
                selected.setNom(nomField.getText().trim());
                selected.setEmail(emailField.getText().trim());
                selected.setTelephone(telField.getText().trim());
                userDAO.update(selected);
                if (Validators.isStrongPassword(passwordField.getText())) {
                    authService.changePassword(selected.getId(), passwordField.getText());
                }
            }
            reload();
            clearForm();
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML public void onDelete() {
        if (selected == null) { errorLabel.setText("Aucun client selectionne."); return; }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer le client " + selected.getNom() + " ?", ButtonType.YES, ButtonType.NO);
        a.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> {
            try { userDAO.delete(selected.getId()); reload(); clearForm(); }
            catch (Exception e) { errorLabel.setText(e.getMessage()); }
        });
    }

    @FXML public void onSearch() {
        try {
            String k = searchField.getText();
            if (k == null || k.isBlank()) items.setAll(userDAO.findAllClients());
            else items.setAll(userDAO.searchClients(k));
        } catch (Exception e) { errorLabel.setText(e.getMessage()); }
    }

    @FXML public void goDashboard()    throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/dashboard.fxml"); }
    @FXML public void goClients()      throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/clients.fxml"); }
    @FXML public void goEvenements()   throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/evenements.fxml"); }
    @FXML public void goReservations() throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/reservations.fxml"); }
    @FXML public void logout()         throws Exception { Session.logout(); SceneRouter.goTo("/com/souhail/events/view/login.fxml"); }
}
