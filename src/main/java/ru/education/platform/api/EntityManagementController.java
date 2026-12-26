package ru.education.platform.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.education.platform.api.ApiDtos.*;
import ru.education.platform.service.EntityManagementService;
import java.util.List;

@RestController @RequestMapping("/api")
public class EntityManagementController {
    private final EntityManagementService service;
    public EntityManagementController(EntityManagementService service) { this.service=service; }

    @GetMapping("/categories/{id}") public CategoryResponse category(@PathVariable Long id) { return service.getCategory(id); }
    @PutMapping("/categories/{id}") public CategoryResponse updateCategory(@PathVariable Long id,@Valid @RequestBody CategoryRequest request) { return service.updateCategory(id,request); }
    @DeleteMapping("/categories/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteCategory(@PathVariable Long id) { service.deleteCategory(id); }

    @PutMapping("/users/{userId}/profile") public ProfileResponse saveProfile(@PathVariable Long userId,@RequestBody ProfileRequest request) { return service.saveProfile(userId,request); }
    @GetMapping("/users/{userId}/profile") public ProfileResponse profile(@PathVariable Long userId) { return service.getProfile(userId); }
    @PutMapping("/profiles/{id}") public ProfileResponse updateProfile(@PathVariable Long id,@RequestBody ProfileRequest request) { return service.updateProfile(id,request); }
    @DeleteMapping("/profiles/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteProfile(@PathVariable Long id) { service.deleteProfile(id); }

    @PostMapping("/tags") @ResponseStatus(HttpStatus.CREATED) public TagResponse createTag(@Valid @RequestBody TagRequest request) { return service.createTag(request); }
    @GetMapping("/tags") public List<TagResponse> tags() { return service.listTags(); }
    @GetMapping("/tags/{id}") public TagResponse tag(@PathVariable Long id) { return service.getTag(id); }
    @PutMapping("/tags/{id}") public TagResponse updateTag(@PathVariable Long id,@Valid @RequestBody TagRequest request) { return service.updateTag(id,request); }
    @DeleteMapping("/tags/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteTag(@PathVariable Long id) { service.deleteTag(id); }
    @PutMapping("/courses/{courseId}/tags/{tagId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void attachTag(@PathVariable Long courseId,@PathVariable Long tagId) { service.attachTag(courseId,tagId); }
    @DeleteMapping("/courses/{courseId}/tags/{tagId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void detachTag(@PathVariable Long courseId,@PathVariable Long tagId) { service.detachTag(courseId,tagId); }
    @PutMapping("/enrollments/{id}") public EnrollmentResponse updateEnrollment(@PathVariable Long id,@Valid @RequestBody EnrollmentStatusRequest request) { return service.updateEnrollment(id,request); }
    @DeleteMapping("/enrollments/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteEnrollment(@PathVariable Long id) { service.deleteEnrollment(id); }

    @GetMapping("/courses/{courseId}/modules") public List<ModuleResponse> modules(@PathVariable Long courseId) { return service.listModules(courseId); }
    @GetMapping("/modules/{id}") public ModuleResponse module(@PathVariable Long id) { return service.getModule(id); }
    @PutMapping("/modules/{id}") public ModuleResponse updateModule(@PathVariable Long id,@Valid @RequestBody ModuleRequest request) { return service.updateModule(id,request); }
    @DeleteMapping("/modules/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteModule(@PathVariable Long id) { service.deleteModule(id); }

    @GetMapping("/modules/{moduleId}/lessons") public List<LessonResponse> lessons(@PathVariable Long moduleId) { return service.listLessons(moduleId); }
    @GetMapping("/lessons/{id}") public LessonResponse lesson(@PathVariable Long id) { return service.getLesson(id); }
    @PutMapping("/lessons/{id}") public LessonResponse updateLesson(@PathVariable Long id,@Valid @RequestBody LessonRequest request) { return service.updateLesson(id,request); }
    @DeleteMapping("/lessons/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteLesson(@PathVariable Long id) { service.deleteLesson(id); }

    @GetMapping("/lessons/{lessonId}/assignments") public List<AssignmentResponse> assignments(@PathVariable Long lessonId) { return service.listAssignments(lessonId); }
    @GetMapping("/assignments/{id}") public AssignmentResponse assignment(@PathVariable Long id) { return service.getAssignment(id); }
    @PutMapping("/assignments/{id}") public AssignmentResponse updateAssignment(@PathVariable Long id,@Valid @RequestBody AssignmentRequest request) { return service.updateAssignment(id,request); }
    @DeleteMapping("/assignments/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteAssignment(@PathVariable Long id) { service.deleteAssignment(id); }
    @GetMapping("/submissions/{id}") public SubmissionResponse submission(@PathVariable Long id) { return service.getSubmission(id); }
    @DeleteMapping("/submissions/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteSubmission(@PathVariable Long id) { service.deleteSubmission(id); }

    @PutMapping("/quizzes/{id}") public QuizResponse updateQuiz(@PathVariable Long id,@Valid @RequestBody QuizRequest request) { return service.updateQuiz(id,request); }
    @GetMapping("/modules/{moduleId}/quiz") public QuizResponse moduleQuiz(@PathVariable Long moduleId) { return service.getQuizForModule(moduleId); }
    @DeleteMapping("/quizzes/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteQuiz(@PathVariable Long id) { service.deleteQuiz(id); }
    @PutMapping("/questions/{id}") public QuestionResponse updateQuestion(@PathVariable Long id,@Valid @RequestBody QuestionUpdateRequest request) { return service.updateQuestion(id,request); }
    @DeleteMapping("/questions/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteQuestion(@PathVariable Long id) { service.deleteQuestion(id); }
    @PutMapping("/answer-options/{id}") public OptionResponse updateOption(@PathVariable Long id,@Valid @RequestBody OptionUpdateRequest request) { return service.updateOption(id,request); }
    @DeleteMapping("/answer-options/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteOption(@PathVariable Long id) { service.deleteOption(id); }

    @GetMapping("/courses/{courseId}/reviews") public List<ReviewResponse> reviews(@PathVariable Long courseId) { return service.listReviews(courseId); }
    @PutMapping("/reviews/{id}") public ReviewResponse updateReview(@PathVariable Long id,@Valid @RequestBody ReviewRequest request) { return service.updateReview(id,request); }
    @DeleteMapping("/reviews/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteReview(@PathVariable Long id) { service.deleteReview(id); }
    @GetMapping("/quiz-submissions/{id}") public QuizSubmissionResponse quizSubmission(@PathVariable Long id) { return service.getQuizSubmission(id); }
    @PutMapping("/quiz-submissions/{id}") public QuizSubmissionResponse updateQuizSubmission(@PathVariable Long id,@Valid @RequestBody QuizScoreUpdateRequest request) { return service.updateQuizSubmission(id,request); }
    @DeleteMapping("/quiz-submissions/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteQuizSubmission(@PathVariable Long id) { service.deleteQuizSubmission(id); }
}
