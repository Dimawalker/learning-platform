package ru.education.platform.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.education.platform.entity.AnswerOption;
public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {}
