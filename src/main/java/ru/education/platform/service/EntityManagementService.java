package ru.education.platform.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.education.platform.api.ApiDtos.*;
import ru.education.platform.entity.*;
import ru.education.platform.entity.Module;
import ru.education.platform.repository.*;
import java.util.List;

/** CRUD operations for the learning content and supporting entities. */
@Service
public class EntityManagementService {
    private final UserRepository users;
    private final ProfileRepository profiles;
    private final CategoryRepository categories;
    private final TagRepository tags;
    private final CourseRepository courses;
    private final ModuleRepository modules;
    private final LessonRepository lessons;
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final QuizRepository quizzes;
    private final QuestionRepository questions;
    private final AnswerOptionRepository options;
    private final CourseReviewRepository reviews;
    private final EnrollmentRepository enrollments;
    private final QuizSubmissionRepository quizSubmissions;

    public EntityManagementService(UserRepository users, ProfileRepository profiles, CategoryRepository categories,
                                   TagRepository tags, CourseRepository courses, ModuleRepository modules,
                                   LessonRepository lessons, AssignmentRepository assignments, SubmissionRepository submissions,
                                   QuizRepository quizzes, QuestionRepository questions, AnswerOptionRepository options,
                                   CourseReviewRepository reviews, EnrollmentRepository enrollments,
                                   QuizSubmissionRepository quizSubmissions) {
        this.users=users; this.profiles=profiles; this.categories=categories; this.tags=tags; this.courses=courses;
        this.modules=modules; this.lessons=lessons; this.assignments=assignments; this.submissions=submissions;
        this.quizzes=quizzes; this.questions=questions; this.options=options; this.reviews=reviews;
        this.enrollments=enrollments; this.quizSubmissions=quizSubmissions;
    }

    @Transactional(readOnly=true) public CategoryResponse getCategory(Long id) { return categoryResponse(category(id)); }
    @Transactional public CategoryResponse updateCategory(Long id, CategoryRequest request) { Category c=category(id); c.setName(request.name()); return categoryResponse(c); }
    @Transactional public void deleteCategory(Long id) { categories.delete(category(id)); }

    @Transactional public ProfileResponse saveProfile(Long userId, ProfileRequest request) {
        User user=user(userId); Profile profile=profiles.findByUserId(userId).orElseGet(Profile::new);
        profile.setUser(user); profile.setBio(request.bio()); profile.setAvatarUrl(request.avatarUrl());
        user.setProfile(profile); return profileResponse(profiles.save(profile));
    }
    @Transactional(readOnly=true) public ProfileResponse getProfile(Long userId) { return profileResponse(profiles.findByUserId(userId).orElseThrow(() -> missing("Profile",userId))); }
    @Transactional public ProfileResponse updateProfile(Long id, ProfileRequest request) {
        Profile p=profiles.findById(id).orElseThrow(() -> missing("Profile",id)); p.setBio(request.bio()); p.setAvatarUrl(request.avatarUrl()); return profileResponse(p);
    }
    @Transactional public void deleteProfile(Long id) { profiles.delete(profiles.findById(id).orElseThrow(() -> missing("Profile",id))); }

    @Transactional public TagResponse createTag(TagRequest request) { Tag tag=new Tag(); tag.setName(request.name()); return tagResponse(tags.save(tag)); }
    @Transactional(readOnly=true) public List<TagResponse> listTags() { return tags.findAll().stream().map(this::tagResponse).toList(); }
    @Transactional(readOnly=true) public TagResponse getTag(Long id) { return tagResponse(tags.findById(id).orElseThrow(() -> missing("Tag",id))); }
    @Transactional public TagResponse updateTag(Long id, TagRequest request) { Tag tag=tags.findById(id).orElseThrow(() -> missing("Tag",id)); tag.setName(request.name()); return tagResponse(tag); }
    @Transactional public void deleteTag(Long id) { tags.delete(tags.findById(id).orElseThrow(() -> missing("Tag",id))); }
    @Transactional public void attachTag(Long courseId, Long tagId) {
        Course course=courses.findById(courseId).orElseThrow(() -> missing("Course",courseId));
        Tag tag=tags.findById(tagId).orElseThrow(() -> missing("Tag",tagId)); course.getTags().add(tag);
    }
    @Transactional public void detachTag(Long courseId, Long tagId) {
        Course course=courses.findById(courseId).orElseThrow(() -> missing("Course",courseId));
        Tag tag=tags.findById(tagId).orElseThrow(() -> missing("Tag",tagId)); course.getTags().remove(tag);
    }

    @Transactional(readOnly=true) public List<ModuleResponse> listModules(Long courseId) {
        requireCourse(courseId); return modules.findByCourseIdOrderByOrderIndex(courseId).stream().map(this::moduleResponse).toList();
    }
    @Transactional(readOnly=true) public ModuleResponse getModule(Long id) { return moduleResponse(module(id)); }
    @Transactional public ModuleResponse updateModule(Long id, ModuleRequest request) {
        Module m=module(id); m.setTitle(request.title()); m.setOrderIndex(request.orderIndex()); m.setDescription(request.description()); return moduleResponse(m);
    }
    @Transactional public void deleteModule(Long id) { modules.delete(module(id)); }

    @Transactional(readOnly=true) public List<LessonResponse> listLessons(Long moduleId) {
        module(moduleId); return lessons.findByModuleId(moduleId).stream().map(this::lessonResponse).toList();
    }
    @Transactional(readOnly=true) public LessonResponse getLesson(Long id) { return lessonResponse(lesson(id)); }
    @Transactional public LessonResponse updateLesson(Long id, LessonRequest request) {
        Lesson l=lesson(id); l.setTitle(request.title()); l.setContent(request.content()); l.setVideoUrl(request.videoUrl()); return lessonResponse(l);
    }
    @Transactional public void deleteLesson(Long id) { lessons.delete(lesson(id)); }

    @Transactional(readOnly=true) public List<AssignmentResponse> listAssignments(Long lessonId) {
        lesson(lessonId); return assignments.findByLessonId(lessonId).stream().map(this::assignmentResponse).toList();
    }
    @Transactional(readOnly=true) public AssignmentResponse getAssignment(Long id) { return assignmentResponse(assignment(id)); }
    @Transactional public AssignmentResponse updateAssignment(Long id, AssignmentRequest request) {
        Assignment a=assignment(id); a.setTitle(request.title()); a.setDescription(request.description()); a.setDueDate(request.dueDate());
        if(request.maxScore()!=null) a.setMaxScore(request.maxScore()); return assignmentResponse(a);
    }
    @Transactional public void deleteAssignment(Long id) { assignments.delete(assignment(id)); }

    @Transactional public QuizResponse updateQuiz(Long id, QuizRequest request) {
        Quiz quiz=quiz(id); quiz.setTitle(request.title()); quiz.setTimeLimit(request.timeLimit()); return quizResponse(quiz);
    }
    @Transactional public void deleteQuiz(Long id) { quizzes.delete(quiz(id)); }
    @Transactional(readOnly=true) public QuizResponse getQuizForModule(Long moduleId) {
        module(moduleId);
        Quiz quiz=quizzes.findByModuleId(moduleId).orElseThrow(() -> missing("Quiz for module",moduleId));
        return quizResponse(quiz);
    }
    @Transactional public QuestionResponse updateQuestion(Long id, QuestionUpdateRequest request) {
        Question q=question(id); q.setText(request.text()); q.setType(request.type()); return questionResponse(q);
    }
    @Transactional public void deleteQuestion(Long id) { questions.delete(question(id)); }
    @Transactional public OptionResponse updateOption(Long id, OptionUpdateRequest request) {
        AnswerOption option=option(id); option.setText(request.text()); option.setCorrect(request.correct());
        return new OptionResponse(option.getId(),option.getText(),option.isCorrect());
    }
    @Transactional public void deleteOption(Long id) { options.delete(option(id)); }

    @Transactional(readOnly=true) public List<ReviewResponse> listReviews(Long courseId) {
        requireCourse(courseId); return reviews.findByCourseId(courseId).stream().map(this::reviewResponse).toList();
    }
    @Transactional public ReviewResponse updateReview(Long id, ReviewRequest request) {
        CourseReview r=reviews.findById(id).orElseThrow(() -> missing("CourseReview",id));
        if(!r.getStudent().getId().equals(request.studentId())) throw new IllegalArgumentException("Review owner cannot be changed");
        r.setRating(request.rating()); r.setComment(request.comment()); return reviewResponse(r);
    }
    @Transactional public void deleteReview(Long id) { reviews.delete(reviews.findById(id).orElseThrow(() -> missing("CourseReview",id))); }
    @Transactional public EnrollmentResponse updateEnrollment(Long id, EnrollmentStatusRequest request) {
        Enrollment enrollment=enrollments.findById(id).orElseThrow(() -> missing("Enrollment",id)); enrollment.setStatus(request.status());
        return new EnrollmentResponse(enrollment.getId(),enrollment.getStudent().getId(),enrollment.getCourse().getId(),enrollment.getEnrollDate(),enrollment.getStatus().name());
    }
    @Transactional public void deleteEnrollment(Long id) { enrollments.delete(enrollments.findById(id).orElseThrow(() -> missing("Enrollment",id))); }
    @Transactional(readOnly=true) public QuizSubmissionResponse getQuizSubmission(Long id) { return quizSubmissionResponse(quizSubmissions.findById(id).orElseThrow(() -> missing("QuizSubmission",id))); }
    @Transactional public QuizSubmissionResponse updateQuizSubmission(Long id, QuizScoreUpdateRequest request) {
        QuizSubmission result=quizSubmissions.findById(id).orElseThrow(() -> missing("QuizSubmission",id)); result.setScore(request.score()); return quizSubmissionResponse(result);
    }
    @Transactional public void deleteQuizSubmission(Long id) { quizSubmissions.delete(quizSubmissions.findById(id).orElseThrow(() -> missing("QuizSubmission",id))); }
    @Transactional(readOnly=true) public SubmissionResponse getSubmission(Long id) { return submissionResponse(submission(id)); }
    @Transactional public void deleteSubmission(Long id) { submissions.delete(submission(id)); }

    private User user(Long id) { return users.findById(id).orElseThrow(() -> missing("User",id)); }
    private Category category(Long id) { return categories.findById(id).orElseThrow(() -> missing("Category",id)); }
    private Module module(Long id) { return modules.findById(id).orElseThrow(() -> missing("Module",id)); }
    private Lesson lesson(Long id) { return lessons.findById(id).orElseThrow(() -> missing("Lesson",id)); }
    private Assignment assignment(Long id) { return assignments.findById(id).orElseThrow(() -> missing("Assignment",id)); }
    private Submission submission(Long id) { return submissions.findById(id).orElseThrow(() -> missing("Submission",id)); }
    private Quiz quiz(Long id) { return quizzes.findById(id).orElseThrow(() -> missing("Quiz",id)); }
    private Question question(Long id) { return questions.findById(id).orElseThrow(() -> missing("Question",id)); }
    private AnswerOption option(Long id) { return options.findById(id).orElseThrow(() -> missing("AnswerOption",id)); }
    private void requireCourse(Long id) { if(!courses.existsById(id)) throw missing("Course",id); }
    private static EntityNotFoundException missing(String type, Long id) { return new EntityNotFoundException(type+" with id "+id+" was not found"); }
    private CategoryResponse categoryResponse(Category c) { return new CategoryResponse(c.getId(),c.getName()); }
    private ProfileResponse profileResponse(Profile p) { return new ProfileResponse(p.getId(),p.getUser().getId(),p.getBio(),p.getAvatarUrl()); }
    private TagResponse tagResponse(Tag t) { return new TagResponse(t.getId(),t.getName()); }
    private ModuleResponse moduleResponse(Module m) { return new ModuleResponse(m.getId(),m.getTitle(),m.getOrderIndex(),m.getDescription(),m.getLessons().stream().map(this::lessonResponse).toList()); }
    private LessonResponse lessonResponse(Lesson l) { return new LessonResponse(l.getId(),l.getTitle(),l.getContent(),l.getVideoUrl()); }
    private AssignmentResponse assignmentResponse(Assignment a) { return new AssignmentResponse(a.getId(),a.getTitle(),a.getDescription(),a.getDueDate(),a.getMaxScore()); }
    private SubmissionResponse submissionResponse(Submission s) { return new SubmissionResponse(s.getId(),s.getAssignment().getId(),s.getStudent().getId(),s.getSubmittedAt(),s.getContent(),s.getScore(),s.getFeedback()); }
    private QuizResponse quizResponse(Quiz q) { q.getQuestions().forEach(x -> x.getOptions().size()); return new QuizResponse(q.getId(),q.getTitle(),q.getTimeLimit(),q.getQuestions().stream().map(this::questionResponse).toList()); }
    private QuestionResponse questionResponse(Question q) { return new QuestionResponse(q.getId(),q.getText(),q.getType(),q.getOptions().stream().map(o -> new OptionResponse(o.getId(),o.getText(),o.isCorrect())).toList()); }
    private ReviewResponse reviewResponse(CourseReview r) { return new ReviewResponse(r.getId(),r.getCourse().getId(),r.getStudent().getId(),r.getRating(),r.getComment(),r.getCreatedAt()); }
    private QuizSubmissionResponse quizSubmissionResponse(QuizSubmission s) { return new QuizSubmissionResponse(s.getId(),s.getQuiz().getId(),s.getStudent().getId(),s.getScore(),s.getTakenAt()); }
}
