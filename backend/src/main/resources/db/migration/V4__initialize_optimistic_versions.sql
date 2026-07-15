UPDATE parametro_resistencia
SET version = 0
WHERE version IS NULL;

UPDATE diario_ambiental
SET version = 0
WHERE version IS NULL;

UPDATE corpo_de_prova
SET version = 0
WHERE version IS NULL;
