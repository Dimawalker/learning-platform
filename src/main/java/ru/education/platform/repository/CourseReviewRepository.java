package ru.education.platform.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.education.platform.entity.CourseReview;
import java.util.List;
public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> { List<CourseReview> findByCourseId(Long courseId); }
