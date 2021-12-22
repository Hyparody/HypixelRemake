<%@ page import="net.hypixel.goliath.session.GoliathSession" %>
<%
  GoliathSession sess = GoliathSession.getSession(request);

  if (request.getMethod().equalsIgnoreCase("POST")) {
    String username = request.getParameter("username");
    String password = request.getParameter("password");
    if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
      response.sendRedirect(request.getContextPath() + "/login.jsp");
      return;
    }

    sess.login(username, password).join();
  }

  if (sess.isLoggedIn()) {
    if (request.getParameter("redirect") != null)
      response.sendRedirect(request.getContextPath() + "/" + request.getParameter("redirect"));
    else
      response.sendRedirect(request.getContextPath() + "/index.jsp");
    return;
  }
%>

<%@include  file="/WEB-INF/login.html" %>
