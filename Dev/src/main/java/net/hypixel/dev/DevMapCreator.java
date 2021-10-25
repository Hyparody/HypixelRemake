package net.hypixel.dev;

import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.compressors.StandardCompressor;

import javax.swing.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class DevMapCreator {
    public static void openWindow() {
        JFrame window = new JFrame("HyParody Map Creator");
        JPanel panel = new JPanel();
        window.add(panel);

        JPanel namePanel = new JPanel();
        panel.add(namePanel);
        namePanel.add(new JLabel("Map Name:"));
        JTextField nameField = new JTextField(15);
        namePanel.add(nameField);

        JPanel modePanel = new JPanel();
        panel.add(modePanel);
        modePanel.add(new JLabel("Mode (blank for null):"));
        JTextField modeField = new JTextField(18);
        modePanel.add(modeField);

        JPanel filePanel = new JPanel();
        panel.add(filePanel);
        filePanel.add(new JLabel("Map File"));
        JFileChooser fileField = new JFileChooser(new File("./"));
        fileField.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileField.setApproveButtonText("Create Map");
        filePanel.add(fileField);

        fileField.addActionListener(e -> {
            if (e.getActionCommand().equals("CancelSelection")) {
                window.setVisible(false);
                window.dispose();

                DevApp.main(new String[0]);
                return;
            }
            File file = fileField.getSelectedFile();
            if (file == null || !file.exists()) return;
            if (nameField.getText().isEmpty()) return;

            String name = nameField.getText();
            String mode = modeField.getText();
            if (mode.isEmpty()) mode = null;

            byte[] bs;
            try {
                bs = new GravSerializer(new FileInputStream(file)).toByteArray();
            } catch(IOException ex) {
                ex.printStackTrace();
                return;
            }

            JsonMeta meta = new JsonMeta();
            meta.set("mode", mode);
            meta.set("name", name);
            meta.set("data", StandardCompressor.instance.compress(bs));
            meta.set("data_compressed", true);

            GravSerializer ser = new GravSerializer();
            meta.serialize(ser);
            try {
                ser.writeToStream(new FileOutputStream(new File(file.getParentFile(), name.toLowerCase())));
            } catch(IOException ex) {
                ex.printStackTrace();
                return;
            }

            window.setVisible(false);
            window.dispose();
        });

        window.setSize(600, 420);
        window.setVisible(true);
    }
}
