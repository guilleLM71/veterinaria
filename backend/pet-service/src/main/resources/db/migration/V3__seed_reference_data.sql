-- Reference data for species and breeds
-- Idempotent: only inserts if tables are empty (handles both fresh and pre-seeded databases)

INSERT INTO species (name, description)
SELECT * FROM (
    SELECT 'Perro' AS name, 'Canino doméstico' AS description
    UNION ALL SELECT 'Gato', 'Felino doméstico'
    UNION ALL SELECT 'Ave', 'Aves domésticas'
    UNION ALL SELECT 'Roedor', 'Roedores domésticos'
    UNION ALL SELECT 'Reptil', 'Reptiles domésticos'
    UNION ALL SELECT 'Pez', 'Peces de acuario'
    UNION ALL SELECT 'Conejo', 'Conejos domésticos'
    UNION ALL SELECT 'Otro', 'Otras especies'
) tmp
WHERE NOT EXISTS (SELECT 1 FROM species);

INSERT INTO breeds (name, species_id)
SELECT * FROM (
    SELECT 'Labrador', (SELECT id FROM species WHERE name = 'Perro' LIMIT 1)
    UNION ALL SELECT 'Pastor Alemán', (SELECT id FROM species WHERE name = 'Perro' LIMIT 1)
    UNION ALL SELECT 'Bulldog', (SELECT id FROM species WHERE name = 'Perro' LIMIT 1)
    UNION ALL SELECT 'Poodle', (SELECT id FROM species WHERE name = 'Perro' LIMIT 1)
    UNION ALL SELECT 'Chihuahua', (SELECT id FROM species WHERE name = 'Perro' LIMIT 1)
    UNION ALL SELECT 'Golden Retriever', (SELECT id FROM species WHERE name = 'Perro' LIMIT 1)
    UNION ALL SELECT 'Otro', (SELECT id FROM species WHERE name = 'Perro' LIMIT 1)
    UNION ALL SELECT 'Persa', (SELECT id FROM species WHERE name = 'Gato' LIMIT 1)
    UNION ALL SELECT 'Siamés', (SELECT id FROM species WHERE name = 'Gato' LIMIT 1)
    UNION ALL SELECT 'Maine Coon', (SELECT id FROM species WHERE name = 'Gato' LIMIT 1)
    UNION ALL SELECT 'Bengalí', (SELECT id FROM species WHERE name = 'Gato' LIMIT 1)
    UNION ALL SELECT 'Otro', (SELECT id FROM species WHERE name = 'Gato' LIMIT 1)
) tmp
WHERE NOT EXISTS (SELECT 1 FROM breeds);
