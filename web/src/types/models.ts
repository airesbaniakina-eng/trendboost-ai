export type AppTab = 'dashboard' | 'tools' | 'planner' | 'history' | 'pricing';

export type AiToolType = 'SCRIPT' | 'HASHTAGS' | 'IDEAS' | 'DESCRIPTION';

export type ContentPlatform = 'TIKTOK' | 'YOUTUBE_SHORTS' | 'INSTAGRAM_REELS';

export type ContentLanguage = 'FR' | 'EN';

export type PostStatus = 'IDEA' | 'SCRIPTED' | 'PUBLISHED';

export type CalendarViewMode = 'WEEK' | 'MONTH';

export interface GeneratedContent {
  id: string;
  toolType: AiToolType;
  platform: ContentPlatform;
  title: string;
  topic: string;
  output: string;
  tone: string;
  language: ContentLanguage;
  favorite: boolean;
  isDemoSample: boolean;
  createdAt: string;
}

export interface PlannedPost {
  id: string;
  title: string;
  platform: ContentPlatform;
  scheduledDate: string; // YYYY-MM-DD
  scheduledTime: string; // HH:mm or ''
  status: PostStatus;
  notes: string;
  updatedAt: string;
}

export interface WeeklyStrategySuggestion {
  id: string;
  dayIndex: number;
  dayLabel: string;
  isoDate: string;
  time: string;
  platform: ContentPlatform;
  title: string;
  description: string;
  hook: string;
}

export interface PlannerPrefill {
  title: string;
  platform: ContentPlatform;
  notes: string;
}

export interface AiGenerationResult {
  toolType: AiToolType;
  topic: string;
  platform: ContentPlatform;
  tone: string;
  duration: string;
  language: ContentLanguage;
  text: string;
  isDemoSample: boolean;
  batchNumber: number;
}

export const AI_TOOL_META: Record<
  AiToolType,
  {
    shortName: string;
    shortNameEn: string;
    displayName: string;
    displayNameEn: string;
    description: string;
    descriptionEn: string;
    placeholder: string;
    placeholderEn: string;
    tip: string;
    tipEn: string;
    accent: string;
    container: string;
  }
> = {
  SCRIPT: {
    shortName: 'Script',
    shortNameEn: 'Script',
    displayName: 'Script TikTok, Shorts & Reels',
    displayNameEn: 'AI Video Script Generator',
    description: 'Générez un script original avec hook percutant (0–3s), contenu principal et appel à l’action.',
    descriptionEn: 'Generate an original script with a strong hook (0–3s), main content, and call to action.',
    placeholder: 'Ex : 3 erreurs que font tous les débutants en montage vidéo',
    placeholderEn: 'E.g. 3 editing mistakes every beginner makes',
    tip: 'Précisez votre sujet et votre public cible pour obtenir un hook irrésistible.',
    tipEn: 'Share your topic and target audience for a stronger opening hook.',
    accent: '#38BDF8',
    container: '#102A54'
  },
  HASHTAGS: {
    shortName: 'Hashtags',
    shortNameEn: 'Hashtags',
    displayName: 'Générateur de Hashtags',
    displayNameEn: 'AI Hashtag Generator',
    description: 'Générez 20 hashtags pertinents classés en Populaires, De niche et Descriptifs.',
    descriptionEn: 'Generate 20 relevant hashtags organized into Popular, Niche, and Descriptive categories.',
    placeholder: 'Ex : Recette healthy rapide pour étudiants pressés',
    placeholderEn: 'E.g. Quick healthy recipes for busy students',
    tip: 'Touchez un hashtag pour le copier seul, ou utilisez « Copier tout » pour les 20 tags.',
    tipEn: 'Tap any hashtag to copy it individually, or use Copy All for all 20 tags.',
    accent: '#A855F7',
    container: '#2B184B'
  },
  IDEAS: {
    shortName: 'Idées',
    shortNameEn: 'Ideas',
    displayName: 'Idées de Vidéos Virales',
    displayNameEn: 'Viral Video Ideas Generator',
    description: 'Obtenez 10 idées originales avec titre, description, hook d’ouverture et format recommandé.',
    descriptionEn: 'Get 10 original video ideas with title, description, opening hook, and recommended format.',
    placeholder: 'Ex : Finance personnelle pour jeunes actifs en France',
    placeholderEn: 'E.g. Personal finance tips for young professionals',
    tip: 'Indiquez une niche précise pour des idées prêtes à filmer avec un fort potentiel de vues.',
    tipEn: 'Enter a specific niche to get 10 ready-to-film viral concepts.',
    accent: '#3B82F6',
    container: '#102A54'
  },
  DESCRIPTION: {
    shortName: 'Description',
    shortNameEn: 'Description',
    displayName: 'Descriptions SEO & Légendes',
    displayNameEn: 'AI Description Generator',
    description: 'Générez 5 descriptions différentes avec accroche, corps du texte, CTA et hashtags.',
    descriptionEn: 'Generate 5 engaging descriptions with opening line, body, call to action, and hashtags.',
    placeholder: 'Ex : Tutoriel rapide pour améliorer l’éclairage avec un smartphone',
    placeholderEn: 'E.g. Quick tutorial showing how to get cinematic lighting with a phone',
    tip: 'Décrivez ce qui se passe dans la vidéo et le bénéfice clé pour des légendes prêtes à publier.',
    tipEn: 'Briefly describe your video and main takeaway for ready-to-post captions.',
    accent: '#10B981',
    container: '#063427'
  }
};

export const PLATFORM_META: Record<
  ContentPlatform,
  {
    displayName: string;
    hashtagLabel: string;
    descriptionLabel: string;
    shortLabel: string;
    accent: string;
    container: string;
  }
> = {
  TIKTOK: {
    displayName: 'TikTok',
    hashtagLabel: 'TikTok',
    descriptionLabel: 'TikTok',
    shortLabel: 'TikTok',
    accent: '#38BDF8',
    container: '#102A54'
  },
  YOUTUBE_SHORTS: {
    displayName: 'YouTube Shorts',
    hashtagLabel: 'YouTube',
    descriptionLabel: 'YouTube Shorts',
    shortLabel: 'Shorts',
    accent: '#FB7185',
    container: '#4C1120'
  },
  INSTAGRAM_REELS: {
    displayName: 'Instagram Reels',
    hashtagLabel: 'Instagram',
    descriptionLabel: 'Instagram',
    shortLabel: 'Reels',
    accent: '#A855F7',
    container: '#2B184B'
  }
};

export const STATUS_META: Record<
  PostStatus,
  { label: string; bg: string; color: string; next: PostStatus }
> = {
  IDEA: { label: 'Planifié', bg: '#3B2506', color: '#F59E0B', next: 'SCRIPTED' },
  SCRIPTED: { label: 'Prêt', bg: '#102A54', color: '#38BDF8', next: 'PUBLISHED' },
  PUBLISHED: { label: 'Publié', bg: '#063427', color: '#10B981', next: 'IDEA' }
};

export const TONE_OPTIONS_FR = ['Dynamique', 'Éducatif', 'Humoristique', 'Inspirant', 'Storytelling'];
export const TONE_OPTIONS_EN = ['Dynamic', 'Educational', 'Funny', 'Inspiring', 'Storytelling'];
export const DURATION_OPTIONS = ['15 sec', '30 sec', '45 sec', '60 sec'];
