<%@ page import="net.hypixel.goliath.session.GoliathSession" %>
<%
    GoliathSession sess = GoliathSession.getSession(request);
    if (!sess.isLoggedIn()) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>

<%@include  file="/WEB-INF/main.html" %>

