# Rapport de test (23 décembre 2026)

Version testée : les correctifs de ce dépôt, appliqués sur StarLoco-Game `b3db1ef` et retro-client `02791d81`.
Serveur de test séparé, avec une copie d'une base de données personnalisée : les objets de niveau 193 à 196 ci-dessous ne sont pas dans une base StarLoco d'origine.

Deux méthodes :

- **Vraie fenêtre** : le client 1.50 compilé, utilisé à la souris.
- **Robot** : un programme connecté au vrai serveur, qui envoie les mêmes paquets que le client.

## Résultats

| Essai | Méthode | Résultat |
|---|---|---|
| Ouverture, tableau, runes en un clic, historique, chances | Vraie fenêtre | OK |
| Potion : posée, fusionnée, nommée dans l'historique | Vraie fenêtre | OK |
| « Runes en banque » : affichage | Vraie fenêtre | OK (banque vide) |
| « Runes en banque » : transfert et coût | Robot | OK |
| Les 16 ateliers de forgemagie, chacun sur sa table | Robot | 16 / 16 |
| Potions : 4 éléments × 3 niveaux, dégâts, consommation | Robot | OK |
| Pile de 3 armes : une seule transformée | Robot | OK |
| Élément gardé après 15 runes et une reconnexion | Robot | OK |
| Second exo parmi PA, PM et PO | Robot | refusé, rune gardée |
| Second exo : rune PM sur une épée qui a l'exo PA | Vraie fenêtre | refusé, rune gardée |

![Runes et historique](captures/runes.jpg)
![Potion de forgemagie](captures/potion.jpg)
![Runes en banque](captures/banque.jpg)
![Second exo refusé, les 40 runes restent](captures/refus.jpg)

## Panoplies d'Ilyzaelle et de Qu'Tan (niveaux 193 à 196)

But : +1 PA sur chaque pièce. L'amulette de Qu'Tan a déjà 1 PA d'origine : elle ne peut pas monter à 2, elle reçoit donc 1 PM.
Taux affiché à chaque essai : 1 % de réussite, 0 % neutre, 99 % d'échec.

| Pièce | Résultat | Runes utilisées |
|---|---|---|
| L'Arc Adie | +1 PA | 1, puis 36 sur un second arc |
| Cape Ilyza'aile | +1 PA | 16 |
| Ilyzanneau | +1 PA | 90 |
| Ceinture à plumes | +1 PA | 244, puis 133 sur une seconde |
| Qu'Tanneau | +1 PA | 278 |
| Bottes Qu'Tanées | +1 PA | 166, puis 8 sur une seconde paire |
| Couvre-chef corné de Qu'Tan | +1 PA | 246 |
| Amulette de Qu'Tan | 1 PA + 1 PM | 239 runes PM pour un premier PM, perdu en remettant le PA, puis 33 autres |

Ces tirages ont été faits par le robot. Dans la vraie fenêtre, 65 essais de PM à la souris sur l'amulette ont tous échoué, ce qui est normal à 1 %.
Les pièces ont ensuite été contrôlées dans le client, sauf l'arc, vérifié par le robot seulement.

![Les six pièces à +1 PA dans l'inventaire](captures/exos-pa.jpg)
![Amulette à 1 PA et 1 PM : une rune PA puis une rune PM de plus sont refusées](captures/qutan-1pa-1pm.jpg)
![Les pertes pendant les essais](captures/qutan-pertes.jpg)

### Bon à savoir

- Les pertes sont celles de StarLoco : après quelques échecs d'exo, l'objet tombe à 0 partout.
- Remonter les stats après un exo peut le faire sauter. Pendant le test, l'amulette a perdu son PM, puis son PA, en deux runes Vitalité.

![PM et PA perdus en remontant la vitalité](captures/qutan-remontee.jpg)

## Défauts trouvés et corrigés

1. Une potion transformait toute une pile d'armes au lieu d'une seule.
2. Une potion réussie s'affichait « rien » dans l'historique, et le tchat disait à tort que la fusion avait raté.
3. Les potions n'étaient visibles que dans l'onglet Ressources : elles sont aussi avec les runes.
4. Sur certains objets, la ligne Dommages affichait 0 et sa rune était traitée comme un exo.

## Non testé

- La forgemagie coopérative (l'atelier d'un autre joueur).
- Le transfert « Runes en banque » à la souris.
- Une base de données StarLoco d'origine, sans modification.
- Le tableau des 16 ateliers dans la vraie fenêtre : seuls l'épée et l'amulette ont été ouverts.

## Limites connues, venant de StarLoco

- Les objets qui ont un malus sont refusés, pour les runes comme pour les potions.
- Pour voir l'atelier actif, il faut porter l'outil du métier.
- Charger un personnage peut écrire des erreurs `JobStat.addXp` dans les journaux. Elles viennent de `Player`, pas de la forgemagie.
