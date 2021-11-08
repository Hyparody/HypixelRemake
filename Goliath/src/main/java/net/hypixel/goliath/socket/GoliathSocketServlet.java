package net.hypixel.goliath.socket;

import com.codeminders.socketio.common.SocketIOException;
import com.codeminders.socketio.server.transport.websocket.WebsocketIOServlet;

import javax.servlet.ServletException;

public class GoliathSocketServlet extends WebsocketIOServlet {
    @Override
    public void init() throws ServletException {
        super.init();

        of("/").on(socket -> {
            System.out.println("Got socket on default " + socket);
            try {
                socket.emit("testMessage", "test");
            } catch (SocketIOException e) {
                e.printStackTrace();
            }
        });

        of("/home").on(socket -> {
            System.out.println("Got socket on home");
            try {
                socket.emit("testMessage", "test");
            } catch (SocketIOException e) {
                e.printStackTrace();
            }
        });
    }
}
