package ru.education.platform.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.education.platform.api.ApiDtos.*;
import ru.education.platform.entity.*;
import ru.education.platform.entity.Module;
import ru.education.platform.repository.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PlatformService {
    private final UserRepository users;
    private final CategoryRepository categories;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollmentRepository;
    private final ModuleRepository modules;
    private final LessonRepository lessons;
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final QuizRepository quizzes;
    private final QuestionRepository questionRepository;
    private final QuizSubmissionRepository quizSubmissions;
    private final CourseReviewRepository reviews;
    private final QuizScoringService quizScoringService;

    public PlatformService(UserRepository users, CategoryRepository categories, CourseRepository courses,
                           EnrollmentRepository enrollmentRepository, ModuleRepository modules, LessonRepository lessons, AssignmentRepository assignments,
                           SubmissionRepository submissions, QuizRepository quizzes, QuestionRepository questionRepository,
                           QuizSubmissionRepository quizSubmissions, CourseReviewRepository reviews, QuizScoringService quizScoringService) {
        this.users=users; this.categories=categories; this.courses=courses; this.enrollmentRepository=enrollmentRepository; this.modules=modules; this.lessons=lessons;
        this.assignments=assignments; this.submissions=submissions; this.quizzes=quizzes; this.questionRepository=questionRepository;
        this.quizSubmissions=quizSubmissions; this.reviews=reviews;
        this.quizScoringService=quizScoringService;
    }

    @Transactional
    public UserResponse createUser(UserRequest request) {
        User user = new User(); user.setName(request.name()); user.setEmail(request.email()); user.setRole(request.role());
        return userResponse(users.save(user));
    }
    @Transactional(readOnly=true) public List<UserResponse> listUsers() { return users.findAll().stream().map(this::userResponse).toList(); }
    @Transactional(readOnly=true) public UserResponse getUser(Long id) { return userResponse(user(id)); }
    @Transactional public UserResponse updateUser(Long id, UserRequest request) {
        User user=user(id); user.setName(request.name()); user.setEmail(request.email()); user.setRole(request.role()); return userResponse(user);
    }
    @Transactional public void deleteUser(Long id) { users.delete(user(id)); }

    @Transactional public CategoryResponse createCategory(CategoryRequest request) {
        Category c=new Category(); c.setName(request.name()); return categoryResponse(categories.save(c));
    }
    @Transactional(readOnly=true) public List<CategoryResponse> listCategories() { return categories.findAll().stream().map(this::categoryResponse).toList(); }

    @Transactional public CourseResponse createCourse(CourseRequest request) {
        Course c=new Course(); c.setTitle(request.title()); c.setDescription(request.description());
        c.setCategory(category(request.categoryId())); c.setTeacher(user(request.teacherId()));
        c.setDuration(request.duration()); c.setStartDate(request.startDate());
        return courseResponse(courses.save(c));
    }
    @Transactional(readOnly=true) public List<CourseResponse> listCourses() { return courses.findAll().stream().map(this::courseResponse).toList(); }
    @Transactional(readOnly=true) public CourseResponse getCourse(Long id) {
        Course c=courses.findDetailedById(id).orElseThrow(() -> missing("Course", id));
        c.getModules().forEach(m -> m.getLessons().size());
        return courseResponse(c);
    }
    @Transactional public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course c=courses.findById(id).orElseThrow(() -> missing("Course", id)); c.setTitle(request.title());
        c.setDescription(request.description()); c.setCategory(category(request.categoryId())); c.setTeacher(user(request.teacherId()));
        c.setDuration(request.duration()); c.setStartDate(request.startDate()); return courseResponse(c);
    }
    @Transactional public void deleteCourse(Long id) { courses.delete(courses.findById(id).orElseThrow(() -> missing("Course", id))); }

    @Transactional public Enrollment enroll(Long courseId, Long studentId) {
        if (enrollments().existsByStudentIdAndCourseId(studentId, courseId)) throw new IllegalStateException("Student is already enrolled in this course");
        User student=user(studentId); if (student.getRole()!=Role.STUDENT) throw new IllegalArgumentException("Only students can enroll in courses");
        Enrollment e=new Enrollment(); e.setStudent(student); e.setCourse(courses.findById(courseId).orElseThrow(() -> missing("Course", courseId)));
        e.setEnrollDate(LocalDate.now()); e.setStatus(EnrollmentStatus.ACTIVE); return enrollments().save(e);
    }
    @Transactional public void cancelEnrollment(Long courseId, Long studentId) {
        Enrollment e=enrollments().findByStudentIdAndCourseId(studentId, courseId).orElseThrow(() -> missing("Enrollment", studentId));
        e.setStatus(EnrollmentStatus.CANCELLED);
    }
    @Transactional(readOnly=true) public List<EnrollmentResponse> courseEnrollments(Long courseId) {
        if (!courses.existsById(courseId)) throw missing("Course", courseId);
        return enrollments().findByCourseId(courseId).stream().map(e -> new EnrollmentResponse(e.getId(),e.getStudent().getId(),e.getCourse().getId(),e.getEnrollDate(),e.getStatus().name())).toList();
    }
    @Transactional(readOnly=true) public List<EnrollmentResponse> studentEnrollments(Long studentId) {
        user(studentId);
        return enrollments().findByStudentId(studentId).stream().map(e -> new EnrollmentResponse(e.getId(),e.getStudent().getId(),e.getCourse().getId(),e.getEnrollDate(),e.getStatus().name())).toList();
    }

    @Transactional public ModuleResponse addModule(Long courseId, ModuleRequest request) {
        Course course=courses.findById(courseId).orElseThrow(() -> missing("Course", courseId));
        Module m=new Module(); m.setTitle(request.title()); m.setOrderIndex(request.orderIndex()); m.setDescription(request.description()); m.setCourse(course);
        return moduleResponse(modules.save(m));
    }
    @Transactional public LessonResponse addLesson(Long moduleId, LessonRequest request) {
        Module module=modules.findById(moduleId).orElseThrow(() -> missing("Module", moduleId));
        Lesson l=new Lesson(); l.setModule(module); l.setTitle(request.title()); l.setContent(request.content()); l.setVideoUrl(request.videoUrl());
        return lessonResponse(lessons.save(l));
    }
    @Transactional public AssignmentResponse addAssignment(Long lessonId, AssignmentRequest request) {
        Lesson lesson=lessons.findById(lessonId).orElseThrow(() -> missing("Lesson", lessonId));
        Assignment a=new Assignment(); a.setLesson(lesson); a.setTitle(request.title()); a.setDescription(request.description());
        a.setDueDate(request.dueDate()); a.setMaxScore(request.maxScore()==null?100:request.maxScore()); return assignmentResponse(assignments.save(a));
    }
    @Transactional public SubmissionResponse submit(Long assignmentId, SubmissionRequest request) {
        Assignment assignment=assignments.findById(assignmentId).orElseThrow(() -> missing("Assignment", assignmentId));
        User student=user(request.studentId());
        if(student.getRole()!=Role.STUDENT) throw new IllegalArgumentException("Only students can submit assignments");
        if(submissions.existsByAssignmentIdAndStudentId(assignmentId, student.getId())) throw new IllegalStateException("A submission already exists for this student and assignment");
        Submission s=new Submission(); s.setAssignment(assignment); s.setStudent(student); s.setContent(request.content()); s.setSubmittedAt(LocalDateTime.now());
        return submissionResponse(submissions.save(s));
    }
    @Transactional public SubmissionResponse grade(Long submissionId, GradeRequest request) {
        Submission s=submissions.findById(submissionId).orElseThrow(() -> missing("Submission", submissionId));
        if(request.score()>s.getAssignment().getMaxScore()) throw new IllegalArgumentException("Score cannot exceed assignment maximum");
        s.setScore(request.score()); s.setFeedback(request.feedback()); return submissionResponse(s);
    }
    @Transactional(readOnly=true) public List<SubmissionResponse> studentSubmissions(Long studentId) {
        user(studentId); return submissions.findByStudentId(studentId).stream().map(this::submissionResponse).toList();
    }
    @Transactional public QuizSubmissionResponse takeQuiz(Long quizId, QuizAnswerRequest request) {
        Quiz quiz=quizzes.findDetailedById(quizId).orElseThrow(() -> missing("Quiz", quizId)); User student=user(request.studentId());
        quiz.getQuestions().forEach(q -> q.getOptions().size());
        if(student.getRole()!=Role.STUDENT) throw new IllegalArgumentException("Only students can take quizzes");
        int score=quizScoringService.score(quiz,request.selectedOptionIds());
        QuizSubmission result=new QuizSubmission(); result.setQuiz(quiz); result.setStudent(student); result.setScore(score); result.setTakenAt(LocalDateTime.now());
        return quizSubmissionResponse(quizSubmissions.save(result));
    }
    @Transactional public QuizResponse createQuiz(Long moduleId, QuizRequest request) {
        Module module=modules.findById(moduleId).orElseThrow(() -> missing("Module", moduleId));
        if (module.getQuiz()!=null) throw new IllegalStateException("This module already has a quiz");
        Quiz quiz=new Quiz(); quiz.setModule(module); quiz.setTitle(request.title()); quiz.setTimeLimit(request.timeLimit());
        module.setQuiz(quiz); return quizResponse(quizzes.save(quiz));
    }
    @Transactional public QuestionResponse addQuestion(Long quizId, QuestionRequest request) {
        Quiz quiz=quizzes.findById(quizId).orElseThrow(() -> missing("Quiz", quizId));
        Question question=new Question(); question.setQuiz(quiz); question.setText(request.text()); question.setType(request.type());
        for (OptionRequest optionRequest: request.options()) {
            AnswerOption option=new AnswerOption(); option.setQuestion(question); option.setText(optionRequest.text()); option.setCorrect(optionRequest.correct());
            question.getOptions().add(option);
        }
        if (question.getOptions().stream().noneMatch(AnswerOption::isCorrect)) throw new IllegalArgumentException("At least one answer option must be correct");
        return questionResponse(questions().save(question));
    }
    @Transactional(readOnly=true) public QuizResponse getQuiz(Long id) {
        Quiz quiz=quizzes.findDetailedById(id).orElseThrow(() -> missing("Quiz",id));
        quiz.getQuestions().forEach(q -> q.getOptions().size()); return quizResponse(quiz);
    }
    @Transactional(readOnly=true) public List<QuizSubmissionResponse> studentQuizSubmissions(Long studentId) {
        user(studentId); return quizSubmissions.findByStudentId(studentId).stream().map(this::quizSubmissionResponse).toList();
    }
    @Transactional(readOnly=true) public List<QuizSubmissionResponse> quizResults(Long quizId) {
        if (!quizzes.existsById(quizId)) throw missing("Quiz",quizId);
        return quizSubmissions.findByQuizId(quizId).stream().map(this::quizSubmissionResponse).toList();
    }
    @Transactional public CourseReview addReview(Long courseId, ReviewRequest request) {
        Course c=courses.findById(courseId).orElseThrow(() -> missing("Course", courseId)); User student=user(request.studentId());
        if(student.getRole()!=Role.STUDENT) throw new IllegalArgumentException("Only students can review courses");
        CourseReview r=new CourseReview(); r.setCourse(c); r.setStudent(student); r.setRating(request.rating()); r.setComment(request.comment()); r.setCreatedAt(LocalDateTime.now());
        return reviews.save(r);
    }

    private EnrollmentRepository enrollments() { return enrollmentRepository; }
    private User user(Long id) { return users.findById(id).orElseThrow(() -> missing("User", id)); }
    private QuestionRepository questions() { return questionRepository; }
    private Category category(Long id) { return categories.findById(id).orElseThrow(() -> missing("Category", id)); }
    private static EntityNotFoundException missing(String type, Long id) { return new EntityNotFoundException(type + " with id " + id + " was not found"); }
    private UserResponse userResponse(User u) { return new UserResponse(u.getId(),u.getName(),u.getEmail(),u.getRole()); }
    private CategoryResponse categoryResponse(Category c) { return new CategoryResponse(c.getId(),c.getName()); }
    private CourseResponse courseResponse(Course c) { return new CourseResponse(c.getId(),c.getTitle(),c.getDescription(),c.getCategory().getName(),c.getTeacher().getId(),c.getTeacher().getName(),c.getDuration(),c.getStartDate(),c.getModules().stream().map(this::moduleResponse).toList(),c.getTags().stream().map(Tag::getName).sorted().toList()); }
    private ModuleResponse moduleResponse(Module m) { return new ModuleResponse(m.getId(),m.getTitle(),m.getOrderIndex(),m.getDescription(),m.getLessons().stream().map(this::lessonResponse).toList()); }
    private LessonResponse lessonResponse(Lesson l) { return new LessonResponse(l.getId(),l.getTitle(),l.getContent(),l.getVideoUrl()); }
    private AssignmentResponse assignmentResponse(Assignment a) { return new AssignmentResponse(a.getId(),a.getTitle(),a.getDescription(),a.getDueDate(),a.getMaxScore()); }
    private SubmissionResponse submissionResponse(Submission s) { return new SubmissionResponse(s.getId(),s.getAssignment().getId(),s.getStudent().getId(),s.getSubmittedAt(),s.getContent(),s.getScore(),s.getFeedback()); }
    private QuizSubmissionResponse quizSubmissionResponse(QuizSubmission s) { return new QuizSubmissionResponse(s.getId(),s.getQuiz().getId(),s.getStudent().getId(),s.getScore(),s.getTakenAt()); }
    private QuizResponse quizResponse(Quiz q) { return new QuizResponse(q.getId(),q.getTitle(),q.getTimeLimit(),q.getQuestions().stream().map(this::questionResponse).toList()); }
    private QuestionResponse questionResponse(Question q) { return new QuestionResponse(q.getId(),q.getText(),q.getType(),q.getOptions().stream().map(o -> new OptionResponse(o.getId(),o.getText(),o.isCorrect())).toList()); }
}
