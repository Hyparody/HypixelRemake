package net.hypixel.gamemanager.scoreboard;

import com.google.common.collect.Lists;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class SBoard {
    @Getter
    private List<SBElement> elements = new ArrayList<>();
    @Getter
    private SBElement title;

    private ArrayList<Consumer<Player>> playerSpecificHandlers = new ArrayList<>();
    private ArrayList<Consumer<Scoreboard>> handlers = new ArrayList<>();

    public void clear() {
        elements.clear();
    }

    public static Scoreboard validateScoreboard(SBPlayer sbPlayer) {
        Player player = Bukkit.getPlayer(sbPlayer.getId());
        if (player == null)
            return null;

        Scoreboard board = player.getScoreboard();
        if (board == null || board.equals(Bukkit.getScoreboardManager().getMainScoreboard())) {
            board = Bukkit.getScoreboardManager().getNewScoreboard();
            sbPlayer.setCurrentScoreboardObject(board);
            player.setScoreboard(board);
        }
        return board;
    }

    public void update(SBPlayer sbPlayer) {
        Player player = Bukkit.getPlayer(sbPlayer.getId());
        if (player == null)
            return;

        Scoreboard board = validateScoreboard(sbPlayer);
        assert board != null;

        Objective objective = board.getObjective("sidebar");
        if (objective == null) {
            board.clearSlot(DisplaySlot.SIDEBAR);
            objective = board.registerNewObjective("sidebar", "dummy");
        }
        if (objective.getDisplaySlot() != DisplaySlot.SIDEBAR) {
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        }

        String titleStr = ChatColor.translateAlternateColorCodes('&', title.getText(player));
        if (titleStr.length() > 32) {
            titleStr = titleStr.substring(0, 32);
        }
        if (!Objects.equals(objective.getDisplayName(), titleStr))
            objective.setDisplayName(titleStr);

        List<String> foundValidElements = new ArrayList<>(); // To store the names of the elements on the scoreboard and to remove the lines on the scoreboard
        // that don't have a corresponding element

        int i = elements.size();
        for (SBElement element : elements) {
            String text = ChatColor.translateAlternateColorCodes('&', element.getText(player));

            //Process text
            String[] processedText = processText(text, i);
            String prefix = processedText[0], name = processedText[1], suffix = processedText[2];

            //Get team
            String currName = element.names.get(player.getUniqueId());
            Team team = currName != null ? board.getTeam(currName) : null;

            boolean l = !name.equals(currName) && team != null;

            if (l) { //If the names don't match up
                board.resetScores(team.getName()); //Remove team
                team.unregister();
                team = null;
            } else {
                team = board.getTeam(name);
            }
            if (team == null) {
                team = board.registerNewTeam(name);
            }
            element.names.put(player.getUniqueId(), name); //Set the element's name (element not team)


            if (!Objects.equals(team.getPrefix(), prefix))
                team.setPrefix(prefix);
            if (!Objects.equals(team.getSuffix(), suffix))
                team.setSuffix(suffix);

            if (!team.hasEntry(name)) {
                team.addEntry(name);
                objective.getScore(name).setScore(i);
            }

            foundValidElements.add(name);

            i--;
        }

        Objective finalObjective = objective;

        Scoreboard finalBoard = board;
        Lists.newArrayList(board.getEntries()).forEach(entry -> { //Get rid of lines that aren't supposed to be there
            if (finalObjective.getScore(entry).isScoreSet()) {
                if (!foundValidElements.contains(entry)) {
                    finalBoard.resetScores(entry);
                    if (finalBoard.getTeam(entry) != null) {
                        try {
                            finalBoard.getTeam(entry).unregister();
                        } catch (Exception ignored) {
                        }
                    }
                }
            }
        });

        playerSpecificHandlers.forEach(h -> h.accept(player));
    }

    public String[] processText(String text, int line) {
        int i = line;
        String prefix;
        String name = ChatColor.values()[i].toString();
        String suffix = "";

        //Process text
        if (text.length() > 40)
            text = text.substring(0, 40);
        if (text.length() <= 16) {
            //Is less than or is 16 chars long, only need prefix
            prefix = text;
        } else {
            //More than 16 chars long, need suffix as well
            if (text.charAt(15) == ChatColor.COLOR_CHAR) {
                //If the char at 15 is a color char
                int prefEnd = 15;
                prefix = text.substring(0, prefEnd); //Include it in the suffix
                String lastColors = ChatColor.getLastColors(prefix);
                if (text.length() > prefEnd + 16) {
                    int nameEnd = prefEnd + 16 - 2 - lastColors.length();
                    if (text.charAt(nameEnd) == ChatColor.COLOR_CHAR)
                        nameEnd--;
                    name += lastColors + text.substring(prefEnd, nameEnd);
                    suffix = text.substring(nameEnd);
                } else {
                    if (text.length() > prefEnd + 16 - lastColors.length()) {
                        name += lastColors;
                        suffix = text.substring(prefEnd);
                    } else {
                        suffix = lastColors + text.substring(prefEnd);
                    }
                }
            } else {
                //If the char at 15 is not a color char
                int prefEnd = 16;
                prefix = text.substring(0, prefEnd); //Include it in the suffix
                String lastColors = ChatColor.getLastColors(prefix);
                if (text.length() > prefEnd + 16) {
                    int nameEnd = prefEnd + 16 - 2 - lastColors.length();
                    if (text.charAt(nameEnd) == ChatColor.COLOR_CHAR)
                        nameEnd--;
                    name += lastColors + text.substring(prefEnd, nameEnd);
                    suffix = text.substring(nameEnd);
                } else {
                    if (text.length() > prefEnd + 16 - lastColors.length()) {
                        name += lastColors;
                        suffix = text.substring(prefEnd);
                    } else {
                        suffix = lastColors + text.substring(prefEnd);
                    }
                }
            }
        }

        if (suffix.length() > 16) {
            suffix = suffix.substring(0, 16);
        }
        return new String[]{prefix, name, suffix};
    }

    private String name;

    public SBoard(@NotNull String name, @NotNull SBElement title) {
        this.title = title;
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void addPlayerSpecificHandler(Consumer<Player> handler) {
        this.playerSpecificHandlers.add(handler);
    }

    public void addHandler(Consumer<Scoreboard> handler) {
        this.handlers.add(handler);
    }

    /**
     * Sets the title for this scoreboard
     *
     * @param title The title to set to
     */
    public void setTitle(@NotNull SBElement title) {
        this.title = title;
    }


    /**
     * Add an element to this scoreboard
     *
     * @param element The element to add
     * @return True if it was added, false if this scoreboard has reached the max elements possible (15)
     */
    public boolean addElement(@NotNull SBElement element) {
        if (elements.size() >= 15) {
            return false;
        }
        elements.add(element);
        return true;
    }
}