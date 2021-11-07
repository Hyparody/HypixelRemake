<%@ page import="net.hypixel.goliath.GoliathMain" %>

<jsp:include page="templates/defaults.jsp" />
<jsp:include page="templates/navbar.jsp" />

<p><%= GoliathMain.instance.connection.isOpen() %></p>