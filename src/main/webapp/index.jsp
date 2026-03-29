<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.UUID" %>
<%@ page import="util.Constant" %>

<html>
<head>
    <title>Start Quiz</title>
</head>
<body>

<h2>Квест</h2>

<br>
<p>**Персонажи:**<br>
    - **Иван Васильевич** — мудрый, но простоватый командир.<br>
    - **Петька** — верный ординарец, немного трусливый, но находчивый.
</p>

<p>**Начало:**
    Машина времени даёт сбой — вместо Москвы XVI века Иван Васильевич и Петька оказываются посреди бескрайней пустыни.
</p>

<p>**Примечание**<br>
    Один из ответов - переход к следующему шагу без потери жизни.<br>
    Другой — минус одна жизнь.<br>
    Третий — **мгновенная гибель**.<br>
    Если на последнем вопросе жизней будет меньше, чем вначале — финал будет хуже.
</p>

<%
    session.removeAttribute(Constant.SESSION_ATTRIBUTE_QUESTION_ID);
    String sessionId = (String) session.getAttribute(Constant.SESSION_ATTRIBUTE_SESSION_ID);
    if (sessionId == null) {
        sessionId = UUID.randomUUID().toString();
    }

    session.setAttribute(Constant.SESSION_ATTRIBUTE_SESSION_ID, sessionId);
%>


<form action="start-quiz" method="post">
    <button type="submit">Начать</button>
</form>

</body>
</html>