package com.souhail.events.controller.auth;

import com.souhail.events.model.User;
import com.souhail.events.service.AuthService;
import com.souhail.events.util.SceneRouter;
import com.souhail.events.util.Session;
import com.souhail.events.util.Validators;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.Optional;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void handleLogin() {
        errorLabel.setText("");
        String email = emailField.getText();
        String pwd = passwordField.getText();

        if (!Validators.isEmail(email)) {
            errorLabel.setText("Email invalide.");
            return;
        }
        if (!Validators.isNotBlank(pwd)) {
            errorLabel.setText("Mot de passe requis.");
            return;
        }

        try {
            Optional<User> u = authService.login(email, pwd);
            if (u.isEmpty()) {
                errorLabel.setText("Identifiants incorrects.");
                return;
            }
            Session.setCurrentUser(u.get());
            if (Session.isAdmin()) {
                SceneRouter.goTo("/com/souhail/events/view/admin/dashboard.fxml");
            } else {
                SceneRouter.goTo("/com/souhail/events/view/client/home.fxml");
            }
        } catch (Exception e) {
            errorLabel.setText("Erreur: " + e.getMessage());
        }
    }

    @FXML
    public void goToRegister() {
        try { SceneRouter.goTo("/com/souhail/events/view/register.fxml"); }
        catch (Exception e) { errorLabel.setText("Erreur: " + e.getMessage()); }
    }
}
