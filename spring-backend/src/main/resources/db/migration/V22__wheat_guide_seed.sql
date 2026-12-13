-- V22 — cultivation guide: Wheat ဂျုံ, Winter season
--
-- Placeholder educational content adapted from general public agronomy
-- references (see guide_sources); NOT yet reviewed by a qualified
-- agricultural expert. Inserted as PUBLISHED per explicit product decision
-- (admins can archive via PATCH /api/v1/admin/crop-guides/{id}/archive).
--
-- No fertilizer application rates (kg/acre) and no pesticide dosages are
-- invented here. Dosage fields defer to soil tests and local Department of
-- Agriculture guidance.
--
-- Deterministic UUID strategy (same as V11-V14, V19):
--   id = UUIDv5(namespace = 6ba7b810-9dad-11d1-80b4-00c04fd430c8 (RFC 4122 DNS),
--               name      = "sait-pyo-phaw:<entity>:wheat-winter...")
-- Idempotency: ON CONFLICT (id) DO NOTHING. Existing rows are never updated.

-- ── 1. Guide (crop = Wheat from V13) ─────────────────────────────────────────
INSERT INTO crop_guides (
    id, crop_id, title, title_mm, description, description_mm,
    season, region_id, language, difficulty_level, status,
    reviewed_by, published_at, last_reviewed_at
) VALUES (
    '25b54ad5-5a60-5555-a90e-5c1be8f18623',
    'ac212bbc-badc-5a74-8367-b1fcd9c0bbdd',
    'Wheat Cultivation Guide (Winter Season)',
    'ဂျုံစိုက်ပျိုးနည်းလမ်းညွှန် (ဆောင်းရာသီ)',
    'A step-by-step winter-season cultivation guide for wheat in Myanmar, '
        || 'covering land preparation through post-harvest handling. '
        || 'This is placeholder educational content pending review by a qualified '
        || 'agricultural expert; adapt all guidance to local soil, weather, and '
        || 'official Department of Agriculture recommendations.',
    'မြန်မာ့ဂျုံကို ဆောင်းရာသီတွင် စိုက်ပျိုးရာတွင် လိုအပ်သော အဆင့်ဆင့်သော '
        || 'လုပ်ဆောင်ချက်များကို မြေပြင်ဆင်ခြင်းမှ ရိတ်သိမ်းပြီးနောက် '
        || 'စီမံခန့်ခွဲခြင်းအထိ ဖော်ပြထားသည်။ ဤအကြောင်းအရာသည် အရည်အချင်း '
        || 'ပြည့်ဝသော စိုက်ပျိုးရေးပညာရှင်၏ စိစစ်မှုမရသေးသော နမူနာပညာရေးအကြောင်း '
        || 'အရာဖြစ်ပါသည်။ မြေဆီလွှာ၊ ရာသီဥတုနှင့် တိုင်း/ပြည်နယ်စိုက်ပျိုးရေးဦးစီးဌာန '
        || 'အကြံပြုချက်များနှင့်အညီ ဒေသအလိုက် ပြင်ဆင်အသုံးပြုရန် လိုအပ်ပါသည်။',
    'WINTER',
    NULL,
    'MYANMAR',
    'BEGINNER',
    'PUBLISHED',
    NULL, now(), NULL
) ON CONFLICT (id) DO NOTHING;

-- ── 2. Cultivation stages (6) ────────────────────────────────────────────────
INSERT INTO crop_guide_stages (
    id, crop_guide_id, stage_number, stage_name, stage_name_mm,
    description, description_mm, recommended_duration_days,
    recommended_actions, recommended_actions_mm, warning_notes, warning_notes_mm
) VALUES
('eb89c88e-ca29-52f0-a22d-b5c959190aab', '25b54ad5-5a60-5555-a90e-5c1be8f18623', 1,
 'Land Preparation', 'မြေပြင်ပြင်ဆင်ခြင်း',
 'Prepare a fine, level seedbed after the monsoon so wheat roots penetrate '
     || 'easily and the field is weed-free.',
 'မိုးရာသီပြီးနောက်အသေးစိတ်ဖြောင်းဖြောင်းမြေဖြစ်အောင်ပြင်ဆင်ပါ; ဂျုံအမြစ်များလွယ်ကူစွာ '
     || 'နက်ရှိုင်းပြီးစိုက်ခင်းတွင်ပေါက်ပင်မရှိစေရပါ။',
 10,
 'Plough when soil is moist but not sticky; incorporate rice stubble and '
     || 'residues; level well; apply basal manure if available.',
 'မြေစိုသော်လည်းတစ်တ်တစ်တ်မဖြစ်သောအခါလွှဲပြောင်းပါ; စပါးအမြစ်ချေးနှင့်ကြွင်းကျန်များ '
     || 'မြှုပ်နှံပါ; ကောင်းကောင်းညီညီညာညာဖြစ်စေပါ; ရှိပါကအခြေခံမြေဩဇာထည့်ပါ။',
 'Sowing into a cloddy seedbed gives uneven emergence; take time to finish the seedbed.',
 'အခဲပြုံးသောမြေပေါ်စိုက်ပါကအညွှန်းညီညီမထွက်; မြေပြင်ပြီးမှစိုက်ရန်အချိန်ယူပါ။'),

('97bfa563-3ed4-5546-9e8d-20a1868a4efe', '25b54ad5-5a60-5555-a90e-5c1be8f18623', 2,
 'Seed Selection', 'မျိုးစေ့ရွေးချယ်ခြင်း',
 'Select a short-duration wheat variety suited to Myanmar winters; check '
     || 'germination and seed purity before sowing.',
 'မြန်မာ့ဆောင်းရာသီနှင့်ကိုက်ညီသောအချိန်တိုဂျုံမျိုးကိုရွေးချယ်ပါ; စိုက်မီအညွှန်းထွက်နှုန်းနှင့် '
     || 'မျိုးစေ့သန့်ရှင်းမှုကိုစစ်ဆေးပါ။',
 2,
 'Match varieties to your district as recommended by local agricultural '
     || 'officials; inspect for seed-borne disease; store seed cool and dry.',
 'ဒေသဆိုင်ရာစိုက်ပျိုးရေးအရာရှိများအကြံပြုသလိုမြို့နယ်နှင့်ကိုက်ညီအောင်မျိုးရွေးပါ; မျိုးစေ့မှတဆင့်ကူးသောရောဂါစစ်ဆေးပါ; '
     || 'မျိုးစေ့ကိုအေးချမ်းခြောက်သွေ့စွာသိုလှောင်ပါ။',
 'Do not sow grain-purpose seed saved from a disease-affected field.',
 'ရောဂါထိခိုက်ခဲ့သောခြံမှသိမ်းထားသောစားသုံးရန်မျိုးစေ့ကိုမစိုက်ရ။'),

('dbcbde12-52e1-537f-b4f1-38efde39f04b', '25b54ad5-5a60-5555-a90e-5c1be8f18623', 3,
 'Sowing', 'စိုက်ပျိုးခြင်း',
 'Sow shallow in rows at the recommended rate and spacing while the soil '
     || 'still holds moisture from the monsoon.',
 'မြေတွင်မိုးရာသီစိုထိုင်းဆကျန်နေသေးချိန်တွင်အကြံပြုထားသောနှုန်းနှင့်အကွာအဝေးဖြင့် '
     || 'စားကြားအတိုင်းအနက်နည်းနည်းဖြင့်စိုက်ပါ။',
 2,
 'Sow in November to December as locally recommended; ensure uniform depth; '
     || 'press soil over seed for good contact; mark rows for weeding.',
 'ဒေသအလိုက်အကြံပြုသလိုနိုဝင်ဘာမှဒီဇင်ဘာအတွင်းစိုက်ပါ; အနက်ညီညီရှိစေပါ; '
     || 'ကောင်းမွန်သောထိတွေေ့မှုအတွက်မျိုးစေ့ပေါ်မြေဖိအောင်ထားပါ; ပေါက်ဖယ်ရန်စားကြားများအမှတ်အသားပြုပါ။',
 'Sowing too deeply delays emergence; sowing too shallow risks bird damage.',
 'အနက်လွန်းပါကအညွှန်းထွက်နောက်ကျသည်; အနက်နည်းလွန်းပါကငှက်ထိခိုက်မှုရှိသည်။'),

('08761b87-5bf2-525f-81a7-85743ec6b0d6', '25b54ad5-5a60-5555-a90e-5c1be8f18623', 4,
 'Weeding and Irrigation', 'ပေါက်ဖယ်ရှားခြင်းနှင့်ရေသွင်းခြင်း',
 'Weed early for tiller formation; irrigate at tillering, heading, and grain '
     || 'filling if rains are inadequate.',
 'အညှာထွက်ရန်စောစောပေါက်ဖယ်ရှားပါ; မိုးမလုံလောက်ပါကအညှာထွက်ချိန်၊ နို့ဆီဖူးထွက်ချိန်နှင့် '
     || 'အစေ့ဖြည့်ချိန်တွင်ရေသွင်းပါ။',
 40,
 'First weeding three to four weeks after emergence; irrigate only when the '
     || 'soil at root depth is dry; avoid waterlogging; watch for aphids during '
     || 'heading.',
 'အပင်ပေါက်ပြီးသုံးမှလေးပတ်အကြာတွင်ပထမဆုံးပေါက်ဖယ်ရှားပါ; အမြစ်အနက်တွင်မြေခြောက်မှသာရေသွင်းပါ; '
     || 'ရေများမနေစေရ; နို့ဆီဖူးထွက်ချိန်တွင် aphid များကိုကြည့်ပါ။',
 'Standing water at tillering encourages root diseases; drain promptly after heavy rain.',
 'အညှာထွက်ချိန်ရေနေခြင်းကအမြစ်ရောဂါများကိုဖြစ်စေသည်; မိုးသည်းပြီးချက်ချင်းရေထုတ်ပါ။'),

('f5be7a1a-2f84-50ad-ac71-9ecb92216088', '25b54ad5-5a60-5555-a90e-5c1be8f18623', 5,
 'Heading and Grain Filling', 'နို့ဆီဖူးထွက်ခြင်းနှင့်အစေ့ဖြည့်ခြင်း',
 'The crop heads and fills grain; moisture and nutrition now decide grain '
     || 'weight and test weight.',
 'သီးနှံကနို့ဆီဖူးထွက်ပြီးအစေ့ဖြည့်သည်; စိုထိုင်းဆနှင့်အာဟာရကယခုအခါအစေ့အလေးချိန်နှင့် '
     || 'စမ်းသပ်လေးချိန်ကိုဆုံးဖြတ်သည်။',
 30,
 'Maintain even moisture through grain filling; scout weekly for rust pustules '
     || 'and aphids; remove severely infected leaves where practical; avoid '
     || 'late nitrogen that delays ripening.',
 'အစေ့ဖြည်ချိန်တစ်လျှောက်ညီညီသောစိုထိုင်းဆထားပါ; အပတ်စဉ်အပွဲများနှင့် aphid များကိုစောင့်ကြည့်ပါ; '
     || 'ဖြစ်နိုင်ပါကပြင်းထန်စွာကူးစက်သောအရွက်များဖယ်ရှားပါ; အသက်ရင့်မှုနောက်ကျစေသောနောက်ကျနိုက်တင်းမထည့်ရ။',
 'Water stress during grain filling produces shrivelled grain; do not drain '
     || 'too early before harvest.',
 'အစေ့ဖြည့်ချိန်ရေခန်းခြောက်ပါကအစေ့ခြောက်ချို့တဲ့စေသည်; ရိတ်မီအလွန်စောစောမရေထုတ်ရ။'),

('faf2990a-4b3d-5a0c-9491-5220f855c9a9', '25b54ad5-5a60-5555-a90e-5c1be8f18623', 6,
 'Harvest and Threshing', 'ရိတ်သိမ်းခြင်းနှင့်ခြောက်ချခြင်း',
 'Harvest when the crop is golden and grain is hard; thresh gently to avoid '
     || 'cracked grain, then dry to safe moisture.',
 'သီးနှံရွှေရောင်ပြောင်းပြီးအစေ့မာသောအခါရိတ်သိမ်းပါ; အစေ့ကွဲမသွားစေရန်နူးညံ့စွာခြောက်ချပြီး '
     || 'ဘေးကင်းသောစိုထိုင်းဆအထိခြောက်ပါ။',
 14,
 'Harvest before rain wets the standing crop; dry on clean mats or platforms; '
     || 'winnow thoroughly; store at safe moisture with labels and dates.',
 'မိုးကျပြီးရိတ်မီသီးနှံတိုက်ရိုက်မထိခိုက်စေရ; သန့်ရှင်းသောဖျာ သို့ပလက်ဖောင်းများပေါ်တွင်ခြောက်ပါ; '
     || 'အပြည့်အဝလှိုင်းတိုက်ပါ; ဘေးကင်းသောစိုထိုင်းဆဖြင့်အမှတ်အသားနှင့်ရက်စွဲဖြင့်သိုလှောင်ပါ။',
 'Damp wheat in storage heats up and spoils; check bags periodically.',
 'သိုလှောင်ရာတွင်စိုသောဂျုံကအပူတက်ပြီးပျက်စီးသည်; အိတ်များကိုကြားကြားစစ်ဆေးပါ။')
ON CONFLICT (id) DO NOTHING;

-- ── 3. Crop calendar (winter season) ─────────────────────────────────────────
INSERT INTO crop_calendars (
    id, crop_guide_id, region_id, season, activity_name, activity_name_mm,
    start_month, end_month, description, description_mm
) VALUES
('d2de6bb5-57dd-5053-aaf2-310ce5cfa8c5', '25b54ad5-5a60-5555-a90e-5c1be8f18623', NULL, 'WINTER',
 'Field preparation', 'စိုက်ခင်းပြင်ဆင်ခြင်း', 10, 11,
 'Prepare the seedbed after monsoon waters recede.',
 'မိုးရေများကျဆင်းပြီးနောက်မြေပြင်ဆင်ပါ။'),
('7d75c38a-d747-5349-a2f2-956001e88849', '25b54ad5-5a60-5555-a90e-5c1be8f18623', NULL, 'WINTER',
 'Sowing', 'စိုက်ခြင်း', 11, 12,
 'Sow while soil moisture is still adequate.',
 'မြေစိုထိုင်းဆကျန်သေးချိန်တွင်စိုက်ပါ။'),
('28a162e8-b7ac-52cd-bcf0-9fa18e1389c6', '25b54ad5-5a60-5555-a90e-5c1be8f18623', NULL, 'WINTER',
 'Weeding and first irrigation', 'ပေါက်ဖယ်ရှားခြင်းနှင့်ပထမရေသွင်းခြင်း', 12, 1,
 'Weed at tillering and irrigate if dry.',
 'အညှာထွက်ချိန်တွင်ပေါက်ဖယ်ရှားပြီးခြောက်ပါကရေသွင်းပါ။'),
('c19e421c-51dc-527b-94d9-7d8ec5e112fb', '25b54ad5-5a60-5555-a90e-5c1be8f18623', NULL, 'WINTER',
 'Heading and grain filling', 'နို့ဆီဖူးထွက်ခြင်းနှင့်အစေ့ဖြည့်ခြင်း', 1, 2,
 'Protect moisture; scout for rust and aphids.',
 'စိုထိုင်းဆကာကွယ်ပါ; အပွဲနှင့် aphid များကိုစောင့်ကြည့်ပါ။'),
('3f7bd2b5-0982-5696-a68b-f6157af40124', '25b54ad5-5a60-5555-a90e-5c1be8f18623', NULL, 'WINTER',
 'Harvest and threshing', 'ရိတ်သိမ်းခြင်းနှင့်ခြောက်ချခြင်း', 2, 3,
 'Harvest golden crop and dry grain.',
 'ရွှေရောင်သီးနှံကိုရိတ်ပြီးအစေ့ခြောက်ပါ။')
ON CONFLICT (id) DO NOTHING;

-- ── 4. Source references ─────────────────────────────────────────────────────
INSERT INTO guide_sources (
    id, crop_guide_id, organization_name, document_title, source_url,
    publication_year, reference_notes, language
) VALUES
('4553117f-c8f1-5029-b4d3-a58fcda5755f', '25b54ad5-5a60-5555-a90e-5c1be8f18623',
 'Food and Agriculture Organization of the United Nations (FAO)',
 'FAO Wheat knowledge resources',
 'https://www.fao.org/wheat/en/', 2023,
 'General reference for wheat agronomy principles. Local adaptation required.',
 'ENGLISH'),
('4d0b3051-8c50-5aa9-9740-411b33efd1e8', '25b54ad5-5a60-5555-a90e-5c1be8f18623',
 'International Maize and Wheat Improvement Center (CIMMYT)',
 'CIMMYT wheat research resources',
 'https://www.cimmyt.org/', 2024,
 'General reference for wheat cultivation practices. Local adaptation required.',
 'ENGLISH')
ON CONFLICT (id) DO NOTHING;

-- ── 5. Fertilizer guidance (no invented rates) ───────────────────────────────
INSERT INTO fertilizer_guides (
    id, crop_guide_id, fertilizer_name, fertilizer_name_mm, fertilizer_type,
    growth_stage, growth_stage_mm, application_method, application_method_mm,
    dosage_guidance, dosage_guidance_mm, warning_notes, warning_notes_mm,
    source_reference_id
) VALUES
('98fcd2b4-90ed-5b67-89c2-bb2a483443d2', '25b54ad5-5a60-5555-a90e-5c1be8f18623',
 'Well-rotted compost / farmyard manure', 'အခြောက်ကောင်းသောမြေဩဇာ/ခွဲ့ရာမြေဩဇာ', 'ORGANIC',
 'Land preparation', 'မြေပြင်ဆင်ခြင်း',
 'Incorporate into the soil before sowing.',
 'မျိုးစေ့မစိုက်မီမြေထဲရောမွှေထည့်ပါ။',
 'Apply based on organic matter level of your soil; when in doubt, seek soil '
     || 'test advice from local agricultural officers.',
 'သင့်မြေဆီလွှာအညွှန်းအဆင့်အပေါ်မူတည်၍ထည့်ပါ; မသေချာပါကဒေသစိုက်ပျိုးရေးအရာရှိထံမှ '
     || 'မြေဆီလွှာစစ်ဆေးရန်တောင်းဆိုပါ။',
 'Do not use fresh, uncomposted manure directly on plants; it can burn roots.',
 'အသုံးမဝင်သေးသောမြေဩဇာကိုတိုက်ရိုက်အပင်ပေါ်မထည့်ရ; အမြစ်ကိုလောင်စေနိုင်သည်။',
 '4553117f-c8f1-5029-b4d3-a58fcda5755f'),

('b2ee8f8b-4882-5d15-80ef-012d0f699342', '25b54ad5-5a60-5555-a90e-5c1be8f18623',
 'Nitrogen fertilizer (urea or approved equivalent)', 'နိုက်တင်းမြေဩဇာ (ယူရီးယား သို့အတည်ပြုတူညီမျှမှု)', 'NITROGEN',
 'Tillering and boot stage', 'အညှာထွက်ခြင်းနှင့်နို့ဆီဖူးအိတ်အဆင့်',
 'Split applications: part at tillering, part at the boot stage, as locally '
     || 'recommended.',
 'ဒေသအလိုက်အကြံပြုသလိုခွဲထည့်ပါ: အညှာထွက်ချိန်တွင်အချို့၊ နို့ဆီဖူးအိတ်အဆင့်တွင်အချို့။',
 'Rates depend on soil fertility and variety. Use soil test results and '
     || 'Department of Agriculture recommendations for your township - do not '
     || 'copy rates from other farms.',
 'ပမာဏသည်မြေဆီကြွယ်ဝမှုနှင့်မျိုးအပေါ်မူတည်သည်။ သင့်မြို့နယ်အတွက်မြေဆီလွှာစစ်ဆေးချက်နှင့် '
     || 'စိုက်ပျိုးရေးဦးစီးဌာနအကြံပြုချက်များကိုအသုံးပြုပါ - အခြားခြံများမှပမာဏမကူးရ။',
 'Late nitrogen delays ripening and increases disease risk; split applications '
     || 'reduce loss.',
 'နောက်ကျနိုက်တင်းကအသက်ရင့်မှုနောက်ကျစေပြီးရောဂါအန္တရာယ်တိုးစေသည်; ခွဲထည့်ခြင်းကဆုံးရှုံးမှုလျှော့ချသည်။',
 '4553117f-c8f1-5029-b4d3-a58fcda5755f'),

('6836d724-2af3-5ffb-a40d-4ae785b1ccaa', '25b54ad5-5a60-5555-a90e-5c1be8f18623',
 'Balanced compound fertilizer (as per soil test)', 'ဟန်ချက်ညီမျှဓာတ်မြေဩဇာ (မြေဆီလွှာစစ်ဆေးချက်အတိုင်း)', 'COMPOUND',
 'Basal application at sowing', 'စိုက်ချိန်အခြေခံထည့်သွင်းခြင်း',
 'Apply according to soil test recommendation for N-P-K balance.',
 'N-P-K ဟန်ချက်အတွက်မြေဆီလွှာစစ်ဆေးချက်အကြံပြုချက်အတိုင်းထည့်သွင်းပါ။',
 'Only apply a compound formulation when soil test results indicate a specific '
     || 'need; otherwise follow local recommendations.',
 'မြေဆီလွှာစစ်ဆေးချက်ကအထူးလိုအပ်ချက်ပြသမှသာဓာတ်မြေဩဇာဖော်များကိုထည့်ပါ; '
     || 'မဟုတ်ပါကဒေသအကြံပြုချက်များကိုလိုက်နာပါ။',
 'Keep fertilizer away from the seed furrow to avoid seed burn.',
 'မျိုးစေ့လောင်ခြင်းရှောင်ရန်မြေဩဇာကိုမျိုးစေးစွန်းမှဝေးဝေးထားပါ။',
 NULL)
ON CONFLICT (id) DO NOTHING;

-- ── 6. Pest & disease guidance (IPM-first, no invented dosages) ─────────────
INSERT INTO pest_disease_guides (
    id, crop_guide_id, name, name_mm, type, symptoms, symptoms_mm,
    prevention_methods, prevention_methods_mm, treatment_methods, treatment_methods_mm,
    severity_level, pesticide_guidance, pesticide_guidance_mm, source_reference_id
) VALUES
('9dce5ed0-ddcf-5377-8d9a-690ade161d98', '25b54ad5-5a60-5555-a90e-5c1be8f18623',
 'Wheat rust', 'ဂျုံအပွဲရောဂါ', 'DISEASE',
 'Orange-brown pustules in stripes on leaves and stems; pustules rupture and '
     || 'release dusty spores; severe infection shrivels grain.',
 'အရွက်နှင့်အညှာပေါ်အစွန်းလိုက်အညိုလိုက်အစွန်းများ; အစွန်းများပေါက်ပြီးဖုန်းကဲ့သို့ပိုးမွှေ့များထွက်ခြင်း; '
     || 'ပြင်းထန်သောကူးစက်မှုကအစေ့ခြောက်စေသည်။',
 'Use resistant varieties where available; sow at the recommended time; avoid '
     || 'excess nitrogen; improve air movement with proper spacing; destroy '
     || 'volunteer wheat hosts after harvest.',
 'ခံနိုင်ရည်ရှိသောမျိုးများရှိပါကအသုံးပြုပါ; အကြံပြုအချိန်တွင်စိုက်ပါ; နိုက်တင်းအလွန်အကျွံမထည့်ရ; '
     || 'သင့်တော်သောအကွာအဝေးဖြင့်လေဝင်လေထွက်တိုးတက်စေပါ; ရိတ်ပြီးနောက်အလိုအလျောက်ပေါက်ဂျုံရင်းမြစ်များဖျက်ပါ။',
 'Remove heavily infected plants where practical; keep field clean of volunteers; '
     || 'improve drainage in low spots.',
 'ဖြစ်နိုင်ပါကပြင်းထန်စွာကူးစက်သောအပင်များဖယ်ရှားပါ; အလိုအလျောက်ပေါက်ပင်များမရှိစေရ; '
     || 'နိမ့်သောနေရာများတွင်ရေကြောက်တိုးတက်စေပါ။',
 'HIGH',
 'Fungicides may be warranted during severe rust epidemics if local guidance '
     || 'recommends control; use a registered product exactly per label and '
     || 'observe the pre-harvest interval; consult agricultural officers.',
 'ပြင်းထန်သောအပွဲရောဂါဖြန့်ဖြူးမှုအတွင်းဒေသလမ်းညွှန်ချက်ကထိန်းချုပ်ရန်အကြံပြုပါကမှိုသတ်ဆေးသုံးရန် '
     || 'အကြောင်းပြုနိုင်သည်; မှတ်ပုံတင်ထားသောထုတ်ကုန်ကိုတံဆိပ်အတိုင်းသုံးပြီးရိတ်သိမ်းမီစောင့်ဆိုင်းချိန်ကို '
     || 'လေးစားပါ; စိုက်ပျိုးရေးအရာရှိနှင့်တိုင်ပင်ပါ။',
 '4d0b3051-8c50-5aa9-9740-411b33efd1e8'),

('15e639b5-b480-5d3d-9d97-5d9257b7f01a', '25b54ad5-5a60-5555-a90e-5c1be8f18623',
 'Aphids', 'ပိုးချေးငွေ့', 'PEST',
 'Clusters of small soft-bodied insects on leaves and heads; sticky honeydew '
     || 'and sooty mould; twisted or stunted heads in heavy infestation.',
 'အရွက်နှင့်နို့ဆီဖူးပေါ်တွင်အသားနူးညံ့သောအင်းကောင်ငယ်အစုလိုက်; ချိုသောပျော်ရွှင်မှုနှင့် '
     || 'အမဲရောင်မှို; ပြင်းထန်သောဖိစီးမှုတွင်နို့ဆီဖူးကွေးခြင်း သို့ငယ်ခြင်း။',
 'Conserve ladybirds, lacewings, and parasitic wasps; control ants that farm '
     || 'aphids; remove heavily infested tillers; avoid excess nitrogen that '
     || 'produces succulent growth.',
 'ပိုးစားပိုးနှင့်ပိုးပေါက်စဉ်းများကိုထိန်းသိမ်းပါ; aphid များကိုမွေးမြူသောပိုးမွှားများကိုထိန်းချုပ်ပါ; '
     || 'ဖိစီးမှုပြင်းထန်သောအညှာများဖယ်ရှားပါ; အရည်များသောကြွက်ထွက်များဖြစ်စေသောနိုက်တင်းအလွန်အကျွံမထည့်ရ။',
 'Spray with a strong jet of water to dislodge colonies; apply locally '
     || 'recommended control only when infestation thresholds are reached, '
     || 'following label instructions and pre-harvest intervals.',
 'အကျိုးအားဖြင့်ရေဖြင့်တိုက်ချ၍အုပ်စုများကိုဖယ်ရှားပါ; ဒေသအကြံပြုထားသောထိန်းချုပ်မှုကို '
     || 'ဖိစီးမှုနှုန်းတန်းတူရောက်မှသာတံဆိပ်ညွှန်းနှင့်ရိတ်သိမ်းမီစောင့်ဆိုင်းချိန်ကိုလိုက်နာ၍သုံးပါ။',
 'MEDIUM',
 'If insecticide use is unavoidable, select a product registered for wheat, '
     || 'avoid spraying during flowering to protect pollinators, follow the '
     || 'label exactly, observe the pre-harvest interval, and consult local '
     || 'agricultural officers.',
 'ပိုးသတ်ဆေးအသုံးပြုရန်မဖြစ်မနေလိုအပ်ပါကဂျုံအတွက်မှတ်ပုံတင်ထားသောထုတ်ကုန်ကိုရွေးပါ; '
     || 'ပေါက်ချိုးများကိုကာကွယ်ရန်ပွင့်ချိန်တွင်မဖြန်းရ; တံဆိပ်အတိုင်းတိတိကျကျလိုက်နာပါ; '
     || 'ရိတ်သိမ်းမီစောင့်ဆိုင်းချိန်ကိုလေးစားပါ; ဒေသစိုက်ပျိုးရေးအရာရှိနှင့်တိုင်ပင်ပါ။',
 '4d0b3051-8c50-5aa9-9740-411b33efd1e8'),

('7e820434-f70f-565e-bd68-e4bc88186b51', '25b54ad5-5a60-5555-a90e-5c1be8f18623',
 'Powdery mildew', 'ဖြူဖြူမှိုရောဂါ', 'DISEASE',
 'White powdery patches on leaves and stems; patches age to brown; affected '
     || 'plants tiller poorly and fill grain badly.',
 'အရွက်နှင့်အညှာပေါ်ဖြူဖြူဖုန်းကဲ့သို့အကွက်များ; အကွက်များအညိုရောင်အိုမင်းလာခြင်း; '
     || 'ထိခိုက်သောအပင်များအညှာနည်းနည်းထွက်ပြီးအစေ့မကောင်းဖြည့်ပါ။',
 'Ensure good spacing and air movement; destroy crop residues; avoid excess '
     || 'nitrogen; use resistant varieties where available; irrigate in the '
     || 'morning so foliage dries quickly.',
 'ကွာခြားမှုနှင့်လေဝင်လေထွက်ကောင်းစေပါ; သီးနှံကြွင်းကျန်များဖျက်ပါ; နိုက်တင်းအလွန်အကျွံမထည့်ရ; '
     || 'ခံနိုင်ရည်ရှိသောမျိုးများရှိပါကအသုံးပြုပါ; အရွက်မြန်မြန်ခြောက်စေရန်မနက်ခင်းတွင်ရေသွင်းပါ။',
 'Remove heavily infected leaves where practical; improve airflow between rows; '
     || 'do not over-fertilize with nitrogen.',
 'ဖြစ်နိုင်ပါကပြင်းထန်စွာကူးစက်သောအရွက်များဖယ်ရှားပါ; စားကြားကြားလေဝင်လေထွက်တိုးတက်စေပါ; '
     || 'နိုက်တင်းဖြင့်လွန်ကဲမထည့်ရ။',
 'LOW',
 'Fungicides are rarely needed under good management. If an outbreak threatens '
     || 'and local guidance recommends control, use a registered product exactly '
     || 'per label and observe the pre-harvest interval.',
 'ကောင်းမွန်သောစီမံခန့်ခွဲမှုအောက်တွင်မှိုသတ်ဆေးပုံမှန်မလိုအပ်ပါ။ ရောဂါဖြန့်ဖြူးမှုခြိမ်းခြောက်ပြီး '
     || 'ဒေသလမ်းညွှန်ချက်ကထိန်းချုပ်ရန်အကြံပြုပါကမှတ်ပုံတင်ထားသောထုတ်ကုန်ကိုတံဆိပ်အတိုင်းသုံးပြီး '
     || 'ရိတ်သိမ်းမီစောင့်ဆိုင်းချိန်ကိုလေးစားပါ။',
 '4d0b3051-8c50-5aa9-9740-411b33efd1e8')
ON CONFLICT (id) DO NOTHING;
