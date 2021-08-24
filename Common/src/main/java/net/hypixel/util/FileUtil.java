package net.hypixel.util;

import net.ultragrav.serializer.JsonMeta;
import net.ultragrav.serializer.JsonMetaSerializable;
import net.ultragrav.serializer.util.JsonUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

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
        } else {
            return file.delete(); // TODO: Shouldn't we delete the file even if it is a directory??
        }
        return true;
    }
}
