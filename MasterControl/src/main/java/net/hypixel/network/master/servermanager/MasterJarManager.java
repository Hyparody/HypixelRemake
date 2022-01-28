package net.hypixel.network.master.servermanager;

import net.hypixel.network.master.MasterControl;
import net.hypixel.util.FileUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MasterJarManager {
    private final Map<String, byte[]> loadedJars = new ConcurrentHashMap<>();

    private WatchService watcher;

    private Thread watcherThread;

    public MasterJarManager() {
        pullUpdates();

        try {
            this.watcher = FileSystems.getDefault().newWatchService();

            File dir = new File("servermanager");
            if (!dir.exists()) dir.mkdirs();

            Path dirPath = dir.toPath();

            dirPath.register(watcher,
                    StandardWatchEventKinds.ENTRY_CREATE,
                    StandardWatchEventKinds.ENTRY_MODIFY,
                    StandardWatchEventKinds.ENTRY_DELETE
            );

            this.watcherThread = new Thread(() -> {
                while (true) {
                    WatchKey key;
                    try {
                        key = watcher.take();
                    } catch (InterruptedException ex) {
                        return;
                    }

                    for (WatchEvent<?> event : key.pollEvents()) {
                        System.out.println("Received event!");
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
                        reloadJar(fileName.toString(), file);
                    }
                }
            });
            this.watcherThread.start();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Could not create WatchService, file changes will not be pushed out.");
        }
    }

    public void pullUpdates() {
        // ServerManager
        pullUpdate("ServerManager", "servermanager");

        // MapEdit
        pullUpdate("MapEdit", "map_edit");

        // Cores
        pullUpdate("GameManager", "core/gamemanager");
        pullUpdate("Proxy", "core/proxy");

        // Minigames
        pullUpdate("BedWars", "games/bedwars");
    }
    private void pullUpdate(String src, String dest) {
        File srcFile = new File(MasterControl.getInstance().sourceFile, src + "-1.0-SNAPSHOT.jar");
        File destFile = new File("servermanager/" + dest + ".jar");

        if (FileUtil.compare(srcFile, destFile)) return;
        FileUtil.copyFile(srcFile, destFile);

        reloadJar(dest);
    }

    public byte[] getJar(String path) {
        if (loadedJars.containsKey(path)) return loadedJars.get(path);

        File file = new File("servermanager/" + path + ".jar");
        if (!file.exists())
            return null;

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

    private void reloadJar(String path, File file) {
        if (file.isDirectory()) {
            List<String> fileList = new ArrayList<>();
            File[] files = file.listFiles();
            assert files != null;
            for (File f : files) {
                Path relative = file.toPath().relativize(f.toPath());
                System.out.println("Relative path: " + relative.toString());
                reloadJar(path + "/" + relative.toString(), f);
            }
        } else if (file.getName().endsWith(".jar")) {
            if (!file.exists()) {
                loadedJars.entrySet().removeIf(ent -> ent.getKey().startsWith(path));
            }
            System.out.println(path.substring(0, path.length() - 4));
        }
    }

    public void end() {
        try {
            this.watcherThread.stop();
            this.watcher.close();
        } catch(IOException e) {
            e.printStackTrace();
        }
    }
}
