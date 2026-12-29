package ru.storgi.ormlearningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.storgi.ormlearningplatform.entity.Tag;
import java.util.Optional;

/** Spring Data repository for {@link Tag}. */
public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByName(String name);
    boolean existsByName(String name);

}
