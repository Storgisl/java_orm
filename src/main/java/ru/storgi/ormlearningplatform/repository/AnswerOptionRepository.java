package ru.storgi.ormlearningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.storgi.ormlearningplatform.entity.AnswerOption;
import java.util.List;

/** Spring Data repository for {@link AnswerOption}. */
public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {

    List<AnswerOption> findByQuestionIdOrderByOrderIndexAsc(Long questionId);

}
