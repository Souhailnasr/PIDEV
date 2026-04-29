package com.souhail.events.controller.auth;

import com.souhail.events.service.AuthService;
import com.souhail.events.util.SceneRouter;
import com.souhail.events.util.Validators;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {

    @FXML private TextField nomField;
    @FXML private TextField emailField;
    @FXML private TextField telField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;
    @FXML private Label errorLabel;
    @FXML private Label successLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void handleRegister() {
        errorLabel.setText("");
        successLabel.setText("");

        if (!Validators.isNotBlank(nomField.getText())) { errorLabel.setText("Nom requis."); return; }
        if (!Validators.isEmail(emailField.getText()))  { errorLabel.setText("Email invalide."); return; }
        if (!Validators.isStrongPassword(passwordField.getText())) {
            errorLabel.setText("Mot de passe >= 8 caracteres, 1 majuscule et 1 chiffre.");
            return;
        }
        if (!passwordField.getText().equals(confirmField.getText())) {
            errorLabel.setText("Les mots de passe ne correspondent pas.");
            return;
        }

        try {
            authService.register(
                nomField.getText().trim(),
                emailField.getText().trim(),
                passwordField.getText(),
                telField.getText().trim()
            );
            successLabel.setText("Compte cree. Connecte-toi.");
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
        } catch (Exception e) {
            errorLabel.setText("Erreur: " + e.getMessage());
        }
    }

    @FXML
    public void goToLogin() {
        try { SceneRouter.goTo("/com/souhail/events/view/login.fxml"); }
        catch (Exception e) { errorLabel.setText("Erreur: " + e.getMessage()); }
    }
}
