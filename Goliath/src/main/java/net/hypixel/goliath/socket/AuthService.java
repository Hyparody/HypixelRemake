package net.hypixel.goliath.socket;

import io.socket.socketio.server.SocketIoSocket;
import net.hypixel.goliath.GoliathAccount;
import net.hypixel.goliath.session.AccountManager;

import java.util.concurrent.*;

public class AuthService {
    private static final ExecutorService executor = Executors.newFixedThreadPool(4);

    public static void auth(SocketIoSocket socket) {
        System.out.println("Awaiting authentication");

        executor.submit(() -> {
            try {
                CompletableFuture<String> authFuture = new CompletableFuture<>();

                socket.on("goliathAuth", objs2 -> {
                    // Ignore invalid auth requests
                    if (objs2.length != 1 || !(objs2[0] instanceof String)) return;

                    // Complete authentication
                    authFuture.complete((String) objs2[0]);
                });
                socket.send("requestAuth");

                String token;
                try {
                    token = authFuture.get(5, TimeUnit.SECONDS);
                } catch (TimeoutException e) {
                    System.out.println("Authentication timed out.");
                    socket.disconnect(true);
                    return;
                } catch (InterruptedException | ExecutionException e) {
                    System.out.println("Authentication encountered an error:");
                    e.printStackTrace();
                    socket.disconnect(true);
                    return;
                }
                // Stop listening for authentication
                socket.off("goliathAuth");

                System.out.println("Got authtoken");

                GoliathAccount acc = AccountManager.accounts.get(token);
                if (acc == null) {
                    socket.disconnect(true);
                    System.out.println("Authtoken invalid!");
                    return;
                }

                System.out.println("Authentication successful!");

                SocketListeners.attach(socket);

                System.out.println("Sending authentication success...");
                socket.send("authenticated", acc.getUsername(), acc.getProfileImage());
//                socket.send("authenticated");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
