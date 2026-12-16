-- Match the JPA String mapping (VARCHAR(1)) for stored standing form results.
ALTER TABLE standing_form_results
    MODIFY result_code VARCHAR(1) NOT NULL;
