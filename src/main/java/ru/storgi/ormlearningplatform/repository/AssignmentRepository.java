package ru.storgi.ormlearningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.storgi.ormlearningplatform.entity.Assignment;
import java.util.List;

/** Spring Data repository for {@link Assignment}. */
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByLessonId(Long lessonId);

}
