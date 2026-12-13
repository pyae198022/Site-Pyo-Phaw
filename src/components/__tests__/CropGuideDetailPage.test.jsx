import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import CropGuideDetailPage from '../CropGuideDetailPage';

vi.mock('../../services/apiService', () => ({
  fetchCropGuide: vi.fn(),
}));

import { fetchCropGuide } from '../../services/apiService';

const detail = {
  id: '22222222-2222-5222-8222-222222222222',
  cropId: 'e6712fb2-d9bd-58f0-8e31-b9bec2d92b71',
  cropName: 'Paddy',
  title: 'စပါးစိုက်ပျိုးနည်း လမ်းညွှန်ချက်',
  description: 'မြေပြင်ဆင်ခြင်းမှ ရိတ်သိမ်းခြင်းအထိ',
  season: 'RAINY',
  regionId: null,
  regionName: null,
  difficultyLevel: 'BEGINNER',
  language: 'my',
  contentLanguage: 'MYANMAR',
  status: 'PUBLISHED',
  publishedAt: '2026-01-15T00:00:00Z',
  lastReviewedAt: null,
  stages: [
    {
      id: 's2',
      stageNumber: 2,
      stageName: 'စိုက်ပျိုးခြင်း',
      description: 'မျိုးစေ့ချခြင်း',
      recommendedDurationDays: 5,
      recommendedActions: null,
      warningNotes: null,
    },
    {
      id: 's1',
      stageNumber: 1,
      stageName: 'မြေပြင်ဆင်ခြင်း',
      description: 'ဧည့်ခံမြေတူးခြင်း',
      recommendedDurationDays: 14,
      recommendedActions: 'တူးဖော်ပြီး ချိန်ညှိပါ',
      warningNotes: 'မိုးများလျှင် ရွှေ့ဆိုင်းပါ',
    },
  ],
  calendar: [
    {
      id: 'cal1',
      activityName: 'မျိုးချခြင်း',
      season: 'RAINY',
      regionId: null,
      startMonth: 5,
      endMonth: 6,
      description: 'မိုးစပါး စိုက်ပျိုးရာသီ',
    },
  ],
  fertilizers: [
    {
      id: 'f1',
      fertilizerName: 'ယူးရီးယား',
      fertilizerType: 'NITROGEN',
      growthStage: 'အညွန့်ပေါက်စရိုက်ချိန်',
      applicationMethod: 'မြေပေါ်ဖြန့်ခြင်း',
      dosageGuidance: 'အကြံပြုပမာဏကို ဒေသစစ်ဆေးပြီးမှသုံးပါ',
      warningNotes: null,
    },
  ],
  pests: [
    {
      id: 'p1',
      name: 'ကောင်ရှည်ပိုး',
      type: 'PEST',
      severityLevel: 'MEDIUM',
      symptoms: 'အညွန့်များကိုဖျက်ဆီးသည်',
      preventionMethods: 'ပုံမှန်စစ်ဆေးခြင်း',
      treatmentMethods: 'လက်ဖြင့်ဖယ်ရှားခြင်း',
      pesticideGuidance: null,
    },
  ],
  media: [],
  sources: [
    {
      id: 'src1',
      organizationName: 'FAO',
      documentTitle: 'Rice cultivation guide',
      sourceUrl: 'https://www.fao.org/example',
      publicationYear: 2020,
      referenceNotes: null,
    },
  ],
};

describe('CropGuideDetailPage', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    fetchCropGuide.mockResolvedValue(detail);
  });

  it('renders overview, disclaimer and sources', async () => {
    render(
      <CropGuideDetailPage guideId={detail.id} onBack={() => {}} />,
    );

    expect(await screen.findByRole('heading', { level: 1, name: detail.title })).toBeInTheDocument();
    expect(
      screen.getByText('ဤလမ်းညွှန်ချက်များသည် ပညာရေးဆိုင်ရာနမူနာအကြောင်းအရာများဖြစ်ပါသည်။ သင့်ဒေသအလိုက် မြေဆီလွှာ၊ ရာသီဥတုနှင့် တရားဝင်အကြံပြုချက်များနှင့်အညီ ပြင်ဆင်အသုံးပြုရန် လိုအပ်ပါသည်။'),
    ).toBeInTheDocument();
    expect(screen.getByText('Rice cultivation guide')).toBeInTheDocument();
    expect(fetchCropGuide).toHaveBeenCalledWith(detail.id, 'my');
  });

  it('renders cultivation stages sorted by stage number', async () => {
    render(<CropGuideDetailPage guideId={detail.id} onBack={() => {}} />);

    await screen.findByText('မြေပြင်ဆင်ခြင်း');
    const stageOne = screen.getByText('မြေပြင်ဆင်ခြင်း').closest('li');
    const stageTwo = screen.getByText('စိုက်ပျိုးခြင်း').closest('li');
    expect(stageOne.compareDocumentPosition(stageTwo) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    expect(screen.getByText('တူးဖော်ပြီး ချိန်ညှိပါ')).toBeInTheDocument();
  });

  it('renders calendar month range, fertilizer and pest guidance', async () => {
    render(<CropGuideDetailPage guideId={detail.id} onBack={() => {}} />);

    await screen.findByText('မျိုးချခြင်း');
    expect(screen.getByText('မေ မှ ဇွန်')).toBeInTheDocument();
    expect(screen.getByText('ယူးရီးယား')).toBeInTheDocument();
    expect(screen.getByText('ကောင်ရှည်ပိုး')).toBeInTheDocument();
    expect(screen.getByText(/အညွန့်များကိုဖျက်ဆီးသည်/)).toBeInTheDocument();
  });

  it('calls onBack when the back button is pressed', async () => {
    const onBack = vi.fn();
    render(<CropGuideDetailPage guideId={detail.id} onBack={onBack} />);

    await screen.findByRole('heading', { level: 1, name: detail.title });
    fireEvent.click(screen.getByRole('button', { name: 'Back' }));
    expect(onBack).toHaveBeenCalledTimes(1);
  });

  it('shows an error state when the guide cannot be loaded', async () => {
    fetchCropGuide.mockRejectedValue(new Error('not found'));

    render(<CropGuideDetailPage guideId={detail.id} onBack={() => {}} />);

    expect(
      await screen.findByText('လမ်းညွှန်ချက်များ ရယူ၍မရပါ။ ခဏအကြာတွင် ပြန်ကြိုးစားပါ။'),
    ).toBeInTheDocument();
  });
});
