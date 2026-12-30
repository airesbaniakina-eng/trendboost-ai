# TrendBoost AI — Version Web (React + TypeScript + Vite)

Version web responsive et autonome de **TrendBoost AI**, conçue pour fonctionner dans **Google Chrome** sur **ordinateur** et **Android**, sans modifier l’application Android existante.

## Fonctionnalités incluses (Mode Démo gratuit)

- **Page d’accueil SaaS** avec présentation, sécurité et accès direct en Mode Démo.
- **Tableau de bord** avec statistiques KPI, répartition par outil, accès rapide aux 5 outils, prochaines publications et créations récentes.
- **5 outils complets** :
  1. **Générateur de Scripts** (hook 0–3s, contenu principal, conseils montage, CTA, FR/EN, durée, ton).
  2. **Générateur de Hashtags** (20 hashtags classés en Populaires, De niche et Descriptifs, copie individuelle ou par catégorie).
  3. **Générateur d’Idées Virales** (10 idées originales avec titre, description, hook, format + bouton « Générer 10 autres idées »).
  4. **Générateur de Descriptions** (5 descriptions avec accroche, corps, CTA, hashtags + bouton « Régénérer 5 descriptions »).
  5. **Planificateur éditorial** (vues semaine & mois, codes couleurs par plateforme, statuts `Planifié` / `Prêt` / `Publié`, CRUD complet et générateur de stratégie sur 7 jours).
- **Historique & Favoris** avec recherche, filtres avec compteurs, réutilisation, copie et suppression confirmée.
- **Page Tarifs** (Free / Starter / Pro, toggle mensuel/annuel, aucun paiement activé automatiquement).
- **Sauvegarde locale (`localStorage`)** — aucune clé API dans le navigateur.

## Lancement en local

```bash
cd web
npm install
npm run dev
```

Ouvrez ensuite l’URL affichée (ex. `http://localhost:5173`).

## Vérification & Build de production

```bash
cd web
npm run typecheck
npm run test
npm run build
```

Les fichiers statiques prêts à héberger sont générés dans `web/dist/`.

## Héberger gratuitement (au choix, sans carte bancaire)

### Option 1 — Netlify (le plus simple, glisser-déposer)
1. Exécutez `npm run build` dans `web/`.
2. Créez un compte gratuit sur [netlify.com](https://www.netlify.com).
3. Glissez-déposez le dossier `web/dist` dans **Add new site → Deploy manually**.
4. Votre site reçoit immédiatement une URL HTTPS gratuite compatible PC et Android.
*(Le fichier `web/netlify.toml` configure automatiquement la redirection SPA et les en-têtes de sécurité.)*

### Option 2 — Vercel (gratuit via GitHub)
1. Poussez ce dépôt sur GitHub.
2. Connectez le dépôt sur [vercel.com](https://vercel.com) en définissant **Root Directory** = `web`.
3. Vercel détecte Vite automatiquement (`npm run build`, dossier de sortie `dist`) et utilise `web/vercel.json`.

### Option 3 — Firebase Hosting (forfait gratuit Spark)
1. Créez un projet Firebase gratuit (sans activer Blaze).
2. Installez Firebase CLI : `npm install -g firebase-tools`.
3. Depuis le dossier `web/` :
   ```bash
   firebase login
   firebase use --add
   npm run build
   firebase deploy --only hosting
   ```
   *(Le fichier `web/firebase.json` configure déjà `dist/` comme dossier public.)*

## Sécurité & checklist avant mise en ligne publique

- **Aucune clé API** n’est embarquée dans `web/src/` ni `web/dist/`.
- **Contact** : remplacez `support@trendboost-ai.example` dans `web/src/components/Footer.tsx` par votre adresse e-mail officielle.
- **IA Gemini en direct (optionnel plus tard)** : ne placez jamais `GEMINI_API_KEY` dans un fichier `.env` Vite (`VITE_*`). Passez par un backend/proxy serveur sécurisé (Cloud Functions, Cloudflare Workers, etc.) qui conserve la clé côté serveur.
