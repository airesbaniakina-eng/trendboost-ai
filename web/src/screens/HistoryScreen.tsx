import { useEffect, useMemo, useState } from 'react';
import { Footer } from '../components/Footer.tsx';
import {
  CalendarIcon,
  CloseIcon,
  CopyIcon,
  HeartIcon,
  HistoryIcon,
  ReplayIcon,
  SearchIcon,
  SparklesIcon,
  TrashIcon
} from '../components/Icons.tsx';
import { ToolResultView } from '../components/ToolResults.tsx';
import { StatusPill, ToolIcon } from '../components/UiPrimitives.tsx';
import {
  AI_TOOL_META,
  type AiToolType,
  type GeneratedContent,
  PLATFORM_META,
  type PlannerPrefill
} from '../types/models.ts';

type HistoryFilter = 'ALL' | 'FAVORITES' | AiToolType;

export function HistoryScreen({
  contents,
  initialFavoritesOnly,
  onToggleFavorite,
  onReuseContent,
  onSendToPlanner,
  onCopyText,
  onDeleteContent,
  onOpenTools,
  onOpenPricing
}: {
  contents: GeneratedContent[];
  initialFavoritesOnly: boolean;
  onToggleFavorite: (id: string) => void;
  onReuseContent: (item: GeneratedContent) => void;
  onSendToPlanner: (prefill: PlannerPrefill) => void;
  onCopyText: (text: string, message: string) => void;
  onDeleteContent: (id: string) => void;
  onOpenTools: () => void;
  onOpenPricing: () => void;
}) {
  const [filter, setFilter] = useState<HistoryFilter>(initialFavoritesOnly ? 'FAVORITES' : 'ALL');
  const [query, setQuery] = useState('');
  const [expandedId, setExpandedId] = useState<string | null>(null);
  const [confirmDelete, setConfirmDelete] = useState<GeneratedContent | null>(null);

  useEffect(() => {
    setFilter(initialFavoritesOnly ? 'FAVORITES' : 'ALL');
  }, [initialFavoritesOnly]);

  const counts = useMemo(
    () => ({
      ALL: contents.length,
      FAVORITES: contents.filter((c) => c.favorite).length,
      SCRIPT: contents.filter((c) => c.toolType === 'SCRIPT').length,
      HASHTAGS: contents.filter((c) => c.toolType === 'HASHTAGS').length,
      IDEAS: contents.filter((c) => c.toolType === 'IDEAS').length,
      DESCRIPTION: contents.filter((c) => c.toolType === 'DESCRIPTION').length
    }),
    [contents]
  );

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return [...contents]
      .filter((item) => {
        if (filter === 'FAVORITES' && !item.favorite) return false;
        if (filter !== 'ALL' && filter !== 'FAVORITES' && item.toolType !== filter) return false;
        if (!q) return true;
        return (
          item.title.toLowerCase().includes(q) ||
          item.topic.toLowerCase().includes(q) ||
          item.output.toLowerCase().includes(q)
        );
      })
      .sort((a, b) => b.createdAt.localeCompare(a.createdAt));
  }, [contents, filter, query]);

  const formatDate = (iso: string) => {
    try {
      return new Intl.DateTimeFormat('fr-FR', {
        day: '2-digit',
        month: 'short',
        hour: '2-digit',
        minute: '2-digit'
      }).format(new Date(iso));
    } catch {
      return iso;
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">Historique &amp; Favoris</h1>
          <p className="page-subtitle">
            Retrouvez, copiez, réutilisez ou planifiez toutes vos générations locales.
          </p>
        </div>
        <StatusPill text={`${contents.length} CRÉATION(S)`} bg="#102A54" color="#38BDF8" />
      </div>

      <section className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div style={{ position: 'relative' }}>
          <span
            style={{
              position: 'absolute',
              left: 14,
              top: '50%',
              transform: 'translateY(-50%)',
              pointerEvents: 'none',
              color: '#64748B',
              display: 'inline-flex'
            }}
          >
            <SearchIcon size={17} />
          </span>
          <input
            type="search"
            className="text-input"
            style={{ paddingLeft: 40, paddingRight: query ? 44 : 14 }}
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Rechercher par titre, sujet ou mot-clé…"
            aria-label="Rechercher dans l’historique"
          />
          {query && (
            <button
              type="button"
              className="btn-icon"
              aria-label="Effacer la recherche"
              style={{ position: 'absolute', right: 2, top: '50%', transform: 'translateY(-50%)' }}
              onClick={() => setQuery('')}
            >
              <CloseIcon size={16} />
            </button>
          )}
        </div>

        <div className="chip-scroll" aria-label="Filtres de l’historique">
          {(
            [
              ['ALL', `Tous (${counts.ALL})`],
              ['FAVORITES', `Favoris (${counts.FAVORITES})`],
              ['SCRIPT', `Scripts (${counts.SCRIPT})`],
              ['HASHTAGS', `Hashtags (${counts.HASHTAGS})`],
              ['IDEAS', `Idées (${counts.IDEAS})`],
              ['DESCRIPTION', `Descriptions (${counts.DESCRIPTION})`]
            ] as const
          ).map(([id, label]) => (
            <button
              key={id}
              type="button"
              className={`chip ${filter === id ? (id === 'FAVORITES' ? 'selected-coral' : 'selected-blue') : ''}`}
              onClick={() => setFilter(id)}
            >
              {id === 'FAVORITES' && <HeartIcon size={14} color={filter === id ? '#FB7185' : '#94A3B8'} filled={filter === id} />}
              {label}
            </button>
          ))}
        </div>
      </section>

      {filtered.length === 0 ? (
        <div
          className="glass-card"
          style={{
            padding: 32,
            textAlign: 'center',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            gap: 12
          }}
        >
          <HistoryIcon size={30} color="#64748B" />
          <div style={{ fontSize: 16, fontWeight: 700 }}>
            {filter === 'FAVORITES'
              ? 'Aucun favori enregistré'
              : query
                ? 'Aucun résultat pour cette recherche'
                : 'Aucune création enregistrée'}
          </div>
          <p style={{ fontSize: 13, color: '#94A3B8', maxWidth: 420 }}>
            {filter === 'FAVORITES'
              ? 'Touchez le cœur sur n’importe quel résultat pour le retrouver instantanément ici.'
              : 'Générez du contenu dans les Outils IA puis sauvegardez-le dans votre historique local.'}
          </p>
          <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap', justifyContent: 'center' }}>
            {(filter !== 'ALL' || query) && (
              <button
                type="button"
                className="btn-outline"
                onClick={() => {
                  setFilter('ALL');
                  setQuery('');
                }}
              >
                Réinitialiser les filtres
              </button>
            )}
            <button type="button" className="btn-primary" onClick={onOpenTools}>
              <SparklesIcon size={16} /> Ouvrir les Outils IA
            </button>
          </div>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
          {filtered.map((item) => {
            const tMeta = AI_TOOL_META[item.toolType];
            const pMeta = PLATFORM_META[item.platform];
            const expanded = expandedId === item.id;
            return (
              <article key={item.id} className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 10, flexWrap: 'wrap' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 10, minWidth: 0, flex: 1 }}>
                    <span
                      style={{
                        width: 38,
                        height: 38,
                        borderRadius: 12,
                        background: tMeta.container,
                        display: 'inline-flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        flexShrink: 0
                      }}
                    >
                      <ToolIcon tool={item.toolType} size={18} color={tMeta.accent} />
                    </span>
                    <div style={{ minWidth: 0 }}>
                      <h3 style={{ fontSize: 16 }}>{item.title}</h3>
                      <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', alignItems: 'center', marginTop: 4 }}>
                        <StatusPill text={pMeta.displayName} bg={pMeta.container} color={pMeta.accent} />
                        <span style={{ fontSize: 12, color: '#94A3B8' }}>
                          {item.language} • {item.tone} • {formatDate(item.createdAt)}
                        </span>
                      </div>
                    </div>
                  </div>

                  <button
                    type="button"
                    className="btn-icon"
                    aria-label={item.favorite ? 'Retirer des favoris' : 'Ajouter aux favoris'}
                    aria-pressed={item.favorite}
                    onClick={() => onToggleFavorite(item.id)}
                  >
                    <HeartIcon size={19} color={item.favorite ? '#FB7185' : '#94A3B8'} filled={item.favorite} />
                  </button>
                </div>

                {expanded ? (
                  <ToolResultView
                    toolType={item.toolType}
                    rawText={item.output}
                    language={item.language}
                    onCopyText={onCopyText}
                  />
                ) : (
                  <p
                    style={{
                      fontSize: 13,
                      color: '#CBD5E1',
                      lineHeight: 1.5,
                      whiteSpace: 'pre-wrap',
                      display: '-webkit-box',
                      WebkitLineClamp: 3,
                      WebkitBoxOrient: 'vertical',
                      overflow: 'hidden'
                    }}
                  >
                    {item.output}
                  </p>
                )}

                <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', justifyContent: 'space-between', alignItems: 'center' }}>
                  <button
                    type="button"
                    className="btn-ghost"
                    onClick={() => setExpandedId(expanded ? null : item.id)}
                  >
                    {expanded ? 'Réduire' : 'Afficher tout'}
                  </button>

                  <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
                    <button
                      type="button"
                      className="btn-outline"
                      style={{ minHeight: 38, fontSize: 12, padding: '0 12px' }}
                      onClick={() => onReuseContent(item)}
                    >
                      <ReplayIcon size={14} /> Réutiliser
                    </button>
                    <button
                      type="button"
                      className="btn-outline"
                      style={{ minHeight: 38, fontSize: 12, padding: '0 12px' }}
                      onClick={() => onCopyText(item.output, 'Contenu copié dans le presse-papiers !')}
                    >
                      <CopyIcon size={14} /> Copier
                    </button>
                    <button
                      type="button"
                      className="btn-outline"
                      style={{ minHeight: 38, fontSize: 12, padding: '0 12px' }}
                      onClick={() =>
                        onSendToPlanner({
                          title: item.topic,
                          platform: item.platform,
                          notes: item.output.slice(0, 320)
                        })
                      }
                    >
                      <CalendarIcon size={14} /> Planifier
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
                      aria-label={`Supprimer ${item.title}`}
                      onClick={() => setConfirmDelete(item)}
                    >
                      <TrashIcon size={14} />
                    </button>
                  </div>
                </div>
              </article>
            );
          })}
        </div>
      )}

      <Footer onOpenPricing={onOpenPricing} />

      {confirmDelete && (
        <div
          className="modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-label="Confirmer la suppression"
          onClick={() => setConfirmDelete(null)}
        >
          <div className="modal-panel" style={{ maxWidth: 420 }} onClick={(e) => e.stopPropagation()}>
            <h3 style={{ fontSize: 18 }}>Supprimer cette création ?</h3>
            <p style={{ fontSize: 14, color: '#CBD5E1', lineHeight: 1.5 }}>
              « {confirmDelete.title} » sera retirée définitivement de votre historique local.
            </p>
            <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end' }}>
              <button type="button" className="btn-outline" onClick={() => setConfirmDelete(null)}>
                Annuler
              </button>
              <button
                type="button"
                className="btn-primary"
                style={{ background: '#E11D48' }}
                onClick={() => {
                  onDeleteContent(confirmDelete.id);
                  setConfirmDelete(null);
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
