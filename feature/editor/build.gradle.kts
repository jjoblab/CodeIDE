// Module feature — voir README.md et docs/ARCHITECTURE.md.
// Étape 13 : fondations de l'espace de travail (EditorActivity).

plugins {
    id("codeide.android.feature")
}

dependencies {
    // Centre de sorties (ADR 0162, lot L2) : la carte « banc sorties » de
    // la configuration tooling ouvre BancSortiesActivity — première arête
    // feature:editor → feature:sorties (le panneau et les points
    // d'entrée ouvriront le lecteur aux lots L5b/L5d).
    implementation(project(":feature:sorties"))

    // Bibliothèque d'édition — LA BASCULE PIGMA (ADR 0163, branche
    // pigma/remplacement-editeur) : `code-editor` cède la place à
    // Pigma v1.0.0 (JitPack). L'artefact `editor` expose en api le
    // cœur (tampon, annulation), le moteur de coloration, l'annotateur,
    // le client LSP (lsp4j) et la couche IA par contrat — l'exception
    // « seule dépendance externe d'une feature » (ADR 0026) demeure
    // UNE : pigma-editor entre, cel-ui sort (phase 0 du remplacement).
    implementation(libs.pigma.editor)

    // Hôte LSP Java (mission « LSP Java » étape 4 lot h2, §16.2) :
    // SessionLsp + la définition cel-lsp du serveur Java. La feature ne
    // déclare PAS cel-lsp (l'exception feature reste cel-ui SEULE) :
    // les types LspProject/LspEditor/SessionLsp arrivent par l'API de
    // :lsp:host (sa dépendance cel-lsp est `api` — traversée documentée
    // §16.1 : « la DefinitionServeurLspJava traverse la surface
    // publique, branchement LspProject côté feature à l'étape 4 h2 »).
    // L'hôte vit dans le dépôt séparé jjoblab/codeide-lsp depuis la
    // bascule du 2026-10-17 (plan §9) : composite en dev (substitution),
    // binaire sinon.
    implementation(libs.lsp.host)

    // Contrat de session de projet (mission « Cycle de vie » étape C,
    // ADR 0114) : la feature branche ses ressources (session LSP, flush
    // des sauvegardes) sur GestionnaireSessionProjet/Fermable — la
    // couture DI vit dans di/ModuleSessionProjet.kt.
    implementation(project(":core:session"))

    // Lot LSP-2 (ADR 0128 §4) : dépôt DÉDIÉ des réglages LSP — la
    // session câble budget du cache et surveillance des fichiers
    // externes (LspSettingsStore, hors AppSettings ; exception feature
    // documentée dans ModuleRulesPlugin, même précédent que
    // :feature:preview → SettingsDataStore en PE7c).
    implementation(project(":core:datastore"))

    // Mission « Previews » PE1 (PREVIEW.md §3) : panneau d'aperçu XML —
    // le moteur et la vue vivent dans :preview:xml (la dépendance
    // LayoutLib y est confinée, la feature ne la voit jamais ; PE2 y
    // ajoutera le processus :preview).
    implementation(project(":preview:xml"))

    // Mission « Previews » C1 (PREVIEW.md §4) : carte « goutte d'eau » —
    // le moteur de preview Compose (interpréteur sur l'arbre du LSP
    // Kotlin, rendu dans le processus :preview) alimente l'hôte cel-ui
    // B27 de l'éditeur ; la dépendance Compose reste confinée à
    // :preview:compose, la feature ne la voit jamais (ADR 0002 intact).
    implementation(project(":preview:compose"))

    // Tests du ViewModel : fakes et horloge virtuelle.
    // Lot LSP-2 : le socle de test construit un LspSettingsStore réel
    // (DataStore sur fichier temporaire) — androidx.datastore est
    // `implementation` côté :core:datastore (non transitif), le socle
    // en a besoin directement.
    testImplementation(libs.androidx.datastore)
    testImplementation(libs.junit4)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(project(":core:testing"))

    // Régression de layout (correctif v0.19.0) : gonfler le vrai
    // activity_editor.xml sous Robolectric — un <menu> inline y faisait
    // planter LayoutInflater (rapport 8b5b73f1). Mêmes versions que le
    // module app, déjà vérifiées dans le catalogue.
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
// Exception lint ciblée (règle 8 : minimale et commentée) — RestrictedApi
// ne tient PAS compte des @SuppressLint Kotlin pour les propriétés
// (comportement lint connu). `EditorView.painterHost` est la voie
// DOCUMENTÉE du rendu d'inlays (ADR 0129 §4) sur la bibliothèque sœur
// cel-ui du même éditeur : l'annotation RestrictTo vise les
// consommateurs EXTERNES, pas l'intégration hôte de CodeIDE. Seul
// FantomeCompletionIa accède à ce champ.
extensions.configure<com.android.build.api.dsl.LibraryExtension>("android") {
    lint {
        disable.add("RestrictedApi")
    }
}
