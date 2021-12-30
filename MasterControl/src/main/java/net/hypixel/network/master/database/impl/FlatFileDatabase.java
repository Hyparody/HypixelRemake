package net.hypixel.network.master.database.impl;

import net.hypixel.goliath.GoliathAccount;
import net.hypixel.network.master.database.HypixelDatabase;
import net.hypixel.util.Pair;
import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.*;

public class FlatFileDatabase extends HypixelDatabase {
    private static final int DATA_TIMEOUT = 60000; // How long should data be retained before unloading from memory

    private File dir;

    private File usersDir;

    private Map<UUID, LoadedData> loadedPlayerData = new HashMap<>();

    public FlatFileDatabase(File dir) {
        this.dir = dir;
    }

    @Override
    public void init(String remote, int port) {
        this.usersDir = new File(this.dir, "users");

        this.usersDir.mkdirs();

        Timer flatFileCleanup = new Timer("FlatFile Cleanup");

        flatFileCleanup.schedule(new TimerTask() {
            @Override
            public void run() {
                long to = System.currentTimeMillis() - DATA_TIMEOUT;
                FlatFileDatabase.this.loadedPlayerData.values()
                        .removeIf(dat -> dat.lastAccess < to && dat.save());
            }
        }, 5000);
    }

    private File getUserFile(UUID player) {
        return new File(this.usersDir, player.toString() + ".ff");
    }
    private LoadedData getLoadedPlayer(UUID player) {
        LoadedData pl = loadedPlayerData.get(player);
        if (pl == null) {
            File file = getUserFile(player);
            if (!file.exists()) return null;
            JsonMeta data;
            try {
                data = JsonMeta.deserialize(new GravSerializer(new FileInputStream(file)));
            } catch(IOException e) {
                e.printStackTrace();
                return null;
            }
            loadedPlayerData.put(player, pl = new LoadedData(data, file));
        }
        return pl;
    }

    @Override
    public JsonMeta getPlayerData(UUID player) {
        return getPlayerData(player, true);
    }
    private JsonMeta getPlayerData(UUID player, boolean cache) {
        if (cache) {
            LoadedData dat = getLoadedPlayer(player);
            return dat == null ? null : dat.getData();
        } else {
            File file = getUserFile(player);
            if (!file.exists()) return null;
            try {
                return JsonMeta.deserialize(new GravSerializer(new FileInputStream(file)));
            } catch(IOException e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    @Override
    public void upsertPlayerData(UUID player, JsonMeta meta) {
        LoadedData dat = getLoadedPlayer(player);
        if (dat == null) loadedPlayerData.put(player, dat = new LoadedData(new JsonMeta(), getUserFile(player)));
        dat.data.putAll(meta);
    }

    @Override
    public List<Pair<UUID, String>> searchPlayers(String name) {
        File[] list = this.usersDir.listFiles();
        assert list != null;

        List<Pair<UUID, String>> ret = new ArrayList<>();

        for (File f : list) {
            UUID id = UUID.fromString(f.getName().replace(".ff", ""));
            JsonMeta data = getPlayerData(id, false);
            if (data == null) continue;
            String playerName = data.get("playername");
            if (!playerName.toLowerCase().contains(name.toLowerCase())) continue;

            ret.add(new Pair<>(id, playerName));
        }
        return ret;
    }

    @Override
    public List<GoliathAccount> getGoliathAccounts() {
        File goliathAccounts = new File(this.dir, "goliathAccounts.ff");
        if (!goliathAccounts.exists()) return new ArrayList<>();
        List<GoliathAccount> accounts;
        try {
            GravSerializer ser = new GravSerializer(new FileInputStream(goliathAccounts));
            accounts = ser.readObject();
        } catch(IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
        return accounts;
    }
    private void setGoliathAccounts(List<GoliathAccount> accs) {
        File goliathAccounts = new File(this.dir, "goliathAccounts.ff");
        try {
            if (!goliathAccounts.exists()) goliathAccounts.createNewFile();
            GravSerializer ser = new GravSerializer();
            ser.writeObject(accs);
            ser.writeToStream(new FileOutputStream(goliathAccounts));
        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void upsertGoliathAccount(GoliathAccount account) {
        List<GoliathAccount> accs = getGoliathAccounts();
        accs.removeIf(ac -> ac.getId().equals(account.getId()));
        accs.add(account);
        setGoliathAccounts(accs);
        // TODO: Actually make this upsert to avoid unexpected behaviour in the future.
    }

    @Override
    public void removeGoliathAccount(GoliathAccount account) {
        List<GoliathAccount> accs = getGoliathAccounts();
        accs.removeIf(ac -> ac.getId().equals(account.getId()));
        setGoliathAccounts(accs);
    }

    @Override
    public void close() {

    }

    private class LoadedData {
        private JsonMeta data;
        private File file;
        private long lastAccess;

        public LoadedData(JsonMeta data, File file) {
            this.data = data;
            this.file = file;
            this.lastAccess = System.currentTimeMillis();
        }

        public JsonMeta getData() {
            this.lastAccess = System.currentTimeMillis();
            return data;
        }

        public boolean save() {
            GravSerializer ser = new GravSerializer();
            this.data.serialize(ser);
            try {
                ser.writeToStream(new FileOutputStream(this.file));
                return true;
            } catch(IOException e) {
                e.printStackTrace();
            }
            return false;
        }
    }
}
