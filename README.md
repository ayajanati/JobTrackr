# JobTrackr

Suivi individuel des candidatures en local. Spring Boot 2.7.10 sert le frontend HTML, CSS et JavaScript et les services REST sur le même port. Aucun serveur Node.js à installer.

## Démarrage

Depuis le dossier du projet avec un JDK 17 ou 21, dans PowerShell :

```powershell
.\mvnw.cmd spring-boot:run
```

Sous Linux ou macOS, utiliser `./mvnw spring-boot:run`. Le premier lancement télécharge Maven et les dépendances. Ouvrir http://localhost:8081/ après le démarrage. Arrêter avec Ctrl+C.

Pour construire un exécutable, lancer `.\mvnw.cmd package` puis `java -jar target/jobtrackr-0.0.1-SNAPSHOT.jar`.

H2 écrit dans `./data/jobtrackr.mv.db` à partir du dossier de lancement. Utiliser toujours le même dossier pour retrouver ses données. Ne pas lancer deux instances simultanément. Cette version sans authentification est destinée à un usage local.

## Utilisation

Cliquer sur **Nouvelle candidature**, renseigner entreprise, poste et statut. La date et les notes sont facultatives. Pour consulter les notes, ouvrir **Modifier**. La recherche et le filtre agissent sur le tableau, les compteurs représentent toutes les candidatures. Seul le statut APPLIED est compté dans « En attente ».

## PostgreSQL facultatif

Créer une base jobtrackr et définir DB_USER et DB_PASSWORD dans l'environnement. Définir SPRING_PROFILES_ACTIVE à postgres, puis démarrer normalement. DB_URL vaut par défaut jdbc:postgresql://localhost:5432/jobtrackr. Les données H2 ne sont pas transférées automatiquement.

## Services REST de gestion des candidatures

Chemin de base `/api/applications`. GET liste les candidatures, POST crée une candidature (201). Sur `/{id}`, GET consulte, PUT remplace les champs (200) et DELETE supprime (204). Un identifiant absent renvoie 404. Les données invalides renvoient 400.

Exemple JSON pour POST ou PUT :

```json
{
  "companyName": "CGI",
  "roleTitle": "QA Engineer",
  "status": "APPLIED",
  "appliedDate": "2026-12-20",
  "notes": "Candidature déposée en ligne"
}
```

Statuts acceptés : APPLIED, OA, INTERVIEW, OFFER, REJECTED. Entreprise et poste obligatoires (255 caractères maximum), notes limitées à 2 000 caractères.

## Tests

Les tests utilisent un profil dédié avec H2 en mémoire. Ne pas définir de variables SPRING_DATASOURCE_* pour ces tests.

| Classe | Objectif |
| --- | --- |
| ApplicationRequestTest | Tester les règles de validation sans Spring ni base de données. |
| ApplicationApiTest | Vérifier les routes REST, les codes HTTP et les réponses JSON avec MockMvc. Les modifications sont annulées après chaque test. |
| ApplicationSeleniumTest | Piloter Chrome sur un port aléatoire. Chaque test utilise une nouvelle session et des attentes explicites. |

### Windows (PowerShell)

Exécuter les tests JUnit et MockMvc avec `.\mvnw.cmd test`. Pour inclure les parcours Selenium, installer Chrome puis lancer :

```powershell
.\mvnw.cmd "-Dui=true" test
```

### Linux et macOS

```bash
./mvnw test
./mvnw -Dui=true test
```

Selenium Manager peut télécharger le pilote au premier lancement. Pour choisir le navigateur, définir CHROME_BIN avec le chemin de l’exécutable Chrome. Chrome démarre sans fenêtre. Il est inutile de lancer le serveur avant les tests. Les résultats sont disponibles dans target/surefire-reports.
