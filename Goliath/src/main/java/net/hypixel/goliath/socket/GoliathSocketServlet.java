package net.hypixel.goliath.socket;

import io.socket.engineio.server.EngineIoServer;
import io.socket.socketio.server.SocketIoNamespace;
import io.socket.socketio.server.SocketIoServer;
import io.socket.socketio.server.SocketIoSocket;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import net.hypixel.goliath.GoliathAccount;
import net.hypixel.goliath.session.AccountManager;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class GoliathSocketServlet extends HttpServlet {
    public static GoliathSocketServlet instance;

    private EngineIoServer eioServer;
    private SocketIoServer sioServer;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        instance = this;

        this.eioServer = new EngineIoServer();
        this.sioServer = new SocketIoServer(eioServer);

        SocketIoNamespace io = this.sioServer.namespace("/");

        io.on("connect", (objs) -> {
            System.out.println("Received websocket connection, awaiting authentification...");

            SocketIoSocket sock = ((SocketIoSocket) objs[0]);
            CompletableFuture<String> authFuture = new CompletableFuture<>();
            sock.on("auth", objs2 -> {
                // Ignore invalid auth requests
                if (objs2.length != 1 || !(objs2[0] instanceof String)) return;

                // Complete authentication
                authFuture.complete((String) objs2[0]);
            });

            String token;
            try {
                token = authFuture.get(5, TimeUnit.SECONDS);
            } catch(TimeoutException e) {
                sock.disconnect(true);
                return;
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
                sock.disconnect(true);
                return;
            }
            // Stop listening for authentication
            sock.off("auth");

            GoliathAccount acc = AccountManager.accounts.get(token);
            if (acc == null) {
                sock.disconnect(true);
                return;
            }

            sock.send("authenticated", acc.getUsername(), acc.getProfileImage());

            sock.on("trackPlayerData", objs2 -> {
                String id = (String) objs[2];
                UUID id = UUID.fromString(id);

                PlayerDataTracking.instance.track()
            });
        });
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        eioServer.handleRequest(new HttpServletRequestWrapper(req) {
            @Override
            public boolean isAsyncSupported() {
                return false;
            }
        }, resp);
    }

    public void handleWebSocket(GoliathWebSocket sock) {
        eioServer.handleWebSocket(sock);
    }
}
