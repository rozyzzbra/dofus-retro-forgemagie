# Guide pour Claude : installer la forgemagie

Ce dépôt ajoute une fenêtre de forgemagie à un serveur StarLoco et à son client Dofus Retro 1.50.
Tu lis ce fichier pour l'**installer chez la personne**, du début à la fin. Réponds en français, avec des mots simples.

## Règles

- Ne supprime rien. Fais la sauvegarde (étape 2) avant toute modification.
- N'écrase jamais ses fichiers avec ceux de ce dépôt s'ils ont déjà été modifiés : applique les correctifs.
- N'arrête pas son serveur ni son jeu toi-même : demande-lui de le faire.
- Si une étape échoue, arrête-toi et explique. N'installe pas un seul des deux côtés : la fenêtre a besoin du serveur **et** du client.

## 1. Repérer son installation

Cherche d'abord, puis demande seulement ce qui manque :

| Il faut | Pour |
|---|---|
| Les sources de [StarLoco-Game](https://github.com/StarLoco/StarLoco-Game) et le `game.jar` utilisé | serveur |
| Un JDK 21 (`javac -version`), Gradle seulement pour tout recompiler | serveur |
| Les sources de [retro-client](https://github.com/emkagari/retro-client) (1.50.0) | client |
| Node 24, Java 11+, [FFDec](https://github.com/jindrapetrik/jpexs-decompiler) 26+ et le client officiel Dofus Retro installé | client |

Pas de sources ? Clone-les à la version exacte :

```bash
git clone https://github.com/StarLoco/StarLoco-Game && git -C StarLoco-Game checkout b3db1ef
git clone https://github.com/emkagari/retro-client && git -C retro-client checkout 02791d81
```

Si la personne a seulement un `game.jar` d'une autre version ou déjà modifié, sans ses sources, préviens-la : recompiler depuis `b3db1ef` lui ferait perdre ses modifications. Demande-lui avant de continuer.

## 2. Sauvegarder

Demande de fermer le jeu et d'arrêter le serveur. Vérifie ensuite que `game.jar` n'est plus utilisé, puis copie dans un nouveau dossier daté : `game.jar`, les dossiers `src` et `scripts` du serveur, `src` du client, et le `loader.swf` du client utilisé.
Aucune table de la base n'est modifiée par l'installation. Un export de la base reste conseillé.

## 3. Appliquer les correctifs

Dans les sources du serveur, puis du client :

```bash
git apply --check <ce dépôt>/serveur/forgemagie.patch && git apply <ce dépôt>/serveur/forgemagie.patch
git apply --check <ce dépôt>/client/forgemagie.patch && git apply <ce dépôt>/client/forgemagie.patch
```

Si `--check` échoue, les sources ont déjà été modifiées. Essaie `git apply --3way`, sinon reporte les blocs à la main en gardant les changements de la personne. Les fichiers complets de `serveur/` et `client/` servent de modèle.

## 4. Compiler le serveur

Le plus simple est de mettre à jour une copie du `game.jar` existant, avec les seuls fichiers changés. Il doit venir des mêmes sources.
Depuis le dossier du serveur, sous Linux et macOS remplace `;` par `:` :

```bash
mkdir -p maj && cp game.jar game-fm.jar
S=src/org/starloco/locos
javac -encoding UTF-8 -cp "game.jar;libs/*" -d maj $S/client/Player.java $S/command/CommandPlayer.java $S/command/AbrakFm.java $S/game/GameClient.java $S/job/JobAction.java $S/job/JobCraft.java $S/object/GameObject.java
jar uf game-fm.jar -C maj .
```

Autre possibilité : `gradle jar`, qui recompile tout dans `build/libs/game.jar`.

Sans erreur, remplace `game.jar` par `game-fm.jar`. Vérifie aussi que le dossier `scripts` **utilisé par le serveur** contient `scripts/data/skills/job_magus.lua` : sans lui, les ateliers ne s'ouvrent pas.

## 5. Compiler le client

Dans `retro-client`, copie `retro.local.example.json` en `retro.local.json`. Mets-y le chemin de `ffdec.jar`, de Java et du client officiel (`upstream`), et retire les clés inutilisées. Puis :

```bash
node tools/build.mjs
node tools/package.mjs
```

Le client prêt est dans `dist/<système>/`. Si la personne a déjà un client 1.50 fait avec ce projet, remplacer son `resources/app/retroclient/loader.swf` par `build/loader.swf` suffit, et garde son `config.xml` (l'adresse de son serveur).

Pour un client neuf, mets l'adresse du serveur de la personne dans `dist/<système>/resources/app/retroclient/config.xml`.
L'avertissement « this official client's loader.swf isn't the one base 1.50.0 was made from » n'a pas empêché le client de se construire pendant nos essais.

## 6. Vérifier en jeu

La personne lance le serveur et le client. Il lui faut un métier de mage, et l'outil du métier équipé.

1. Ouvrir un atelier : la fenêtre s'affiche, avec le tableau une fois l'objet posé.
2. Cliquer une rune : le résultat, les chances et l'historique se mettent à jour.
3. Sur un objet qui a déjà 1 PA, tenter une rune PA : refus, rune gardée.
4. Fusionner une potion sur une pile d'armes : l'historique la nomme, et une seule arme change.

| Problème | Cause probable |
|---|---|
| L'atelier est grisé | outil du métier non équipé |
| L'atelier ne s'ouvre pas | `job_magus.lua` absent du dossier `scripts` utilisé |
| L'ancienne fenêtre s'affiche | ancien `loader.swf` |
| La fenêtre s'ouvre, le tableau reste vide | ancien `game.jar` |
| Une pièce refuse de se poser | mauvais atelier, ou pièce non forgeable (armes et panoplies de classe) |

Pour revenir en arrière : remettre les fichiers de la sauvegarde.
À la fin, dis à la personne ce qui a été changé, où est la sauvegarde, et ce qui n'a pas pu être vérifié.

# Comprendre le code

Règles du jeu (limite de 101, taux) : `README.md`.

## Serveur (`serveur/src/org/starloco/locos/`)

| Fichier | Rôle |
|---|---|
| `command/AbrakFm.java` | Paquets `EZ`, runes en banque, commandes, limite de 101 (`refusExo`, `refus`, `POIDS_MAX`) |
| `job/JobAction.java` | `craftMaging1` : fusion. Taux et pertes d'origine. `ouvrir`, `fusionner`, `majObjet`, `appliquerPotion` ajoutés |
| `game/GameClient.java` | `case 'Z'` des échanges ; bloc `CRAFTING` remis en service (en commentaire dans StarLoco) |
| `job/JobCraft.java` | Minuteur de 500 ms du bouton d'origine ; `actif()` l'annule si l'atelier a été fermé |
| `object/GameObject.java` | `getClone` copie les textes (signature) ; `encodeStats` écrit le jet réel des panoplies de classe |
| `client/Player.java` | `useCraftSkill` relie l'atelier (`JobAction`) au joueur |
| `command/CommandPlayer.java` | `.runes`, `.jets`, `.rune` |
| `scripts/data/skills/job_magus.lua` | Déclare les ateliers de forgemagie, absents des scripts d'origine |

Le taux d'exo PA / PM / PO est dans `craftMaging1`, sous `// Pa/Pm/Po` (`criticSuccess = 1`, `criticFail = 99`).

## Client (`client/src/`)

`FmPanel.as` (tableau, historique), `FmBanque.as` (runes en banque), `ForgemagusCraft.as` (fenêtre), `Exchange.as` (copie du sac),
`DataProcessor.as` (`case "Z"`), sprite `1149_UI_ForgemagusCraft` (mise en page), images `assets/new/forge/`.

## Paquets

- Client : `EZG` état, `EZF` fusionner, `EZR<idRune>` poser une rune du sac et fusionner, `EZQ` banque, `EZT<id>:<qté>;...` transfert.
- Serveur : `EZE<guid>;<enCours>|<effet,min,max,actuel,rune,qté,pa,qté,ra,qté>|...`, `EZF<résultat>;<rune>;<effet:écart,...>;<succès,neutre,échec>`
  (0 succès, 1 neutre, 2 échec), `EZQ<coût>|...`.

## Tests

Résultats déjà obtenus et points non testés : `TESTS.md`.

Piège : la stat Dommages vaut 112 dans certains modèles d'objets et 121 sur l'objet et la rune (`AbrakFm.norme`).
