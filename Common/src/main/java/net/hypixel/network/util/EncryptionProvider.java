package net.hypixel.network.util;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;

public class EncryptionProvider {
    private Key key;
    String algorithm;
    Cipher encrypt;
    Cipher decrypt;
    private boolean full;

    public EncryptionProvider(String algorithm, Key key) {
        this(algorithm, key, null);
    }

    public EncryptionProvider(String algorithm, Key key, byte[] iv) {
        this.algorithm = algorithm;
        this.key = key;
        full = iv == null;
        try {
            encrypt = Cipher.getInstance(algorithm);
            if (iv == null) {
                encrypt.init(Cipher.ENCRYPT_MODE, key);
            } else {
                encrypt.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
            }

            decrypt = Cipher.getInstance(algorithm);
            if (iv == null) {
                decrypt.init(Cipher.DECRYPT_MODE, key);
            } else {
                decrypt.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
            }
        } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException | InvalidAlgorithmParameterException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    public synchronized byte[] encrypt(byte[] data) {
        try {
            if (full) {
                return encrypt.doFinal(data);
            } else {
                byte[] out = new byte[encrypt.getOutputSize(data.length)];
                int written = encrypt.update(data, 0, data.length, out);
                byte[] realOut = new byte[written];
                System.arraycopy(out, 0, realOut, 0, written);
                return realOut;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public byte[] decrypt(byte[] data) {
        try {
            if (full) {
                return decrypt.doFinal(data);
            } else {
                byte[] out = new byte[decrypt.getOutputSize(data.length)];
                int written = decrypt.update(data, 0, data.length, out);
                byte[] realOut = new byte[written];
                System.arraycopy(out, 0, realOut, 0, written);
                return realOut;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}