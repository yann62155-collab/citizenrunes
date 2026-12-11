# CitizenRunes

Mod de runes et de forge magique pour le serveur Minecraft **Citizen**.

## Cible technique

- Minecraft 1.21.1
- NeoForge 21.1.215
- Java 21
- Mod ID : `citizenrunes`

## Fonctionnalités présentes

- Établi runique enregistrable et fabricable.
- Trois runes : Flamme, Givre et Foudre.
- Livres consommables pour apprendre chaque rune ; les connaissances sont sauvegardées par joueur.
- Vérification du métier Forgeron via l'intégration CitizenMetiers (avec mode autonome si ce mod est absent).
- Éclats runiques applicables en tenant l'éclat en main principale et l'équipement en main secondaire.
- Données runiques persistantes sur chaque objet.
- Effets en combat : dégâts supplémentaires et brûlure pour Flamme, ralentissement pour Givre, dégâts supplémentaires et révélation (glowing) pour Foudre.
- Plusieurs runes différentes peuvent cohabiter sur un même équipement.
- Équipement runique signalé par l'effet visuel d'enchantement vanilla.

## À développer

- Interface complète de l'établi runique avec emplacements, aperçu et validation côté serveur.
- Rendu visuel distinctif des runes sur les objets.
- Progression de forge et équilibrage des effets.

## Build

Le workflow GitHub Actions compile le mod avec Java 21 et publie l'archive JAR en artefact.
