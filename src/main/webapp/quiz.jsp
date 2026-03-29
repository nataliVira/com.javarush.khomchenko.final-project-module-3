<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="model.Statistic" %>

<html>
<head>
    <title>Квест</title>
    <meta charset="UTF-8">
</head>
<body>

<c:choose>
    <c:when test="${empty finished or not finished}">
        <h3>Квест</h3>

        <p><strong>Вопрос:</strong> ${question.text}</p>

        <form action="start-quiz" method="post">
            <p><strong>Выберите ответ:</strong></p>
            <c:forEach var="answer" items="${answers}">
                <label>
                    <input type="radio" name="answerIds" value="${answer.id}" required/>
                        ${answer.text}
                </label><br/>
            </c:forEach>
            <br>
            <button type="submit">Ответить</button>
        </form>

        <c:if test="${not empty reaction}">
            <p><em>${reaction.text}</em></p>
        </c:if>
    </c:when>


    <c:otherwise>
        <h3>Викторина завершена!</h3>
        <c:if test="${not empty reaction}">
            <p><em>${reaction.text}</em></p>
        </c:if>
        <form action="index.jsp" method="get">
            <button type="submit">Начать заново</button>
        </form>
    </c:otherwise>
</c:choose>

<br>
<hr>
<div class="stats">
    <strong>Статистика:</strong><br>
    Сыграно: ${statistic.numberPlayedGames}<br>
    Выиграно: ${statistic.numberWonGames}<br>
    Провалено: ${statistic.numberFiledGames}

</div>
</body>
</html>