package ru.education.platform.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.education.platform.entity.Module;
import java.util.List;
public interface ModuleRepository extends JpaRepository<Module, Long> { List<Module> findByCourseIdOrderByOrderIndex(Long courseId); }
