package ru.education.platform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name="course_modules") @Getter @Setter @NoArgsConstructor
public class Module {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="course_id", nullable=false) private Course course;
    @Column(nullable=false) private String title;
    private Integer orderIndex;
    @Column(length=2000) private String description;
    @OneToMany(mappedBy="module", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true) private List<Lesson> lessons = new ArrayList<>();
    @OneToOne(mappedBy="module", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true) private Quiz quiz;
    public void addLesson(Lesson lesson) { lessons.add(lesson); lesson.setModule(this); }
}
