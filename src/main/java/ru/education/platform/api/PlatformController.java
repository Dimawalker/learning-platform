package ru.education.platform.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.education.platform.api.ApiDtos.*;
import ru.education.platform.entity.CourseReview;
import ru.education.platform.service.PlatformService;
import java.util.List;

@RestController @RequestMapping("/api")
public class PlatformController {
    private final PlatformService service;
    public PlatformController(PlatformService service) { this.service=service; }

    @PostMapping("/users") @ResponseStatus(HttpStatus.CREATED) public UserResponse createUser(@Valid @RequestBody UserRequest request) { return service.createUser(request); }
    @GetMapping("/users") public List<UserResponse> users() { return service.listUsers(); }
    @GetMapping("/users/{id}") public UserResponse user(@PathVariable Long id) { return service.getUser(id); }
    @PutMapping("/users/{id}") public UserResponse updateUser(@PathVariable Long id,@Valid @RequestBody UserRequest request) { return service.updateUser(id,request); }
    @DeleteMapping("/users/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteUser(@PathVariable Long id) { service.deleteUser(id); }

    @PostMapping("/categories") @ResponseStatus(HttpStatus.CREATED) public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest request) { return service.createCategory(request); }
    @GetMapping("/categories") public List<CategoryResponse> categories() { return service.listCategories(); }

    @PostMapping("/courses") @ResponseStatus(HttpStatus.CREATED) public CourseResponse createCourse(@Valid @RequestBody CourseRequest request) { return service.createCourse(request); }
    @GetMapping("/courses") public List<CourseResponse> courses() { return service.listCourses(); }
    @GetMapping("/courses/{id}") public CourseResponse course(@PathVariable Long id) { return service.getCourse(id); }
    @PutMapping("/courses/{id}") public CourseResponse updateCourse(@PathVariable Long id,@Valid @RequestBody CourseRequest request) { return service.updateCourse(id,request); }
    @DeleteMapping("/courses/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteCourse(@PathVariable Long id) { service.deleteCourse(id); }
    @PostMapping("/courses/{id}/enroll") @ResponseStatus(HttpStatus.CREATED) public EnrollmentResponse enroll(@PathVariable Long id,@RequestParam Long studentId) {
        var e=service.enroll(id,studentId); return new EnrollmentResponse(e.getId(),studentId,id,e.getEnrollDate(),e.getStatus().name());
    }
    @DeleteMapping("/courses/{id}/enrollments/{studentId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void cancelEnrollment(@PathVariable Long id,@PathVariable Long studentId) { service.cancelEnrollment(id,studentId); }
    @GetMapping("/courses/{id}/enrollments") public List<EnrollmentResponse> enrollments(@PathVariable Long id) { return service.courseEnrollments(id); }
    @GetMapping("/users/{studentId}/enrollments") public List<EnrollmentResponse> studentEnrollments(@PathVariable Long studentId) { return service.studentEnrollments(studentId); }
    @PostMapping("/courses/{id}/reviews") @ResponseStatus(HttpStatus.CREATED) public Long review(@PathVariable Long id,@Valid @RequestBody ReviewRequest request) { CourseReview r=service.addReview(id,request); return r.getId(); }

    @PostMapping("/courses/{courseId}/modules") @ResponseStatus(HttpStatus.CREATED) public ModuleResponse addModule(@PathVariable Long courseId,@Valid @RequestBody ModuleRequest request) { return service.addModule(courseId,request); }
    @PostMapping("/modules/{moduleId}/lessons") @ResponseStatus(HttpStatus.CREATED) public LessonResponse addLesson(@PathVariable Long moduleId,@Valid @RequestBody LessonRequest request) { return service.addLesson(moduleId,request); }
    @PostMapping("/lessons/{lessonId}/assignments") @ResponseStatus(HttpStatus.CREATED) public AssignmentResponse addAssignment(@PathVariable Long lessonId,@Valid @RequestBody AssignmentRequest request) { return service.addAssignment(lessonId,request); }
    @PostMapping("/assignments/{assignmentId}/submissions") @ResponseStatus(HttpStatus.CREATED) public SubmissionResponse submit(@PathVariable Long assignmentId,@Valid @RequestBody SubmissionRequest request) { return service.submit(assignmentId,request); }
    @PatchMapping("/submissions/{submissionId}/grade") public SubmissionResponse grade(@PathVariable Long submissionId,@Valid @RequestBody GradeRequest request) { return service.grade(submissionId,request); }
    @GetMapping("/users/{studentId}/submissions") public List<SubmissionResponse> submissions(@PathVariable Long studentId) { return service.studentSubmissions(studentId); }
    @PostMapping("/quizzes/{quizId}/submissions") @ResponseStatus(HttpStatus.CREATED) public QuizSubmissionResponse takeQuiz(@PathVariable Long quizId,@Valid @RequestBody QuizAnswerRequest request) { return service.takeQuiz(quizId,request); }
    @PostMapping("/modules/{moduleId}/quiz") @ResponseStatus(HttpStatus.CREATED) public QuizResponse createQuiz(@PathVariable Long moduleId,@Valid @RequestBody QuizRequest request) { return service.createQuiz(moduleId,request); }
    @GetMapping("/quizzes/{quizId}") public QuizResponse quiz(@PathVariable Long quizId) { return service.getQuiz(quizId); }
    @PostMapping("/quizzes/{quizId}/questions") @ResponseStatus(HttpStatus.CREATED) public QuestionResponse addQuestion(@PathVariable Long quizId,@Valid @RequestBody QuestionRequest request) { return service.addQuestion(quizId,request); }
    @GetMapping("/quizzes/{quizId}/submissions") public List<QuizSubmissionResponse> quizResults(@PathVariable Long quizId) { return service.quizResults(quizId); }
    @GetMapping("/users/{studentId}/quiz-submissions") public List<QuizSubmissionResponse> studentQuizSubmissions(@PathVariable Long studentId) { return service.studentQuizSubmissions(studentId); }
}
