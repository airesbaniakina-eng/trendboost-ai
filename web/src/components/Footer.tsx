import { useState } from 'react';
import { CloseIcon, LockIcon, ShieldIcon } from './Icons.tsx';

export function Footer({
  onOpenPricing,
  onGoHome
}: {
  onOpenPricing?: () => void;
  onGoHome?: () => void;
}) {
  const [modal, setModal] = useState<'privacy' | 'contact' | null>(null);

  return (
    <>
      <footer className="site-footer">
        <div>
          <strong style={{ color: '#F8FAFC' }}>TrendBoost AI</strong> • Create. Grow. Go Viral.
          <span style={{ display: 'block', fontSize: 12, marginTop: 2 }}>
            Mode Démo gratuit • Aucun paiement requis • Données locales dans votre navigateur
          </span>
        </div>

        <div className="site-footer-links">
          {onGoHome && (
            <button type="button" className="btn-ghost" onClick={onGoHome}>
              Accueil
            </button>
          )}
          {onOpenPricing && (
            <button type="button" className="btn-ghost" onClick={onOpenPricing}>
              Tarifs
            </button>
          )}
          <button type="button" className="btn-ghost" onClick={() => setModal('privacy')}>
            Confidentialité
          </button>
          <button type="button" className="btn-ghost" onClick={() => setModal('contact')}>
            Contact
          </button>
        </div>
      </footer>

      {modal && (
        <div
          className="modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-label={modal === 'privacy' ? 'Politique de confidentialité' : 'Contact'}
          onClick={() => setModal(null)}
        >
          <div className="modal-panel" onClick={(e) => e.stopPropagation()}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <h3 style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: 18 }}>
                {modal === 'privacy' ? (
                  <>
                    <ShieldIcon size={20} color="#10B981" /> Politique de confidentialité
                  </>
                ) : (
                  <>
                    <LockIcon size={20} color="#38BDF8" /> Contact & Support
                  </>
                )}
              </h3>
              <button
                type="button"
                className="btn-icon"
                aria-label="Fermer"
                onClick={() => setModal(null)}
              >
                <CloseIcon size={18} />
              </button>
            </div>

            {modal === 'privacy' ? (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 10, fontSize: 14, color: '#CBD5E1', lineHeight: 1.55 }}>
                <p>
                  Dans le <strong>Mode Démo web</strong> de TrendBoost AI, toutes vos créations, favoris et publications
                  du planificateur sont enregistrés <strong>uniquement dans le stockage local (localStorage) de votre navigateur</strong>.
                </p>
                <p>
                  • Aucune clé API secrète n’est intégrée dans le code du navigateur.<br />
                  • Aucun traceur publicitaire ni cookie tiers n’est utilisé.<br />
                  • Aucun moyen de paiement n’est demandé et aucun service payant ne s’active automatiquement.
                </p>
                <p style={{ fontSize: 12, color: '#94A3B8' }}>
                  Vous pouvez réinitialiser vos données locales à tout moment depuis l’onglet Tarifs &amp; Session.
                </p>
              </div>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 10, fontSize: 14, color: '#CBD5E1', lineHeight: 1.55 }}>
                <p>
                  Une question sur TrendBoost AI, une suggestion d’amélioration ou un retour sur la version web ?
                </p>
                <div className="glass-card" style={{ padding: 14 }}>
                  <div style={{ fontSize: 12, color: '#94A3B8' }}>Support TrendBoost AI</div>
                  <a
                    href="mailto:support@trendboost-ai.example"
                    style={{ color: '#38BDF8', fontWeight: 600, textDecoration: 'none' }}
                  >
                    support@trendboost-ai.example
                  </a>
                  <div style={{ fontSize: 12, color: '#94A3B8', marginTop: 6 }}>
                    Remplacez cette adresse par votre e-mail public officiel avant la mise en ligne.
                  </div>
                </div>
              </div>
            )}

            <button type="button" className="btn-primary" onClick={() => setModal(null)}>
              Compris
            </button>
          </div>
        </div>
      )}
    </>
  );
}
