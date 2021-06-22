package net.hypixel.network.util;

import net.ultragrav.serializer.GravSerializer;
import net.ultragrav.serializer.Meta;

import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import java.io.IOException;
import java.net.Socket;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;

public class SecuredTCPClient implements AutoCloseable {
    private SecuredTCPConnection connection;

    public SecuredTCPClient(String remote, int remotePort) throws IOException, NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeySpecException, InvalidKeyException {
        connection = new SecuredTCPConnection(new Socket(remote, remotePort));
        initEncryption();
    }

    private void initEncryption() throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeySpecException, InvalidKeyException {

        //Create desired encryption provider
        String targetAlgorithm = "AES";
        SecretKey targetKey = KeyGenerator.getInstance(targetAlgorithm).generateKey();
        EncryptionProvider target = new EncryptionProvider(targetAlgorithm, targetKey);

        //Send encryption request
        Meta meta = new Meta();
        meta.set("request", "encryption");
        connection.send(meta);

        //Receive encryption key
        meta = connection.next();
        String algorithm = meta.get("encryption_algorithm");

        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(meta.get("encoded"));

        PublicKey key = KeyFactory.getInstance(algorithm).generatePublic(keySpec);
        EncryptionProvider p = new EncryptionProvider(algorithm, key);

        //Set encryption
        connection.setEncryptionProvider(p);

        //Send target key
        meta = new Meta();
        meta.set("encryption_algorithm", targetAlgorithm);
        meta.set("encoded", targetKey.getEncoded());
        connection.send(meta);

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