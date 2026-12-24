-- HU #5: tablas del test vocacional en el esquema recommender.
-- question y question_option son catálogo (se cargan en V2). test_attempt y attempt_answer los llena el estudiante.

CREATE TABLE recommender.question (
                                    id        integer       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                    code      varchar(4)    NOT NULL UNIQUE,
                                    area      char(1)       NOT NULL,
                                    text      varchar(300)  NOT NULL,
                                    position  integer       NOT NULL UNIQUE,
                                    CONSTRAINT question_area_valida CHECK (area IN ('R', 'I', 'A', 'S', 'E', 'C')),
                                    CONSTRAINT question_code_valido CHECK (code ~ '^[RIASEC][0-9]+$' AND left(code, 1) = area)
  );

CREATE TABLE recommender.question_option (
                                           id           integer       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                           question_id  integer       NOT NULL REFERENCES recommender.question (id),
                                           text         varchar(100)  NOT NULL,
                                           value        smallint      NOT NULL,
                                           position     smallint      NOT NULL,
                                           CONSTRAINT option_value_valido UNIQUE (question_id, value),
                                           CONSTRAINT option_position_unica UNIQUE (question_id, position),
                                           CONSTRAINT option_id_con_pregunta UNIQUE (id, question_id),
                                           CONSTRAINT option_value_en_rango CHECK (value BETWEEN 0 AND 4)
);

CREATE TABLE recommender.test_attempt (
                                        id          uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
                                        user_id     uuid         NOT NULL,
                                        created_at  timestamptz  NOT NULL DEFAULT now(),
                                        score_r     smallint     NOT NULL,
                                        score_i     smallint     NOT NULL,
                                        score_a     smallint     NOT NULL,
                                        score_s     smallint     NOT NULL,
                                        score_e     smallint     NOT NULL,
                                        score_c     smallint     NOT NULL,
                                        top_areas   varchar(3)   NOT NULL,
                                        CONSTRAINT attempt_puntajes_validos CHECK (
                                          score_r BETWEEN 0 AND 24 AND score_i BETWEEN 0 AND 24 AND score_a BETWEEN 0 AND 24
                                            AND score_s BETWEEN 0 AND 24 AND score_e BETWEEN 0 AND 24 AND score_c BETWEEN 0 AND 24),
                                        CONSTRAINT attempt_top_areas_validas CHECK (top_areas ~ '^[RIASEC]{0,3}$')
  );

CREATE INDEX test_attempt_user_idx ON recommender.test_attempt (user_id, created_at DESC);

CREATE TABLE recommender.attempt_answer (
                                          attempt_id   uuid     NOT NULL REFERENCES recommender.test_attempt (id) ON DELETE CASCADE,
                                          question_id  integer  NOT NULL,
                                          option_id    integer  NOT NULL,
                                          PRIMARY KEY (attempt_id, question_id),
                                          FOREIGN KEY (option_id, question_id) REFERENCES recommender.question_option (id, question_id)
);
