package ru.storgi.ormlearningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.storgi.ormlearningplatform.entity.Lesson;
import java.util.List;

/** Spring Data repository for {@link Lesson}. */
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByCourseModuleIdOrderByOrderIndexAsc(Long courseModuleId);

}
