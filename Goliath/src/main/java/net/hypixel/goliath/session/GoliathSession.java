package net.hypixel.goliath.session;

import jakarta.servlet.http.HttpServletRequest;
import net.hypixel.goliath.AccountManager;
import net.hypixel.goliath.GoliathAccount;
import net.hypixel.goliath.GoliathMain;

import java.io.Serializable;
import java.util.concurrent.CompletableFuture;

public class GoliathSession implements Serializable {
    private String sessionId;
    public GoliathAccount account = null;

    public static GoliathSession getSession(HttpServletRequest request) {
        GoliathSession session = (GoliathSession) request.getSession().getAttribute("goliathSession");
        if (session != null)
            return session;
        session = new GoliathSession();
        session.sessionId = request.getSession().getId();
        request.getSession().setAttribute("goliathSession", session);
        return session;
    }

    public CompletableFuture<Boolean> login(String username, String password) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        GoliathMain.instance.connection.controller.goliathLogin(username, password)
                .queue().thenAccept(res -> {
                    future.complete(res.isResult());
                    this.account = res.account;

                    AccountManager.byToken.put(sessionId, this.account);
                });
        return future;
    }

    public boolean isLoggedIn() {
        return account != null;
    }
}
