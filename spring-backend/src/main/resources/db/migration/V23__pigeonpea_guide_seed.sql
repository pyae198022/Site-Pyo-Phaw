-- V23 — cultivation guide: Pigeon pea (Pesingon) ကြာတော်ပဲ, Rainy season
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
--               name      = "sait-pyo-phaw:<entity>:pigeonpea-rainy...")
-- Idempotency: ON CONFLICT (id) DO NOTHING. Existing rows are never updated.

-- ── 1. Guide (crop = Pesingon(Pigeon pea) from V13) ──────────────────────────
INSERT INTO crop_guides (
    id, crop_id, title, title_mm, description, description_mm,
    season, region_id, language, difficulty_level, status,
    reviewed_by, published_at, last_reviewed_at
) VALUES (
    'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c',
    '0c29aa00-6b87-51b7-9788-05f82c7db834',
    'Pigeon Pea (Pesingon) Cultivation Guide (Rainy Season)',
    'ကြာတော်ပဲ (ပေဆင်ဂုံပဲ) စိုက်ပျိုးနည်းလမ်းညွှန် (မိုးရာသီ)',
    'A step-by-step rainy-season cultivation guide for pigeon pea in Myanmar, '
        || 'covering land preparation through post-harvest handling. '
        || 'This is placeholder educational content pending review by a qualified '
        || 'agricultural expert; adapt all guidance to local soil, weather, and '
        || 'official Department of Agriculture recommendations.',
    'မြန်မာ့ကြာတော်ပဲကို မိုးရာသီတွင် စိုက်ပျိုးရာတွင် လိုအပ်သော အဆင့်ဆင့်သော '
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
('a4591ef3-5f0d-552f-80c1-5fdeeaf29a2d', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c', 1,
 'Land Preparation', 'မြေပြင်ပြင်ဆင်ခြင်း',
 'Plough and harrow to a fine seedbed; pigeon pea establishes best in loose, '
     || 'well-drained soil.',
 'အသေးစိတ်မြေဖြစ်အောင်လွှဲပြောင်းဖြိုခွဲပါ; ကြာတော်ပဲသည်ပြောင်းလွယ်ပြီးရေကြောက်ကောင်းသော '
     || 'မြေတွင်အကောင်းဆုံးကြီးထွားသည်။',
 10,
 'Incorporate residues; control perennial weeds; apply basal manure if '
     || 'available; ensure drainage channels are clear before the monsoon.',
 'ကြွင်းကျန်များမြှုပ်နှံပါ; အမြစ်တောက်ပေါက်ပင်များထိန်းချုပ်ပါ; ရှိပါကအခြေခံမြေဩဇာထည့်ပါ; '
     || 'မိုးများမီရေစွန်းလမ်းကြောင်းများသန့်ရှင်းကြောင်းသေချာပါ။',
 'Pigeon pea dislikes waterlogged soil; raise beds in heavy clay areas.',
 'ကြာတော်ပဲသည်ရေလျှံသောမြေကိုမကြိုက်; နှစ်ချို့မြေတွင်မြေတောင်ကုန်းများတိုးမြှင့်ပါ။'),

('469ff722-8d1e-5653-81b2-2815194ecc6b', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c', 2,
 'Seed Selection and Treatment', 'မျိုးစေ့ရွေးချယ်ခြင်းနှင့်ကုသခြင်း',
 'Select certified seed of a variety suited to your region; treat with a '
     || 'recommended rhizobium inoculant where available for better nodulation.',
 'သင့်ဒေသအတွက်သင့်တော်သောအသိအမှတ်ပြုမျိုးကိုရွေးချယ်ပါ; ပိုကောင်းသောအညိုဖုဖွံ့ဖြိုးရန် '
     || 'ရရှိနိုင်ပါကဒေသစိုက်ပျိုးရေးအကြံပြုသောရိုးဇိုးဘက်တီးရီးယားမျိုးကူးတံဆိပ်ဖြင့်ကုသပါ။',
 2,
 'Buy seed from reputable sources; discard shrivelled or damaged seed; follow '
     || 'local agricultural advice on inoculation.',
 'ယုံကြည်ရသောအရင်းအမြစ်များမှမျိုးစေ့ဝယ်ယူပါ; ခြောက်သွေ့ထိခိုက်သောမျိုးစေ့များဖယ်ရှားပါ; '
     || 'မျိုးကူးခြင်းနှင့်ပတ်သက်၍ဒေသစိုက်ပျိုးရေးအကြံပြုချက်ကိုလိုက်နာပါ။',
 'Do not use seed of unknown origin; treat seed only with methods recommended '
     || 'by local agricultural experts.',
 'အသိုင်းအဝိုင်းမသိသောအရင်းအမြစ်မျိုးစေ့များကိုမသုံးရ; မျိုးစေ့ကိုဒေသစိုက်ပျိုးရေး '
     || 'ကျွမ်းကျင်သူများအကြံပြုသောနည်းလမ်းဖြင့်သာကုသပါ။'),

('84a3b0d6-78b2-5757-a065-56ec435d9503', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c', 3,
 'Sowing', 'စိုက်ပျိုးခြင်း',
 'Sow at the onset of steady monsoon rains in rows at the spacing '
     || 'recommended for your variety.',
 'မိုးတည်တည်ငြိမ်ငြိမ်ရွာစတင်သောအခါသင့်မျိုးအတွက်အကြံပြုထားသောအကွာအဝေးဖြင့် '
     || 'စားကြားအတိုင်းစိုက်ပါ။',
 2,
 'Sow when soil is moist from reliable rains; ensure good seed-to-soil '
     || 'contact; avoid sowing into waterlogged furrows; mark rows for weeding.',
 'ယုံကြည်ရသောမိုးကြောင့်မြေစိုသောအခါစိုက်ပါ; မျိုးစေ့-မြေထိတွေ့မှုကောင်းစေပါ; '
     || 'ရေများနေသောစွန်းအတွင်းမစိုက်ရ; ပေါက်ဖယ်ရန်စားကြားများအမှတ်အသားပြုပါ။',
 'Very early sowing before steady rains risks drought stress at flowering.',
 'မိုးတည်မီအလွန်စောစောစိုက်ပါကပွင့်ချိန်တွင်ရေခန်းခြောက်မှုအန္တရာယ်ရှိသည်။'),

('a127ab3a-d48f-5a33-a044-2657f5a3635e', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c', 4,
 'Weeding and Earthing Up', 'ပေါက်ဖယ်ရှားခြင်းနှင့်တောင်တက်ခြင်း',
 'Weed twice in the first two months and earth up around stems for root '
     || 'anchorage against wind lodging.',
 'ပထမနှစ်လအတွင်းနှစ်ကြိမ်ပေါက်ဖယ်ရှားပြီးလေတိုက်၍လဲမကျစေရန်အညှာပတ်ပတ်လည် '
     || 'မြေတောင်တက်ပေးပါ။',
 45,
 'First weeding three to four weeks after emergence; second weeding before '
     || 'the plants branch heavily; hand-weed close to stems to avoid root '
     || 'damage; keep drainage open.',
 'အပင်ပေါက်ပြီးသုံးမှလေးပတ်အကြာတွင်ပထမဆုံးပေါက်ဖယ်ရှားပါ; အပင်များချိုးညှာများများမထွက်မီဒုတိယ '
     || 'ပေါက်ဖယ်ရှားပါ; အမြစ်ထိခိုက်ရှောင်ရန်အညှာနားချဉ်းကပ်လက်ဖြင့်ဖယ်ရှားပါ; ရေစွန်းလမ်းဖွင့်ထားပါ။',
 'Late weeding damages the shallow root system; keep the first pass timely.',
 'နောက်ကျသောပေါက်ဖယ်ရှားမှုကအမြစ်စနစ်ပျက်စီးစေသည်; ပထမဆုံးဖယ်ရှားမှုကိုအချိနီမီစေပါ။'),

('d12a0425-30d4-5107-911b-2d5b79bf0162', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c', 5,
 'Flowering and Pod Development', 'ပွင့်ချိန်နှင့်အစေ့ဖွံ့ဖြိုးခြင်ı',
 'Flowering is long and staggered; moisture at flowering and early pod set '
     || 'decides the final yield.',
 'ပွင့်ခြင်းကရှည်ကြာပြီးအဆင့်ဆင့်ဖြစ်သည်; ပွင့်ချိန်နှင့်အစေ့စတင်ဖွံ့ဖြိုးချိန်တွင်ရေက '
     || 'နောက်ဆုံးအထွက်ကိုဆုံးဖြတ်သည်။',
 60,
 'Irrigate lightly if dry spells hit during flowering; scout weekly for pod '
     || 'borers; remove and destroy sterilization-affected plants promptly; '
     || 'conserve natural predators.',
 'ပွင့်ချိန်တွင်ရေခန်းခြောက်ပါကနည်းနည်းရေသွင်းပါ; အစေ့ပိုးအတွက်အပတ်စဉ်စောင့်ကြည့်ပါ; '
     || 'အသက်မထွက်သောရောဂါကူးစက်သောအပင်များကိုချက်ချင်းဖယ်ရှားဖျက်ဆီးပါ; '
     || 'သဘာဝရန်သူများကိုထိန်းသိမ်းပါ။',
 'Pigeon pea is pollinator-friendly; avoid unnecessary insecticide sprays '
     || 'during full bloom.',
 'ကြာတော်ပဲသည်ပေါက်ချိုးများအတွက်အကျိုးပြုသည်; အပွင့်အပြည့်အဝချိန်တွင်မလိုအပ်သောပိုးသတ်ဆေးမဖြန်းရ။'),

('20f51f01-650d-533f-b30c-2fb44176e37c', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c', 6,
 'Harvest and Threshing', 'ရိတ်သိမ်းခြင်းနှင့်ခြောက်ချခြင်း',
 'Harvest in batches as pods mature from the bottom of the plant upward; '
     || 'dry and thresh to clean, dry seed.',
 'အပင်အောက်ခြေမှအစွန်းအထိအစေ့ရင့်ကောင်းသည်နှင့်အတူအစုလိုက်ရိတ်သိမ်းပါ; '
     || 'ခြောက်သွေ့ပြီးသန့်ရှင်းသောအခြောက်မျိုးစေ့ထိခြောက်ချပါ။',
 30,
 'Pick pods repeatedly over several weeks as they turn brown; stack and '
     || 'thresh on a clean mat; winnow thoroughly; store only fully dry seed '
     || 'in moisture-proof containers.',
 'အစေ့များအညိုရောင်ပြောင်းသည်နှင့်အတူအပတ်အများအပြားကြားအကြိမ်ကြိမ်ဖယ်ရှားပါ; '
     || 'သန့်ရှင်းသောဖျာပေါ်တွင်စုဖွဲ့ခြောက်ချပါ; အပြည့်အဝလှိုင်းတိုက်ပါ; အပြည့်အဝခြောက်သောမျိုးစေ့များကိုသာ '
     || 'ရေမစိုနိုင်သောဘူးများတွင်သိုလှောင်ပါ။',
 'Repeated picking is essential - pods shatter if left too long on the plant.',
 'အကြိမ်ကြိမ်ဖယ်ရှားရန်အရေးကြီးသည် - အပင်ပေါ်အလွန်ကြာကျန်ပါကအစေ့များကွဲထွက်သွားသည်။')
ON CONFLICT (id) DO NOTHING;

-- ── 3. Crop calendar (rainy season) ──────────────────────────────────────────
INSERT INTO crop_calendars (
    id, crop_guide_id, region_id, season, activity_name, activity_name_mm,
    start_month, end_month, description, description_mm
) VALUES
('0e59f99e-753f-5f07-b6ed-8a28d9332b9c', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c', NULL, 'RAINY',
 'Field preparation', 'စိုက်ခင်းပြင်ဆင်ခြင်း', 4, 5,
 'Plough and prepare beds before the monsoon.',
 'မိုးများမဝင်မီလွှဲပြောင်း၍မြေတောင်ကုန်းများပြင်ဆင်ပါ။'),
('8fe5a541-7aaf-5c82-90ff-c4d493ae8b96', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c', NULL, 'RAINY',
 'Sowing', 'စိုက်ခြင်း', 6, 7,
 'Sow at the onset of steady rains.',
 'မိုးတည်တည်ငြိမ်ငြိမ်စတင်သောအခါစိုက်ပါ။'),
('65d1038c-a7b6-5bc5-8d92-482f03663230', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c', NULL, 'RAINY',
 'Weeding and earthing up', 'ပေါက်ဖယ်ရှားခြင်းနှင့်တောင်တက်ခြင်း', 7, 9,
 'Two weeding passes support root anchorage.',
 'ပေါက်ဖယ်ရှားနှစ်ကြိမ်ကအမြစ်တည်မြဲမှုကိုအားပေးသည်။'),
('19d934ca-840f-5e25-a7cb-9af2dad0837c', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c', NULL, 'RAINY',
 'Flowering and pod development', 'ပွင့်ချိန်နှင့်အစေ့ဖွံ့ဖြိုးခြင်း', 9, 11,
 'Protect moisture; scout for pod borers weekly.',
 'စိုထိုင်းဆကာကွယ်ပါ; အစေ့ပိုးများကိုအပတ်စဉ်စောင့်ကြည့်ပါ။'),
('1474ab1d-094c-5b1c-9af6-2bcb2b6ca42f', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c', NULL, 'RAINY',
 'Harvest and threshing', 'ရိတ်သိမ်းခြင်းနှင့်ခြောက်ချခြင်း', 12, 1,
 'Pick pods in batches as they mature.',
 'အစေ့ရင့်ကောင်းသည်နှင့်အတူအစုလိုက်ဖယ်ရှားပါ။')
ON CONFLICT (id) DO NOTHING;

-- ── 4. Source references ─────────────────────────────────────────────────────
INSERT INTO guide_sources (
    id, crop_guide_id, organization_name, document_title, source_url,
    publication_year, reference_notes, language
) VALUES
('b8009410-c7a4-5884-bd1b-9a1214a9f418', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c',
 'Food and Agriculture Organization of the United Nations (FAO)',
 'FAO Pulses knowledge resources',
 'https://www.fao.org/pulses/en/', 2023,
 'General reference for pulse agronomy principles. Local adaptation required.',
 'ENGLISH'),
('113e90ef-5cc0-5a91-9358-0e51974c7437', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c',
 'International Crops Research Institute for the Semi-Arid Tropics (ICRISAT)',
 'ICRISAT pigeon pea knowledge resources',
 'https://www.icrisat.org/', 2024,
 'General reference for pigeon pea cultivation. Local adaptation required.',
 'ENGLISH')
ON CONFLICT (id) DO NOTHING;

-- ── 5. Fertilizer guidance (no invented rates) ───────────────────────────────
INSERT INTO fertilizer_guides (
    id, crop_guide_id, fertilizer_name, fertilizer_name_mm, fertilizer_type,
    growth_stage, growth_stage_mm, application_method, application_method_mm,
    dosage_guidance, dosage_guidance_mm, warning_notes, warning_notes_mm,
    source_reference_id
) VALUES
('05ae3383-f2aa-582a-8c97-59a81987396d', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c',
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
 'b8009410-c7a4-5884-bd1b-9a1214a9f418'),

('2dc97e3b-3c08-5cc4-a6f8-f9af3c0910c6', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c',
 'Nitrogen fertilizer (urea or approved equivalent)', 'နိုက်တင်းမြေဩဇာ (ယူရီးယား သို့အတည်ပြုတူညီမျှမှု)', 'NITROGEN',
 'Early vegetative growth', 'အစောပိုင်းအပင်ကြီးထွားမှု',
 'Apply during early vegetative growth as locally recommended.',
 'အစောပိုင်းအပင်ကြီးထွားမှုအဆင့်တွင်ဒေသအလိုက်အကြံပြုသလိုထည့်သွင်းပါ။',
 'Small split applications early only; healthy nodules fix most of the '
     || 'nitrogen the crop needs.',
 'အစောပိုင်းတွင်အနည်းငယ်သာခွဲထည့်ပါ; ကျန်းမာသောအညိုဖုများကသီးနှံလိုအပ်သောနိုက်တင်းအများစုကို '
     || 'သဘာဝအလိုက်ဖြည့်ဆည်းပေးသည်။',
 'Excessive nitrogen encourages vegetative growth at the cost of pod set and '
     || 'encourages borers; rely on soil test advice for rates.',
 'လွန်ကဲသောနိုက်တင်းကအစေ့ထွက်ကိုဆုံးရှုံးစေပြီးအရွက်ဖူးကြွယ်ဝစေကာပိုးများကိုတိုးစေသည်; '
     || 'ပမာဏအတွက်မြေဆီလွှာစစ်ဆေးချက်ကိုအားကိုးပါ။',
 'b8009410-c7a4-5884-bd1b-9a1214a9f418'),

('279921f4-58b8-55e9-859a-19fb7d12bf9f', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c',
 'Phosphorus fertilizer (as per soil test)', 'ဖော့စဖိုရပ်မြေဩဇာ (မြေဆီလွှာစစ်ဆေးချက်အတိုင်း)', 'PHOSPHORUS',
 'Basal application at sowing', 'စိုက်ချိန်အခြေခံထည့်သွင်းခြင်း',
 'Apply with the basal fertilizer placement during sowing.',
 'စိုက်ချိန်တွင်အခြေခံမြေဩဇာနှင့်အတူထည့်သွင်းပါ။',
 'Phosphorus supports root growth and nodule development; apply only when soil '
     || 'test indicates a need.',
 'ဖော့စဖိုရပ်သည်အမြစ်ကြီးထွားမှုနှင့်အညိုဖုဖွံ့ဖြိုးမှုကိုကူညီသည်; မြေဆီလွှာစစ်ဆေးချက်က '
     || 'လိုအပ်ချက်ပြပါမှသာထည့်သွင်းပါ။',
 'Keep fertilizer in contact with moist soil, not dry surface.',
 'မြေဩဇာကိုခြောက်သွေ့သောမြေပေါ်မဟုတ်ဘဲစိုထိုင်းသောမြေနှင့်ထိတွေ့စေပါ။',
 NULL)
ON CONFLICT (id) DO NOTHING;

-- ── 6. Pest & disease guidance (IPM-first, no invented dosages) ─────────────
INSERT INTO pest_disease_guides (
    id, crop_guide_id, name, name_mm, type, symptoms, symptoms_mm,
    prevention_methods, prevention_methods_mm, treatment_methods, treatment_methods_mm,
    severity_level, pesticide_guidance, pesticide_guidance_mm, source_reference_id
) VALUES
('a9fb04a9-1502-5ee2-abff-f8b4975c032f', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c',
 'Pod borer', 'အစေ့ပိုး', 'PEST',
 'Holes in pods; webbing with frass inside pods; flat, damaged seeds at harvest.',
 'အစေ့တွင်အပေါက်များ; အစေ့အတွင်းကြိုးနှင့်အညစ်အကြေး; ရိတ်ချိန်တွင်ပြားချပ်ပြီးထိခိုက်သောအစေ့များ။',
 'Scout weekly from flowering; remove and destroy affected pods; conserve '
     || 'spiders, parasitic wasps, and birds; avoid late unnecessary nitrogen; '
     || 'practice crop rotation where possible.',
 'ပွင့်ချိန်မှစ၍အပတ်စဉ်စောင့်ကြည့်ပါ; ထိခိုက်သောအစေ့များဖယ်ရှားဖျက်ဆီးပါ; '
     || 'spider၊ပိုးပေါက်စဉ်းနှင့်ငှက်များကိုထိန်းသိမ်းပါ; နောက်ကျလွန်းသောမလိုအပ်သောနိုက်တင်းမထည့်ရ; '
     || 'ဖြစ်နိုင်ပါကသီးနှံလှည့်ပါ။',
 'Hand-pick infested pods early; light traps can reduce adult moths; avoid '
     || 'spreading infestation by harvesting clean fields first.',
 'ထိခိုက်သောအစေ့များကိုစောစောလက်ဖြင့်ဖယ်ရှားပါ; အလင်းကောက်ခံမီးများကလိပ်ကောင်များကိုလျှော့ချနိုင်သည်; '
     || 'သန့်ရှင်းသောစိုက်ခင်းများကိုဦးစွာရိတ်၍ကူးစက်မှုမဖြန့်ရ။',
 'MEDIUM',
 'If insecticide use is unavoidable, select a product registered for pulses, '
     || 'follow the label rate and timing exactly, observe the pre-harvest '
     || 'interval, and consult local agricultural officers first.',
 'ပိုးသတ်ဆေးအသုံးပြုရန်မဖြစ်မနေလိုအပ်ပါကပဲအမျိုးအစားအတွက်မှတ်ပုံတင်ထားသောထုတ်ကုန်ကိုရွေးပါ; '
     || 'တံဆိပ်ညွှန်းပမာဏနှင့်အချိန်ကိုတိတိကျကျလိုက်နာပါ; ရိတ်သိမ်းမီစောင့်ဆိုင်းချိန်ကို '
     || 'လေးစားပါ; ပထမဆုံးဒေသစိုက်ပျိုးရေးအရာရှိနှင့်တိုင်ပင်ပါ။',
 '113e90ef-5cc0-5a91-9358-0e51974c7437'),

('14039beb-7b6b-5219-bd9f-fc632686187b', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c',
 'Sterility mosaic disease', 'အသက်မထွက်ရောဂါ', 'DISEASE',
 'Stunted, bushy plants with mosaic mottling; massive flower and pod drop; '
     || 'plants may recover later but yield is lost.',
 'အပင်ငယ်ပြီးချုံချိုက်သောအပင်များချေးငွေ့အစက်အပြင်းများနှင့်; ပွင့်နှင့်အစေ့အလွန်ကျခြင်း; '
     || 'အပင်များနောက်ပိုင်းပြန်ကောင်းနိုင်သော်လည်းအထွက်ဆုံးရှုံးသည်။',
 'Control the eriophyid mite vector with clean planting material and weed '
     || 'management; remove and destroy infected plants early; avoid planting '
     || 'next to old infected fields; use resistant varieties where available.',
 'မျိုးစေ့သန့်ရှင်းရေးနှင့်ပေါက်ပင်စီမံခြင်းဖြင့်အမွှေးအမျှင်ပိုးကိုထိန်းချုပ်ပါ; '
     || 'ကူးစက်သောအပင်များကိုစောစောဖယ်ရှားဖျက်ဆီးပါ; အဟောင်းကူးစက်ခဲ့သောခြံနားချဉ်းကပ်၍မစိုက်ရ; '
     || 'ခံနိုင်ရည်ရှိသောမျိုးများရှိပါကအသုံးပြုပါ။',
 'Remove and burn infected plants where local rules permit; keep field margins '
     || 'free of weeds that host the mite; clean tools between fields.',
 'ဒေသစည်းမျဉ်းခွင့်ပြုပါကကူးစက်သောအပင်များကိုဖယ်ရှားမီးရှိုးပါ; ပိုးနေထိုင်ရာပေါက်ပင်များမရှိစေရ; '
     || 'စိုက်ခင်းများကြားတွင်ကိရိယာများသန့်ရှင်းပါ။',
 'HIGH',
 'There is no chemical cure for the virus itself; control depends on managing '
     || 'the mite vector and using clean seed. Follow local agricultural '
     || 'guidance if an outbreak occurs.',
 'ဗိုင်းရပ်စ်အတွက်ဓာတုကုသနည်းမရှိပါ; ထိန်းချုပ်မှုသည်ပိုးကိုစီမံခြင်းနှင့်သန့်ရှင်းသောမျိုးစေ့ '
     || 'အသုံးပြုခြင်းအပေါ်မူတည်သည်။ ရောဂါဖြစ်ပွားပါကဒေသစိုက်ပျိုးရေးလမ်းညွှန်ချက်ကိုလိုက်နာပါ။',
 '113e90ef-5cc0-5a91-9358-0e51974c7437'),

('1e12a259-e5b5-5558-b28a-42988d6fca3f', 'a00dd6d7-4be0-5bb8-a9e5-5b451cd8986c',
 'Fusarium wilt and root rot', 'ဖယ်စာရီယမ်ခြောက်ရောဂါနှင့်အမြစ်ပုပ်ရောဂါ', 'DISEASE',
 'Yellowing and wilting of one side or whole plant; brown vascular '
     || 'discoloration inside the stem; plants die in patches.',
 'တစ်ဖက် သို့အပင်တစ်ပင်လုံးအဝါကာခြောက်သွေ့ခြင်း; အညှာအတွင်းအညိုရောင်ကြောကြောများပြောင်းခြင်း; '
     || 'အပင်များအစုလိုက်သေဆုံးခြင်း။',
 'Improve drainage; avoid over-irrigation; use clean seed and raised beds '
     || 'where possible; rotate with non-host crops; remove infected debris '
     || 'after harvest.',
 'ရေစွန်းလမ်းကြောင်းတိုးတက်စေပါ; ရေလွန်းမသွင်းရ; ဖြစ်နိုင်ပါကသန့်ရှင်းသောမျိုးစေ့နှင့်မြေတောင်ကုန်းများ '
     || 'အသုံးပြုပါ; အမိုးမဟုတ်သီးနှံများနှင့်လှည့်ပါ; ရိတ်ပြီးနောက်ကူးစက်ကြွင်းကျန်များဖယ်ရှားပါ။',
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
 'b8009410-c7a4-5884-bd1b-9a1214a9f418')
ON CONFLICT (id) DO NOTHING;
