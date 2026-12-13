-- V19 — sample cultivation guide: Rice (စပါး), Rainy season
-- Seeds ONE sample guide so the feature has realistic content to review.
--
-- Status is intentionally DRAFT: the content below is clearly identified
-- placeholder educational material adapted from general public agronomy
-- references (see guide_sources). It has NOT been reviewed by a qualified
-- agricultural expert, so it must NOT be visible to farmers until an admin
-- publishes it explicitly (PATCH /api/v1/admin/crop-guides/{id}/publish).
--
-- No fertilizer application rates (kg/acre) and no pesticide dosages are
-- invented here. Dosage fields defer to soil tests and local Department of
-- Agriculture guidance.
--
-- Deterministic UUID strategy (same as V11-V14):
--   id = UUIDv5(namespace = 6ba7b810-9dad-11d1-80b4-00c04fd430c8 (RFC 4122 DNS),
--               name      = "sait-pyo-phaw:<entity>:rice-rainy...")
-- Idempotency: ON CONFLICT (id) DO NOTHING. Existing rows are never updated.

-- ── 1. Guide (crop = Paddy from V13) ─────────────────────────────────────────
INSERT INTO crop_guides (
    id, crop_id, title, title_mm, description, description_mm,
    season, region_id, language, difficulty_level, status,
    reviewed_by, published_at, last_reviewed_at
) VALUES (
    'bc9941aa-2ba1-563e-bf71-78f91269edef',
    'e6712fb2-d9bd-58f0-8e31-b9bec2d92b71',
    'Rice Cultivation Guide (Rainy Season)',
    'စပါးစိုက်ပျိုးနည်းလမ်းညွှန် (မိုးရာသီ)',
    'A step-by-step rainy-season cultivation guide for paddy rice in Myanmar, '
        || 'covering land preparation through post-harvest handling. '
        || 'This is placeholder educational content pending review by a qualified '
        || 'agricultural expert; adapt all guidance to local soil, weather, and '
        || 'official Department of Agriculture recommendations.',
    'မြန်မာ့စပါးကို မိုးရာသီတွင် စိုက်ပျိုးရာတွင် လိုအပ်သော အဆင့်ဆင့်သော '
        || 'လုပ်ဆောင်ချက်များကို မြေပြင်ဆင်ခြင်းမှ ရိတ်သိမ်းပြီးနောက် '
        || 'စီမံခန့်ခွဲခြင်းအထိ ဖော်ပြထားသည်။ ဤအကြောင်းအရာသည် အရည်အချင်း '
        || 'ပြည့်ဝသော စိုက်ပျိုးရေးပညာရှင်၏ စိစစ်မှုမရသေးသော နမူနာပညာရေးအကြောင်း '
        || 'အရာဖြစ်ပါသည်။ မြေဆီလွှာ၊ ရာသီဥတုနှင့် တိုင်း/ပြည်နယ်စိုက်ပျိုးရေးဦးစီးဌာန '
        || 'အကြံပြုချက်များနှင့်အညီ ဒေသအလိုက် ပြင်ဆင်အသုံးပြုရန် လိုအပ်ပါသည်။',
    'RAINY',
    NULL,
    'MYANMAR',
    'BEGINNER',
    'DRAFT',
    NULL, NULL, NULL
) ON CONFLICT (id) DO NOTHING;

-- ── 2. Cultivation stages (9) ────────────────────────────────────────────────
INSERT INTO crop_guide_stages (
    id, crop_guide_id, stage_number, stage_name, stage_name_mm,
    description, description_mm, recommended_duration_days,
    recommended_actions, recommended_actions_mm, warning_notes, warning_notes_mm
) VALUES
('a8741030-fe26-5879-a012-4f093ef217da', 'bc9941aa-2ba1-563e-bf71-78f91269edef', 1,
 'Land Preparation', 'မြေပြင်ပြင်ဆင်ခြင်း',
 'Prepare the field by ploughing and harrowing to a fine, level puddle so that '
     || 'water stands evenly and weeds are buried.',
 'စိုက်ခင်းကို ညီညီစွာဖြိုခွဲ၍ မြေကိုနူးညံ့စေပြီး ရေညီညီကျစေရန်နှင့် ပေါက်ပင်များကို '
     || 'မြှုပ်နှံရန် လွှဲပြောင်းခြင်းနှင့် ဖြိုခွဲခြင်းပြုလုပ်ပါ။',
 14,
 'Plough when the soil holds moisture but is not waterlogged; level the surface; '
     || 'remove stubble and perennial weeds; keep bunds repaired to hold water.',
 'မြေတွင်စိုထိုင်းဆရှိသော်လည်း ရေများနေသောအခါမဟုတ်ဘဲ လွှဲပြောင်းပါ; မြေပြင်ကို '
     || 'ညီညီစေပါ; အမှိုက်သီးနှံချေးနှင့် အမြစ်တောက်ပေါက်ပင်များကို ဖယ်ရှားပါ; '
     || 'ရေတိုက်ထားနိုင်ရန် ကန်ဘောင်များကို ပြင်ဆင်ထားပါ။',
 'Avoid working the field when it is excessively wet to prevent soil structure damage.',
 'မြေဆီလွှာဖွဲ့စည်းမှုပျက်စီးမှုမဖြစ်စေရန် မြေအလွန်စိုနေချိန်တွင် မလုပ်ဆောင်ရ။'),

('fcdef8c5-ce54-57f7-a70f-db52277be888', 'bc9941aa-2ba1-563e-bf71-78f91269edef', 2,
 'Seed Selection', 'မျိုးစေ့ရွေးချယ်ခြင်း',
 'Select certified, high-quality paddy seed of a variety suited to your '
     || 'region and growing season.',
 'သင့်တော်သော ဒေသနှင့် စိုက်ပျိုးရာသီအတွက် အရည်အသွေးမြင့်မားပြီး အသိအမှတ်ပြုထားသော '
     || 'စပါးမျိုးစေ့ကို ရွေးချယ်ပါ။',
 3,
 'Choose a variety recommended for your township by local agricultural officials; '
     || 'check germination rate before sowing; discard broken, shrivelled, or '
     || 'pest-damaged seeds.',
 'ဒေသဆိုင်ရာစိုက်ပျိုးရေးအရာရှိများက အကြံပြုထားသောမျိုးကို ရွေးချယ်ပါ; စိုက်မည်မတိုင်မီ '
     || 'အညွှန်းထွက်နှုန်းကို စစ်ဆေးပါ; ကျိုးပဲ့ခြောက်သွေ့ပြီး ပိုးမွှားထိခိုက်သော '
     || 'မျိုးစေ့များကို ဖယ်ရှားပါ။',
 'Do not use seed from unknown sources; treat seed only with methods recommended '
     || 'by local agricultural experts.',
 'အသိုင်းအဝိုင်းမသိသောအရင်းအမြစ်မျိုးစေ့များကို မသုံးရ; မျိုးစေ့ကို ဒေသစိုက်ပျိုးရေး '
     || 'ကျွမ်းကျင်သူများအကြံပြုသောနည်းလမ်းဖြင့်သာ ကုသပါ။'),

('022d6032-7217-5a5c-a17b-2bcd57222b9e', 'bc9941aa-2ba1-563e-bf71-78f91269edef', 3,
 'Nursery Preparation', 'ပျိုးခင်းပြင်ဆင်ခြင်း',
 'Prepare a small, well-drained nursery bed and sow pre-germinated seed evenly '
     || 'at a manageable density.',
 'ရေကြောက်ကောင်းမွန်သော ပျိုးခင်းကိုပြင်ဆင်ပြီး အညွှန်းထွက်ပြီးသောမျိုးစေ့ကို '
     || 'ထိန်းချုပ်နိုင်သောသိပ်သည်းဆဖြင့် ညီညီညီညာညာ ဖြန့်ကြက်စိုက်ပါ။',
 21,
 'Soak and pre-germinate seed before sowing; broadcast or drill evenly; keep the '
     || 'nursery moist but not flooded; fence or guard against birds and rats.',
 'မျိုးစေ့ကိုစိုက်မည်မတိုင်မီ စိုစွတ်စေ၍အညွှန်းထွက်စေပါ; ညီညီညာညာဖြန့်ကြက်ပါ; '
     || 'ပျိုးခင်းကိုစိုထိုင်းစေသော်လည်းရေများမနေစေရ; ငှက်နှင့်ကြွက်များကာကွယ်ရန် '
     || 'ခြံစည်းရိုးတန်းတူပြုလုပ်ပါ။',
 'Protect the nursery from heavy rain damage with a simple cover if needed.',
 'လိုအပ်ပါက ပြင်းထန်သောမိုးရေထိခိုက်မှုမှကာကွယ်ရန် ရိုးရှင်းသောအဖုံးဖြင့် '
     || 'ပျိုးခင်းကိုကာကွယ်ပါ။'),

('00fb06e5-8e5b-5eee-819c-1d5022c9cd6f', 'bc9941aa-2ba1-563e-bf71-78f91269edef', 4,
 'Transplanting', 'ပျိုးပင်ပြောင်းရွှေ့စိုက်ခြင်း',
 'Transplant healthy seedlings into the puddled field at the recommended age '
     || 'and spacing for your variety.',
 'ကျန်းမာသောပျိုးပင်များကို သင့်တော်သောအသက်နှင့်ခြားဆက်မှုအလိုက် ရေလွှမ်းထားသော '
     || 'စိုက်ခင်းသို့ပြောင်းရွှေ့စိုက်ပါ။',
 7,
 'Transplant at the seedling age recommended for your variety; space plants '
     || 'evenly; avoid planting too deep or too shallow; water immediately after '
     || 'transplanting.',
 'သင့်တော်သောမျိုးအတွက်အကြံပြုထားသောအပင်အသက်ဖြင့်စိုက်ပါ; အပင်များကို '
     || 'ညီညီညာညာခြားထားပါ; အလွန်နက်၍မစိုက်ရ; ပြောင်းရွှေ့စိုက်ပြီးချင်းရေလောင်းပါ။',
 'Do not transplant during intense midday heat; early morning or late afternoon '
     || 'is gentler on seedlings.',
 'အပူချိန်အလွန်မြင့်သောနေ့လယ်ချိန်တွင်မပြောင်းရွှေ့ရ; နံနက်စောစော သို့မဟုတ် '
     || 'ညနေခင်းကြားချိန်ကပို၍သင့်တော့ပါသည်။'),

('b7943a00-c4cc-5b32-b8c4-9cec7d999aaa', 'bc9941aa-2ba1-563e-bf71-78f91269edef', 5,
 'Vegetative Growth Management', 'အပင်ကြီးထွားမှု စီမံခန့်ခွဲခြင်း',
 'Manage water depth, weeds, and plant population during the vegetative phase '
     || 'so tillers develop evenly.',
 'အပင်ကြီးထွားမှုကာလတွင်ရေအနက်၊ ပေါက်ပင်နှင့်အပင်အရေအတွက်ကိုစီမံခန့်ခွဲပြီး '
     || 'အညှာတက်များညီညီထွက်စေပါ။',
 35,
 'Keep a shallow, consistent water level; weed early and once more mid-cycle; '
     || 'observe tillering and remove abnormal or diseased hills if spotted early.',
 'ရေအနက်နည်းနည်းနှင့်ညီညီတက်တက်ထားပါ; ပေါက်ပင်ကိုစောစောဖယ်ရှားပြီးတစ်ကြိမ်ထပ်ဖယ်ပါ; '
     || 'အညှာတက်များကိုကြည့်ရှုပြီး ပုံမမှန်သို့မဟုတ်ရောဂါကူးစက်သောအထုပ်များကို '
     || 'စောစောတွေ့ရှိပါကဖယ်ရှားပါ။',
 'Standing water for long periods can encourage lodging and disease; drain '
     || 'occasionally as local guidance suggests.',
 'ရေရှည်ရပ်နေပါကအလဲအကျနှင့်ရောဂါကိုအားပေးနိုင်သဖြင့် ဒေသလမ်းညွှန်ချက်အတိုင်း '
     || 'တစ်ခါတစ်ရံရေချိုးပါ။'),

('eed9c2f3-d44f-5ce9-87ca-0e216c011a08', 'bc9941aa-2ba1-563e-bf71-78f91269edef', 6,
 'Fertilizer Management', 'မြေဩဇာ စီမံခန့်ခွဲခြင်း',
 'Apply fertilizers based on soil condition, growth stage, and local '
     || 'recommendations rather than a fixed schedule alone.',
 'မြေဆီလွှာအခြေအနေ၊ အပင်ကြီးထွားမှုအဆင့်နှင့်ဒေသအကြံပြုချက်များအပေါ် '
     || 'မူတည်၍သာမြေဩဇာထည့်သွင်းပါ။',
 30,
 'Check soil moisture before application; place fertilizer where roots can '
     || 'absorb it; split applications across growth stages where recommended; '
     || 'keep fertilizer away from direct contact with plant stems.',
 'ထည့်သွင်းမည်မတိုင်မီမြေစိုထိုင်းဆကိုစစ်ဆေးပါ; အမြစ်များစုပ်ယူနိုင်သောနေရာတွင်ထည့်ပါ; '
     || 'အကြံပြုပါကအပင်ကြီးထွားမှုအဆင့်များအလိုက်ခွဲထည့်ပါ; မြေဩဇာကိုအပင်ရိုးနှင့် '
     || 'တိုက်ရိုက်မထိစေရ။',
 'Never guess application rates. Use soil test results and Department of '
     || 'Agriculture guidance for your area; over-application wastes money and '
     || 'can damage the crop.',
 'ပမာဏကိုမခန့်မှန်းရ။ သင့်ဒေသအတွက်မြေဆီလွှာစစ်ဆေးချက်နှင့်စိုက်ပျိုးရေးဦးစီးဌာန '
     || 'အကြံပြုချက်များကိုအသုံးပြုပါ; အလွန်အကျွံထည့်ပါကငွေကုန်ပြီးသီးနှံကိုထိခိုက်စေနိုင်သည်။'),

('0d51cca0-3fdc-5c91-bbe5-55150dd5e2a9', 'bc9941aa-2ba1-563e-bf71-78f91269edef', 7,
 'Pest and Disease Monitoring', 'ပိုးမွှားနှင့် ရောဂါစစ်ဆေးခြင်း',
 'Scout the field regularly and act early using integrated pest management: '
     || 'monitoring first, then cultural, mechanical, and biological measures, '
     || 'with chemicals only when justified.',
 'စိုက်ခင်းကိုပုံမှန်လှည့်ကြည့်ပြီး ပိုးမွှားစီမံခန့်ခွဲမှုနည်းလမ်းဖြင့်စောစောဆောင်ရွက်ပါ - '
     || 'ပထမစောင့်ကြည့်ခြင်း၊ ထို့နောက်ယဉ်ကျေးသော၊ စက်ပိုင်းဆိုင်ရာနှင့်ဇီဝနည်းလမ်းများ၊ '
     || 'လိုအပ်မှသာဓာတုနည်းလမ်းကိုအသုံးပြုပါ။',
 45,
 'Walk the field at least weekly; check stems, leaves, and panicles for borer '
     || 'holes, lesions, or unusual discoloration; record what you find; remove '
     || 'heavily infested stubble and volunteer plants; encourage natural '
     || 'predators by avoiding unnecessary spraying.',
 'အနည်းဆုံးတစ်ပတ်တစ်ကြိမ်စိုက်ခင်းကိုလှည့်လည်ကြည့်ပါ; ရိုးတံ၊ အရွက်နှင့်နို့ဆီဖူးများတွင် '
     || 'ပေါက်အပေါက်၊အနာများ သို့မဟုတ်မထင်ရှားသောအရောင်ပြောင်းခြင်းကိုစစ်ဆေးပါ; '
     || 'တွေ့ရှိချက်များကိုမှတ်တမ်းတင်ပါ; ပိုးအလွန်ကူးစက်သောအမြစ်ချေးနှင့်အလိုအလျောက်ပေါက်ပင်များ '
     || 'ဖယ်ရှားပါ; မလိုအပ်သောဖြန်းခြင်းမလုပ်ဘဲသဘာဝရန်သူများကိုအားပေးပါ။',
 'If chemical control becomes necessary, follow the product label exactly, '
     || 'including waiting periods before harvest, and consult local agricultural '
     || 'officers first.',
 'ဓာတုထိန်းချုပ်မှုလိုအပ်လာပါကထုတ်ကုန်တံဆိပ်ညွှန်းကိုတိတိကျကျလိုက်နာပါ - '
     || 'ရိတ်သိမ်းမီစောင့်ဆိုင်းချိန်အပါအဝင် - နှင့်ပထမဆုံးဒေသစိုက်ပျိုးရေးအရာရှိများနှင့်တိုင်ပင်ပါ။'),

('3c053acc-f5ad-56ef-9f3e-7eb6225d451a', 'bc9941aa-2ba1-563e-bf71-78f91269edef', 8,
 'Harvesting', 'ရိတ်သိမ်းခြင်း',
 'Harvest when the majority of grains have matured and moisture is at a safe '
     || 'level for storage.',
 'အစေ့အများစုရင့်ကောင်းပြီးသိုလှောင်ရန်ဘေးကင်းသောစိုထိုင်းဆရှိသောအခါ '
     || 'ရိတ်သိမ်းပါ။',
 10,
 'Time harvest to grain maturity, not just calendar date; harvest in dry '
     || 'weather; avoid cutting during rain; handle panicles gently to reduce '
     || 'grain loss.',
 'ပြက္ခဒိန်ရက်တစ်ခုတည်းဖြင့်မဟုတ်ဘဲအစေ့ရင့်ကောင်းမှုအပေါ်မူတည်၍အချိန်တူစွာရိတ်ပါ; '
     || 'မိုးသောရာသီဥတုတွင်ရိတ်ပါ; မိုးရွာချိန်မဖြတ်ရ; စပါးအစေ့ဆုံးရှုံးမှုလျှော့ချရန် '
     || 'နို့ဆီဖူးများကိုသတိထားကိုင်တွယ်ပါ။',
 'Wet grain at storage leads to mould and spoilage; dry grain properly before '
     || 'bagging.',
 'စိုစွတ်သောအစေ့ကိုသိုလှောင်ပါကမှိုရောဂါနှင့်ပျက်စီးမှုဖြစ်စေသည်; အိတ်ထဲထည့်မီ '
     || 'အစေ့ကိုကောင်းကောင်းအခြောက်ခံပါ။'),

('97dcef5f-6431-5ee2-835a-fef66f038de8', 'bc9941aa-2ba1-563e-bf71-78f91269edef', 9,
 'Post-Harvest Handling', 'ရိတ်သိမ်းပြီးနောက် စီမံခန့်ခွဲခြင်း',
 'Dry, clean, and store harvested paddy correctly to protect grain quality '
     || 'and market value.',
 'ရိတ်သိမ်းပြီးသောစပါးကိုအခြောက်ခံသန့်ရှင်းရှင်းသိုလှောင်ခြင်းဖြင့် '
     || 'အစေ့အရည်အသွေးနှင့်ဈေးကွက်တန်ဖိုးကိုကာကွယ်ပါ။',
 14,
 'Dry grain to safe moisture; clean chaff and broken grains; store in dry, '
     || 'ventilated bags off the ground; label lots; re-check periodically for '
     || 'insect activity.',
 'အစေ့ကိုဘေးကင်းသောစိုထိုင်းဆအထိအခြောက်ခံပါ; အမှိုက်နှင့်ကျိုးအစေ့များသန့်ရှင်းပါ; '
     || 'မြေပေါ်မတိုက်ဘဲအခြောက်လှန်းအလွန်းအိတ်များတွင်သိုလှောင်ပါ; အုပ်စုများကို '
     || 'အမှတ်အသားပြုပါ; ပိုးမွှားလှုပ်ရှားမှုအတွက်ပုံမှန်ပြန်စစ်ဆေးပါ။',
 'Never store grain on bare ground or in damp rooms; moisture invites insects '
     || 'and mould.',
 'အစေ့ကိုမြေပေါ်တိုက်ရိုက်မထားရ; စိုစွတ်သောအခန်းတွင်မထားရ; စိုထိုင်းဆကပိုးမွှားနှင့် '
     || 'မှိုကိုဖိတ်ကျစေသည်။')
ON CONFLICT (id) DO NOTHING;

-- ── 3. Crop calendar (rainy season, general Myanmar) ─────────────────────────
INSERT INTO crop_calendars (
    id, crop_guide_id, region_id, season, activity_name, activity_name_mm,
    start_month, end_month, description, description_mm
) VALUES
('3c77c7e9-f411-5ceb-95be-b0ae2fe27033', 'bc9941aa-2ba1-563e-bf71-78f91269edef', NULL, 'RAINY',
 'Field preparation', 'စိုက်ခင်းပြင်ဆင်ခြင်း', 5, 6,
 'Plough and level fields before the main rains settle in.',
 'မိုးရာသီမဝင်မီစိုက်ခင်းကိုလွှဲပြောင်း၍ညီညီစေပါ။'),
('f6e9e3d7-f9fe-59bd-abe3-333e33576382', 'bc9941aa-2ba1-563e-bf71-78f91269edef', NULL, 'RAINY',
 'Nursery sowing', 'ပျိုးခင်းစိုက်ခြင်း', 6, 6,
 'Sow pre-germinated seed in prepared nurseries.',
 'ပြင်ဆင်ထားသောပျိုးခင်းများတွင်အညွှန်းထွက်ပြီးသောမျိုးစေ့ကိုစိုက်ပါ။'),
('d66533e2-1d0a-5474-8610-dca19c8fa25f', 'bc9941aa-2ba1-563e-bf71-78f91269edef', NULL, 'RAINY',
 'Transplanting', 'ပျိုးပင်ပြောင်းရွှေ့စိုက်ခြင်း', 6, 7,
 'Transplant seedlings into puddled main fields.',
 'ကျန်းမာသောပျိုးပင်များကိုရေလွှမ်းထားသောစိုက်ခင်းသို့ပြောင်းရွှေ့စိုက်ပါ။'),
('f8ee59fb-2fc9-5202-9990-ab894a257864', 'bc9941aa-2ba1-563e-bf71-78f91269edef', NULL, 'RAINY',
 'Weeding and water management', 'ပေါက်ပင်ဖယ်ရှားခြင်းနှင့်ရေစီမံခြင်း', 7, 8,
 'First weeding cycle and shallow water level control.',
 'ပထမဆုံးပေါက်ပင်ဖယ်ရှားခြင်းနှင့်ရေအနက်နည်းနည်းထိန်းချုပ်ခြင်း။'),
('89432994-0d33-57b9-953f-a2150a6fb52d', 'bc9941aa-2ba1-563e-bf71-78f91269edef', NULL, 'RAINY',
 'Fertilizer top-dressing', 'မြေဩဇာထည့်သွင်းခြင်း', 7, 8,
 'Apply fertilizer by growth stage and soil test advice.',
 'အပင်ကြီးထွားမှုအဆင့်နှင့်မြေဆီလွှာအကြံပြုချက်အတိုင်းမြေဩဇာထည့်သွင်းပါ။'),
('1e325402-a33f-5c20-a74e-6ef9332cfe58', 'bc9941aa-2ba1-563e-bf71-78f91269edef', NULL, 'RAINY',
 'Pest and disease scouting', 'ပိုးမွှားနှင့်ရောဂါစစ်ဆေးခြင်း', 7, 10,
 'Regular field walks for borer, blast, and other problems.',
 'ပိုးစားပိုး၊မိုးလေဝသရောဂါနှင့်အခြားပြဿနာများအတွက်ပုံမှန်စိုက်ခင်းလှည့်ကြည့်ခြင်း။'),
('7cb07419-192b-5042-9fb7-bc355ac040e0', 'bc9941aa-2ba1-563e-bf71-78f91269edef', NULL, 'RAINY',
 'Flowering to grain filling', 'ပွင့်ချိန်မှအစေ့ဖြည့်ချိန်', 9, 10,
 'Maintain steady water and watch for panicle-stage pests.',
 'ရေကိုတည်တည်ငြိမ်ငြိမ်ထားပြီးနို့ဆီဖူးအဆင့်ပိုးမွှားများကိုကြည့်ရှုပါ။'),
('9a908290-9290-5eec-9409-82076570b1f4', 'bc9941aa-2ba1-563e-bf71-78f91269edef', NULL, 'RAINY',
 'Harvest and drying', 'ရိတ်သိမ်းခြင်းနှင့်အခြောက်ခံခြင်း', 11, 12,
 'Harvest mature crop and dry grain to safe moisture.',
 'ရင့်ကောင်းသောသီးနှံကိုရိတ်သိမ်းပြီးအစေ့ကိုဘေးကင်းသောစိုထိုင်းဆအထိအခြောက်ခံပါ။')
ON CONFLICT (id) DO NOTHING;

-- ── 4. Source references (shown to users with the guide) ─────────────────────
INSERT INTO guide_sources (
    id, crop_guide_id, organization_name, document_title, source_url,
    publication_year, reference_notes, language
) VALUES
('67229a11-ca1b-56bd-8374-9469b5da8205', 'bc9941aa-2ba1-563e-bf71-78f91269edef',
 'Food and Agriculture Organization of the United Nations (FAO)',
 'FAO Rice publications and knowledge resources',
 'https://www.fao.org/rice/en/', 2023,
 'General reference for rice agronomy principles. Local adaptation required.',
 'ENGLISH'),
('ebe7175f-dd84-5b9d-8f8e-fe2cbffdb251', 'bc9941aa-2ba1-563e-bf71-78f91269edef',
 'International Rice Research Institute (IRRI)',
 'IRRI Rice Knowledge Bank',
 'https://www.knowledgebank.irri.org/', 2024,
 'General reference for rice cultivation practices. Local adaptation required.',
 'ENGLISH')
ON CONFLICT (id) DO NOTHING;

-- ── 5. Fertilizer guidance (no invented rates) ───────────────────────────────
INSERT INTO fertilizer_guides (
    id, crop_guide_id, fertilizer_name, fertilizer_name_mm, fertilizer_type,
    growth_stage, growth_stage_mm, application_method, application_method_mm,
    dosage_guidance, dosage_guidance_mm, warning_notes, warning_notes_mm,
    source_reference_id
) VALUES
('0eaa58c5-4333-571d-a297-d02e292c976d', 'bc9941aa-2ba1-563e-bf71-78f91269edef',
 'Well-rotted compost / farmyard manure', 'အခြောက်ကောင်းသောမြေဩဇာ/ခွဲ့ရာမြေဩဇာ', 'ORGANIC',
 'Land preparation', 'မြေပြင်ဆင်ခြင်း',
 'Incorporate into the puddled soil before transplanting.',
 'ပြောင်းရွှေ့စိုက်မီရေလွှမ်းထားသောမြေထဲရောမွှေထည့်ပါ။',
 'Apply based on organic matter level of your soil; when in doubt, seek soil '
     || 'test advice from local agricultural officers.',
 'သင့်မြေဆီလွှာအညွှန်းအဆင့်အပေါ်မူတည်၍ထည့်ပါ; မသေချာပါကဒေသစိုက်ပျိုးရေးအရာရှိထံမှ '
     || 'မြေဆီလွှာစစ်ဆေးရန်တောင်းဆိုပါ။',
 'Do not use fresh, uncomposted manure directly on plants; it can burn roots '
     || 'and introduce weed seeds.',
 'အသုံးမဝင်သေးသောမြေဩဇာကိုတိုက်ရိုက်အပင်ပေါ်မထည့်ရ; အမြစ်ကိုလောင်စေပြီးပေါက်ပင် '
     || 'မျိုးစေ့များသယ်ဆောင်လာနိုင်သည်။',
 '67229a11-ca1b-56bd-8374-9469b5da8205'),

('da0d5366-f33f-58b7-ac5e-76eefc728019', 'bc9941aa-2ba1-563e-bf71-78f91269edef',
 'Nitrogen fertilizer (urea or approved equivalent)', 'နိုက်တင်းမြေဩဇာ (ယူရီးယား သို့အတည်ပြုတူညီမျှမှု)', 'NITROGEN',
 'Tillering to panicle initiation', 'အညှာတက်မှနို့ဆီဖူးထွက်ချိန်',
 'Split applications along the rows or broadcast evenly into shallow water '
     || 'as locally recommended.',
 'ဒေသအလိုက်အကြံပြုသလိုစားကြားများအတိုင်းခွဲထည့်ပါ သို့မဟုတ်ရေအနက်နည်းထဲ '
     || 'ညီညီညာညာဖြန့်ပါ။',
 'Rates depend on soil fertility, variety, and season. Use soil test results '
     || 'and Department of Agriculture recommendations for your township - do not '
     || 'copy rates from other farms.',
 'ပမာဏသည်မြေဆီကြွယ်ဝမှု၊မျိုးနှင့်ရာသီအပေါ်မူတည်သည်။ သင့်မြို့နယ်အတွက်မြေဆီလွှာ '
     || 'စစ်ဆေးချက်နှင့်စိုက်ပျိုးရေးဦးစီးဌာနအကြံပြုချက်များကိုအသုံးပြုပါ - အခြားခြံများမှ '
     || 'ပမာဏမကူးရ။',
 'Excess nitrogen promotes lush vegetative growth, lodging, and disease '
     || 'susceptibility; split applications reduce loss.',
 'နိုက်တင်းအလွန်အကျွံကအပင်ရွက်ဖူးကြွယ်ဝခြင်း၊အလဲအကျနှင့်ရောဂါခံစားနိုင်မှုကို '
     || 'တိုးစေသည်; ခွဲထည့်ခြင်းကဆုံးရှုံးမှုလျှော့ချသည်။',
 '67229a11-ca1b-56bd-8374-9469b5da8205'),

('434e9398-8bd5-5b6c-97e2-ed0b4aeee55d', 'bc9941aa-2ba1-563e-bf71-78f91269edef',
 'Balanced compound fertilizer (as per soil test)', 'ဟန်ချက်ညီမျှဓာတ်မြေဩဇာ (မြေဆီလွှာစစ်ဆေးချက်အတိုင်း)', 'COMPOUND',
 'Early vegetative growth', 'အစောပိုင်းအပင်ကြီးထွားမှု',
 'Apply according to soil test recommendation for N-P-K balance.',
 'N-P-K ဟန်ချက်အတွက်မြေဆီလွှာစစ်ဆေးချက်အကြံပြုချက်အတိုင်းထည့်သွင်းပါ။',
 'Only apply a compound formulation when soil test results indicate a '
     || 'specific need; otherwise follow local recommendations.',
 'မြေဆီလွှာစစ်ဆေးချက်ကအထူးလိုအပ်ချက်ပြသမှသာဓာတ်မြေဩဇာဖော်များကိုထည့်ပါ; '
     || 'မဟုတ်ပါကဒေသအကြံပြုချက်များကိုလိုက်နာပါ။',
 'Keep fertilizer out of direct contact with seedlings to avoid root burn; '
     || 'wash splashes off leaves.',
 'အမြစ်လောင်ခြင်းကိုရှောင်ရန်မြေဩဇာကိုပျိုးပင်နှင့်တိုက်ရိုက်မထိရ; '
     || 'အရွက်ပေါ်ကျသောအစိတ်အပိုင်းများကိုရေဖြင့်ဖယ်ရှားပါ။',
 NULL)
ON CONFLICT (id) DO NOTHING;

-- ── 6. Pest & disease guidance (IPM-first, no invented dosages) ──────────────
INSERT INTO pest_disease_guides (
    id, crop_guide_id, name, name_mm, type, symptoms, symptoms_mm,
    prevention_methods, prevention_methods_mm, treatment_methods, treatment_methods_mm,
    severity_level, pesticide_guidance, pesticide_guidance_mm, source_reference_id
) VALUES
('7a7df695-226e-5b66-a63b-1ea4c38c15c0', 'bc9941aa-2ba1-563e-bf71-78f91269edef',
 'Stem borer', 'စပါးရိုးပိုး', 'PEST',
 'Deadheart in young plants (central leaf whistles dry up) and whitehead in '
     || 'mature plants (empty, bleached panicles).',
 'အပင်ငယ်တွင်အလယ်အရွက်ခြောက်သွေ့ခြင်း (deadheart) နှင့်အပင်ကြီးတွင် '
     || 'ဖြူဖြူချည်းသောနို့ဆီဖူးများ (whitehead) ဖြစ်ခြင်း။',
 'Use clean seed and resistant varieties where available; destroy stubble and '
     || 'volunteer hosts after harvest; avoid excessive nitrogen; conserve '
     || 'spiders and predatory insects.',
 'သန့်ရှင်းသောမျိုးစေ့နှင့်ခံနိုင်ရည်ရှိသောမျိုးများကိုအသုံးပြုပါ; ရိတ်ပြီးနောက်အမြစ်ချေးနှင့် '
     || 'အလိုအလျောက်ပေါက်ပင်ရင်းမြစ်များဖျက်ဆီးပါ; နိုက်တင်းအလွန်အကျွံမထည့်ရ; '
     || 'ပိုးစားပိုးနှင့်ရန်သူပိုးများကိုထိန်းသိမ်းပါ။',
 'Hand-pick egg masses and affected hills early; remove and burn heavily '
     || 'infested stubble where local rules permit; light traps can reduce '
     || 'adult moths in some areas.',
 'အကျိုးအားဖြင့်ဥအုံနှင့်ထိခိုက်သောအထုပ်များကိုစောစောဖယ်ရှားပါ; ဒေသစည်းမျဉ်းခွင့်ပြုပါက '
     || 'ပိုးအလွန်ကူးစက်သောအမြစ်ချေးများကိုဖျက်ဆီးပါ; အချို့ဒေသများတွင်အလင်းကောက်ခံမီးများက '
     || 'လိပ်ကောင်လိပ်ကောင်များကိုလျှော့ချနိုင်သည်။',
  'MEDIUM',
  'If insecticide use is unavoidable, select a product registered for rice, '
      || 'follow the label rate and timing exactly, observe the pre-harvest '
      || 'interval, and consult local agricultural officers first.',
  'ပိုးသတ်ဆေးအသုံးပြုရန်မဖြစ်မနေလိုအပ်ပါကစပါးအတွက်မှတ်ပုံတင်ထားသောထုတ်ကုန်ကိုရွေးပါ; '
      || 'တံဆိပ်ညွှန်းပမာဏနှင့်အချိန်ကိုတိတိကျကျလိုက်နာပါ; ရိတ်သိမ်းမီစောင့်ဆိုင်းချိန်ကို '
      || 'လေးစားပါ; ပထမဆုံးဒေသစိုက်ပျိုးရေးအရာရှိနှင့်တိုင်ပင်ပါ။',
  'ebe7175f-dd84-5b9d-8f8e-fe2cbffdb251'),

('d5c634fb-00fb-5cd3-a925-99541faf8299', 'bc9941aa-2ba1-563e-bf71-78f91269edef',
 'Rice blast', 'စပါးမိုးလေဝသရောဂါ', 'DISEASE',
 'Diamond-shaped lesions on leaves; neck blast that breaks panicles; '
     || 'disease worsens in cool, humid, cloudy conditions.',
 'အရွက်ပေါ်လူမီးန်းဆန်သောအနာအဖုများ; နို့ဆီဖူးကိုချိုးစေသောလည်ပင်းမိုးလေဝသရောဂါ; '
     || 'အေးမြစိုထိုင်းပြီးတိမ်းညိုသောရာသီဥတုတွင်ပိုဆိုးသည်။',
 'Use resistant varieties where available; avoid excess nitrogen; ensure good '
     || 'drainage and air movement; destroy infected debris after harvest; '
     || 'rotate where practical.',
 'ခံနိုင်ရည်ရှိသောမျိုးများကိုအသုံးပြုပါ; နိုက်တင်းအလွန်အကျွံမထည့်ရ; ရေကြောက်ကောင်းမွန်ပြီး '
     || 'လေဝင်လေထွက်ကောင်းစေပါ; ရိတ်ပြီးနောက်ရောဂါကူးစက်သောအကြွင်းအကျန်များဖျက်ပါ; '
     || 'ဖြစ်နိုင်ပါကသီးနှံလှည့်ပါ။',
 'Remove and destroy heavily infected hills; keep field clean of volunteer '
     || 'rice; improve drainage in low spots.',
 'ရောဂါအလွန်ကူးစက်သောအထုပ်များကိုဖယ်ရှားဖျက်ဆီးပါ; စိုက်ခင်းကိုအလိုအလျောက်စပါး '
      || 'မရှိစေရ; နိမ့်သောနေရာများတွင်ရေကြောက်တိုးတက်စေပါ။',
  'HIGH',
  'Fungicides are not routinely needed. If an outbreak threatens and local '
      || 'guidance recommends control, use a registered product exactly per label '
      || 'and observe the pre-harvest interval; consult agricultural officers.',
  'မှိုသတ်ဆေးကိုပုံမှန်မလိုအပ်ပါ။ ရောဂါဖြန့်ဖြူးမှုခြိမ်းခြောက်ပြီးဒေသလမ်းညွှန်ချက်က '
      || 'ထိန်းချုပ်ရန်အကြံပြုပါကမှတ်ပုံတင်ထားသောထုတ်ကုန်ကိုတံဆိပ်အတိုင်းသုံးပြီးရိတ်သိမ်းမီ '
      || 'စောင့်ဆိုင်းချိန်ကိုလေးစားပါ; စိုက်ပျိုးရေးအရာရှိနှင့်တိုင်ပင်ပါ။',
  'ebe7175f-dd84-5b9d-8f8e-fe2cbffdb251'),

('5419cad3-4c1b-5276-bfb5-7041b8f372e9', 'bc9941aa-2ba1-563e-bf71-78f91269edef',
 'Brown spot', 'အညိုရောင်အနာရောဂါ', 'DISEASE',
 'Small circular brown spots with yellow haloes on leaves; weak plants in '
     || 'nutrient-poor or water-stressed fields.',
 'အရွက်ပေါ်အဝါရောင်ဝိုင်းနှင့်အညိုရောင်အဝိုင်းငယ်များ; မြေဆီကြွယ်မှုနည်းသော '
     || 'သို့ရေမလုံလောက်သောစိုက်ခင်းတွင်အပင်နည်းနည်းချို့တဲ့သည်။',
 'Improve soil fertility with organic matter; use clean seed; balance '
     || 'fertilization to avoid nutrient deficiency; manage water properly.',
 'အညွှန်းပစ္စည်းဖြင့်မြေဆီကြွယ်ဝမှုတိုးတက်စေပါ; သန့်ရှင်းသောမျိုးစေ့အသုံးပြုပါ; '
     || 'ဓာတ်မျိုးစုံမလုံလောက်မှုမဖြစ်စေရန်ဟန်ချက်ညီညီဓာတ်မြေဩဇာထည့်ပါ; ရေကိုကောင်းကောင်း '
     || 'စီမံပါ။',
 'Remove infected debris; avoid water stress during grain filling; do not '
     || 'over-drain fields.',
 'ရောဂါကူးစက်သောအကြွင်းအကျန်များဖယ်ရှားပါ; အစေ့ဖြည့်ချိန်တွင်ရေချိုးမှုမဖြစ်ရ; '
      || 'စိုက်ခင်းကိုအလွန်အရေချိုးမနေရ။',
  'LOW',
  'Chemical control is rarely required when soil fertility and seed health are '
      || 'managed; follow local guidance if an outbreak occurs.',
  'မြေဆီကြွယ်ဝမှုနှင့်မျိုးစေ့ကျန်းမာရေးကိုစီမံပါကဓာတုထိန်းချုပ်မှုလိုအပ်မှုနည်းပါသည်; '
      || 'ရောဂါဖြစ်ပွားပါကဒေသလမ်းညွှန်ချက်ကိုလိုက်နာပါ။',
  '67229a11-ca1b-56bd-8374-9469b5da8205')
ON CONFLICT (id) DO NOTHING;
