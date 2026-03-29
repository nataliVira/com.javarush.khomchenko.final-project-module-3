package servlet;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import service.QuizService;


import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

import static util.Constant.PARAMETER_REQUEST_ERROR;

@Slf4j
@WebServlet("/start-quiz")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuizServlet extends HttpServlet {

    QuizService quizService = QuizService.getInstance();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        log.info("[INFO] Starting a new game...");
        request.setCharacterEncoding("UTF-8");
        quizService.startQuiz(request);
        if (request.getAttribute(PARAMETER_REQUEST_ERROR) != null) {
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        } else {
            request.getRequestDispatcher("/quiz.jsp").forward(request, response);
        }
    }

}
