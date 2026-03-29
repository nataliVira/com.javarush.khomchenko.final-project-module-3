package service;


import exception.BadDataException;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import model.ReactionOnAnswer;
import repository.ReactionOnAnswerRepository;

@Slf4j
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class ReactionOnAnswerService {

    static ReactionOnAnswerService instance;

    public static ReactionOnAnswerService getInstance() {
        if (instance == null) {
            synchronized (ReactionOnAnswerService.class) {
                if (instance == null) {
                    instance = new ReactionOnAnswerService();
                }
            }
        }
        return instance;
    }

    private ReactionOnAnswerService() {
    }

    public ReactionOnAnswer getReactionOnSuccessfulFinishQuest() {
        ReactionOnAnswer reactionOnAnswer = new ReactionOnAnswer();
        reactionOnAnswer.setText("Квест успешно пройден!");
        return reactionOnAnswer;
    }



    public ReactionOnAnswer getReactionOnAnswer(Integer answerId) throws BadDataException {
        return ReactionOnAnswerRepository.findReactionOnAnswer(answerId).orElse(null);
    }

    public ReactionOnAnswer getReactionOnUnsuccessfulFinishQuest() {
        ReactionOnAnswer reactionOnAnswer = new ReactionOnAnswer();
        reactionOnAnswer.setText("Квест провален. Выбранный сценарий поведения привел к гибели.");
        return reactionOnAnswer;
    }

}