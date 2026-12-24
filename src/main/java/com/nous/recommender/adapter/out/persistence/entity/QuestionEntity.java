package com.nous.recommender.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.Immutable;

/** Fila de recommender.question. Solo lectura: el catálogo se cambia con migraciones. */
@Entity
@Immutable
@Table(name = "question", schema = "recommender")
public class QuestionEntity {

    @Id
    private Integer id;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false, length = 1)
    private char area;

    @Column(nullable = false)
    private String text;

    @Column(nullable = false)
    private int position;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", insertable = false, updatable = false)
    @OrderBy("points ASC")
    private List<QuestionOptionEntity> options = new ArrayList<>();

    protected QuestionEntity() {
        // lo exige JPA
    }

    public Integer getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public char getArea() {
        return area;
    }

    public String getText() {
        return text;
    }

    public int getPosition() {
        return position;
    }

    public List<QuestionOptionEntity> getOptions() {
        return options;
    }
}
