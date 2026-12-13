import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import CropGuidesPage, { GuidesCardPreview } from '../CropGuidesPage';

vi.mock('../../services/apiService', () => ({
  fetchCropGuides: vi.fn(),
  fetchCrops: vi.fn(),
  fetchMyCrops: vi.fn(),
  fetchRegions: vi.fn(),
}));

import { fetchCropGuides, fetchCrops, fetchMyCrops, fetchRegions } from '../../services/apiService';

const guide = {
  id: '11111111-1111-5111-8111-111111111111',
  cropId: 'e6712fb2-d9bd-58f0-8e31-b9bec2d92b71',
  cropName: 'Paddy',
  title: 'စပါးစိုက်ပျိုးနည်း လမ်းညွှန်ချက်',
  description: 'မြေပြင်ဆင်ခြင်းမှ ရိတ်သိမ်းခြင်းအထိ',
  season: 'RAINY',
  regionId: null,
  regionName: null,
  difficultyLevel: 'BEGINNER',
  contentLanguage: 'MYANMAR',
  publishedAt: '2026-01-15T00:00:00Z',
  lastReviewedAt: null,
};

const pagedResponse = {
  items: [guide],
  page: 0,
  size: 10,
  totalElements: 1,
  totalPages: 1,
};

describe('CropGuidesPage', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    fetchCropGuides.mockResolvedValue(pagedResponse);
    fetchCrops.mockResolvedValue([]);
    fetchRegions.mockResolvedValue([]);
    fetchMyCrops.mockResolvedValue([]);
  });

  it('renders published guides with crop filter options', async () => {
    render(<CropGuidesPage onOpenGuide={() => {}} />);

    expect(await screen.findByText(guide.title)).toBeInTheDocument();
    expect(screen.getAllByRole('combobox')).toHaveLength(3);
    expect(fetchCropGuides).toHaveBeenCalledWith(
      expect.objectContaining({ page: 0, size: 10, lang: 'my' }),
    );
  });

  it('opens guide detail with the guide id', async () => {
    const onOpenGuide = vi.fn();
    render(<CropGuidesPage onOpenGuide={onOpenGuide} />);

    const viewButton = await screen.findByRole('button', { name: /လမ်းညွှန်ကြည့်ရန်/ });
    fireEvent.click(viewButton);

    expect(onOpenGuide).toHaveBeenCalledWith(guide.id);
  });

  it('shows empty state when no guides are published', async () => {
    fetchCropGuides.mockResolvedValue({ items: [], page: 0, size: 10, totalElements: 0, totalPages: 0 });

    render(<CropGuidesPage onOpenGuide={() => {}} />);

    expect(
      await screen.findByText('ဖော်ပြထားသော စိုက်ပျိုးရေးလမ်းညွှန်ချက်များ မရှိသေးပါ။'),
    ).toBeInTheDocument();
  });

  it('shows an error message when loading fails', async () => {
    fetchCropGuides.mockRejectedValue(new Error('network down'));

    render(<CropGuidesPage onOpenGuide={() => {}} />);

    expect(
      await screen.findByText('လမ်းညွှန်ချက်များ ရယူ၍မရပါ။ ခဏအကြာတွင် ပြန်ကြိုးစားပါ။'),
    ).toBeInTheDocument();
  });

  it('debounces search input into the list query', async () => {
    render(<CropGuidesPage onOpenGuide={() => {}} />);

    await screen.findByText(guide.title);
    const callsAfterMount = fetchCropGuides.mock.calls.length;

    fireEvent.change(screen.getByPlaceholderText('သီးနှံ သို့မဟုတ် လမ်းညွှန်ချက် ရှာရန်'), {
      target: { value: 'စပါး' },
    });

    await waitFor(() => {
      expect(fetchCropGuides.mock.calls.length).toBeGreaterThan(callsAfterMount);
    });
    expect(fetchCropGuides).toHaveBeenLastCalledWith(
      expect.objectContaining({ search: 'စပါး' }),
    );
  });

  it('shows my crops chips and guides for my crops when available', async () => {
    fetchMyCrops.mockResolvedValue([
      { cropId: 'crop-1', name: 'Paddy', planted: true, profileCrop: false },
      { cropId: 'crop-2', name: 'My Bean', planted: false, profileCrop: true },
    ]);

    render(<CropGuidesPage onOpenGuide={() => {}} />);

    expect(await screen.findByText('ကျွန်ုပ်၏ သီးနှံများ')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Paddy/ })).toBeInTheDocument();
    expect(screen.getByText('စိုက်ပျိုးနေသည်')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /My Bean/ })).toBeInTheDocument();
    expect(screen.getByText('ပရိုဖိုင်')).toBeInTheDocument();

    // The personalized section fetches guides restricted to my crop ids.
    expect(
      await screen.findByText('ကျွန်ုပ်၏ သီးနှံအတွက် လမ်းညွှန်များ'),
    ).toBeInTheDocument();
    expect(fetchCropGuides).toHaveBeenCalledWith(
      expect.objectContaining({ cropIds: ['crop-1', 'crop-2'], size: 50 }),
    );

    // Clicking a chip filters the main list to that crop; the clear chip resets.
    fireEvent.click(screen.getByRole('button', { name: /Paddy/ }));
    await waitFor(() => {
      expect(fetchCropGuides).toHaveBeenLastCalledWith(
        expect.objectContaining({ cropId: 'crop-1' }),
      );
    });

    fireEvent.click(screen.getByRole('button', { name: /သီးနှံအားလုံး/ }));
    await waitFor(() => {
      expect(fetchCropGuides).toHaveBeenLastCalledWith(
        expect.objectContaining({ cropId: '' }),
      );
    });
  });

  it('hides personalization sections when the farmer has no crops', async () => {
    render(<CropGuidesPage onOpenGuide={() => {}} />);

    expect(await screen.findByText(guide.title)).toBeInTheDocument();
    expect(screen.queryByText('ကျွန်ုပ်၏ သီးနှံများ')).not.toBeInTheDocument();
    expect(screen.queryByText('ကျွန်ုပ်၏ သီးနှံအတွက် လမ်းညွှန်များ')).not.toBeInTheDocument();
    expect(fetchCropGuides).not.toHaveBeenCalledWith(
      expect.objectContaining({ cropIds: expect.anything() }),
    );
  });
});

describe('GuidesCardPreview', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    fetchCropGuides.mockResolvedValue(pagedResponse);
  });

  it('shows guide titles and navigates to the guides page', async () => {
    const onNavigate = vi.fn();
    render(<GuidesCardPreview onNavigate={onNavigate} />);

    expect(await screen.findByText(guide.title)).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'အားလုံးကြည့်ရန်' }));
    expect(onNavigate).toHaveBeenCalledWith('cropGuides');
  });
});
