package ru.education.platform.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.education.platform.entity.Lesson;
import java.util.List;
public interface LessonRepository extends JpaRepository<Lesson, Long> { List<Lesson> findByModuleId(Long moduleId); }
