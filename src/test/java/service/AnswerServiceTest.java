package service;

import exception.BadDataException;
import list.TypeAnswer;
import model.Answer;
import model.ReactionOnAnswer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.AnswerRepository;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static util.Constant.PARAMETER_REQUEST_ANSWER_ID;

@ExtendWith(MockitoExtension.class)
class AnswerServiceTest {

    private final List<Answer> answersList = new ArrayList<>();
    MockedStatic<StatisticService> staticMockStatisticService;
    MockedStatic<ReactionOnAnswerService> staticMockReactionOnAnswerService;
    MockedStatic<GamerService> staticMockGamerService;
    MockedStatic<AnswerRepository> staticMockAnswerRepository;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpSession session;
    @Mock
    private AnswerRepository answerRepository;
    @Mock
    private StatisticService statisticService;
    @Mock
    private ReactionOnAnswerService reactionOnAnswerService;
    @Mock
    private GamerService gamerService;
    @InjectMocks
    private AnswerService answerService;

    @BeforeEach
    void setUp() {
        resetAnswerServiceSingleton();

        staticMockStatisticService = mockStatic(StatisticService.class);
        staticMockReactionOnAnswerService = mockStatic(ReactionOnAnswerService.class);
        staticMockGamerService = mockStatic(GamerService.class);
        staticMockAnswerRepository = mockStatic(AnswerRepository.class);

        staticMockStatisticService.when(StatisticService::getInstance).thenReturn(statisticService);
        staticMockReactionOnAnswerService.when(ReactionOnAnswerService::getInstance).thenReturn(reactionOnAnswerService);
        staticMockGamerService.when(GamerService::getInstance).thenReturn(gamerService);

        answerService = AnswerService.getInstance();

        Answer answer1 = new Answer();
        answer1.setId(1);
        answer1.setQuestionId(1);
        answer1.setText("answer1");
        answer1.setTypeAnswer(TypeAnswer.SUCCESS);

        Answer answer2 = new Answer();
        answer2.setId(1);
        answer2.setQuestionId(1);
        answer2.setText("answer2");
        answer2.setTypeAnswer(TypeAnswer.NEUTRAL);

        answersList.add(answer1);
        answersList.add(answer2);
    }

    @AfterEach
    void tearDown() {
        if (staticMockStatisticService != null) staticMockStatisticService.close();
        if (staticMockReactionOnAnswerService != null) staticMockReactionOnAnswerService.close();
        if (staticMockGamerService != null) staticMockGamerService.close();
        if (staticMockAnswerRepository != null) staticMockAnswerRepository.close();
    }

    private void resetAnswerServiceSingleton() {
        try {
            Field instanceField = AnswerService.class.getDeclaredField("INSTANCE");
            instanceField.setAccessible(true);
            instanceField.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException("Cannot reset AnswerService singleton", e);
        }
    }


    @Test
    void getAnswersByQuestionIdShouldReturnAnswersWhenExist() throws BadDataException {

        staticMockAnswerRepository.when(() -> AnswerRepository.getAnswersByQuestionId(1))
                .thenReturn(answersList);

        List<Answer> result = answerService.getAnswersByQuestionId(1);

        assertNotNull(result);
        assertEquals(2, result.size());
        staticMockAnswerRepository.verify(() -> AnswerRepository.getAnswersByQuestionId(1), times(1));
    }

    @Test
    void getAnswersByQuestionIdShouldThrowExceptionWhenNotFound() {
        staticMockAnswerRepository.when(() -> AnswerRepository.getAnswersByQuestionId(999)).thenReturn(Collections.emptyList());

        BadDataException thrown = assertThrows(BadDataException.class, () -> {
            answerService.getAnswersByQuestionId(999);
        });
        assertTrue(thrown.getMessage().contains("Не найдены варианты ответов"));
    }

    @Test
    void getAnswersByQuestionIdShouldThrowExceptionWhenTypeAnswerNull() {
        String answerIdStr = "1";
        Integer answerId = 1;
        Answer answer = new Answer();

        when(request.getParameterValues(PARAMETER_REQUEST_ANSWER_ID)).thenReturn(new String[]{answerIdStr});
        answer.setId(answerId);
        staticMockAnswerRepository.when(() -> AnswerRepository.findAnswerById(answerId))
                .thenReturn(Optional.of(answer));

        BadDataException thrown = assertThrows(BadDataException.class, () -> {
            answerService.handleAnswer(request, session, false);
        });
        assertTrue(thrown.getMessage().contains("Не найден тип ответа для ответа с id"));
    }

    @Test
    void getAnswersByQuestionIdShouldSetParameterRequestFinishedWhenAnswerTypeFail() throws BadDataException {
        String answerIdStr = "1";
        Integer answerId = 1;
        Answer answer = new Answer();
        answer.setId(answerId);
        answer.setTypeAnswer(TypeAnswer.FAIL);

        when(request.getParameterValues(PARAMETER_REQUEST_ANSWER_ID)).thenReturn(new String[]{answerIdStr});
        answer.setId(answerId);
        staticMockAnswerRepository.when(() -> AnswerRepository.findAnswerById(answerId))
                .thenReturn(Optional.of(answer));
        doNothing().when(statisticService).updateStatistic(session, false);
        ReactionOnAnswer reactionOnAnswer = new ReactionOnAnswer();
        reactionOnAnswer.setText("Reaction on fail");
        when(reactionOnAnswerService.getReactionOnAnswer(answerId)).thenReturn(reactionOnAnswer);

        answerService.handleAnswer(request, session, false);

        verify(statisticService, times(1)).updateStatistic(session, false);
        verify(request).setAttribute(eq("finished"), eq(true));
    }

}


