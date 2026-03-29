package converter;

import com.opencsv.bean.AbstractBeanField;
import list.TypeAnswer;


public class TypeAnswerConverter extends AbstractBeanField<String, TypeAnswer> {

    @Override
    protected Object convert(String value) {
        if ("SUCCESS".equals(value)) {
            return TypeAnswer.SUCCESS;
        }
        if ("FAIL".equals(value)) {
            return TypeAnswer.FAIL;
        }
        if ("NEUTRAL".equals(value)) {
            return TypeAnswer.NEUTRAL;
        }
        throw new IllegalArgumentException("Неизвестный TypeAnswer: " + value );
    }

}

