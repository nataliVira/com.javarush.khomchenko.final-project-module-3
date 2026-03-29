package model;

import com.opencsv.bean.CsvBindByName;
import lombok.*;
import lombok.experimental.FieldDefaults;


@Setter
@Getter
@NoArgsConstructor
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Question {

    @CsvBindByName(column = "id")
    Integer id;
    @CsvBindByName(column = "text")
    String text;

}

