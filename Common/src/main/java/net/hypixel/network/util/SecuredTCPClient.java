package net.hypixel.network.util;

import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;

import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import java.io.IOException;
import java.net.Socket;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;

public class SecuredTCPClient implements AutoCloseable {
    private int bufferSize;
    protected SecuredTCPConnection connection = null;

    public SecuredTCPClient(int bufferSize) {
        this.bufferSize = bufferSize;
    }
    public SecuredTCPClient() {
        this(65536);
    }

    public void connect(String remote, int remotePort) throws Exception {
        if(connection != null)
            connection.close();
        connection = new SecuredTCPConnection(new Socket(remote, remotePort), bufferSize);
        initEncryption();
    }

    private void initEncryption() throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeySpecException, InvalidKeyException, IOException {

        //Create desired encryption provider
        String targetAlgorithm = "AES/CFB8/NoPadding";
        String keyGen = "AES";
        SecretKey targetKey = KeyGenerator.getInstance(keyGen).generateKey();
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        EncryptionProvider target = new EncryptionProvider(targetAlgorithm, targetKey, iv);

        //Send encryption request
        Meta meta = new Meta();
        meta.set("request", "encryption");
        GravSerializer serializer = new GravSerializer();
        meta.serialize(serializer);
        connection.send(serializer);

        //Receive encryption key
        meta = new Meta(connection.next());
        String algorithm = meta.get("encryption_algorithm");

        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(meta.get("encoded"));

        PublicKey key = KeyFactory.getInstance(algorithm).generatePublic(keySpec);
        EncryptionProvider asymmetrical = new EncryptionProvider(algorithm, key);

        //Set encryption
        connection.setEncryptionProvider(asymmetrical);

        //Send target key
        meta = new Meta();
        meta.set("encryption_algorithm", targetAlgorithm);
        meta.set("encoded", targetKey.getEncoded());
        meta.set("iv", iv);


        serializer = new GravSerializer();
        meta.serialize(serializer);

        connection.send(serializer);

        //Set to target encryption
        connection.setEncryptionProvider(target);
    }

    public SecuredTCPConnection getConnection() {
        return this.connection;
    }

    @Override
    public void close() throws Exception {
        connection.close();
    }
}