package ru.education.platform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity @Table(uniqueConstraints=@UniqueConstraint(columnNames={"assignment_id","student_id"})) @Getter @Setter @NoArgsConstructor
public class Submission {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="assignment_id", nullable=false) private Assignment assignment;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="student_id", nullable=false) private User student;
    @Column(nullable=false) private LocalDateTime submittedAt;
    @Column(nullable=false, length=10000) private String content;
    private Integer score;
    @Column(length=4000) private String feedback;
}
