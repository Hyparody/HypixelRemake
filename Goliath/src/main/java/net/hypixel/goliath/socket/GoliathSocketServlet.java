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

import java.io.IOException;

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
            System.out.println("WebSocket connected.");

            SocketIoSocket sock = ((SocketIoSocket) objs[0]);
            AuthService.auth(sock);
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
