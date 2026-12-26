package ru.education.platform.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.support.TransactionTemplate;
import ru.education.platform.entity.*;
import ru.education.platform.entity.Module;
import ru.education.platform.repository.*;
import java.time.LocalDate;

@Configuration
@Profile("!test")
public class DemoDataInitializer {
    @Bean @ConditionalOnProperty(name="app.seed-demo", havingValue="true", matchIfMissing=true)
    CommandLineRunner seedDemoData(UserRepository users, CategoryRepository categories, CourseRepository courses,
                                   ModuleRepository modules, LessonRepository lessons, AssignmentRepository assignments,
                                   EnrollmentRepository enrollments, QuizRepository quizzes, QuestionRepository questions,
                                   AnswerOptionRepository options, TransactionTemplate transactions) {
        return args -> transactions.executeWithoutResult(status -> {
            if (users.count()>0) return;
            User teacher=new User(); teacher.setName("Анна Преподаватель"); teacher.setEmail("teacher@example.com"); teacher.setRole(Role.TEACHER); users.save(teacher);
            User student=new User(); student.setName("Иван Студент"); student.setEmail("student@example.com"); student.setRole(Role.STUDENT); users.save(student);
            Category category=new Category(); category.setName("Программирование"); categories.save(category);
            Course course=new Course(); course.setTitle("Основы Spring и JPA"); course.setDescription("Демо-курс для проверки структуры и основных сценариев платформы.");
            course.setCategory(category); course.setTeacher(teacher); course.setDuration("4 недели"); course.setStartDate(LocalDate.now()); courses.save(course);
            Module module=new Module(); module.setCourse(course); module.setTitle("Модели данных"); module.setOrderIndex(1); module.setDescription("Сущности и отношения JPA"); modules.save(module);
            Lesson lesson=new Lesson(); lesson.setModule(module); lesson.setTitle("Первая JPA-сущность"); lesson.setContent("Опишите сущность с @Entity и первичным ключом."); lessons.save(lesson);
            Assignment assignment=new Assignment(); assignment.setLesson(lesson); assignment.setTitle("Создайте User entity"); assignment.setDescription("Добавьте id, имя, email и роль."); assignment.setMaxScore(100); assignments.save(assignment);
            Enrollment enrollment=new Enrollment(); enrollment.setCourse(course); enrollment.setStudent(student); enrollment.setEnrollDate(LocalDate.now()); enrollment.setStatus(EnrollmentStatus.ACTIVE); enrollments.save(enrollment);
            Quiz quiz=new Quiz(); quiz.setModule(module); quiz.setTitle("Проверка по JPA"); quiz.setTimeLimit(10); quizzes.save(quiz);
            Question question=new Question(); question.setQuiz(quiz); question.setText("Какой аннотацией отмечают JPA-сущность?"); question.setType(QuestionType.SINGLE_CHOICE); questions.save(question);
            AnswerOption right=new AnswerOption(); right.setQuestion(question); right.setText("@Entity"); right.setCorrect(true); options.save(right);
            AnswerOption wrong=new AnswerOption(); wrong.setQuestion(question); wrong.setText("@Controller"); wrong.setCorrect(false); options.save(wrong);
        });
    }
}
