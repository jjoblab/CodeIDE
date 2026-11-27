# ADR 0163 — Remplacement de la bibliothèque d'édition code-editor par Pigma

- **Statut** : **proposé** (branche dédiée `pigma/remplacement-editeur` ; le
  remplacement intégral se découpe en phases ci-dessous — la phase 0 pose
  la dépendance et la vue, les suivantes migrent une surface à la fois).
- **Date** : 2026-11-27
- **Décideurs** : jjoblab
- **Dépend de** : ADR 0026 (exception de dépendance cel-ui dans une feature),
  ADR 0028 (onglets d'édition, UNE EditorView), ADR 0136 (capacités LSP
  fermées par défaut). **Bibliothèque** : `jjoblab/Pigma` v1.0.0, publiée sur
  JitPack (`com.github.jjoblab.Pigma:editor:1.0.0`, build OK, six modules,
  sources comprises — vérifié le jour même avant l'ouverture de cette
  branche).

## Contexte

La bibliothèque d'édition consommée jusqu'ici (`com.github.jjoblab.code-editor:cel-ui`,
v4.14.1) et Pigma (`jjoblab/Pigma`) sont deux moteurs d'édition du même
propriétaire. Pigma vient d'être publié (v1.0.0 : coloration paresseuse
multi-langages, plis, recherche/remplacement, complétion, 29 popups, client
LSP multi-serveurs sur lsp4j, couche IA par contrat, accessibilité — 545
tests verts, licence MIT). Le propriétaire demande le remplacement de
l'éditeur de CodeIDE par Pigma, sur une branche dédiée
(`pigma/remplacement-editeur`), pour valider la bibliothèque dans son
application hôte de référence.

## La surface consommée aujourd'hui (13 fichiers)

Vérifiée par `grep -rln "jo.codeeditor" feature/ app/ preview/ core/ tooling/`
(sources principales et tests de `feature:editor`, plus `ThemeEditeur.kt`
dans `core:model`) :

| Surface cel-ui | Consommateurs | Équivalent Pigma |
| --- | --- | --- |
| `EditorView` (vue, XML `activity_editor.xml` + `HostApercuCompose`, `FantomeCompletionIa`, `EditorActivity`) | 5 | `jo.pigma.editor.EditorView` (l'équivalent direct — une seule vue, Canvas) |
| `EditorSearchBar` (XML, liée par `barreRecherche.bind(vue)`) | 1 (layout) | la barre de recherche Pigma dessinée DANS la vue (`toggleSearchPopup`) — le widget XML disparaît |
| `SymbolBarView` (XML, 44 dp, `setOnSymbolTap`) | 1 (layout + activité) | la structure du document Pigma (`showStructurePopup` / l'arbre des symboles) — le remplacement exact de la barre se traite en phase 3 |
| `EditorSession` (document + undo, onglets, `SourceApercuSession`, `EditorViewModel`) | 8 | `TextBuffer` + `UndoStack` de `:core` Pigma (`EditorView.getBuffer()`, `getUndoStack()`) |
| `EditorDocument`, `Selection` | 2 | le tampon `TextBuffer` (positions offsets, `setSelection`) |
| `EditorTheme` (thèmes, `ThemeEditeur` de `core:model`) | 3 | `EditorThemes` + `PopupStyle` Pigma |
| `LspEditor`, `LspProject`, `LspEditorViewHost` (CoordonnateurLsp) | 1 | `LspEditor` + `LspWorkspace` de `:lsp` Pigma (façade `editor/lsp/LspEditor`) |
| `EditorDecorationPainter`, `EditorPaintContext` (inlay fantôme IA) | 1 | le texte fantôme Pigma (`:ai`, `GhostTextState` — désactivé par défaut, l'hôte l'arme) |
| `EditorPreviewHost` (aperçu Compose dans l'éditeur) | 1 | à conserver en phase 4 : l'hôte d'aperçu Pigma (`setInfoProvider` le plus proche ; l'aperçu Compose exige une extension dédiée) |
| `DiagnosticShift` (diagnostics de session) | 1 | les diagnostics Pigma (`setDiagnosticProvider`, `DiagnosticCard`) |

## Décision

1. Le remplacement se fait SUR LA BRANCHE `pigma/remplacement-editeur`,
   par phases livrées une à une (jamais un big-bang) : la CI couvre chaque
   push, la chaîne locale s'exécute avant chacun.
2. **Phase 0 (ce commit)** : la dépendance `libs.codeeditor.ui` cède la
   place à `com.github.jjoblab.Pigma:editor:1.0.0` (JitPack, l'exception
   de dépendance externe d'une feature suit le même régime que cel-ui —
   ADR 0026 étendu), la vue du layout devient `jo.pigma.editor.EditorView`,
   l'activité démontre la vie de l'éditeur Pigma dans l'écran (le document
   s'ouvre, la coloration vit).
3. Les phases suivantes migrent les surfaces une à une : sessions/onglets
   (EditorSession → TextBuffer/UndoStack, l'état par document
   `DocumentState`), LSP (CoordonnateurLsp → la façade `LspEditor` de
   Pigma — les serveurs `:lsp:host` de codeide-lsp restent, le branchement
   change), barre de symboles et recherche (les popups Pigma), fantôme IA
   et aperçu Compose (les hooks Pigma), thèmes (EditorThemes/PopupStyle).
4. **Aucun retrait de codeide-lsp** : les serveurs Java/Kotlin/XML restent
   consommés par leurs coordonnées actuelles ; seule la couche de
   branchement à l'éditeur change (la façade Pigma enveloppe lsp4j — le
   protocole est le même).

## Conséquences

- L'exception « seule dépendance externe d'une feature » (ADR 0026)
  demeure UNE : `cel-ui` sort, `pigma-editor` entre.
- Les fonctionnalités portées par la version 4.14.1 de cel-ui et absentes
  de Pigma v1.0.0 seront inventoriées en phase 1 (aucune perte silencieuse :
  l'aperçu Compose dans l'éditeur est le candidat le plus engagé).
- La bibliothèque Pigma est en Java (CodeIDE est en Kotlin — aucun Java
  écrit à la main ici : la consommation d'une bibliothèque Java n'est pas
  du Java écrit ; la règle « Kotlin 100 % » porte le code du dépôt).
