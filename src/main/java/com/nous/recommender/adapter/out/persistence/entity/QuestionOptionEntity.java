package com.nous.recommender.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/** Fila de recommender.question_option. Solo lectura: el catálogo se cambia con migraciones, no desde la aplicación. */
@Entity
@Immutable
@Table(name = "question_option", schema = "recommender")
public class QuestionOptionEntity {

    @Id
    private Integer id;

    @Column(name = "question_id", nullable = false)
    private Integer questionId;

    @Column(nullable = false)
    private String text;

    // En la tabla se llama "value"; aquí "points" para no chocar con la palabra VALUE de HQL.
    @Column(name = "value", nullable = false)
    private short points;

    @Column(nullable = false)
    private short position;

    protected QuestionOptionEntity() {
        // lo exige JPA
    }

    public Integer getId() {
        return id;
    }

    public Integer getQuestionId() {
        return questionId;
    }

    public String getText() {
        return text;
    }

    public short getPoints() {
        return points;
    }

    public short getPosition() {
        return position;
    }
}
