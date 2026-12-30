import { useEffect, useMemo, useState } from 'react';
import { Footer } from '../components/Footer.tsx';
import {
  CalendarIcon,
  ChevronLeftIcon,
  ChevronRightIcon,
  CloseIcon,
  EditIcon,
  PlusIcon,
  SparklesIcon,
  TrashIcon
} from '../components/Icons.tsx';
import { AiWeeklyStrategyModal, PostEditorModal } from '../components/PlannerDialogs.tsx';
import { StatusPill } from '../components/UiPrimitives.tsx';
import {
  formatFriendlyDate,
  formatMonthTitle,
  formatWeekRange,
  monthGridFor,
  offsetDateIso,
  offsetMonth,
  parseIsoDate,
  startOfWeekIso,
  todayIso,
  weekDaysFor
} from '../data/calendarUtils.ts';
import {
  type CalendarViewMode,
  type ContentPlatform,
  PLATFORM_META,
  type PlannedPost,
  type PlannerPrefill,
  type PostStatus,
  STATUS_META,
  type WeeklyStrategySuggestion
} from '../types/models.ts';

const PLATFORMS: ContentPlatform[] = ['TIKTOK', 'YOUTUBE_SHORTS', 'INSTAGRAM_REELS'];
const WEEKDAY_HEADERS = ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim'];

export function PlannerScreen({
  posts,
  prefill,
  onClearPrefill,
  onUpsertPost,
  onCycleStatus,
  onDeletePost,
  onAddStrategySuggestions,
  onOpenPricing
}: {
  posts: PlannedPost[];
  prefill: PlannerPrefill | null;
  onClearPrefill: () => void;
  onUpsertPost: (post: Omit<PlannedPost, 'id' | 'updatedAt'>, existingId?: string) => void;
  onCycleStatus: (id: string) => void;
  onDeletePost: (id: string) => void;
  onAddStrategySuggestions: (items: WeeklyStrategySuggestion[]) => void;
  onOpenPricing: () => void;
}) {
  const today = todayIso();
  const initialDate = parseIsoDate(today) ?? new Date();

  const [viewMode, setViewMode] = useState<CalendarViewMode>('WEEK');
  const [anchorDate, setAnchorDate] = useState(today);
  const [selectedDate, setSelectedDate] = useState(today);
  const [monthCursor, setMonthCursor] = useState({
    year: initialDate.getFullYear(),
    month: initialDate.getMonth()
  });
  const [filterBySelectedDay, setFilterBySelectedDay] = useState(false);
  const [platformFilter, setPlatformFilter] = useState<ContentPlatform | 'ALL'>('ALL');
  const [statusFilter, setStatusFilter] = useState<PostStatus | 'ALL'>('ALL');

  const [editorOpen, setEditorOpen] = useState(false);
  const [editingPost, setEditingPost] = useState<PlannedPost | null>(null);
  const [activePrefill, setActivePrefill] = useState<PlannerPrefill | null>(null);
  const [strategyOpen, setStrategyOpen] = useState(false);
  const [confirmDeletePost, setConfirmDeletePost] = useState<PlannedPost | null>(null);

  useEffect(() => {
    if (!prefill) return;
    setEditingPost(null);
    setActivePrefill(prefill);
    setEditorOpen(true);
    onClearPrefill();
  }, [prefill, onClearPrefill]);

  const weekDays = useMemo(() => weekDaysFor(anchorDate, today), [anchorDate, today]);
  const monthCells = useMemo(
    () => monthGridFor(monthCursor.year, monthCursor.month, today),
    [monthCursor, today]
  );

  const postsByDate = useMemo(() => {
    const map = new Map<string, PlannedPost[]>();
    for (const p of posts) {
      const list = map.get(p.scheduledDate) ?? [];
      list.push(p);
      map.set(p.scheduledDate, list);
    }
    return map;
  }, [posts]);

  const visiblePosts = useMemo(() => {
    return [...posts]
      .filter((p) => {
        if (filterBySelectedDay && p.scheduledDate !== selectedDate) return false;
        if (platformFilter !== 'ALL' && p.platform !== platformFilter) return false;
        if (statusFilter !== 'ALL' && p.status !== statusFilter) return false;
        return true;
      })
      .sort((a, b) => {
        const d = a.scheduledDate.localeCompare(b.scheduledDate);
        if (d !== 0) return d;
        return a.scheduledTime.localeCompare(b.scheduledTime);
      });
  }, [posts, filterBySelectedDay, selectedDate, platformFilter, statusFilter]);

  const plannedCount = posts.filter((p) => p.status === 'IDEA').length;
  const readyCount = posts.filter((p) => p.status === 'SCRIPTED').length;
  const publishedCount = posts.filter((p) => p.status === 'PUBLISHED').length;

  const navigatePrev = () => {
    if (viewMode === 'WEEK') {
      setAnchorDate((prev) => offsetDateIso(prev, -7));
    } else {
      setMonthCursor((prev) => offsetMonth(prev.year, prev.month, -1));
    }
  };

  const navigateNext = () => {
    if (viewMode === 'WEEK') {
      setAnchorDate((prev) => offsetDateIso(prev, 7));
    } else {
      setMonthCursor((prev) => offsetMonth(prev.year, prev.month, 1));
    }
  };

  const goToday = () => {
    const now = parseIsoDate(today) ?? new Date();
    setAnchorDate(today);
    setSelectedDate(today);
    setMonthCursor({ year: now.getFullYear(), month: now.getMonth() });
    setFilterBySelectedDay(false);
  };

  const handleSelectDay = (iso: string) => {
    setSelectedDate(iso);
    setAnchorDate(iso);
    setFilterBySelectedDay(true);
  };

  const openNewPost = () => {
    setEditingPost(null);
    setActivePrefill(null);
    setEditorOpen(true);
  };

  const openEditPost = (post: PlannedPost) => {
    setEditingPost(post);
    setActivePrefill(null);
    setEditorOpen(true);
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">Planificateur éditorial</h1>
          <p className="page-subtitle">
            Organisez vos vidéos TikTok, Shorts et Reels par semaine ou par mois.
          </p>
        </div>

        <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', alignItems: 'center' }}>
          <StatusPill text="SAUVEGARDÉ LOCALEMENT" bg="#063427" color="#10B981" />
          <button type="button" className="btn-outline" onClick={() => setStrategyOpen(true)}>
            <SparklesIcon size={16} color="#A855F7" />
            Stratégie IA
          </button>
          <button type="button" className="btn-primary" onClick={openNewPost}>
            <PlusIcon size={17} />
            Planifier
          </button>
        </div>
      </div>

      <section className="grid-4" aria-label="Résumé du calendrier">
        <div className="glass-card" style={{ padding: 14 }}>
          <div style={{ fontSize: 12, color: '#94A3B8' }}>Total</div>
          <div className="font-display" style={{ fontSize: 24, fontWeight: 700, color: '#F8FAFC' }}>
            {posts.length}
          </div>
        </div>
        <div className="glass-card" style={{ padding: 14 }}>
          <div style={{ fontSize: 12, color: '#94A3B8' }}>Planifiés</div>
          <div className="font-display" style={{ fontSize: 24, fontWeight: 700, color: '#F59E0B' }}>
            {plannedCount}
          </div>
        </div>
        <div className="glass-card" style={{ padding: 14 }}>
          <div style={{ fontSize: 12, color: '#94A3B8' }}>Prêts</div>
          <div className="font-display" style={{ fontSize: 24, fontWeight: 700, color: '#38BDF8' }}>
            {readyCount}
          </div>
        </div>
        <div className="glass-card" style={{ padding: 14 }}>
          <div style={{ fontSize: 12, color: '#94A3B8' }}>Publiés</div>
          <div className="font-display" style={{ fontSize: 24, fontWeight: 700, color: '#10B981' }}>
            {publishedCount}
          </div>
        </div>
      </section>

      <section className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
          <div className="chip-row">
            <button
              type="button"
              className={`chip ${viewMode === 'WEEK' ? 'selected-blue' : ''}`}
              onClick={() => setViewMode('WEEK')}
            >
              Semaine
            </button>
            <button
              type="button"
              className={`chip ${viewMode === 'MONTH' ? 'selected-purple' : ''}`}
              onClick={() => setViewMode('MONTH')}
            >
              Mois
            </button>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: 6, flexWrap: 'wrap' }}>
            <button type="button" className="btn-icon" aria-label="Période précédente" onClick={navigatePrev}>
              <ChevronLeftIcon size={18} />
            </button>
            <span className="font-display" style={{ fontSize: 15, fontWeight: 700, minWidth: 165, textAlign: 'center' }}>
              {viewMode === 'WEEK'
                ? formatWeekRange(weekDays)
                : formatMonthTitle(monthCursor.year, monthCursor.month)}
            </span>
            <button type="button" className="btn-icon" aria-label="Période suivante" onClick={navigateNext}>
              <ChevronRightIcon size={18} />
            </button>
            <button type="button" className="chip" onClick={goToday}>
              Aujourd’hui
            </button>
          </div>
        </div>

        {viewMode === 'WEEK' ? (
          <div className="week-strip" role="grid" aria-label="Calendrier hebdomadaire">
            {weekDays.map((day) => {
              const dayPosts = postsByDate.get(day.isoDate) ?? [];
              const isSelected = selectedDate === day.isoDate && filterBySelectedDay;
              return (
                <button
                  key={day.isoDate}
                  type="button"
                  className={`day-cell ${day.isToday ? 'today' : ''} ${isSelected ? 'selected' : ''}`}
                  aria-label={`${formatFriendlyDate(day.isoDate)}, ${dayPosts.length} publication(s)`}
                  onClick={() => handleSelectDay(day.isoDate)}
                >
                  <span style={{ fontSize: 11, color: '#94A3B8', fontWeight: 600 }}>{day.weekdayShort}</span>
                  <span className="font-display" style={{ fontSize: 16, fontWeight: 700 }}>
                    {day.dayNumber}
                  </span>
                  <div className="day-dots">
                    {dayPosts.slice(0, 4).map((p) => (
                      <span
                        key={p.id}
                        className="day-dot"
                        style={{ background: PLATFORM_META[p.platform].accent }}
                        title={`${PLATFORM_META[p.platform].displayName}: ${p.title}`}
                      />
                    ))}
                  </div>
                </button>
              );
            })}
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
            <div className="month-grid" aria-hidden="true">
              {WEEKDAY_HEADERS.map((wd) => (
                <div
                  key={wd}
                  style={{ textAlign: 'center', fontSize: 11, fontWeight: 700, color: '#64748B', paddingBottom: 2 }}
                >
                  {wd}
                </div>
              ))}
            </div>
            <div className="month-grid" role="grid" aria-label="Calendrier mensuel">
              {monthCells.map((cell) => {
                const cellPosts = postsByDate.get(cell.isoDate) ?? [];
                const isSelected = selectedDate === cell.isoDate && filterBySelectedDay;
                return (
                  <button
                    key={cell.isoDate}
                    type="button"
                    className={`day-cell ${!cell.isCurrentMonth ? 'outside' : ''} ${cell.isToday ? 'today' : ''} ${isSelected ? 'selected' : ''}`}
                    style={{ minHeight: 54 }}
                    aria-label={`${formatFriendlyDate(cell.isoDate)}, ${cellPosts.length} publication(s)`}
                    onClick={() => handleSelectDay(cell.isoDate)}
                  >
                    <span style={{ fontSize: 13, fontWeight: 600 }}>{cell.dayNumber}</span>
                    <div className="day-dots">
                      {cellPosts.slice(0, 3).map((p) => (
                        <span
                          key={p.id}
                          className="day-dot"
                          style={{ background: PLATFORM_META[p.platform].accent }}
                        />
                      ))}
                    </div>
                  </button>
                );
              })}
            </div>
          </div>
        )}

        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
          <div className="chip-row" aria-label="Filtrer par plateforme">
            <button
              type="button"
              className={`chip ${platformFilter === 'ALL' ? 'selected-blue' : ''}`}
              onClick={() => setPlatformFilter('ALL')}
            >
              Toutes plateformes
            </button>
            {PLATFORMS.map((p) => {
              const active = platformFilter === p;
              const cls =
                active && p === 'TIKTOK'
                  ? 'selected-blue'
                  : active && p === 'YOUTUBE_SHORTS'
                    ? 'selected-coral'
                    : active
                      ? 'selected-purple'
                      : '';
              return (
                <button
                  key={p}
                  type="button"
                  className={`chip ${cls}`}
                  onClick={() => setPlatformFilter(p)}
                >
                  <span className="day-dot" style={{ background: PLATFORM_META[p].accent, width: 8, height: 8 }} />
                  {PLATFORM_META[p].shortLabel}
                </button>
              );
            })}
          </div>

          {filterBySelectedDay && (
            <button
              type="button"
              className="chip selected-blue"
              onClick={() => setFilterBySelectedDay(false)}
            >
              Jour : {formatFriendlyDate(selectedDate)}
              <CloseIcon size={14} />
            </button>
          )}
        </div>
      </section>

      <section style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
          <h2 style={{ fontSize: 18 }}>
            {filterBySelectedDay
              ? `Publications du ${formatFriendlyDate(selectedDate)}`
              : `Publications planifiées (${visiblePosts.length})`}
          </h2>
          <div className="chip-row" aria-label="Filtrer par statut">
            {(
              [
                ['ALL', 'Tous'],
                ['IDEA', 'Planifié'],
                ['SCRIPTED', 'Prêt'],
                ['PUBLISHED', 'Publié']
              ] as const
            ).map(([value, label]) => (
              <button
                key={value}
                type="button"
                className={`chip ${statusFilter === value ? 'selected-purple' : ''}`}
                style={{ minHeight: 36, fontSize: 12 }}
                onClick={() => setStatusFilter(value)}
              >
                {label}
              </button>
            ))}
          </div>
        </div>

        {visiblePosts.length === 0 ? (
          <div className="glass-card" style={{ textAlign: 'center', padding: 28, display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 12 }}>
            <CalendarIcon size={28} color="#64748B" />
            <div style={{ fontSize: 15, fontWeight: 700 }}>Aucune publication trouvée</div>
            <p style={{ fontSize: 13, color: '#94A3B8', maxWidth: 420 }}>
              Ajoutez une vidéo pour ce jour ou générez une stratégie complète de 7 jours avec le Mode Démo.
            </p>
            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', justifyContent: 'center' }}>
              <button type="button" className="btn-primary" onClick={openNewPost}>
                <PlusIcon size={16} /> Ajouter une publication
              </button>
              {filterBySelectedDay && (
                <button type="button" className="btn-outline" onClick={() => setFilterBySelectedDay(false)}>
                  Voir tout le planning
                </button>
              )}
            </div>
          </div>
        ) : (
          <div className="split-wide">
            {visiblePosts.map((post) => {
              const pMeta = PLATFORM_META[post.platform];
              const sMeta = STATUS_META[post.status];
              return (
                <article
                  key={post.id}
                  className="glass-card"
                  style={{
                    borderLeft: `4px solid ${pMeta.accent}`,
                    display: 'flex',
                    flexDirection: 'column',
                    gap: 10
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                      <StatusPill text={pMeta.displayName} bg={pMeta.container} color={pMeta.accent} />
                      <span style={{ fontSize: 12, color: '#94A3B8' }}>
                        {formatFriendlyDate(post.scheduledDate)}
                        {post.scheduledTime ? ` • ${post.scheduledTime}` : ''}
                      </span>
                    </div>

                    <button
                      type="button"
                      className="pill"
                      style={{
                        background: sMeta.bg,
                        color: sMeta.color,
                        border: `1px solid ${sMeta.color}55`,
                        cursor: 'pointer',
                        minHeight: 32,
                        padding: '4px 12px'
                      }}
                      title="Cliquer pour changer le statut"
                      onClick={() => onCycleStatus(post.id)}
                    >
                      {sMeta.label} ↻
                    </button>
                  </div>

                  <h3 style={{ fontSize: 16 }}>{post.title}</h3>
                  {post.notes && (
                    <p style={{ fontSize: 13, color: '#CBD5E1', lineHeight: 1.5, whiteSpace: 'pre-wrap' }}>
                      {post.notes}
                    </p>
                  )}

                  <div style={{ display: 'flex', gap: 8, justifyContent: 'flex-end', marginTop: 4 }}>
                    <button
                      type="button"
                      className="btn-outline"
                      style={{ minHeight: 38, fontSize: 12, padding: '0 12px' }}
                      onClick={() => openEditPost(post)}
                    >
                      <EditIcon size={14} /> Modifier
                    </button>
                    <button
                      type="button"
                      className="btn-outline"
                      style={{
                        minHeight: 38,
                        fontSize: 12,
                        padding: '0 12px',
                        borderColor: 'rgba(251, 113, 133, 0.4)',
                        color: '#FB7185'
                      }}
                      onClick={() => setConfirmDeletePost(post)}
                    >
                      <TrashIcon size={14} /> Supprimer
                    </button>
                  </div>
                </article>
              );
            })}
          </div>
        )}
      </section>

      <Footer onOpenPricing={onOpenPricing} />

      {editorOpen && (
        <PostEditorModal
          initialPost={editingPost}
          prefill={activePrefill}
          defaultDate={selectedDate}
          onClose={() => {
            setEditorOpen(false);
            setEditingPost(null);
            setActivePrefill(null);
          }}
          onSave={(data, existingId) => {
            onUpsertPost(data, existingId);
            setEditorOpen(false);
            setEditingPost(null);
            setActivePrefill(null);
          }}
        />
      )}

      {strategyOpen && (
        <AiWeeklyStrategyModal
          weekStartIso={startOfWeekIso(anchorDate)}
          onClose={() => setStrategyOpen(false)}
          onAddSuggestion={(s) => onAddStrategySuggestions([s])}
          onAddAll={(items) => onAddStrategySuggestions(items)}
        />
      )}

      {confirmDeletePost && (
        <div
          className="modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-label="Confirmer la suppression"
          onClick={() => setConfirmDeletePost(null)}
        >
          <div className="modal-panel" style={{ maxWidth: 420 }} onClick={(e) => e.stopPropagation()}>
            <h3 style={{ fontSize: 18 }}>Supprimer cette publication ?</h3>
            <p style={{ fontSize: 14, color: '#CBD5E1', lineHeight: 1.5 }}>
              « {confirmDeletePost.title} » sera retirée définitivement de votre calendrier local.
            </p>
            <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end' }}>
              <button type="button" className="btn-outline" onClick={() => setConfirmDeletePost(null)}>
                Annuler
              </button>
              <button
                type="button"
                className="btn-primary"
                style={{ background: '#E11D48' }}
                onClick={() => {
                  onDeletePost(confirmDeletePost.id);
                  setConfirmDeletePost(null);
                }}
              >
                <TrashIcon size={15} /> Supprimer
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
