package net.hypixel.dev;

import javax.swing.*;

public class DevApp {

    public static void main(String[] args) {
        JFrame window = new JFrame("HyParody Dev App");
        JPanel panel = new JPanel();
        window.add(panel);

        panel.add(new JLabel("Select an action:"));

        JButton createMapFile = new JButton("Create Map");
        createMapFile.addActionListener(e -> {
            window.setVisible(false);
            window.dispose();
            DevMapCreator.openWindow();
        });
        panel.add(createMapFile);

        window.setSize(150, 300);
        window.setResizable(false);

        window.setVisible(true);
    }
}
