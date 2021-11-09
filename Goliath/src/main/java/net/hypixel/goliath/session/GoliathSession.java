package net.hypixel.goliath.session;

import net.hypixel.goliath.GoliathMain;
import net.hypixel.goliath.account.GoliathAccount;

import javax.servlet.http.HttpServletRequest;
import java.io.Serializable;

public class GoliathSession implements Serializable {
    public GoliathAccount account = null;

    public boolean login(String username, String password) {
        GoliathAccount acc = GoliathMain.instance.accountManager.getAccount(username);
        if (acc.isPasswordCorrect(password)) {
            this.account = acc;
            return true;
        } else {
            return false;
        }
    }
    public boolean isLoggedIn() {
        return account != null;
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
