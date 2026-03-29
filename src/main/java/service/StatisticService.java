package service;

import javax.servlet.http.HttpSession;
import exception.BadDataException;
import lombok.experimental.FieldDefaults;
import model.Statistic;
import util.LoaderResources;

import static util.Constant.SESSION_ATTRIBUTE_STATISTIC;

@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class StatisticService {

    static StatisticService INSTANCE;

    public static StatisticService getInstance() {
        if (INSTANCE == null) {
            synchronized (StatisticService.class) {
                if (INSTANCE == null) {
                    INSTANCE = new StatisticService();
                }
            }
        }
        return INSTANCE;
    }



    private StatisticService() {
    }

    public Statistic getNewStatistic() {
        return  Statistic.builder()
                .numberPlayedGames(0)
                .numberWonGames(0)
                .numberFiledGames(0)
                .build();
    }


    public void updateStatistic(HttpSession session, boolean isWon) {
        Object objectStatistic = session.getAttribute(SESSION_ATTRIBUTE_STATISTIC);
        Statistic statistic;
        if (objectStatistic == null) {
            statistic = getNewStatistic();
            session.setAttribute(SESSION_ATTRIBUTE_STATISTIC, statistic);
        } else {
            try {
                statistic = LoaderResources.convertObjectToClass(objectStatistic, Statistic.class);
            } catch (BadDataException e) {
                statistic = getNewStatistic();
            }
        }

        if (isWon) {
            statistic.setNumberWonGames(statistic.getNumberWonGames() + 1);
        } else {
            statistic.setNumberFiledGames(statistic.getNumberFiledGames() + 1);
        }
        statistic.setNumberPlayedGames(statistic.getNumberPlayedGames() + 1);
    }

}
