package ru.education.platform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity @Getter @Setter @NoArgsConstructor
public class Question {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="quiz_id", nullable=false) private Quiz quiz;
    @Column(nullable=false, length=2000) private String text;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private QuestionType type = QuestionType.SINGLE_CHOICE;
    @OneToMany(mappedBy="question", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true) private List<AnswerOption> options = new ArrayList<>();
}
