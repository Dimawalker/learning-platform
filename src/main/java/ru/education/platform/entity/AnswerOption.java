package ru.education.platform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Getter @Setter @NoArgsConstructor
public class AnswerOption {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="question_id", nullable=false) private Question question;
    @Column(nullable=false, length=1000) private String text;
    @Column(nullable=false) private boolean correct;
}
