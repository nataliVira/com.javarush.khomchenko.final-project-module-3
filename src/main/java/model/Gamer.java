package model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;


@Getter
@Builder
public class Gamer {

    @Setter
    int currentLives;
    int allLives;

}