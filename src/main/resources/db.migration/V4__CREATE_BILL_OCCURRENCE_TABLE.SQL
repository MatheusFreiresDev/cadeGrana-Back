CREATE TABLE bill_occurrence (
                                 id BIGSERIAL PRIMARY KEY,

                                 bill_id BIGINT NOT NULL,
                                 nome VARCHAR(200) NOT NULL,
                                 amount NUMERIC(15,2) NOT NULL CHECK (amount > 0),
                                 due_date DATE NOT NULL,

                                 status VARCHAR(20) NOT NULL
                                     CHECK (status IN ('PENDENTE', 'PAGA')),

                                 paid_at TIMESTAMP NULL,

                                 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                 CONSTRAINT fk_bill_occurrence_bill
                                     FOREIGN KEY (bill_id)
                                         REFERENCES bill(id)
);