package com.souhail.events.dao;

import com.souhail.events.config.DBConnection;
import com.souhail.events.model.Evenement;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EvenementDAO {

    public int create(Evenement e) throws SQLException {
        String sql = "INSERT INTO evenements(titre, description, lieu, date_event, prix, capacite, image_path) "
                   + "VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getTitre());
            ps.setString(2, e.getDescription());
            ps.setString(3, e.getLieu());
            ps.setTimestamp(4, Timestamp.valueOf(e.getDateEvent()));
            ps.setBigDecimal(5, e.getPrix());
            ps.setInt(6, e.getCapacite());
            ps.setString(7, e.getImagePath());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) { e.setId(rs.getInt(1)); return e.getId(); }
            }
        }
        return -1;
    }

    public Optional<Evenement> findById(int id) throws SQLException {
        String sql = "SELECT * FROM evenements WHERE id=?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        }
        return Optional.empty();
    }

    public List<Evenement> findAll() throws SQLException {
        String sql = "SELECT * FROM evenements ORDER BY date_event ASC";
        List<Evenement> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Evenement> findUpcoming() throws SQLException {
        String sql = "SELECT * FROM evenements WHERE date_event >= NOW() ORDER BY date_event ASC";
        List<Evenement> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Evenement> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM evenements WHERE (titre LIKE ? OR lieu LIKE ?) AND date_event >= NOW() "
                   + "ORDER BY date_event ASC";
        List<Evenement> list = new ArrayList<>();
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            String p = "%" + keyword + "%";
            ps.setString(1, p);
            ps.setString(2, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public void update(Evenement e) throws SQLException {
        String sql = "UPDATE evenements SET titre=?, description=?, lieu=?, date_event=?, prix=?, capacite=?, image_path=? "
                   + "WHERE id=?";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setString(1, e.getTitre());
            ps.setString(2, e.getDescription());
            ps.setString(3, e.getLieu());
            ps.setTimestamp(4, Timestamp.valueOf(e.getDateEvent()));
            ps.setBigDecimal(5, e.getPrix());
            ps.setInt(6, e.getCapacite());
            ps.setString(7, e.getImagePath());
            ps.setInt(8, e.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = DBConnection.get().prepareStatement("DELETE FROM evenements WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int placesRestantes(int evenementId) throws SQLException {
        String sql = "SELECT e.capacite - COALESCE(SUM(CASE WHEN r.statut <> 'ANNULEE' THEN r.nb_places ELSE 0 END),0) AS restant "
                   + "FROM evenements e LEFT JOIN reservations r ON r.evenement_id = e.id "
                   + "WHERE e.id = ? GROUP BY e.id, e.capacite";
        try (PreparedStatement ps = DBConnection.get().prepareStatement(sql)) {
            ps.setInt(1, evenementId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("restant");
            }
        }
        return 0;
    }

    public int count() throws SQLException {
        try (PreparedStatement ps = DBConnection.get().prepareStatement("SELECT COUNT(*) FROM evenements");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Evenement map(ResultSet rs) throws SQLException {
        Evenement e = new Evenement();
        e.setId(rs.getInt("id"));
        e.setTitre(rs.getString("titre"));
        e.setDescription(rs.getString("description"));
        e.setLieu(rs.getString("lieu"));
        Timestamp d = rs.getTimestamp("date_event");
        if (d != null) e.setDateEvent(d.toLocalDateTime());
        BigDecimal prix = rs.getBigDecimal("prix");
        e.setPrix(prix == null ? BigDecimal.ZERO : prix);
        e.setCapacite(rs.getInt("capacite"));
        e.setImagePath(rs.getString("image_path"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) e.setCreatedAt(ts.toLocalDateTime());
        return e;
    }
}
