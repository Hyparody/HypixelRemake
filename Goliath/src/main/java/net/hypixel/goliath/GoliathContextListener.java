package net.hypixel.goliath;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import java.io.File;
import java.io.IOException;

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
