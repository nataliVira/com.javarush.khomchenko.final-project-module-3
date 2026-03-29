<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="util.Constant" %>

<html>
<head>
    <meta charset="UTF-8">
</head>
<body>

<%
    String errorMessage = (String) request.getAttribute(Constant.PARAMETER_REQUEST_ERROR);
%>

<p>Error: <strong><%= errorMessage %></strong></p>
<form action="index.jsp" method="get">
    <button type="submit">Перезапустить</button>
</form>
</body>
</html>