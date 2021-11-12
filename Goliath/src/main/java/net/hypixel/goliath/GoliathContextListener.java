package net.hypixel.goliath;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

public class GoliathContextListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent servletContextEvent) {
        new GoliathMain().startup();
    }

    @Override
    public void contextDestroyed(ServletContextEvent servletContextEvent) {
        GoliathMain.instance.shutdown();
    }
}
