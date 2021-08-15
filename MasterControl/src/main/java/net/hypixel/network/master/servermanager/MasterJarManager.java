package net.hypixel.network.master.servermanager;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MasterJarManager {
    private final Map<String, byte[]> loadedJars = new ConcurrentHashMap<>();

    private WatchService watcher;

    public MasterJarManager() {
        try {
            this.watcher = FileSystems.getDefault().newWatchService();

            File dir = new File("servermanager");
            if (!dir.exists()) dir.mkdirs();

            Path dirPath = dir.toPath();

            dirPath.register(watcher,
                    StandardWatchEventKinds.ENTRY_CREATE,
                    StandardWatchEventKinds.ENTRY_MODIFY,
                    StandardWatchEventKinds.ENTRY_MODIFY
            );

            new Thread(() -> {
                while (true) {
                    WatchKey key;
                    try {
                        key = watcher.take();
                    } catch (InterruptedException ex) {
                        return;
                    }

                    for (WatchEvent<?> event : key.pollEvents()) {
                        WatchEvent.Kind<?> kind = event.kind();

                        if (kind == StandardWatchEventKinds.OVERFLOW) {
                            continue;
                        }

                        @SuppressWarnings("unchecked")
                        WatchEvent<Path> ev = (WatchEvent<Path>) event;

                        Path fileName = ev.context();
                        System.out.println(fileName.toString());

                        Path child = dirPath.resolve(fileName);

                        File file = child.toFile();
                        if (file.isDirectory()) continue; // I think watcher is deep already

                        if (file.getName().endsWith(".jar")) {
                            // TODO: get path and then update jar
                        }
                    }
                }
            }).start();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Could not create WatchService, file changes will not be pushed out.");
        }
    }

    public byte[] getJar(String path) {
        if (loadedJars.containsKey(path)) return loadedJars.get(path);

        File file = new File("servermanager/" + path + ".jar");
        if (!file.exists())
            throw new IllegalStateException("Could not find jar at: " + path);

        reloadJar(path);
        return loadedJars.get(path);
    }

    public void reloadJar(String path) {
        File file = new File("servermanager/" + path + ".jar");
        if (!file.exists())
            throw new IllegalStateException("Could not find jar at: " + path);

        try (FileInputStream is = new FileInputStream(file)) {
            byte[] bytes = is.readAllBytes();
            loadedJars.put(path, bytes);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
