CREATE TABLE expense (
                         id BIGSERIAL PRIMARY KEY,
                         amount NUMERIC(15,2) NOT NULL CHECK (amount > 0),
                         description VARCHAR(250) NOT NULL,
                         category_id BIGINT NOT NULL,
                         date DATE NOT NULL DEFAULT CURRENT_DATE,
                         payment_method VARCHAR(30) NOT NULL CHECK (payment_method IN ('PIX','DINHEIRO','CARTAO_CREDITO','CARTAO_DEBITO','BOLETO')),
                         observation TEXT,
                         bill_occurrence_id BIGINT NULL,
                         user_id BIGINT NOT NULL,
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT fk_expense_category FOREIGN KEY (category_id) REFERENCES category(id),
                         CONSTRAINT fk_expense_user FOREIGN KEY (user_id) REFERENCES users(id),
                         CONSTRAINT fk_expense_bill_occurrence FOREIGN KEY (bill_occurrence_id) REFERENCES bill_occurrence(id),
                         CONSTRAINT uk_expense_bill_occurrence UNIQUE (bill_occurrence_id)
);