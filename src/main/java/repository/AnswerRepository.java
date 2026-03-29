package repository;

import exception.BadDataException;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import model.Answer;
import util.LoaderResources;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;



@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AnswerRepository {

    static AnswerRepository INSTANCE;
    static List<Answer> tableAnswers = new ArrayList<>();

    private AnswerRepository() {
    }

    public static AnswerRepository getInstance() throws BadDataException {
        if (INSTANCE == null) {
            synchronized (AnswerRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new AnswerRepository();
                }
                Collection<? extends Answer> objectList = LoaderResources.loadFromCsv("answers.csv", Answer.class);

                if (objectList != null) {
                    tableAnswers.addAll(objectList);
                }
            }
        }
        return INSTANCE;
    }


    public static List<Answer> getAnswersByQuestionId(Integer questionId) {
        return tableAnswers.stream()
                .filter(answer -> answer.getQuestionId().equals(questionId))
                .collect(Collectors.toList());
    }

    public static Optional<Answer> findAnswerById(Integer id) {
        return tableAnswers.stream().filter(answer -> answer.getId().equals(id)).findFirst();
    }

}

