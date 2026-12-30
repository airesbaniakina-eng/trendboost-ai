import type { AppTab } from '../types/models.ts';
import { CalendarIcon, CrownIcon, DashboardIcon, HistoryIcon, SparklesIcon } from './Icons.tsx';
import { LogoMark, StatusPill } from './UiPrimitives.tsx';

const NAV_ITEMS: { id: AppTab; label: string; icon: typeof DashboardIcon }[] = [
  { id: 'dashboard', label: 'Accueil', icon: DashboardIcon },
  { id: 'tools', label: 'Outils IA', icon: SparklesIcon },
  { id: 'planner', label: 'Planning', icon: CalendarIcon },
  { id: 'history', label: 'Historique', icon: HistoryIcon },
  { id: 'pricing', label: 'Tarifs', icon: CrownIcon }
];

export function NavigationRail({
  activeTab,
  onSelectTab,
  onGoLanding
}: {
  activeTab: AppTab;
  onSelectTab: (tab: AppTab) => void;
  onGoLanding: () => void;
}) {
  return (
    <nav className="nav-rail" aria-label="Navigation principale">
      <button
        type="button"
        className="nav-rail-header"
        onClick={onGoLanding}
        title="Retour à la page d’accueil"
      >
        <LogoMark size={38} />
        <StatusPill text="DÉMO" bg="#3B2506" color="#F59E0B" />
      </button>

      {NAV_ITEMS.map(({ id, label, icon: Icon }) => {
        const active = activeTab === id;
        return (
          <button
            key={id}
            type="button"
            className={`nav-rail-item ${active ? 'active' : ''}`}
            aria-current={active ? 'page' : undefined}
            onClick={() => onSelectTab(id)}
          >
            <Icon size={20} color={active ? '#38BDF8' : '#94A3B8'} />
            <span>{label}</span>
          </button>
        );
      })}
    </nav>
  );
}

export function BottomNav({
  activeTab,
  onSelectTab
}: {
  activeTab: AppTab;
  onSelectTab: (tab: AppTab) => void;
}) {
  return (
    <nav className="bottom-nav" aria-label="Navigation mobile">
      {NAV_ITEMS.map(({ id, label, icon: Icon }) => {
        const active = activeTab === id;
        return (
          <button
            key={id}
            type="button"
            className={`bottom-nav-item ${active ? 'active' : ''}`}
            aria-current={active ? 'page' : undefined}
            onClick={() => onSelectTab(id)}
          >
            <Icon size={20} color={active ? '#38BDF8' : '#94A3B8'} />
            <span>{label}</span>
          </button>
        );
      })}
    </nav>
  );
}
