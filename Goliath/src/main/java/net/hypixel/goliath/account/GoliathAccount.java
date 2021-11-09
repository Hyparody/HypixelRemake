package net.hypixel.goliath.account;

import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

public class GoliathAccount implements JsonMetaSerializable {
    private String username;
    private String salt;
    private String hashedPassword;

    public GoliathAccount(String username, String salt, String hashedPassword) {
        this.username = username;
        this.salt = salt;
        this.hashedPassword = hashedPassword;
    }

    public GoliathAccount(String username, String password) {
        this.username = username;

        //Generate a random salt.
        this.salt = generateSalt();

        //Hash the password.
        this.hashedPassword = hashPassword(password);
    }

    /**
     * Gets the username.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Gets the salt.
     *
     * @return the salt
     */
    public String getSalt() {
        return salt;
    }

    /**
     * Gets the hashed password.
     *
     * @return the hashed password
     */
    public String getHashedPassword() {
        return hashedPassword;
    }

    /**
     * Checks if the password is correct.
     *
     * @param password the password
     * @return true if the password is correct, false otherwise
     */
    public boolean isPasswordCorrect(String password) {
        //Hash the password.
        String hashedPassword = hashPassword(password);

        //Compare the hashed passwords.
        //Timing attacks will not be a problem due to ping,
        // but just in case.
        return timingSafeEquals(hashedPassword, this.hashedPassword);
    }

    /**
     * Generates a random salt.
     *
     * @return the random salt
     */
    private String generateSalt() {
        //Generate a random salt using secure random.
        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);

        return bytesToHex(saltBytes);
    }

    /**
     * Converts a byte array to a hex string.
     *
     * @param bytes the byte array to convert
     * @return the hex string
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    /**
     * Hashes the password using SHA-256.
     *
     * @param password the password
     * @return the hashed password
     */
    private String hashPassword(String password) {
        //Hash the password with the salt.
        String hashedPassword = password + this.salt;
        return hash(hashedPassword);
    }

    /**
     * Hashes the string using SHA-256.
     *
     * @param str the string
     * @return the hashed string
     */
    private String hash(String str) {
        //Hash the string using SHA-256.
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(str.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Returns true if the two strings are equal, false otherwise.
     * This method uses a timing attack resistant algorithm to compare
     * the two strings.
     *
     * @param a the first string
     * @param b the second string
     * @return true if the two strings are equal, false otherwise.
     */
    private static boolean timingSafeEquals(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }

    @Override
    public JsonMeta serialize() {
        JsonMeta meta = new JsonMeta();
        meta.set("username", username);
        meta.set("salt", salt);
        meta.set("hashedPassword", hashedPassword);
        return meta;
    }

    public static GoliathAccount deserialize(JsonMeta meta) {
        return new GoliathAccount(
                meta.get("username"),
                meta.get("salt"),
                meta.get("hashedPassword")
        );
    }

    public void saveToFile(File file) throws IOException {
        JsonMeta meta = serialize();
        GravSerializer serializer = new GravSerializer();
        meta.serialize(serializer);
        serializer.writeToStream(new FileOutputStream(file));
    }

    public static GoliathAccount loadFromFile(File file) throws IOException {
        GravSerializer serializer = new GravSerializer(new FileInputStream(file));
        JsonMeta meta = JsonMeta.deserialize(serializer);
        return deserialize(meta);
    }
}
