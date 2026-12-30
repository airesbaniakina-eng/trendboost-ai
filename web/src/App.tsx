import { useCallback, useEffect, useRef, useState } from 'react';
import { BottomNav, NavigationRail } from './components/NavigationChrome.tsx';
import {
  copyTextToClipboard,
  loadContents,
  loadPosts,
  resetAllDemoData,
  saveContents,
  savePosts
} from './data/storage.ts';
import { AiToolsScreen } from './screens/AiToolsScreen.tsx';
import { DashboardScreen } from './screens/DashboardScreen.tsx';
import { HistoryScreen } from './screens/HistoryScreen.tsx';
import { LandingScreen } from './screens/LandingScreen.tsx';
import { PlannerScreen } from './screens/PlannerScreen.tsx';
import { PricingScreen } from './screens/PricingScreen.tsx';
import {
  AI_TOOL_META,
  type AiGenerationResult,
  type AiToolType,
  type AppTab,
  type ContentLanguage,
  type ContentPlatform,
  type GeneratedContent,
  type PlannedPost,
  type PlannerPrefill,
  STATUS_META,
  type WeeklyStrategySuggestion
} from './types/models.ts';

function makeId(prefix: string): string {
  return `${prefix}_${Date.now()}_${Math.random().toString(36).slice(2, 7)}`;
}

export function App() {
  const [enteredWorkspace, setEnteredWorkspace] = useState(false);
  const [activeTab, setActiveTab] = useState<AppTab>('dashboard');
  const [selectedTool, setSelectedTool] = useState<AiToolType>('SCRIPT');
  const [historyFavoritesOnly, setHistoryFavoritesOnly] = useState(false);

  const [contents, setContents] = useState<GeneratedContent[]>(() => loadContents());
  const [posts, setPosts] = useState<PlannedPost[]>(() => loadPosts());

  const [reusePayload, setReusePayload] = useState<{
    toolType: AiToolType;
    topic: string;
    platform: ContentPlatform;
    language: ContentLanguage;
    tone: string;
  } | null>(null);
  const [reuseEventId, setReuseEventId] = useState(0);
  const [plannerPrefill, setPlannerPrefill] = useState<PlannerPrefill | null>(null);

  const [toast, setToast] = useState<string | null>(null);
  const toastTimerRef = useRef<number | null>(null);

  const showToast = useCallback((message: string) => {
    setToast(message);
    if (toastTimerRef.current !== null) window.clearTimeout(toastTimerRef.current);
    toastTimerRef.current = window.setTimeout(() => setToast(null), 2600);
  }, []);

  useEffect(() => {
    saveContents(contents);
  }, [contents]);

  useEffect(() => {
    savePosts(posts);
  }, [posts]);

  useEffect(() => {
    return () => {
      if (toastTimerRef.current !== null) window.clearTimeout(toastTimerRef.current);
    };
  }, []);

  const handleCopyText = useCallback(
    async (text: string, message: string) => {
      const ok = await copyTextToClipboard(text);
      showToast(ok ? message : 'Copie impossible : sélectionnez le texte manuellement.');
    },
    [showToast]
  );

  const handleSaveToHistory = useCallback(
    (res: AiGenerationResult) => {
      const newItem: GeneratedContent = {
        id: makeId('content'),
        toolType: res.toolType,
        platform: res.platform,
        title: `${AI_TOOL_META[res.toolType].shortName} • ${res.topic.slice(0, 48)}`,
        topic: res.topic,
        output: res.text,
        tone: res.tone,
        language: res.language,
        favorite: false,
        isDemoSample: res.isDemoSample,
        createdAt: new Date().toISOString()
      };
      setContents((prev) => [newItem, ...prev]);
      showToast('Enregistré dans votre historique local.');
    },
    [showToast]
  );

  const handleToggleFavorite = useCallback((id: string) => {
    setContents((prev) =>
      prev.map((item) => (item.id === id ? { ...item, favorite: !item.favorite } : item))
    );
  }, []);

  const handleDeleteContent = useCallback(
    (id: string) => {
      setContents((prev) => prev.filter((item) => item.id !== id));
      showToast('Création supprimée.');
    },
    [showToast]
  );

  const handleReuseContent = useCallback((item: GeneratedContent) => {
    setSelectedTool(item.toolType);
    setReusePayload({
      toolType: item.toolType,
      topic: item.topic,
      platform: item.platform,
      language: item.language,
      tone: item.tone
    });
    setReuseEventId((prev) => prev + 1);
    setEnteredWorkspace(true);
    setActiveTab('tools');
  }, []);

  const handleSendToPlanner = useCallback((prefill: PlannerPrefill) => {
    setPlannerPrefill(prefill);
    setEnteredWorkspace(true);
    setActiveTab('planner');
  }, []);

  const handleClearPrefill = useCallback(() => {
    setPlannerPrefill(null);
  }, []);

  const handleUpsertPost = useCallback(
    (data: Omit<PlannedPost, 'id' | 'updatedAt'>, existingId?: string) => {
      const now = new Date().toISOString();
      if (existingId) {
        setPosts((prev) =>
          prev.map((p) => (p.id === existingId ? { ...p, ...data, updatedAt: now } : p))
        );
        showToast('Publication mise à jour.');
      } else {
        setPosts((prev) => [{ ...data, id: makeId('post'), updatedAt: now }, ...prev]);
        showToast('Publication ajoutée au calendrier.');
      }
    },
    [showToast]
  );

  const handleCyclePostStatus = useCallback(
    (id: string) => {
      setPosts((prev) =>
        prev.map((p) => {
          if (p.id !== id) return p;
          const next = STATUS_META[p.status].next;
          showToast(`Statut : ${STATUS_META[next].label}`);
          return { ...p, status: next, updatedAt: new Date().toISOString() };
        })
      );
    },
    [showToast]
  );

  const handleDeletePost = useCallback(
    (id: string) => {
      setPosts((prev) => prev.filter((p) => p.id !== id));
      showToast('Publication supprimée.');
    },
    [showToast]
  );

  const handleAddStrategySuggestions = useCallback(
    (items: WeeklyStrategySuggestion[]) => {
      const now = new Date().toISOString();
      const mapped: PlannedPost[] = items.map((s) => ({
        id: makeId('strat'),
        title: s.title,
        platform: s.platform,
        scheduledDate: s.isoDate,
        scheduledTime: s.time,
        status: 'IDEA',
        notes: `${s.description}\nHook : ${s.hook}`,
        updatedAt: now
      }));
      setPosts((prev) => [...mapped, ...prev]);
      showToast(
        items.length === 1
          ? 'Publication ajoutée au calendrier.'
          : `${items.length} publications ajoutées au calendrier.`
      );
    },
    [showToast]
  );

  const handleResetDemoData = useCallback(() => {
    const fresh = resetAllDemoData();
    setContents(fresh.contents);
    setPosts(fresh.posts);
    showToast('Données de démonstration réinitialisées.');
  }, [showToast]);

  const handleOpenHistory = useCallback((favoritesOnly: boolean) => {
    setHistoryFavoritesOnly(favoritesOnly);
    setEnteredWorkspace(true);
    setActiveTab('history');
  }, []);

  if (!enteredWorkspace) {
    return (
      <>
        <LandingScreen
          onEnterDemo={() => {
            setEnteredWorkspace(true);
            setActiveTab('dashboard');
          }}
          onViewPricing={() => {
            setEnteredWorkspace(true);
            setActiveTab('pricing');
          }}
        />
        {toast && (
          <div className="toast" role="status" aria-live="polite">
            {toast}
          </div>
        )}
      </>
    );
  }

  return (
    <div className="app-shell">
      <NavigationRail
        activeTab={activeTab}
        onSelectTab={(tab) => {
          if (tab === 'history') setHistoryFavoritesOnly(false);
          setActiveTab(tab);
        }}
        onGoLanding={() => setEnteredWorkspace(false)}
      />

      <div className="app-main-wrap">
        <div className="demo-top-bar">
          <span>
            Mode Démo gratuit • Sauvegarde locale navigateur • Aucun service payant activé
          </span>
        </div>

        <main className="workspace-content">
          {activeTab === 'dashboard' && (
            <DashboardScreen
              contents={contents}
              posts={posts}
              onOpenTool={(tool) => {
                setSelectedTool(tool);
                setActiveTab('tools');
              }}
              onOpenPlanner={() => setActiveTab('planner')}
              onOpenHistory={handleOpenHistory}
              onOpenPricing={() => setActiveTab('pricing')}
              onReuseContent={handleReuseContent}
            />
          )}

          {activeTab === 'tools' && (
            <AiToolsScreen
              selectedTool={selectedTool}
              onSelectTool={setSelectedTool}
              reusePayload={reusePayload}
              reuseEventId={reuseEventId}
              onSaveToHistory={handleSaveToHistory}
              onSendToPlanner={handleSendToPlanner}
              onCopyText={handleCopyText}
              onOpenPricing={() => setActiveTab('pricing')}
            />
          )}

          {activeTab === 'planner' && (
            <PlannerScreen
              posts={posts}
              prefill={plannerPrefill}
              onClearPrefill={handleClearPrefill}
              onUpsertPost={handleUpsertPost}
              onCycleStatus={handleCyclePostStatus}
              onDeletePost={handleDeletePost}
              onAddStrategySuggestions={handleAddStrategySuggestions}
              onOpenPricing={() => setActiveTab('pricing')}
            />
          )}

          {activeTab === 'history' && (
            <HistoryScreen
              contents={contents}
              initialFavoritesOnly={historyFavoritesOnly}
              onToggleFavorite={handleToggleFavorite}
              onReuseContent={handleReuseContent}
              onSendToPlanner={handleSendToPlanner}
              onCopyText={handleCopyText}
              onDeleteContent={handleDeleteContent}
              onOpenTools={() => setActiveTab('tools')}
              onOpenPricing={() => setActiveTab('pricing')}
            />
          )}

          {activeTab === 'pricing' && (
            <PricingScreen
              onResetDemoData={handleResetDemoData}
              onExitDemo={() => setEnteredWorkspace(false)}
            />
          )}
        </main>
      </div>

      <BottomNav
        activeTab={activeTab}
        onSelectTab={(tab) => {
          if (tab === 'history') setHistoryFavoritesOnly(false);
          setActiveTab(tab);
        }}
      />

      {toast && (
        <div className="toast" role="status" aria-live="polite">
          {toast}
        </div>
      )}
    </div>
  );
}

export default App;
