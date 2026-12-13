-- V20 — cultivation guide: Matpe (Blackgram) မတ်ပဲ, Rainy season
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
--               name      = "sait-pyo-phaw:<entity>:matpe-rainy...")
-- Idempotency: ON CONFLICT (id) DO NOTHING. Existing rows are never updated.

-- ── 1. Guide (crop = Matpe(Blackgram) from V13) ──────────────────────────────
INSERT INTO crop_guides (
    id, crop_id, title, title_mm, description, description_mm,
    season, region_id, language, difficulty_level, status,
    reviewed_by, published_at, last_reviewed_at
) VALUES (
    '81dc72b2-49cb-52df-942f-580d51fc6814',
    '3305fea5-90bc-523b-aa4b-4515fda6073d',
    'Matpe (Black Gram) Cultivation Guide (Rainy Season)',
    'မတ်ပဲ (အနက်ပဲ) စိုက်ပျိုးနည်းလမ်းညွှန် (မိုးရာသီ)',
    'A step-by-step rainy-season cultivation guide for matpe (black gram) in Myanmar, '
        || 'covering land preparation through post-harvest handling. '
        || 'This is placeholder educational content pending review by a qualified '
        || 'agricultural expert; adapt all guidance to local soil, weather, and '
        || 'official Department of Agriculture recommendations.',
    'မြန်မာ့မတ်ပဲကို မိုးရာသီတွင် စိုက်ပျိုးရာတွင် လိုအပ်သော အဆင့်ဆင့်သော '
        || 'လုပ်ဆောင်ချက်များကို မြေပြင်ဆင်ခြင်းမှ ရိတ်သိမ်းပြီးနောက် '
        || 'စီမံခန့်ခွဲခြင်းအထိ ဖော်ပြထားသည်။ ဤအကြောင်းအရာသည် အရည်အချင်း '
        || 'ပြည့်ဝသော စိုက်ပျိုးရေးပညာရှင်၏ စိစစ်မှုမရသေးသော နမူနာပညာရေးအကြောင်း '
        || 'အရာဖြစ်ပါသည်။ မြေဆီလွှာ၊ ရာသီဥတုနှင့် တိုင်း/ပြည်နယ်စိုက်ပျိုးရေးဦးစီးဌာန '
        || 'အကြံပြုချက်များနှင့်အညီ ဒေသအလိုက် ပြင်ဆင်အသုံးပြုရန် လိုအပ်ပါသည်။',
    'RAINY',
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
('d81ff9f4-afe2-59a4-a61c-dbe297611613', '81dc72b2-49cb-52df-942f-580d51fc6814', 1,
 'Land Preparation', 'မြေပြင်ပြင်ဆင်ခြင်း',
 'Plough and harrow the field to a fine, level seedbed so moisture is even and '
     || 'old weeds are buried before sowing.',
 'စိုက်မီမြေကိုလွှဲပြောင်း၍ဖြိုခွဲပြီး စိုထိုင်းဆညီညီဖြစ်ပြီး အဟောင်းပေါက်ပင်များ '
     || 'မြှုပ်နှံသွားစေရန်အသေးစိတ်ဖြောင်းဖြောင်းဖြစ်အောင်ပြင်ဆင်ပါ။',
 10,
 'Work the field when soil moisture is adequate but not waterlogged; incorporate '
     || 'crop residues; control perennial weeds before they set seed; keep the '
     || 'field level so rainwater does not pool.',
 'မြေတွင်စိုထိုင်းဆလုံလောက်သော်လည်းရေများမနေသောအခါတွင်လုပ်ပါ; သီးနှံကြွင်းကျန် '
     || 'များကိုမြှုပ်နှံပါ; အမြစ်တောက်ပေါက်ပင်များအစေ့မထွက်မီဖယ်ရှားပါ; မိုးရေစုရန် '
     || 'မြေကိုညီညီညာညာထားပါ။',
 'Avoid working the field when it is excessively wet to prevent soil structure damage.',
 'မြေဆီလွှာဖွဲ့စည်းမှုပျက်စီးမှုမဖြစ်စေရန် မြေအလွန်စိုနေချိန်တွင် မလုပ်ဆောင်ရ။'),

('8d071203-764b-5804-8906-495adbafb9e8', '81dc72b2-49cb-52df-942f-580d51fc6814', 2,
 'Seed Selection and Treatment', 'မျိုးစေ့ရွေးချယ်ခြင်းနှင့်ကုသခြင်း',
 'Select certified seed of a variety suited to your region, check germination, '
     || 'and treat seed with a recommended rhizobium inoculant where available.',
 'သင့်ဒေသအတွက်သင့်တော်သောအသိအမှတ်ပြုမျိုးကိုရွေးချယ်ပြီးအညွှန်းထွက်နှုန်းစစ်ဆေးကာ '
     || 'ရရှိနိုင်ပါကဒေသစိုက်ပျိုးရေးအကြံပြုသောရိုးဇိုးဘက်တီးရီးယားမျိုးကူးတံဆိပ်ဖြင့် '
     || 'မျိုးစေ့ကုသပါ။',
 2,
 'Buy seed from reputable sources; discard shrivelled, broken, or insect-damaged '
     || 'seed; follow local agricultural advice on inoculation and seed treatment.',
 'ယုံကြည်ရသောအရင်းအမြစ်များမှမျိုးစေ့ဝယ်ယူပါ; ခြောက်သွေ့ကျိုးပဲ့ပြီးပိုးမွှားထိခိုက်သော '
     || 'မျိုးစေ့များကိုဖယ်ရှားပါ; မျိုးစေ့ကုသမှုနှင့်ပတ်သက်၍ဒေသစိုက်ပျိုးရေးအကြံပြုချက်ကို '
     || 'လိုက်နာပါ။',
 'Do not use seed of unknown origin; treat seed only with methods recommended '
     || 'by local agricultural experts.',
 'အသိုင်းအဝိုင်းမသိသောအရင်းအမြစ်မျိုးစေ့များကိုမသုံးရ; မျိုးစေ့ကိုဒေသစိုက်ပျိုးရေး '
     || 'ကျွမ်းကျင်သူများအကြံပြုသောနည်းလမ်းဖြင့်သာကုသပါ။'),

('2b4f8e4c-dc13-588e-80e2-96b69d9fa693', '81dc72b2-49cb-52df-942f-580d51fc6814', 3,
 'Sowing', 'စိုက်ပျိုးခြင်း',
 'Sow in rows after reliable monsoon rains begin, using the seed rate and '
     || 'spacing recommended for your area.',
 'ယုံကြည်ရသောမိုးများစတင်ပြီးနောက်စားကြားအတိုင်းစိုက်ပါ; သင့်နေရာအတွက်အကြံပြုထားသော '
     || 'မျိုးသုံးနှုန်းနှင့်အကွာအဝေးကိုအသုံးပြုပါ။',
 2,
 'Sow when soil moisture is sufficient for germination; ensure good seed-to-soil '
     || 'contact; avoid waterlogging in the seed rows; mark rows for later weeding.',
 'မျိုးစေ့အညွှန်းထွက်ရန်မြေတွင်စိုထိုင်းဆလုံလောက်သောအခါစိုက်ပါ; မျိုးစေ့နှင့်မြေထိတွေ့မှု '
     || 'ကောင်းစေပါ; မျိုးစေးကြားများတွင်ရေများမနေစေရ; နောက်ပိုင်းပေါက်ဖယ်ရာအတွက် '
     || 'စားကြားများကိုအမှတ်အသားပြုထားပါ။',
 'Do not sow into standing water; heavy rain right after sowing can wash seed away.',
 'ရေနေသောနေရာတွင်မစိုက်ရ; စိုက်ပြီးချက်ချင်းမိုးသည်များပါကမျိုးစေ့များရေစီးဆင်းသွားနိုင်သည်။'),

('56b55039-1c6f-5d87-a36f-62b7e4fff22a', '81dc72b2-49cb-52df-942f-580d51fc6814', 4,
 'Weeding and Thinning', 'ပေါက်ပင်ဖယ်ရှားခြင်းနှင့်အပင်ပါးခြင်း',
 'Weed early to remove competition, thin crowded seedlings, and earth up '
     || 'slightly to support root development.',
 'ပြိုင်ဖက်ဖယ်ရှားရန်စောစောပေါက်ပင်ဖယ်ရှားပါ၊ သိပ်သည်းလွန်းသောအပင်ငယ်များကိုပါးပါးစေပြီး '
     || 'အမြစ်ဖွံ့ဖြိုးရန်နည်းနည်းတောင်တက်ပေးပါ။',
 30,
 'First weeding about two to three weeks after emergence; hand-weed between '
     || 'rows; remove alternative host weeds that harbor mosaic virus; keep '
     || 'drainage channels open.',
 'အပင်ပေါက်ပြီးနှစ်ပတ်မှသုံးပတ်အတွင်းပထမဆုံးပေါက်ဖယ်ရှားပါ; စားကြားကြားလက်ဖြင့်ဖယ်ရှားပါ; '
     || 'မိုးဆာရောဂါဗိုင်းရပ်စ်ကိုသယ်ဆောင်သောအခြားအမိုးအားပေါက်ပင်များဖယ်ရှားပါ; '
     || 'ရေစွန်းလမ်းကြောင်းများဖွင့်ထားပါ။',
 'Weeding too late reduces yield; avoid damaging roots when soil is very wet.',
 'ပေါက်ဖယ်ရှားရာနောက်ကျပါကအထွက်နည်းစေသည်; မြေအလွန်စိုနေချိန်တွင်အမြစ်မထိခိုက်စေရ။'),

('fb6e42b7-21b3-5703-8731-097b4c516570', '81dc72b2-49cb-52df-942f-580d51fc6814', 5,
 'Flowering and Pod Filling', 'ပွင့်ချိန်နှင့်အစေ့ဖြည့်ချိန်',
 'Moisture stress at flowering causes flower drop and empty pods; monitor for '
     || 'pod borers and mosaic virus during this period.',
 'ပွင့်ချိန်တွင်ရေခန်းခြောက်ပါကပွင့်ကျခြင်းနှင့်အစေ့မပြည့်သောအစေ့ဖြစ်စေသည်; ဤအချိန်တွင် '
     || 'အစေ့ပိုးနှင့်မိုးဆာရောဂါဗိုင်းရပ်စ်အတွက်စောင့်ကြည့်ပါ။',
 40,
 'Irrigate lightly if rains fail during flowering; scout the field weekly for '
     || 'pod damage; remove and destroy mosaic-affected plants early; conserve '
     || 'natural predators and parasitoids.',
 'ပွင့်ချိန်တွင်မိုးမရှိပါကနည်းနည်းရေသွင်းပါ; အစေ့ထိခိုက်မှုအတွက်အပတ်စဉ်စိုက်ခင်းကို '
     || 'လှည့်ကြည့်ပါ; မိုးဆာရောဂါကူးစက်သောအပင်များကိုစောစောဖယ်ရှားဖျက်ဆီးပါ; '
     || 'သဘာဝရန်သူများနှင့်ပိုးပေါက်စဉ်းများကိုထိန်းသိမ်းပါ။',
 'Do not flood the field during flowering; waterlogging causes flower drop and root rot.',
 'ပွင့်ချိန်တွင်စိုက်ခင်းကိုရေလွှမ်းမမိုးရ; ရေလျှံခြင်းကပွင့်ကျစေပြီးအမြစ်ပုပ်ခြင်းဖြစ်စေသည်။'),

('9a7d2800-550e-5a9f-a7ed-e5f942fe6809', '81dc72b2-49cb-52df-942f-580d51fc6814', 6,
 'Harvest and Threshing', 'ရိတ်သိမ်းခြင်းနှင့်ခြောက်ချခြင်း',
 'Harvest when most pods have turned yellow-brown; dry the seed to safe '
     || 'moisture before storage to prevent mould.',
 'အစေ့အများစုအဝါညိုရောင်ပြောင်းသွားသောအခါရိတ်သိမ်းပါ; မှိုပေါက်မှုကာကွယ်ရန်သိုလှောင်မီ '
     || 'မြေတွင်းမီးအခြောက်ခံရာအထိအစေ့ကိုခြောက်သွေ့စေပါ။',
 14,
 'Pull or cut plants when about three-quarters of pods are mature; stack and '
     || 'thresh on a clean mat; winnow to remove debris; store only fully dry '
     || 'seed in moisture-proof containers with labels.',
 'အစေ့လေးပုံသုံးပုံရင့်ကောင်းသောအခါအပင်များကိုဆွဲထုတ် သို့ဖြတ်ယူပါ; သန့်ရှင်းသောဖျာပေါ်တွင် '
     || 'စုဖွဲ့၍ခြောက်ချပါ; အညစ်အကြေးများဖယ်ရှားရန်လှိုင်းတိုက်ပါ; အပြည့်အဝခြောက်သောမျိုးစေ့များကိုသာ '
     || 'ရေမစိုနိုင်သောဘူးများတွင်အမှတ်အသားဖြင့်သိုလှောင်ပါ။',
 'Do not bag seed while still damp; condensation in sacks causes mould and heat damage.',
 'စိုနေသောအခါအိတ်ထဲထည့်မထားရ; အိတ်အတွင်းအစိုဓာတ်စုဝင်ခြင်းကမှိုနှင့်အပူထိခိုက်မှုဖြစ်စေသည်။')
ON CONFLICT (id) DO NOTHING;

-- ── 3. Crop calendar (rainy season) ──────────────────────────────────────────
INSERT INTO crop_calendars (
    id, crop_guide_id, region_id, season, activity_name, activity_name_mm,
    start_month, end_month, description, description_mm
) VALUES
('fa0203ec-b600-5b06-b48a-579de4cc8d0a', '81dc72b2-49cb-52df-942f-580d51fc6814', NULL, 'RAINY',
 'Field preparation', 'စိုက်ခင်းပြင်ဆင်ခြင်း', 4, 5,
 'Plough and level before the monsoon settles in.',
 'မိုးများမဝင်မီလွှဲပြောင်း၍ညီညီစေပါ။'),
('3abf3291-4bff-58a5-a058-33d147472bb4', '81dc72b2-49cb-52df-942f-580d51fc6814', NULL, 'RAINY',
 'Sowing', 'စိုက်ခြင်း', 6, 7,
 'Sow once reliable rains have started.',
 'ယုံကြည်ရသောမိုးစတင်ပြီးမှစိုက်ပါ။'),
('313fcf74-7167-5ef8-a419-b4680477a217', '81dc72b2-49cb-52df-942f-580d51fc6814', NULL, 'RAINY',
 'Weeding and thinning', 'ပေါက်ဖယ်ရှားခြင်းနှင့်အပင်ပါးခြင်း', 7, 8,
 'Two weeding passes keep competition low.',
 'ပေါက်ဖယ်ရှားနှစ်ကြိမ်ကပြိုင်ဖက်ကိုလျှော့ချသည်။'),
('dc6ac43f-a670-5f34-84fa-8a596378014c', '81dc72b2-49cb-52df-942f-580d51fc6814', NULL, 'RAINY',
 'Flowering and pod filling', 'ပွင့်ချိန်နှင့်အစေ့ဖြည့်ချိန်', 9, 10,
 'Protect moisture supply; scout for pod borers.',
 'ရေဖြည့်တင်းမှုကာကွယ်ပါ; အစေ့ပိုးများကိုစောင့်ကြည့်ပါ။'),
('898f8399-6a22-5c48-8a1e-7e320c4af046', '81dc72b2-49cb-52df-942f-580d51fc6814', NULL, 'RAINY',
 'Harvest and drying', 'ရိတ်သိမ်းခြင်းနှင့်အခြောက်ခံခြင်း', 10, 11,
 'Harvest mature pods and dry seed for storage.',
 'ရင့်ကောင်းသောအစေ့များကိုရိတ်ပြီးသိုလှောင်ရန်ခြောက်ပါ။')
ON CONFLICT (id) DO NOTHING;

-- ── 4. Source references ─────────────────────────────────────────────────────
INSERT INTO guide_sources (
    id, crop_guide_id, organization_name, document_title, source_url,
    publication_year, reference_notes, language
) VALUES
('14164d7e-058d-5a82-b5ae-04ccf30a9b98', '81dc72b2-49cb-52df-942f-580d51fc6814',
 'Food and Agriculture Organization of the United Nations (FAO)',
 'FAO Pulses knowledge resources',
 'https://www.fao.org/pulses/en/', 2023,
 'General reference for pulse agronomy principles. Local adaptation required.',
 'ENGLISH'),
('8454cbb2-b31c-5c2e-beea-823d963d84e1', '81dc72b2-49cb-52df-942f-580d51fc6814',
 'International Crops Research Institute for the Semi-Arid Tropics (ICRISAT)',
 'ICRISAT crop knowledge resources',
 'https://www.icrisat.org/', 2024,
 'General reference for black gram cultivation. Local adaptation required.',
 'ENGLISH')
ON CONFLICT (id) DO NOTHING;

-- ── 5. Fertilizer guidance (no invented rates) ───────────────────────────────
INSERT INTO fertilizer_guides (
    id, crop_guide_id, fertilizer_name, fertilizer_name_mm, fertilizer_type,
    growth_stage, growth_stage_mm, application_method, application_method_mm,
    dosage_guidance, dosage_guidance_mm, warning_notes, warning_notes_mm,
    source_reference_id
) VALUES
('a85e8e85-bc5f-5ffc-a019-73e0a34a7ec4', '81dc72b2-49cb-52df-942f-580d51fc6814',
 'Well-rotted compost / farmyard manure', 'အခြောက်ကောင်းသောမြေဩဇာ/ခွဲ့ရာမြေဩဇာ', 'ORGANIC',
 'Land preparation', 'မြေပြင်ဆင်ခြင်း',
 'Incorporate into the soil before sowing.',
 'မျိုးစေ့မစိုက်မီမြေထဲရောမွှေထည့်ပါ။',
 'Apply based on organic matter level of your soil; when in doubt, seek soil '
     || 'test advice from local agricultural officers.',
 'သင့်မြေဆီလွှာအညွှန်းအဆင့်အပေါ်မူတည်၍ထည့်ပါ; မသေချာပါကဒေသစိုက်ပျိုးရေးအရာရှိထံမှ '
     || 'မြေဆီလွှာစစ်ဆေးရန်တောင်းဆိုပါ။',
 'Do not use fresh, uncomposted manure directly on plants; it can burn roots '
     || 'and introduce weed seeds.',
 'အသုံးမဝင်သေးသောမြေဩဇာကိုတိုက်ရိုက်အပင်ပေါ်မထည့်ရ; အမြစ်ကိုလောင်စေပြီးပေါက်ပင် '
     || 'မျိုးစေ့များသယ်ဆောင်လာနိုင်သည်။',
 '14164d7e-058d-5a82-b5ae-04ccf30a9b98'),

('6e5538da-c08d-52dd-8878-2a7f446c09ea', '81dc72b2-49cb-52df-942f-580d51fc6814',
 'Nitrogen fertilizer (urea or approved equivalent)', 'နိုက်တင်းမြေဩဇာ (ယူရီးယား သို့အတည်ပြုတူညီမျှမှု)', 'NITROGEN',
 'Early vegetative growth and flowering', 'အစောပိုင်းအပင်ကြီးထွားမှုနှင့်ပွင့်ချိန်',
 'Split applications along the rows as locally recommended; healthy nodules '
     || 'already fix part of the nitrogen needs.',
 'ဒေသအလိုက်အကြံပြုသလိုစားကြားများအတိုင်းခွဲထည့်ပါ; ကျန်းမာသောအညိုဖုများကနိုက်တင်းလိုအပ်ချက် '
     || 'အချို့ကိုသဘာဝအလိုက်ဖြည့်ဆည်းပေးသည်။',
 'Rates depend on soil fertility and variety. Use soil test results and '
     || 'Department of Agriculture recommendations for your township - do not '
     || 'copy rates from other farms.',
 'ပမာဏသည်မြေဆီကြွယ်ဝမှုနှင့်မျိုးအပေါ်မူတည်သည်။ သင့်မြို့နယ်အတွက်မြေဆီလွှာစစ်ဆေးချက်နှင့် '
     || 'စိုက်ပျိုးရေးဦးစီးဌာနအကြံပြုချက်များကိုအသုံးပြုပါ - အခြားခြံများမှပမာဏမကူးရ။',
 'Overdressing nitrogen delays maturity and increases pod borer damage; split '
     || 'applications reduce loss.',
 'နိုက်တင်းအလွန်အကျွံကအသက်ရှာရင့်မှုနောက်ကျစေပြီးအစေ့ပိုးထိခိုက်မှုတိုးစေသည်; '
     || 'ခွဲထည့်ခြင်းကဆုံးရှုံးမှုလျှော့ချသည်။',
 '14164d7e-058d-5a82-b5ae-04ccf30a9b98'),

('e928de2e-134c-5bdd-8ce8-bd42088e8274', '81dc72b2-49cb-52df-942f-580d51fc6814',
 'Phosphorus fertilizer (as per soil test)', 'ဖော့စဖိုရပ်မြေဩဇာ (မြေဆီလွှာစစ်ဆေးချက်အတိုင်း)', 'PHOSPHORUS',
 'Basal application at sowing', 'စိုက်ချိန်အခြေခံထည့်သွင်းခြင်း',
 'Apply with the basal fertilizer placement during sowing.',
 'စိုက်ချိန်တွင်အခြေခံမြေဩဇာနှင့်အတူထည့်သွင်းပါ။',
 'Phosphorus supports root growth and nodule development; apply only when soil '
     || 'test indicates a need.',
 'ဖော့စဖိုရပ်သည်အမြစ်ကြီးထွားမှုနှင့်အညိုဖုဖွံ့ဖြိုးမှုကိုကူညီသည်; မြေဆီလွှာစစ်ဆေးချက်က '
     || 'လိုအပ်ချက်ပြပါမှသာထည့်သွင်းပါ။',
 'Keep fertilizer in contact with moist soil, not dry surface, to avoid volatilization loss.',
 'မြေဩဇာဆုံးရှုံးမှုမဖြစ်စေရန်ခြောက်သွေ့သောမြေပေါ်မဟုတ်ဘဲစိုထိုင်းသောမြေနှင့်ထိတွေ့စေပါ။',
 NULL)
ON CONFLICT (id) DO NOTHING;

-- ── 6. Pest & disease guidance (IPM-first, no invented dosages) ─────────────
INSERT INTO pest_disease_guides (
    id, crop_guide_id, name, name_mm, type, symptoms, symptoms_mm,
    prevention_methods, prevention_methods_mm, treatment_methods, treatment_methods_mm,
    severity_level, pesticide_guidance, pesticide_guidance_mm, source_reference_id
) VALUES
('61d6bf58-3d12-5126-a0cf-b237eea53cf7', '81dc72b2-49cb-52df-942f-580d51fc6814',
 'Pod borer', 'အစေ့ပိုး', 'PEST',
 'Holes in pods; webbing with frass inside pods; flat, damaged seeds at harvest.',
 'အစေ့တွင်အပေါက်များ; အစေ့အတွင်းကြိုးနှင့်အညစ်အကြေး; ရိတ်ချိန်တွင်ပြားချပ်ပြီးထိခိုက်သောအစေ့များ။',
 'Scout weekly from flowering; remove and destroy affected pods; conserve '
     || 'spiders, parasitic wasps, and birds; avoid late unnecessary nitrogen.',
 'ပွင့်ချိန်မှစ၍အပတ်စဉ်စောင့်ကြည့်ပါ; ထိခိုက်သောအစေ့များဖယ်ရှားဖျက်ဆီးပါ; '
     || 'spider၊ပိုးပေါက်စဉ်းနှင့်ငှက်များကိုထိန်းသိမ်းပါ; နောက်ကျလွန်းသောမလိုအပ်သောနိုက်တင်းမထည့်ရ။',
 'Hand-pick infested pods early; light traps can reduce adult moths in some areas; '
     || 'practice crop rotation where possible.',
 'ထိခိုက်သောအစေ့များကိုစောစောလက်ဖြင့်ဖယ်ရှားပါ; အချို့ဒေသများတွင်အလင်းကောက်ခံမီးများက '
     || 'လိပ်ကောင်လိပ်ကောင်များကိုလျှော့ချနိုင်သည်; ဖြစ်နိုင်ပါကသီးနှံလှည့်ပါ။',
 'MEDIUM',
 'If insecticide use is unavoidable, select a product registered for pulses, '
     || 'follow the label rate and timing exactly, observe the pre-harvest '
     || 'interval, and consult local agricultural officers first.',
 'ပိုးသတ်ဆေးအသုံးပြုရန်မဖြစ်မနေလိုအပ်ပါကပဲအမျိုးအစားအတွက်မှတ်ပုံတင်ထားသောထုတ်ကုန်ကိုရွေးပါ; '
     || 'တံဆိပ်ညွှန်းပမာဏနှင့်အချိန်ကိုတိတိကျကျလိုက်နာပါ; ရိတ်သိမ်းမီစောင့်ဆိုင်းချိန်ကို '
     || 'လေးစားပါ; ပထမဆုံးဒေသစိုက်ပျိုးရေးအရာရှိနှင့်တိုင်ပင်ပါ။',
 '8454cbb2-b31c-5c2e-beea-823d963d84e1'),

('2867828a-89e4-5e6b-ab39-354f192e1949', '81dc72b2-49cb-52df-942f-580d51fc6814',
 'Mungbean yellow mosaic virus', 'မတ်ပဲအဝါရောင်ချေးငွေ့ရောဂါ', 'DISEASE',
 'Yellow mosaic patches on leaves; stunted plants; severe infection causes '
     || 'flower drop and poor pod set.',
 'အရွက်ပေါ်အဝါရောင်ချေးငွေ့အကွက်များ; အပင်ငယ်ကျန်းမာရေးကောင်းမွန်မှုနည်းခြင်း; '
     || 'ပြင်းထန်သောကူးစက်မှုကပွင့်ကျစေပြီးအစေ့အထွက်နည်းစေသည်။',
 'Control whitefly vectors with clean-field hygiene and timely weed removal; '
     || 'use resistant varieties where available; remove infected plants early; '
     || 'avoid sowing next to old infected crops.',
 'သန့်ရှင်းသောစိုက်ခင်းသန့်ရှင်းရေးနှင့်အချိန်မီပေါက်ဖယ်ရှားခြင်းဖြင့်ဖြူဖြူပျောက်ပိုးများကိုထိန်းချုပ်ပါ; '
     || 'ခံနိုင်ရည်ရှိသောမျိုးများရှိပါကအသုံးပြုပါ; ကူးစက်သောအပင်များကိုစောစောဖယ်ရှားပါ; '
     || 'အဟောင်းကူးစက်သီးနှံများနားချဉ်းကပ်၍မစိုက်ရ။',
 'Remove and burn infected plants where local rules permit; control weeds that '
     || 'shelter whiteflies; keep field margins clean.',
 'ဒေသစည်းမျဉ်းခွင့်ပြုပါကကူးစက်သောအပင်များကိုဖယ်ရှားမီးရှိုးပါ; ဖြူဖြူပျောက်ပိုးနေထိုင်ရာ '
     || 'ပေါက်ပင်များကိုထိန်းချုပ်ပါ; စိုက်ခင်းဘေးဝိုင်းကိုသန့်ရှင်းထားပါ။',
 'HIGH',
 'There is no chemical cure for the virus itself; control depends on managing '
     || 'the whitefly vector and using clean seed. Follow local agricultural '
     || 'guidance if an outbreak occurs.',
 'ဗိုင်းရပ်စ်အတွက်ဓာတုကုသနည်းမရှိပါ; ထိန်းချုပ်မှုသည်ဖြူဖြူပျောက်ပိုးကိုစီမံခြင်းနှင့် '
     || 'သန့်ရှင်းသောမျိုးစေ့အသုံးပြုခြင်းအပေါ်မူတည်သည်။ ရောဂါဖြစ်ပွားပါကဒေသစိုက်ပျိုးရေး '
     || 'လမ်းညွှန်ချက်ကိုလိုက်နာပါ။',
 '8454cbb2-b31c-5c2e-beea-823d963d84e1'),

('81e9718c-695c-5174-95c3-5c27c4ee208f', '81dc72b2-49cb-52df-942f-580d51fc6814',
 'Root rot and wilt', 'အမြစ်ပုပ်ခြင်းနှင့်ခြောက်ခြင်း', 'DISEASE',
 'Yellowing and wilting of lower leaves; brown discoloration at the soil line; '
     || 'plants die in patches, worst in waterlogged soil.',
 'အောက်ခြေအရွက်များအဝါကာခြောက်သွေ့ခြင်း; မြေဆီအဆင့်တွင်အညိုရောင်ပြောင်းခြင်း; '
     || 'အပင်များအစုလိုက်သေဆုံးခြင်း၊ ရေလျှံသောမြေတွင်အဆိုးဆုံး။',
 'Improve drainage; avoid over-irrigation; use clean seed and raised beds where '
     || 'possible; rotate with non-host crops; remove infected debris after harvest.',
 'ရေစွန်းလမ်းကြောင်းတိုးတက်စေပါ; ရေလွန်းမသွင်းရ; ဖြစ်နိုင်ပါကသန့်ရှင်းသောမျိုးစေ့နှင့် '
     || 'မြေတောင်ကုန်းများအသုံးပြုပါ; အမိုးမဟုတ်သီးနှံများနှင့်လှည့်ပါ; ရိတ်ပြီးနောက်ကူးစက်ကြွင်းကျန်များဖယ်ရှားပါ။',
 'Pull out and destroy diseased plants; let the field dry between rains where '
     || 'possible; avoid damaging roots during weeding.',
 'ရောဂါရသောအပင်များကိုဆွဲထုတ်ဖျက်ဆီးပါ; ဖြစ်နိုင်ပါကမိုးကြားတွင်စိုက်ခင်းကိုခြောက်စေပါ; '
     || 'ပေါက်ဖယ်ရှားစဉ်အမြစ်မထိခိုက်စေရ။',
 'MEDIUM',
 'Fungicide seed treatment may be recommended by local agricultural officers '
     || 'for known soil-borne problems; follow their advice and the product '
     || 'label exactly - do not self-prescribe rates.',
 'ဒေသစိုက်ပျိုးရေးအရာရှိများကမြေတွင်းရောဂါအတွက်မှိုသတ်ဆေးမျိုးစေ့ကုသမှုကိုအကြံပြုနိုင်သည်; '
     || 'သူတို့အကြံနှင့်ထုတ်ကုန်တံဆိပ်ကိုတိတိကျကျလိုက်နာပါ - ကိုယ်တိုင်ပမာဏမသတ်မှတ်ရ။',
 '14164d7e-058d-5a82-b5ae-04ccf30a9b98')
ON CONFLICT (id) DO NOTHING;
