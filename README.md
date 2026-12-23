# Fenêtre de forgemagie pour Dofus Retro (StarLoco + client 1.50)

La nouvelle interface de forgemagie, seule, avec les **taux d'origine de StarLoco** et une **limite de 101 sans cumul d'exos**.

![Fenêtre de forgemagie](captures/potion.jpg)

Rapport de test et autres captures : [TESTS.md](TESTS.md).

## Ce que ça fait

- Tableau min / max / actuel de l'objet, avec les runes simple / Pa / Ra en un clic.
- Historique des fusions, écarts et chances de la dernière fusion.
- « Runes en banque » : transfert de la banque vers le sac, au coût d'une ouverture de banque.
- Runes PA, PM et PO : à poser à la main, puis « Fusionner ».
- Potions de forgemagie : changent l'élément des dégâts neutres d'une arme. Elles sont dans l'onglet des runes. Un échec ne coûte que la potion.
- Commandes : `.runes` (sortir les runes de la banque, `.runes ranger` pour l'inverse), `.jets`, `.rune <stat> [pa|ra]`.

## Règles

| Règle | Valeur |
|---|---|
| Exo PA, PM, PO | 1 % de réussite, 99 % d'échec (StarLoco d'origine) |
| Autres runes | formules de StarLoco d'origine |
| Pertes et reliquat | StarLoco d'origine |
| Limite par ligne | au-dessus du maximum d'origine, la ligne entière ne dépasse pas 101 de poids |
| Limite par objet | exos + overs : 101 de poids au total |
| Rune qui dépasse | refusée, **pas consommée** |

Poids : PA 100, PM 90, PO 51. On ne peut donc pas avoir deux exos parmi PA, PM et PO sur un objet.
Un objet qui a déjà 1 PA d'origine ne peut pas passer à 2 PA, mais il peut recevoir 1 PM ou 1 PO.
De petits exos ou overs restent possibles ensemble tant que le total ne dépasse pas 101.
Monter une ligne jusqu'à son maximum d'origine est toujours permis.
Pour cette limite, une résistance compte 4 (en %) ou 5 (fixe) par point.

StarLoco avait déjà une limite de 101, mais il consommait la rune avec 0 % de chance. Ici, elle est refusée avant.

## Installation

**Avec Claude Code** : ouvrez-le dans le dossier de votre serveur et envoyez ce message.

> Récupère https://github.com/rozyzzbra/dofus-retro-forgemagie, lis son CLAUDE.md et installe la forgemagie sur mon serveur et mon client. Fais une sauvegarde avant.

**À la main** :

| Partie | Base | Correctif |
|---|---|---|
| Serveur | [StarLoco-Game](https://github.com/StarLoco/StarLoco-Game) commit `b3db1ef` | `serveur/forgemagie.patch` |
| Client | [retro-client](https://github.com/emkagari/retro-client) commit `02791d81` (1.50.0) | `client/forgemagie.patch` |

Sauvegardez d'abord vos sources, `game.jar` et la base. Puis, dans chaque projet :

```bash
git apply --check chemin/vers/forgemagie.patch
git apply chemin/vers/forgemagie.patch
```

Serveur : recompiler et redémarrer. Client : `node tools/build.mjs`, puis `node tools/package.mjs`.
**Installez les deux** : la fenêtre a besoin des paquets `EZ` du serveur.

Les fichiers complets sont aussi dans `serveur/` et `client/`. Ne les copiez par-dessus les vôtres que si vous partez exactement de ces bases.

## Vérifié

- Le serveur complet et le client compilent avec ces correctifs.
- Plus de 2 300 000 fusions par 30 robots sur le vrai serveur : jamais plus de 101, jamais deux exos PA / PM / PO.
- Exo PA, PM et PO mesurés à 1 % (environ 100 000 essais chacun).
- Les 5 465 modèles de pièces de la base de test essayés un par un, plus des essais de triche.
- Essayé en jeu, dans la vraie fenêtre et avec des robots : voir [TESTS.md](TESTS.md).
