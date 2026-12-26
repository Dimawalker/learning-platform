package ru.education.platform.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name="users") @Getter @Setter @NoArgsConstructor
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Column(nullable=false) private String name;
    @Email @NotBlank @Column(nullable=false, unique=true) private String email;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
    @OneToOne(mappedBy="user", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true) private Profile profile;
    @OneToMany(mappedBy="student", fetch=FetchType.LAZY) private List<Enrollment> enrollments = new ArrayList<>();
    @OneToMany(mappedBy="student", fetch=FetchType.LAZY) private List<Submission> submissions = new ArrayList<>();
    @OneToMany(mappedBy="student", fetch=FetchType.LAZY) private List<QuizSubmission> quizSubmissions = new ArrayList<>();
    @OneToMany(mappedBy="student", fetch=FetchType.LAZY) private List<CourseReview> reviews = new ArrayList<>();
}
