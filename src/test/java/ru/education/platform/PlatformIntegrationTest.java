package ru.education.platform;

import jakarta.persistence.EntityManager;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;
import ru.education.platform.api.ApiDtos.*;
import ru.education.platform.entity.*;
import ru.education.platform.repository.*;
import ru.education.platform.service.PlatformService;
import ru.education.platform.service.EntityManagementService;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest @ActiveProfiles("test") @AutoConfigureMockMvc
class PlatformIntegrationTest {
    @Autowired PlatformService service;
    @Autowired UserRepository users;
    @Autowired CategoryRepository categories;
    @Autowired CourseRepository courses;
    @Autowired EnrollmentRepository enrollments;
    @Autowired TransactionTemplate transactions;
    @Autowired EntityManager entityManager;
    @Autowired EntityManagementService management;
    @Autowired MockMvc mockMvc;
    @Autowired com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @Test void createsAndReadsCourseWithLazyContentLoadedByEntityGraph() {
        UserResponse teacher=service.createUser(new UserRequest("Teacher",unique("teacher"),Role.TEACHER));
        CategoryResponse category=service.createCategory(new CategoryRequest("Programming"+System.nanoTime()));
        CourseResponse created=service.createCourse(new CourseRequest("JPA basics","Course description",category.id(),teacher.id(),"4 weeks", LocalDate.now()));
        ModuleResponse module=service.addModule(created.id(),new ModuleRequest("Persistence",1,"Module"));
        service.addLesson(module.id(),new LessonRequest("Entities","Text","https://example.test/video"));
        CourseResponse loaded=service.getCourse(created.id());
        assertEquals(1,loaded.modules().size());
        assertEquals("Entities",loaded.modules().get(0).lessons().get(0).title());
    }

    @Test void enrollsStudentAndPreventsDuplicateEnrollment() {
        UserResponse teacher=service.createUser(new UserRequest("Teacher",unique("teacher"),Role.TEACHER));
        UserResponse student=service.createUser(new UserRequest("Student",unique("student"),Role.STUDENT));
        CategoryResponse category=service.createCategory(new CategoryRequest("Category"+System.nanoTime()));
        CourseResponse course=service.createCourse(new CourseRequest("Course","Description",category.id(),teacher.id(),null,null));
        service.enroll(course.id(),student.id());
        assertTrue(enrollments.existsByStudentIdAndCourseId(student.id(),course.id()));
        assertThrows(IllegalStateException.class,() -> service.enroll(course.id(),student.id()));
    }

    @Test void allowsCrudAndReportsMissingCourse() {
        UserResponse teacher=service.createUser(new UserRequest("Teacher",unique("teacher"),Role.TEACHER));
        CategoryResponse category=service.createCategory(new CategoryRequest("Category"+System.nanoTime()));
        CourseResponse created=service.createCourse(new CourseRequest("Before","Description",category.id(),teacher.id(),null,null));
        CourseResponse updated=service.updateCourse(created.id(),new CourseRequest("After","Updated",category.id(),teacher.id(),null,null));
        assertEquals("After",updated.title());
        service.deleteCourse(created.id());
        assertFalse(courses.existsById(created.id()));
        assertThrows(jakarta.persistence.EntityNotFoundException.class,() -> service.getCourse(created.id()));
    }

    @Test void collectionIsLazyAndFailsAfterPersistenceContextCloses() {
        UserResponse teacher=service.createUser(new UserRequest("Teacher",unique("teacher"),Role.TEACHER));
        CategoryResponse category=service.createCategory(new CategoryRequest("Category"+System.nanoTime()));
        CourseResponse created=service.createCourse(new CourseRequest("Lazy course","Description",category.id(),teacher.id(),null,null));
        Course detached=transactions.execute(status -> courses.findById(created.id()).orElseThrow());
        assertNotNull(detached);
        assertThrows(LazyInitializationException.class,() -> detached.getModules().size());
    }

    @Test void createsQuizGradesAnswersAndStoresResult() {
        UserResponse teacher=service.createUser(new UserRequest("Teacher",unique("teacher"),Role.TEACHER));
        UserResponse student=service.createUser(new UserRequest("Student",unique("student"),Role.STUDENT));
        CategoryResponse category=service.createCategory(new CategoryRequest("Category"+System.nanoTime()));
        CourseResponse course=service.createCourse(new CourseRequest("Course","Description",category.id(),teacher.id(),null,null));
        ModuleResponse module=service.addModule(course.id(),new ModuleRequest("Module",1,null));
        QuizResponse quiz=service.createQuiz(module.id(),new QuizRequest("Quiz",10));
        QuestionResponse question=service.addQuestion(quiz.id(),new QuestionRequest("2 + 2?",QuestionType.SINGLE_CHOICE,
                java.util.List.of(new OptionRequest("4",true),new OptionRequest("5",false))));
        Long correctOption=question.options().stream().filter(OptionResponse::correct).findFirst().orElseThrow().id();
        QuizSubmissionResponse result=service.takeQuiz(quiz.id(),new QuizAnswerRequest(student.id(),java.util.List.of(correctOption)));
        assertEquals(100,result.score());
        assertEquals(1,service.quizResults(quiz.id()).size());
        assertEquals(result.id(),management.getQuizSubmission(result.id()).id());
        assertEquals(90,management.updateQuizSubmission(result.id(),new QuizScoreUpdateRequest(90)).score());
        management.deleteQuizSubmission(result.id());
        assertTrue(service.quizResults(quiz.id()).isEmpty());
    }

    @Test void acceptsAndGradesAssignmentSubmission() {
        UserResponse teacher=service.createUser(new UserRequest("Teacher",unique("teacher"),Role.TEACHER));
        UserResponse student=service.createUser(new UserRequest("Student",unique("student"),Role.STUDENT));
        CategoryResponse category=service.createCategory(new CategoryRequest("Category"+System.nanoTime()));
        CourseResponse course=service.createCourse(new CourseRequest("Course","Description",category.id(),teacher.id(),null,null));
        ModuleResponse module=service.addModule(course.id(),new ModuleRequest("Module",1,null));
        LessonResponse lesson=service.addLesson(module.id(),new LessonRequest("Lesson","Content",null));
        AssignmentResponse assignment=service.addAssignment(lesson.id(),new AssignmentRequest("Homework","Implement it",null,50));
        SubmissionResponse submission=service.submit(assignment.id(),new SubmissionRequest(student.id(),"My solution"));
        SubmissionResponse graded=service.grade(submission.id(),new GradeRequest(45,"Good work"));
        assertEquals(45,graded.score());
        assertEquals("Good work",graded.feedback());
        assertThrows(IllegalStateException.class,() -> service.submit(assignment.id(),new SubmissionRequest(student.id(),"Second attempt")));
    }

    @Test void categorySupportsCrud() {
        CategoryResponse created=service.createCategory(new CategoryRequest("Category"+System.nanoTime()));
        assertEquals(created.id(),management.getCategory(created.id()).id());
        assertEquals("Renamed",management.updateCategory(created.id(),new CategoryRequest("Renamed")).name());
        management.deleteCategory(created.id());
        assertThrows(jakarta.persistence.EntityNotFoundException.class,() -> management.getCategory(created.id()));
    }

    @Test void profileSupportsCrud() {
        UserResponse user=service.createUser(new UserRequest("Profile owner",unique("user"),Role.STUDENT));
        ProfileResponse created=management.saveProfile(user.id(),new ProfileRequest("Bio","https://example.test/avatar.png"));
        assertEquals("Bio",management.getProfile(user.id()).bio());
        assertEquals("Updated bio",management.updateProfile(created.id(),new ProfileRequest("Updated bio",null)).bio());
        management.deleteProfile(created.id());
        assertThrows(jakarta.persistence.EntityNotFoundException.class,() -> management.getProfile(user.id()));
    }

    @Test void tagSupportsCrud() {
        TagResponse created=management.createTag(new TagRequest("tag-"+System.nanoTime()));
        assertEquals(created.id(),management.getTag(created.id()).id());
        assertEquals("changed",management.updateTag(created.id(),new TagRequest("changed")).name());
        TestCourse base=createTestCourse();
        management.attachTag(base.courseId(),created.id());
        assertTrue(service.getCourse(base.courseId()).tags().contains("changed"));
        management.detachTag(base.courseId(),created.id());
        assertTrue(service.getCourse(base.courseId()).tags().isEmpty());
        management.deleteTag(created.id());
        assertTrue(management.listTags().stream().noneMatch(t -> t.id().equals(created.id())));
    }

    @Test void moduleLessonAndAssignmentSupportCrud() {
        UserResponse teacher=service.createUser(new UserRequest("Teacher",unique("teacher"),Role.TEACHER));
        CategoryResponse category=service.createCategory(new CategoryRequest("Category"+System.nanoTime()));
        CourseResponse course=service.createCourse(new CourseRequest("Course","Description",category.id(),teacher.id(),null,null));
        ModuleResponse module=service.addModule(course.id(),new ModuleRequest("Module",1,"before"));
        assertEquals("Module",management.getModule(module.id()).title());
        assertEquals("Updated module",management.updateModule(module.id(),new ModuleRequest("Updated module",2,"after")).title());
        LessonResponse lesson=service.addLesson(module.id(),new LessonRequest("Lesson","before",null));
        assertEquals("Updated lesson",management.updateLesson(lesson.id(),new LessonRequest("Updated lesson","after",null)).title());
        AssignmentResponse assignment=service.addAssignment(lesson.id(),new AssignmentRequest("Assignment","before",null,25));
        assertEquals(1,management.listAssignments(lesson.id()).size());
        assertEquals("Changed",management.updateAssignment(assignment.id(),new AssignmentRequest("Changed","after",null,30)).title());
        management.deleteAssignment(assignment.id()); management.deleteLesson(lesson.id()); management.deleteModule(module.id());
        assertTrue(management.listModules(course.id()).isEmpty());
    }

    @Test void quizSupportsUpdateAndDelete() {
        TestCourse base=createTestCourse();
        ModuleResponse module=service.addModule(base.courseId(),new ModuleRequest("Module",1,null));
        QuizResponse quiz=service.createQuiz(module.id(),new QuizRequest("Quiz",10));
        assertEquals("Updated quiz",management.updateQuiz(quiz.id(),new QuizRequest("Updated quiz",20)).title());
        management.deleteQuiz(quiz.id());
        assertThrows(jakarta.persistence.EntityNotFoundException.class,() -> service.getQuiz(quiz.id()));
    }

    @Test void questionAndAnswerOptionsSupportUpdateAndDelete() {
        TestCourse base=createTestCourse();
        ModuleResponse module=service.addModule(base.courseId(),new ModuleRequest("Module",1,null));
        QuizResponse quiz=service.createQuiz(module.id(),new QuizRequest("Quiz",10));
        QuestionResponse question=service.addQuestion(quiz.id(),new QuestionRequest("Question",QuestionType.SINGLE_CHOICE,
                java.util.List.of(new OptionRequest("Right",true),new OptionRequest("Wrong",false))));
        assertEquals("Updated question",management.updateQuestion(question.id(),new QuestionUpdateRequest("Updated question",QuestionType.SINGLE_CHOICE)).text());
        Long optionId=question.options().get(0).id();
        assertEquals("Updated option",management.updateOption(optionId,new OptionUpdateRequest("Updated option",true)).text());
        management.deleteOption(optionId); management.deleteQuestion(question.id());
        assertTrue(service.getQuiz(quiz.id()).questions().isEmpty());
    }

    @Test void courseReviewsSupportCrud() {
        TestCourse base=createTestCourse();
        UserResponse student=service.createUser(new UserRequest("Student",unique("student"),Role.STUDENT));
        CourseReview created=service.addReview(base.courseId(),new ReviewRequest(student.id(),4,"Good"));
        assertEquals(1,management.listReviews(base.courseId()).size());
        ReviewResponse updated=management.updateReview(created.getId(),new ReviewRequest(student.id(),5,"Great"));
        assertEquals(5,updated.rating());
        management.deleteReview(created.getId());
        assertTrue(management.listReviews(base.courseId()).isEmpty());
    }

    @Test void submissionsCanBeReadAndDeleted() {
        TestCourse base=createTestCourse();
        UserResponse student=service.createUser(new UserRequest("Student",unique("student"),Role.STUDENT));
        ModuleResponse module=service.addModule(base.courseId(),new ModuleRequest("Module",1,null));
        LessonResponse lesson=service.addLesson(module.id(),new LessonRequest("Lesson","Content",null));
        AssignmentResponse assignment=service.addAssignment(lesson.id(),new AssignmentRequest("Assignment","Description",null,100));
        SubmissionResponse submission=service.submit(assignment.id(),new SubmissionRequest(student.id(),"Solution"));
        assertEquals(submission.id(),management.getSubmission(submission.id()).id());
        management.deleteSubmission(submission.id());
        assertTrue(service.studentSubmissions(student.id()).isEmpty());
    }

    @Test void enrollmentCanBeCancelledAndListed() {
        TestCourse base=createTestCourse();
        UserResponse student=service.createUser(new UserRequest("Student",unique("student"),Role.STUDENT));
        service.enroll(base.courseId(),student.id());
        service.cancelEnrollment(base.courseId(),student.id());
        assertEquals("CANCELLED",service.courseEnrollments(base.courseId()).get(0).status());
        Long enrollmentId=service.courseEnrollments(base.courseId()).get(0).id();
        assertEquals("ACTIVE",management.updateEnrollment(enrollmentId,new EnrollmentStatusRequest(EnrollmentStatus.ACTIVE)).status());
        management.deleteEnrollment(enrollmentId);
        assertTrue(service.courseEnrollments(base.courseId()).isEmpty());
    }

    @Test void userRestEndpointSupportsCreateReadUpdateDelete() throws Exception {
        String created=mockMvc.perform(post("/api/users").contentType(APPLICATION_JSON)
                        .content("{\"name\":\"HTTP user\",\"email\":\""+unique("http")+"\",\"role\":\"STUDENT\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id=objectMapper.readTree(created).get("id").asLong();
        mockMvc.perform(get("/api/users/"+id)).andExpect(status().isOk());
        mockMvc.perform(put("/api/users/"+id).contentType(APPLICATION_JSON)
                .content("{\"name\":\"Updated HTTP user\",\"email\":\""+unique("http-updated")+"\",\"role\":\"STUDENT\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/users/"+id)).andExpect(status().isNoContent());
    }

    @Test void restApiReturnsBadRequestForInvalidUserAndNotFoundForMissingCourse() throws Exception {
        mockMvc.perform(post("/api/users").contentType(APPLICATION_JSON).content("{\"name\":\"\",\"email\":\"bad\",\"role\":null}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/courses/999999999")).andExpect(status().isNotFound());
    }

    @Test void tagRestEndpointsCreateReadUpdateAndDelete() throws Exception {
        String created=mockMvc.perform(post("/api/tags").contentType(APPLICATION_JSON)
                        .content("{\"name\":\"http-tag-"+System.nanoTime()+"\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id=objectMapper.readTree(created).get("id").asLong();
        mockMvc.perform(get("/api/tags/"+id)).andExpect(status().isOk());
        mockMvc.perform(put("/api/tags/"+id).contentType(APPLICATION_JSON).content("{\"name\":\"updated-http-tag\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/tags/"+id)).andExpect(status().isNoContent());
    }

    private TestCourse createTestCourse() {
        UserResponse teacher=service.createUser(new UserRequest("Teacher",unique("teacher"),Role.TEACHER));
        CategoryResponse category=service.createCategory(new CategoryRequest("Category"+System.nanoTime()));
        CourseResponse course=service.createCourse(new CourseRequest("Course","Description",category.id(),teacher.id(),null,null));
        return new TestCourse(course.id());
    }
    private record TestCourse(Long courseId) {}

    private String unique(String prefix) { return prefix+System.nanoTime()+"@example.test"; }
}
