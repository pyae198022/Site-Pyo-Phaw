-- V13 — official crop seeds
-- Seeds the 33 official crops mapped to the six categories seeded in V12.
-- Official crops only: farmer_id is NULL, crop_type = 'OFFICIAL', status = 'ACTIVE'.
-- No crop varieties are inserted here (V14). No DDL.
--
-- Deterministic UUID strategy:
--   id = UUIDv5(namespace = 6ba7b810-9dad-11d1-80b4-00c04fd430c8 (RFC 4122 DNS),
--               name      = "sait-pyo-phaw:official-crop:<ExactCropLabel>")
-- UUIDs are precomputed and hardcoded below (no random UUID functions in SQL).
--
-- Idempotency: ON CONFLICT DO NOTHING (no target). crop name has no plain UNIQUE
-- constraint; uniqueness is enforced by the partial index uq_official_crop_name.
-- Existing crop records are never updated or deleted.

INSERT INTO crops (id, category_id, farmer_id, name, crop_type, status) VALUES
    -- Cereals (8d0aa7fa-5489-54ae-9fac-6a6003f394eb)
    ('e6712fb2-d9bd-58f0-8e31-b9bec2d92b71', '8d0aa7fa-5489-54ae-9fac-6a6003f394eb', NULL, 'Paddy',                 'OFFICIAL', 'ACTIVE'),
    ('482f1f87-b804-567a-82d1-a8894b0557ca', '8d0aa7fa-5489-54ae-9fac-6a6003f394eb', NULL, 'Maize',                 'OFFICIAL', 'ACTIVE'),
    ('ac212bbc-badc-5a74-8367-b1fcd9c0bbdd', '8d0aa7fa-5489-54ae-9fac-6a6003f394eb', NULL, 'Wheat',                 'OFFICIAL', 'ACTIVE'),

    -- Pulses & Legumes (2a59d9c6-b5bc-52ac-af46-fc6c72e8a156)
    ('020ee87d-6c6c-5a5d-b3ce-7ff244cbe1a2', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Bocatepe(Cow Pea)',     'OFFICIAL', 'ACTIVE'),
    ('4760071f-a0f2-5309-8ad8-7b5832ec7507', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Butter Bean',           'OFFICIAL', 'ACTIVE'),
    ('c134b35f-3684-562c-8273-7fafbbfd1757', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Gram(Chick pea)',       'OFFICIAL', 'ACTIVE'),
    ('3305fea5-90bc-523b-aa4b-4515fda6073d', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Matpe(Blackgram)',      'OFFICIAL', 'ACTIVE'),
    ('3686ca1d-c62c-5d4d-be01-8e71743bcc95', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Panauk(Krishna mung)',  'OFFICIAL', 'ACTIVE'),
    ('f171e2b0-5ee6-5382-8a4f-642a026aad81', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Pebyugale(Duffin bean)','OFFICIAL', 'ACTIVE'),
    ('3ca23352-6a51-51b6-b0c7-39c6e686384d', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Pedisein(Greengram)',   'OFFICIAL', 'ACTIVE'),
    ('91732505-e5a5-57a0-b5af-45fa719f4f6c', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Pegya(Lima bean)',      'OFFICIAL', 'ACTIVE'),
    ('d66016c5-eb2f-5b44-a3d9-0b0324eb58b9', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Pegyi(Lablab bean)',    'OFFICIAL', 'ACTIVE'),
    ('194fd7b8-9756-5a3d-a737-a711715b0548', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Pelun(Cow pea)',         'OFFICIAL', 'ACTIVE'),
    ('0c29aa00-6b87-51b7-9788-05f82c7db834', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Pesingon(Pigeon pea)',  'OFFICIAL', 'ACTIVE'),
    ('80050357-daa7-5d52-a66f-148a2696a8c8', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Peyin(Rice bean)',      'OFFICIAL', 'ACTIVE'),
    ('f2eb08c3-ddee-5b64-8bee-59310b9b3472', '2a59d9c6-b5bc-52ac-af46-fc6c72e8a156', NULL, 'Sadawpe(Garden pea)',   'OFFICIAL', 'ACTIVE'),

    -- Oilseeds (6274b431-d6ac-547b-8d80-06b3e4baa1d7)
    ('b1880a6b-56ec-5790-9379-65c59ec34548', '6274b431-d6ac-547b-8d80-06b3e4baa1d7', NULL, 'Groundnut(Rain)',       'OFFICIAL', 'ACTIVE'),
    ('98cbbd03-051d-5b68-823a-e13277978d7a', '6274b431-d6ac-547b-8d80-06b3e4baa1d7', NULL, 'Groundnut(Winter)',     'OFFICIAL', 'ACTIVE'),
    ('b9d6cf11-ad73-5691-a570-63af181994b7', '6274b431-d6ac-547b-8d80-06b3e4baa1d7', NULL, 'Peboke(Soy bean)',      'OFFICIAL', 'ACTIVE'),
    ('ccd7c7c3-f586-5b11-9661-bb11eff1a067', '6274b431-d6ac-547b-8d80-06b3e4baa1d7', NULL, 'Sesamum(Early)',        'OFFICIAL', 'ACTIVE'),
    ('c80ce781-1240-51c4-8b38-d20671b3383b', '6274b431-d6ac-547b-8d80-06b3e4baa1d7', NULL, 'Sesamum(Late)',         'OFFICIAL', 'ACTIVE'),
    ('3dd0e9df-d3da-503b-9c56-ecf9d0f38d2b', '6274b431-d6ac-547b-8d80-06b3e4baa1d7', NULL, 'Sesamum(Summer)',       'OFFICIAL', 'ACTIVE'),
    ('64325a24-c132-59f3-adc2-0061de684bf4', '6274b431-d6ac-547b-8d80-06b3e4baa1d7', NULL, 'Sunflower',             'OFFICIAL', 'ACTIVE'),

    -- Vegetables & Spices (8e72229b-2118-5f54-b2a6-854d01964e88)
    ('2cac46f6-bb25-5ab4-9ce7-e501c18b37a6', '8e72229b-2118-5f54-b2a6-854d01964e88', NULL, 'Chillie',               'OFFICIAL', 'ACTIVE'),
    ('9c196fa4-81b2-52f0-b2c8-4f09d0c67fe8', '8e72229b-2118-5f54-b2a6-854d01964e88', NULL, 'Garlic',                'OFFICIAL', 'ACTIVE'),
    ('2e9c2347-11d1-527b-8b8f-86d85a4d1054', '8e72229b-2118-5f54-b2a6-854d01964e88', NULL, 'Onion',                 'OFFICIAL', 'ACTIVE'),
    ('89f5df6e-e021-5d76-8b03-6cd9037d2996', '8e72229b-2118-5f54-b2a6-854d01964e88', NULL, 'Potato',                'OFFICIAL', 'ACTIVE'),

    -- Fruits (8b6dfcd9-40f9-5053-90e2-3004fe12508e)
    ('3228755a-8ca9-5580-b1b2-074611727471', '8b6dfcd9-40f9-5053-90e2-3004fe12508e', NULL, 'Plantain',              'OFFICIAL', 'ACTIVE'),

    -- Industrial & Plantation Crops (680f21c5-957c-50d1-ab0c-cda2beca1e96)
    ('56a957f9-7ae8-5960-be63-607c7e466a5a', '680f21c5-957c-50d1-ab0c-cda2beca1e96', NULL, 'Beteleaves',            'OFFICIAL', 'ACTIVE'),
    ('9467dd3f-7bd9-524b-8428-05351dbbc5a7', '680f21c5-957c-50d1-ab0c-cda2beca1e96', NULL, 'Betelnut',              'OFFICIAL', 'ACTIVE'),
    ('2272087e-fc31-5037-ac54-a2076f8aea48', '680f21c5-957c-50d1-ab0c-cda2beca1e96', NULL, 'Coffee',                'OFFICIAL', 'ACTIVE'),
    ('9e36e018-09bf-506f-88f7-374384a99416', '680f21c5-957c-50d1-ab0c-cda2beca1e96', NULL, 'Sugarcane',             'OFFICIAL', 'ACTIVE'),
    ('97c4e9d7-0eef-506d-8234-cc36dd0599ae', '680f21c5-957c-50d1-ab0c-cda2beca1e96', NULL, 'Tea',                   'OFFICIAL', 'ACTIVE')
ON CONFLICT DO NOTHING;
