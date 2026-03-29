package service;

import exception.BadDataException;
import model.Gamer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GamerServiceTest {

    @Mock
    private GamePropertyService gamePropertyService;

    private GamerService gamerService;

    MockedStatic<GamePropertyService> mockedStaticGamePropertyService;

    private final int MAX_LIVES = 3;

    @BeforeEach
    void setUp() {
        resetGamerServiceSingleton();

        mockedStaticGamePropertyService =
                mockStatic(GamePropertyService.class);
        mockedStaticGamePropertyService.when(GamePropertyService::getInstance).thenReturn(gamePropertyService);
        gamerService =  GamerService.getInstance();
        lenient().when(gamePropertyService.getNumberErrors()).thenReturn(MAX_LIVES);
    }

    @AfterEach
    void tearDown(){
        if (mockedStaticGamePropertyService != null) mockedStaticGamePropertyService.close();
    }

    private void resetGamerServiceSingleton() {
        try {
            Field instanceField = GamerService.class.getDeclaredField("instance");
            instanceField.setAccessible(true);
            instanceField.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException("Cannot reset GamerService singleton", e);
        }
    }

    @Test
    void isAliveWhenMistakeAndStillAlive_ShouldReturnTrue() throws BadDataException {
        Gamer gamer = Gamer.builder().currentLives(2).build();

        boolean result = gamerService.isAlive(gamer, true);

        assertTrue(result);
        assertEquals(1, gamer.getCurrentLives());
    }

    @Test
    void isAliveWhenMistakeAndNoLivesLeftShouldReturnFalse() throws BadDataException {
        Gamer gamer = Gamer.builder().currentLives(1).build();

        boolean result = gamerService.isAlive(gamer, true);

        assertFalse(result);
        assertEquals(0, gamer.getCurrentLives());
    }


    @Test
    void isFullLifeWhenFullLivesShouldReturnTrue() throws BadDataException {
        Gamer gamer = Gamer.builder().currentLives(3).build();
        boolean isFull = gamerService.isFullLife(gamer);

        assertTrue(isFull);
        verify(gamePropertyService, times(1)).getNumberErrors();
    }


    @Test
    void isFullLifeWhenLessThanMaxShouldReturnFalse() throws BadDataException {
        Gamer gamer = Gamer.builder().currentLives(2).build();
        boolean result = gamerService.isFullLife(gamer);

        assertFalse(result);
    }


    @Test
    void getNewGamerShouldReturnGamerWithMaxLives() {
        Gamer newGamer = gamerService.getNewGamer();
        assertNotNull(newGamer);
        assertEquals(MAX_LIVES, newGamer.getCurrentLives());
    }

}



