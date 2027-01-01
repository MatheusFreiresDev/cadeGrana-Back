CREATE TABLE financial_analysis (
        id BIGSERIAL PRIMARY KEY,
        user_id BIGINT NOT NULL,
        category_id BIGINT NULL,
        type VARCHAR(50) NOT NULL check ( type in ('CATEGORIA_AUMENTO','PADRAO_GASTOS','COMPARACAO_HISTORICA','ALERTA_FINANCEIRO','RESUMO_PERIODICO')),
        severity VARCHAR(25) CHECK ( severity IN ('VERDE','AMARELO','VERMELHO') ),
        insight TEXT NOT NULL,
        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                CONSTRAINT fk_financial_analysis_user
                        FOREIGN KEY (user_id)
                        REFERENCES users(id),

                CONSTRAINT fk_financial_analysis_category
                        FOREIGN KEY (category_id)
                        REFERENCES category(id)
);
