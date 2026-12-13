-- V21 — cultivation guide: Maize ပြောင်း, Rainy season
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
--               name      = "sait-pyo-phaw:<entity>:maize-rainy...")
-- Idempotency: ON CONFLICT (id) DO NOTHING. Existing rows are never updated.

-- ── 1. Guide (crop = Maize from V13) ─────────────────────────────────────────
INSERT INTO crop_guides (
    id, crop_id, title, title_mm, description, description_mm,
    season, region_id, language, difficulty_level, status,
    reviewed_by, published_at, last_reviewed_at
) VALUES (
    '1d4caf21-adab-5a50-a2cb-da9d96d4266b',
    '482f1f87-b804-567a-82d1-a8894b0557ca',
    'Maize Cultivation Guide (Rainy Season)',
    'ပြောင်းစိုက်ပျိုးနည်းလမ်းညွှန် (မိုးရာသီ)',
    'A step-by-step rainy-season cultivation guide for maize in Myanmar, '
        || 'covering land preparation through post-harvest handling. '
        || 'This is placeholder educational content pending review by a qualified '
        || 'agricultural expert; adapt all guidance to local soil, weather, and '
        || 'official Department of Agriculture recommendations.',
    'မြန်မာ့ပြောင်းကို မိုးရာသီတွင် စိုက်ပျိုးရာတွင် လိုအပ်သော အဆင့်ဆင့်သော '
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
('db9eb3b5-5af5-57e8-a216-fd7d7fe2268b', '1d4caf21-adab-5a50-a2cb-da9d96d4266b', 1,
 'Land Preparation', 'မြေပြင်ပြင်ဆင်ခြင်း',
 'Plough and harrow to a fine, level seedbed; maize needs good soil-to-seed '
     || 'contact for uniform emergence.',
 'အညွှန်းညီညီထွက်ရန်ကောင်းမွန်သောမျိုးစေ့-မြေထိတွေ့မှုအတွက်မြေကိုအသေးစိတ်ဖြောင်းဖြောင်း '
     || 'လွှဲပြောင်း၍ဖြိုခွဲပါ။',
 10,
 'Incorporate residues; control weeds before sowing; level the field; apply '
     || 'basal manure if available during this pass.',
 'ကြွင်းကျန်များမြှုပ်နှံပါ; မစိုက်မီပေါက်ပင်များထိန်းချုပ်ပါ; မြေညီညီစေပါ; ရှိပါကဤအဆင့်တွင် '
     || 'အခြေခံမြေဩဇာထည့်ပါ။',
 'Maize on compacted soil has poor root penetration; deep plough once if the '
     || 'field was left fallow.',
 'မြေဖိစီးချုံ့သောနေရာတွင်ပြောင်းအမြစ်နက်နက်မရောက်; ချန်ထားသောခြံတွင်တစ်ကြိမ်အနက်လွှဲပါ။'),

('2f8eadd3-124d-5d76-ae95-5b6603b12f0d', '1d4caf21-adab-5a50-a2cb-da9d96d4266b', 2,
 'Seed Selection', 'မျိုးစေ့ရွေးချယ်ခြင်း',
 'Choose a certified hybrid or open-pollinated variety recommended for your '
     || 'region and market, and check germination before sowing.',
 'သင့်ဒေသနှင့်ဈေးကွက်အတွက်အကြံပြုထားသောအသိအမှတ်ပြုမျိုးစေ့ကိုရွေးချယ်ပြီးစိုက်မီ '
     || 'အညွှန်းထွက်နှုန်းစစ်ဆေးပါ။',
 2,
 'Match maturity length to your growing window; inspect for insect damage; '
     || 'store seed cool and dry until sowing.',
 'အသက်ရှည်ကြာချိန်ကိုသင့်စိုက်ချိန်နှင့်ကိုက်ညီအောင်ပြုလုပ်ပါ; ပိုးထိခိုက်မှုစစ်ဆေးပါ; '
     || 'စိုက်မီအေးချမ်းခြောက်သွေ့စွာသိုလှောင်ပါ။',
 'Hybrid seed cannot be saved for the next season - buy fresh seed each season.',
 'ရောနှောမျိုးစေ့ကိုနောက်ရာသီပြန်မသုံးနိုင် - တစ်ရာသီလျှင်အသစ်ဝယ်ပါ။'),

('ce77326d-dc44-55c9-994e-b8dadd048418', '1d4caf21-adab-5a50-a2cb-da9d96d4266b', 3,
 'Sowing', 'စိုက်ပျိုးခြင်း',
 'Sow in rows at the spacing recommended for your variety, placing seed at '
     || 'the depth suited to soil moisture.',
 'သင့်မျိုးအတွက်အကြံပြုထားသောအကွာအဝေးဖြင့်စားကြားအတိုင်းစိုက်ပြီးမြေစိုထိုင်းဆနှင့် '
     || 'ကိုက်ညီသောအနက်တွင်မျိုးစေ့ထည့်ပါ။',
 2,
 'Sow after the first reliable rains; check germination at day seven and '
     || 're-sow gaps if stands are thin; keep rows straight for later machinery '
     || 'or hand weeding.',
 'ပထမဆုံးယုံကြည်ရသောမိုးများပြီးနောက်စိုက်ပါ; ခုနစ်ရက်အကြာတွင်အညွှန်းထွက်မှုစစ်ဆေးပြီး '
     || 'နည်းနည်းပါကနောက်တစ်ကြိမ်ဖြည့်စိုက်ပါ; နောက်ပိုင်းစက်ပိုင်း သို့လက်ဖြင့်ပေါက်ဖယ်ရန် '
     || 'စားကြားများကိုတန်းတန်းတူတူထားပါ။',
 'Do not sow into waterlogged furrows; seed will rot before emergence.',
 'ရေများနေသောစွန်းအတွင်းမစိုက်ရ; အညွှန်းမထွက်မီမျိုးစေ့ပုပ်သွားနိုင်သည်။'),

('a4c4b0e7-7c64-5a8e-b44d-4d9540e75816', '1d4caf21-adab-5a50-a2cb-da9d96d4266b', 4,
 'Thinning and Weeding', 'အပင်ပါးခြင်းနှင့်ပေါက်ဖယ်ရှားခြင်း',
 'Thin to one strong plant per station, weed twice, and earth up supports '
     || 'roots against lodging.',
 'တစ်တည်းတစ်နေရာတွင်အားကောင်းသောအပင်တစ်ပင်သာထားပြီးနှစ်ကြိမ်ပေါက်ဖယ်ကာတောင်တက်ပေးခြင်းက '
     || 'အမြစ်ကိုအားပေးပြီးလဲမကျစေပါ။',
 25,
 'First weeding about two weeks after emergence, second before the plants '
     || 'close their canopy; hill up soil around stems after the second weeding; '
     || 'remove tillers from the base if they are weak.',
 'အပင်ပေါက်ပြီးနှစ်ပတ်အကြာတွင်ပထမဆုံးပေါက်ဖယ်ရှားပါ၊ အရွက်ဖုံးမီမီဒုတိယအကြိမ်ဖယ်ရှားပါ; '
     || 'ဒုတိယအကြိုနောက်အညှာအတက်ပတ်ပတ်လည်မြေတောင်တက်ပါ; အားနည်းသောချိုးညှာများကိုဖယ်ရှားပါ။',
 'Late weeding after canopy closure is difficult and losses are higher; keep '
     || 'the first weeding timely.',
 'အရွက်ဖုံးပြီးမှပေါက်ဖယ်ရှားရန်ခက်ခဲပြီးဆုံးရှုံးမှုများသည်; ပထမဆုံးပေါက်ဖယ်ရှားမှုကိုအချိနီမီစေပါ။'),

('c97bbe0a-2df0-549f-a868-ad0d06aff55b', '1d4caf21-adab-5a50-a2cb-da9d96d4266b', 5,
 'Stalk Growth and Ear Development', 'အညှာကြီးထွားမှုနှင့်နှာချေးဖွံ့ဖြိုးမှု',
 'The crop builds stalk and ears; balanced nutrition and moisture now determine '
     || 'kernel number per ear.',
 'သီးနှံကအညှာနှင့်နှာချေးကြီးထွားသည်; ဟန်ချက်ညီသောအာဟာရနှင့်စိုထိုင်းဆက '
     || 'နှာချေးတစ်ခုလျှင်အစေ့အရေအတွက်ကိုဆုံးဖြတ်သည်။',
 35,
 'Top-dress nitrogen as locally recommended during this stage; ensure even '
     || 'moisture but avoid waterlogging; scout for fall armyworm whorls weekly; '
     || 'remove visibly damaged leaves.',
 'ဤအဆင့်တွင်ဒေသအလိုက်နိုက်တင်းထိပ်ထည့်ပါ; ညီညီသောစိုထိုင်းဆရှိစေသော်လည်းရေများမနေစေရ; '
     || 'fall armyworm အတွက်အပတ်စဉ်စောင့်ကြည့်ပါ; ထင်ရှားစွာထိခိုက်သောအရွက်များဖယ်ရှားပါ။',
 'Moisture stress at tasseling sharply reduces yield; do not let the field dry '
     || 'completely at this stage.',
 'ပွင့်ချိန်တွင်ရေခန်းခြောက်ပါကအထွက်ပြင်းထန်စွာကျသည်; ဤအဆင့်တွင်စိုက်ခင်းကိုအပြည့်အဝ '
     || 'မခြောက်ချစေရ။'),

('3e77a7d7-1eca-5f4b-aafa-48f89de949db', '1d4caf21-adab-5a50-a2cb-da9d96d4266b', 6,
 'Harvest and Drying', 'ရိတ်သိမ်းခြင်းနှင့်အခြောက်ခံခြင်း',
 'Harvest when kernels are hard and silks are brown; dry ears or shelled grain '
     || 'to safe moisture for storage or sale.',
 'အစေ့မာပြီးဆံချောင်းများအညိုရောင်ပြောင်းသောအခါရိတ်သိမ်းပါ; သိုလှောင်ရေားရောင်းရန် '
     || 'နှာချေးများ သို့အခွံထုတ်သီးနှံကိုဘေးကင်းသောစိုထိုင်းဆအထိခြောက်ပါ။',
 14,
 'Harvest before prolonged rain causes sprouting in the field; dry on raised '
     || 'platforms or mats; turn ears regularly; store only at safe moisture '
     || 'with aeration.',
 'ရှည်ကြာသောမိုးကြောင့်ခင်းပေါ်မှိုပွားမီရိတ်သိမ်းပါ; မြေတောင်ပလက်ဖောင်း သို့ဖျာများပေါ်တွင်ခြောက်ပါ; '
     || 'နှာချေးများကိုပုံမှန်လှည့်ပါ; ဘေးကင်းသောစိုထိုင်းဆနှင့်လေဝင်လေထွက်ရှိမှသာသိုလှောင်ပါ။',
 'Do not pile damp ears; heating and mould develop quickly in stacks.',
 'စိုနေသောနှာချေးများကိုအထုပ်မတိုက်ရ; အထုပ်အတွင်းအပူနှင့်မှိုမြန်မြန်ဖြစ်တတ်သည်။')
ON CONFLICT (id) DO NOTHING;

-- ── 3. Crop calendar (rainy season) ──────────────────────────────────────────
INSERT INTO crop_calendars (
    id, crop_guide_id, region_id, season, activity_name, activity_name_mm,
    start_month, end_month, description, description_mm
) VALUES
('0b3c2173-0fcd-540b-9211-4ecebe95c85a', '1d4caf21-adab-5a50-a2cb-da9d96d4266b', NULL, 'RAINY',
 'Field preparation', 'စိုက်ခင်းပြင်ဆင်ခြင်း', 4, 5,
 'Plough, harrow, and apply basal manure.',
 'လွှဲပြောင်းဖြိုခွဲပြီးအခြေခံမြေဩဇာထည့်ပါ။'),
('3f145b57-774f-5a25-9ff0-1d4952ffa21d', '1d4caf21-adab-5a50-a2cb-da9d96d4266b', NULL, 'RAINY',
 'Sowing', 'စိုက်ခြင်း', 6, 7,
 'Sow after the first reliable rains.',
 'ပထမဆုံးယုံကြည်ရသောမိုးများပြီးနောက်စိုက်ပါ။'),
('e3b604bf-6dc2-5d57-8a9b-179c6c54d52b', '1d4caf21-adab-5a50-a2cb-da9d96d4266b', NULL, 'RAINY',
 'Thinning and first weeding', 'အပင်ပါးခြင်းနှင့်ပထမပေါက်ဖယ်ရှားခြင်း', 7, 8,
 'Thin stands and remove weeds before canopy closure.',
 'အရွက်မဖုံးမီအပင်ပါးပြီးပေါက်ပင်များဖယ်ရှားပါ။'),
('2eaa5138-40dc-5b4d-93e3-d695e02dc4ca', '1d4caf21-adab-5a50-a2cb-da9d96d4266b', NULL, 'RAINY',
 'Top-dressing and ear development', 'ထိပ်ထည့်ခြင်းနှင့်နှာချေးဖွံ့ဖြိုးခြင်း', 8, 9,
 'Apply nitrogen and scout for fall armyworm.',
 'နိုက်တင်းထည့်ပြီး fall armyworm ကိုစောင့်ကြည့်ပါ။'),
('403957fb-f0db-5e2d-a3c1-c6a9143ea044', '1d4caf21-adab-5a50-a2cb-da9d96d4266b', NULL, 'RAINY',
 'Harvest and drying', 'ရိတ်သိမ်းခြင်းနှင့်အခြောက်ခံခြင်း', 10, 11,
 'Harvest mature ears and dry to safe moisture.',
 'ရင့်ကောင်းသောနှာချေးများကိုရိတ်ပြီးဘေးကင်းသောစိုထိုင်းဆအထိခြောက်ပါ။')
ON CONFLICT (id) DO NOTHING;

-- ── 4. Source references ─────────────────────────────────────────────────────
INSERT INTO guide_sources (
    id, crop_guide_id, organization_name, document_title, source_url,
    publication_year, reference_notes, language
) VALUES
('0f414d64-852b-57e0-8d4a-eec9774d2a2e', '1d4caf21-adab-5a50-a2cb-da9d96d4266b',
 'Food and Agriculture Organization of the United Nations (FAO)',
 'FAO Maize knowledge resources',
 'https://www.fao.org/maize/en/', 2023,
 'General reference for maize agronomy principles. Local adaptation required.',
 'ENGLISH'),
('c8195a98-f4a1-558c-8cb2-478d7c46029a', '1d4caf21-adab-5a50-a2cb-da9d96d4266b',
 'International Maize and Wheat Improvement Center (CIMMYT)',
 'CIMMYT maize research resources',
 'https://www.cimmyt.org/', 2024,
 'General reference for maize cultivation practices. Local adaptation required.',
 'ENGLISH')
ON CONFLICT (id) DO NOTHING;

-- ── 5. Fertilizer guidance (no invented rates) ───────────────────────────────
INSERT INTO fertilizer_guides (
    id, crop_guide_id, fertilizer_name, fertilizer_name_mm, fertilizer_type,
    growth_stage, growth_stage_mm, application_method, application_method_mm,
    dosage_guidance, dosage_guidance_mm, warning_notes, warning_notes_mm,
    source_reference_id
) VALUES
('18c01158-f993-5d82-8800-08479c345d66', '1d4caf21-adab-5a50-a2cb-da9d96d4266b',
 'Well-rotted compost / farmyard manure', 'အခြောက်ကောင်းသောမြေဩဇာ/ခွဲ့ရာမြေဩဇာ', 'ORGANIC',
 'Land preparation', 'မြေပြင်ဆင်ခြင်း',
 'Incorporate into the soil before sowing.',
 'မျိုးစေ့မစိုက်မီမြေထဲရောမွှေထည့်ပါ။',
 'Apply based on organic matter level of your soil; when in doubt, seek soil '
     || 'test advice from local agricultural officers.',
 'သင့်မြေဆီလွှာအညွှန်းအဆင့်အပေါ်မူတည်၍ထည့်ပါ; မသေချာပါကဒေသစိုက်ပျိုးရေးအရာရှိထံမှ '
     || 'မြေဆီလွှာစစ်ဆေးရန်တောင်းဆိုပါ။',
 'Do not place manure in direct contact with seed; it can burn germinating seed.',
 'မြေဩဇာကိုမျိုးစေ့နှင့်တိုက်ရိုက်မထားရ; အညွှန်းထွက်နေသောမျိုးစေ့ကိုလောင်စေနိုင်သည်။',
 '0f414d64-852b-57e0-8d4a-eec9774d2a2e'),

('d6908d73-a4d2-59fb-bb8d-8f08c1c52db1', '1d4caf21-adab-5a50-a2cb-da9d96d4266b',
 'Nitrogen fertilizer (urea or approved equivalent)', 'နိုက်တင်းမြေဩဇာ (ယူရီးယား သို့အတည်ပြုတူညီမျှမှု)', 'NITROGEN',
 'Knee-high growth to tasseling', 'ဒူးအမြင့်အပင်မှပွင့်ချိန်',
 'Split applications: part at the growth stage above, part at tasseling, as '
     || 'locally recommended.',
 'ဒေသအလိုက်အကြံပြုသလိုခွဲထည့်ပါ: အပေါ်ဖော်ပြသောအဆင့်တွင်အချို့၊ ပွင့်ချိန်တွင်အချို့။',
 'Rates depend on soil fertility, variety, and planting date. Use soil test '
     || 'results and Department of Agriculture recommendations for your township.',
 'ပမာဏသည်မြေဆီကြွယ်ဝမှု၊မျိုးနှင့်စိုက်ရက်အပေါ်မူတည်သည်။ သင့်မြို့နယ်အတွက်မြေဆီလွှာ '
     || 'စစ်ဆေးချက်နှင့်စိုက်ပျိုးရေးဦးစီးဌာနအကြံပြုချက်များကိုအသုံးပြုပါ။',
 'Excess nitrogen causes lodging and delays maturity; split applications reduce loss.',
 'နိုက်တင်းအလွန်အကျွံကလဲကျခြင်းနှင့်အသက်ရှာရင့်မှုနောက်ကျစေသည်; ခွဲထည့်ခြင်းကဆုံးရှုံးမှုလျှော့ချသည်။',
 '0f414d64-852b-57e0-8d4a-eec9774d2a2e'),

('c03ea88f-157b-5676-bac1-170afdcc8b47', '1d4caf21-adab-5a50-a2cb-da9d96d4266b',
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
('1c109318-3aee-5cd8-89d4-90388cf1bdc4', '1d4caf21-adab-5a50-a2cb-da9d96d4266b',
 'Fall armyworm', 'လေတိုက်ပိုး', 'PEST',
 'Window-pane feeding and ragged holes on leaves; wet sawdust-like frass in '
     || 'the whorl; tunneling into the growing point in severe cases.',
 'အရွက်ပေါ်တံခါးပြားကဲ့သို့ဖောက်ချိုးမှုနှင့်အပေါက်ကြီးများ; အလယ်အတွင်းစိုသောသစ်သားမှု့ကဲ့သို့ '
     || 'အညစ်အကြေး; ပြင်းထန်ပါကအကြီးဆုံးအစွန်းအထိအတွင်းသို့ဖောက်ဝင်ခြင်း။',
 'Scout whorls weekly from seedling stage; destroy egg masses and small larvae '
     || 'found early; rotate with non-grass crops; conserve natural enemies; '
     || 'avoid late nitrogen that lushens growth.',
 'အပင်ငယ်မှစ၍အပတ်စဉ်အလယ်အတွင်းစောင့်ကြည့်ပါ; စောစောတွေ့သောဥအုံနှင့်အင်းကောင်ငယ်များဖျက်ပါ; '
     || 'မြေပြည်မဟုတ်သီးနှံများနှင့်လှည့်ပါ; သဘာဝရန်သူများထိန်းသိမ်းပါ; ရွက်ဖူးကြွယ်စေသောနောက်ကျနိုက်တင်းမထည့်ရ။',
 'Hand-pick young larvae; apply locally recommended biological or chemical '
     || 'control only when scouting thresholds are reached, following label '
     || 'instructions and pre-harvest intervals.',
 'အင်းကောင်ငယ်များကိုလက်ဖြင့်ဖယ်ရှားပါ; ဒေသအကြံပြုထားသောဇီဝ သို့ဓာတုထိန်းချုပ်မှုကို '
     || 'စောင့်ကြည်မှုနှုန်းတန်းတူရောက်မှသာတံဆိပ်ညွှန်းနှင့်ရိတ်သိမ်းမီစောင့်ဆိုင်းချိန်ကိုလိုက်နာ၍ သုံးပါ။',
 'HIGH',
 'If insecticide use is unavoidable, select a product registered for maize, '
     || 'rotate actives to delay resistance, follow the label exactly, observe '
     || 'the pre-harvest interval, and consult local agricultural officers.',
 'ပိုးသတ်ဆေးအသုံးပြုရန်မဖြစ်မနေလိုအပ်ပါကပြောင်းအတွက်မှတ်ပုံတင်ထားသောထုတ်ကုန်ကိုရွေးပါ; '
     || 'ခံနိုင်ရည်ကိုနှောင့်နှေးစေရန်အသုံးပြုဆေးဝါးများလှည့်ပါ; တံဆိပ်အတိုင်းတိတိကျကျလိုက်နာပါ; '
     || 'ရိတ်သိမ်းမီစောင့်ဆိုင်းချိန်ကိုလေးစားပါ; ဒေသစိုက်ပျိုးရေးအရာရှိနှင့်တိုင်ပင်ပါ။',
 'c8195a98-f4a1-558c-8cb2-478d7c46029a'),

('8daf340e-2034-5ce0-b73e-5058c9b28556', '1d4caf21-adab-5a50-a2cb-da9d96d4266b',
 'Stem borer', 'စပါးရိုးပိုး', 'PEST',
 'Deadheart in young plants; broken whorls with frass; tunnels inside stems; '
     || 'pale, under-filled ears.',
 'အပင်ငယ်တွင်အလယ်အရွက်ခြောက်သွေ့ခြင်း; အညစ်အကြေးပါသောအလယ်အတွင်းချိုးခြင်း; '
     || 'အညှာအတွင်းလမ်းကြောင်းများ; ဖြူဖျဉ်းပြီးမပြည့်သောနှာချေးများ။',
 'Destroy crop residues after harvest; avoid excess nitrogen; plant at the '
     || 'recommended time to escape peak moth flights; conserve predators.',
 'ရိတ်ပြီးနောက်သီးနှံကြွင်းကျန်များဖျက်ပါ; နိုက်တင်းအလွန်အကျွံမထည့်ရ; အဓိကလိပ်ကောင်ထွက်ချိန်ရှောင်ရန် '
     || 'အကြံပြုအချိန်တွင်စိုက်ပါ; ရန်သူများထိန်းသိမ်းပါ။',
 'Cut and destroy deadhearts early; light traps monitor adult populations; '
     || 'keep field bunds free of alternative hosts.',
 'အလယ်အရွက်ခြောက်သွေ့များကိုစောစောဖြတ်ဖျက်ပါ; အလင်းကောက်ခံမီးများကလိပ်ကောင်အရေအတွက်ကိုတိုင်းတာသည်; '
     || 'ကန်ဘောင်များတွင်အခြားအမိုးအားပေါက်ပင်မရှိစေရ။',
 'MEDIUM',
 'If insecticide use is unavoidable, select a product registered for maize, '
     || 'follow the label rate and timing exactly, observe the pre-harvest '
     || 'interval, and consult local agricultural officers first.',
 'ပိုးသတ်ဆေးအသုံးပြုရန်မဖြစ်မနေလိုအပ်ပါကပြောင်းအတွက်မှတ်ပုံတင်ထားသောထုတ်ကုန်ကိုရွေးပါ; '
     || 'တံဆိပ်ညွှန်းပမာဏနှင့်အချိန်ကိုတိတိကျကျလိုက်နာပါ; ရိတ်သိမ်းမီစောင့်ဆိုင်းချိန်ကို '
     || 'လေးစားပါ; ပထမဆုံးဒေသစိုက်ပျိုးရေးအရာရှိနှင့်တိုင်ပင်ပါ။',
 'c8195a98-f4a1-558c-8cb2-478d7c46029a'),

('65a92112-daca-5cb8-bed2-b221caa990ff', '1d4caf21-adab-5a50-a2cb-da9d96d4266b',
 'Northern leaf blight', 'မြောက်ဘက်အရွက်လျှော်ရောဂါ', 'DISEASE',
 'Long, cigar-shaped gray-green lesions on leaves; lesions join and kill leaf '
     || 'tissue; spreads in warm, humid weather with dew.',
 'အရွက်ပေါ်လိုက်ရှည်လျားသောဇီဂာကဲ့သို့အစိမ်းနို့ရောင်အနာများ; အနာများပေါင်းစုပြီးအရွက် '
     || 'တစ်ရှူးသေစေခြင်း; အအေးမိစိုထိုးနံနံနှင့်အတူဖြန့်ဖြူးသည်။',
 'Rotate with non-host crops; destroy residues; ensure good spacing and air '
     || 'movement; use resistant varieties where available; avoid wetting '
     || 'foliage late in the day.',
 'အမိုးမဟုတ်သီးနှံများနှင့်လှည့်ပါ; ကြွင်းကျန်များဖျက်ပါ; ကွာခြားမှုနှင့်လေဝင်လေထွက်ကောင်းစေပါ; '
     || 'ခံနိုင်ရည်ရှိသောမျိုးများရှိပါကအသုံးပြုပါ; နေ့ချိုးနေ့ဆုံးတွင်အရွက်ပေါ်ရေမထည့်ရ။',
 'Remove heavily infected leaves where practical; improve drainage in low spots; '
     || 'do not over-fertilize with nitrogen.',
 'ဖြစ်နိုင်ပါကပြင်းထန်စွာကူးစက်သောအရွက်များဖယ်ရှားပါ; နိမ့်သောနေရာများတွင်ရေကြောက်တိုးတက်စေပါ; '
     || 'နိုက်တင်းဖြင့်လွန်ကဲမထည့်ရ။',
 'MEDIUM',
 'Fungicides are rarely needed for this disease under good management. If an '
     || 'outbreak threatens and local guidance recommends control, use a '
     || 'registered product exactly per label and observe the pre-harvest interval.',
 'ကောင်းမွန်သောစီမံခန့်ခွဲမှုအောက်တွင်ဤရောဂါအတွက်မှိုသတ်ဆေးပုံမှန်မလိုအပ်ပါ။ ရောဂါဖြန့်ဖြူးမှုခြိမ်းခြောက်ပြီး '
     || 'ဒေသလမ်းညွှန်ချက်ကထိန်းချုပ်ရန်အကြံပြုပါကမှတ်ပုံတင်ထားသောထုတ်ကုန်ကိုတံဆိပ်အတိုင်းသုံးပြီး '
     || 'ရိတ်သိမ်းမီစောင့်ဆိုင်းချိန်ကိုလေးစားပါ။',
 'c8195a98-f4a1-558c-8cb2-478d7c46029a')
ON CONFLICT (id) DO NOTHING;
