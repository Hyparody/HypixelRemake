package net.hypixel.goliath.socket;

import io.socket.engineio.server.EngineIoWebSocket;
import io.socket.parseqs.ParseQS;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;

@ServerEndpoint("/socket.io/")
public class GoliathWebSocket extends EngineIoWebSocket {
    private Session mSession;
    private Map<String, String> mQuery;
    private Map<String, List<String>> mHeaders;

    @OnOpen
    public void onOpen(Session session) {
        this.mSession = session;
        this.mQuery = ParseQS.decode(session.getQueryString());
        this.mHeaders = session.getRequestParameterMap();

        GoliathSocketServlet.instance.handleWebSocket(this);
    }

    @OnClose
    public void onClose(Session session) {
        emit("close");
        mSession = null;
    }

    @OnMessage
    public void onBytes(byte[] message, Session session) {
       emit("message", (Object) message);
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        emit("message", message);
    }

    @OnError
    public void onError(Throwable t) {
        emit("error", "write error", t.getMessage());
    }

    @Override
    public Map<String, String> getQuery() {
        return mQuery;
    }

    @Override
    public Map<String, List<String>> getConnectionHeaders() {
        return mHeaders;
    }

    @Override
    public void write(String message) throws IOException {
        assert mSession != null;

        mSession.getBasicRemote().sendText(message);
    }

    @Override
    public void write(byte[] message) throws IOException {
        assert mSession != null;

        mSession.getBasicRemote().sendBinary(ByteBuffer.wrap(message));
    }

    @Override
    public void close() {
        if (mSession != null) {
            try {
                mSession.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
