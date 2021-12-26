<%@ page import="net.hypixel.goliath.session.GoliathSession" %>
<%
    GoliathSession sess = GoliathSession.getSession(request);
    if (!sess.isLoggedIn()) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    } else {
%>
<script>window.goliath_session = "<%= sess.token %>"</script>
<% } %>

<%@include  file="/WEB-INF/main.html" %>

