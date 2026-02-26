-- Add error tracking columns to mediation_record table
ALTER TABLE mediation_record 
ADD COLUMN IF NOT EXISTS error_code VARCHAR(50),
ADD COLUMN IF NOT EXISTS error_message VARCHAR(500);

-- Create mediation_record_line table
CREATE TABLE IF NOT EXISTS mediation_record_line (
    id SERIAL PRIMARY KEY,
    mediation_record_id INTEGER NOT NULL,
    order_line_id INTEGER,
    event_description VARCHAR(500),
    amount DECIMAL(19,4),
    quantity DECIMAL(19,4),
    optlock INTEGER DEFAULT 0,
    FOREIGN KEY (mediation_record_id) REFERENCES mediation_record(id)
);

-- Create mediation_error_record table
CREATE TABLE IF NOT EXISTS mediation_error_record (
    id SERIAL PRIMARY KEY,
    mediation_record_id INTEGER,
    mediation_process_id INTEGER NOT NULL,
    error_code VARCHAR(50) NOT NULL,
    error_message VARCHAR(1000),
    error_timestamp TIMESTAMP NOT NULL,
    record_data VARCHAR(2000),
    optlock INTEGER DEFAULT 0,
    FOREIGN KEY (mediation_record_id) REFERENCES mediation_record(id),
    FOREIGN KEY (mediation_process_id) REFERENCES mediation_process(id)
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_record_line_record_id ON mediation_record_line(mediation_record_id);
CREATE INDEX IF NOT EXISTS idx_error_record_process_id ON mediation_error_record(mediation_process_id);
CREATE INDEX IF NOT EXISTS idx_error_record_record_id ON mediation_error_record(mediation_record_id);
CREATE INDEX IF NOT EXISTS idx_mediation_record_status ON mediation_record(status_id);
