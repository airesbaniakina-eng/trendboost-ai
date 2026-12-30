import { useState } from 'react';
import { Footer } from '../components/Footer.tsx';
import {
  BulbIcon,
  CalendarIcon,
  ChevronRightIcon,
  CloseIcon,
  HashIcon,
  LockIcon,
  RocketIcon,
  ScriptIcon,
  ShieldIcon,
  SparklesIcon,
  TextIcon
} from '../components/Icons.tsx';
import { LogoMark, StatusPill } from '../components/UiPrimitives.tsx';

export function LandingScreen({
  onEnterDemo,
  onViewPricing
}: {
  onEnterDemo: () => void;
  onViewPricing: () => void;
}) {
  const [authModalOpen, setAuthModalOpen] = useState(false);

  const features = [
    {
      icon: ScriptIcon,
      color: '#38BDF8',
      bg: '#102A54',
      title: 'Scripts viraux structurés',
      desc: 'Accroche 0–3s, rythme principal, conseils montage et CTA prêts à tourner.'
    },
    {
      icon: HashIcon,
      color: '#A855F7',
      bg: '#2B184B',
      title: '20 hashtags intelligents',
      desc: 'Classés en Populaires, De niche et Descriptifs avec copie individuelle ou globale.'
    },
    {
      icon: BulbIcon,
      color: '#3B82F6',
      bg: '#102A54',
      title: '10 idées prêtes à filmer',
      desc: 'Titre accrocheur, description, hook d’ouverture et format recommandé par niche.'
    },
    {
      icon: TextIcon,
      color: '#10B981',
      bg: '#063427',
      title: '5 descriptions SEO',
      desc: 'Accroche, corps du texte, appel à l’action et hashtags prêts à copier.'
    }
  ];

  const steps = [
    { num: '01', title: 'Choisissez un outil', desc: 'Script, hashtags, idées, descriptions ou calendrier.' },
    { num: '02', title: 'Décrivez votre niche', desc: 'Sélectionnez la plateforme (TikTok, Shorts, Reels) et la langue.' },
    { num: '03', title: 'Copiez & planifiez', desc: 'Sauvegardez vos favoris et organisez votre semaine en 1 clic.' }
  ];

  return (
    <div className="landing-wrap">
      <header
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          gap: 12,
          flexWrap: 'wrap'
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
          <LogoMark size={40} />
          <div>
            <div className="font-display" style={{ fontSize: 19, fontWeight: 700, color: '#F8FAFC' }}>
              TrendBoost AI
            </div>
            <div style={{ fontSize: 11, color: '#94A3B8', letterSpacing: '0.03em' }}>
              Studio web créateur • Gratuit
            </div>
          </div>
        </div>

        <nav style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }} aria-label="Menu accueil">
          <button type="button" className="btn-ghost" onClick={onViewPricing}>
            Tarifs
          </button>
          <button type="button" className="btn-ghost" onClick={() => setAuthModalOpen(true)}>
            Connexion
          </button>
          <button type="button" className="btn-primary" style={{ minHeight: 42, padding: '0 16px' }} onClick={onEnterDemo}>
            Essayer gratuitement
          </button>
        </nav>
      </header>

      <section className="hero-grid" aria-labelledby="hero-headline">
        <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
          <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
            <StatusPill text="MODE DÉMO 100 % GRATUIT" bg="#063427" color="#10B981" />
            <StatusPill text="CHROME PC & ANDROID" bg="#102A54" color="#38BDF8" />
          </div>

          <h1 id="hero-headline" className="hero-title">
            Passez de l’idée à la{' '}
            <span className="gradient-text">vidéo virale</span> en quelques secondes.
          </h1>

          <p style={{ fontSize: 16, color: '#CBD5E1', lineHeight: 1.6, maxWidth: 560 }}>
            TrendBoost AI réunit 5 outils pensés pour TikTok, YouTube Shorts et Instagram Reels :
            générateur de scripts, hashtags, idées virales, descriptions SEO et planificateur éditorial.
          </p>

          <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap', paddingTop: 4 }}>
            <button type="button" className="btn-primary" onClick={onEnterDemo}>
              <RocketIcon size={18} />
              Essayer gratuitement (Mode Démo)
            </button>
            <button type="button" className="btn-outline" onClick={onViewPricing}>
              Voir les offres
              <ChevronRightIcon size={16} />
            </button>
          </div>

          <p style={{ fontSize: 12, color: '#94A3B8' }}>
            Aucune carte bancaire • Aucune inscription obligatoire • Données sauvegardées dans votre navigateur.
          </p>
        </div>

        <aside className="hero-visual" aria-label="Aperçu des 5 outils TrendBoost AI">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span style={{ fontSize: 12, fontWeight: 700, color: '#38BDF8', letterSpacing: '0.06em' }}>
              VOTRE STUDIO CRÉATEUR
            </span>
            <StatusPill text="5 OUTILS" bg="#2B184B" color="#A855F7" />
          </div>

          {[
            { icon: ScriptIcon, label: 'Script TikTok & Shorts', sub: 'Hook + rythme + CTA', color: '#38BDF8' },
            { icon: HashIcon, label: '20 Hashtags classés', sub: 'Populaires, niche & descriptifs', color: '#A855F7' },
            { icon: BulbIcon, label: '10 Idées virales', sub: 'Titre, hook & format conseillé', color: '#3B82F6' },
            { icon: TextIcon, label: '5 Descriptions SEO', sub: 'Accroche, corps, CTA & tags', color: '#10B981' },
            { icon: CalendarIcon, label: 'Planificateur éditorial', sub: 'Vues semaine/mois + statuts', color: '#F59E0B' }
          ].map(({ icon: Icon, label, sub, color }) => (
            <div
              key={label}
              style={{
                display: 'flex',
                alignItems: 'center',
                gap: 12,
                padding: '10px 12px',
                borderRadius: 14,
                background: 'rgba(7, 11, 24, 0.72)',
                border: '1px solid rgba(36, 52, 88, 0.9)'
              }}
            >
              <span
                style={{
                  width: 36,
                  height: 36,
                  borderRadius: 10,
                  background: `${color}22`,
                  display: 'inline-flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  flexShrink: 0
                }}
              >
                <Icon size={18} color={color} />
              </span>
              <div style={{ minWidth: 0 }}>
                <div style={{ fontSize: 13, fontWeight: 700, color: '#F8FAFC' }}>{label}</div>
                <div style={{ fontSize: 12, color: '#94A3B8' }}>{sub}</div>
              </div>
            </div>
          ))}
        </aside>
      </section>

      <section aria-labelledby="features-heading" style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
        <h2 id="features-heading" style={{ fontSize: 24 }}>
          Tout ce qu’il faut pour publier plus souvent
        </h2>
        <div className="grid-4">
          {features.map(({ icon: Icon, color, bg, title, desc }) => (
            <article key={title} className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
              <span
                style={{
                  width: 42,
                  height: 42,
                  borderRadius: 12,
                  background: bg,
                  display: 'inline-flex',
                  alignItems: 'center',
                  justifyContent: 'center'
                }}
              >
                <Icon size={20} color={color} />
              </span>
              <h3 style={{ fontSize: 16 }}>{title}</h3>
              <p style={{ fontSize: 13, color: '#94A3B8', lineHeight: 1.5 }}>{desc}</p>
            </article>
          ))}
        </div>
      </section>

      <section aria-labelledby="workflow-heading" style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
        <h2 id="workflow-heading" style={{ fontSize: 24 }}>
          Comment ça fonctionne
        </h2>
        <div className="grid-3-wide">
          {steps.map((step) => (
            <div key={step.num} className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
              <span className="font-display" style={{ fontSize: 22, fontWeight: 700, color: '#38BDF8' }}>
                {step.num}
              </span>
              <h3 style={{ fontSize: 16 }}>{step.title}</h3>
              <p style={{ fontSize: 13, color: '#94A3B8', lineHeight: 1.5 }}>{step.desc}</p>
            </div>
          ))}
        </div>
      </section>

      <section
        className="glass-card"
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          gap: 16,
          flexWrap: 'wrap',
          borderColor: 'rgba(16, 185, 129, 0.35)'
        }}
      >
        <div style={{ display: 'flex', alignItems: 'flex-start', gap: 12, maxWidth: 680 }}>
          <span
            style={{
              width: 42,
              height: 42,
              borderRadius: 12,
              background: '#063427',
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              flexShrink: 0
            }}
          >
            <ShieldIcon size={20} color="#10B981" />
          </span>
          <div>
            <h3 style={{ fontSize: 16 }}>Sécurité &amp; transparence</h3>
            <p style={{ fontSize: 13, color: '#CBD5E1', lineHeight: 1.5, marginTop: 4 }}>
              Aucune clé API secrète n’est exposée dans le navigateur, aucun service payant n’est activé automatiquement
              et toutes vos créations restent en sécurité dans le stockage local de votre appareil.
            </p>
          </div>
        </div>
        <button type="button" className="btn-primary" onClick={onEnterDemo}>
          <SparklesIcon size={16} />
          Ouvrir le studio
        </button>
      </section>

      <Footer onOpenPricing={onViewPricing} />

      {authModalOpen && (
        <div
          className="modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-label="Connexion cloud optionnelle"
          onClick={() => setAuthModalOpen(false)}
        >
          <div className="modal-panel" onClick={(e) => e.stopPropagation()}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h3 style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 18 }}>
                <LockIcon size={18} color="#38BDF8" /> Connexion &amp; Mode Démo
              </h3>
              <button
                type="button"
                className="btn-icon"
                aria-label="Fermer"
                onClick={() => setAuthModalOpen(false)}
              >
                <CloseIcon size={18} />
              </button>
            </div>
            <p style={{ fontSize: 14, color: '#CBD5E1', lineHeight: 1.55 }}>
              Cette version web fonctionne actuellement en <strong>Mode Démo complet</strong> : aucune connexion Google
              n’est nécessaire pour tester les 5 outils, enregistrer vos favoris et planifier vos publications.
            </p>
            <p style={{ fontSize: 13, color: '#94A3B8', lineHeight: 1.55 }}>
              Pour activer la synchronisation cloud et l’IA Gemini en direct plus tard, vous pourrez connecter
              Firebase (offre gratuite Spark) et un proxy serveur sécurisé afin de ne jamais exposer vos clés API
              dans le navigateur.
            </p>
            <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end', flexWrap: 'wrap' }}>
              <button type="button" className="btn-outline" onClick={() => setAuthModalOpen(false)}>
                Fermer
              </button>
              <button
                type="button"
                className="btn-primary"
                onClick={() => {
                  setAuthModalOpen(false);
                  onEnterDemo();
                }}
              >
                Continuer en Mode Démo
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
