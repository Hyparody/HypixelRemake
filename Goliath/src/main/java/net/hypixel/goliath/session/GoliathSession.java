package net.hypixel.goliath.session;

import javax.servlet.http.HttpServletRequest;
import java.io.Serializable;

public class GoliathSession implements Serializable {
    public boolean loggedIn = false;

    public static GoliathSession getSession(HttpServletRequest request) {
        GoliathSession session = (GoliathSession) request.getSession().getAttribute("goliathSession");
        if (session != null)
            return session;
        session = new GoliathSession();
        request.getSession().setAttribute("goliathSession", session);
        return session;
    }
}
