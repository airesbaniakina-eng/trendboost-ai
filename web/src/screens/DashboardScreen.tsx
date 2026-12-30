import { Footer } from '../components/Footer.tsx';
import {
  CalendarIcon,
  ChevronRightIcon,
  HeartIcon,
  RocketIcon,
  SparklesIcon
} from '../components/Icons.tsx';
import { StatusPill, ToolIcon } from '../components/UiPrimitives.tsx';
import { formatFriendlyDate } from '../data/calendarUtils.ts';
import {
  AI_TOOL_META,
  type AiToolType,
  type GeneratedContent,
  PLATFORM_META,
  type PlannedPost,
  STATUS_META
} from '../types/models.ts';

const TOOLS_ORDER: AiToolType[] = ['SCRIPT', 'HASHTAGS', 'IDEAS', 'DESCRIPTION'];

export function DashboardScreen({
  contents,
  posts,
  onOpenTool,
  onOpenPlanner,
  onOpenHistory,
  onOpenPricing,
  onReuseContent
}: {
  contents: GeneratedContent[];
  posts: PlannedPost[];
  onOpenTool: (tool: AiToolType) => void;
  onOpenPlanner: () => void;
  onOpenHistory: (favoritesOnly: boolean) => void;
  onOpenPricing: () => void;
  onReuseContent: (item: GeneratedContent) => void;
}) {
  const favoritesCount = contents.filter((c) => c.favorite).length;
  const scheduledCount = posts.filter((p) => p.status !== 'PUBLISHED').length;
  const publishedCount = posts.filter((p) => p.status === 'PUBLISHED').length;

  const countsByTool: Record<AiToolType, number> = {
    SCRIPT: contents.filter((c) => c.toolType === 'SCRIPT').length,
    HASHTAGS: contents.filter((c) => c.toolType === 'HASHTAGS').length,
    IDEAS: contents.filter((c) => c.toolType === 'IDEAS').length,
    DESCRIPTION: contents.filter((c) => c.toolType === 'DESCRIPTION').length
  };
  const totalGenerated = Math.max(contents.length, 1);

  const upcomingPosts = [...posts]
    .sort((a, b) => a.scheduledDate.localeCompare(b.scheduledDate))
    .slice(0, 4);

  const recentContents = [...contents]
    .sort((a, b) => b.createdAt.localeCompare(a.createdAt))
    .slice(0, 4);

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">Tableau de bord</h1>
          <p className="page-subtitle">
            Pilotez vos scripts, hashtags, idées, descriptions et votre calendrier depuis Chrome.
          </p>
        </div>
        <StatusPill text="MODE DÉMO LOCAL" bg="#3B2506" color="#F59E0B" />
      </div>

      <section
        className="glass-card"
        style={{
          background:
            'radial-gradient(circle at 12% 18%, rgba(56, 189, 248, 0.24), transparent 46%), radial-gradient(circle at 86% 80%, rgba(168, 85, 247, 0.24), transparent 44%), rgba(18, 27, 51, 0.96)',
          borderColor: 'rgba(56, 189, 248, 0.35)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          gap: 18,
          flexWrap: 'wrap'
        }}
      >
        <div style={{ maxWidth: 580, display: 'flex', flexDirection: 'column', gap: 8 }}>
          <span style={{ fontSize: 11, fontWeight: 700, color: '#38BDF8', letterSpacing: '0.06em' }}>
            STUDIO TRENDBOOST AI
          </span>
          <h2 style={{ fontSize: 22 }}>Prêt à préparer votre prochaine vidéo virale ?</h2>
          <p style={{ fontSize: 14, color: '#CBD5E1', lineHeight: 1.5 }}>
            Générez un script en 1 clic, obtenez 20 hashtags pertinents ou planifiez votre semaine complète.
          </p>
        </div>
        <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
          <button type="button" className="btn-primary" onClick={() => onOpenTool('SCRIPT')}>
            <SparklesIcon size={17} />
            Nouveau script
          </button>
          <button type="button" className="btn-outline" onClick={onOpenPlanner}>
            <CalendarIcon size={17} />
            Planifier
          </button>
        </div>
      </section>

      <section aria-label="Statistiques clés" className="grid-4">
        {[
          {
            label: 'Contenus IA',
            value: contents.length,
            color: '#38BDF8',
            onClick: () => onOpenHistory(false)
          },
          {
            label: 'Favoris',
            value: favoritesCount,
            color: '#A855F7',
            onClick: () => onOpenHistory(true)
          },
          {
            label: 'Planifiés',
            value: scheduledCount,
            color: '#F59E0B',
            onClick: onOpenPlanner
          },
          {
            label: 'Publiés',
            value: publishedCount,
            color: '#10B981',
            onClick: onOpenPlanner
          }
        ].map((kpi) => (
          <button
            key={kpi.label}
            type="button"
            className="glass-card glass-card-interactive"
            style={{ textAlign: 'left', display: 'flex', flexDirection: 'column', gap: 6 }}
            onClick={kpi.onClick}
          >
            <span style={{ fontSize: 12, color: '#94A3B8', fontWeight: 600 }}>{kpi.label}</span>
            <span className="font-display" style={{ fontSize: 28, fontWeight: 700, color: kpi.color }}>
              {kpi.value}
            </span>
          </button>
        ))}
      </section>

      <section className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
          <h2 style={{ fontSize: 17 }}>Répartition par outil</h2>
          <span style={{ fontSize: 12, color: '#94A3B8' }}>{contents.length} création(s) enregistrée(s)</span>
        </div>

        <div className="stats-bar" aria-hidden="true">
          {TOOLS_ORDER.map((tool) => {
            const pct = (countsByTool[tool] / totalGenerated) * 100;
            if (pct === 0) return null;
            return (
              <div
                key={tool}
                className="stats-bar-seg"
                style={{ width: `${pct}%`, background: AI_TOOL_META[tool].accent }}
              />
            );
          })}
        </div>

        <div className="grid-4">
          {TOOLS_ORDER.map((tool) => {
            const meta = AI_TOOL_META[tool];
            return (
              <button
                key={tool}
                type="button"
                onClick={() => onOpenTool(tool)}
                style={{
                  background: '#070B18',
                  border: `1px solid ${meta.accent}33`,
                  borderRadius: 12,
                  padding: 12,
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  textAlign: 'left',
                  gap: 8
                }}
              >
                <div style={{ display: 'flex', alignItems: 'center', gap: 8, minWidth: 0 }}>
                  <ToolIcon tool={tool} size={17} color={meta.accent} />
                  <span style={{ fontSize: 13, color: '#E2E8F0', fontWeight: 600 }}>{meta.shortName}</span>
                </div>
                <span className="font-display" style={{ fontSize: 18, fontWeight: 700, color: meta.accent }}>
                  {countsByTool[tool]}
                </span>
              </button>
            );
          })}
        </div>
      </section>

      <section style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <h2 style={{ fontSize: 18 }}>Accès rapide aux 5 outils</h2>
        <div className="grid-3-wide">
          {TOOLS_ORDER.map((tool) => {
            const meta = AI_TOOL_META[tool];
            return (
              <button
                key={tool}
                type="button"
                className="glass-card glass-card-interactive"
                style={{ textAlign: 'left', display: 'flex', flexDirection: 'column', gap: 10 }}
                onClick={() => onOpenTool(tool)}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', width: '100%' }}>
                  <span
                    style={{
                      width: 40,
                      height: 40,
                      borderRadius: 12,
                      background: meta.container,
                      display: 'inline-flex',
                      alignItems: 'center',
                      justifyContent: 'center'
                    }}
                  >
                    <ToolIcon tool={tool} size={20} color={meta.accent} />
                  </span>
                  <ChevronRightIcon size={17} color="#64748B" />
                </div>
                <div>
                  <div style={{ fontWeight: 700, fontSize: 15, color: '#F8FAFC' }}>{meta.displayName}</div>
                  <p style={{ fontSize: 12, color: '#94A3B8', marginTop: 4, lineHeight: 1.45 }}>
                    {meta.description}
                  </p>
                </div>
              </button>
            );
          })}

          <button
            type="button"
            className="glass-card glass-card-interactive"
            style={{ textAlign: 'left', display: 'flex', flexDirection: 'column', gap: 10 }}
            onClick={onOpenPlanner}
          >
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', width: '100%' }}>
              <span
                style={{
                  width: 40,
                  height: 40,
                  borderRadius: 12,
                  background: '#3B2506',
                  display: 'inline-flex',
                  alignItems: 'center',
                  justifyContent: 'center'
                }}
              >
                <CalendarIcon size={20} color="#F59E0B" />
              </span>
              <ChevronRightIcon size={17} color="#64748B" />
            </div>
            <div>
              <div style={{ fontWeight: 700, fontSize: 15, color: '#F8FAFC' }}>Planificateur de contenu</div>
              <p style={{ fontSize: 12, color: '#94A3B8', marginTop: 4, lineHeight: 1.45 }}>
                Calendrier hebdomadaire &amp; mensuel avec codes couleurs, statuts et stratégie sur 7 jours.
              </p>
            </div>
          </button>
        </div>
      </section>

      <div className="split-wide">
        <section className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <h2 style={{ fontSize: 17 }}>Prochaines publications</h2>
            <button type="button" className="btn-ghost" onClick={onOpenPlanner}>
              Voir tout
            </button>
          </div>
          {upcomingPosts.length === 0 ? (
            <p style={{ fontSize: 13, color: '#94A3B8' }}>Aucune publication planifiée pour le moment.</p>
          ) : (
            upcomingPosts.map((post) => {
              const pMeta = PLATFORM_META[post.platform];
              const sMeta = STATUS_META[post.status];
              return (
                <button
                  key={post.id}
                  type="button"
                  onClick={onOpenPlanner}
                  style={{
                    background: '#070B18',
                    border: '1px solid #1C2947',
                    borderRadius: 12,
                    padding: 12,
                    textAlign: 'left',
                    display: 'flex',
                    flexDirection: 'column',
                    gap: 6
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                    <span style={{ fontSize: 12, color: pMeta.accent, fontWeight: 600 }}>
                      {pMeta.displayName} • {formatFriendlyDate(post.scheduledDate)}
                      {post.scheduledTime ? ` à ${post.scheduledTime}` : ''}
                    </span>
                    <StatusPill text={sMeta.label} bg={sMeta.bg} color={sMeta.color} />
                  </div>
                  <div style={{ fontSize: 14, fontWeight: 600, color: '#F8FAFC' }}>{post.title}</div>
                </button>
              );
            })
          )}
        </section>

        <section className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <h2 style={{ fontSize: 17 }}>Créations récentes</h2>
            <button type="button" className="btn-ghost" onClick={() => onOpenHistory(false)}>
              Historique
            </button>
          </div>
          {recentContents.length === 0 ? (
            <p style={{ fontSize: 13, color: '#94A3B8' }}>Vos générations apparaîtront ici.</p>
          ) : (
            recentContents.map((item) => {
              const tMeta = AI_TOOL_META[item.toolType];
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => onReuseContent(item)}
                  style={{
                    background: '#070B18',
                    border: '1px solid #1C2947',
                    borderRadius: 12,
                    padding: 12,
                    textAlign: 'left',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    gap: 10
                  }}
                >
                  <div style={{ display: 'flex', alignItems: 'center', gap: 10, minWidth: 0 }}>
                    <ToolIcon tool={item.toolType} size={17} color={tMeta.accent} />
                    <div style={{ minWidth: 0 }}>
                      <div style={{ fontSize: 14, fontWeight: 600, color: '#F8FAFC', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                        {item.title}
                      </div>
                      <div style={{ fontSize: 12, color: '#94A3B8' }}>
                        {PLATFORM_META[item.platform].displayName} • {item.language}
                      </div>
                    </div>
                  </div>
                  {item.favorite && <HeartIcon size={15} color="#FB7185" filled />}
                </button>
              );
            })
          )}
        </section>
      </div>

      <section
        className="glass-card"
        style={{
          display: 'flex',
          alignItems: 'flex-start',
          gap: 12,
          borderColor: 'rgba(168, 85, 247, 0.35)'
        }}
      >
        <RocketIcon size={20} color="#A855F7" />
        <div style={{ fontSize: 13, color: '#CBD5E1', lineHeight: 1.55 }}>
          <strong style={{ color: '#F8FAFC' }}>Astuce créateur :</strong> Commencez par générer 10 idées dans
          votre niche, transformez la meilleure en script structuré puis envoyez-la directement dans le Planificateur
          pour ne jamais manquer un créneau de publication.
        </div>
      </section>

      <Footer onOpenPricing={onOpenPricing} />
    </div>
  );
}
