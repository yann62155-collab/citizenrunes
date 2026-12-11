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

Le workflow GitHub Actions compile le mod avec Java 21 et publie le JAR en artefact.
