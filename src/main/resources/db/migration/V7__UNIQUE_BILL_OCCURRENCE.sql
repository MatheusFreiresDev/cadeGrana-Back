ALTER TABLE bill_occurrence
    ADD CONSTRAINT uk_bill_occurrence_bill_due_date UNIQUE (bill_id, due_date);
