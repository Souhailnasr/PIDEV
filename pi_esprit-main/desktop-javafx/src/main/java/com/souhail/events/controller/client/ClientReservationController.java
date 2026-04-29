package com.souhail.events.controller.client;

import com.souhail.events.config.StripeConfig;
import com.souhail.events.dao.EvenementDAO;
import com.souhail.events.dao.ReservationDAO;
import com.souhail.events.model.Evenement;
import com.souhail.events.model.Reservation;
import com.souhail.events.service.PaymentService;
import com.souhail.events.util.SceneRouter;
import com.souhail.events.util.Validators;
import com.stripe.model.checkout.Session;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.math.BigDecimal;

public class ClientReservationController {

    /** Evenement selectionne transmis depuis ClientHomeController. */
    public static Evenement targetEvent;

    @FXML private Label titreLabel, lieuLabel, dateLabel, prixLabel, placesLabel, errorLabel, totalLabel;
    @FXML private TextField nbPlacesField;

    private final EvenementDAO evDao = new EvenementDAO();
    private final ReservationDAO resaDao = new ReservationDAO();
    private final PaymentService paymentService = new PaymentService();

    @FXML
    public void initialize() {
        if (targetEvent == null) return;
        titreLabel.setText(targetEvent.getTitre());
        lieuLabel.setText(targetEvent.getLieu());
        dateLabel.setText(targetEvent.getDateEvent() == null ? "" : targetEvent.getDateEvent().toString().replace('T',' '));
        prixLabel.setText(targetEvent.getPrix().toPlainString() + " EUR");
        try { placesLabel.setText(evDao.placesRestantes(targetEvent.getId()) + " places restantes"); }
        catch (Exception e) { placesLabel.setText("?"); }
        nbPlacesField.setText("1");
        updateTotal();
        nbPlacesField.textProperty().addListener((o,a,b) -> updateTotal());
    }

    private void updateTotal() {
        try {
            int n = Integer.parseInt(nbPlacesField.getText().trim());
            BigDecimal total = targetEvent.getPrix().multiply(BigDecimal.valueOf(n));
            totalLabel.setText(total.toPlainString() + " EUR");
        } catch (Exception e) { totalLabel.setText("-"); }
    }

    @FXML
    public void onConfirmer() {
        errorLabel.setText("");
        if (!Validators.isPositiveInt(nbPlacesField.getText())) {
            errorLabel.setText("Nombre de places invalide.");
            return;
        }
        int nb = Integer.parseInt(nbPlacesField.getText().trim());

        try {
            int restant = evDao.placesRestantes(targetEvent.getId());
            if (nb > restant) {
                errorLabel.setText("Seulement " + restant + " places disponibles.");
                return;
            }

            Reservation r = new Reservation();
            r.setUserId(com.souhail.events.util.Session.getCurrentUser().getId());
            r.setEvenementId(targetEvent.getId());
            r.setNbPlaces(nb);
            r.setStatut("EN_ATTENTE");
            resaDao.create(r);

            if (targetEvent.getPrix().signum() == 0) {
                resaDao.updateStatut(r.getId(), "PAYEE", null);
                SceneRouter.goTo("/com/souhail/events/view/client/mes_reservations.fxml");
                return;
            }

            if (!StripeConfig.isConfigured()) {
                errorLabel.setText("Stripe non configure. Reservation enregistree en attente.");
                return;
            }

            Session checkout = paymentService.createCheckoutSession(targetEvent, nb, r.getId());
            openStripeWebview(checkout.getUrl(), r.getId(), checkout.getId());
        } catch (Exception e) {
            errorLabel.setText("Erreur: " + e.getMessage());
        }
    }

    private void openStripeWebview(String url, int reservationId, String sessionId) {
        WebView web = new WebView();
        web.getEngine().load(url);

        Stage dlg = new Stage();
        dlg.initOwner(SceneRouter.stage());
        dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.setTitle("Paiement securise - Stripe");
        dlg.setScene(new Scene(new VBox(web), 900, 700));

        ChangeListener<String> urlListener = (obs, oldU, newU) -> {
            if (newU == null) return;
            if (newU.contains("/success")) {
                Platform.runLater(() -> {
                    try {
                        resaDao.updateStatut(reservationId, "PAYEE", sessionId);
                        dlg.close();
                        SceneRouter.goTo("/com/souhail/events/view/client/mes_reservations.fxml");
                    } catch (Exception e) { errorLabel.setText(e.getMessage()); }
                });
            } else if (newU.contains("/cancel")) {
                Platform.runLater(dlg::close);
            }
        };
        web.getEngine().locationProperty().addListener(urlListener);
        web.getEngine().getLoadWorker().stateProperty().addListener((o,a,b) -> {
            if (b == Worker.State.FAILED) errorLabel.setText("Echec de chargement Stripe.");
        });
        dlg.showAndWait();
    }

    @FXML public void onCancel() {
        try { SceneRouter.goTo("/com/souhail/events/view/client/home.fxml"); }
        catch (Exception e) { errorLabel.setText(e.getMessage()); }
    }

    @FXML public void goHome()       throws Exception { SceneRouter.goTo("/com/souhail/events/view/client/home.fxml"); }
    @FXML public void goMesResas()   throws Exception { SceneRouter.goTo("/com/souhail/events/view/client/mes_reservations.fxml"); }
    @FXML public void logout()       throws Exception { com.souhail.events.util.Session.logout(); SceneRouter.goTo("/com/souhail/events/view/login.fxml"); }
}
