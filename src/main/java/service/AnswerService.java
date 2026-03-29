package service;

import exception.BadDataException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import list.TypeAnswer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import model.Answer;
import model.ReactionOnAnswer;
import repository.AnswerRepository;

import java.util.List;
import static util.Constant.*;


@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AnswerService {

    static AnswerService INSTANCE;

    StatisticService statisticService = StatisticService.getInstance();
    ReactionOnAnswerService reactionOnAnswerService = ReactionOnAnswerService.getInstance();
    GamerService gamerService = GamerService.getInstance();

    private AnswerService() {
    }

    public static AnswerService getInstance() {
        if (INSTANCE == null) {
            synchronized (AnswerService.class) {
                if (INSTANCE == null) {
                    INSTANCE = new AnswerService();
                }
            }
        }
        return INSTANCE;
    }


    public List<Answer> getAnswersByQuestionId(Integer questionId) throws BadDataException {
        List<Answer> answers = AnswerRepository.getAnswersByQuestionId(questionId);
        if (answers.isEmpty()) {
            throw new BadDataException("Не найдены варианты ответов для запроса с id " + questionId);
        }
        return answers;
    }


    public void handleAnswer(HttpServletRequest request, HttpSession session, boolean isLastAnswer) throws BadDataException {
        String[] answerIds = request.getParameterValues(PARAMETER_REQUEST_ANSWER_ID);
        if (answerIds == null || answerIds.length == 0) {
            return;
        }
        String answerId = answerIds[0];
        log.info("Answer ID: " + answerId);
        Integer answerIdInt = convertToInteger(answerId);

        Answer answer = AnswerRepository.findAnswerById(answerIdInt)
                .orElseThrow(() -> new BadDataException("Объект Answer  c id " + answerId + " не найден"));

        boolean isAlive = true;

        TypeAnswer typeAnswer = answer.getTypeAnswer();
        if (typeAnswer == null) {
            throw new BadDataException("Не найден тип ответа для ответа с id " + answerId);
        }

        Object gamerObject = session.getAttribute(SESSION_ATTRIBUTE_GAMER);
        if (typeAnswer == TypeAnswer.FAIL) {
            setFinished(request, session);
            isAlive = false;
            statisticService.updateStatistic(session, false);
        } else if (typeAnswer == TypeAnswer.NEUTRAL) {
            isAlive = gamerService.isAlive(gamerObject, true);
            if (!isAlive) {
                setFinished(request, session);
                statisticService.updateStatistic(session, false);
            }

            if (isLastAnswer) {
                setFinished(request, session);
                if (isAlive) {
                    statisticService.updateStatistic(session, true);
                } else {
                    statisticService.updateStatistic(session, false);
                }
            }
        } else if (typeAnswer == TypeAnswer.SUCCESS && isLastAnswer) {
            setFinished(request, session);
            statisticService.updateStatistic(session, true);
        }
        setReactionOnAnswer(request, answer, isAlive, isLastAnswer, gamerObject);
    }


    private void setReactionOnAnswer(HttpServletRequest request,
                                     Answer answer,
                                     boolean isAlive,
                                     boolean isLastAnswer,
                                     Object gamerObject) throws BadDataException {
        Integer answerIdInt = answer.getId();
        ReactionOnAnswer reactionOnAnswer = getReactionOnAnswer(answerIdInt);

        if (isLastAnswer) {
            if (!isAlive) {
                if (reactionOnAnswer == null) {
                    reactionOnAnswer = reactionOnAnswerService.getReactionOnUnsuccessfulFinishQuest();
                }
                request.setAttribute(PARAMETER_REQUEST_REACTION, reactionOnAnswer);
                return;
            } else {
                if (gamerObject == null) {
                    throw new BadDataException("В сессии отсутствует объект типа Gamer");
                }
                if (gamerService.isFullLife(gamerObject)) {
                    answerIdInt = getIdSuccessAnswerToQuestion(answer.getQuestionId());
                } else {
                    answerIdInt = getIdNeutralAnswerToQuestion(answer.getQuestionId());
                }
                reactionOnAnswer = reactionOnAnswerService.getReactionOnAnswer(answerIdInt);
                if (reactionOnAnswer == null) {
                    reactionOnAnswer = reactionOnAnswerService.getReactionOnSuccessfulFinishQuest();
                }
                request.setAttribute(PARAMETER_REQUEST_REACTION, reactionOnAnswer);
                return;
            }
        } else {
            if (!isAlive) {
                reactionOnAnswer = reactionOnAnswerService.getReactionOnAnswer(answerIdInt);
                if (reactionOnAnswer == null) {
                    reactionOnAnswer = reactionOnAnswerService.getReactionOnUnsuccessfulFinishQuest();
                }
            }
        }

        if (reactionOnAnswer != null) {
            request.setAttribute(PARAMETER_REQUEST_REACTION, reactionOnAnswer);
        }
    }

    private void setFinished(HttpServletRequest request, HttpSession session) {
        request.setAttribute(PARAMETER_REQUEST_FINISHED, true);
        session.removeAttribute(SESSION_ATTRIBUTE_GAMER);
    }


    private ReactionOnAnswer getReactionOnAnswer(Integer answerId) throws BadDataException {
        return reactionOnAnswerService.getReactionOnAnswer(answerId);
    }


    private Integer convertToInteger(String answerId) throws BadDataException {
        try {
            return Integer.parseInt(answerId);
        } catch (NumberFormatException e) {
            log.error(e.getMessage(), e);
            throw new BadDataException("Неверный формат ответа id запроса. Должно быть целое число");
        }
    }


    private Integer getIdNeutralAnswerToQuestion(Integer questionID) {
        Answer neutralOptional = AnswerRepository.getAnswersByQuestionId(questionID)
                .stream()
                .filter(a -> a.getTypeAnswer() == TypeAnswer.NEUTRAL)
                .findFirst().orElse(null);
        return neutralOptional == null ? null : neutralOptional.getId();
    }


    private Integer getIdSuccessAnswerToQuestion(Integer questionID) {
        Answer neutralOptional = AnswerRepository.getAnswersByQuestionId(questionID)
                .stream()
                .filter(a -> a.getTypeAnswer() == TypeAnswer.SUCCESS)
                .findFirst().orElse(null);
        return neutralOptional == null ? null : neutralOptional.getId();
    }

}




