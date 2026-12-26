package ru.education.platform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Entity @Table(uniqueConstraints=@UniqueConstraint(columnNames={"student_id","course_id"})) @Getter @Setter @NoArgsConstructor
public class Enrollment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="student_id", nullable=false) private User student;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="course_id", nullable=false) private Course course;
    @Column(nullable=false) private LocalDate enrollDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private EnrollmentStatus status = EnrollmentStatus.ACTIVE;
}
