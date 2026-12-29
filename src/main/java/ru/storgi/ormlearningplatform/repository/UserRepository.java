package ru.storgi.ormlearningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.storgi.ormlearningplatform.entity.User;
import java.util.Optional;

/** Spring Data repository for {@link User}. */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

}
