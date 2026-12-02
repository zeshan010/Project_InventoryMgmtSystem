package com.inventory.service;

import com.inventory.entity.AppUser;
import com.inventory.entity.UserRole;
import com.inventory.util.HibernateUtil;
import com.inventory.util.LoggedInUser;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import org.mindrot.jbcrypt.BCrypt;

public class AuthService {

    public LoggedInUser login(String username, String password) {
        System.out.println(">>> ===== LOGIN START =====");
        System.out.println(">>> input username=[" + username + "]");
        System.out.println(">>> input password length=" + (password == null ? "null" : password.length()));

        if (username == null || password == null) {
            System.out.println(">>> FAIL: username or password is null");
            return null;
        }

        username = username.trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println(">>> FAIL: username or password empty after trim");
            return null;
        }

        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        try {
            AppUser user = em.createQuery(
                    "SELECT u FROM AppUser u WHERE u.username = :username",
                    AppUser.class
            )
            .setParameter("username", username)
            .getResultStream()
            .findFirst()
            .orElse(null);

            System.out.println(">>> user lookup: " + (user == null ? "NULL (no row found)" : "FOUND"));
            if (user != null) {
                System.out.println(">>>   id=" + user.getId());
                System.out.println(">>>   username=[" + user.getUsername() + "] len=" + user.getUsername().length());
                System.out.println(">>>   active=" + user.isActive());
                System.out.println(">>>   role=" + user.getRole());
                System.out.println(">>>   hashLen=" + user.getPasswordHash().length());
                System.out.println(">>>   hash=[" + user.getPasswordHash() + "]");
            }

            if (user == null || !user.isActive()) {
                System.out.println(">>> FAIL: user null or inactive");
                return null;
            }

            boolean passwordMatches;
            try {
                passwordMatches = BCrypt.checkpw(
                        password,
                        user.getPasswordHash()
                );
            } catch (Throwable t) {
                System.out.println(">>> EXCEPTION inside BCrypt.checkpw: " + t);
                t.printStackTrace();
                return null;
            }

            System.out.println(">>> BCrypt.checkpw result=" + passwordMatches);

            if (!passwordMatches) {
                System.out.println(">>> FAIL: password mismatch");
                return null;
            }

            System.out.println(">>> SUCCESS: login OK for " + user.getUsername());
            return new LoggedInUser(
                    user.getId(),
                    user.getUsername(),
                    user.getRole()
            );

        } catch (Throwable t) {
            System.out.println(">>> EXCEPTION in login(): " + t);
            t.printStackTrace();
            return null;

        } finally {
            em.close();
            System.out.println(">>> ===== LOGIN END =====");
        }
    }

    public boolean hasUsers() {
        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        try {
            Long count = em.createQuery(
                    "SELECT COUNT(u) FROM AppUser u",
                    Long.class
            ).getSingleResult();

            return count > 0;

        } finally {
            em.close();
        }
    }

    public void createFirstAdmin(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Username and password are required.");
        }

        username = username.trim();

        if (username.length() < 3 || username.length() > 50) {
            throw new IllegalArgumentException(
                    "Username must be between 3 and 50 characters."
            );
        }

        if (password.length() < 12) {
            throw new IllegalArgumentException(
                    "Password must be at least 12 characters."
            );
        }

        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Long count = em.createQuery(
                    "SELECT COUNT(u) FROM AppUser u",
                    Long.class
            ).getSingleResult();

            if (count > 0) {
                throw new IllegalStateException(
                        "An administrator has already been created."
                );
            }

            String hash = BCrypt.hashpw(
                    password,
                    BCrypt.gensalt(12)
            );

            System.out.println(">>> createFirstAdmin: generated hash=[" + hash + "]");

            AppUser admin = new AppUser(
                    username,
                    hash,
                    UserRole.ADMIN
            );

            em.persist(admin);
            tx.commit();

            System.out.println(">>> createFirstAdmin: persisted id=" + admin.getId());

        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;

        } finally {
            em.close();
        }
    }
}