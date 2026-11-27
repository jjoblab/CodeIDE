// CodeIDE — paramètres du build multi-modules.
// Modules de la section 5.1 du prompt maître (18 à la fin de la Phase 1) ;
// la Phase 2 (terminal intégré, prompt compagnon Terminal-1) ajoute
// core:bootstrap puis core:terminal-runtime et feature:terminal.

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

// Dépôts frères — TOUS SUR JITPACK (bascule du 2026-11-27, décision
// propriétaire : « code-lsp, LayoutLib… tous les dépôts frères de
// CodeIDE sont disponibles sur JitPack » — GitHub Packages et le mode
// composite -Pfreres.sources sont retirés, codeide-lsp est archivé).
// La voie binaire demeure PAR DÉFAUT : un frère modifié est republié
// (tag → JitPack → bump du catalogue via scripts/bump-frere.sh).
// JitPack ne demande AUCUN jeton (paquets publics) et publie les
// modules de chaque frère sous com.github.jjoblab.<repo>:<module>.
// Les filtres de contenu restent stricts — aucun lookup pour les
// autres groupes, et jitpack.io ne tente pas de builder les dépôts
// des groupes exclus.

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Bibliothèque d'édition code-editor (prompt compagnon, section 2.2),
        // terminal Termux (ADR 0036) et PIGMA (ADR 0163 — le remplacement
        // de code-editor sur la branche pigma/remplacement-editeur) :
        // JitPack pour un build autonome sans jeton — GitHub Packages
        // resterait l'alternative documentée pour un usage local. FILTRE
        // STRICT (2026-10-17) : JitPack suit la convention
        // com.github.<user>.<repo> et matche donc AUSSI les coordonnées
        // des dépôts frères (codeide-tooling/lsp, LayoutLib) — sans filtre,
        // la résolution binaire partait en timeout sur jitpack.io (JitPack
        // tente de builder le dépôt à la volée) avant d'atteindre le
        // registre Packages.
        maven {
            url = uri("https://jitpack.io")
            content {
                // Seuls ces SIX groupes viennent de JitPack (inventaire du
                // 2026-10-17, frères ajoutés le 2026-11-27 — la bascule
                // JitPack des dépôts frères : LayoutLib, codeide-tooling,
                // code-lsp ; Pigma y rejoint pour la branche du
                // remplacement de l'éditeur). La liste doit être tenue à
                // jour : tout nouveau groupe JitPack s'ajoute ici.
                includeGroup("com.github.jjoblab.code-editor")
                includeGroup("com.github.termux.termux-app")
                includeGroup("com.github.jjoblab.LayoutLib")
                includeGroup("com.github.jjoblab.codeide-tooling")
                includeGroup("com.github.jjoblab.code-lsp")
                includeGroup("com.github.jjoblab.Pigma")
            }
        }
        // Tooling Gradle (G2) : org.gradle:gradle-tooling-api ne vit que sur le
        // dépôt officiel de Gradle — les métadonnées Maven Central de cette
        // coordonnée sont périmées (7.3-snapshot de 2021). Vérifié le
        // 2026-09-24 (voir docs/TOOLING.md).
        maven { url = uri("https://repo.gradle.org/gradle/libs-releases/") }
        // LSP Kotlin (K1, ADR 0115) : org.jetbrains:syntax-api — l'arbre de
        // construction syntaxique contre lequel la grammaire vendorée du
        // compilateur Kotlin est écrite. Pas sur Central (artefact de la
        // plateforme IntelliJ), publié sur intellij-dependencies ; accès
        // par le cache-redirector public de JetBrains (plus stable que
        // packages.jetbrains.team, même contenu). Filtre strict : rien
        // d'autre ne vient de là.
        maven {
            url = uri("https://cache-redirector.jetbrains.com/intellij-dependencies")
            content {
                // Le filtre doit admettre les coordonnées RACINES (métadonnées
                // KMP) ET leurs variantes par cible (-jvm…) — un filtre ne
                // nommant que la racine résout les métadonnées puis ne
                // trouve aucun jar. lang-syntax = arbre syntaxique KMP
                // (SyntaxNode/LeafSyntaxNode) dont syntax-api dépend.
                includeModuleByRegex("org\\.jetbrains", "syntax-api.*")
                includeModuleByRegex("org\\.jetbrains", "lang-syntax.*")
            }
        }
        // Chemin binaire, vitesse d'itération : mavenLocal EN TÊTE — le
        // publishToMavenLocal d'un frère modifié (même version) y fait
        // ombre à JitPack et est consommé immédiatement, sans attendre
        // la publication. FILTRE STRICT : seuls les groupes frères y
        // résolvent — mavenLocal ne masque jamais Central.
        mavenLocal {
            content {
                includeGroup("com.github.jjoblab.LayoutLib")
                includeGroup("com.github.jjoblab.codeide-tooling")
                includeGroup("com.github.jjoblab.code-lsp")
            }
        }
    }
}

// Convention plugins de build-logic (build inclus).
includeBuild("build-logic")

// LayoutLib (github.com/jjoblab/LayoutLib — projet personnel du
// propriétaire) : moteur de rendu des previews XML. COORDONNÉES
// com.github.jjoblab.LayoutLib:* résolues de mavenLocal
// (publishToMavenLocal du frère) ou de JITPACK (bascule du 2026-11-27 :
// les dépôts frères vivent sur JitPack, publication v3.7.1 — plus de
// jeton, plus de registre Packages, plus de composite). L'épinglage
// vaut la version du catalogue.

// Tooling Gradle (dépôt jjoblab/codeide-tooling — bascule du 2026-10-17,
// docs/archive/PLAN_SEPARATION_DEPOTS.md §9) : protocol, api, server et testing
// consommés en COORDONNÉES EXTERNES com.github.jjoblab.codeide-tooling:*
// — miroir exact du mécanisme LayoutLib ci-dessus : mavenLocal
// (publishToMavenLocal du frère) ou JITPACK (bascule du 2026-11-27,
// publication v1.2.0 — plus de jeton, plus de registre Packages, plus de
// composite). L'épinglage vaut la version du catalogue.

// Dépôt jjoblab/code-lsp — LES LSP DE CODEIDE (décision propriétaire du
// 13/11/2026 : migration de l'hôte :host et du moteur :xml depuis
// codeide-lsp, archivé et rendu privé après cette bascule). Les moteurs
// Java/Kotlin (bascules §8.5 / ADR 0136) et le socle model/index sont
// déjà publiés par CE dépôt — l'hôte les consomme par ses coordonnées,
// miroir de l'ancien POM. Les coordonnées jo.codeide.lsp.* sont
// remplacées par com.github.jjoblab.code-lsp:* (bascule JitPack du
// 2026-11-27, publication v1.15.0 — plus de jeton, plus de registre
// Packages, plus de composite) ; l'épinglage vaut la version du
// catalogue.

rootProject.name = "CodeIDE"

include(":app")

// Mission « Exécuter » R2 (ADR 0103) : bibliothèque de débogage Java pure
// injectée dans les builds debug des projets de l'utilisateur — zéro
// dépendance, zéro permission, jamais active hors debug. L'AAR est un
// artefact de build recopié vers les assets de l'app (copierAarVersAssets).
include(":applog-runtime")

// Socle transverse.
include(":core:model")
include(":core:domain")
// Mission « Cycle de vie » (prompt 3 §5.1, étape B — ADR 0114) : contrat de
// session de projet (machine à états observable) et registre de fermeture
// (Fermable : ordre inverse, délai par élément, drapeau « ne pas annuler »).
// Kotlin JVM PUR — les adaptateurs des ressources réelles vivront en
// étape C (feature:editor) et D (tooling).
include(":core:session")
// Mission IA (ADR 0122) : domaine IA — Kotlin JVM PUR, explicitApi ; les
// livrables (AiMessage, ports AiProvider, cas d'usage) arrivent au lot IA-1.
include(":core:ai")
include(":core:data")
include(":core:database")
include(":core:datastore")
// Mission IA (ADR 0122) : stockage IA — KeyVault (Keystore) et
// AiSettingsStore (DataStore dédié), lot IA-2 (ADR 0124 §1).
include(":core:ai-storage")
include(":core:storage")
include(":core:logging")
include(":core:crash")
include(":core:ui")
include(":core:testing")

// Phase 2 — terminal intégré (prompt compagnon Terminal-1, section 2.1) :
// localisation des outils et environnement de sous-processus.
include(":core:bootstrap")
include(":core:terminal-runtime")

// Fonctionnalités.
include(":feature:onboarding")
include(":feature:home")
include(":feature:newproject")
include(":feature:settings")
include(":feature:diagnostics")
include(":feature:install")
include(":feature:editor")
// Centre de sorties (ADR 0162, lot L2) : module du lecteur unifié —
// composant de lecture virtuel (ADR 0159), contrôleurs, source factice et
// banc de mesure. feature:editor ouvre son écran de diagnostic banc (lot
// L2) ; le raccord Gradle (L3) et la migration Logcat/Journal (L4)
// viendront ensuite. Le trio feature standard suffit (core:ui/domain/
// model) — aucune arête feature:sorties → autre feature.
include(":feature:sorties")
// Terminal T5 : écran plein écran du terminal (prompt Terminal-1, section 5).
include(":feature:terminal")
// Previews PE6-0 (maquette docs/mockups/apercu-xml.html § « Activité
// dédiée ») : PreviewActivity — le panneau d'aperçu XML quitte
// l'overlay d'EditorActivity pour son propre écran, sur le patron du
// terminal (AppNavigator.openPreview, session partagée par le port
// SourceApercu de :core:domain).
include(":feature:preview")
// Mission IA (ADR 0122) : tiroir IA (Chat/Agent/Historique), écrans
// Paramètres → IA, consentement — exception feature explicite :feature:ai
// → :core:ai. Échafaudage IA-0 ; fragment du tiroir au lot IA-3.
include(":feature:ai")

// Mission IA (ADR 0122/0123) : transport IA — Kotlin JVM PUR, UNIQUE
// point de sortie réseau IA (AiHttpTransport, HttpURLConnection) ;
// adaptateurs Anthropic et « compatible OpenAI » au lot IA-1.
include(":ai:providers")

// Outils (hors application — étape 9, ADR 0019 : harnais de vérification).
include(":tools:generateur")

// Phase 2 — tooling Gradle client-serveur (prompt compagnon Tooling,
// section 2.1) : protocol, api, server et testing ont rejoint le dépôt
// séparé jjoblab/codeide-tooling (bascule du 2026-10-17, recette §9 du
// plan) — seuls le client (G3) et le daemon (G4) restent ici, liés à
// :core:domain (audit de frontière §8 du plan).
include(":tooling:client")
include(":tooling:daemon")

// Mission « LSP » (moteurs Java/Kotlin/XML, hôte, index, modèle) : les
// 8 modules :lsp:* ont rejoint le dépôt séparé jjoblab/codeide-lsp
// (bascule du 2026-10-17, recette §9 du plan — composite en dev,
// coordonnées com.github.jjoblab.codeide-lsp:*). L'app et
// feature:editor ne voient que :lsp:host — désormais externe.
// :preview:xml (mission « Previews », PREVIEW.md étape PE1, P1–P5) :
// moteur de preview XML sur LayoutLib (jjoblab, build composite en source
// — la substitution des coordonnées com.github.jjoblab.LayoutLib:* vit
// plus haut dans ce fichier) — rendu bitmap off-screen sur fil dédié
// (in-process à PE1, processus :preview à PE2), validation XmlPullParser,
// dernier rendu valide conservé pendant les frappes. La vue (VuePreviewXml)
// et le moteur sont consommés par feature:editor ; la dépendance LayoutLib
// reste confinée ici.
include(":preview:xml")
// :preview:compose (mission « Previews », PREVIEW.md §4 — PC1/PC2, C1) :
// moteur de preview Compose PAR INTERPRÉTEUR sur l'arbre d'appels neutre
// du LSP Kotlin (previews(uri) v1.4.0) — le runtime Compose y est
// EMBARQUÉ comme bibliothèque d'interprétation (ADR 0002 intact : pas
// de Compose pour l'UI CodeIDE), le rendu vit dans le processus :preview
// (PC4 : garde-fous + sandbox par construction — le programme interprété
// n'exécute QUE les composables du registre), streaming bitmap vers la
// carte « goutte d'eau » de l'éditeur. La dépendance Compose reste
// confinée ici.
include(":preview:compose")
