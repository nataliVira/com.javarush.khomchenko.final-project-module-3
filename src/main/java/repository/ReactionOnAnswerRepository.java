package repository;

import exception.BadDataException;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import model.ReactionOnAnswer;
import util.LoaderResources;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;



@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReactionOnAnswerRepository {

    private static final List<ReactionOnAnswer> tableReactions = new ArrayList<>();
    static ReactionOnAnswerRepository INSTANCE;

    private ReactionOnAnswerRepository() {
    }

    public static ReactionOnAnswerRepository getInstance() throws BadDataException {
        if (INSTANCE == null) {
            synchronized (ReactionOnAnswerRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new ReactionOnAnswerRepository();
                }
                Collection<? extends ReactionOnAnswer> objectList = LoaderResources.loadFromCsv("reactions.csv", ReactionOnAnswer.class);
                if (objectList != null) {
                    tableReactions.addAll(objectList);
                }
            }
        }
        return INSTANCE;
    }

    public static Optional<ReactionOnAnswer> findReactionOnAnswer(Integer answerId) {
        return tableReactions.stream().filter(reactionOnAnswer -> answerId.equals(reactionOnAnswer.getAnswerId())).findFirst();
    }

}