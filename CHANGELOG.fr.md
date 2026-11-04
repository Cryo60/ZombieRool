# ZombieRool 26.7.1
Minecraft 1.20.1 · Forge · Java 17

Cette version réunit les évolutions développées pendant les **Bêtas 1 à 6 de 26.7**, ainsi que les derniers ajouts de 26.7.1. Ces notes présentent la mise à jour depuis **1.6.6-hotfix1**, regroupée selon ce qui change pour les joueurs et les créateurs de maps.

[English](CHANGELOG.md) · [Guides de configuration en anglais](docs/guides/INDEX.md) · [Archive détaillée des bêtas](docs/releases/archive/26.7-betas/INDEX.md)

## Combat et armes

- Correction des Mustang & Sally du pack EliteX après Pack-a-Punch : mode de tir compatible et consommation des munitions rétablis. Les exemplaires déjà présents sont réparés.

- Refonte du combat de mêlée : animations à la première et à la troisième personne, combos de trois attaques légères et attaques lourdes chargées. Les coups respectent les murs, peuvent toucher plusieurs ennemis et consomment la durabilité par coup réussi plutôt que par ennemi. Le placement des mains prend aussi en charge le jeu en gaucher.
- Augmentation des dégâts et de la durabilité de l'Old Sword et de l'Energy Sword. Les packs d'armes propres aux maps peuvent fournir leurs armes de mêlée, arcs, arbalètes, armes à poudre et baguettes.
- Réserves de munitions finies doublées pour les armes natives et les armes TaCZ gérées par ZombieRool, sans changer la taille des chargeurs.
- Recul, projectiles et impacts du Ray Gun et du Mark II revus. Le Mark II conserve sa rafale de trois tirs ; les variantes TaCZ compatibles permettent des tirs pénétrants sans impacts explosifs ou incendiaires.
- Les Wunderwaffe TaCZ compatibles propagent une chaîne électrique et un étourdissement d'une seconde à la place des impacts explosifs. Les effets restent visibles avec peu de particules, les munitions sont consommées correctement et les ennemis reprennent leur poursuite après l'étourdissement.
- Nuke élimine les ennemis comptabilisés dans la vague en préservant les boss, les résidents de la map et les rencontres cachées. Chaque joueur reçoit toujours 400 points.
- Retours visuels et audio revus, notamment les corbeaux du dernier tir du Whisper, le son positionnel du Wunderfizz et des boucles de bonus plus discrètes.

## Objets constructibles, équipement et survie

- Les établis assemblent des recettes à partir de composants ramassés. Les modèles de recettes comprennent Zombie Shield, Turbine, Sentry Turret et Pack-a-Punch ; le créateur choisit lesquels activer.
- Le Zombie Shield protège le dos lorsqu'il est rangé et l'avant lorsqu'il est tenu. Les turbines alimentent temporairement les appareils compatibles ; les tourelles peuvent être déployées, récupérées et endommagées par les ennemis. La récupération conserve l'usure.
- Les combinaisons environnementales utilisent un emplacement distinct de l'équipement portable. Les apparences astronaute, plongée et protection chimique accompagnent des réglages de vide, de gravité et de parcours sous-marins.
- Les Warden Locks nécessitent une clé partagée par l'équipe, obtenue sur les boss choisis par la map. Déverrouiller une porte achetable ne paie pas son prix, et la clé reste acquise après la mort d'un joueur.
- Les sites d'atterrissage permettent des roulettes de perks déclenchées par un canal de porte et des livraisons aériennes périodiques de perks ou de machines Pack-a-Punch.
- Outnumbered ajoute une phase de survie continue avant les vagues normales ou pendant la suspension d'une vague, avec intégration aux téléporteurs.

## Ennemis et rencontres propres aux maps

- Map Entity Workshop permet de créer et d'importer des profils d'ennemis appartenant au monde. Les formulaires couvrent les réglages courants ; le JSON avancé définit les modèles, textures et animations, et Lua peut ajouter des comportements personnalisés.
- Les Enemy Spawners proposent des déclenchements au début de la partie, au début des vagues ou par intervalle, des limites de population, des groupes d'apparition, une santé fixe ou liée aux vagues, une résistance au couteau et une participation facultative au quota de vague. Patrouille, rayon d'aggro et limite de poursuite sont indépendants. Les modifications de comportement s'appliquent aux ennemis déjà présents.
- Les factions hostiles peuvent combattre entre elles et contre les joueurs. Les profils peuvent choisir une apparence persistante parmi plusieurs variantes.
- Réglages de rencontres et d'ennemis étendus, notamment pour Panzer, Brutus, George Romero, Astronaut, Pentagon Thief et Abomination. Les variantes du Fléau et les apparences Crawler/Geist peuvent être choisies indépendamment du comportement.
- Les Music Volumes changent la playlist d'un joueur à l'entrée et restaurent la précédente à l'entrée suivante. Ils gèrent priorités, fondus et événements Lua ; le passage en créatif prévisualise la musique sans déclencher les rencontres de partie.
- Les API d'apparition cachée recherchent des blocs de chemin chargés, accessibles et hors de vue pour relier musique, objectifs et rencontres dans les scripts.
- Les packs d'armes propres aux mondes regroupent équilibrage, modèles, animations, textures et sons. Les stations de gambison, cotte de mailles et armure de plaques vendent et réparent des protections configurées par la map. Les ressources des packs sont synchronisées aux clients puis retirées en quittant le monde.

## Ambiance et décors

- Une ambiance peut conserver ses sons et effets sans skybox personnalisée. La combinaison utilise le son de respiration de Moon.
- Téléporteurs : liaison infinie avec `-1`, sons de début et de confirmation de liaison, brouillard par voyageur indépendant du preset d’ambiance et compte à rebours de retour masquable.
- L’ornement réglable en taille et en rotation possède des parois solides avec une entrée creuse et des pieds au sol. Sa porte se ferme sans courant et s’abaisse par étapes avec les liaisons du mode Der Riese, y compris les sources non chargées. Elle laisse sortir les occupants sans ouvrir l’accès depuis l’extérieur.

- Édition d'ambiance étendue : import de ciels et de sons Ogg, presets personnalisés, réglages de couleurs, particules et sons positionnels avec portée, fondus et intervalles aléatoires.
- Le brouillard propose opacité, distance sphérique ou cylindrique, limite de hauteur, transitions progressives et pulsations. Les ciels et objets célestes personnalisés peuvent coexister avec le brouillard ou s'afficher sur le ciel Minecraft.
- Les objets célestes comprennent des lunes personnalisables, le Soleil et Destroyed Earth. Une scène alternative du menu principal utilise Destroyed Earth avec une autre musique.
- Décors enrichis : avions, dirigeables, tornades, DCA, Nécropole volante ou stationnaire et Bombarde naine, ainsi que davantage de meubles et de véhicules statiques.
- Drapeaux et étendards muraux proposent 17 motifs répartis sur 34 objets. Les modèles de meubles et de véhicules peuvent aussi habiller les groupes d'obstacles achetables.
- Les playlists parcourent leurs morceaux avant de les remélanger. Les boucles d'ambiance restent indépendantes et les musiques d'easter egg prennent la priorité.

## Interface et multijoueur

- Demandes de pause et de reprise depuis le menu pause. Le multijoueur utilise un vote à la majorité ; un participant seul peut mettre en pause directement. Les notifications affichent demandes, votes et état de la partie.
- Boutons pour passer des menus ZombieRool aux menus vanilla et inversement, avec compatibilité du menu personnalisé lorsque Essential est installé.
- Le catalogue de maps s'ouvre sur Official et propose miniatures, recherche, filtres, versions, dépendances et avis. Get a link affiche une adresse sélectionnable avec une action de copie.
- Les avis en jeu utilisent un compte Minecraft vérifié, avec un avis modifiable par compte et par map. La publication des maps passe par Discord sur le site communautaire ; l'envoi d'avis nécessite un service communautaire compatible.
- Recherche dans Map Config et catégories créatives réorganisées. Tab affiche la progression des défis de carrière ; les armes à chaleur ou à durabilité disposent de barres adaptées. Le panneau de santé peut être activé dans les réglages client, avec maintien des effets de blessure.
- Textes de l'interface actualisés dans les six langues prises en charge.

## Création de maps et fichiers du monde

- Map Config exporte tous ses réglages éditables dans `zombierool/config/settings.json`, avec les définitions d’ambiance. Les anciens fichiers partiels sont importés et sauvegardés ; les changements faits depuis le menu réécrivent le JSON.
- `OnTeleporterUsed` se déclenche aussi après l’arrivée dans une salle secrète et au retour. Les scripts peuvent jouer l’électricité à l’écran seule, ou la synchroniser à un son avec fondu, sans tunnel ni verrouillage des commandes.

- Éditeur Lua intégré, règles guidées, aide API consultable par recherche et console en direct. Les API couvrent les entités de map, armures, musiques, apparitions cachées et états de partie.
- Lua fonctionne dans un environnement restreint, sans accès direct à Java, au système d'exploitation ou à des fichiers arbitraires. Les timers liés aux joueurs conservent leurs règles d'éligibilité, y compris lorsqu'ils en créent d'autres ; les apparitions respectent les états de partie et de pause.
- Les contenus du monde utilisent l'arborescence canonique `zombierool/` pour configuration, gameplay, ressources, scripts et documentation. La migration vérifie les sauvegardes avant de déplacer les anciens fichiers. Les scripts canoniques prennent la priorité sur les fichiers homonymes de l'ancien dossier `zr_scripts/`.
- Texture Kit prend en charge les planches PNG animées avec `.png.mcmeta`, l'eau courante personnalisée, les textures d'objets et l'opacité réglable, avec synchronisation multijoueur.
- Les obstacles achetables acceptent plusieurs canaux de déverrouillage pour un achat. Les tonneaux explosifs propres aux maps prennent en charge seuils de coups, embrasement, explosions respectant les abris et restauration au redémarrage de la partie.
- Parmi les autres outils de création : un bloc lumineux invisible et sans collision, réglable de 0 à 15 depuis son menu en créatif, dont le réglage est enregistré avec le monde.
- Les supports de composants de map et les anciennes pièces de compagnon n'apparaissent plus comme des objets créatifs globaux. Les recettes propres aux maps et les objets déjà sauvegardés conservent leurs identifiants et leurs données de modèle.

## Performances et fiabilité

- Le lancement remet les participants en mode aventure et retire godmode, noclip et vol de construction. `noclip off` retire aussi un droit de vol résiduel.
- La transparence des défenses exige de rester à proximité en regardant dans leur direction pendant deux secondes. Détourner le regard rétablit l’opacité et remet le délai à zéro.
- Le rendu de l’ornement reste visible de près. Ses collisions suivent la rotation et la taille ; retirer le téléporteur ne laisse aucun bloc de collision derrière lui. Correction de la réécriture du JSON au chargement sous Windows.

- Navigation des hordes et apparitions des spawners réparties entre les ennemis. Patrouilles et recherches d'apparitions cachées disposent de budgets de calcul, pour réduire les interruptions dans les grandes rencontres.
- Réduction des calculs d'animation répétés et des allocations mémoire des ennemis cubiques. Les modèles personnalisés compatibles, données d'animation et profils décodés sont partagés entre instances.
- Données réseau des profils réduites pour les groupes d'ennemis personnalisés. Les cadavres conservent leur pose au retour d'un joueur au lieu de rejouer leur mort.
- Le brouillard opaque simple utilise le rendu natif lorsqu'une composition supplémentaire n'est pas nécessaire ; le brouillard transparent évite sa passe plein écran. Les bonbons et effets électriques superposés demandent aussi moins de travail de rendu.
- Reprise de poursuite améliorée après impacts et étourdissements, ainsi que les déplacements à courte portée, dans les escaliers et en patrouille. Les crawlers ordinaires peuvent endommager les Defense Walls ; les tractions de l'Abomination libèrent le joueur si le terrain empêche leur achèvement.
- Nettoyage des cadavres, du sang et des débris échelonné avec disparition progressive sous charge. Les morceaux bloqués se stabilisent au lieu de tourner indéfiniment.
- Import des profils personnalisés, initialisation Lua et diagnostic des erreurs de timers améliorés. Autres corrections : affichage des objectifs après reconnexion, grandes miniatures du catalogue, effets de blessure, santé des boss personnalisés, stations d'armure de map et scintillement des camouflages EliteX.

Ces optimisations réduisent des coûts identifiés ; elles ne garantissent pas la disparition de tous les blocages côté client.

## Mise à jour

Sauvegardez les mondes. Fermez complètement Minecraft et remplacez l'ancien JAR principal par `zombierool-26.7.1.jar`, en gardant un seul JAR principal ZombieRool dans `mods`. Conservez Player Animator côté client ainsi que les addons et packs d'armes nécessaires à la map ; TaCZ reste facultatif.

L'hôte/serveur et tous les clients doivent utiliser le même build. Rejoindre un monde ne met pas à jour le mod déjà chargé. Vérifiez la migration des fichiers, les scripts et les dépendances sur une copie avant de reprendre une sauvegarde importante.

L'[archive des bêtas](docs/releases/archive/26.7-betas/INDEX.md) conserve le détail des tests et correctifs intermédiaires, qui ne sont pas présentés ici comme des nouveautés distinctes.
