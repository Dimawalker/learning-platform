package ru.education.platform.repository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.education.platform.entity.Course;
import java.util.List;
import java.util.Optional;
public interface CourseRepository extends JpaRepository<Course, Long> {
    @EntityGraph(attributePaths={"category", "teacher", "modules"})
    Optional<Course> findDetailedById(Long id);
    List<Course> findByTeacherId(Long teacherId);
}
