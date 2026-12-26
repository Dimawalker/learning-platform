package ru.education.platform.repository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.education.platform.entity.Quiz;
import java.util.Optional;
public interface QuizRepository extends JpaRepository<Quiz, Long> {
    @EntityGraph(attributePaths={"questions"}) Optional<Quiz> findDetailedById(Long id);
    Optional<Quiz> findByModuleId(Long moduleId);
}
