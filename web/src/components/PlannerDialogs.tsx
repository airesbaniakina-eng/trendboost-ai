import { useEffect, useState } from 'react';
import {
  dayLabelForIndex,
  formatFriendlyDate,
  isValidIsoDate,
  isValidTime,
  offsetDateIso,
  todayIso
} from '../data/calendarUtils.ts';
import { generateDemoWeeklyStrategy } from '../data/demoData.ts';
import {
  type ContentLanguage,
  type ContentPlatform,
  PLATFORM_META,
  type PlannedPost,
  type PlannerPrefill,
  type PostStatus,
  STATUS_META,
  type WeeklyStrategySuggestion
} from '../types/models.ts';
import { CheckIcon, CloseIcon, PlusIcon, SparklesIcon } from './Icons.tsx';
import { ErrorBanner, LoadingSkeleton, StatusPill } from './UiPrimitives.tsx';

const PLATFORMS: ContentPlatform[] = ['TIKTOK', 'YOUTUBE_SHORTS', 'INSTAGRAM_REELS'];
const STATUSES: PostStatus[] = ['IDEA', 'SCRIPTED', 'PUBLISHED'];

export function PostEditorModal({
  initialPost,
  prefill,
  defaultDate,
  onClose,
  onSave
}: {
  initialPost: PlannedPost | null;
  prefill: PlannerPrefill | null;
  defaultDate: string;
  onClose: () => void;
  onSave: (post: Omit<PlannedPost, 'id' | 'updatedAt'>, existingId?: string) => void;
}) {
  const [title, setTitle] = useState(initialPost?.title ?? prefill?.title ?? '');
  const [platform, setPlatform] = useState<ContentPlatform>(
    initialPost?.platform ?? prefill?.platform ?? 'TIKTOK'
  );
  const [scheduledDate, setScheduledDate] = useState(initialPost?.scheduledDate ?? defaultDate);
  const [scheduledTime, setScheduledTime] = useState(initialPost?.scheduledTime ?? '18:30');
  const [status, setStatus] = useState<PostStatus>(initialPost?.status ?? 'IDEA');
  const [notes, setNotes] = useState(initialPost?.notes ?? prefill?.notes ?? '');
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onClose]);

  const today = todayIso();
  const quickDates = [
    { label: 'Auj.', iso: today },
    { label: 'Demain', iso: offsetDateIso(today, 1) },
    { label: '+3 j', iso: offsetDateIso(today, 3) },
    { label: '+7 j', iso: offsetDateIso(today, 7) }
  ];

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const cleanTitle = title.trim();
    if (cleanTitle.length < 2) {
      setError('Veuillez saisir un titre de publication (au moins 2 caractères).');
      return;
    }
    if (!isValidIsoDate(scheduledDate)) {
      setError('Veuillez sélectionner une date valide au format AAAA-MM-JJ.');
      return;
    }
    const cleanTime = scheduledTime.trim();
    if (cleanTime !== '' && !isValidTime(cleanTime)) {
      setError('Veuillez saisir une heure valide au format HH:mm (ex : 18:30).');
      return;
    }
    setError(null);
    onSave(
      {
        title: cleanTitle,
        platform,
        scheduledDate,
        scheduledTime: cleanTime,
        status,
        notes: notes.trim()
      },
      initialPost?.id
    );
  };

  return (
    <div
      className="modal-backdrop"
      role="dialog"
      aria-modal="true"
      aria-label={initialPost ? 'Modifier la publication' : 'Planifier une publication'}
      onClick={onClose}
    >
      <form className="modal-panel" onSubmit={handleSubmit} onClick={(e) => e.stopPropagation()}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <h3 style={{ fontSize: 19 }}>
              {initialPost ? 'Modifier la publication' : 'Planifier une publication'}
            </h3>
            <p style={{ fontSize: 12, color: '#94A3B8', marginTop: 2 }}>
              Enregistré localement dans votre navigateur
            </p>
          </div>
          <button type="button" className="btn-icon" aria-label="Fermer" onClick={onClose}>
            <CloseIcon size={18} />
          </button>
        </div>

        {error && <ErrorBanner message={error} />}

        <div>
          <label className="field-label" htmlFor="post-title-input">
            Titre de la publication
          </label>
          <input
            id="post-title-input"
            className="text-input"
            type="text"
            maxLength={140}
            value={title}
            onChange={(e) => {
              setTitle(e.target.value);
              if (error) setError(null);
            }}
            placeholder="Ex : 3 astuces montage qui doublent la rétention"
            autoFocus
          />
        </div>

        <div>
          <div className="field-label">Plateforme</div>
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
                  {PLATFORM_META[p].displayName}
                </button>
              );
            })}
          </div>
        </div>

        <div>
          <div className="field-label">Date rapide</div>
          <div className="chip-row" style={{ marginBottom: 8 }}>
            {quickDates.map((item) => (
              <button
                key={item.label}
                type="button"
                className={`chip ${scheduledDate === item.iso ? 'selected-blue' : ''}`}
                onClick={() => setScheduledDate(item.iso)}
              >
                {item.label}
              </button>
            ))}
          </div>
          <div className="grid-2">
            <div>
              <label className="field-label" htmlFor="post-date-input">
                Date
              </label>
              <input
                id="post-date-input"
                className="text-input"
                type="date"
                value={scheduledDate}
                onChange={(e) => setScheduledDate(e.target.value)}
              />
            </div>
            <div>
              <label className="field-label" htmlFor="post-time-input">
                Heure (optionnel)
              </label>
              <input
                id="post-time-input"
                className="text-input"
                type="time"
                value={scheduledTime}
                onChange={(e) => setScheduledTime(e.target.value)}
              />
            </div>
          </div>
        </div>

        <div>
          <div className="field-label">Statut</div>
          <div className="chip-row">
            {STATUSES.map((st) => {
              const meta = STATUS_META[st];
              const active = status === st;
              return (
                <button
                  key={st}
                  type="button"
                  className="chip"
                  style={
                    active
                      ? { background: meta.bg, borderColor: meta.color, color: meta.color }
                      : undefined
                  }
                  onClick={() => setStatus(st)}
                >
                  {meta.label}
                </button>
              );
            })}
          </div>
        </div>

        <div>
          <label className="field-label" htmlFor="post-notes-input">
            Description &amp; notes de tournage
          </label>
          <textarea
            id="post-notes-input"
            className="text-area"
            rows={3}
            maxLength={1000}
            value={notes}
            onChange={(e) => setNotes(e.target.value)}
            placeholder="Hook d’ouverture, idées de plans, appel à l’action ou hashtags..."
          />
        </div>

        <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end', flexWrap: 'wrap' }}>
          <button type="button" className="btn-outline" onClick={onClose}>
            Annuler
          </button>
          <button type="submit" className="btn-primary">
            <CheckIcon size={16} />
            {initialPost ? 'Enregistrer les modifications' : 'Ajouter au calendrier'}
          </button>
        </div>
      </form>
    </div>
  );
}

const NICHE_SUGGESTIONS = [
  'Montage vidéo débutant',
  'Fitness maison',
  'Finance jeunes actifs',
  'Productivité & études',
  'Cuisine rapide'
];

export function AiWeeklyStrategyModal({
  weekStartIso,
  onClose,
  onAddSuggestion,
  onAddAll
}: {
  weekStartIso: string;
  onClose: () => void;
  onAddSuggestion: (s: WeeklyStrategySuggestion) => void;
  onAddAll: (items: WeeklyStrategySuggestion[]) => void;
}) {
  const [niche, setNiche] = useState('');
  const [language, setLanguage] = useState<ContentLanguage>('FR');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [suggestions, setSuggestions] = useState<WeeklyStrategySuggestion[]>([]);
  const [addedIds, setAddedIds] = useState<string[]>([]);

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onClose]);

  const handleGenerate = () => {
    const clean = niche.trim();
    if (clean.length < 3) {
      setError('Indiquez votre niche ou thématique (minimum 3 caractères).');
      return;
    }
    setError(null);
    setLoading(true);
    setSuggestions([]);
    setAddedIds([]);
    window.setTimeout(() => {
      const generated = generateDemoWeeklyStrategy(clean, weekStartIso, language);
      setSuggestions(generated);
      setLoading(false);
    }, 450);
  };

  const handleAddOne = (item: WeeklyStrategySuggestion) => {
    if (addedIds.includes(item.id)) return;
    onAddSuggestion(item);
    setAddedIds((prev) => [...prev, item.id]);
  };

  const handleAddRemaining = () => {
    const remaining = suggestions.filter((s) => !addedIds.includes(s.id));
    if (remaining.length === 0) return;
    onAddAll(remaining);
    setAddedIds(suggestions.map((s) => s.id));
  };

  const allAdded = suggestions.length > 0 && addedIds.length === suggestions.length;

  return (
    <div
      className="modal-backdrop"
      role="dialog"
      aria-modal="true"
      aria-label="Stratégie hebdomadaire IA"
      onClick={onClose}
    >
      <div
        className="modal-panel"
        style={{ maxWidth: 660 }}
        onClick={(e) => e.stopPropagation()}
      >
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <h3 style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 19 }}>
              <SparklesIcon size={19} color="#A855F7" /> Stratégie hebdomadaire (Mode Démo)
            </h3>
            <p style={{ fontSize: 12, color: '#94A3B8', marginTop: 2 }}>
              Plan éditorial de 7 jours prêt à ajouter au calendrier — aucune clé API requise
            </p>
          </div>
          <button type="button" className="btn-icon" aria-label="Fermer" onClick={onClose}>
            <CloseIcon size={18} />
          </button>
        </div>

        <div className="chip-row" style={{ alignItems: 'center' }}>
          <span style={{ fontSize: 12, color: '#94A3B8', fontWeight: 600 }}>Langue :</span>
          <button
            type="button"
            className={`chip ${language === 'FR' ? 'selected-blue' : ''}`}
            onClick={() => setLanguage('FR')}
          >
            Français
          </button>
          <button
            type="button"
            className={`chip ${language === 'EN' ? 'selected-purple' : ''}`}
            onClick={() => setLanguage('EN')}
          >
            English
          </button>
        </div>

        <div>
          <label className="field-label" htmlFor="strategy-niche-input">
            Votre niche ou thématique
          </label>
          <input
            id="strategy-niche-input"
            className="text-input"
            type="text"
            maxLength={120}
            value={niche}
            onChange={(e) => {
              setNiche(e.target.value);
              if (error) setError(null);
            }}
            placeholder="Ex : Finance personnelle pour jeunes actifs"
          />
          <div className="chip-scroll" style={{ marginTop: 8 }}>
            {NICHE_SUGGESTIONS.map((item) => (
              <button
                key={item}
                type="button"
                className="chip"
                style={{ minHeight: 34, fontSize: 12, padding: '0 11px' }}
                onClick={() => {
                  setNiche(item);
                  setError(null);
                }}
              >
                {item}
              </button>
            ))}
          </div>
        </div>

        {error && <ErrorBanner message={error} />}

        <button
          type="button"
          className="btn-primary"
          disabled={loading}
          onClick={handleGenerate}
        >
          <SparklesIcon size={16} />
          {loading ? 'Génération du plan 7 jours…' : 'Générer une stratégie sur 7 jours'}
        </button>

        {loading && (
          <div className="glass-card">
            <LoadingSkeleton lines={4} />
          </div>
        )}

        {suggestions.length > 0 && !loading && (
          <>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
              <span style={{ fontSize: 13, fontWeight: 600, color: '#E2E8F0' }}>
                7 publications proposées ({addedIds.length}/{suggestions.length} ajoutées)
              </span>
              <button
                type="button"
                className="btn-outline"
                style={{ minHeight: 40, fontSize: 13 }}
                disabled={allAdded}
                onClick={handleAddRemaining}
              >
                {allAdded ? <CheckIcon size={15} color="#10B981" /> : <PlusIcon size={15} />}
                {allAdded ? 'Tout est ajouté' : 'Tout ajouter au calendrier'}
              </button>
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
              {suggestions.map((item) => {
                const pMeta = PLATFORM_META[item.platform];
                const isAdded = addedIds.includes(item.id);
                return (
                  <div
                    key={item.id}
                    style={{
                      background: '#070B18',
                      border: `1px solid ${pMeta.accent}44`,
                      borderRadius: 14,
                      padding: 13,
                      display: 'flex',
                      flexDirection: 'column',
                      gap: 8
                    }}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                        <StatusPill
                          text={`${dayLabelForIndex(item.dayIndex, language)} • ${item.time}`}
                          bg="#182442"
                          color="#F8FAFC"
                        />
                        <StatusPill text={pMeta.displayName} bg={pMeta.container} color={pMeta.accent} />
                      </div>
                      <button
                        type="button"
                        className="chip"
                        style={
                          isAdded
                            ? { background: '#063427', borderColor: '#10B981', color: '#10B981' }
                            : undefined
                        }
                        disabled={isAdded}
                        onClick={() => handleAddOne(item)}
                      >
                        {isAdded ? <CheckIcon size={14} color="#10B981" /> : <PlusIcon size={14} />}
                        {isAdded ? 'Ajouté' : 'Ajouter'}
                      </button>
                    </div>
                    <div style={{ fontWeight: 700, fontSize: 14, color: '#F8FAFC' }}>{item.title}</div>
                    <div style={{ fontSize: 12, color: '#94A3B8' }}>
                      {formatFriendlyDate(item.isoDate, language)} — {item.description}
                    </div>
                    <div style={{ fontSize: 12, color: '#38BDF8', fontStyle: 'italic' }}>
                      Hook : {item.hook}
                    </div>
                  </div>
                );
              })}
            </div>
          </>
        )}
      </div>
    </div>
  );
}
