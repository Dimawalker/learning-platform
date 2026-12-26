package ru.education.platform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity @Getter @Setter @NoArgsConstructor
public class Quiz {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="module_id", nullable=false, unique=true) private Module module;
    @Column(nullable=false) private String title;
    private Integer timeLimit;
    @OneToMany(mappedBy="quiz", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true) private List<Question> questions = new ArrayList<>();
    @OneToMany(mappedBy="quiz", fetch=FetchType.LAZY) private List<QuizSubmission> submissions = new ArrayList<>();
}
