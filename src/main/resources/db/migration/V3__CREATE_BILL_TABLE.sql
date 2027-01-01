CREATE TABLE bill (
                      id BIGSERIAL PRIMARY KEY,
                      nome VARCHAR(250) NOT NULL,
                      valor NUMERIC(15,2) NOT NULL CHECK (valor > 0),
                      category_id BIGINT NOT NULL,
                      dia_vencimento INTEGER NOT NULL CHECK (dia_vencimento BETWEEN 1 AND 31),
                      periodicidade VARCHAR(20) NOT NULL CHECK (periodicidade IN ('SEMANAL','MENSAL','DIARIO','ANUAL')),
                      status VARCHAR(10) NOT NULL CHECK (status IN ('ATIVA','INATIVA')),
                      user_id BIGINT NOT NULL,
                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                      updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                      CONSTRAINT fk_category_bill FOREIGN KEY (category_id) REFERENCES category(id),
                      CONSTRAINT fk_user_bill FOREIGN KEY (user_id) REFERENCES users(id)
);