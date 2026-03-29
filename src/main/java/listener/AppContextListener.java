package listener;

import exception.BadDataException;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import lombok.extern.slf4j.Slf4j;
import repository.QuestionRepository;
import repository.ReactionOnAnswerRepository;
import repository.AnswerRepository;
import service.GamePropertyService;



@Slf4j
@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        log.info("Context initialized: ");
        try {
            GamePropertyService.getInstance();
            QuestionRepository.getInstance();
            AnswerRepository.getInstance();
            ReactionOnAnswerRepository.getInstance();
        } catch (BadDataException e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }



    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        log.info("Application destroyed.");
    }

}