package net.hypixel.dev.runner;

import net.hypixel.config.master.DBConfig;

import javax.swing.*;
import java.awt.event.ItemEvent;
import java.io.File;

public class RunnerConfigPanel {
    private JFrame window;

    public static void main(String[] args) {
        new RunnerConfigPanel(new File("test"));
    }

    public RunnerConfigPanel(File dir) {
        this.window = new JFrame("Setup");

        this.window.setSize(500, 500);
        this.window.setVisible(true);

        page1();
    }

    private void page1() {
        JPanel page = new JPanel();

        JPanel dbTypePanel = new JPanel();
        dbTypePanel.add(new JLabel("Database Type:"));
        JComboBox<DBConfig.DBType> dbTypeSelector = new JComboBox<>(DBConfig.DBType.values());
        dbTypeSelector.setSelectedItem(DBConfig.DBType.FLATFILE);
        dbTypePanel.add(dbTypeSelector);
        page.add(dbTypePanel);

        JPanel dbHostPanel = new JPanel();
        JPanel dbHostIpPanel = new JPanel();
        dbHostIpPanel.add(new JLabel("IP:"));
        JTextField dbHostIpInput = new JTextField(15);
        dbHostIpPanel.add(dbHostIpInput);
        dbHostPanel.add(dbHostIpPanel);

        dbHostPanel.setVisible(false);
        page.add(dbHostPanel);

        JPanel mongoConfigPanel = new JPanel();


        dbTypeSelector.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                dbHostPanel.setVisible(e.getItem() != DBConfig.DBType.FLATFILE);
            }
        });

        JButton button = new JButton("Next");
        button.addActionListener(e -> page2());
        page.add(button);

        updatePane(page);
    }

    private void page2() {
        JPanel page = new JPanel();
        page.add(new JLabel("Success!"));

        updatePane(page);
    }

    private void updatePane(JPanel newPanel) {
        this.window.getContentPane().removeAll();
        this.window.getContentPane().add(newPanel);
        this.window.validate();
    }
}
