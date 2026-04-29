package com.souhail.events.dao;

import com.souhail.events.config.DBConnection;
import com.souhail.events.model.Reservation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Optional;

public class ReservationDAO {

    public int create(Reservation r) throws SQLException {
        String sql = "INSERT INTO reservations(user_id, evenement_id, nb_places, statut, stripe_payment_id) "
                   + "VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getUserId());
            ps.setInt(2, r.getEvenementId());
            ps.setInt(3, r.getNbPlaces());
            ps.setString(4, r.getStatut() == null ? "EN_ATTENTE" : r.getStatut());
            ps.setString(5, r.getStripePaymentId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { r.setId(rs.getInt(1)); return r.getId(); }
            }
        }
        return -1;
    }

    public Optional<Reservation> findById(int id) throws SQLException {
        String sql = baseJoinSql() + " WHERE r.id = ?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapJoined(rs));
            }
        }
        return Optional.empty();
    }

    /** Jointure CRUD exigee par le cahier des charges : reservation + user + evenement. */
    public List<Reservation> findAllWithUserAndEvent() throws SQLException {
        String sql = baseJoinSql() + " ORDER BY r.date_reservation DESC";
        List<Reservation> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapJoined(rs));
        }
        return list;
    }

    public List<Reservation> findByUser(int userId) throws SQLException {
        String sql = baseJoinSql() + " WHERE r.user_id = ? ORDER BY r.date_reservation DESC";
        List<Reservation> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapJoined(rs));
            }
        }
        return list;
    }

    public List<Reservation> findByStatut(String statut) throws SQLException {
        String sql = baseJoinSql() + " WHERE r.statut = ? ORDER BY r.date_reservation DESC";
        List<Reservation> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, statut);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapJoined(rs));
            }
        }
        return list;
    }

    public void updateStatut(int reservationId, String statut, String stripePaymentId) throws SQLException {
        String sql = "UPDATE reservations SET statut=?, stripe_payment_id=? WHERE id=?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setString(2, stripePaymentId);
            ps.setInt(3, reservationId);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.get().prepareStatement("DELETE FROM reservations WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (PreparedStatement ps = DBConnection.get().prepareStatement("SELECT COUNT(*) FROM reservations");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public java.math.BigDecimal chiffreAffaires() throws SQLException {
        String sql = "SELECT COALESCE(SUM(r.nb_places * e.prix),0) "
                   + "FROM reservations r JOIN evenements e ON e.id = r.evenement_id "
                   + "WHERE r.statut='PAYEE'";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : java.math.BigDecimal.ZERO;
        }
    }

    /** Reservations par mois (12 derniers mois) pour LineChart. */
    public Map<String,Integer> reservationsParMois() throws SQLException {
        String sql = "SELECT DATE_FORMAT(date_reservation,'%Y-%m') mois, COUNT(*) nb "
                   + "FROM reservations WHERE date_reservation >= DATE_SUB(NOW(), INTERVAL 12 MONTH) "
                   + "GROUP BY mois ORDER BY mois";
        Map<String,Integer> out = new LinkedHashMap<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.put(rs.getString("mois"), rs.getInt("nb"));
        }
        return out;
    }

    /** Top 5 evenements pour BarChart. */
    public Map<String,Integer> top5Evenements() throws SQLException {
        String sql = "SELECT e.titre, COALESCE(SUM(r.nb_places),0) nb "
                   + "FROM evenements e LEFT JOIN reservations r ON r.evenement_id=e.id AND r.statut<>'ANNULEE' "
                   + "GROUP BY e.id, e.titre ORDER BY nb DESC LIMIT 5";
        Map<String,Integer> out = new LinkedHashMap<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.put(rs.getString("titre"), rs.getInt("nb"));
        }
        return out;
    }

    /** Repartition statuts pour PieChart. */
    public Map<String,Integer> repartitionStatuts() throws SQLException {
        String sql = "SELECT statut, COUNT(*) nb FROM reservations GROUP BY statut";
        Map<String,Integer> out = new LinkedHashMap<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.put(rs.getString("statut"), rs.getInt("nb"));
        }
        return out;
    }

    private String baseJoinSql() {
        return "SELECT r.id, r.user_id, r.evenement_id, r.nb_places, r.statut, r.stripe_payment_id, r.date_reservation, "
             + "       u.nom AS user_nom, u.email AS user_email, "
             + "       e.titre AS event_titre, e.date_event AS event_date, e.prix AS event_prix "
             + "FROM reservations r "
             + "JOIN users u ON u.id = r.user_id "
             + "JOIN evenements e ON e.id = r.evenement_id";
    }

    private Reservation mapJoined(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setUserId(rs.getInt("user_id"));
        r.setEvenementId(rs.getInt("evenement_id"));
        r.setNbPlaces(rs.getInt("nb_places"));
        r.setStatut(rs.getString("statut"));
        r.setStripePaymentId(rs.getString("stripe_payment_id"));
        Timestamp d = rs.getTimestamp("date_reservation");
        if (d != null) r.setDateReservation(d.toLocalDateTime());
        r.setUserNom(rs.getString("user_nom"));
        r.setUserEmail(rs.getString("user_email"));
        r.setEvenementTitre(rs.getString("event_titre"));
        Timestamp ed = rs.getTimestamp("event_date");
        if (ed != null) r.setEvenementDate(ed.toLocalDateTime());
        r.setEvenementPrix(rs.getBigDecimal("event_prix"));
        return r;
    }
}
