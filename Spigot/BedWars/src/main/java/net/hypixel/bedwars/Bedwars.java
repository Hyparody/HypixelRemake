package net.hypixel.bedwars;

import lombok.Getter;
import net.hypixel.bedwars.commands.*;
import net.hypixel.bedwars.eventhandler.*;
import net.hypixel.bedwars.gameevent.BedwarsGameEvent;
import net.hypixel.bedwars.gameevent.BedwarsGameEventDiamondII;
import net.hypixel.bedwars.gameevent.BedwarsGameEventManager;
import net.hypixel.bedwars.generator.GeneratorManager;
import net.hypixel.bedwars.items.LeaveLobbyItem;
import net.hypixel.bedwars.items.dynamic.DynamicItem;
import net.hypixel.bedwars.map.BedwarsMapData;
import net.hypixel.bedwars.map.BedwarsMapParser;
import net.hypixel.bedwars.shop.ShopManager;
import net.hypixel.bedwars.teams.BedwarsTeam;
import net.hypixel.gamemanager.cmd.map.CmdMapdata;
import net.hypixel.gamemanager.game.Game;
import net.hypixel.gamemanager.game.Result;
import net.hypixel.gamemanager.game.TeamGame;
import net.hypixel.gamemanager.map.LobbiedMapManager;
import net.hypixel.gamemanager.map.MapFile;
import net.hypixel.gamemanager.scoreboard.SBElement;
import net.hypixel.gamemanager.scoreboard.SBPlayer;
import net.hypixel.gamemanager.scoreboard.SBTextGetter;
import net.hypixel.gamemanager.scoreboard.SBoard;
import net.hypixel.gamemanager.teams.TeamColor;
import net.hypixel.gamemanager.teams.TeamManager;
import net.hypixel.network.base.game.GameState;
import net.hypixel.player.levelling.BedwarsLevel;
import net.hypixel.util.TextUtils;
import net.ultragrav.asyncworld.schematics.Schematic;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.block.Bed;
import org.bukkit.entity.Player;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public final class Bedwars extends TeamGame<BedwarsPlayer, BedwarsTeam, BedwarsMapData, LobbiedMapManager<BedwarsMapData>> {
    private BedwarsMode mode;

    public static final int VOID_HEIGHT = 40;

    private final List<Object> keepReferencesToThese = new ArrayList<>();
    private final ShopManager shopManager = new ShopManager(this);
    private final GeneratorManager generatorManager = new GeneratorManager(this);
    private final BedwarsGameEventManager gameEventManager = new BedwarsGameEventManager(this);

    private final SBElement<BedwarsPlayer> infoSBElementText = new SBElement<>("");

    private final List<Runnable> updaters = new ArrayList<>();

    private GameSettings gameSettings;

    @Override
    public void setup() {
        this.mode = BedwarsMode.fromGameMode(config.gameMode);

        gameSettings = new GameSettings();

        System.out.println("Starting up!");

        registerCommands();

        DynamicItem.register(this);//This will load the class and init things

        registerEvents();
    }

    @Override
    public void mapSetup() {
        System.out.println("Starting up as map server!");

        new CmdMapdata().register();
    }

    @Override
    public void enable() {
    }

    @Override
    public void startLobby() {
        super.startLobby();

        updaters.clear();

        //Create the map and place the lobby
        getMapManager().createWorld(Game.MAP_HEIGHT);
        getMapManager().getWorld().getBukkitWorld().setSpawnFlags(false, false);
        getMapManager().getWorld().getBukkitWorld().setGameRuleValue("doDaylightCycle", "false");
        installLobby();

        setTeamManager(new TeamManager<>(this, BedwarsTeam::new, 4, 4));
        getMapManager().getWorld().getBukkitWorld().setTime(0);

        setScoreboard(GameState.QUEUE);

        //Schedule the update function for execution once per tick

        setScoreboardInfoText((p) -> "Starting in &a" + ((getQueueState().getStartTicks() - getQueueState().getWaitTicks()) / 20) + "s");
    }

    @Override
    public int getMaxPlayers() {
        return mode.getTeams() * mode.getTeamSize();
    }

    @Override
    public void disable() {
        gameSettings.disable();
    }

    @Override
    public LobbiedMapManager<BedwarsMapData> createMapManager(MapFile mapFile) {
        try {
            return new LobbiedMapManager<>(new BedwarsMapParser(), mapFile, new Schematic(new FileInputStream(getDefaultLobbySchematicFile()), null));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void update() {
        super.update();

        if (getQueueState() != null) {
            getQueueState().update();
        }

        if (getGameState() == GameState.GAME) {
            generatorManager.update();
            gameEventManager.update();
        }

        updaters.forEach(Runnable::run);
    }

    public void setScoreboardInfoText(String text) {
        setScoreboardInfoText((p) -> text);
    }

    public void setScoreboardInfoText(SBTextGetter<BedwarsPlayer> textGetter) {
        infoSBElementText.setTextProvider(textGetter);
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
        player.die();
    }

    @Override
    public void joinQueue(BedwarsPlayer player) {
        player.getPlayer().getInventory().clear();
        player.getPlayer().setHealth(20);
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

    /**
     * Register the commands.
     */ //TODO move to game manager?
    private void registerCommands() {
        new ListTeamsCommand(this).register();
        new ListPlayersCommand(this).register();
        new ForceStartCommand(this).register();
        new ForceEndCommand(this).register();
        new SendNBTCommand(this).register();
        new DebugCommand(this).register();
        new Debug2Command(this).register();
        new TpWorldCommand(this).register();
    }

    /**
     * Register a bunch of events.
     */
    private void registerEvents() {
        keepReferencesToThese.clear();
        keepReferencesToThese.add(new BlockEvents(this));
        keepReferencesToThese.add(new DeathEvents(this));
        keepReferencesToThese.add(new LeaveLobbyItemEvent(this));
        keepReferencesToThese.add(new NoHungerEvent(this));
        keepReferencesToThese.add(new InteractEvents(this));
        keepReferencesToThese.add(new PickupEvent(this));
        keepReferencesToThese.add(new InventoryEvents(this));
    }

    /**
     * Setup the lobby.
     */
    private void installLobby() {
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

        //Divide into teams
        teamBalance(getPlayerManager().getPlayers());

        //Destroy the lobby
        getMapManager().destroyLobby(true);

        //Place the beds
        for (BedwarsTeam team : getTeamManager().getTeams()) {
            team.getBed().place();
            if (team.isEmpty()) {
                team.getBed().forceBreak();
            }
        }

        //Setup the scoreboard
        setScoreboard(GameState.GAME);

        //Create shops, and generators
        shopManager.enable();
        generatorManager.enable();

        for (BedwarsPlayer player : getPlayerManager().getPlayers()) {
            player.getPlayer().sendTitle("§aThe game has started!", "", 0, 20 * 3, 0);
            player.respawn();
        }

        getGameEventManager().eventQueue.add(new BedwarsGameEventDiamondII());

        //Enable coloured names
        for (SBPlayer<BedwarsPlayer> player : getBoardManager().getPlayers()) {
            SBoard.validateScoreboard(player);
            for (BedwarsTeam team : getTeamManager().getTeams()) {
                team.sbTeam.inject(player.getCurrentScoreboardObject());
            }
        }

        //Set the game state to GameState.GAME
        this.setGameState(GameState.GAME);
    }

    @Override
    public void endGame() {
        shopManager.destroyShops();
        generatorManager.destroyGenerators();

        for (SBPlayer<BedwarsPlayer> player : getBoardManager().getPlayers()) {
            SBoard.validateScoreboard(player);
            for (BedwarsTeam team : getTeamManager().getTeams()) {
                team.sbTeam.uninject(player.getCurrentScoreboardObject());
            }
        }

        Bukkit.getOnlinePlayers().forEach(p -> p.kickPlayer("Game ended."));
        reset();
    }

    /**
     * Broadcast a message to everyone
     */
    public void broadcast(String message) {
        Bukkit.broadcastMessage(TextUtils.color(message));
    }

    /**
     * Setup the scoreboard for a specific game state
     */
    @SuppressWarnings("unchecked")
    public void setScoreboard(GameState state) {
        if (state == GameState.QUEUE) {
            setScoreboardText(
                    new SBElement<>("Map: &a" + getMapManager().getData().getName()),
                    new SBElement<BedwarsPlayer>("").setTextGetter(() -> "Players: &a" + getPlayerManager().getPlayers().size() + "/" + getMaxPlayers()),
                    new SBElement<>(""),
                    new SBElement<BedwarsPlayer>("").setTextGetter(() -> getQueueState().getScoreboard()),
                    new SBElement<>(""),
                    new SBElement<>("Mode: &a" + config.gameMode.cleanName),
                    new SBElement<>("Version: &7v1.7")
            );
        } else if (state == GameState.GAME) { //If the state is becoming GameState.GAME
            List<SBElement<BedwarsPlayer>> els = new ArrayList<>();
            els.add(infoSBElementText);
            els.add(new SBElement<>(""));

            //Bed status elements
            getTeamManager().getTeams().forEach(team -> els.add(new SBElement<BedwarsPlayer>("").setTextProvider((player) -> {
                int count = (int) team.getPlayers().stream()
                        .filter((bp) -> bp.getState() != BedwarsPlayer.PlayerState.DEAD).count();
                return "&" + team.getTeamColor().getColorChar() + "&l" + team.getTeamColor().getName().charAt(0)
                        + " &f" + team.getTeamColor().getName() + " " + (team.getBed().isBroken() ? (count != 0 ? "&a" + count : "&c&l✘") : "&a&l✓") +
                        (player == null ? "" : (player.getTeam().equals(team) ? " &7YOU" : ""));
            })));

            //Player stats elements TODO: Verify that these are stats for this game only, not overall
            els.add(new SBElement<>(""));
            els.add(new SBElement<BedwarsPlayer>("").setTextProvider((p) -> "Kills:&a " +
                    p.stats.kills.get()));
            els.add(new SBElement<BedwarsPlayer>("").setTextProvider((p) -> "Final Kills:&a " +
                    p.stats.finalKills.get()));
            els.add(new SBElement<BedwarsPlayer>("").setTextProvider((p) -> "Beds Broken:&a " +
                    p.stats.bedsBroken.get()));

            setScoreboardText(els.toArray(new SBElement[0]));

            infoSBElementText.setTextGetter(() -> {
                BedwarsGameEvent event = getGameEventManager().eventQueue.peek();
                return event != null ? "&f" + event.displayName + " in &a" + TextUtils.formatSeconds(event.countDown / 20) : "&7No events";
            });
        }
    }

    @Override
    public String getChatDisplayName(BedwarsPlayer player) {
        if (getGameState() != GameState.GAME)
            return super.getChatDisplayName(player);
        TeamColor col = player.getTeam().getTeamColor();
        int lvl = player.getBedwarsLevel();
        BedwarsLevel.BedwarsPrestige prestige = BedwarsLevel.getPrestigeForLevel(lvl);
        return prestige.color + "&l[" + lvl + "✫] " + col.getChatColor() + "[" + col.getName() + "] " + super.getChatDisplayName(player);
    }

    public void addUpdateCallback(Runnable updater) {
        this.updaters.add(updater);
    }
}
