package model;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvCustomBindByName;
import converter.TypeAnswerConverter;
import list.TypeAnswer;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@NoArgsConstructor
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Answer {

    @CsvBindByName(column = "id")
    Integer id;

    @CsvBindByName(column = "questionId")
    Integer questionId;

    @CsvBindByName(column = "text")
    String text;

    @CsvBindByName(column = "typeAnswer")
    @CsvCustomBindByName(converter = TypeAnswerConverter.class)
    TypeAnswer typeAnswer;

}
