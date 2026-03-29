package service;


import exception.BadDataException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


class GamePropertyServiceTest {


    @Test
    void getInstance_WhenYamlLoadedSuccessfully_ShouldUseLoadedProperty() throws BadDataException {
        GamePropertyService gamePropertyServiceInstance = GamePropertyService.getInstance();
        Assertions.assertEquals(5, gamePropertyServiceInstance.getNumberErrors());
    }

}



