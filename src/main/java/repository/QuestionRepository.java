package repository;

import exception.BadDataException;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import model.Question;
import util.LoaderResources;


import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;



@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestionRepository {

    static QuestionRepository INSTANCE;
    static  List<Question> tableQuestions = new ArrayList<>();

    public static QuestionRepository getInstance() throws BadDataException {
        if (INSTANCE == null) {
            synchronized (QuestionRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new QuestionRepository();
                }
                Collection<? extends Question> objectList = LoaderResources.loadFromCsv("questions.csv", Question.class);
                if(objectList != null) {
                    tableQuestions.addAll(objectList);
                }
            }
        }
        return INSTANCE;
    }


    private QuestionRepository() {
    }


    public static Optional<Question> getQuestionById(Integer id) {
        return tableQuestions.stream().filter(question -> id.equals(question.getId())).findFirst();
    }


    public static Integer getMaxId() throws BadDataException {
        return tableQuestions.stream()
                .map(Question::getId)
                .max(Integer::compareTo)
                .orElseThrow(() -> new BadDataException("В репозитории нет вопросов"));
    }

}