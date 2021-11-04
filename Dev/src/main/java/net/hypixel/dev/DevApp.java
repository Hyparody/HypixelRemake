package net.hypixel.dev;

import javax.swing.*;
import java.awt.*;

public class DevApp {

    public static void main(String[] args) {
        JFrame window = new JFrame("HyParody Dev App");
        window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel panel = new JPanel();
        window.setContentPane(panel);
        JLabel label = new JLabel("Select an action");
        label.setForeground(Color.WHITE);
        panel.add(label);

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

        //Set panel to dark gray.
        panel.setBackground(Color.DARK_GRAY.darker());

        //Set the panel button to be that colour, and change the text colour.
        createMapFile.setBackground(Color.DARK_GRAY);
        createMapFile.setForeground(Color.WHITE);

        //Get rid of borders on the button and on the text in the button.
        createMapFile.setBorderPainted(false);
        createMapFile.setFocusPainted(false);
    }
}
