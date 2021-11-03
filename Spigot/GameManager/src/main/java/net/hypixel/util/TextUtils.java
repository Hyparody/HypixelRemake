package net.hypixel.util;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class TextUtils {
    public static String color(String str) {
        return ChatColor.translateAlternateColorCodes('&', str);
    }

    public static List<String> color(List<String> strs) {
        return strs.stream()
                .map(TextUtils::color)
                .collect(Collectors.toList());
    }

    public static String removeColor(String str) {
        return ChatColor.stripColor(str);
    }

    public static String formatEnumName(Enum<?> en) {
        String s = en.name();
        String[] strs = s.split("_");
        for (int i = 0; i < strs.length; i++)
            strs[i] = capitalizeFirstLetter(strs[i]);
        return String.join(" ", strs);
    }
    public static String capitalizeFirstLetter(String s) {
        String l = s.substring(0, 1).toUpperCase();
        return l + s.substring(1).toLowerCase();
    }

    public static void send(CommandSender sender, String... strs) {
        for (String str : strs) {
            sender.sendMessage(color(str));
        }
    }

    public static String replacePlaceholder(String str, String plac, String n) {
        return str.replaceAll("\\{" + plac + "}", n);
    }

    public static List<String> replacePlaceholder(List<String> strs, String plac, String n) {
        return strs.stream()
                .map(str -> replacePlaceholder(str, plac, n))
                .collect(Collectors.toList());
    }

    public static String formatSeconds(long totalSecs) {
        long hours = totalSecs / 3600;
        long minutes = (totalSecs % 3600) / 60;
        long seconds = totalSecs % 60;

        if (hours == 0) {
            return String.format("%02d:%02d", minutes, seconds);
        }
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public static String shuffle(String str) {
        List<Character> chars = new ArrayList<>();
        for (char ch : str.toCharArray()) {
            chars.add(ch);
        }
        Collections.shuffle(chars);
        StringBuilder builder = new StringBuilder();
        for (Character ch : chars) {
            builder.append(ch);
        }
        return builder.toString();
    }

    public static String shuffleNice(String str) {
        String[] strs = str.split(" ");
        StringBuilder ret = new StringBuilder();
        for (String s : strs) {
            ret.append(shuffle(s)).append(' ');
        }
        return ret.toString().trim();
    }

    public static String substring(String str, int i) {
        if (i < 0) {
            return substring(str, 0, i);
        } else {
            return substring(str, i, str.length());
        }
    }

    public static String substring(String str, int start, int end) {
        if (end < 0) {
            end += str.length();
        }
        return str.substring(start, end);
    }

    public static String progressBar(int length, double tot, double curr, char onColor, char offColor, char ch) {
        return progressBar(length, tot, curr, "§" + onColor, "§" + offColor, ch, ch);
    }

    /**
     * Create a progress bar
     * <p>
     * Example (onChar = n, offChar = f):
     * {startStart}nnnn{startEnd}ffffff
     *
     * @param length     Bar length
     * @param tot        Total quantity
     * @param curr       Current quantity
     * @param startStart String before start
     * @param startEnd   String before end
     * @param onChar     Character while on
     * @param offChar    Character while off
     * @return Progress bar
     */
    public static String progressBar(int length, double tot, double curr, String startStart, String startEnd, char onChar, char offChar) {
        int bef = Math.min((int) Math.round(length * curr / tot), length);
        StringBuilder builder = new StringBuilder(startStart);
        int i = 0;
        for (; i < bef; i++) {
            builder.append(onChar);
        }
        builder.append(startEnd);
        for (; i < length; i++) {
            builder.append(offChar);
        }
        return builder.toString();
    }

    public static String partialColorString(String str, String col1, String mid, String col2, int index) {
        return col1 + str.substring(0, index) + mid + str.charAt(index) + col2 + str.substring(index + 1);
    }

    private static final char[] tokenChars = "1234567890abcdefghijklmnopqrstuvwxyz".toCharArray();
    public static String token(int length) {
        Random rand = ThreadLocalRandom.current();
        StringBuilder ret = new StringBuilder();
        for (int i = 0; i < length; i++) ret.append(tokenChars[rand.nextInt(tokenChars.length)]);
        return ret.toString();
    }
}
