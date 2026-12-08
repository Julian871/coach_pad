package com.coachpad.model.entity.trainings;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Entity
@Data
@Builder
@Table(name = "workout_templates")
@NoArgsConstructor
@AllArgsConstructor
public class WorkoutTemplateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "deleted", nullable = false)
    @Builder.Default
    private boolean deleted = false;
}
