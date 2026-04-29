package com.souhail.events.service;

import com.souhail.events.dao.UserDAO;
import com.souhail.events.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public User register(String nom, String email, String plainPassword, String telephone) throws SQLException {
        if (userDAO.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Un compte existe deja avec cet email.");
        }
        User u = new User();
        u.setNom(nom);
        u.setEmail(email);
        u.setPasswordHash(BCrypt.hashpw(plainPassword, BCrypt.gensalt(10)));
        u.setRole("CLIENT");
        u.setTelephone(telephone);
        userDAO.create(u);
        return u;
    }

    public Optional<User> login(String email, String plainPassword) throws SQLException {
        Optional<User> opt = userDAO.findByEmail(email);
        if (opt.isEmpty()) return Optional.empty();
        User u = opt.get();
        if (BCrypt.checkpw(plainPassword, u.getPasswordHash())) return Optional.of(u);
        return Optional.empty();
    }

    public void changePassword(int userId, String newPlain) throws SQLException {
        userDAO.updatePassword(userId, BCrypt.hashpw(newPlain, BCrypt.gensalt(10)));
    }
}
