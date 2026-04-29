package com.souhail.events.service;

import com.souhail.events.dao.EvenementDAO;
import com.souhail.events.dao.ReservationDAO;
import com.souhail.events.dao.UserDAO;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Map;

public class StatsService {

    private final UserDAO userDAO = new UserDAO();
    private final EvenementDAO evenementDAO = new EvenementDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();

    public int nbClients()      throws SQLException { return userDAO.countClients(); }
    public int nbEvenements()   throws SQLException { return evenementDAO.count(); }
    public int nbReservations() throws SQLException { return reservationDAO.count(); }
    public BigDecimal chiffreAffaires() throws SQLException { return reservationDAO.chiffreAffaires(); }

    public Map<String,Integer> reservationsParMois()  throws SQLException { return reservationDAO.reservationsParMois(); }
    public Map<String,Integer> top5Evenements()       throws SQLException { return reservationDAO.top5Evenements(); }
    public Map<String,Integer> repartitionStatuts()   throws SQLException { return reservationDAO.repartitionStatuts(); }
}
