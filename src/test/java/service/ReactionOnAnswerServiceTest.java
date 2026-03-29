package service;

import exception.BadDataException;
import model.ReactionOnAnswer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.ReactionOnAnswerRepository;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;

@ExtendWith(MockitoExtension.class)
class ReactionOnAnswerServiceTest {

    private MockedStatic<ReactionOnAnswerRepository> mockedRepo;

    private ReactionOnAnswerService reactionService;

    @BeforeEach
    void setUp() {
        reactionService = ReactionOnAnswerService.getInstance();
        resetSingleton();
        mockedRepo = mockStatic(ReactionOnAnswerRepository.class);
    }


    @AfterEach
    void tearDown() {
        if (mockedRepo != null) {
            mockedRepo.close();
        }
    }


    private void resetSingleton() {
        try {
            java.lang.reflect.Field instanceField = ReactionOnAnswerService.class.getDeclaredField("instance");
            instanceField.setAccessible(true);
            instanceField.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to reset singleton", e);
        }
    }


    @Test
    void getInstance_ShouldReturnSameInstance() {
        ReactionOnAnswerService instance1 = ReactionOnAnswerService.getInstance();
        ReactionOnAnswerService instance2 = ReactionOnAnswerService.getInstance();

        assertSame(instance1, instance2);
    }



    @Test
    void getReactionOnSuccessfulFinishQuest_ShouldReturnSuccessMessage() {
        ReactionOnAnswer reaction = reactionService.getReactionOnSuccessfulFinishQuest();

        assertNotNull(reaction);
        assertEquals("Квест успешно пройден!", reaction.getText());
    }


    @Test
    void getReactionOnUnsuccessfulFinishQuest_ShouldReturnFailureMessage() {
        ReactionOnAnswer reaction = reactionService.getReactionOnUnsuccessfulFinishQuest();

        assertNotNull(reaction);
        assertEquals("Квест провален. Выбранный сценарий поведения привел к гибели.", reaction.getText());
    }


    @Test
    void getReactionOnAnswer_WhenNotFound_ShouldReturnNull() throws BadDataException {
        mockedRepo.when(() -> ReactionOnAnswerRepository.findReactionOnAnswer(999))
                .thenReturn(Optional.empty());

        ReactionOnAnswer reaction = reactionService.getReactionOnAnswer(999);

        assertNull(reaction);
    }

}
