CREATE TABLE category (
                          id BIGSERIAL PRIMARY KEY,
                          nome VARCHAR(100) NOT NULL,
                          cor VARCHAR(7),
                          user_id BIGINT NOT NULL,

                          CONSTRAINT fk_category_user
                              FOREIGN KEY (user_id)
                                  REFERENCES users(id),

                          CONSTRAINT uk_category_nome_user
                              UNIQUE (nome, user_id),

                          CONSTRAINT chk_category_cor
                              CHECK (cor IS NULL OR cor ~ '^#[0-9A-Fa-f]{6}$')
    );