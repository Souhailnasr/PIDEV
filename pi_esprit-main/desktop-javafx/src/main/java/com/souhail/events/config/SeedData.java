package com.souhail.events.config;

import com.souhail.events.dao.UserDAO;
import com.souhail.events.model.User;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Cree un compte ADMIN par defaut au 1er lancement si aucun n'existe.
 * Identifiants demo : admin@souhail.com / Admin123!
 */
public final class SeedData {

    private static final String DEFAULT_ADMIN_EMAIL = "admin@souhail.com";
    private static final String DEFAULT_ADMIN_PWD   = "Admin123!";

    private SeedData() {}

    public static void run() {
        try {
            UserDAO dao = new UserDAO();
            if (dao.findByEmail(DEFAULT_ADMIN_EMAIL).isPresent()) return;
            User admin = new User();
            admin.setNom("Administrateur");
            admin.setEmail(DEFAULT_ADMIN_EMAIL);
            admin.setPasswordHash(BCrypt.hashpw(DEFAULT_ADMIN_PWD, BCrypt.gensalt(10)));
            admin.setRole("ADMIN");
            dao.create(admin);
            System.out.println("[SEED] Compte admin cree : " + DEFAULT_ADMIN_EMAIL + " / " + DEFAULT_ADMIN_PWD);
        } catch (Exception e) {
            System.err.println("[SEED] Impossible de creer l'admin par defaut : " + e.getMessage());
        }
    }
}
