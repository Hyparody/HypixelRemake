package net.hypixel.network.util;

import net.ultragrav.serializer.Meta;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SecuredTCPServer implements AutoCloseable {
    private ServerSocket serverSocket;

    private List<SecuredTCPConnection> connectionList = Collections.synchronizedList(new ArrayList<>());
    private KeyPair keyPair;
    private Cipher cipherRSA;
    private int port;
    private ExecutorService service = Executors.newCachedThreadPool();

    public SecuredTCPServer(int port) {
        this.port = port;
    }

    public int getPort() {
        return this.port;
    }

    public void start() throws IOException, NoSuchAlgorithmException, NoSuchPaddingException {
        keyPair = KeyPairGenerator.getInstance("RSA").generateKeyPair();
        cipherRSA = Cipher.getInstance("RSA");
        serverSocket = new ServerSocket(port);

        new Thread(() -> {
            while (true) {
                Socket socket = null;
                try {
                    socket = serverSocket.accept();
                } catch(SocketException e) {
                    //Socket closed
                } catch (IOException e) {
                    e.printStackTrace();
                }
                Socket finalSocket = socket;
                service.submit(() -> {
                    try {
                        SecuredTCPConnection connection = new SecuredTCPConnection(finalSocket);
                        connection.next();

                        Meta meta = new Meta();
                        meta.set("encryption_algorithm", "RSA");
                        meta.set("encoded", keyPair.getPublic().getEncoded());

                        connection.send(meta);

                        connection.setEncryptionProvider(new EncryptionProvider("RSA", keyPair.getPrivate()));

                        meta = connection.next();
                        String algo = meta.get("encryption_algorithm");
                        SecretKey key = new SecretKeySpec(meta.get("encoded"), algo);
                        EncryptionProvider encryptionProvider = new EncryptionProvider(algo, key);
                        connection.setEncryptionProvider(encryptionProvider);

                        handleConnection(connection);
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to encrypt connection, connection was discarded.", e);
                    }
                });
            }
        }, "TCP Server connection handler").start();
    }

    /**
     * Handle a connection, must be overridden as the default implementation immediately closes the connection
     */
    public void handleConnection(SecuredTCPConnection connection) {
        try {
            connection.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public void close() throws Exception {
        serverSocket.close();
        this.service.shutdown();
    }
}