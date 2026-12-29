package ru.storgi.ormlearningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.storgi.ormlearningplatform.entity.QuizSubmission;
import java.util.List;

/** Spring Data repository for {@link QuizSubmission}. */
public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {

    List<QuizSubmission> findByStudentIdOrderByTakenAtDesc(Long studentId);
    List<QuizSubmission> findByQuizIdOrderByTakenAtDesc(Long quizId);

}
