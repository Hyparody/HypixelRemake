<%@ page import="net.hypixel.goliath.session.GoliathSession" %>
<%@ page import="java.util.UUID" %>
<%
    GoliathSession sess = GoliathSession.getSession(request);

    if (request.getMethod().equalsIgnoreCase("POST")) {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        sess.login(username, password);

        sess.accountId = UUID.randomUUID();
    }

    if (sess.isLoggedIn()) {
        if (request.getParameter("redirect") != null)
            response.sendRedirect(request.getContextPath() + request.getParameter("redirect"));
        else
            response.sendRedirect(request.getContextPath());
        return;
    }
%>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <jsp:include page="WEB-INF/templates/defaults.jsp" />
    <jsp:include page="WEB-INF/templates/form.jsp" />
    <link rel="stylesheet" href="css/login.css">
    <title>Goliath Login</title>
</head>
<body>
<div id="login_parent">
    <form id="login_form" action="" method="post">
        <div class="login_header">
            <h1>Goliath</h1>
        </div>
        <div class="login_input">
            <input type="text" id="username" name="username" placeholder="Username"/>
        </div>
        <div class="login_input">
            <input type="password" id="password" name="password" placeholder="Password"/>
        </div>
        <button id="login" type="submit">Log In</button>
    </form>
</div>
</body>
</html>
