-- Crea la tabla principal de bootcamps.
CREATE TABLE IF NOT EXISTS bootcamps (
    -- Crea la llave primaria autoincremental.
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    -- Crea la columna de nombre del bootcamp.
    name VARCHAR(120) NOT NULL,
    -- Crea la columna normalizada para validar unicidad sin mayusculas.
    normalized_name VARCHAR(120) NOT NULL,
    -- Crea la columna de descripcion.
    description VARCHAR(500) NOT NULL,
    -- Crea la fecha de lanzamiento del bootcamp.
    launch_date DATE NOT NULL,
    -- Crea la duracion del bootcamp en semanas.
    duration_weeks INT NOT NULL,
    -- Crea la columna con ids de capacidades asociadas (CSV).
    capability_ids VARCHAR(100) NOT NULL,
    -- Crea la restriccion unica para nombre normalizado.
    CONSTRAINT uk_bootcamps_normalized_name UNIQUE (normalized_name)
);
