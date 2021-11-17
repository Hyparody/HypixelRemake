<%@ page import="net.hypixel.goliath.session.GoliathSession" %>
<%
    GoliathSession sess = GoliathSession.getSession(request);
    sess.account = null;

    response.sendRedirect(request.getContextPath() + "/login.jsp");
    return;
%>