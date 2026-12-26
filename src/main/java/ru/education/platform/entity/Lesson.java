package ru.education.platform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity @Getter @Setter @NoArgsConstructor
public class Lesson {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="module_id", nullable=false) private Module module;
    @Column(nullable=false) private String title;
    @Column(length=10000) private String content;
    private String videoUrl;
    @OneToMany(mappedBy="lesson", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true) private List<Assignment> assignments = new ArrayList<>();
}
