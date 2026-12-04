-- V11 — Myanmar region seeds
-- Seeds the 15 canonical regions used by the project (regions only).
-- Township seeds are intentionally deferred until a verified township dataset exists.
--
-- Names follow the project's canonical in-repository vocabulary
-- (frontend REGIONS / Python Region enum / ML dataset). They are NOT claimed to be
-- independently verified official government spellings.
--
-- Deterministic UUID strategy:
--   id = UUIDv5(namespace = 6ba7b810-9dad-11d1-80b4-00c04fd430c8 (RFC 4122 DNS),
--               name      = "sait-pyo-phaw:region:<RegionName>")
-- UUIDs are precomputed and hardcoded below (no random UUID functions in SQL) so
-- the mapping is stable and reproducible across environments.
--
-- Idempotency: ON CONFLICT (name) DO NOTHING against uq_regions_name.
-- Existing regions are never updated or deleted. Schema only otherwise: no DDL.

INSERT INTO regions (id, name, status) VALUES
    ('f90cba80-947b-5b9d-a8d0-08f35cdb5c09', 'Ayeyarwady', 'ACTIVE'),
    ('98216d64-8ddb-5dbf-acc4-a3440cafdef4', 'Bago',       'ACTIVE'),
    ('234775e2-cc4b-5e2c-89a3-3da879c34329', 'Chin',       'ACTIVE'),
    ('e3c4586b-8439-5eb0-8cfe-5afbdf1f603f', 'Kachin',     'ACTIVE'),
    ('f584f6cd-f39c-5714-957d-421d90c46c61', 'Kayah',      'ACTIVE'),
    ('e37575cc-c8ff-5df9-a018-7db9fdee1f57', 'Kayin',      'ACTIVE'),
    ('63c4a0bc-aef2-5ab7-822c-62939d1099cc', 'Magway',     'ACTIVE'),
    ('84b93f63-4f56-5107-af69-8aef2f2f1842', 'Mandalay',   'ACTIVE'),
    ('0beac3ac-8649-5e0f-a860-748893aa4b38', 'Mon',        'ACTIVE'),
    ('d1e0fea7-1006-5ad7-a147-ae8332af354b', 'Nay Pyi Taw', 'ACTIVE'),
    ('5708460d-f228-5740-ac75-7def5602ed29', 'Rakhine',    'ACTIVE'),
    ('bd887324-dbaa-5757-9e72-384f1e7bf66f', 'Sagaing',    'ACTIVE'),
    ('dcae4a5d-97e0-5aaf-a365-e55663ba8c4b', 'Shan',       'ACTIVE'),
    ('3f986cb0-af54-59ea-aa7c-c16a5279775e', 'Tanintharyi','ACTIVE'),
    ('5d9303bb-6258-55b8-ba42-0684fc081b28', 'Yangon',     'ACTIVE')
ON CONFLICT (name) DO NOTHING;
