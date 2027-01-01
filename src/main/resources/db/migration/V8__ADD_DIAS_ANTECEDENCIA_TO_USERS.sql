ALTER TABLE users
    ADD COLUMN dias_antecedencia INTEGER NOT NULL DEFAULT 3 CHECK (dias_antecedencia BETWEEN 0 AND 28);
