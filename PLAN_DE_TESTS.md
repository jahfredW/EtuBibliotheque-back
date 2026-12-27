# Plan de tests EtuBibliothèque (back, front, bout en bout)

Pyramide des tests : beaucoup de tests unitaires (rapides), moins d'intégration, peu de bout en bout.
Priorité : 1 = simple et indispensable, 2 = cas métier et erreurs, 3 = parcours complets.

## Back-end : tests unitaires (JUnit, Mockito)

| Id | Priorité | Classe | Entrée | Sortie attendue |
|---|---|---|---|---|
| B01 | 1 | UserService | inscription d'un agent valide | enregistré avec un mot de passe haché |
| B02 | 1 | UserService | agent absent ou login déjà pris | `IllegalArgumentException` |
| B03 | 1 | UserService | bon login et bon mot de passe | token JWT |
| B04 | 2 | UserService | mauvais mot de passe ou login inconnu | `BadCredentialsException`, aucun token |
| B05 | 1 | StudentService | création valide, liste | étudiant enregistré, liste de DTO |
| B06 | 2 | StudentService | e-mail déjà utilisé (création, modification) | `IllegalArgumentException`, rien d'enregistré |
| B07 | 2 | StudentService | identifiant inconnu | `EntityNotFoundException` |
| B08 | 1 | StudentService | modification, suppression | champs changés, id conservé, bon étudiant supprimé |
| B09 | 2 | JwtService | token valide, expiré, signé avec une autre clé | login lu, sinon exception |
| B10 | 2 | RestExceptionHandler | accès interdit, erreur imprévue | 403, 500 sans détail interne |

## Back-end : tests d'intégration (MockMvc, MySQL en conteneur)

| Id | Priorité | Route | Entrée | Sortie attendue |
|---|---|---|---|---|
| I01 | 1 | `POST /api/register` | valide, incomplet, login pris | 201, 400, 400 |
| I02 | 1 | `POST /api/login` | bons puis mauvais identifiants | 200 avec token, 401 |
| I03 | 3 | `/api/student` | créer, lister, consulter, modifier, supprimer | 201, 200, 200, 200, 204 puis 404 |
| I04 | 2 | `/api/student` | e-mail en double ou mal formé | 400 |
| I05 | 1 | `/api/student` | sans token, faux token, agent supprimé | 401 |

## Front-end : tests unitaires et d'intégration (Jest)

| Id | Priorité | Élément | Entrée | Sortie attendue |
|---|---|---|---|---|
| F01 | 1 | services HTTP (user, student) | appel d'une méthode | bonne méthode, bonne URL, bon corps |
| F02 | 1 | AuthService | token absent, illisible, expiré, valide | connecté seulement si valide |
| F03 | 2 | guard | visiteur ou agent connecté | redirection `/login` ou accès |
| F04 | 2 | intercepteur | route protégée, route publique, réponse 401 | en-tête ajouté ou non, déconnexion |
| F05 | 1 | formulaires (inscription, connexion, étudiant) | vide, valide | erreurs affichées, service appelé |
| F06 | 2 | écrans | réponse en erreur | message affiché |
| F07 | 2 | liste, détail | données, liste vide, suppression confirmée ou annulée | affichage et appels attendus |
| F08 | 1 | application, accueil | agent connecté ou non, déconnexion | bons liens, retour à l'accueil |

## Bout en bout (Cypress, API simulée)

| Id | Priorité | Parcours | Entrée | Sortie attendue |
|---|---|---|---|---|
| E01 | 1 | inscription | vide, valide, login refusé | erreurs, renvoi à la connexion, message |
| E02 | 1 | connexion et déconnexion | bons identifiants | accès aux étudiants, puis retour à l'accueil |
| E03 | 2 | connexion en erreur | 401, 500 | message affiché |
| E04 | 2 | accès protégé | visiteur, token refusé | renvoi à la connexion |
| E05 | 3 | liste et détail | données, vide, erreur, 404 | affichage attendu |
| E06 | 3 | ajout, modification, suppression | valide, invalide, erreur serveur | données envoyées, messages |
