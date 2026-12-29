package ru.storgi.ormlearningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.storgi.ormlearningplatform.entity.Course;
import java.util.List;

/** Spring Data repository for {@link Course}. */
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByTeacherIdOrderByCreatedAtDesc(Long teacherId);
    List<Course> findByCategoryId(Long categoryId);

}
