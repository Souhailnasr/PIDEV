package com.souhail.events.controller.admin;

import com.souhail.events.service.StatsService;
import com.souhail.events.util.SceneRouter;
import com.souhail.events.util.Session;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;

public class AdminDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label nbClientsLabel;
    @FXML private Label nbEvenementsLabel;
    @FXML private Label nbReservationsLabel;
    @FXML private Label caLabel;
    @FXML private LineChart<String, Number> lineChart;
    @FXML private BarChart<String, Number> barChart;
    @FXML private PieChart pieChart;

    private final StatsService stats = new StatsService();

    @FXML
    public void initialize() {
        if (Session.getCurrentUser() != null) {
            welcomeLabel.setText("Bonjour " + Session.getCurrentUser().getNom());
        }
        refresh();
    }

    private void refresh() {
        try {
            nbClientsLabel.setText(String.valueOf(stats.nbClients()));
            nbEvenementsLabel.setText(String.valueOf(stats.nbEvenements()));
            nbReservationsLabel.setText(String.valueOf(stats.nbReservations()));
            caLabel.setText(NumberFormat.getCurrencyInstance(Locale.FRANCE).format(stats.chiffreAffaires()));

            XYChart.Series<String, Number> serieMois = new XYChart.Series<>();
            serieMois.setName("Reservations");
            for (Map.Entry<String,Integer> e : stats.reservationsParMois().entrySet()) {
                serieMois.getData().add(new XYChart.Data<>(e.getKey(), e.getValue()));
            }
            lineChart.getData().setAll(java.util.List.of(serieMois));

            XYChart.Series<String, Number> serieTop = new XYChart.Series<>();
            serieTop.setName("Places reservees");
            for (Map.Entry<String,Integer> e : stats.top5Evenements().entrySet()) {
                serieTop.getData().add(new XYChart.Data<>(e.getKey(), e.getValue()));
            }
            barChart.getData().setAll(java.util.List.of(serieTop));

            pieChart.setData(FXCollections.observableArrayList());
            for (Map.Entry<String,Integer> e : stats.repartitionStatuts().entrySet()) {
                pieChart.getData().add(new PieChart.Data(e.getKey() + " (" + e.getValue() + ")", e.getValue()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML public void goClients()      throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/clients.fxml"); }
    @FXML public void goEvenements()   throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/evenements.fxml"); }
    @FXML public void goReservations() throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/reservations.fxml"); }
    @FXML public void goDashboard()    throws Exception { SceneRouter.goTo("/com/souhail/events/view/admin/dashboard.fxml"); }
    @FXML public void logout()         throws Exception { Session.logout(); SceneRouter.goTo("/com/souhail/events/view/login.fxml"); }
}
