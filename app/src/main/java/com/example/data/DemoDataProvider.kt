package com.example.data

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Provides realistic French sample data and simulated progressive responses
 * exclusively for offline/accountless Demo Mode.
 */
object DemoDataProvider {

    private fun dateOffsetIso(daysAhead: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysAhead)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private fun timestampDaysAgo(daysAgo: Int): Timestamp {
        val millis = System.currentTimeMillis() - (daysAgo * 24L * 60L * 60L * 1000L)
        return Timestamp(Date(millis))
    }

    fun initialDemoContents(): List<GeneratedContent> = listOf(
        GeneratedContent(
            id = "demo_content_1",
            userId = "demo_local_session",
            toolType = AiToolType.SCRIPT.name,
            platform = ContentPlatform.TIKTOK.name,
            title = "Script • 3 erreurs de montage qui bloquent vos vues",
            topic = "3 erreurs de montage débutant",
            output = """
                🎬 TITRE ACCROCHEUR
                « 3 erreurs de montage qui tuent vos vidéos en 2 secondes »

                ⚡ HOOK (0–3 secondes)
                [Plan serré + texte écran : STOP]
                « Si vos vidéos restent bloquées à 200 vues, c'est probablement à cause de cette erreur au montage… »

                📖 CORPS DU SCRIPT
                • 03–10s : Erreur n°1 — Les silences de début. Coupez tout avant votre premier mot !
                • 10–18s : Erreur n°2 — Des sous-titres trop petits. Mettez 2 à 3 mots max en grand et contrasté.
                • 18–26s : Erreur n°3 — Aucun changement visuel. Zoomez légèrement toutes les 4 secondes pour relancer l'attention.

                🎥 CONSEILS DE MONTAGE
                1. Rythme nerveux : 1 coupe toutes les 2 à 3 secondes.
                2. Effet sonore discret à chaque point clé.
                3. Musique tendance à -20 dB sous votre voix.

                📣 CALL-TO-ACTION FINAL
                « Enregistre ce script pour ton prochain montage et abonne-toi pour la partie 2 ! »
            """.trimIndent(),
            tone = "Dynamique",
            favorite = true,
            createdAt = timestampDaysAgo(0),
            updatedAt = timestampDaysAgo(0)
        ),
        GeneratedContent(
            id = "demo_content_2",
            userId = "demo_local_session",
            toolType = AiToolType.HASHTAGS.name,
            platform = ContentPlatform.BOTH.name,
            title = "Hashtags • Productivité & outils IA créateurs",
            topic = "Outils IA pour créateurs de contenu",
            output = """
                HASHTAGS POPULAIRES (7 hashtags)
                #IA #CreateurDeContenu #TikTokFrance #AstuceTech #PourToi #TendanceFR #Innovation

                HASHTAGS DE NICHE (7 hashtags)
                #OutilsIA #ProductiviteCreateur #MontageVideoRapide #YouTubeShortsFR #ScriptViral #StrategieContenu #AutomatisationsIA

                HASHTAGS DESCRIPTIFS (6 hashtags)
                #TutorielIA #GainDeTemps #WorkflowCreateur #CreationDigitale #AstucesCreateurs #DebuterSurTikTok

                ASTUCE ALGORITHME
                Combinez des hashtags populaires, de niche et descriptifs pour aider la plateforme à cibler la bonne audience dès la première heure.
            """.trimIndent(),
            tone = "Éducatif",
            favorite = false,
            createdAt = timestampDaysAgo(1),
            updatedAt = timestampDaysAgo(1)
        ),
        GeneratedContent(
            id = "demo_content_3",
            userId = "demo_local_session",
            toolType = AiToolType.IDEAS.name,
            platform = ContentPlatform.YOUTUBE_SHORTS.name,
            title = "Idées • 10 concepts viraux finance jeunes actifs",
            topic = "Finance personnelle jeunes actifs",
            output = """
                IDÉE 1
                TITRE : La règle 50/30/20 expliquée avec 1 800 € de salaire
                DESCRIPTION : Montrez concrètement comment répartir son budget mensuel sans tableur compliqué.
                HOOK : « Voici exactement où part ton salaire si tu appliques cette règle simple… »
                FORMAT : Face caméra + tableau simple (35s)

                IDÉE 2
                TITRE : 3 abonnements oubliés qui coûtent 400 € par an
                DESCRIPTION : Passez en revue les prélèvements invisibles les plus courants et comment les annuler.
                HOOK : « Vérifie ces 3 prélèvements sur ton compte avant ce soir ! »
                FORMAT : Face caméra rythmé (30s)

                IDÉE 3
                TITRE : Épargner 100 € par mois sans se priver
                DESCRIPTION : Une méthode réaliste basée sur l'automatisation dès le jour de la paie.
                HOOK : « Tu penses ne pas pouvoir épargner ? Teste ça pendant 30 jours. »
                FORMAT : Storytelling dynamique (40s)

                IDÉE 4
                TITRE : Livret A ou ETF : la différence en 30 secondes
                DESCRIPTION : Comparez rendement, risque et liquidité avec des exemples chiffrés simples.
                HOOK : « Arrête de comparer ces deux placements sans savoir ça… »
                FORMAT : Schéma animé + voix off (30s)

                IDÉE 5
                TITRE : Mon erreur financière n°1 à 22 ans
                DESCRIPTION : Partagez une leçon vécue qui aide les jeunes actifs à éviter la même dépense inutile.
                HOOK : « Si j'avais su ça plus tôt, j'aurais économisé 3 000 €… »
                FORMAT : Face caméra authentique (45s)

                IDÉE 6
                TITRE : Comment négocier son loyer ou ses factures
                DESCRIPTION : Donnez un script court de 2 phrases pour réduire ses frais fixes en 5 minutes.
                HOOK : « Cet appel de 3 minutes peut te faire gagner 40 € par mois. »
                FORMAT : Tutoriel écran scindé (35s)

                IDÉE 7
                TITRE : Le piège du paiement en 3x sans frais
                DESCRIPTION : Expliquez pourquoi les petits paiements fractionnés déséquilibrent le budget.
                HOOK : « Le 3x sans frais te fait dépenser beaucoup plus que prévu… »
                FORMAT : Démonstration visuelle (30s)

                IDÉE 8
                TITRE : Ma routine budget de 10 minutes le dimanche
                DESCRIPTION : Montrez vos 3 vérifications rapides hebdomadaires pour garder le contrôle.
                HOOK : « 10 minutes chaque dimanche m'évitent de finir à découvert. »
                FORMAT : Coulisses POV (40s)

                IDÉE 9
                TITRE : Combien faut-il vraiment en épargne de précaution ?
                DESCRIPTION : Calculez le matelas de sécurité idéal selon son loyer et sa situation pro.
                HOOK : « Arrête d'épargner au hasard, calcule ce chiffre précis. »
                FORMAT : Infographie rapide (35s)

                IDÉE 10
                TITRE : 3 mythes sur l'investissement débutant
                DESCRIPTION : Démontez les idées reçues qui empêchent de faire ses premiers pas sereinement.
                HOOK : « Non, tu n'as pas besoin d'être riche pour commencer à investir. »
                FORMAT : Mythe vs Réalité (45s)
            """.trimIndent(),
            tone = "Storytelling",
            favorite = true,
            createdAt = timestampDaysAgo(2),
            updatedAt = timestampDaysAgo(2)
        ),
        GeneratedContent(
            id = "demo_content_4",
            userId = "demo_local_session",
            toolType = AiToolType.DESCRIPTION.name,
            platform = ContentPlatform.TIKTOK.name,
            title = "Description • Éclairage smartphone à petit budget",
            topic = "Tutoriel éclairage smartphone",
            output = """
                DESCRIPTION 1
                STYLE : Courte & punchy
                ACCROCHE : Pas besoin d'un studio à 1 000 € pour une image pro !
                CORPS : Place-toi simplement face à une fenêtre et baisse légèrement l'exposition sur ton téléphone pour transformer instantanément ton rendu.
                CTA : Tu filmes avec quel smartphone ? Dis-le en commentaire !
                HASHTAGS : #TutoVideo #Eclairage #TikTokFrance #CreateurDebutant #AstuceMobile

                DESCRIPTION 2
                STYLE : Éducative & SEO
                ACCROCHE : Comment obtenir un éclairage cinématographique avec un simple smartphone ?
                CORPS : Dans ce tutoriel rapide, découvre 2 réglages gratuits et faciles pour sublimer la qualité de tes vidéos courtes sans acheter de ring light.
                CTA : Enregistre cette vidéo pour ton prochain tournage !
                HASHTAGS : #AstuceVideo #MontageSmartphone #EclairageVideo #CreateurDeContenu #YouTubeShortsFR

                DESCRIPTION 3
                STYLE : Storytelling
                ACCROCHE : Mes premières vidéos avaient l'air filmées dans une cave…
                CORPS : Puis j'ai compris que la direction de la lumière compte dix fois plus que le prix de la caméra. Ce petit ajustement a tout changé sur mon feed.
                CTA : Abonne-toi pour la suite des astuces tournage à petit budget !
                HASHTAGS : #CoulissesVideo #CreateurFrancophone #ProgressionVideo #ConseilsTikTok #VideoMaker

                DESCRIPTION 4
                STYLE : Question & curiosité
                ACCROCHE : Tu connais la règle gratuite n°1 pour doubler la netteté de ton image ?
                CORPS : Éteins le plafonnier jaune, tourne-toi vers la lumière naturelle et verrouille la mise au point sur ton visage. La différence est immédiate.
                CTA : Commente « LUMIÈRE » si tu veux la partie 2 sur le cadrage !
                HASHTAGS : #ReglageCamera #AstucesCreateurs #QualiteVideo #FormatCourt #TournageFacile

                DESCRIPTION 5
                STYLE : Directe & action
                ACCROCHE : Arrête d'acheter du matériel avant d'avoir testé ce réglage.
                CORPS : Utilise une fenêtre à 45 degrés, un fond légèrement sombre et baisse l'exposition de -0,3. Tu obtiens un rendu propre en moins de 10 secondes.
                CTA : Partage ce post à un ami créateur qui filme au téléphone !
                HASHTAGS : #SetupCreateur #SmartphoneVideo #TipsVideo #CroissanceTikTok #CreationDigitale
            """.trimIndent(),
            tone = "Éducatif",
            favorite = false,
            createdAt = timestampDaysAgo(3),
            updatedAt = timestampDaysAgo(3)
        )
    )

    fun initialDemoPlannedPosts(): List<PlannedPost> = listOf(
        PlannedPost(
            id = "demo_post_1",
            userId = "demo_local_session",
            title = "3 erreurs de montage qui bloquent vos vues",
            platform = PlannerPlatform.TIKTOK.name,
            scheduledDate = dateOffsetIso(0),
            scheduledTime = "18:30",
            status = PostStatus.SCRIPTED.name,
            notes = "Plan serré face caméra, couper les silences et ajouter des sous-titres dynamiques.",
            createdAt = timestampDaysAgo(2),
            updatedAt = timestampDaysAgo(0)
        ),
        PlannedPost(
            id = "demo_post_2",
            userId = "demo_local_session",
            title = "Top 3 outils IA gratuits pour créateurs",
            platform = PlannerPlatform.YOUTUBE_SHORTS.name,
            scheduledDate = dateOffsetIso(1),
            scheduledTime = "19:00",
            status = PostStatus.SCRIPTED.name,
            notes = "Montrer un aperçu écran rapide de chaque outil pendant 6 secondes.",
            createdAt = timestampDaysAgo(1),
            updatedAt = timestampDaysAgo(1)
        ),
        PlannedPost(
            id = "demo_post_3",
            userId = "demo_local_session",
            title = "Idée série : Routine tournage en 15 min",
            platform = PlannerPlatform.INSTAGRAM_REELS.name,
            scheduledDate = dateOffsetIso(3),
            scheduledTime = "12:15",
            status = PostStatus.IDEA.name,
            notes = "Tester un format coulisses authentique sans trop de montage.",
            createdAt = timestampDaysAgo(1),
            updatedAt = timestampDaysAgo(1)
        ),
        PlannedPost(
            id = "demo_post_4",
            userId = "demo_local_session",
            title = "Comment écrire un hook irrésistible",
            platform = PlannerPlatform.TIKTOK.name,
            scheduledDate = dateOffsetIso(-1),
            scheduledTime = "18:00",
            status = PostStatus.PUBLISHED.name,
            notes = "Publié avec la série de hashtags #ScriptViral #TikTokFrance.",
            createdAt = timestampDaysAgo(4),
            updatedAt = timestampDaysAgo(1)
        ),
        PlannedPost(
            id = "demo_post_5",
            userId = "demo_local_session",
            title = "Éclairage smartphone vs ring light",
            platform = PlannerPlatform.INSTAGRAM_REELS.name,
            scheduledDate = dateOffsetIso(5),
            scheduledTime = "17:45",
            status = PostStatus.IDEA.name,
            notes = "Comparatif écran scindé filmé près de la fenêtre en fin d'après-midi.",
            createdAt = timestampDaysAgo(1),
            updatedAt = timestampDaysAgo(0)
        ),
        PlannedPost(
            id = "demo_post_6",
            userId = "demo_local_session",
            title = "Analyse d'un Short à 100k vues",
            platform = PlannerPlatform.YOUTUBE_SHORTS.name,
            scheduledDate = dateOffsetIso(8),
            scheduledTime = "19:30",
            status = PostStatus.IDEA.name,
            notes = "Décortiquer le rythme des 5 premières secondes et le call to action final.",
            createdAt = timestampDaysAgo(0),
            updatedAt = timestampDaysAgo(0)
        )
    )

    fun generateDemoWeeklyStrategy(
        niche: String,
        weekStartIso: String,
        language: ContentLanguage = ContentLanguage.FRENCH
    ): String {
        val cleanNiche = niche.trim().ifBlank {
            if (language == ContentLanguage.ENGLISH) "content creation" else "création de contenu"
        }
        val body = if (language == ContentLanguage.ENGLISH) {
            """
                DAY 1
                TITLE: The 3-second hook formula for $cleanNiche
                PLATFORM: TikTok
                TIME: 18:30
                DESCRIPTION: Start the week with a punchy educational breakdown that drives saves and shares.
                HOOK: "If your $cleanNiche videos get scrolled past, fix these first 3 seconds."

                DAY 2
                TITLE: Top 3 free tools for $cleanNiche
                PLATFORM: YouTube Shorts
                TIME: 19:00
                DESCRIPTION: Quick screen-demo roundup tailored for high retention and search discovery.
                HOOK: "Stop overpaying for $cleanNiche before trying these 3 free tools."

                DAY 3
                TITLE: Behind the scenes of my $cleanNiche workflow
                PLATFORM: Instagram Reels
                TIME: 12:15
                DESCRIPTION: Authentic POV reel that builds trust and invites followers to DM or comment.
                HOOK: "Here is my exact 15-minute $cleanNiche setup from start to post."

                DAY 4
                TITLE: Myth vs Reality in $cleanNiche
                PLATFORM: TikTok
                TIME: 18:00
                DESCRIPTION: Challenge one widely repeated misconception to spark lively comments.
                HOOK: "Everyone keeps repeating this $cleanNiche advice… and it is backwards."

                DAY 5
                TITLE: Beginner vs Pro comparison: $cleanNiche
                PLATFORM: YouTube Shorts
                TIME: 17:45
                DESCRIPTION: Visual split-screen contrast demonstrating one immediate upgrade viewers can copy.
                HOOK: "Watch the tiny detail that separates beginners from pros in $cleanNiche."

                DAY 6
                TITLE: Save-worthy weekend $cleanNiche checklist
                PLATFORM: Instagram Reels
                TIME: 11:30
                DESCRIPTION: Clean 4-step recap encouraging bookmarks ahead of next week.
                HOOK: "Save this quick $cleanNiche checklist so you don't start Monday from zero."

                DAY 7
                TITLE: Answering your #1 question about $cleanNiche
                PLATFORM: TikTok
                TIME: 19:30
                DESCRIPTION: Community-focused Q&A that closes the week and seeds ideas for next week.
                HOOK: "You asked this about $cleanNiche every single day — here is the honest answer."
            """.trimIndent()
        } else {
            """
                JOUR 1
                TITRE : La formule de hook en 3 secondes pour $cleanNiche
                PLATEFORME : TikTok
                HEURE : 18:30
                DESCRIPTION : Lancez la semaine avec un tuto percutant pensé pour maximiser les enregistrements et la rétention.
                HOOK : « Si tes vidéos sur $cleanNiche dépassent pas 300 vues, change ces 3 premières secondes. »

                JOUR 2
                TITRE : Top 3 outils gratuits pour $cleanNiche
                PLATEFORME : YouTube Shorts
                HEURE : 19:00
                DESCRIPTION : Sélection rapide avec démo écran optimisée pour la recherche YouTube et la durée moyenne de visionnage.
                HOOK : « Arrête de payer pour $cleanNiche avant d'avoir testé ces 3 outils gratuits. »

                JOUR 3
                TITRE : Coulisses de mon process $cleanNiche en 15 min
                PLATEFORME : Instagram Reels
                HEURE : 12:15
                DESCRIPTION : Format authentique en POV pour créer du lien et encourager les commentaires de votre communauté.
                HOOK : « Voici exactement comment je prépare mon contenu $cleanNiche en 15 minutes chrono. »

                JOUR 4
                TITRE : Mythe vs Réalité : la vérité sur $cleanNiche
                PLATEFORME : TikTok
                HEURE : 18:00
                DESCRIPTION : Cassez une idée reçue très répandue dans votre niche pour déclencher le débat en commentaires.
                HOOK : « Tout le monde répète ce conseil sur $cleanNiche… mais il freine ta croissance. »

                JOUR 5
                TITRE : Débutant vs Pro : la différence en $cleanNiche
                PLATEFORME : YouTube Shorts
                HEURE : 17:45
                DESCRIPTION : Comparaison visuelle claire montrant l'ajustement immédiat qui change le rendu final.
                HOOK : « Regarde le petit détail qui change tout entre un débutant et un pro en $cleanNiche. »

                JOUR 6
                TITRE : La checklist week-end à enregistrer ($cleanNiche)
                PLATEFORME : Instagram Reels
                HEURE : 11:30
                DESCRIPTION : Récapitulatif simple en 4 étapes conçu pour générer un maximum de sauvegardes.
                HOOK : « Enregistre cette checklist $cleanNiche pour démarrer lundi avec une longueur d'avance. »

                JOUR 7
                TITRE : Je réponds à la question n°1 sur $cleanNiche
                PLATEFORME : TikTok
                HEURE : 19:30
                DESCRIPTION : Vidéo FAQ communautaire pour clôturer la semaine et récolter les sujets de la semaine suivante.
                HOOK : « On me pose cette question sur $cleanNiche tous les jours — voici ma réponse directe. »
            """.trimIndent()
        }
        return "$body\n\n—\nSemaine du $weekStartIso"
    }

    fun generateDemoOutput(
        toolType: AiToolType,
        topic: String,
        platform: ContentPlatform,
        tone: String,
        durationLabel: String,
        language: ContentLanguage = ContentLanguage.FRENCH,
        batchNumber: Int = 1
    ): String {
        val cleanTopic = topic.trim()
        if (language == ContentLanguage.ENGLISH) {
            return generateEnglishDemoOutput(toolType, cleanTopic, platform, tone, durationLabel, batchNumber)
        }

        val body = when (toolType) {
            AiToolType.SCRIPT -> """
                TITRE ACCROCHEUR
                « La vérité sur $cleanTopic (que personne ne vous dit) »

                HOOK (0–3s)
                [Plan dynamique + texte grand à l'écran]
                « Arrêtez de perdre du temps avec $cleanTopic avant d'avoir vu cette astuce ! »

                CONTENU PRINCIPAL
                • 03–10s : Posez le problème principal lié à « $cleanTopic » en une phrase directe.
                • 10–22s : Partagez votre méthode concrète en 3 étapes simples faciles à appliquer dès aujourd'hui.
                • 22–30s : Montrez un exemple concret ou une erreur fréquente à éviter absolument.

                CONSEILS DE MONTAGE
                1. Changez d'angle ou ajoutez un léger zoom toutes les 3–4 secondes.
                2. Affichez les mots-clés en sous-titres contrastés au centre.
                3. Gardez une énergie $tone dès la première image.

                CALL TO ACTION
                « Enregistre cette vidéo ${platform.displayName} pour tester « $cleanTopic » plus tard et abonne-toi ! »
            """.trimIndent()

            AiToolType.HASHTAGS -> {
                val words = cleanTopic
                    .replace(Regex("[^A-Za-zÀ-ÿ0-9 ]"), " ")
                    .split(Regex("\\s+"))
                    .filter { it.length > 2 }
                    .map { w -> w.lowercase().replaceFirstChar { it.uppercase() } }
                val reserved = setOf("pourtoi", "viral", "tendancefr", "astucedujour", "createurdecontenu", "fypfrance", "tiktokfrance", "youtubefr", "instagramfr", "reseauxsociaux")
                val rawPrimary = words.take(2).joinToString("").ifBlank { "MonSujet" }
                val primarySlug = if (rawPrimary.lowercase() in reserved) "${rawPrimary}Pro" else rawPrimary
                val rawSecondary = words.firstOrNull()?.takeIf { it.lowercase() != primarySlug.lowercase() } ?: "Createur"
                val secondarySlug = if (rawSecondary.lowercase() == primarySlug.lowercase() || rawSecondary.lowercase() in reserved) "Video" else rawSecondary
                val platformTag = when (platform) {
                    ContentPlatform.TIKTOK -> "TikTokFrance"
                    ContentPlatform.YOUTUBE_SHORTS -> "YouTubeFR"
                    ContentPlatform.INSTAGRAM_REELS -> "InstagramFR"
                    ContentPlatform.BOTH -> "ReseauxSociaux"
                }
                """
                    HASHTAGS POPULAIRES (7 hashtags)
                    #PourToi #$platformTag #TendanceFR #Viral #AstuceDuJour #CreateurDeContenu #FYPFrance

                    HASHTAGS DE NICHE (7 hashtags)
                    #$primarySlug #${primarySlug}France #Conseils$primarySlug #Niche$secondarySlug #CreateurFrancophone #Strategie$primarySlug #Communaute$secondarySlug

                    HASHTAGS DESCRIPTIFS (6 hashtags)
                    #TutorielRapide #GuideDebutant #Astuce$secondarySlug #ExplicationSimple #FormatCourt #ApprendreFacilement

                    ASTUCE ALGORITHME
                    Pour le sujet « $cleanTopic » (ton $tone) sur ${platform.hashtagDisplayName}, mixez ces 20 hashtags ou choisissez 5 à 8 tags équilibrés entre les 3 catégories pour maximiser votre portée.
                """.trimIndent()
            }

            AiToolType.IDEAS -> buildFrenchDemoIdeas(cleanTopic, platform, tone, batchNumber)

            AiToolType.DESCRIPTION -> buildFrenchDemoDescriptions(cleanTopic, platform, tone, batchNumber)
        }
        return "$body\n\n—\n🧪 Exemple généré en Mode Démo (aucun compte requis)."
    }

    private fun generateEnglishDemoOutput(
        toolType: AiToolType,
        cleanTopic: String,
        platform: ContentPlatform,
        tone: String,
        durationLabel: String,
        batchNumber: Int = 1
    ): String {
        val body = when (toolType) {
            AiToolType.SCRIPT -> """
                CATCHY TITLE
                "The truth about $cleanTopic (nobody tells you this)"

                OPENING HOOK (0–3s)
                [Close-up + bold on-screen text: WAIT!]
                "Stop wasting time on $cleanTopic until you try this simple trick!"

                MAIN CONTENT
                • 03–10s: Call out the #1 mistake people make with "$cleanTopic" in one punchy sentence.
                • 10–22s: Walk through your 3 simple steps ($durationLabel, $tone energy) with quick examples.
                • 22–30s: Show the payoff or before-and-after result so viewers watch to the end.

                EDITING TIPS
                1. Cut every silence and switch framing every 3–4 seconds.
                2. Highlight key words with large, high-contrast captions.
                3. Keep subtle background audio under your voice so the pacing stays tight.

                CALL TO ACTION
                "Save this ${platform.displayName} video to try '$cleanTopic' later, and follow for part 2!"
            """.trimIndent()

            AiToolType.HASHTAGS -> {
                val words = cleanTopic
                    .replace(Regex("[^A-Za-z0-9 ]"), " ")
                    .split(Regex("\\s+"))
                    .filter { it.length > 2 }
                    .map { w -> w.lowercase().replaceFirstChar { it.uppercase() } }
                val reserved = setOf("foryou", "trendingnow", "viralvideo", "creatortips", "explorepage", "fyp", "tiktoktips", "youtubeshorts", "instagramreels", "socialmedia")
                val rawPrimary = words.take(2).joinToString("").ifBlank { "MyTopic" }
                val primarySlug = if (rawPrimary.lowercase() in reserved) "${rawPrimary}Pro" else rawPrimary
                val rawSecondary = words.firstOrNull()?.takeIf { it.lowercase() != primarySlug.lowercase() } ?: "Creator"
                val secondarySlug = if (rawSecondary.lowercase() == primarySlug.lowercase() || rawSecondary.lowercase() in reserved) "Video" else rawSecondary
                val platformTag = when (platform) {
                    ContentPlatform.TIKTOK -> "TikTokTips"
                    ContentPlatform.YOUTUBE_SHORTS -> "YouTubeShorts"
                    ContentPlatform.INSTAGRAM_REELS -> "InstagramReels"
                    ContentPlatform.BOTH -> "SocialMedia"
                }
                """
                    POPULAR HASHTAGS (7 hashtags)
                    #ForYou #$platformTag #TrendingNow #ViralVideo #CreatorTips #ExplorePage #FYP

                    NICHE HASHTAGS (7 hashtags)
                    #$primarySlug #${primarySlug}Tips #Learn$primarySlug #${secondarySlug}Community #ContentCreator #${primarySlug}Strategy #Growth$secondarySlug

                    DESCRIPTIVE HASHTAGS (6 hashtags)
                    #QuickTutorial #BeginnerGuide #HowTo$secondarySlug #StepByStep #ShortFormVideo #DailyValue

                    ALGORITHM TIP
                    For "$cleanTopic" ($tone tone) on ${platform.hashtagDisplayName}, mix tags from all 3 categories so the algorithm matches your video with both broad and high-intent viewers.
                """.trimIndent()
            }

            AiToolType.IDEAS -> buildEnglishDemoIdeas(cleanTopic, platform, tone, batchNumber)

            AiToolType.DESCRIPTION -> buildEnglishDemoDescriptions(cleanTopic, platform, tone, batchNumber)
        }
        return "$body\n\n—\n🧪 Sample generated in Mode Démo (no account required)."
    }

    private fun buildFrenchDemoDescriptions(
        videoSummary: String,
        platform: ContentPlatform,
        tone: String,
        batchNumber: Int
    ): String {
        val platName = platform.descriptionDisplayName
        val platTag = when (platform) {
            ContentPlatform.TIKTOK -> "TikTokFrance"
            ContentPlatform.YOUTUBE_SHORTS -> "YouTubeShortsFR"
            ContentPlatform.INSTAGRAM_REELS -> "InstagramFR"
            ContentPlatform.BOTH -> "CreateurDeContenu"
        }
        val slug = videoSummary
            .replace(Regex("[^A-Za-zÀ-ÿ0-9 ]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length > 2 }
            .take(2)
            .joinToString("") { w -> w.lowercase().replaceFirstChar { it.uppercase() } }
            .ifBlank { "AstuceVideo" }

        val setOne = listOf(
            DescriptionDraft(
                "Courte & punchy",
                "Tu veux passer au niveau supérieur avec « $videoSummary » ?",
                "Voici l'essentiel expliqué simplement (ton $tone) pour obtenir des résultats rapides sur $platName sans perdre de temps.",
                "Dis-moi en commentaire ce que tu vas tester en premier !",
                "#$slug #$platTag #AstuceRapide #CreateurDeContenu #TendanceFR"
            ),
            DescriptionDraft(
                "Éducative & SEO",
                "Comment réussir « $videoSummary » même quand on débute ?",
                "Dans cette vidéo, découvre une méthode concrète étape par étape, claire et facile à appliquer dès aujourd'hui pour progresser efficacement.",
                "Enregistre ce post pour y revenir facilement plus tard !",
                "#$slug #GuideDebutant #ConseilsUtiles #$platTag #ApprendreFacilement"
            ),
            DescriptionDraft(
                "Storytelling",
                "J'aurais vraiment aimé découvrir ça plus tôt sur « $videoSummary ».",
                "Après plusieurs essais et erreurs, ce déclic simple a totalement transformé ma façon d'aborder le sujet. Je te le partage en version courte.",
                "Abonne-toi pour ne pas rater la suite de cette mini-série !",
                "#$slug #RetourDExperience #CreateurFrancophone #$platTag #Motivation"
            ),
            DescriptionDraft(
                "Question & curiosité",
                "Et si tu faisais encore cette petite erreur avec « $videoSummary » ?",
                "La plupart des gens passent à côté de ce détail pourtant évident. Regarde jusqu'au bout pour voir la différence immédiate.",
                "Commente « OUI » si tu veux un guide complet sur le sujet !",
                "#$slug #ErreurAEviter #AstuceDuJour #$platTag #FormatCourt"
            ),
            DescriptionDraft(
                "Directe & action",
                "Arrête de compliquer « $videoSummary » inutilement.",
                "Applique exactement cette routine simple en quelques minutes et observe la progression dès cette semaine avec un style $tone.",
                "Partage cette vidéo à un ami qui en a besoin aujourd'hui !",
                "#$slug #PlanDAction #Efficacite #$platTag #ViralFR"
            )
        )
        val setTwo = listOf(
            DescriptionDraft(
                "Hook immédiat",
                "La méthode simple que personne ne montre sur « $videoSummary ».",
                "En moins d'une minute, je te résume ce qui fonctionne réellement sur $platName afin de t'éviter des heures de recherche.",
                "Laisse un commentaire avec ta plus grande question du moment !",
                "#$slug #SecretAstuce #$platTag #TutorielRapide #CreateurFR"
            ),
            DescriptionDraft(
                "Checklist pratique",
                "Sauvegarde ce mini-guide avant de commencer « $videoSummary ».",
                "Tout est découpé en étapes ultra lisibles pour passer directement à la pratique et gagner en confiance dès le premier essai.",
                "Clique sur enregistrer pour garder cette checklist sous la main !",
                "#$slug #Checklist #Organisation #$platTag #ConseilsPratiques"
            ),
            DescriptionDraft(
                "Comparatif",
                "Avant vs Après : ce qui change tout sur « $videoSummary ».",
                "Une seule modification bien pensée suffit souvent à multiplier la qualité et l'impact de ton résultat final (ton $tone).",
                "Quelle version préfères-tu ? Vote en commentaire !",
                "#$slug #AvantApres #Transformation #$platTag #Inspiration"
            ),
            DescriptionDraft(
                "Bénéfice clé",
                "Gagne du temps dès aujourd'hui grâce à « $videoSummary ».",
                "Pas de blabla inutile : je vais droit au but avec des exemples concrets prêts à réutiliser immédiatement.",
                "Abonne-toi si tu aimes les conseils rapides et concrets !",
                "#$slug #GainDeTemps #Productivite #$platTag #AstucesVideo"
            ),
            DescriptionDraft(
                "Communauté",
                "On parle enfin honnêtement de « $videoSummary ».",
                "Voici mon avis direct et mes meilleurs conseils adaptés à ceux qui veulent progresser sereinement sur $platName.",
                "Identifie en commentaire quelqu'un qui devrait voir cette vidéo !",
                "#$slug #Communaute #$platTag #PartageDeValeur #Createur"
            )
        )
        val chosen = if (batchNumber % 2 == 1) setOne else setTwo
        return chosen.mapIndexed { index, item ->
            """
                DESCRIPTION ${index + 1}
                STYLE : ${item.style}
                ACCROCHE : ${item.opening}
                CORPS : ${item.body}
                CTA : ${item.cta}
                HASHTAGS : ${item.hashtags}
            """.trimIndent()
        }.joinToString("\n\n")
    }

    private fun buildEnglishDemoDescriptions(
        videoSummary: String,
        platform: ContentPlatform,
        tone: String,
        batchNumber: Int
    ): String {
        val platName = platform.descriptionDisplayName
        val platTag = when (platform) {
            ContentPlatform.TIKTOK -> "TikTokTips"
            ContentPlatform.YOUTUBE_SHORTS -> "YouTubeShorts"
            ContentPlatform.INSTAGRAM_REELS -> "InstagramReels"
            ContentPlatform.BOTH -> "ContentCreator"
        }
        val slug = videoSummary
            .replace(Regex("[^A-Za-z0-9 ]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length > 2 }
            .take(2)
            .joinToString("") { w -> w.lowercase().replaceFirstChar { it.uppercase() } }
            .ifBlank { "VideoTips" }

        val setOne = listOf(
            DescriptionDraft(
                "Short & punchy",
                "Ready to level up your \"$videoSummary\"?",
                "Here is the fast, beginner-friendly breakdown ($tone tone) built for $platName so you get results without overthinking.",
                "Which tip are you trying first? Drop it in the comments!",
                "#$slug #$platTag #QuickTips #ContentCreator #TrendingNow"
            ),
            DescriptionDraft(
                "Educational & SEO",
                "How to nail \"$videoSummary\" even if you are just starting out.",
                "In this quick video, I share practical step-by-step advice you can apply right away to see real improvement fast.",
                "Save this post so you can come back to it anytime!",
                "#$slug #BeginnerGuide #HowTo #$platTag #LearnFast"
            ),
            DescriptionDraft(
                "Storytelling",
                "I wish I knew this shortcut for \"$videoSummary\" months ago.",
                "After plenty of trial and error, this one simple shift changed everything. Sharing the exact takeaway in under a minute.",
                "Follow for part 2 and more honest creator tips!",
                "#$slug #LessonLearned #CreatorJourney #$platTag #GrowthTips"
            ),
            DescriptionDraft(
                "Curiosity & question",
                "Are you still making this tiny mistake with \"$videoSummary\"?",
                "Most people overlook this detail even though it makes the biggest difference. Watch until the end to see why.",
                "Comment \"GUIDE\" if you want the full breakdown next!",
                "#$slug #CommonMistake #DailyValue #$platTag #ShortFormVideo"
            ),
            DescriptionDraft(
                "Bold & actionable",
                "Stop overcomplicating \"$videoSummary\" today.",
                "Use this simple repeatable routine ($tone style) to get cleaner results in just a few minutes on $platName.",
                "Share this with a friend who needs to see it!",
                "#$slug #ActionPlan #WorkSmart #$platTag #ViralVideo"
            )
        )
        val setTwo = listOf(
            DescriptionDraft(
                "Scroll-stopper",
                "The simple approach nobody talks about for \"$videoSummary\".",
                "No fluff — just the exact insight that actually moves the needle for $platName viewers right now.",
                "Drop your biggest question about this topic below!",
                "#$slug #CreatorSecrets #$platTag #QuickTutorial #MustWatch"
            ),
            DescriptionDraft(
                "Save-worthy checklist",
                "Bookmark this mini-guide before trying \"$videoSummary\".",
                "Every step is broken down clearly so you can jump straight into action and avoid beginner guesswork.",
                "Tap save to keep this checklist handy for later!",
                "#$slug #Checklist #StepByStep #$platTag #PracticalTips"
            ),
            DescriptionDraft(
                "Before vs After",
                "One tiny change completely transforms \"$videoSummary\".",
                "Comparing the old habit with this upgraded method shows how quickly your results improve ($tone vibe).",
                "Which version do you prefer? Let me know in the comments!",
                "#$slug #BeforeAndAfter #Upgrade #$platTag #Inspiration"
            ),
            DescriptionDraft(
                "Time-saver",
                "Save yourself hours with this \"$videoSummary\" shortcut.",
                "Skip the trial and error — here is the clean, straightforward method designed for busy creators.",
                "Follow if you love fast, actionable tips every day!",
                "#$slug #TimeSaver #Productivity #$platTag #SmartTips"
            ),
            DescriptionDraft(
                "Community prompt",
                "Let's talk honestly about \"$videoSummary\".",
                "Here is what actually worked for me on $platName and how you can adapt it to your own style.",
                "Tag someone who is working on this right now!",
                "#$slug #CreatorCommunity #$platTag #ValueFirst #SmallCreator"
            )
        )
        val chosen = if (batchNumber % 2 == 1) setOne else setTwo
        return chosen.mapIndexed { index, item ->
            """
                DESCRIPTION ${index + 1}
                STYLE: ${item.style}
                OPENING: ${item.opening}
                BODY: ${item.body}
                CTA: ${item.cta}
                HASHTAGS: ${item.hashtags}
            """.trimIndent()
        }.joinToString("\n\n")
    }

    private data class DescriptionDraft(
        val style: String,
        val opening: String,
        val body: String,
        val cta: String,
        val hashtags: String
    )

    private fun buildFrenchDemoIdeas(
        niche: String,
        platform: ContentPlatform,
        tone: String,
        batchNumber: Int
    ): String {
        val plat = platform.displayName
        val setOne = listOf(
            Quad(
                "Le guide express débutant : $niche",
                "Résumez les 3 bases indispensables pour démarrer sans se sentir dépassé (ton $tone).",
                "« Voici comment comprendre $niche en moins de 45 secondes… »",
                "Tutoriel face caméra rythmé (35–45s)"
            ),
            Quad(
                "3 erreurs qui freinent vos résultats en $niche",
                "Listez les pièges les plus courants et la correction immédiate à appliquer dès aujourd'hui.",
                "« Si tu fais l'erreur n°2 en $niche, arrête tout de suite ! »",
                "Liste rapide avec sous-titres contrastés (30s)"
            ),
            Quad(
                "Mythe vs Réalité : $niche",
                "Cassez une idée reçue très populaire pour déclencher des commentaires et des partages.",
                "« Tout le monde répète ça à propos de $niche… et c'est faux. »",
                "Écran scindé comparatif (40s)"
            ),
            Quad(
                "J'ai testé $niche pendant 7 jours",
                "Partagez une mini-expérience avant/après authentique qui tient le spectateur jusqu'à la fin.",
                "« Jour 1 vs Jour 7 sur $niche — je ne m'attendais pas à ça. »",
                "Storytelling vlog dynamique (45s)"
            ),
            Quad(
                "La checklist à enregistrer pour réussir en $niche",
                "Proposez un plan d'action numéroté très visuel qui favorise les sauvegardes sur $plat.",
                "« Fais une pause ou enregistre cette checklist pour plus tard. »",
                "Infographie animée + voix off (25–30s)"
            ),
            Quad(
                "Débutant vs Pro : la différence en $niche",
                "Comparez deux habitudes simples pour montrer comment gagner du temps et en qualité.",
                "« Regarde la différence énorme entre un débutant et un pro en $niche. »",
                "Comparaison visuelle avant/après (30s)"
            ),
            Quad(
                "L'outil ou astuce méconnue en $niche",
                "Révélez un secret pratique peu partagé qui apporte un résultat rapide et concret.",
                "« Presque personne n'utilise cette astuce pour $niche… »",
                "Démonstration écran / POV (35s)"
            ),
            Quad(
                "Ce que j'aurais aimé savoir plus tôt sur $niche",
                "Créez un lien de confiance grâce à un retour d'expérience sincère et inspirant.",
                "« Si je devais tout recommencer en $niche demain, je ferais ça. »",
                "Face caméra authentique (40s)"
            ),
            Quad(
                "3 questions fréquentes sur $niche (réponses directes)",
                "Répondez aux doutes n°1 de votre audience pour positionner votre compte comme une référence.",
                "« On me pose cette question sur $niche tous les jours… »",
                "Q&A dynamique avec bulles de texte (35s)"
            ),
            Quad(
                "Routine express de 5 minutes : $niche",
                "Montrez un enchaînement facile à reproduire immédiatement au quotidien.",
                "« Pas de temps ? Voici la routine $niche de 5 minutes qui marche. »",
                "Tutoriel chronométré avec minuteur (30s)"
            )
        )
        val setTwo = listOf(
            Quad(
                "Le défi 24h pour progresser en $niche",
                "Documentez un challenge court sur une journée entière avec un objectif chiffré clair.",
                "« Je me donne 24 heures pour transformer mes résultats en $niche. »",
                "Vlog défi rapide (45–60s)"
            ),
            Quad(
                "Top 3 ressources gratuites pour $niche",
                "Sélectionnez vos meilleurs outils, guides ou applications sans aucun budget requis.",
                "« Arrête de payer pour $niche avant d'avoir testé ces 3 trucs gratuits. »",
                "Top 3 face caméra + captures écran (35s)"
            ),
            Quad(
                "L'erreur invisible que 90% ignorent en $niche",
                "Mettez le doigt sur un détail subtil qui change radicalement le résultat final.",
                "« Si ça bloque encore en $niche, regarde ce petit détail… »",
                "Plan serré pédagogique (30s)"
            ),
            Quad(
                "Comment passer de 0 à premier résultat en $niche",
                "Tracez une feuille de route réaliste étape par étape pour motiver les débutants.",
                "« Voici le plan exact si tu pars de zéro en $niche aujourd'hui. »",
                "Feuille de route numérotée (45s)"
            ),
            Quad(
                "Mon pire échec en $niche (et la leçon)",
                "Racontez une anecdote mémorable pour humaniser votre contenu et captiver l'audience.",
                "« J'ai failli tout arrêter en $niche à cause de cette bêtise… »",
                "Storytelling face caméra (50s)"
            ),
            Quad(
                "Petit budget vs gros budget : $niche",
                "Comparez deux approches accessibles pour prouver que la méthode prime sur le prix.",
                "« Est-ce qu'il faut vraiment un gros budget pour réussir en $niche ? »",
                "Écran scindé test comparatif (40s)"
            ),
            Quad(
                "La méthode simple en 1 phrase pour $niche",
                "Condensez un concept complexe en une analogie mémorable et facile à partager.",
                "« Personne n'a jamais expliqué $niche aussi simplement que ça. »",
                "Explication minimaliste + tableau (25s)"
            ),
            Quad(
                "Ce qui a changé dans $niche cette année",
                "Décryptez une tendance récente pour profiter de la curiosité autour de l'actualité.",
                "« Oublie les vieux conseils de l'an dernier sur $niche… »",
                "Décryptage tendance rythmé (35s)"
            ),
            Quad(
                "Réaction / analyse d'un bon exemple en $niche",
                "Commentez ce qui fonctionne concrètement sur un cas réel inspirant de votre niche.",
                "« Regarde pourquoi cet exemple en $niche fonctionne aussi bien. »",
                "Écran vert / réaction commentée (40s)"
            ),
            Quad(
                "Plan d'action sur 30 jours pour $niche",
                "Découpez le mois en 4 semaines simples afin d'encourager les abonnés à revenir suivre la suite.",
                "« Sauvegarde cette vidéo : c'est ton plan $niche pour les 30 prochains jours. »",
                "Mini-série structurée en 4 points (45s)"
            )
        )
        val chosen = if (batchNumber % 2 == 1) setOne else setTwo
        return chosen.mapIndexed { index, idea ->
            """
                IDÉE ${index + 1}
                TITRE : ${idea.first}
                DESCRIPTION : ${idea.second}
                HOOK : ${idea.third}
                FORMAT : ${idea.fourth}
            """.trimIndent()
        }.joinToString("\n\n")
    }

    private fun buildEnglishDemoIdeas(
        niche: String,
        platform: ContentPlatform,
        tone: String,
        batchNumber: Int
    ): String {
        val plat = platform.displayName
        val setOne = listOf(
            Quad(
                "The 60-second beginner guide to $niche",
                "Break down the 3 core basics anyone needs to start without overwhelm ($tone tone).",
                "\"Here is how to understand $niche in under 45 seconds…\"",
                "Fast-paced talking head (35–45s)"
            ),
            Quad(
                "3 mistakes ruining your results in $niche",
                "Call out common traps and show the quick fix viewers can apply right away.",
                "\"If you are making mistake #2 in $niche, stop right now!\"",
                "Numbered list with bold captions (30s)"
            ),
            Quad(
                "Myth vs Reality: $niche",
                "Challenge a widely repeated belief to spark immediate comments and shares.",
                "\"Everyone repeats this about $niche… and it is wrong.\"",
                "Split-screen comparison (40s)"
            ),
            Quad(
                "I tried $niche for 7 days",
                "Share an authentic before-and-after experiment that keeps viewers watching till the end.",
                "\"Day 1 vs Day 7 of $niche — the outcome surprised me.\"",
                "Mini-vlog storytelling (45s)"
            ),
            Quad(
                "The save-worthy $niche checklist",
                "Deliver a crisp, numbered roadmap designed for high save rates on $plat.",
                "\"Pause or save this checklist before you scroll past.\"",
                "Clean on-screen checklist + voiceover (25–30s)"
            ),
            Quad(
                "Beginner vs Pro: $niche edition",
                "Contrast two simple habits to highlight what actually moves the needle.",
                "\"Watch the huge difference between a beginner and a pro in $niche.\"",
                "Side-by-side visual demo (30s)"
            ),
            Quad(
                "The underrated tip nobody shares about $niche",
                "Spotlight one practical shortcut that produces an immediate, visible payoff.",
                "\"Almost nobody uses this trick for $niche…\"",
                "POV walkthrough / screen demo (35s)"
            ),
            Quad(
                "What I wish I knew sooner about $niche",
                "Build trust and relatability with honest advice from personal experience.",
                "\"If I had to restart $niche from zero tomorrow, I would do this.\"",
                "Authentic talking head (40s)"
            ),
            Quad(
                "Answering 3 common $niche questions",
                "Tackle the exact beginner doubts that fill your comments to position yourself as a guide.",
                "\"People ask me this about $niche every single day…\"",
                "Rapid-fire Q&A with text bubbles (35s)"
            ),
            Quad(
                "My 5-minute daily $niche routine",
                "Demonstrate a simple, repeatable habit viewers can try immediately today.",
                "\"Short on time? This 5-minute $niche routine actually works.\"",
                "Timed montage with countdown (30s)"
            )
        )
        val setTwo = listOf(
            Quad(
                "The 24-hour $niche challenge",
                "Document a focused one-day experiment with one measurable goal from start to finish.",
                "\"I gave myself 24 hours to level up my $niche results.\"",
                "Dynamic challenge vlog (45–60s)"
            ),
            Quad(
                "Top 3 free resources for $niche",
                "Curate your favorite zero-budget tools, apps, or guides viewers can bookmark instantly.",
                "\"Stop paying for $niche before trying these 3 free tools.\"",
                "Top-3 screen recording + face cam (35s)"
            ),
            Quad(
                "The subtle detail holding back your $niche progress",
                "Zoom in on a tiny mistake most creators overlook that unlocks cleaner results.",
                "\"If you feel stuck with $niche, check this one tiny detail…\"",
                "Close-up educational breakdown (30s)"
            ),
            Quad(
                "Zero to first win in $niche",
                "Give beginners a motivating step-by-step path to their very first breakthrough.",
                "\"Here is the exact roadmap if you are starting $niche from scratch.\"",
                "Numbered roadmap graphic (45s)"
            ),
            Quad(
                "My biggest $niche fail (and lesson learned)",
                "Tell a memorable story about what went wrong to make your channel more human.",
                "\"I almost quit $niche after making this painful mistake…\"",
                "Candid storytelling (50s)"
            ),
            Quad(
                "Low budget vs high budget: $niche test",
                "Compare an affordable setup against a premium one to prove strategy beats spending.",
                "\"Do you actually need a big budget to succeed in $niche?\"",
                "Split-screen side-by-side test (40s)"
            ),
            Quad(
                "$niche explained in one simple analogy",
                "Distill a confusing topic into a sticky, shareable explanation anyone remembers.",
                "\"Nobody has ever explained $niche this simply before.\"",
                "Minimalist visual explainer (25s)"
            ),
            Quad(
                "What changed in $niche this year",
                "Highlight a fresh shift or trend so viewers feel ahead of the curve.",
                "\"Forget last year's advice on $niche — here is what works now.\"",
                "Fast trend breakdown (35s)"
            ),
            Quad(
                "Breaking down a winning $niche example",
                "Analyze why a strong real-world example works so viewers can copy the structure.",
                "\"Look closely at why this $niche example works so well.\"",
                "Green screen reaction breakdown (40s)"
            ),
            Quad(
                "Your 30-day $niche action plan",
                "Split the month into 4 simple weekly milestones to encourage saves and follows.",
                "\"Save this video — it is your $niche blueprint for the next 30 days.\"",
                "4-week structured series opener (45s)"
            )
        )
        val chosen = if (batchNumber % 2 == 1) setOne else setTwo
        return chosen.mapIndexed { index, idea ->
            """
                IDEA ${index + 1}
                TITLE: ${idea.first}
                DESCRIPTION: ${idea.second}
                HOOK: ${idea.third}
                FORMAT: ${idea.fourth}
            """.trimIndent()
        }.joinToString("\n\n")
    }

    private data class Quad(
        val first: String,
        val second: String,
        val third: String,
        val fourth: String
    )
}
