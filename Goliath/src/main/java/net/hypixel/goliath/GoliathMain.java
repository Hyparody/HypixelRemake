package net.hypixel.goliath;

import net.hypixel.config.GoliathConfig;
import net.hypixel.goliath.account.GoliathAccountManager;
import net.hypixel.network.base.connection.packet.goliath.request.RequestIdentifyGoliath;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;

public class GoliathMain {
    public Logger logger = LoggerFactory.getLogger("GoliathMain");

    public static GoliathMain instance;

    public GoliathConfig config;

    public GoliathMasterConnection connection;
    public GoliathAccountManager accountManager;

    public GoliathMain() {
        instance = this;
    }

    public void startup() {
        logger.debug("Starting up...");
        File configFile = new File("config.json");
        if (!configFile.exists()) throw new IllegalStateException("No config.json found!");
        // Load the config before calling super.onEnable, since it is required
        this.config = GoliathConfig.fromFile(configFile);
        logger.debug("Config loaded!");

        logger.debug("Creating MasterControl connection...");
        this.connection = new GoliathMasterConnection();
        this.connection.init(this.config);
        try {
            this.connection.connect();
        } catch (Exception e) {
            logger.error("Error while connecting:", e);
            return;
        }
        logger.debug("Connection established");

        this.connection.request(new RequestIdentifyGoliath());

        this.connection.autoPoll();

        logger.debug("Loading accounts...");
        accountManager = new GoliathAccountManager();
        try {
            // Load from the accounts folder.
            File folder = new File("accounts");
            folder.mkdirs();
            accountManager.loadAccounts(folder);
            logger.debug(accountManager.getAccounts().size() + " accounts loaded!");
        } catch (IOException e) {
            logger.error("Error while loading accounts:", e);
        }
    }

    public void shutdown() {
        // Save accounts.
        try {
            accountManager.saveAccounts(new File("accounts"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
