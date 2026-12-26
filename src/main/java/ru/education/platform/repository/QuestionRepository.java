package ru.education.platform.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.education.platform.entity.Question;
public interface QuestionRepository extends JpaRepository<Question, Long> {}
