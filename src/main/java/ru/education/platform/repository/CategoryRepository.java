package ru.education.platform.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.education.platform.entity.Category;
public interface CategoryRepository extends JpaRepository<Category, Long> {}
