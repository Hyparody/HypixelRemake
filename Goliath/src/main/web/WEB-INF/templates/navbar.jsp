<%@ page import="net.hypixel.goliath.session.GoliathSession" %>
<%@ page import="net.hypixel.goliath.GoliathAccount" %>
<%
    GoliathSession sess = GoliathSession.getSession(request);
    GoliathAccount account = sess.account;
%>

<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/navbar.css">

<style>
    @import url('https://fonts.googleapis.com/css2?family=Inter:wght@900&display=swap');
</style>

<nav class="navbar">
    <div>
        <div><a href="${pageContext.request.contextPath}/index.jsp">Home</a></div>
        <div><a href="${pageContext.request.contextPath}/userlookup.jsp">User Lookup</a></div>
        <div><a href="${pageContext.request.contextPath}/punisher.jsp">Punisher</a></div>
        <div><a href="${pageContext.request.contextPath}/status.jsp">Status</a></div>
        <div><a href="${pageContext.request.contextPath}/chat.jsp">Chat</a></div>
    </div>
    <% if (account == null) { %>
    <a style="display: block;" id="nav-login" href="${pageContext.request.contextPath}/login.jsp">Login</a>
    <% } else { %>
    <img id="profile-image" onclick="dropdown()"
         src="data:image/png;base64,<%= account.getProfileImage() %>"
         alt="Avatar">
    <% } %>
</nav>

<% if (account != null) { %>
<div id="drop" class="dropdown" style="display: none;">
    <img src="data:image/png;base64,<%= account.getProfileImage() %>"
         alt="Avatar">
    <p id="name"><%= account.getUsername() %></p>
    <!-- <p id="mail">admin@hyparody.net</p> -->
    <div class="bottom">
        <button id="profile">Profile</button>
        <button id="logout" onclick="window.location.href = '${pageContext.request.contextPath}/logout.jsp'">Logout</button>
    </div>
</div>
<% } %>

<script>
    const tar = document.getElementById('drop').style;

    function dropdown() {
        if (tar.display === 'block') {
            tar.display = 'none';
        } else tar.display = 'block';
    }

    window.onclick = e => {
        if (!Array.from(e.path).find(n => n.id === 'drop' || n.id === "profile-image")) {
            tar.display = 'none';
        }
    }
</script>