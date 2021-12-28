package net.hypixel.dev.runner;

import javax.swing.*;
import java.io.File;

public class RunnerPanel {
    private JFrame window;

    private JTabbedPane tabbedPane;

    public RunnerPanel(File dir) {
        this.window = new JFrame("HyParody Runner");
        window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        this.tabbedPane = new JTabbedPane();

        JPanel homePanel = new JPanel();
        tabbedPane.add("Home", homePanel);



        window.add(tabbedPane);
        window.setSize(1000, 750);
        window.setVisible(true);
        window.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
}
