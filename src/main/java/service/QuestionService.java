package service;


import exception.BadDataException;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import repository.QuestionRepository;
import util.LoaderResources;

import javax.servlet.http.HttpSession;

import static util.Constant.PARAMETER_REQUEST_FINISHED;
import static util.Constant.SESSION_ATTRIBUTE_QUESTION_ID;


@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestionService {

    static QuestionService INSTANCE;

    public static QuestionService getInstance() {
        if (INSTANCE == null) {
            synchronized (QuestionService.class) {
                if (INSTANCE == null) {
                    INSTANCE = new QuestionService();
                }
            }
        }
        return INSTANCE;
    }



    private QuestionService() {
    }


    public Integer getLastQuestionId() throws BadDataException {
        return QuestionRepository.getMaxId();
    }


    public Integer getQuestionIdFromSession(HttpSession session) throws BadDataException {
        Object objectQuestionId = session.getAttribute(SESSION_ATTRIBUTE_QUESTION_ID);
        Integer questionId;
        if (objectQuestionId == null) {
            questionId = 0;
            session.setAttribute(SESSION_ATTRIBUTE_QUESTION_ID, questionId);
        } else {
            questionId =  LoaderResources.convertObjectToClass(objectQuestionId, Integer.class);
        }
        return questionId;
    }


    public Integer getNextQuestionId(Integer questionId, Integer lastQuestionId, HttpSession session) throws BadDataException {
        if (lastQuestionId.equals(questionId)) {
            throw new BadDataException("Нарушена логика в работе программы. Не  установлен атрибут запроса "
                    + PARAMETER_REQUEST_FINISHED + " хотя был получен ответ на последний вопрос");
        }

        if (questionId > lastQuestionId) {
            throw new BadDataException("Нарушена логика в работе программы.  Установлен id запроса "
                    + questionId + " превышающий id последнего вопроса");
        }

        Integer nextQuestionId = questionId + 1;
        session.setAttribute(SESSION_ATTRIBUTE_QUESTION_ID, nextQuestionId);

        return nextQuestionId;
    }

}

