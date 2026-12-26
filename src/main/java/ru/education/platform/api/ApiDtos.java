package ru.education.platform.api;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import ru.education.platform.entity.Role;
import ru.education.platform.entity.QuestionType;
import ru.education.platform.entity.EnrollmentStatus;

public final class ApiDtos {
    private ApiDtos() {}
    public record UserRequest(@NotBlank String name, @Email @NotBlank String email, @NotNull Role role) {}
    public record UserResponse(Long id, String name, String email, Role role) {}
    public record ProfileRequest(String bio, String avatarUrl) {}
    public record ProfileResponse(Long id, Long userId, String bio, String avatarUrl) {}
    public record CategoryRequest(@NotBlank String name) {}
    public record CategoryResponse(Long id, String name) {}
    public record TagRequest(@NotBlank String name) {}
    public record TagResponse(Long id, String name) {}
    public record CourseRequest(@NotBlank String title, String description, @NotNull Long categoryId,
                                @NotNull Long teacherId, String duration, LocalDate startDate) {}
    public record CourseResponse(Long id, String title, String description, String category,
                                 Long teacherId, String teacherName, String duration, LocalDate startDate,
                                 List<ModuleResponse> modules, List<String> tags) {}
    public record EnrollmentResponse(Long id, Long studentId, Long courseId, LocalDate enrollDate, String status) {}
    public record EnrollmentStatusRequest(@NotNull EnrollmentStatus status) {}
    public record ModuleResponse(Long id, String title, Integer orderIndex, String description, List<LessonResponse> lessons) {}
    public record LessonResponse(Long id, String title, String content, String videoUrl) {}
    public record ModuleRequest(@NotBlank String title, Integer orderIndex, String description) {}
    public record LessonRequest(@NotBlank String title, String content, String videoUrl) {}
    public record AssignmentRequest(@NotBlank String title, String description, LocalDate dueDate, @Min(1) Integer maxScore) {}
    public record AssignmentResponse(Long id, String title, String description, LocalDate dueDate, Integer maxScore) {}
    public record SubmissionRequest(@NotNull Long studentId, @NotBlank String content) {}
    public record GradeRequest(@NotNull @Min(0) Integer score, String feedback) {}
    public record SubmissionResponse(Long id, Long assignmentId, Long studentId, LocalDateTime submittedAt, String content, Integer score, String feedback) {}
    public record QuizAnswerRequest(@NotNull Long studentId, @NotEmpty List<@NotNull Long> selectedOptionIds) {}
    public record QuizRequest(@NotBlank String title, @Min(1) Integer timeLimit) {}
    public record OptionRequest(@NotBlank String text, boolean correct) {}
    public record QuestionRequest(@NotBlank String text, @NotNull QuestionType type, @NotEmpty List<@Valid OptionRequest> options) {}
    public record OptionResponse(Long id, String text, boolean correct) {}
    public record QuestionResponse(Long id, String text, QuestionType type, List<OptionResponse> options) {}
    public record OptionUpdateRequest(@NotBlank String text, boolean correct) {}
    public record QuestionUpdateRequest(@NotBlank String text, @NotNull QuestionType type) {}
    public record QuizResponse(Long id, String title, Integer timeLimit, List<QuestionResponse> questions) {}
    public record QuizSubmissionResponse(Long id, Long quizId, Long studentId, Integer score, LocalDateTime takenAt) {}
    public record QuizScoreUpdateRequest(@NotNull @Min(0) @Max(100) Integer score) {}
    public record ReviewRequest(@NotNull Long studentId, @NotNull @Min(1) @Max(5) Integer rating, String comment) {}
    public record ReviewResponse(Long id, Long courseId, Long studentId, Integer rating, String comment, LocalDateTime createdAt) {}
}
