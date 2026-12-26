package ru.education.platform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity @Getter @Setter @NoArgsConstructor
public class Assignment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="lesson_id", nullable=false) private Lesson lesson;
    @Column(nullable=false) private String title;
    @Column(length=4000) private String description;
    private LocalDate dueDate;
    private Integer maxScore = 100;
    @OneToMany(mappedBy="assignment", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true) private List<Submission> submissions = new ArrayList<>();
}
