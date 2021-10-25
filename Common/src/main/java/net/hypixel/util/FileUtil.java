package net.hypixel.util;

import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;
import net.ultragrav.serializer.util.JsonUtil;

import java.io.*;
import java.nio.channels.FileChannel;
import java.util.Arrays;

public class FileUtil {
    /**
     * Read the contents of a file into a byte array
     *
     * @param file File
     * @return Byte array
     */
    public static byte[] read(File file) {
        try (FileInputStream is = new FileInputStream(file)) {
            return is.readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Write a byte array to a file
     *
     * @param file  File
     * @param bytes Byte array
     */
    public static void write(File file, byte[] bytes) {
        try (FileOutputStream os = new FileOutputStream(file)) {
            os.write(bytes);
            os.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Read a file into a string
     *
     * @param file File
     * @return String
     */
    public static String readString(File file) {
        return new String(read(file));
    }

    /**
     * Write a string to a file
     *
     * @param file File
     * @param str  String
     */
    public static void writeString(File file, String str) {
        write(file, str.getBytes());
    }

    /**
     * Read JSON data from a file
     *
     * @param file File
     * @return JsonMeta containing data
     */
    public static JsonMeta readJson(File file) {
        return JsonUtil.readJson(readString(file));
    }

    /**
     * Write JSON to a file
     *
     * @param file File
     * @param json JSON
     */
    public static void writeJson(File file, JsonMeta json) {
        writeString(file, json.toJson());
    }

    /**
     * Read a JsonMetaSerializable object from a JSON formatted file
     *
     * @param f     File
     * @param clazz Class of object
     * @param <T>   Type of object
     * @return Instance of objet
     */
    public static <T extends JsonMetaSerializable> T readObjectJson(File f, Class<T> clazz) {
        return JsonMetaSerializable.deserializeObject(clazz, readJson(f));
    }

    /**
     * Save a JsonMetaSerializable object to a file in JSON format
     *
     * @param f   File
     * @param obj Object
     */
    public static void saveObjectJson(File f, JsonMetaSerializable obj) {
        writeJson(f, obj.serialize());
    }

    /**
     * Recursively delete a directory
     *
     * @param file Directory
     * @return {@code true} if all files were deleted successfully
     */
    public static boolean recursiveDelete(File file) {
        if (file.isDirectory()) {
            File[] files = file.listFiles();
            assert files != null; // Always the case since file is a directory
            for (File next : files) {
                if (!recursiveDelete(next))
                    return false;
            }
        }
        return file.delete();
    }

    public static boolean compare(File file1, File file2) {
        if (!file1.exists() || !file2.exists()) return false;
        byte[] f1 = read(file1);
        byte[] f2 = read(file2);
        return Arrays.equals(f1, f2);
    }

    public static int simpleHash(File file) {
        return Arrays.hashCode(read(file));
    }

    public static void copyFile(File source, File dest) {
        if (source == null || dest == null || !source.exists()) return;
        if (source.isDirectory() || dest.isDirectory()) return;

        File destDir = dest.getParentFile();
        if (destDir != null && !destDir.mkdirs() && !destDir.isDirectory()) return;
        if (dest.exists() && !dest.canWrite()) return;

        FileInputStream sourceStream = null;
        FileOutputStream destStream = null;
        FileChannel sourceChannel = null;
        FileChannel destChannel = null;

        long sourceLength;
        long destPos;
        try {
            sourceStream = new FileInputStream(source);
            destStream = new FileOutputStream(dest);
            sourceChannel = sourceStream.getChannel();
            destChannel = destStream.getChannel();
            sourceLength = sourceChannel.size();
            destPos = 0L;

            long transferred;
            for (long toCopy; destPos < sourceLength; destPos += transferred) {
                toCopy = Math.min(sourceLength - destPos, 31457280L);
                transferred = destChannel.transferFrom(sourceChannel, destPos, toCopy);
                if (transferred == 0L) {
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return;
        } finally {
            try {
                if (destChannel != null) destChannel.close();
                if (destStream != null) destStream.close();
                if (sourceChannel != null) sourceChannel.close();
                if (sourceStream != null) sourceStream.close();
            } catch (IOException ignored) {}
        }

        sourceLength = source.length();
        destPos = dest.length();
        dest.setLastModified(source.lastModified());
    }

    /**
     * Will move the source File to the destination File.
     * The Method will backup the dest File, copy source to
     * dest, and then will delete the source and the backup.
     *
     * @param source File to be moved
     * @param dest   File to be overwritten (does not matter if
     *               non existent)
     * @throws IOException
     */
    public static void copyAndOverwrite(File source, File dest) throws IOException {
        // Backup the src
        File backup = getNonExistingTempFile(dest);
        copyFile(dest, backup);
        copyFile(source, dest);
        if (!backup.delete()) {
            throw new IOException("Failed to delete " + backup.getName());
        }
    }

    /**
     * Will move the source File to the destination File.
     * The Method will backup the dest File, copy source to
     * dest, and then will delete the source and the backup.
     *
     * @param source File to be moved
     * @param dest   File to be overwritten (does not matter if
     *               non existent)
     * @throws IOException
     */
    public static void moveAndOverwrite(File source, File dest) throws IOException {
        // Backup the src
        File backup = getNonExistingTempFile(dest);
        copyFile(dest, backup);
        copyFile(source, dest);
        if (!source.delete()) {
            throw new IOException("Failed to delete " + source.getName());
        }
        if (!backup.delete()) {
            throw new IOException("Failed to delete " + backup.getName());
        }
    }

    /**
     * Recursive Method to generate a FileName in the same
     * Folder as the {@code inputFile}, that is not existing
     * and ends with {@code _temp}.
     *
     * @param inputFile The FileBase to generate a Tempfile
     * @return A non existing File
     */
    public static File getNonExistingTempFile(File inputFile) {
        File tempFile = new File(inputFile.getParentFile(), inputFile.getName() + "_temp");
        if (tempFile.exists()) {
            return getNonExistingTempFile(tempFile);
        } else {
            return tempFile;
        }
    }

//    public static boolean updateSelf(File source) {
//
//    }
}
