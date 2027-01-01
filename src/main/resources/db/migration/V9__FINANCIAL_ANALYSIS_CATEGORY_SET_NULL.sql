-- Uma análise antiga não pode impedir a exclusão da categoria
ALTER TABLE financial_analysis DROP CONSTRAINT fk_financial_analysis_category;
ALTER TABLE financial_analysis
    ADD CONSTRAINT fk_financial_analysis_category
        FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE SET NULL;
