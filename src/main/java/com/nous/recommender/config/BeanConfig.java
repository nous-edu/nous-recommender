package com.nous.recommender.config;

import com.nous.recommender.adapter.out.persistence.JpaQuestionRepositoryAdapter;
import com.nous.recommender.adapter.out.persistence.SpringDataQuestionRepository;
import com.nous.recommender.application.port.out.QuestionRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Raíz de composición: aquí se conecta cada puerto con el adaptador que lo implementa. */
@Configuration
public class BeanConfig {

    @Bean
    QuestionRepositoryPort questionRepositoryPort(SpringDataQuestionRepository repository) {
        return new JpaQuestionRepositoryAdapter(repository);
    }
}
