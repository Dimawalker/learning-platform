package ru.education.platform.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.education.platform.entity.Tag;
public interface TagRepository extends JpaRepository<Tag, Long> {}
