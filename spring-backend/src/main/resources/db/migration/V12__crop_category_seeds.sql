-- V12 — crop_category seeds
-- Seeds the six canonical crop categories used for official crops (V13).
-- No crops or crop varieties are inserted here; schema only otherwise.
--
-- Name follows uq_crop_categories_name (UNIQUE (name)) from V5, so seeding is
-- idempotent via ON CONFLICT (name) DO NOTHING. Existing categories are never
-- updated or deleted.
--
-- Deterministic UUID strategy:
--   id = UUIDv5(namespace = 6ba7b810-9dad-11d1-80b4-00c04fd430c8 (RFC 4122 DNS),
--               name      = "sait-pyo-phaw:crop-category:<CategoryName>")
-- UUIDs are precomputed and hardcoded below (no random UUID functions in SQL).

INSERT INTO crop_categories (id, name, description, status) VALUES
    ('8d0aa7fa-5489-54ae-9fac-6a6003f394eb', 'Cereals',                       NULL, 'ACTIVE'),
    ('2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', 'Pulses & Legumes',              NULL, 'ACTIVE'),
    ('6274b431-d6ac-547b-8d80-06b3e4baa1d7', 'Oilseeds',                      NULL, 'ACTIVE'),
    ('8e72229b-2118-5f54-b2a6-854d01964e88', 'Vegetables & Spices',           NULL, 'ACTIVE'),
    ('8b6dfcd9-40f9-5053-90e2-3004fe12508e', 'Fruits',                        NULL, 'ACTIVE'),
    ('680f21c5-957c-50d1-ab0c-cda2beca1e96', 'Industrial & Plantation Crops', NULL, 'ACTIVE')
ON CONFLICT (name) DO NOTHING;
