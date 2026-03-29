package model;

import com.opencsv.bean.CsvBindByName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class ReactionOnAnswer {

    @CsvBindByName(column = "id")
    Integer id;
    @CsvBindByName(column = "answerId")
    Integer answerId;
    @CsvBindByName(column = "text")
    String text;

}