package service;

import model.Statistic;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import util.LoaderResources;
import javax.servlet.http.HttpSession;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static util.Constant.SESSION_ATTRIBUTE_STATISTIC;


@ExtendWith(MockitoExtension.class)

class StatisticServiceTest {

    @Mock
    private HttpSession session;

    private MockedStatic<LoaderResources> mockedLoaderResources;
    private StatisticService statisticService;


    @BeforeEach
    void setUp() {
        statisticService = StatisticService.getInstance();
        resetSingleton();
        mockedLoaderResources = mockStatic(LoaderResources.class);
    }


    @AfterEach
    void tearDown() {
        if (mockedLoaderResources != null) {
            mockedLoaderResources.close();
        }
    }


    private void resetSingleton() {

        try {
            java.lang.reflect.Field instanceField = StatisticService.class.getDeclaredField("INSTANCE");
            instanceField.setAccessible(true);
            instanceField.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to reset singleton", e);
        }
    }

    @Test
    void getInstance_ShouldReturnSameInstance() {
        StatisticService instance1 = StatisticService.getInstance();
        StatisticService instance2 = StatisticService.getInstance();
        assertSame(instance1, instance2);
    }


    @Test
    void getNewStatistic_ShouldReturnZeroedStatistic() {
        Statistic statistic = statisticService.getNewStatistic();
        assertNotNull(statistic);
        assertEquals(0, statistic.getNumberPlayedGames());
        assertEquals(0, statistic.getNumberWonGames());
        assertEquals(0, statistic.getNumberFiledGames());
    }


    @Test
    void updateStatistic_WhenSessionHasNoStatistic_ShouldCreateNewAndIncrement() {
        when(session.getAttribute(SESSION_ATTRIBUTE_STATISTIC)).thenReturn(null);

        statisticService.updateStatistic(session, true);
        ArgumentCaptor<Statistic> captor = ArgumentCaptor.forClass(Statistic.class);

        verify(session).setAttribute(eq(SESSION_ATTRIBUTE_STATISTIC), captor.capture());

        Statistic captured = captor.getValue();
        assertEquals(1, captured.getNumberPlayedGames());
        assertEquals(1, captured.getNumberWonGames());
        assertEquals(0, captured.getNumberFiledGames());
    }


    @Test
    void updateStatistic_Loss_ShouldIncrementFiledGames() {
        when(session.getAttribute(SESSION_ATTRIBUTE_STATISTIC)).thenReturn(null);
        statisticService.updateStatistic(session, false);

        ArgumentCaptor<Statistic> captor = ArgumentCaptor.forClass(Statistic.class);

        verify(session).setAttribute(eq(SESSION_ATTRIBUTE_STATISTIC), captor.capture());
        Statistic captured = captor.getValue();
        assertEquals(1, captured.getNumberPlayedGames());
        assertEquals(0, captured.getNumberWonGames());
        assertEquals(1, captured.getNumberFiledGames());
    }

}

