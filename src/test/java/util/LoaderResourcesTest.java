package util;

import exception.BadDataException;

import model.Answer;

import model.Question;

import model.ReactionOnAnswer;

import org.junit.jupiter.api.Assertions;

import org.junit.jupiter.api.Test;



import java.util.List;



class LoaderResourcesTest {



    @org.junit.jupiter.api.Test

    void loadFromCsvAnswersSuccess() throws BadDataException {

        List<Answer> resources = LoaderResources.loadFromCsv("answers.csv", Answer.class);

        System.out.println(resources);

        Assertions.assertTrue(resources != null && !resources.isEmpty());

        Assertions.assertEquals(18, resources.size());

    }



    @org.junit.jupiter.api.Test

    void loadFromCsvQuestionsSuccess() throws BadDataException {

        List<Question> resources = LoaderResources.loadFromCsv("questions.csv", Question.class);

        System.out.println(resources);

        Assertions.assertTrue(resources != null && !resources.isEmpty());

        Assertions.assertEquals(6, resources.size());

    }



    @org.junit.jupiter.api.Test

    void loadFromCsvReactionOnAnswerSuccess() throws BadDataException {

        List<ReactionOnAnswer> resources = LoaderResources.loadFromCsv("reactions.csv", ReactionOnAnswer.class);

        System.out.println(resources);

        Assertions.assertTrue(resources != null && !resources.isEmpty());

        Assertions.assertEquals(18, resources.size());

    }



    @Test

    void convertObjectToClass() throws BadDataException {

        Object object1 = "String";

        Object object2 = 1;

        Assertions.assertEquals(object1, LoaderResources.convertObjectToClass(object1, String.class));

        Assertions.assertEquals(object2, LoaderResources.convertObjectToClass(object2, Integer.class));



    }

}