<script type="text/javascript" src="${pageContext.request.contextPath}/js/commons.js"></script>
<%
    String scripts = request.getParameter("scripts");
    if (scripts == null) return;
    String[] srcs = scripts.split(",");
    for (String str : srcs) {
%>
<script type="text/javascript" src="${pageContext.request.contextPath}/js/<%=str%>.js"></script>
<%
    }
%>