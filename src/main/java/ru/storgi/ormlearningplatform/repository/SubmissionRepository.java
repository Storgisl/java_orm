package ru.storgi.ormlearningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.storgi.ormlearningplatform.entity.Submission;
import java.util.List;
import java.util.Optional;

/** Spring Data repository for {@link Submission}. */
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findByAssignmentIdOrderBySubmittedAtDesc(Long assignmentId);
    List<Submission> findByStudentIdOrderBySubmittedAtDesc(Long studentId);
    Optional<Submission> findByStudentIdAndAssignmentId(Long studentId, Long assignmentId);
    boolean existsByStudentIdAndAssignmentId(Long studentId, Long assignmentId);

}
