<%@ page import="net.hypixel.goliath.session.GoliathSession" %>
<%
    GoliathSession sess = GoliathSession.getSession(request);
    if (!sess.loggedIn) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
%>

<%@ page import="net.hypixel.goliath.GoliathMain" %>

<jsp:include page="templates/defaults.jsp" />
<jsp:include page="templates/navbar.jsp" />

<p><%= GoliathMain.instance.connection.isOpen() %></p>
<%= sess.loggedIn %>