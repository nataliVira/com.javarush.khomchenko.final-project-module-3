package service;

import exception.BadDataException;
import lombok.experimental.FieldDefaults;
import model.Gamer;

import util.LoaderResources;



@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class GamerService {

    static GamerService instance;

    public static GamerService getInstance() {
        if (instance == null) {
            synchronized (GamerService.class) {
                if (instance == null) {
                    instance = new GamerService();
                }
            }
        }
        return instance;
    }

    GamePropertyService gamePropertyService = GamePropertyService.getInstance();

    private GamerService() {
    }


    public boolean isAlive(Object gamerObject, boolean isMadeMistake) throws BadDataException {
        if (gamerObject == null) {
            throw new BadDataException("Объект Gamer равен null");
        }
        Gamer gamer = LoaderResources.convertObjectToClass(gamerObject, Gamer.class);
        gamer.setCurrentLives(isMadeMistake ? gamer.getCurrentLives() - 1 : gamer.getCurrentLives());
        return gamer.getCurrentLives() > 0;
    }


    public boolean isFullLife(Object gamerObject) throws BadDataException {
        if (gamerObject == null) {
            throw new BadDataException("Объект Gamer равен null");
        }
        Gamer gamer = LoaderResources.convertObjectToClass(gamerObject, Gamer.class);
        int diff = gamePropertyService.getNumberErrors() - gamer.getCurrentLives();
        return diff == 0;
    }


    public Gamer getNewGamer() {
        return Gamer.builder().currentLives(gamePropertyService.getNumberErrors()).build();
    }

}

