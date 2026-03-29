package service;

import model.Answer;
import model.Gamer;
import model.Question;
import model.Statistic;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.QuestionRepository;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static util.Constant.*;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    GamerService gamerService;
    @Mock
    AnswerService answerService;
    @Mock
    StatisticService statisticService;
    @Mock
    QuestionService questionService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpSession session;
    private MockedStatic<QuestionRepository> mockedQuestionRepo;
    private MockedStatic<AnswerService> mockedAnswerService;
    private MockedStatic<GamerService> mockedGamerService;
    private MockedStatic<StatisticService> mockedStatisticService;
    private MockedStatic<QuestionService> mockedQuestionService;


    private QuizService quizService;

    @BeforeEach
    void setUp() {
        resetSingleton();

        lenient().when(request.getSession()).thenReturn(session);

        mockedAnswerService = mockStatic(AnswerService.class);
        mockedGamerService = mockStatic(GamerService.class);
        mockedStatisticService = mockStatic(StatisticService.class);
        mockedQuestionService = mockStatic(QuestionService.class);
        mockedQuestionRepo = mockStatic(QuestionRepository.class);

        mockedAnswerService.when(AnswerService::getInstance).thenReturn(answerService);
        mockedGamerService.when(GamerService::getInstance).thenReturn(gamerService);
        mockedStatisticService.when(StatisticService::getInstance).thenReturn(statisticService);
        mockedQuestionService.when(QuestionService::getInstance).thenReturn(questionService);

        quizService = QuizService.getInstance();
    }

    @AfterEach
    void tearDown() {
        if (mockedQuestionRepo != null) mockedQuestionRepo.close();
        if (mockedAnswerService != null) mockedAnswerService.close();
        if (mockedGamerService != null) mockedGamerService.close();
        if (mockedStatisticService != null) mockedStatisticService.close();
        if (mockedQuestionService != null) mockedQuestionService.close();
    }

    private void resetSingleton() {
        try {
            java.lang.reflect.Field instanceField = QuizService.class.getDeclaredField("INSTANCE");
            instanceField.setAccessible(true);
            instanceField.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getInstance_ShouldReturnSameInstance() {
        QuizService instance1 = QuizService.getInstance();
        QuizService instance2 = QuizService.getInstance();

        assertSame(instance1, instance2);
    }

    @Test
    void startQuizWhenGamerIsNullShouldCreateNewGamer() throws Exception {

        int currentQuestionId = 0;
        int lastQuestionId = 10;
        int nextQuestionId = 1;
        int currentGamerLives = 10;

        when(request.getSession()).thenReturn(session);

        when(session.getAttribute(SESSION_ATTRIBUTE_GAMER)).thenReturn(null);
        Gamer newGamer = Gamer.builder().currentLives(currentGamerLives).build();
        when(gamerService.getNewGamer()).thenReturn(newGamer);

        Statistic statistic = Statistic.builder().build();
        when(session.getAttribute(SESSION_ATTRIBUTE_STATISTIC)).thenReturn(statistic);

        when(questionService.getLastQuestionId()).thenReturn(lastQuestionId);
        when(questionService.getQuestionIdFromSession(session)).thenReturn(currentQuestionId);
        doNothing().when(answerService).handleAnswer(request, session, false);
        when(questionService.getNextQuestionId(any(), any(), any())).thenReturn(nextQuestionId);

        Question nextQuestion = new Question();
        nextQuestion.setId(1);
        mockedQuestionRepo.when(() -> QuestionRepository.getQuestionById(nextQuestionId)).thenReturn(Optional.of(nextQuestion));

        Answer answer = new Answer();
        when(answerService.getAnswersByQuestionId(nextQuestionId)).thenReturn(List.of(answer));


        quizService.startQuiz(request);

        verify(session).setAttribute(SESSION_ATTRIBUTE_GAMER, newGamer);
        verify(session, never()).setAttribute(eq(SESSION_ATTRIBUTE_STATISTIC), any());
        verify(session).setAttribute(SESSION_ATTRIBUTE_QUESTION_ID, nextQuestionId);
    }

}

