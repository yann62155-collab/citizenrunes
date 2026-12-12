# CitizenRunes

Mod de runes et de forge magique pour le serveur **Citizen**.

## Cible technique
- Minecraft 1.21.1
- NeoForge 21.1.215
- Java 21
- Mod ID : `citizenrunes`

## Fonctionnalités présentes
- Établi runique enregistrable, fabricable et ouvrant une interface dédiée.
- Interface de forge avec emplacements d'équipement et d'éclat, bouton de gravure et retour des objets non consommés à la fermeture.
- Gravure validée côté serveur : métier Forgeron, connaissance de la rune, type d'équipement et présence de l'éclat vérifiés.
- Trois runes : Flamme, Givre et Foudre.
- Livres consommables pour apprendre chaque rune ; connaissances sauvegardées par joueur.
- Vérification du métier Forgeron via l'intégration CitizenMetiers (mode autonome si absent).
- Éclats runiques applicables avec l'éclat en main principale et l'équipement en main secondaire.
- Données runiques persistantes sur chaque objet.
- Armes : Flamme ajoute des dégâts et brûle, Givre ralentit, Foudre ajoute des dégâts et révèle la cible.
- Armures : les runes gravées ripostent contre l'attaquant (brûlure, ralentissement ou révélation).
- Plusieurs runes différentes peuvent cohabiter sur un même équipement.
- Équipement runique signalé par l'effet visuel d'enchantement vanilla.
- Infobulle listant précisément les runes gravées sur chaque objet.

## À développer
- Aperçu visuel dynamique de l'équipement dans l'interface et aperçu détaillé de la rune sélectionnée.
- Rendu visuel distinctif des runes sur les objets.
- Progression de forge et équilibrage des effets.

Le workflow GitHub Actions compile le mod avec Java 21 et publie le JAR en artefact.## Runes

| Rune | Se grave sur | Effet |
|---|---|---|
| Flamme | arme, armure | brûle la cible (+1 dégât) ; l'armure brûle l'attaquant |
| Givre | arme, armure | ralentit la cible ; l'armure ralentit l'attaquant |
| Foudre | arme, armure | +2 dégâts et révèle la cible ; l'armure révèle l'attaquant |
| Vie | armure | +2 cœurs de vie maximum par pièce gravée |
| Infernale | arme | dégâts ×4 |
| Voleur | outil (pioche, pelle, houe, hache) | butin ×4 sur les minerais et les cultures |
| Nuit | arme | 25 % de chance de frappe magique : +2 cœurs de dégâts et aveuglement 2 s |
| Divine | arme | soigne le porteur de 1 % des PV max de la cible à chaque coup |

Seuls les forgerons (Citizen Economy + Citizen Métiers) apprennent, fabriquent et gravent les runes.
Les réglages sont des constantes en tête de `RuneGameplayEvents`.

Le workflow GitHub Actions compile le mod, lance les GameTests et publie le JAR en artefact.
