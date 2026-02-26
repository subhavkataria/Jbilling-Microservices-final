-- Add plugin configuration columns to mediation_cfg table

ALTER TABLE mediation_cfg 
ADD COLUMN IF NOT EXISTS reader_plugin VARCHAR(50) DEFAULT 'csvReader';

ALTER TABLE mediation_cfg 
ADD COLUMN IF NOT EXISTS processor_plugin VARCHAR(50) DEFAULT 'defaultProcessor';

UPDATE mediation_cfg 
SET reader_plugin = 'csvReader', 
    processor_plugin = 'defaultProcessor'
WHERE reader_plugin IS NULL OR processor_plugin IS NULL;
