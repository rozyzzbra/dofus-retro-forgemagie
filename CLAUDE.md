# Guide pour Claude

Ce dépôt ajoute une fenêtre de forgemagie à StarLoco-Game (`b3db1ef`) et retro-client (`02791d81`). Réponds en français.
Demande une sauvegarde avant d'intégrer. Applique les `.patch` ; si les sources ont déjà été modifiées, utilise `git apply --3way` ou reporte les blocs à la main.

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

## À vérifier en jeu

1. Ouvrir un atelier avec un métier de mage : la fenêtre s'affiche, avec le tableau une fois l'objet posé.
2. Cliquer une rune : le résultat, les chances et l'historique se mettent à jour.
3. Sur un objet qui a un exo PA, tenter une rune PM : refus, rune gardée.
4. Fusionner une potion sur une arme : elle est nommée dans l'historique et une seule arme de la pile change.

Résultats déjà obtenus et points non testés : `TESTS.md`.

Piège : la stat Dommages vaut 112 dans certains modèles d'objets et 121 sur l'objet et la rune (`AbrakFm.norme`).
