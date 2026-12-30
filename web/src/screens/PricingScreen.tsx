import { useState } from 'react';
import { Footer } from '../components/Footer.tsx';
import {
  CheckIcon,
  CloseIcon,
  CrownIcon,
  RefreshIcon,
  ShieldIcon
} from '../components/Icons.tsx';
import { StatusPill } from '../components/UiPrimitives.tsx';

interface PlanDef {
  id: 'free' | 'starter' | 'pro';
  name: string;
  badge?: string;
  monthlyPrice: string;
  annualPrice: string;
  subtitle: string;
  accent: string;
  features: string[];
  cta: string;
}

const PLANS: PlanDef[] = [
  {
    id: 'free',
    name: 'Free',
    badge: 'ACTIF EN DÉMO',
    monthlyPrice: '0 €',
    annualPrice: '0 €',
    subtitle: 'Idéal pour découvrir les 5 outils sans carte bancaire.',
    accent: '#10B981',
    features: [
      'Accès complet aux 5 outils en Mode Démo',
      'Historique & favoris locaux dans le navigateur',
      'Planificateur hebdomadaire & mensuel',
      'Copie rapide individuelle et globale',
      'Aucune carte bancaire requise'
    ],
    cta: 'Plan actuel (Gratuit)'
  },
  {
    id: 'starter',
    name: 'Starter',
    badge: 'POPULAIRE',
    monthlyPrice: '9 €',
    annualPrice: '7 €',
    subtitle: 'Pour les créateurs réguliers qui veulent passer à la vitesse supérieure.',
    accent: '#38BDF8',
    features: [
      'Tout ce qui est inclus dans Free',
      'Générations IA cloud étendues (à venir)',
      'Synchronisation multi-appareils sécurisée',
      'Export calendrier & modèles personnalisés',
      'Support prioritaire par e-mail'
    ],
    cta: 'Aperçu Starter (sans paiement)'
  },
  {
    id: 'pro',
    name: 'Pro',
    monthlyPrice: '24 €',
    annualPrice: '19 €',
    subtitle: 'Pensé pour les équipes créatives, freelances et agences.',
    accent: '#A855F7',
    features: [
      'Tout ce qui est inclus dans Starter',
      'Volume élevé de générations multi-langues',
      'Stratégies éditoriales avancées sur 30 jours',
      'Espaces de travail & presets de marque',
      'Accompagnement lancement dédié'
    ],
    cta: 'Aperçu Pro (sans paiement)'
  }
];

export function PricingScreen({
  onResetDemoData,
  onExitDemo
}: {
  onResetDemoData: () => void;
  onExitDemo: () => void;
}) {
  const [annual, setAnnual] = useState(false);
  const [previewPlan, setPreviewPlan] = useState<PlanDef | null>(null);
  const [confirmReset, setConfirmReset] = useState(false);

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1 className="page-title">Tarifs transparents</h1>
          <p className="page-subtitle">
            Le Mode Démo est 100 % gratuit. Aucun service payant n’est activé automatiquement.
          </p>
        </div>
        <div className="chip-row" aria-label="Période de facturation">
          <button
            type="button"
            className={`chip ${!annual ? 'selected-blue' : ''}`}
            onClick={() => setAnnual(false)}
          >
            Mensuel
          </button>
          <button
            type="button"
            className={`chip ${annual ? 'selected-purple' : ''}`}
            onClick={() => setAnnual(true)}
          >
            Annuel (-20 %)
          </button>
        </div>
      </div>

      <section className="grid-3-wide" aria-label="Offres TrendBoost AI">
        {PLANS.map((plan) => (
          <article
            key={plan.id}
            className="glass-card"
            style={{
              display: 'flex',
              flexDirection: 'column',
              gap: 14,
              borderColor: plan.id === 'starter' ? 'rgba(56, 189, 248, 0.55)' : undefined
            }}
          >
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
              <h2 style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 20 }}>
                <CrownIcon size={19} color={plan.accent} /> {plan.name}
              </h2>
              {plan.badge && (
                <StatusPill
                  text={plan.badge}
                  bg={`${plan.accent}22`}
                  color={plan.accent}
                />
              )}
            </div>

            <div>
              <div className="font-display" style={{ fontSize: 34, fontWeight: 700, color: '#F8FAFC' }}>
                {annual ? plan.annualPrice : plan.monthlyPrice}
                <span style={{ fontSize: 14, fontWeight: 500, color: '#94A3B8' }}> / mois</span>
              </div>
              {annual && plan.id !== 'free' && (
                <div style={{ fontSize: 12, color: '#10B981', marginTop: 2 }}>
                  Tarif annuel réduit (-20 %) — facturation non activée
                </div>
              )}
              <p style={{ fontSize: 13, color: '#94A3B8', marginTop: 6, lineHeight: 1.5 }}>
                {plan.subtitle}
              </p>
            </div>

            <ul style={{ listStyle: 'none', margin: 0, padding: 0, display: 'flex', flexDirection: 'column', gap: 8 }}>
              {plan.features.map((feat) => (
                <li
                  key={feat}
                  style={{ display: 'flex', alignItems: 'flex-start', gap: 8, fontSize: 13, color: '#E2E8F0', lineHeight: 1.45 }}
                >
                  <CheckIcon size={16} color={plan.accent} />
                  <span>{feat}</span>
                </li>
              ))}
            </ul>

            <button
              type="button"
              className={plan.id === 'starter' ? 'btn-primary' : 'btn-outline'}
              style={{ marginTop: 'auto', width: '100%' }}
              disabled={plan.id === 'free'}
              onClick={() => setPreviewPlan(plan)}
            >
              {plan.cta}
            </button>
          </article>
        ))}
      </section>

      <section className="split-wide">
        <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          <h3 style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 17 }}>
            <ShieldIcon size={19} color="#10B981" /> Sécurité &amp; absence de facturation
          </h3>
          <p style={{ fontSize: 13, color: '#CBD5E1', lineHeight: 1.55 }}>
            Les offres Starter et Pro sont présentées à titre indicatif pour préparer le lancement public.
            Aucun paiement n’est demandé, aucun abonnement ne démarre et aucune clé API privée n’est présente
            dans cette version web.
          </p>
        </div>

        <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          <h3 style={{ fontSize: 17 }}>Session Mode Démo</h3>
          <p style={{ fontSize: 13, color: '#94A3B8', lineHeight: 1.5 }}>
            Réinitialisez les données d’exemple locales ou revenez à la page de présentation à tout moment.
          </p>
          <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
            <button type="button" className="btn-outline" onClick={() => setConfirmReset(true)}>
              <RefreshIcon size={15} /> Réinitialiser les données démo
            </button>
            <button type="button" className="btn-ghost" onClick={onExitDemo}>
              Quitter le Mode Démo
            </button>
          </div>
        </div>
      </section>

      <Footer />

      {previewPlan && (
        <div
          className="modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-label={`Aperçu de l’offre ${previewPlan.name}`}
          onClick={() => setPreviewPlan(null)}
        >
          <div className="modal-panel" style={{ maxWidth: 460 }} onClick={(e) => e.stopPropagation()}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h3 style={{ fontSize: 18 }}>Offre {previewPlan.name} — Aperçu</h3>
              <button type="button" className="btn-icon" aria-label="Fermer" onClick={() => setPreviewPlan(null)}>
                <CloseIcon size={18} />
              </button>
            </div>
            <p style={{ fontSize: 14, color: '#CBD5E1', lineHeight: 1.55 }}>
              La facturation en ligne n’est <strong>pas activée</strong> sur cette version de démonstration.
              Aucun montant ne sera débité et aucune carte bancaire n’est requise.
            </p>
            <p style={{ fontSize: 13, color: '#94A3B8', lineHeight: 1.5 }}>
              Continuez à utiliser gratuitement tous les outils dans le Mode Démo local.
            </p>
            <button type="button" className="btn-primary" onClick={() => setPreviewPlan(null)}>
              Compris
            </button>
          </div>
        </div>
      )}

      {confirmReset && (
        <div
          className="modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-label="Réinitialiser les données locales"
          onClick={() => setConfirmReset(false)}
        >
          <div className="modal-panel" style={{ maxWidth: 420 }} onClick={(e) => e.stopPropagation()}>
            <h3 style={{ fontSize: 18 }}>Réinitialiser le Mode Démo ?</h3>
            <p style={{ fontSize: 14, color: '#CBD5E1', lineHeight: 1.5 }}>
              Vos créations et publications locales seront remplacées par le jeu d’exemples initial.
            </p>
            <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end' }}>
              <button type="button" className="btn-outline" onClick={() => setConfirmReset(false)}>
                Annuler
              </button>
              <button
                type="button"
                className="btn-primary"
                onClick={() => {
                  onResetDemoData();
                  setConfirmReset(false);
                }}
              >
                Réinitialiser
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
