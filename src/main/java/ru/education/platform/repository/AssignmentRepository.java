package ru.education.platform.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.education.platform.entity.Assignment;
import java.util.List;
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByLessonModuleCourseId(Long courseId);
    List<Assignment> findByLessonId(Long lessonId);
}
