
package com.inventory;

import com.inventory.util.HibernateUtil;
import jakarta.persistence.EntityManagerFactory;

public class App {

    public static void main(String[] args) {

        // EntityManagerFactory Loading Check

        try {

            // Initialize Hibernate
            HibernateUtil.init();

            // Get EntityManagerFactory
            EntityManagerFactory factory =
                    HibernateUtil.getEntityManagerFactory();

            System.out.println(
                    "EntityManagerFactory Loaded Successfully!"
            );

        } catch (Exception ex) {

            ex.printStackTrace();

        } finally {

            // Close EntityManagerFactory
            HibernateUtil.shutdown();
        }

        System.out.println("Hello World!");
    }
}
