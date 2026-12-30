import { useEffect, useState } from 'react';
import { Footer } from '../components/Footer.tsx';
import {
  BookmarkIcon,
  CalendarIcon,
  CheckIcon,
  CopyIcon,
  RefreshIcon,
  ReplayIcon,
  SparklesIcon
} from '../components/Icons.tsx';
import { ToolResultView } from '../components/ToolResults.tsx';
import { ErrorBanner, LoadingSkeleton, StatusPill, ToolIcon } from '../components/UiPrimitives.tsx';
import { generateDemoOutput } from '../data/demoData.ts';
import {
  AI_TOOL_META,
  type AiGenerationResult,
  type AiToolType,
  type ContentLanguage,
  type ContentPlatform,
  DURATION_OPTIONS,
  PLATFORM_META,
  type PlannerPrefill,
  TONE_OPTIONS_EN,
  TONE_OPTIONS_FR
} from '../types/models.ts';

const TOOLS: AiToolType[] = ['SCRIPT', 'HASHTAGS', 'IDEAS', 'DESCRIPTION'];
const PLATFORMS: ContentPlatform[] = ['TIKTOK', 'YOUTUBE_SHORTS', 'INSTAGRAM_REELS'];

const EXAMPLES: Record<AiToolType, Record<ContentLanguage, string[]>> = {
  SCRIPT: {
    FR: ['3 erreurs de montage débutant', 'Productivité matin en 30s', 'Éclairage smartphone simple'],
    EN: ['3 beginner editing mistakes', '30s morning focus routine', 'Phone cinematic lighting']
  },
  HASHTAGS: {
    FR: ['Recette healthy étudiant', 'Fitness maison débutant', 'Voyage petit budget'],
    EN: ['Quick healthy meal prep', 'Beginner home workout', 'Budget solo travel']
  },
  IDEAS: {
    FR: ['Finance jeunes actifs', 'Photographie urbaine', 'Apprendre l’anglais vite'],
    EN: ['Personal finance for Gen Z', 'Street photography tips', 'Learn French fast']
  },
  DESCRIPTION: {
    FR: ['Tutoriel montage CapCut rapide', 'Routine sport sans matériel', 'Astuce Excel gain de temps'],
    EN: ['Fast CapCut editing trick', 'No-equipment home workout', 'Excel shortcut for work']
  }
};

export function AiToolsScreen({
  selectedTool,
  onSelectTool,
  reusePayload,
  reuseEventId,
  onSaveToHistory,
  onSendToPlanner,
  onCopyText,
  onOpenPricing
}: {
  selectedTool: AiToolType;
  onSelectTool: (tool: AiToolType) => void;
  reusePayload: {
    toolType: AiToolType;
    topic: string;
    platform: ContentPlatform;
    language: ContentLanguage;
    tone: string;
  } | null;
  reuseEventId: number;
  onSaveToHistory: (result: AiGenerationResult) => void;
  onSendToPlanner: (prefill: PlannerPrefill) => void;
  onCopyText: (text: string, message: string) => void;
  onOpenPricing: () => void;
}) {
  const [topic, setTopic] = useState('');
  const [platform, setPlatform] = useState<ContentPlatform>('TIKTOK');
  const [language, setLanguage] = useState<ContentLanguage>('FR');
  const [tone, setTone] = useState(TONE_OPTIONS_FR[0]);
  const [duration, setDuration] = useState(DURATION_OPTIONS[1]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [result, setResult] = useState<AiGenerationResult | null>(null);
  const [savedThisResult, setSavedThisResult] = useState(false);
  const [copiedAll, setCopiedAll] = useState(false);

  useEffect(() => {
    if (reuseEventId === 0 || !reusePayload) return;
    setTopic(reusePayload.topic);
    setPlatform(reusePayload.platform);
    setLanguage(reusePayload.language);
    const availableTones = reusePayload.language === 'EN' ? TONE_OPTIONS_EN : TONE_OPTIONS_FR;
    setTone(availableTones.includes(reusePayload.tone) ? reusePayload.tone : availableTones[0]);
    setError(null);
    setResult(null);
    setSavedThisResult(false);
  }, [reuseEventId, reusePayload]);

  const meta = AI_TOOL_META[selectedTool];
  const tones = language === 'EN' ? TONE_OPTIONS_EN : TONE_OPTIONS_FR;

  const handleLanguageChange = (nextLang: ContentLanguage) => {
    setLanguage(nextLang);
    const nextTones = nextLang === 'EN' ? TONE_OPTIONS_EN : TONE_OPTIONS_FR;
    if (!nextTones.includes(tone)) setTone(nextTones[0]);
  };

  const handleToolSwitch = (tool: AiToolType) => {
    onSelectTool(tool);
    setError(null);
    setResult(null);
    setSavedThisResult(false);
  };

  const runGeneration = (batchNumber = 1) => {
    const clean = topic.trim();
    if (clean.length < 3) {
      setError(
        language === 'EN'
          ? 'Please enter at least 3 characters describing your topic or niche.'
          : 'Veuillez saisir au moins 3 caractères pour décrire votre sujet ou votre niche.'
      );
      return;
    }
    setError(null);
    setLoading(true);
    setSavedThisResult(false);
    setCopiedAll(false);

    window.setTimeout(() => {
      const output = generateDemoOutput({
        toolType: selectedTool,
        topic: clean,
        platform,
        tone,
        duration,
        language,
        batchNumber
      });
      setResult({
        toolType: selectedTool,
        topic: clean,
        platform,
        tone,
        duration,
        language,
        text: output,
        isDemoSample: true,
        batchNumber
      });
      setLoading(false);
    }, 480);
  };

  const handleCopyAll = () => {
    if (!result) return;
    onCopyText(
      result.text,
      language === 'EN' ? 'Copied to clipboard!' : 'Résultat copié dans le presse-papiers !'
    );
    setCopiedAll(true);
    window.setTimeout(() => setCopiedAll(false), 1800);
  };

  const handleSave = () => {
    if (!result || savedThisResult) return;
    onSaveToHistory(result);
    setSavedThisResult(true);
  };

  const handleReset = () => {
    setTopic('');
    setError(null);
    setResult(null);
    setSavedThisResult(false);
  };

  const topicLabel =
    selectedTool === 'IDEAS'
      ? language === 'EN'
        ? 'Your content niche'
        : 'Votre niche de contenu'
      : selectedTool === 'DESCRIPTION'
        ? language === 'EN'
          ? 'Describe your video'
          : 'Décrivez votre vidéo'
        : language === 'EN'
          ? 'Topic or main idea'
          : 'Sujet ou idée principale';

  const platformLabelForTool = (p: ContentPlatform) => {
    if (selectedTool === 'HASHTAGS') return PLATFORM_META[p].hashtagLabel;
    if (selectedTool === 'DESCRIPTION') return PLATFORM_META[p].descriptionLabel;
    return PLATFORM_META[p].displayName;
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">Studio Outils IA</h1>
          <p className="page-subtitle">
            {language === 'EN' ? meta.descriptionEn : meta.description}
          </p>
        </div>
        <StatusPill text="MODE DÉMO • SANS CLÉ API" bg="#3B2506" color="#F59E0B" />
      </div>

      <div className="chip-scroll" role="tablist" aria-label="Choisir un outil IA">
        {TOOLS.map((tool) => {
          const tMeta = AI_TOOL_META[tool];
          const active = tool === selectedTool;
          return (
            <button
              key={tool}
              type="button"
              role="tab"
              aria-selected={active}
              className="chip"
              style={{
                minHeight: 44,
                background: active ? tMeta.container : undefined,
                borderColor: active ? tMeta.accent : undefined,
                color: active ? tMeta.accent : undefined,
                fontWeight: active ? 700 : 500
              }}
              onClick={() => handleToolSwitch(tool)}
            >
              <ToolIcon tool={tool} size={17} color={active ? tMeta.accent : '#94A3B8'} />
              {language === 'EN' ? tMeta.shortNameEn : tMeta.shortName}
            </button>
          );
        })}
      </div>

      <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 12, flexWrap: 'wrap' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <span
              style={{
                width: 38,
                height: 38,
                borderRadius: 12,
                background: meta.container,
                display: 'inline-flex',
                alignItems: 'center',
                justifyContent: 'center'
              }}
            >
              <ToolIcon tool={selectedTool} size={19} color={meta.accent} />
            </span>
            <div>
              <h2 style={{ fontSize: 17 }}>{language === 'EN' ? meta.displayNameEn : meta.displayName}</h2>
              <p style={{ fontSize: 12, color: '#94A3B8' }}>
                {language === 'EN' ? meta.tipEn : meta.tip}
              </p>
            </div>
          </div>

          <div className="chip-row" aria-label="Langue">
            <button
              type="button"
              className={`chip ${language === 'FR' ? 'selected-blue' : ''}`}
              onClick={() => handleLanguageChange('FR')}
            >
              FR
            </button>
            <button
              type="button"
              className={`chip ${language === 'EN' ? 'selected-purple' : ''}`}
              onClick={() => handleLanguageChange('EN')}
            >
              EN
            </button>
          </div>
        </div>

        <div>
          <label className="field-label" htmlFor="ai-topic-input">
            {topicLabel}
          </label>
          <textarea
            id="ai-topic-input"
            className="text-area"
            rows={3}
            maxLength={300}
            value={topic}
            onChange={(e) => {
              setTopic(e.target.value);
              if (error) setError(null);
            }}
            placeholder={language === 'EN' ? meta.placeholderEn : meta.placeholder}
          />
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8, marginTop: 6, flexWrap: 'wrap' }}>
            <div className="chip-scroll">
              {EXAMPLES[selectedTool][language].map((ex) => (
                <button
                  key={ex}
                  type="button"
                  className="chip"
                  style={{ minHeight: 32, fontSize: 12, padding: '0 10px' }}
                  onClick={() => {
                    setTopic(ex);
                    setError(null);
                  }}
                >
                  {ex}
                </button>
              ))}
            </div>
            <span style={{ fontSize: 11, color: '#64748B' }}>{topic.length}/300</span>
          </div>
        </div>

        <div className="split-wide">
          <div>
            <div className="field-label">{language === 'EN' ? 'Platform' : 'Plateforme'}</div>
            <div className="chip-row">
              {PLATFORMS.map((p) => {
                const selected = platform === p;
                const cls =
                  selected && p === 'TIKTOK'
                    ? 'selected-blue'
                    : selected && p === 'YOUTUBE_SHORTS'
                      ? 'selected-coral'
                      : selected
                        ? 'selected-purple'
                        : '';
                return (
                  <button
                    key={p}
                    type="button"
                    className={`chip ${cls}`}
                    onClick={() => setPlatform(p)}
                  >
                    <span
                      className="day-dot"
                      style={{ background: PLATFORM_META[p].accent, width: 8, height: 8 }}
                    />
                    {platformLabelForTool(p)}
                  </button>
                );
              })}
            </div>
          </div>

          <div>
            <div className="field-label">{language === 'EN' ? 'Tone' : 'Ton'}</div>
            <div className="chip-scroll">
              {tones.map((t) => (
                <button
                  key={t}
                  type="button"
                  className={`chip ${tone === t ? 'selected-purple' : ''}`}
                  onClick={() => setTone(t)}
                >
                  {t}
                </button>
              ))}
            </div>
          </div>
        </div>

        {selectedTool === 'SCRIPT' && (
          <div>
            <div className="field-label">{language === 'EN' ? 'Target duration' : 'Durée cible'}</div>
            <div className="chip-row">
              {DURATION_OPTIONS.map((d) => (
                <button
                  key={d}
                  type="button"
                  className={`chip ${duration === d ? 'selected-blue' : ''}`}
                  onClick={() => setDuration(d)}
                >
                  {d}
                </button>
              ))}
            </div>
          </div>
        )}

        {error && <ErrorBanner message={error} />}

        <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
          <button
            type="button"
            className="btn-primary"
            style={{ flex: '1 1 220px' }}
            disabled={loading}
            onClick={() => runGeneration(1)}
          >
            <SparklesIcon size={17} />
            {loading
              ? language === 'EN'
                ? 'Generating…'
                : 'Génération en cours…'
              : selectedTool === 'HASHTAGS'
                ? language === 'EN'
                  ? 'Generate 20 hashtags'
                  : 'Générer 20 hashtags'
                : selectedTool === 'IDEAS'
                  ? language === 'EN'
                    ? 'Generate 10 viral ideas'
                    : 'Générer 10 idées virales'
                  : selectedTool === 'DESCRIPTION'
                    ? language === 'EN'
                      ? 'Generate 5 descriptions'
                      : 'Générer 5 descriptions'
                    : language === 'EN'
                      ? 'Generate script'
                      : 'Générer le script'}
          </button>
          <button type="button" className="btn-outline" onClick={handleReset} disabled={loading}>
            <ReplayIcon size={16} />
            {language === 'EN' ? 'Reset' : 'Réinitialiser'}
          </button>
        </div>
      </div>

      {loading && (
        <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, color: '#38BDF8', fontSize: 13, fontWeight: 600 }}>
            <SparklesIcon size={16} color="#38BDF8" />
            {language === 'EN' ? 'Preparing structured Demo Mode output…' : 'Préparation du contenu structuré en Mode Démo…'}
          </div>
          <LoadingSkeleton lines={6} />
        </div>
      )}

      {result && !loading && (
        <section className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
              <StatusPill
                text={PLATFORM_META[result.platform].displayName}
                bg={PLATFORM_META[result.platform].container}
                color={PLATFORM_META[result.platform].accent}
              />
              <StatusPill text={`LOT #${result.batchNumber}`} bg="#182442" color="#E2E8F0" />
              <StatusPill text="DÉMO LOCALE" bg="#3B2506" color="#F59E0B" />
            </div>

            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
              <button type="button" className="btn-outline" style={{ minHeight: 40, fontSize: 13 }} onClick={handleCopyAll}>
                {copiedAll ? <CheckIcon size={15} color="#10B981" /> : <CopyIcon size={15} />}
                {copiedAll
                  ? language === 'EN'
                    ? 'Copied!'
                    : 'Copié !'
                  : language === 'EN'
                    ? 'Copy all'
                    : 'Copier tout'}
              </button>
              <button
                type="button"
                className="btn-outline"
                style={{
                  minHeight: 40,
                  fontSize: 13,
                  borderColor: savedThisResult ? '#10B981' : undefined,
                  color: savedThisResult ? '#10B981' : undefined
                }}
                disabled={savedThisResult}
                onClick={handleSave}
              >
                {savedThisResult ? <CheckIcon size={15} color="#10B981" /> : <BookmarkIcon size={15} />}
                {savedThisResult
                  ? language === 'EN'
                    ? 'Saved'
                    : 'Enregistré'
                  : language === 'EN'
                    ? 'Save'
                    : 'Sauvegarder'}
              </button>
              <button
                type="button"
                className="btn-outline"
                style={{ minHeight: 40, fontSize: 13 }}
                onClick={() =>
                  onSendToPlanner({
                    title: result.topic,
                    platform: result.platform,
                    notes: result.text.slice(0, 320)
                  })
                }
              >
                <CalendarIcon size={15} />
                {language === 'EN' ? 'Plan' : 'Planifier'}
              </button>
            </div>
          </div>

          <ToolResultView
            toolType={result.toolType}
            rawText={result.text}
            language={result.language}
            onCopyText={onCopyText}
          />

          {(result.toolType === 'IDEAS' || result.toolType === 'DESCRIPTION') && (
            <button
              type="button"
              className="btn-primary"
              onClick={() => runGeneration(result.batchNumber + 1)}
            >
              <RefreshIcon size={16} />
              {result.toolType === 'IDEAS'
                ? language === 'EN'
                  ? 'Generate 10 more ideas'
                  : 'Générer 10 autres idées'
                : language === 'EN'
                  ? 'Regenerate 5 descriptions'
                  : 'Régénérer 5 descriptions'}
            </button>
          )}
        </section>
      )}

      <Footer onOpenPricing={onOpenPricing} />
    </div>
  );
}
