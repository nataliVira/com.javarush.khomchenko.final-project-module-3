package util;


import com.opencsv.CSVReader;
import exception.BadDataException;
import lombok.extern.slf4j.Slf4j;
import org.yaml.snakeyaml.Yaml;


import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


@Slf4j
public class LoaderResources {
    private static final Yaml yaml = new Yaml();

    private LoaderResources() {
    }

    public static <T> T loadResources(String ymlFileName, Class<T> clazz) throws BadDataException {
        T resource;
        try (InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(ymlFileName)) {
            resource = yaml.loadAs(inputStream, clazz);
            log.debug(resource.toString());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new BadDataException(e.getMessage());
        }
        return resource;
    }



    public static <T> List<T> loadFromCsv(String csvFileName, Class<T> clazz) throws BadDataException {
        List<T> records = new ArrayList<>();
        try (InputStream inputStream = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream(csvFileName);
             InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
             CSVReader csvReader = new CSVReader(reader)) {

            if (inputStream == null) {
                throw new IllegalArgumentException("Файл не найден в classpath: " + csvFileName);
            }

            var mappingStrategy = new com.opencsv.bean.HeaderColumnNameMappingStrategy<T>();
            mappingStrategy.setType(clazz);

            var csvToBean = new com.opencsv.bean.CsvToBeanBuilder<T>(csvReader)
                    .withMappingStrategy(mappingStrategy)
                    .build();

            records = csvToBean.parse();
            log.debug("Загружено {} записей из CSV: {}", records.size(), csvFileName);
        } catch (IOException e) {
            log.error("Ошибка при чтении CSV: {}", csvFileName, e);
            throw new BadDataException("Не удалось загрузить CSV: " + csvFileName);
        }
        return records;
    }



    public static <T> T convertObjectToClass(Object value, Class<T> targetClass) throws BadDataException {
        if (value == null) {
            throw new BadDataException("Значение не может быть null");
        }

        try {
            return targetClass.cast(value);
        } catch (ClassCastException e) {
            throw new BadDataException(
                    "Невозможно преобразовать " + value.getClass().getSimpleName() +
                            " в " + targetClass.getSimpleName()
            );
        }
    }

}