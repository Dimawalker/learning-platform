package ru.education.platform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity @Getter @Setter @NoArgsConstructor
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String title;
    @Column(length=4000) private String description;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="category_id", nullable=false) private Category category;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="teacher_id", nullable=false) private User teacher;
    private String duration;
    private LocalDate startDate;
    @OneToMany(mappedBy="course", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true) private List<Module> modules = new ArrayList<>();
    @OneToMany(mappedBy="course", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true) private List<Enrollment> enrollments = new ArrayList<>();
    @OneToMany(mappedBy="course", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true) private List<CourseReview> reviews = new ArrayList<>();
    @ManyToMany(fetch=FetchType.LAZY) @JoinTable(name="course_tag", joinColumns=@JoinColumn(name="course_id"), inverseJoinColumns=@JoinColumn(name="tag_id")) private Set<Tag> tags = new HashSet<>();
    public void addModule(Module module) { modules.add(module); module.setCourse(this); }
}
