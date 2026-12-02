package com.inventory.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        HibernateUtil.init();

        System.out.println(
                "Inventory application started. Hibernate initialized."
        );
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        HibernateUtil.shutdown();

        System.out.println(
                "Inventory application stopped. Hibernate closed."
        );
    }
}
