package net.hypixel.goliath.socket;

import io.socket.engineio.server.EngineIoServer;
import io.socket.socketio.server.SocketIoServer;
import io.socket.socketio.server.SocketIoSocket;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import net.hypixel.goliath.AccountManager;
import net.hypixel.goliath.GoliathAccount;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class GoliathSocketServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger("SocketHandler");

    public static GoliathSocketServlet instance;

    private EngineIoServer eioServer;
    private SocketIoServer sioServer;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        instance = this;

        this.eioServer = new EngineIoServer();
        this.sioServer = new SocketIoServer(eioServer);

        this.sioServer.namespace("/").on("connect", (objs) -> {
            logger.info("Got default websocket connection.");

            SocketIoSocket sock = ((SocketIoSocket) objs[0]);
            logger.info("Awaiting authentication...");
            CompletableFuture<String> authFuture = new CompletableFuture<>();
            sock.on("auth", (objs2) -> authFuture.complete((String) objs2[0]));
            String token;
            try {
                token = authFuture.get(10000, TimeUnit.MILLISECONDS);
            } catch(TimeoutException e) {
                logger.info("Authentication timed out, disconnecting.");
                sock.disconnect(true);
                return;
            } catch(Exception e) {
                e.printStackTrace();
                return;
            }

            GoliathAccount acc = AccountManager.byToken.get(token);
            if (acc == null) {
                sock.disconnect(true);
                return;
            }

            sock.off("auth"); // Stop listening for authentication

            // Bind socket events for authenticated users here
        });
        this.sioServer.namespace("/home").on("connect", (objs) -> {
            System.out.println("home websocket");
            SocketIoSocket sock = ((SocketIoSocket) objs[0]);
            sock.on("testMessage2", (objs2) -> {
                System.out.println("Yay: " + objs2[0]);
            });
            System.out.println("Socket: " + sock);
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
