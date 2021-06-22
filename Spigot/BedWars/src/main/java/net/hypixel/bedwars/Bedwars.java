package net.hypixel.bedwars;

import lombok.Getter;
import net.hypixel.bedwars.commands.*;
import net.hypixel.bedwars.commands.mapdata.MapdataCommand;
import net.hypixel.bedwars.events.*;
import net.hypixel.bedwars.generator.GeneratorManager;
import net.hypixel.bedwars.items.LeaveLobbyItem;
import net.hypixel.bedwars.items.dynamic.DynamicItem;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.bedwars.shop.ShopManager;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.gamemanager.game.GameState;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.game.TeamGame;
import net.hypixel.gamemanager.queue.QueueState;
import net.hypixel.gamemanager.scoreboard.BoardManager;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.gamemanager.scoreboard.SBTextGetter;
import net.hypixel.gamemanager.scoreboard.SBoard;
import net.hypixel.gamemanager.teams.TeamManager;
import net.hypixel.util.TextUtils;
import net.hypixel.util.tasks.Scheduler;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public final class Bedwars extends TeamGame<BedwarsPlayer, BedwarsTeam, BedwarsMapData> {

    public static final int VOID_HEIGHT = 40;

    private QueueState queueState = new QueueState(20 * 20, this::startGame);
    private List<Object> keepReferencesToThese = new ArrayList<>();
    private ShopManager shopManager = new ShopManager(this);
    private GeneratorManager generatorManager = new GeneratorManager(this);
    private BoardManager boardManager;

    private SBElement infoSBElementText = new SBElement("");

    @Override
    public void enable() {
        boardManager = new BoardManager(null);
        System.out.println("Starting up!");

        registerCommands();
        registerEvents();

        //Create the map and place the lobby
        getMapManager().createWorld(Game.MAP_HEIGHT);
        getMapManager().getWorld().getBukkitWorld().setSpawnFlags(false, false);
        installLobby();

        //Create the scoreboard
        SBoard board = new SBoard("Bedwars", new SBElement("&e&lBedwars"));
        board.addElement(new SBElement(""));
        board.addElement(infoSBElementText);
        board.addElement(new SBElement(""));

        boardManager.setDefaultBoard(board);

        //Schedule the update function for execution once per tick
        Scheduler.scheduleSyncRepeatingTaskT(this::update, 0, 1);

        setScoreboardInfoText((p) -> "&eStarting in " + (getQueueState().getStartTicks() - getQueueState().getWaitTicks()) + "s");

        //Register dynamic items
        DynamicItem.register();//This will load the class
    }

    @Override
    public int getMaxPlayers() {
        return 16;
    }

    @Override
    public void onDisable() {

    }

    public void update() {
        if(boardManager != null)
            boardManager.update();
        if(getGameState() == GameState.GAME) {
            generatorManager.update();
        }
    }

    public void setScoreboardInfoText(String text) {
        setScoreboardInfoText((p) -> text);
    }

    public void setScoreboardInfoText(SBTextGetter textGetter) {
        infoSBElementText.setTextGetter(textGetter);
    }

    @Override
    public BedwarsPlayer createPlayer(Player player) {
        return new BedwarsPlayer(player, this);
    }

    @Override
    public Result canLogin(UUID id) {
        if (getGameState() != GameState.QUEUE) {

            if (getPlayerManager().getPlayer(id) == null)
                return new Result(false, "gameInProgress");
        }
        return new Result(true, null); // TODO: Check player count
    }

    @Override
    public Result canJoin(Player player) {
        return new Result(true, null);
    }

    public void joinGame(BedwarsPlayer player) {
        player.respawn();
    }

    @Override
    public void joinQueue(BedwarsPlayer player) {
        player.getPlayer().getInventory().clear();
        player.getPlayer().setGameMode(GameMode.ADVENTURE);
        player.getPlayer().teleport(getMapManager().getLobbySpawnLocation());
    }

    @Override
    public void leaveGame(BedwarsPlayer player) {
        player.die(); // Don't respawn
        if (getGameState() == GameState.QUEUE) {
            getPlayerManager().removePlayer(player); // During queueing, people who leave can't rejoin
        }
    }

    private void registerCommands() {
        new ListTeamsCommand(this).register();
        new ListPlayersCommand(this).register();
        new ForceStartCommand(this).register();
        new MapdataCommand(this).register();
        new SendNBTCommand(this).register();
        new DebugCommand(this).register();
    }

    private void registerEvents() {
        keepReferencesToThese.clear();
        keepReferencesToThese.add(new BlockEvents(this));
        keepReferencesToThese.add(new DeathEvents(this));
        keepReferencesToThese.add(new LeaveLobbyItemEvent(this));
        keepReferencesToThese.add(new NoHungerEvent(this));
        keepReferencesToThese.add(new InteractEvents(this));
    }

    private void installLobby() {
        setTeamManager(new TeamManager<>(this, BedwarsTeam::new, 4, 4));

        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            player.getInventory().clear();
            player.getInventory().setItem(8, LeaveLobbyItem.create());
        }

        getMapManager().placeLobby(true);

        for (Player player : Bukkit.getServer().getOnlinePlayers()) {
            player.teleport(getMapManager().getLobbySpawnLocation());
        }
    }

    @Override
    public void startGame() {

        //TODO divide into teams in here instead of in force start?

        getMapManager().destroyLobby(false);

        for (BedwarsTeam team : getTeamManager().getTeams()) {
            boardManager.getDefaultBoard().addElement(new SBElement("").setTextGetter((player) -> {
                BedwarsPlayer bedwarsPlayer = getPlayerManager().getPlayer(player.getUniqueId());
                return "&" + team.getTeamColor().getColorChar() + "&l" + team.getTeamColor().getName().charAt(0)
                        + " &f" + team.getTeamColor().getName() + " " + (team.getBed().isBroken() ? "&c&l✘" : "&a&l✔") +
                        (bedwarsPlayer.getTeam().equals(team) ? " &7(You)" : "");
            }));
            team.getBed().place();
            if (team.isEmpty()) {
                team.getBed().forceBreak();
            }
        }

        shopManager.createShops(getTeamManager());
        generatorManager.initGenerators(getMapManager().getLoadedMapData());
        generatorManager.spawnGenerators();

        for (BedwarsPlayer player : getPlayerManager().getPlayers()) {
            player.getPlayer().sendTitle("§aThe game has started!", "", 0, 20 * 3, 0);
            joinGame(player);
        }
        this.setGameState(GameState.GAME);
    }

    @Override
    public void endGame() {
        shopManager.destroyShops();
        generatorManager.destroyGenerators();
    }

    public void broadcast(String message) {
        Bukkit.broadcastMessage(TextUtils.color(message));
    }
}
