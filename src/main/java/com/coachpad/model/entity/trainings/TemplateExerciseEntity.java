package com.coachpad.model.entity.trainings;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Entity
@Data
@Builder
@Table(name = "template_exercises")
@NoArgsConstructor
@AllArgsConstructor
public class TemplateExerciseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "position", nullable = false)
    private Integer position;         // порядок в шаблоне

    @Column(name = "sets")
    private Integer sets;             // подходы

    @Column(name = "reps")
    private Integer reps;             // повторения

    @Column(name = "weight")
    private Double  weight;           // рекомендуемый вес

    @Column(name = "restSeconds")
    private Integer restSeconds;      // отдых между подходами

    @Column(name= "note", length = 500)
    private String note;              // заметка тренера
}
