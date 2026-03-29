package service;

import static org.junit.jupiter.api.Assertions.*;
import exception.BadDataException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.QuestionRepository;
import util.LoaderResources;
import javax.servlet.http.HttpSession;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static util.Constant.SESSION_ATTRIBUTE_QUESTION_ID;


@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {

    @Mock
    private HttpSession session;

    private MockedStatic<QuestionRepository> mockedQuestionRepo;

    private MockedStatic<LoaderResources> mockedLoaderResources;

    private QuestionService questionService;


    @BeforeEach
    void setUp() {
        resetSingleton();

        mockedQuestionRepo = mockStatic(QuestionRepository.class);
        mockedLoaderResources = mockStatic(LoaderResources.class);

        questionService = QuestionService.getInstance();
    }

    @AfterEach
    void tearDown() {
        if (mockedQuestionRepo != null) mockedQuestionRepo.close();
        if (mockedLoaderResources != null) mockedLoaderResources.close();
    }


    private void resetSingleton() {
        try {
            java.lang.reflect.Field instanceField = QuestionService.class.getDeclaredField("INSTANCE");
            instanceField.setAccessible(true);
            instanceField.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Test
    void getInstanceShouldReturnSameInstance() {
        QuestionService instance1 = QuestionService.getInstance();
        QuestionService instance2 = QuestionService.getInstance();
        assertSame(instance1, instance2);
    }

    @Test
    void getLastQuestionIdShouldReturnMaxIdFromRepository() throws BadDataException {
        mockedQuestionRepo.when(QuestionRepository::getMaxId).thenReturn(5);

        Integer lastId = questionService.getLastQuestionId();

        assertEquals(5, lastId);
        mockedQuestionRepo.verify(QuestionRepository::getMaxId, times(1));
    }


    @Test
    void getQuestionIdFromSessionWhenNullInSessionShouldReturnZeroAndSetAttribute() throws BadDataException {
        when(session.getAttribute(SESSION_ATTRIBUTE_QUESTION_ID)).thenReturn(null);

        Integer questionId = questionService.getQuestionIdFromSession(session);

        assertEquals(0, questionId);
        verify(session).setAttribute(SESSION_ATTRIBUTE_QUESTION_ID, 0);
    }


    @Test
    void getQuestionIdFromSessionWhenValueExistsShouldConvertAndReturn() throws BadDataException {
        when(session.getAttribute(SESSION_ATTRIBUTE_QUESTION_ID)).thenReturn("1");

        mockedLoaderResources.when(() -> LoaderResources.convertObjectToClass("1", Integer.class))
                .thenReturn(1);

        Integer questionId = questionService.getQuestionIdFromSession(session);

        assertEquals(1, questionId);
        verify(session, never()).setAttribute(anyString(), any());
    }


    @Test
    void getNextQuestionIdNormalFlowShouldIncrementAndSetInSession() throws BadDataException {
        Integer currentId = 1;
        Integer lastId = 5;

        Integer nextId = questionService.getNextQuestionId(currentId, lastId, session);

        assertEquals(2, nextId);
        verify(session, times(1)).setAttribute(SESSION_ATTRIBUTE_QUESTION_ID, 2);
    }

}

