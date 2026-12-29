package ru.storgi.ormlearningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.storgi.ormlearningplatform.entity.CourseModule;
import java.util.List;

/** Spring Data repository for {@link CourseModule}. */
public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {

    List<CourseModule> findByCourseIdOrderByOrderIndexAsc(Long courseId);

}
