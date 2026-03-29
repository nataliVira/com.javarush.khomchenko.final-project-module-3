package service;


import exception.BadDataException;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import repository.QuestionRepository;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import static util.Constant.*;

@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuizService {

    static QuizService INSTANCE;

    public static QuizService getInstance() {
        if (INSTANCE == null) {
            synchronized (QuizService.class) {
                if (INSTANCE == null) {
                    INSTANCE = new QuizService();
                }
            }
        }
        return INSTANCE;
    }

    GamerService gamerService = GamerService.getInstance();
    StatisticService statisticService = StatisticService.getInstance();
    AnswerService answerService = AnswerService.getInstance();
    QuestionService questionService = QuestionService.getInstance();

    private QuizService() {
    }

    public void startQuiz(HttpServletRequest request) {
        HttpSession session = request.getSession();
        if (session.getAttribute(SESSION_ATTRIBUTE_GAMER) == null) {
            session.setAttribute(SESSION_ATTRIBUTE_GAMER, gamerService.getNewGamer());
        }

        if (session.getAttribute(SESSION_ATTRIBUTE_STATISTIC) == null) {
            session.setAttribute(SESSION_ATTRIBUTE_STATISTIC, statisticService.getNewStatistic());
        }

        try {
            Integer lastQuestionId = questionService.getLastQuestionId();
            Integer questionId = questionService.getQuestionIdFromSession(session);
            log.info("lastQuestionId = {}, questionId = {}", lastQuestionId, questionId);
            answerService.handleAnswer(request, session, lastQuestionId.equals(questionId));

            if (request.getAttribute(PARAMETER_REQUEST_FINISHED) != null) {
                return;
            }

            Integer nextQuestionId = questionService.getNextQuestionId(questionId, lastQuestionId, session);

            request.setAttribute(PARAMETER_REQUEST_QUESTION, QuestionRepository.getQuestionById(nextQuestionId)
                    .orElseThrow(() -> new BadDataException("Объект Question с id " + nextQuestionId + " не найден")));
            request.setAttribute(PARAMETER_REQUEST_ANSWERS, answerService.getAnswersByQuestionId(nextQuestionId));
            session.setAttribute(SESSION_ATTRIBUTE_QUESTION_ID, nextQuestionId);
        } catch (Exception e) {
            handleError(request, e, session);
        }
    }


    private void handleError(HttpServletRequest request, Exception e, HttpSession session) {
        log.error(e.getMessage(), e);
        request.setAttribute(PARAMETER_REQUEST_ERROR, e.getMessage());
        session.removeAttribute(SESSION_ATTRIBUTE_QUESTION_ID);
    }

}

