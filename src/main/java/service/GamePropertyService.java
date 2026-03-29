package service;


import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import model.GameProperty;
import util.LoaderResources;


@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GamePropertyService {

    static GamePropertyService INSTANCE;
    static GameProperty gameProperty;

    private GamePropertyService() {
        setProperty();
    }

    public static GamePropertyService getInstance() {
        if (INSTANCE == null) {
            synchronized (GamePropertyService.class) {
                if (INSTANCE == null) {
                    INSTANCE = new GamePropertyService();
                }
            }
            setProperty();
        }
        return INSTANCE;
    }



    private static void setProperty() {
        GameProperty property = null;
        try {
            property = LoaderResources.loadResources("property.yaml", GameProperty.class);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            System.out.println("Error" + e.getMessage());
        }

        if (property == null) {
            property = generateDefaulGameProperty();
        }
        gameProperty = property;
    }


    private static GameProperty generateDefaulGameProperty() {
        GameProperty property = new GameProperty();
        property.setNumberErrors(3);
        log.info("Using default game property: {}", property);
        return property;
    }


    public Integer getNumberErrors() {
        return gameProperty.getNumberErrors();
    }

}


