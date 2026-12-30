import {
  type AiToolType,
  type ContentLanguage,
  type ContentPlatform,
  PLATFORM_META,
  type GeneratedContent,
  type PlannedPost,
  type WeeklyStrategySuggestion
} from '../types/models.ts';
import { dayLabelForIndex, offsetDateIso, startOfWeekIso, todayIso } from './calendarUtils.ts';

function slugTag(raw: string): string {
  return raw
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-zA-Z0-9\s]/g, ' ')
    .split(/\s+/)
    .filter((w) => w.length >= 2)
    .slice(0, 3)
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1).toLowerCase())
    .join('');
}

function tokenizeWords(raw: string): string[] {
  return raw
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-zA-Z0-9\s]/g, ' ')
    .split(/\s+/)
    .filter((w) => w.length >= 3 && !['les', 'des', 'une', 'pour', 'avec', 'dans', 'sur', 'the', 'and', 'for', 'with'].includes(w.toLowerCase()));
}

export function generateDemoOutput(params: {
  toolType: AiToolType;
  topic: string;
  platform: ContentPlatform;
  tone: string;
  duration: string;
  language: ContentLanguage;
  batchNumber?: number;
}): string {
  const { toolType, platform, tone, duration, language } = params;
  const batch = params.batchNumber ?? 1;
  const cleanTopic = params.topic.trim() || (language === 'EN' ? '3 beginner video tips' : '3 astuces vidéo débutant');
  const pName = PLATFORM_META[platform].displayName;

  if (toolType === 'SCRIPT') {
    if (language === 'EN') {
      return `CATCHY TITLE
Stop making this mistake with ${cleanTopic}

OPENING HOOK (0–3s)
(Close-up, fast zoom) "If you're still struggling with ${cleanTopic}, this ${duration} fix changes everything."

MAIN CONTENT
(3–12s) Mistake #1: skipping the first 3-second visual payoff. Show the result right away.
(12–22s) Step #2: keep one clear takeaway per beat and match your ${tone.toLowerCase()} pace on ${pName}.
(22–${duration.replace(/\D/g, '') || '30'}s) Step #3: finish with a concrete before/after so viewers immediately save your video.

EDITING TIPS
- Cut every micro-pause to maintain tight ${pName} retention.
- Add bold centered captions highlighting 1–2 power words per line.
- Switch framing slightly every 4–5 seconds for visual momentum.

CALL TO ACTION
"Save this so you don't forget it on your next shoot, and comment 'GO' for part 2!"

—
Demo Mode • Local sample generated offline (no API key or paid service required).`;
    }
    return `TITRE ACCROCHEUR
L’erreur que presque tout le monde fait avec ${cleanTopic}

HOOK (0–3s)
(Gros plan, zoom rapide) « Si tu bloques encore sur ${cleanTopic}, cette méthode de ${duration} va tout changer. »

CONTENU PRINCIPAL
(3–12s) Erreur n°1 : garder la meilleure info pour la fin. Montre le résultat concret dès les 2 premières secondes.
(12–22s) Étape n°2 : garde un ton ${tone.toLowerCase()} et une seule idée claire par plan pour capter l’audience ${pName}.
(22–${duration.replace(/\D/g, '') || '30'}s) Étape n°3 : termine par un avant/après visuel que les spectateurs auront envie d’enregistrer.

CONSEILS DE MONTAGE
- Coupe tous les silences pour garder un rythme dynamique sur ${pName}.
- Ajoute des sous-titres contrastés au centre en mettant 1 à 2 mots clés en couleur.
- Change légèrement de cadrage toutes les 4 à 5 secondes.

CALL TO ACTION
« Enregistre cette vidéo pour ton prochain tournage et commente « SUITE » si tu veux la partie 2 ! »

—
Mode Démo • Exemple local généré hors ligne (aucune clé API ni service payant requis).`;
  }

  if (toolType === 'HASHTAGS') {
    const words = tokenizeWords(cleanTopic);
    const core = slugTag(cleanTopic) || (language === 'EN' ? 'CreatorTips' : 'AstucesCreateur');
    const w1 = slugTag(words[0] ?? (language === 'EN' ? 'Video' : 'Video'));
    const w2 = slugTag(words[1] ?? (language === 'EN' ? 'Growth' : 'Croissance'));

    const platformTag =
      platform === 'TIKTOK' ? '#TikTok' : platform === 'YOUTUBE_SHORTS' ? '#YouTubeShorts' : '#InstagramReels';

    const popular =
      language === 'EN'
        ? ['#Viral', '#Trending', '#ForYou', platformTag, '#ContentCreator', '#ShortFormVideo', '#Explore']
        : ['#PourToi', '#Viral', '#Tendance', platformTag, '#CreateurDeContenu', '#VideoCourte', '#Decouvrir'];

    const niche =
      language === 'EN'
        ? [
            `#${core}`,
            `#${w1}Tips`,
            `#${w2}Strategy`,
            `#${core}Guide`,
            `#Learn${w1}`,
            `#${w1}Hacks`,
            `#${core}2026`
          ]
        : [
            `#${core}`,
            `#Astuce${w1}`,
            `#Conseil${w2}`,
            `#Guide${core}`,
            `#Apprendre${w1}`,
            `#${w1}Facile`,
            `#${core}2026`
          ];

    const descriptive =
      language === 'EN'
        ? [
            `#${w1}Tutorial`,
            '#BeginnerFriendly',
            '#QuickTips',
            '#DailyContent',
            '#StepByStep',
            '#CreatorWorkflow'
          ]
        : [
            `#Tuto${w1}`,
            '#Debutant',
            '#ConseilRapide',
            '#ContenuDuJour',
            '#MethodeSimple',
            '#CreateurFrance'
          ];

    // Ensure 20 strictly unique tags
    const allSeen = new Set<string>();
    const dedupe = (list: string[], prefix: string): string[] => {
      const out: string[] = [];
      for (const raw of list) {
        let candidate = raw;
        let idx = 2;
        while (allSeen.has(candidate.toLowerCase())) {
          candidate = `${prefix}${idx++}`;
        }
        allSeen.add(candidate.toLowerCase());
        out.push(candidate);
      }
      return out;
    };

    const popFinal = dedupe(popular, '#Trend');
    const nicheFinal = dedupe(niche, '#NicheTag');
    const descFinal = dedupe(descriptive, '#StyleTag');

    if (language === 'EN') {
      return `POPULAR HASHTAGS (7 hashtags)
${popFinal.join(' ')}

NICHE HASHTAGS (7 hashtags)
${nicheFinal.join(' ')}

DESCRIPTIVE HASHTAGS (6 hashtags)
${descFinal.join(' ')}

ALGORITHM TIP
Mix 2 broad tags, 3 niche tags, and 2 descriptive tags on ${PLATFORM_META[platform].hashtagLabel} to help the algorithm classify your video quickly.

—
Demo Mode • Local sample generated offline (20 unique hashtags, zero API key required).`;
    }

    return `HASHTAGS POPULAIRES (7 hashtags)
${popFinal.join(' ')}

HASHTAGS DE NICHE (7 hashtags)
${nicheFinal.join(' ')}

HASHTAGS DESCRIPTIFS (6 hashtags)
${descFinal.join(' ')}

ASTUCE ALGORITHME
Combine 2 hashtags populaires, 3 de niche et 2 descriptifs sur ${PLATFORM_META[platform].hashtagLabel} pour cibler rapidement la bonne audience.

—
Mode Démo • Exemple local généré hors ligne (20 hashtags uniques, aucune clé API requise).`;
  }

  if (toolType === 'IDEAS') {
    const startIdx = (batch - 1) * 10;
    const anglesFr = [
      ['3 erreurs fatales', 'Face cam dynamique (30s)'],
      ['La méthode en 60 secondes', 'Tutoriel étapes numérotées (45s)'],
      ['Avant / Après spectaculaire', 'Transition rythmée (20s)'],
      ['Ce que personne ne te dit', 'Storytelling court (45s)'],
      ['Le défi 7 jours', 'Journal de progression (40s)'],
      ['Mon outil secret gratuit', 'Démo écran + voix off (30s)'],
      ['Répondre au commentaire critique', 'Réponse directe (35s)'],
      ['Top 3 habitudes simples', 'Liste rapide avec texte (25s)'],
      ['Pourquoi 90 % abandonnent', 'Accroche provocante (40s)'],
      ['Routine express pour débutant', 'POV immersif (30s)'],
      ['Comparatif rapide : A vs B', 'Écran partagé (35s)'],
      ['Le mythe à déconstruire', 'Débat constructif (45s)']
    ];
    const anglesEn = [
      ['3 mistakes beginners make', 'Direct-to-camera (30s)'],
      ['The 60-second blueprint', 'Numbered step-by-step (45s)'],
      ['Unreal before & after', 'Fast transition edit (20s)'],
      ['What nobody tells you', 'Short storytelling (45s)'],
      ['The 7-day challenge', 'Progress recap (40s)'],
      ['My favorite free shortcut', 'Screen demo + voiceover (30s)'],
      ['Replying to a tough question', 'Comment reply (35s)'],
      ['Top 3 habits that compound', 'Fast text-on-screen list (25s)'],
      ['Why most people quit early', 'Pattern-interrupt hook (40s)'],
      ['Beginner-friendly quick win', 'POV walkthrough (30s)'],
      ['Honest comparison: A vs B', 'Split-screen breakdown (35s)'],
      ['One myth worth busting', 'Myth-busting format (45s)']
    ];

    const list = Array.from({ length: 10 }, (_, i) => {
      const idx = (startIdx + i) % 12;
      if (language === 'EN') {
        const [angle, fmt] = anglesEn[idx];
        return `IDEA ${i + 1}
TITLE: ${angle} in ${cleanTopic}${batch > 1 ? ` (Vol. ${batch})` : ''}
DESCRIPTION: Break down a practical, high-value tip about ${cleanTopic} tailored for ${pName} viewers who want quick results.
HOOK: "Stop scrolling — here is ${angle.toLowerCase()} for ${cleanTopic} that actually works."
FORMAT: ${fmt} • ${tone} tone`;
      }
      const [angle, fmt] = anglesFr[idx];
      return `IDÉE ${i + 1}
TITRE : ${angle} dans ${cleanTopic}${batch > 1 ? ` (Série ${batch})` : ''}
DESCRIPTION : Partage un conseil concret et immédiatement applicable sur ${cleanTopic}, pensé pour capter l’attention sur ${pName}.
HOOK : « Arrête de scroller : voici ${angle.toLowerCase()} sur ${cleanTopic} que j’aurais aimé connaître plus tôt. »
FORMAT : ${fmt} • Ton ${tone.toLowerCase()}`;
    }).join('\n\n');

    const foot =
      language === 'EN'
        ? `—\nDemo Mode • Batch #${batch} generated locally (10 ideas, zero API key required).`
        : `—\nMode Démo • Série n°${batch} générée localement (10 idées, aucune clé API requise).`;

    return `${list}\n\n${foot}`;
  }

  // DESCRIPTION (5 versions)
  const coreTag = `#${slugTag(cleanTopic) || 'Createur'}`;
  const stylesFr = ['Courte & punchy', 'Éducative & SEO', 'Storytelling', 'Question & curiosité', 'Directe & action'];
  const stylesEn = ['Short & punchy', 'Educational & SEO', 'Storytelling', 'Curiosity & question', 'Bold & actionable'];
  const variant = batch > 1 ? (language === 'EN' ? ` (v${batch})` : ` (variante ${batch})`) : '';

  const blocks = Array.from({ length: 5 }, (_, i) => {
    if (language === 'EN') {
      return `DESCRIPTION ${i + 1}
STYLE: ${stylesEn[i]}${variant}
OPENING: ${i % 2 === 0 ? `This simple shift with ${cleanTopic} saves hours.` : `What would you change first about ${cleanTopic}?`}
BODY: Here is a clear breakdown designed for ${PLATFORM_META[platform].descriptionLabel}. Save the steps so you can test them on your very next video and keep your ${tone.toLowerCase()} voice.
CTA: ${i === 3 ? 'Drop your answer below and follow for daily ideas!' : 'Save this post and share it with a creator friend!'}
HASHTAGS: ${coreTag} #ContentCreator #ShortVideo #CreatorTips #Growth`;
    }
    return `DESCRIPTION ${i + 1}
STYLE: ${stylesFr[i]}${variant}
ACCROCHE: ${i % 2 === 0 ? `Cette astuce simple sur ${cleanTopic} fait toute la différence.` : `Et toi, par quoi commencerais-tu avec ${cleanTopic} ?`}
CORPS: Voici une approche claire pensée pour ${PLATFORM_META[platform].descriptionLabel}. Garde ces étapes sous la main pour ta prochaine vidéo avec un ton ${tone.toLowerCase()}.
CTA: ${i === 3 ? 'Dis-le-moi en commentaire et abonne-toi pour plus d’idées !' : 'Enregistre cette vidéo et partage-la à un ami créateur !'}
HASHTAGS: ${coreTag} #CreateurDeContenu #VideoCourte #Astuces #Croissance`;
  }).join('\n\n');

  const descFoot =
    language === 'EN'
      ? `—\nDemo Mode • 5 local descriptions (zero API key or paid service required).`
      : `—\nMode Démo • 5 descriptions locales (aucune clé API ni service payant requis).`;

  return `${blocks}\n\n${descFoot}`;
}

export function generateDemoWeeklyStrategy(
  niche: string,
  weekStartIso: string,
  language: ContentLanguage
): WeeklyStrategySuggestion[] {
  const clean = niche.trim() || (language === 'EN' ? 'Short-form video tips' : 'Création de contenu');
  const monday = startOfWeekIso(weekStartIso);
  const platforms: ContentPlatform[] = [
    'TIKTOK',
    'YOUTUBE_SHORTS',
    'INSTAGRAM_REELS',
    'TIKTOK',
    'YOUTUBE_SHORTS',
    'INSTAGRAM_REELS',
    'TIKTOK'
  ];
  const times = ['18:30', '12:15', '19:00', '18:00', '17:30', '11:30', '19:30'];
  const titlesFr = [
    `3 erreurs qui freinent votre progression en ${clean}`,
    `Tutoriel rapide : maîtriser la base de ${clean}`,
    `Coulisses & avant/après : mon approche ${clean}`,
    `L’outil gratuit indispensable pour ${clean}`,
    `Réponse à une question fréquente sur ${clean}`,
    `Checklist du week-end spécial ${clean}`,
    `Bilan de la semaine & défi ${clean}`
  ];
  const titlesEn = [
    `3 mistakes slowing down your ${clean} growth`,
    `Quick tutorial: mastering the basics of ${clean}`,
    `Behind the scenes & before/after in ${clean}`,
    `The free shortcut I use for ${clean}`,
    `Answering the #1 beginner question about ${clean}`,
    `Weekend checklist for better ${clean}`,
    `Weekly recap & next 7-day ${clean} challenge`
  ];

  return Array.from({ length: 7 }, (_, i) => ({
    id: `strat_${monday}_${i}`,
    dayIndex: i,
    dayLabel: dayLabelForIndex(i, language),
    isoDate: offsetDateIso(monday, i),
    time: times[i],
    platform: platforms[i],
    title: language === 'EN' ? titlesEn[i] : titlesFr[i],
    description:
      language === 'EN'
        ? `Publish on ${PLATFORM_META[platforms[i]].displayName} with a strong 3-second visual hook and clear CTA.`
        : `Publication ciblée ${PLATFORM_META[platforms[i]].displayName} avec accroche visuelle dès 3s et appel à l’action clair.`,
    hook:
      language === 'EN'
        ? `"If you care about ${clean}, stop skipping this step."`
        : `« Si tu veux progresser en ${clean}, arrête de sauter cette étape. »`
  }));
}

export function initialDemoContents(): GeneratedContent[] {
  const now = new Date();
  const ago = (hours: number) => new Date(now.getTime() - hours * 3600_000).toISOString();

  return [
    {
      id: 'demo_content_1',
      toolType: 'SCRIPT',
      platform: 'TIKTOK',
      title: 'Script • 3 erreurs de montage débutant',
      topic: '3 erreurs de montage débutant',
      output: generateDemoOutput({
        toolType: 'SCRIPT',
        topic: '3 erreurs de montage débutant',
        platform: 'TIKTOK',
        tone: 'Dynamique',
        duration: '30 sec',
        language: 'FR'
      }),
      tone: 'Dynamique',
      language: 'FR',
      favorite: true,
      isDemoSample: true,
      createdAt: ago(2)
    },
    {
      id: 'demo_content_2',
      toolType: 'HASHTAGS',
      platform: 'INSTAGRAM_REELS',
      title: 'Hashtags • Fitness maison débutant',
      topic: 'Fitness maison débutant',
      output: generateDemoOutput({
        toolType: 'HASHTAGS',
        topic: 'Fitness maison débutant',
        platform: 'INSTAGRAM_REELS',
        tone: 'Dynamique',
        duration: '30 sec',
        language: 'FR'
      }),
      tone: 'Dynamique',
      language: 'FR',
      favorite: false,
      isDemoSample: true,
      createdAt: ago(8)
    },
    {
      id: 'demo_content_3',
      toolType: 'IDEAS',
      platform: 'YOUTUBE_SHORTS',
      title: 'Idées • Finance jeunes actifs',
      topic: 'Finance jeunes actifs',
      output: generateDemoOutput({
        toolType: 'IDEAS',
        topic: 'Finance jeunes actifs',
        platform: 'YOUTUBE_SHORTS',
        tone: 'Éducatif',
        duration: '45 sec',
        language: 'FR'
      }),
      tone: 'Éducatif',
      language: 'FR',
      favorite: true,
      isDemoSample: true,
      createdAt: ago(24)
    },
    {
      id: 'demo_content_4',
      toolType: 'DESCRIPTION',
      platform: 'TIKTOK',
      title: 'Description • Tutoriel éclairage smartphone',
      topic: 'Tutoriel éclairage smartphone',
      output: generateDemoOutput({
        toolType: 'DESCRIPTION',
        topic: 'Tutoriel éclairage smartphone',
        platform: 'TIKTOK',
        tone: 'Dynamique',
        duration: '30 sec',
        language: 'FR'
      }),
      tone: 'Dynamique',
      language: 'FR',
      favorite: false,
      isDemoSample: true,
      createdAt: ago(48)
    }
  ];
}

export function initialDemoPlannedPosts(): PlannedPost[] {
  const today = todayIso();
  const stamp = new Date().toISOString();

  return [
    {
      id: 'demo_post_1',
      title: '3 erreurs montage qui tuent ta rétention',
      platform: 'TIKTOK',
      scheduledDate: today,
      scheduledTime: '18:30',
      status: 'SCRIPTED',
      notes: 'Hook rapide + sous-titres contrastés au centre.',
      updatedAt: stamp
    },
    {
      id: 'demo_post_2',
      title: 'Routine productivité matin en 45s',
      platform: 'YOUTUBE_SHORTS',
      scheduledDate: offsetDateIso(today, 1),
      scheduledTime: '12:15',
      status: 'IDEA',
      notes: 'Format face cam + liste numérotée.',
      updatedAt: stamp
    },
    {
      id: 'demo_post_3',
      title: 'Éclairage smartphone cinématique',
      platform: 'INSTAGRAM_REELS',
      scheduledDate: offsetDateIso(today, 2),
      scheduledTime: '19:00',
      status: 'SCRIPTED',
      notes: 'Montrer le avant/après dès la seconde 1.',
      updatedAt: stamp
    },
    {
      id: 'demo_post_4',
      title: 'Outil gratuit de sous-titres rapides',
      platform: 'TIKTOK',
      scheduledDate: offsetDateIso(today, -1),
      scheduledTime: '18:00',
      status: 'PUBLISHED',
      notes: 'Publié — répondre aux commentaires pendant 1h.',
      updatedAt: stamp
    },
    {
      id: 'demo_post_5',
      title: 'Top 5 hashtags pour décoller en 2026',
      platform: 'YOUTUBE_SHORTS',
      scheduledDate: offsetDateIso(today, 4),
      scheduledTime: '17:30',
      status: 'IDEA',
      notes: 'Tester un hook question.',
      updatedAt: stamp
    },
    {
      id: 'demo_post_6',
      title: 'Bilan créateur de la semaine',
      platform: 'INSTAGRAM_REELS',
      scheduledDate: offsetDateIso(today, 5),
      scheduledTime: '11:30',
      status: 'IDEA',
      notes: 'Partager 1 réussite + 1 leçon apprise.',
      updatedAt: stamp
    }
  ];
}
