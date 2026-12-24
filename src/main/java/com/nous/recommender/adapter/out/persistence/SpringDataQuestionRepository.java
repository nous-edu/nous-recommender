package com.nous.recommender.adapter.out.persistence;

import com.nous.recommender.adapter.out.persistence.entity.QuestionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;

/** Solo expone lo que necesitamos: al extender Repository (y no JpaRepository) no hay save ni delete. */
public interface SpringDataQuestionRepository extends Repository<QuestionEntity, Integer> {

    @EntityGraph(attributePaths = "options")
    List<QuestionEntity> findAllByOrderByPositionAsc();
}
