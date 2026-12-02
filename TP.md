# TP Moment Jeux


## Sommaire


- [Jour 1 : premiers tests Selenium](#jour-1--premiers-tests-selenium)
  - [Partie 1 : Premiers pas](#partie-1--premiers-pas)
  - [Partie 2 : Localiser les éléments](#partie-2--localiser-les-éléments)
  - [Partie 3 : Interagir avec la page](#partie-3--interagir-avec-la-page)
  - [Partie 4 : Les attentes](#partie-4--les-attentes)
  - [Partie 5 : Erreurs et debug](#partie-5--erreurs-et-debug)
  - [Partie 6 : Pour aller plus loin](#partie-6--pour-aller-plus-loin)
- [Jour 2 : Page Object Model](#jour-2--page-object-model)
  - [Partie 1 : Mise en place du POM](#partie-1--mise-en-place-du-pom)
  - [Partie 2 : Connexion et inscription](#partie-2--connexion-et-inscription)
  - [Partie 3 : Les composants communs](#partie-3--les-composants-communs)
  - [Partie 4 : Les jeux](#partie-4--les-jeux)
  - [Partie 5 : Modération et profil](#partie-5--modération-et-profil)
  - [Partie 6 : Faire le ménage](#partie-6--faire-le-ménage)
  - [Partie 7 : Nouveaux tests](#partie-7--nouveaux-tests)


## Jour 1 : premiers tests Selenium


### Contexte


Vous allez écrire vos premiers tests Selenium sur l'application Moment Jeux. Toute la journée, vous écrivez les tests directement dans les classes de test : l'objectif est de prendre en main WebDriver, les locators, les interactions et les attentes.

Avant de commencer :
- lancez l'application en suivant le `README.md`
- connectez-vous une première fois à la main avec `admin` / `123`, puis avec `jacklynhyde` / `123`, et faites le tour des pages
- gardez les DevTools (F12) ouverts : vous en aurez besoin pour trouver vos sélecteurs

À créer dans `src/test/` :
- Dossier `fr.kevin.moment_jeux.selenium`
- C'est ici que vous écrirez votre code Selenium

Certains tests ajoutent des données (comptes, commentaires). Si la base devient incohérente, `make db` la remet dans son état d'origine.

Lancez vos tests depuis IntelliJ ou avec `mvn test`


###  Partie 1 : Premiers pas


#### Exercice 1.1 : Créer `BaseTest.java`


- **Consigne** : Créer une classe abstraite `BaseTest`
- **Rôle** : Classe parente de toutes les classes de test, elle gère l'ouverture et la fermeture du navigateur

| Méthode      | Annotation    | Rôle                                                       |
|--------------|---------------|------------------------------------------------------------|
| `setUp()`    | `@BeforeEach` | Ouvre un Chrome neuf, maximise la fenêtre et configure une attente implicite de 5 secondes |
| `tearDown()` | `@AfterEach`  | Ferme le navigateur (attention au cas où le driver est null) |

- Attributs de la classe :
  - `protected static final String BASE_URL` : `http://localhost:8081`
  - `protected WebDriver driver`

L'attente implicite s'applique à chaque `findElement()` : si l'élément n'est pas encore dans la page, Selenium réessaie jusqu'à 5 secondes avant de lever une `NoSuchElementException`.


#### Exercice 1.2 : Premier test


- **Consigne** : Créer une classe `LoginTest` qui hérite de `BaseTest`, et un test `testLoginPageIsDisplayed()`

Ce que doit faire le test :
- Ouvrir la page `/login`
- Vérifier que le titre de la page est "Se connecter"


#### Exercice 1.3 : Page protégée


- **Consigne** : Créer un test `testGamesPageRedirectsToLogin()` dans `LoginTest`

Ce que doit faire le test :
- Ouvrir la page `/jeu` sans être connecté
- Vérifier que l'URL courante se termine par `/login`


#### Exercice 1.4 : Naviguer dans l'historique


- **Consigne** : Créer un test `testNavigateBackToLogin()` dans `LoginTest`

Ce que doit faire le test :
- Ouvrir `/login`, puis `/inscription`
- Revenir en arrière et vérifier qu'on est de nouveau sur `/login`
- Avancer et vérifier qu'on est sur `/inscription`


###  Partie 2 : Localiser les éléments


Vous pouvez tester vos selecteurs dans la console des DevTools (`$$()` pour le CSS, `$x()` pour le XPath) et vérifiez qu'il ne trouve qu'un seul élément, et qu'il soit le bon.


#### Exercice 2.1 : Les éléments de la page de connexion


- **Consigne** : Créer un test `testLoginFormElements()` dans `LoginTest`

Ce que doit faire le test :
- Ouvrir `/login`
- Vérifier que le champ pseudo est affiché, et que son placeholder est "Pseudo ou email"
- Vérifier que le champ mot de passe est de type `password`
- Vérifier que le `h1` contient "Se connecter"
- Vérifier la présence du lien "S'inscrire"


#### Exercice 2.2 : Un sélecteur par élément


- **Consigne** : Sans écrire de test, trouvez un sélecteur CSS **et** un sélecteur XPath pour chacun des éléments suivants, conservez ces sélecteurs dans un fichier à part.

Connecté avec `admin` :
- le lien du pseudo de l'utilisateur connecté, en haut à droite
- le bouton de déconnexion
- la barre de recherche
- le lien "Les jeux" du fil d'Ariane, sur la page d'accueil
- le lien "Télécharger export Excel"

Sur la page `/jeu` :
- toutes les cartes de jeu
- le nom du premier jeu affiché
- l'icône "+" pour ajouter un jeu
- le texte "page 1 sur 4"

Sur la fiche d'un jeu :
- l'éditeur du jeu
- le titre "Commentaires"
- la liste des plateformes


###  Partie 3 : Interagir avec la page


#### Exercice 3.1 : Passer à l'attente explicite


L'attente implicite ne sait attendre qu'une chose : qu'un élément existe dans la page. Elle ne sait pas attendre qu'il soit visible, cliquable, qu'un texte change ou que l'URL soit la bonne, et c'est précisément ce dont vous allez avoir besoin en interagissant avec la page.

Il ne faut pas mélanger les deux types d'attentes : leurs délais se cumulent de façon imprévisible.

- **Consigne** : Supprimer l'attente implicite de `setUp()`
- **Consigne** : Ajouter un attribut `protected WebDriverWait wait` dans `BaseTest`, initialisé dans `setUp()` avec un délai de 10 secondes

À partir de maintenant : pas d'attente implicite. Dès qu'un test dépend d'un changement de la page (chargement, redirection, apparition d'un message), il passe par `wait`.


#### Exercice 3.2 : Se connecter


- **Consigne** : Créer un test `testLoginAsGamer()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` / `123`
- Vérifier qu'on arrive sur la page d'accueil (titre "Avis")
- Vérifier que le pseudo affiché en haut à droite est "jacklynhyde"


#### Exercice 3.3 : Se connecter avec son email


- **Consigne** : Créer un test `testLoginWithEmail()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin@gmail.com` / `123`, en validant cette fois avec `Keys.ENTER`
- Vérifier que le pseudo affiché est "admin"


#### Exercice 3.4 : Mauvais identifiants


- **Consigne** : Créer un test `testLoginWithWrongPassword()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin` et un mauvais mot de passe
- Vérifier que l'URL contient `error`
- Vérifier que le message "Identifiants sont incorrects !" s'affiche


#### Exercice 3.5 : Factoriser la connexion


Vous avez écrit trois fois le même code de connexion.

- **Consigne** : Ajouter une méthode `protected void login(String username, String password)` dans `BaseTest`, puis l'utiliser dans les tests précédents


#### Exercice 3.6 : Se déconnecter


- **Consigne** : Créer un test `testLogout()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin`
- Cliquer sur le bouton de déconnexion
- Vérifier qu'on revient sur `/login`
- Ouvrir `/jeu` et vérifier qu'on est redirigé vers `/login`


#### Exercice 3.7 : Créer un compte


- **Consigne** : Créer une classe `RegisterTest` et un test `testRegisterNewGamer()`

Ce que doit faire le test :
- Ouvrir `/inscription`
- Remplir le formulaire avec un pseudo, un email, une date de naissance et un mot de passe (penser à l'unicité du pseudo et de l'email !)
- Vérifier qu'on est redirigé vers `/login` avec le message "Votre compte a été créé avec succès !"
- Se connecter avec le nouveau compte et vérifier le pseudo affiché


#### Exercice 3.8 : Formulaire d'inscription vide


- **Consigne** : Créer un test `testRegisterWithEmptyForm()` dans `RegisterTest`

Ce que doit faire le test :
- Envoyer le formulaire d'inscription sans rien remplir
- Vérifier qu'on reste sur `/inscription`
- Vérifier que 4 messages d'erreur sont affichés
- Vérifier que l'un d'eux est "Le pseudo est obligatoire"


#### Exercice 3.9 : Pseudo invalide


- **Consigne** : Créer un test `testRegisterWithInvalidNickname()` dans `RegisterTest`

Ce que doit faire le test :
- Remplir le formulaire correctement, sauf le pseudo : "é"
- Vérifier que le message d'erreur du pseudo commence par "Le pseudo doit contenir entre 3 et 30 caractères"


#### Exercice 3.10 : Les listes déroulantes


- **Consigne** : Créer une classe `NewGameTest` et un test `testSelectGameFields()`

Ce que doit faire le test :
- Se connecter avec `admin` et ouvrir `/jeu/nouveau`
- Choisir le genre "RPG" par son texte, la classification "PEGI 16" et l'éditeur "Nintendo"
- Vérifier, pour chacune des listes, que l'option sélectionnée est la bonne


#### Exercice 3.11 : La sélection multiple


- **Consigne** : Créer un test `testSelectPlatforms()` dans `NewGameTest`

Ce que doit faire le test :
- Sur `/jeu/nouveau`, sélectionner les plateformes "PC", "PS5" et "Switch"
- Vérifier que 3 plateformes sont sélectionnées
- Désélectionner "PS5" et vérifier qu'il en reste 2
- Vérifier que le champ texte au-dessus de la liste affiche les plateformes choisies


#### Exercice 3.12 : Formulaire de jeu incomplet


- **Consigne** : Créer un test `testCreateGameWithoutPlatform()` dans `NewGameTest`

Ce que doit faire le test :
- Remplir le nom, la date de sortie et la description, sans choisir de plateforme
- Valider le formulaire
- Vérifier que le message "Choisissez au moins une plateforme" s'affiche


#### Exercice 3.13 : Une pop-up JavaScript


- **Consigne** : Créer une classe `ModerationTest` et un test `testCancelReviewDeletion()`

Ce que doit faire le test :
- Se connecter avec `admin`
- Afficher uniquement les commentaires "À modérer" grâce à la liste déroulante de la page d'accueil
- Retenir le nombre de commentaires affichés
- Cliquer sur le bouton "Refuser" du premier commentaire
- Vérifier le texte de la pop-up : "Supprimer définitivement ce commentaire ?"
- Cliquer sur "Annuler", puis vérifier que le nombre de commentaires n'a pas changé


#### Exercice 3.14 : Défiler jusqu'au footer


- **Consigne** : Créer une classe `FooterTest` et un test `testScrollToFooter()`

Ce que doit faire le test :
- Se connecter, faire défiler la page jusqu'au titre "Les genres les plus représentés" avec `Actions`
- Vérifier que les trois listes du footer contiennent chacune au moins un lien


###  Partie 4 : Les attentes


Les pages suivantes changent sans être rechargées : résultats de recherche chargés en arrière-plan, formulaires qui s'ouvrent, messages qui disparaissent. Choisissez à chaque fois la bonne condition d'attente avec `ExpectedConditions`.


#### Exercice 4.1 : La recherche


La barre de recherche interroge le serveur à partir de 2 caractères, 300 ms après la dernière frappe. Elle affiche au maximum 5 jeux, dont le nom **ou** le genre contient le texte saisi.

- **Consigne** : Créer une classe `SearchTest` et un test `testSearchCraft()`

Ce que doit faire le test :
- Se connecter et taper "craft" dans la barre de recherche
- Attendre que les résultats s'affichent et vérifier qu'il y en a 4
- Vérifier que le premier résultat est "Minecraft"


#### Exercice 4.2 : Aucun résultat


- **Consigne** : Créer un test `testSearchWithoutResult()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "zzz"
- Vérifier que le message "Aucun jeu trouvé" s'affiche


#### Exercice 4.3 : Recherche par genre


- **Consigne** : Créer un test `testSearchByGenre()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "fps" et vérifier que les 4 résultats affichent bien le genre "FPS"
- Rechercher "rpg" et vérifier que 5 résultats seulement sont affichés


#### Exercice 4.4 : Moins de 2 caractères


- **Consigne** : Créer un test `testSearchTooShort()` dans `SearchTest`

Ce que doit faire le test :
- Taper "w" dans la barre de recherche
- Vérifier qu'aucune liste de résultats n'est affichée


#### Exercice 4.5 : Fermer et cliquer


- **Consigne** : Créer un test `testSearchEscapeAndClick()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "pok", attendre les résultats, puis appuyer sur Échap
- Vérifier que la liste a disparu et que le champ est vide
- Rechercher "zelda" et cliquer sur le résultat
- Vérifier qu'on arrive sur la fiche de "Zelda : Tears of the Kingdom"


#### Exercice 4.6 : Ajouter un commentaire


- **Consigne** : Créer une classe `ReviewTest` et un test `testAddReview()`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` et ouvrir la fiche de "Portal 2"
- Cliquer sur le "+" à côté de "Commentaires" et attendre que le formulaire soit visible
- Remplir la description et la note (15.5), puis valider
- Vérifier le message "Votre commentaire a bien été enregistré, il est actuellement en attente de modération !"


#### Exercice 4.7 : Le message disparaît


Les messages de confirmation disparaissent tout seuls au bout de 8 secondes.

- **Consigne** : Créer un test `testFlashMessageDisappears()` dans `ReviewTest`

Ce que doit faire le test :
- Ajouter un commentaire comme dans l'exercice précédent
- Vérifier que le message est visible, puis attendre qu'il disparaisse


#### Exercice 4.8 : Note invalide


- **Consigne** : Créer un test `testAddReviewWithInvalidRating()` dans `ReviewTest`

Ce que doit faire le test :
- Envoyer un commentaire avec la note 25
- Vérifier que le formulaire est toujours ouvert et qu'il affiche "La note doit être au maximum de 20"


#### Exercice 4.9 : Lire un commentaire en entier


Sur les cartes de commentaire, seul un extrait est affiché. Un clic sur l'extrait affiche le texte complet.

- **Consigne** : Créer un test `testReadFullReview()` dans `ReviewTest`

Ce que doit faire le test :
- Se connecter et ouvrir la fiche d'un jeu
- Sur le premier commentaire, vérifier que le texte complet n'est pas affiché, et noter ce que renvoie son `getText()`
- Cliquer sur l'extrait, attendre que le texte complet soit visible
- Vérifier que le texte complet est plus long que l'extrait


###  Partie 5 : Erreurs et debug


#### Exercice 5.1 : Lire une erreur


- **Consigne** : Dans `SearchTest`, modifiez volontairement les tests pour provoquer chacune de ces exceptions, une par une :
  - `NoSuchElementException`
  - `TimeoutException`
  - `StaleElementReferenceException`

Pour chacune, repérez dans la trace : le type, le détail, et la première ligne de **votre** code. Notez dans le fichier de l'exercice 2.2 comment vous l'avez provoquée, puis remettez les tests en état.


#### Exercice 5.2 : Un onglet de plus


Les liens du footer s'ouvrent dans un nouvel onglet.

- **Consigne** : Créer un test `testMostReviewedGameOpensInNewTab()` dans `FooterTest`

Ce que doit faire le test :
- Se connecter et cliquer sur le premier jeu de la liste "Les jeux les plus commentés"
- Basculer sur le nouvel onglet et vérifier que l'URL contient `/jeu/`
- Vérifier que le titre de l'onglet est le nom du jeu cliqué
- Fermer l'onglet et revenir sur l'onglet d'origine


#### Exercice 5.3 : Filtrer par genre depuis le footer


- **Consigne** : Créer un test `testTopGenreLink()` dans `FooterTest`

Ce que doit faire le test :
- Se connecter et cliquer sur le premier genre de la liste "Les genres les plus représentés"
- Basculer sur le nouvel onglet et vérifier que le titre `h1` contient le nom du genre
- Vérifier que toutes les cartes affichées sont de ce genre


#### Exercice 5.4 : Debug pas à pas


- **Consigne** : Placez un point d'arrêt dans `testAddReview()`, lancez le test en mode Debug et profitez-en pour inspecter la page dans le navigateur piloté par Selenium


###  Partie 6 : Pour aller plus loin


#### Exercice 6.1 : Liste des jeux


- **Consigne** : Créer une classe `GameListTest` et un test `testGamesFirstPage()`

Ce que doit faire le test :
- Ouvrir `/jeu`
- Vérifier que 6 jeux sont affichés et que le texte de pagination est "page 1 sur 4"
- Vérifier que le premier jeu est le plus récent : "Counter Strike 2"


#### Exercice 6.2 : Pagination


- **Consigne** : Créer un test `testGamesPagination()` dans `GameListTest`

Ce que doit faire le test :
- Cliquer sur la page suivante et vérifier "page 2 sur 4"
- Aller sur la dernière page, vérifier "page 4 sur 4" et qu'il ne reste que 3 jeux
- Vérifier que les liens "suivant" et "dernière page" n'existent plus


#### Exercice 6.3 : Tri


- **Consigne** : Créer un test `testSortGamesByName()` dans `GameListTest`

Ce que doit faire le test :
- Trier les jeux par nom, ordre croissant
- Vérifier que le premier jeu est "Anno 1800"
- Vérifier que les 6 noms affichés sont bien dans l'ordre alphabétique
- Cliquer sur l'icône de réinitialisation des filtres et vérifier qu'on retrouve "Counter Strike 2" en premier


#### Exercice 6.4 : Fiche d'un jeu


- **Consigne** : Créer une classe `GameTest` et un test `testGameDetails()`

Ce que doit faire le test :
- Ouvrir la fiche de "The witcher III" depuis la liste des jeux (pas avec `driver.get()`)
- Vérifier l'éditeur ("CD Projekt Red"), le genre ("RPG") et la date de sortie ("18/01/2017")
- Vérifier qu'au moins une plateforme est listée


#### Exercice 6.5 : Profil d'un joueur


- **Consigne** : Créer un test `testGamerProfile()` dans `GameTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` et cliquer sur son pseudo en haut à droite
- Vérifier que le `h1` est "jacklynhyde" et que l'âge est affiché
- Vérifier que tous les commentaires affichés sont rédigés par "jacklynhyde"


#### Exercice 6.6 : Accepter un commentaire


- **Consigne** : Créer un test `testAcceptReview()` dans `ModerationTest`

Ce que doit faire le test :
- Se connecter avec `admin` et afficher les commentaires "À modérer"
- Accepter le premier commentaire
- Vérifier le message "Le commentaire a bien été modéré !"


#### Exercice 6.7 : Ce que voit chaque rôle


- **Consigne** : Créer un test `testGamerCannotModerate()` dans `ModerationTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde`
- Vérifier que la liste déroulante de modération et le lien d'export Excel n'existent pas sur la page d'accueil
- Ouvrir `/jeu/nouveau` et vérifier que l'accès est refusé


## Jour 2 : Page Object Model


### Contexte


Hier, vos tests contenaient tout : les sélecteurs, les attentes, les clics et les assertions. Aujourd'hui, vous passez à l'architecture Page Object Model : vous réécrivez les tests d'hier, puis vous écrivez tous les suivants directement en POM.

Les classes Page vous sont fournies : votre travail porte uniquement sur l'écriture des tests. Prenez le temps de lire leur code avant de commencer, pour savoir quelles méthodes sont à votre disposition et ce que chacune renvoie.

| Classe              | Rôle                                                                                       |
|---------------------|--------------------------------------------------------------------------------------------|
| `BasePage`          | Classe parente de toutes les pages : driver, attentes, messages flash, pop-ups, historique |
| `AuthenticatedPage` | Classe parente des pages accessibles une fois connecté : pseudo, déconnexion, fil d'Ariane |
| `LoginPage`         | Page de connexion                                                                          |
| `RegisterPage`      | Page d'inscription                                                                         |
| `HomePage`          | Page d'accueil, liste des commentaires et modération                                       |
| `SearchBar`         | Barre de recherche de l'en-tête et sa liste de résultats                                   |
| `Footer`            | Footer et ses trois classements                                                            |
| `GameListPage`      | Liste des jeux (`/jeu`) : pagination, tri, filtres                                         |
| `GamePage`          | Fiche d'un jeu et ses commentaires                                                         |
| `NewGamePage`       | Formulaire d'ajout d'un jeu                                                                |
| `ProfilePage`       | Page profil d'un utilisateur                                                               |
| `UploadImagePage`   | Formulaire de téléversement de l'image d'un jeu                                            |

À la fin de la journée :
- les tests ne contiennent plus aucun `By`, `findElement` ou `WebDriverWait`
- les classes de test du jour 1 ont disparu, remplacées par leur version POM

Dans `fr.kevin.moment_jeux.selenium`, placez les pages fournies dans un package `pages`, et créez un package `tests`. Le code du jour 1 reste à sa place le temps de la migration.

Chaque test doit se lire comme un scénario, par exemple :

```java
String user = new LoginPage(driver)
    .open()
    .loginAs("admin", "123")
    .getLoggedUserName();
```


###  Partie 1 : Mise en place du POM


#### Exercice 1.1 : Mettre à jour `BaseTest.java`


- **Consigne** : Déplacer `BaseTest` dans le package `tests`

`BaseTest` ne doit plus contenir que l'ouverture et la fermeture du navigateur. Les méthodes `login()` et l'attribut `wait` du jour 1 n'ont plus leur place ici : la connexion devient une action de page, et les attentes passent toutes par `BasePage`.


###  Partie 2 : Connexion et inscription


Pour les tests qui vérifient une redirection vers `/login` (page protégée, déconnexion), c'est `isDisplayed()` de la `LoginPage` qui fait foi, pas l'URL lue dans le test.


#### Exercice 2.1 : La page de connexion


- **Consigne** : Créer une classe `LoginTest` dans le package `tests`, et un test `testLoginPageIsDisplayed()`

Ce que doit faire le test :
- Ouvrir la page de connexion
- Vérifier que le titre de la page est "Se connecter"


#### Exercice 2.2 : Page protégée


- **Consigne** : Créer un test `testGamesPageRedirectsToLogin()` dans `LoginTest`

Ce que doit faire le test :
- Ouvrir la liste des jeux sans être connecté
- Vérifier qu'on est redirigé vers la page de connexion


#### Exercice 2.3 : Naviguer dans l'historique


- **Consigne** : Créer un test `testNavigateBackToLogin()` dans `LoginTest`

Ce que doit faire le test :
- Ouvrir la page de connexion, puis la page d'inscription
- Revenir en arrière et vérifier qu'on est de nouveau sur la page de connexion
- Avancer et vérifier qu'on est sur la page d'inscription

`back()` et `forward()` ne renvoient rien : la page ne peut pas savoir sur quelle page on arrive. C'est au test de créer la page attendue.


#### Exercice 2.4 : Les éléments de la page de connexion


- **Consigne** : Créer un test `testLoginFormElements()` dans `LoginTest`

Ce que doit faire le test :
- Ouvrir la page de connexion
- Vérifier que le placeholder du champ pseudo est "Pseudo ou email"
- Vérifier que le champ mot de passe est de type `password`
- Vérifier que le `h1` contient "Se connecter"
- Vérifier la présence du lien "S'inscrire"


#### Exercice 2.5 : Se connecter


- **Consigne** : Créer un test `testLoginAsGamer()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` / `123`
- Vérifier qu'on arrive sur la page d'accueil (titre "Avis")
- Vérifier que le pseudo affiché en haut à droite est "jacklynhyde"


#### Exercice 2.6 : Se connecter avec son email


- **Consigne** : Créer un test `testLoginWithEmail()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin@gmail.com` / `123`, en validant avec la touche Entrée
- Vérifier que le pseudo affiché est "admin"


#### Exercice 2.7 : Mauvais identifiants


- **Consigne** : Créer un test `testLoginWithWrongPassword()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin` et un mauvais mot de passe
- Vérifier que le message "Identifiants sont incorrects !" s'affiche


#### Exercice 2.8 : Se déconnecter


- **Consigne** : Créer un test `testLogout()` dans `LoginTest`

Ce que doit faire le test :
- Se connecter avec `admin`, puis se déconnecter
- Vérifier qu'on revient sur la page de connexion
- Ouvrir la liste des jeux et vérifier qu'on est redirigé vers la page de connexion


#### Exercice 2.9 : Créer un compte


- **Consigne** : Créer une classe `RegisterTest` dans le package `tests`, et un test `testRegisterNewGamer()`

Ce que doit faire le test :
- Ouvrir la page d'inscription
- Remplir le formulaire avec un pseudo, un email, une date de naissance et un mot de passe (penser à l'unicité du pseudo et de l'email !)
- Vérifier qu'on arrive sur la page de connexion avec le message "Votre compte a été créé avec succès !"
- Se connecter avec le nouveau compte et vérifier le pseudo affiché


#### Exercice 2.10 : Formulaire d'inscription vide


- **Consigne** : Créer un test `testRegisterWithEmptyForm()` dans `RegisterTest`

Ce que doit faire le test :
- Envoyer le formulaire d'inscription sans rien remplir
- Vérifier que 4 messages d'erreur sont affichés
- Vérifier que l'un d'eux est "Le pseudo est obligatoire"


#### Exercice 2.11 : Pseudo invalide


- **Consigne** : Créer un test `testRegisterWithInvalidNickname()` dans `RegisterTest`

Ce que doit faire le test :
- Remplir le formulaire correctement, sauf le pseudo : "é"
- Vérifier que le message d'erreur du pseudo commence par "Le pseudo doit contenir entre 3 et 30 caractères"


###  Partie 3 : Les composants communs


La barre de recherche et le footer apparaissent sur toutes les pages une fois connecté. On y accède depuis n'importe quelle page connectée avec `getSearchBar()` et `getFooter()`.

La barre de recherche interroge le serveur à partir de 2 caractères, 300 ms après la dernière frappe. Elle affiche au maximum 5 jeux, dont le nom **ou** le genre contient le texte saisi.


#### Exercice 3.1 : La recherche


- **Consigne** : Créer une classe `SearchTest` dans le package `tests`, et un test `testSearchCraft()`

Ce que doit faire le test :
- Se connecter et taper "craft" dans la barre de recherche
- Vérifier qu'il y a 4 résultats
- Vérifier que le premier résultat est "Minecraft"


#### Exercice 3.2 : Aucun résultat


- **Consigne** : Créer un test `testSearchWithoutResult()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "zzz"
- Vérifier que le message "Aucun jeu trouvé" s'affiche


#### Exercice 3.3 : Recherche par genre


- **Consigne** : Créer un test `testSearchByGenre()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "fps" et vérifier que les 4 résultats affichent bien le genre "FPS"
- Rechercher "rpg" et vérifier que 5 résultats seulement sont affichés


#### Exercice 3.4 : Moins de 2 caractères


- **Consigne** : Créer un test `testSearchTooShort()` dans `SearchTest`

Ce que doit faire le test :
- Taper "w" dans la barre de recherche
- Vérifier qu'aucune liste de résultats n'est affichée


#### Exercice 3.5 : Fermer et cliquer


- **Consigne** : Créer un test `testSearchEscapeAndClick()` dans `SearchTest`

Ce que doit faire le test :
- Rechercher "pok", puis fermer la liste avec la touche Échap
- Vérifier que la liste a disparu et que le champ est vide
- Rechercher "zelda" et cliquer sur le résultat
- Vérifier qu'on arrive sur la fiche de "Zelda : Tears of the Kingdom"


#### Exercice 3.6 : Défiler jusqu'au footer


- **Consigne** : Créer une classe `FooterTest` dans le package `tests`, et un test `testScrollToFooter()`

Ce que doit faire le test :
- Se connecter et faire défiler la page jusqu'au footer
- Vérifier que les trois listes du footer contiennent chacune au moins un lien


#### Exercice 3.7 : Un onglet de plus


Les liens du footer s'ouvrent dans un nouvel onglet : la page renvoyée est déjà celle du nouvel onglet. `closeTab()` le ferme et revient sur l'onglet d'origine.

- **Consigne** : Créer un test `testMostReviewedGameOpensInNewTab()` dans `FooterTest`

Ce que doit faire le test :
- Se connecter et cliquer sur le premier jeu de la liste "Les jeux les plus commentés"
- Sur le nouvel onglet, vérifier que l'URL contient `/jeu/`
- Vérifier que le titre de l'onglet est le nom du jeu cliqué
- Fermer l'onglet et vérifier qu'on est revenu sur l'onglet d'origine


#### Exercice 3.8 : Filtrer par genre depuis le footer


- **Consigne** : Créer un test `testTopGenreLink()` dans `FooterTest`

Ce que doit faire le test :
- Se connecter et cliquer sur le premier genre de la liste "Les genres les plus représentés"
- Sur le nouvel onglet, vérifier que le genre affiché dans le titre est celui cliqué
- Vérifier que tous les jeux affichés sont de ce genre


###  Partie 4 : Les jeux


#### Exercice 4.1 : Ajouter un commentaire


- **Consigne** : Créer une classe `ReviewTest` dans le package `tests`, et un test `testAddReview()`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` et ouvrir la fiche de "Portal 2"
- Ouvrir le formulaire de commentaire
- Remplir la description et la note (15.5), puis valider
- Vérifier le message "Votre commentaire a bien été enregistré, il est actuellement en attente de modération !"


#### Exercice 4.2 : Le message disparaît


Les messages de confirmation disparaissent tout seuls au bout de 8 secondes.

- **Consigne** : Créer un test `testFlashMessageDisappears()` dans `ReviewTest`

Ce que doit faire le test :
- Ajouter un commentaire comme dans l'exercice précédent
- Vérifier que le message est visible, puis qu'il disparaît


#### Exercice 4.3 : Note invalide


- **Consigne** : Créer un test `testAddReviewWithInvalidRating()` dans `ReviewTest`

Ce que doit faire le test :
- Envoyer un commentaire avec la note 25
- Vérifier que le formulaire est toujours ouvert et qu'il affiche "La note doit être au maximum de 20"


#### Exercice 4.4 : Lire un commentaire en entier


Sur les cartes de commentaire, seul un extrait est affiché. Un clic sur l'extrait affiche le texte complet.

- **Consigne** : Créer un test `testReadFullReview()` dans `ReviewTest`

Ce que doit faire le test :
- Se connecter et ouvrir la fiche d'un jeu
- Vérifier que le texte complet du premier commentaire n'est pas affiché, et retenir son extrait
- Cliquer sur l'extrait
- Vérifier que le texte complet est affiché et qu'il est plus long que l'extrait


#### Exercice 4.5 : Les listes déroulantes


- **Consigne** : Créer une classe `NewGameTest` dans le package `tests`, et un test `testSelectGameFields()`

Ce que doit faire le test :
- Se connecter avec `admin` et ouvrir le formulaire d'ajout de jeu
- Choisir le genre "RPG", la classification "PEGI 16" et l'éditeur "Nintendo"
- Vérifier, pour chacune des listes, que l'option sélectionnée est la bonne


#### Exercice 4.6 : La sélection multiple


- **Consigne** : Créer un test `testSelectPlatforms()` dans `NewGameTest`

Ce que doit faire le test :
- Sur le formulaire d'ajout de jeu, sélectionner les plateformes "PC", "PS5" et "Switch"
- Vérifier que 3 plateformes sont sélectionnées
- Désélectionner "PS5" et vérifier qu'il en reste 2
- Vérifier que le champ texte au-dessus de la liste affiche les plateformes choisies


#### Exercice 4.7 : Formulaire de jeu incomplet


- **Consigne** : Créer un test `testCreateGameWithoutPlatform()` dans `NewGameTest`

Ce que doit faire le test :
- Remplir le nom, la date de sortie et la description, sans choisir de plateforme
- Valider le formulaire
- Vérifier que le message "Choisissez au moins une plateforme" s'affiche


#### Exercice 4.8 : Liste des jeux


- **Consigne** : Créer une classe `GameListTest` dans le package `tests`, et un test `testGamesFirstPage()`

Ce que doit faire le test :
- Se connecter et ouvrir la liste des jeux
- Vérifier que 6 jeux sont affichés et que le texte de pagination est "page 1 sur 4"
- Vérifier que le premier jeu est le plus récent : "Counter Strike 2"


#### Exercice 4.9 : Pagination


- **Consigne** : Créer un test `testGamesPagination()` dans `GameListTest`

Ce que doit faire le test :
- Aller à la page suivante et vérifier "page 2 sur 4"
- Aller à la dernière page, vérifier "page 4 sur 4" et qu'il ne reste que 3 jeux
- Vérifier que les liens "suivant" et "dernière page" n'existent plus


#### Exercice 4.10 : Tri


- **Consigne** : Créer un test `testSortGamesByName()` dans `GameListTest`

Ce que doit faire le test :
- Trier les jeux par nom, ordre croissant
- Vérifier que le premier jeu est "Anno 1800"
- Vérifier que les 6 noms affichés sont bien dans l'ordre alphabétique
- Réinitialiser les filtres et vérifier qu'on retrouve "Counter Strike 2" en premier


#### Exercice 4.11 : Fiche d'un jeu


- **Consigne** : Créer une classe `GameTest` dans le package `tests`, et un test `testGameDetails()`

Ce que doit faire le test :
- Ouvrir la fiche de "The witcher III" depuis la liste des jeux (pas directement par son URL)
- Vérifier l'éditeur ("CD Projekt Red"), le genre ("RPG") et la date de sortie ("18/01/2017")
- Vérifier qu'au moins une plateforme est listée


###  Partie 5 : Modération et profil


#### Exercice 5.1 : Une pop-up JavaScript


- **Consigne** : Créer une classe `ModerationTest` dans le package `tests`, et un test `testCancelReviewDeletion()`

Ce que doit faire le test :
- Se connecter avec `admin`
- Afficher uniquement les commentaires "À modérer"
- Retenir le nombre de commentaires affichés
- Cliquer sur "Refuser" sur le premier commentaire
- Vérifier le texte de la pop-up : "Supprimer définitivement ce commentaire ?"
- Cliquer sur "Annuler", puis vérifier que le nombre de commentaires n'a pas changé


#### Exercice 5.2 : Accepter un commentaire


- **Consigne** : Créer un test `testAcceptReview()` dans `ModerationTest`

Ce que doit faire le test :
- Se connecter avec `admin` et afficher les commentaires "À modérer"
- Accepter le premier commentaire
- Vérifier le message "Le commentaire a bien été modéré !"


#### Exercice 5.3 : Ce que voit chaque rôle


- **Consigne** : Créer un test `testGamerCannotModerate()` dans `ModerationTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde`
- Vérifier que la liste déroulante de modération et le lien d'export Excel n'existent pas sur la page d'accueil
- Ouvrir le formulaire d'ajout de jeu et vérifier que l'accès est refusé


#### Exercice 5.4 : Profil d'un joueur


- **Consigne** : Créer un test `testGamerProfile()` dans `GameTest`

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` et cliquer sur son pseudo en haut à droite
- Vérifier que le pseudo affiché dans le titre est "jacklynhyde" et que l'âge est affiché
- Vérifier que tous les commentaires affichés sont rédigés par "jacklynhyde"


###  Partie 6 : Faire le ménage


#### Exercice 6.1 : Relire ses tests


- **Consigne** : Relire toutes les classes du package `tests` et vérifier qu'elles respectent les règles du POM

Dans les tests :
- aucun `By`, `findElement`, `WebDriverWait`, `ExpectedConditions` ni `Thread.sleep`
- aucune URL écrite en dur, sauf dans les pages
- aucune assertion sur un élément technique (sélecteur, attribut HTML) : le test ne manipule que des méthodes de pages


#### Exercice 6.2 : Supprimer le code du jour 1


- **Consigne** : Vérifier que chaque test du jour 1 a son équivalent dans le package `tests`, puis supprimer les anciennes classes
- Lancer tous les tests avec `mvn test` : ils doivent tous passer


###  Partie 7 : Nouveaux tests


Les tests suivants s'écrivent directement en POM. Les pages fournies contiennent les méthodes nécessaires : relisez-les avant de vous lancer.


#### Exercice 7.1 : Recherche paramétrée


- **Consigne** : Créer un test `testSearchResultsCount()` dans `SearchTest`, exécuté une fois par ligne du tableau ci-dessous

| Recherche | Nombre de résultats |
|-----------|---------------------|
| `craft`   | 4                   |
| `pok`     | 2                   |
| `fps`     | 4                   |
| `rpg`     | 5                   |
| `zzz`     | 0                   |

Un seul test, une seule méthode : renseignez-vous sur `@ParameterizedTest` de JUnit 5.


#### Exercice 7.2 : Une base dédiée aux tests


Les tests qui suivent créent des jeux. Chaque jeu créé ajoute une carte à la liste des jeux et finit par faire échouer `GameListTest` (nombre de pages, nombre de jeux sur la dernière page). Et des tests ne doivent jamais tourner sur la base de développement.

- **Consigne** : Créer un fichier `src/main/resources/application-test.properties` qui fait pointer l'application sur une base `db_momentjeux_test`, puis lancer l'application avec le profil `test`
- **Consigne** : Ajouter au `Makefile` une cible `db-test` qui supprime la base de test, la recrée et y importe `db_moment-jeux.sql`
- **Consigne** : Créer une classe `TestData` dans un nouveau package `data`, avec une méthode `deleteGame(String slug)` qui supprime un jeu et son image téléversée s'il en a une

Règles à respecter à partir de maintenant :
- avant de lancer la suite, la base de test est remise à zéro avec `make db-test`
- un test qui crée un jeu le supprime à la fin, **même s'il échoue**
- les paramètres de connexion à la base ne sont écrits qu'à un seul endroit : `TestData` les lit dans `application-test.properties`

La suppression d'un jeu doit respecter les clés étrangères : regardez dans `db_moment-jeux.sql` quelles tables font référence à la table `game`.


#### Exercice 7.3 : Créer un jeu


- **Consigne** : Créer un test `testCreateGame()` dans `NewGameTest`

Ce que doit faire le test :
- Se connecter avec `admin` et remplir entièrement le formulaire d'ajout de jeu, avec un nom unique
- Vérifier qu'on arrive sur la fiche du jeu avec le message "Jeu créé avec succès !"
- Vérifier que le nom, l'éditeur, le genre, la date de sortie et les plateformes affichés sont ceux saisis


#### Exercice 7.4 : Retrouver le jeu créé


- **Consigne** : Créer un test `testCreatedGameIsSearchable()` dans `NewGameTest`

Ce que doit faire le test :
- Créer un jeu comme dans l'exercice précédent
- Le rechercher avec la barre de recherche et vérifier qu'il apparaît dans les résultats
- Cliquer dessus et vérifier qu'on arrive sur sa fiche


#### Exercice 7.5 : Téléverser une image


- **Consigne** : Créer un test `testUploadGameImage()` dans `NewGameTest`

Ce que doit faire le test :
- Créer un jeu, puis cliquer sur l'icône de téléversement à côté de son nom
- Envoyer une image placée dans `src/test/resources`
- Vérifier le message "Image téléversée avec succès !"
- Vérifier que l'image affichée sur la fiche du jeu est bien celle téléversée

`uploadImage()` de `UploadImagePage` attend un `Path` : passez-lui le chemin de l'image placée dans `src/test/resources`, par exemple `Path.of("src/test/resources/images/cover.jpg")`.


#### Exercice 7.6 : Du commentaire à la modération


- **Consigne** : Créer un test `testReviewIsModerated()` dans `ModerationTest`

La fiche d'un jeu n'affiche que les commentaires déjà modérés. Un commentaire en attente n'est visible que sur la page d'accueil : par son auteur, et par les modérateurs.

Ce que doit faire le test :
- Se connecter avec `jacklynhyde` et ajouter sur "Portal 2" un commentaire dont la description est unique
- Sur la page d'accueil, vérifier que ce commentaire apparaît en premier, avec la mention "En attente de moderation"
- Vérifier qu'il n'apparaît pas sur la fiche de "Portal 2"
- Se déconnecter, puis se connecter avec `admin`
- Sur la page d'accueil, vérifier que ce commentaire apparaît en premier, et l'accepter
- Ouvrir la fiche de "Portal 2" et vérifier que le commentaire y apparaît en premier, avec la mention "Modéré par admin"


#### Exercice 7.7 : Commentaires modérés


- **Consigne** : Créer un test `testFilterModeratedReviews()` dans `ModerationTest`

Ce que doit faire le test :
- Se connecter avec `admin` et afficher uniquement les commentaires "Modérés"
- Vérifier que tous les commentaires affichés portent la mention "Modéré par"
- Afficher les commentaires "À modérer" et vérifier qu'aucun ne porte cette mention


#### Exercice 7.8 : Trier les commentaires par note


- **Consigne** : Créer une classe `HomeTest` et un test `testSortReviewsByRating()`

Ce que doit faire le test :
- Se connecter avec `admin` et trier les commentaires par note décroissante
- Vérifier que les notes affichées sont bien dans l'ordre décroissant
- Trier par note croissante et faire la même vérification


#### Exercice 7.9 : Le fil d'Ariane


- **Consigne** : Créer un test `testBreadcrumb()` dans `GameTest`

Ce que doit faire le test :
- Ouvrir la fiche de "Elden Ring"
- Vérifier que le dernier élément du fil d'Ariane est "Les commentaires", et que celui qui le précède est "Elden Ring"
- Cliquer sur "Les jeux" et vérifier qu'on arrive sur la liste des jeux
- Cliquer sur "Accueil" et vérifier qu'on arrive sur la page d'accueil


#### Exercice 7.10 : Les commentaires d'un jeu


- **Consigne** : Créer un test `testGameReviewsPagination()` dans `GameTest`

Ce que doit faire le test :
- Ouvrir la fiche de "Minecraft"
- Vérifier que 6 commentaires sont affichés et que la pagination indique plusieurs pages
- Aller à la page suivante et vérifier que la pagination indique la page 2
- Vérifier qu'on est toujours sur la fiche de "Minecraft"


#### Exercice 7.11 : Les avis les mieux notés


- **Consigne** : Créer un test `testBestReviewLink()` dans `FooterTest`

Ce que doit faire le test :
- Se connecter et cliquer sur le premier lien de "Les avis les mieux notés"
- Sur le nouvel onglet, vérifier que l'URL se termine par `#game-reviews`
- Vérifier que le nom du jeu affiché correspond au lien cliqué
