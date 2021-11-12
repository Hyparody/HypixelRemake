package net.hypixel.goliath.session;

import jakarta.servlet.http.HttpServletRequest;
import net.hypixel.goliath.GoliathMain;
import net.ultragrav.serializer.JsonMeta;

import java.io.Serializable;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class GoliathSession implements Serializable {
    public UUID accountId = null;
    public JsonMeta accountData = null;

    public CompletableFuture<Boolean> login(String username, String password) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        GoliathMain.instance.connection.controller.goliathLogin(username, password)
                .queue().thenAccept(res -> {
            future.complete(res.isResult());
            this.accountId = res.getAccountId();
            this.accountData = res.getAccountData();
        });
        return future;
    }

    public boolean isLoggedIn() {
        return accountId != null;
    }

    public static GoliathSession getSession(HttpServletRequest request) {
        GoliathSession session = (GoliathSession) request.getSession().getAttribute("goliathSession");
        if (session != null)
            return session;
        session = new GoliathSession();
        request.getSession().setAttribute("goliathSession", session);
        return session;
    }
}
