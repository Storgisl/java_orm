package ru.storgi.ormlearningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.storgi.ormlearningplatform.entity.Quiz;
import java.util.Optional;

/** Spring Data repository for {@link Quiz}. */
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    Optional<Quiz> findByCourseModuleId(Long courseModuleId);

}
