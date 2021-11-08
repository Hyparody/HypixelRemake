<%@ page import="net.hypixel.goliath.session.GoliathSession" %>
<%
    GoliathSession sess = GoliathSession.getSession(request);
    if (!sess.loggedIn) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ page import="net.hypixel.goliath.GoliathMain" %>

<html>
<head>
    <jsp:include page="WEB-INF/templates/defaults.jsp"/>
    <jsp:include page="WEB-INF/templates/navbar.jsp"/>
</head>
<body>
<p><%= GoliathMain.instance.connection.isOpen() %>
</p>
<%= sess.loggedIn %>

<jsp:include page="WEB-INF/templates/scripts.jsp">
    <jsp:param name="scripts" value="home" />
</jsp:include>
</body>
</html>

