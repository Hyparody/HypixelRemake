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

import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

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

        this.sioServer.namespace("/").on("connect", (objs) -> {
            System.out.println("def websocket");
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
