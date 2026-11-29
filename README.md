# GetFit — Suivi d’entraînement Android

GetFit est une application Android développée en équipe au Cégep de Rosemont. Elle permet de préparer un programme d’entraînement, de réaliser les séances prévues et de suivre sa progression. Les données sont enregistrées sur l’appareil.

## Utiliser l’application

1. Depuis l’accueil, crée ton profil et renseigne ta taille, ton poids et ton niveau d’activité. Tu peux modifier ton profil et choisir les unités de mesure.
2. Crée un programme en choisissant un objectif parmi la prise de muscle, la perte de poids, la force et l’endurance. GetFit prépare un calendrier de séances. Tu peux aussi ajouter des séances manuellement.
3. Ouvre un programme, choisis une séance et suis les exercices. Selon l’exercice, l’écran affiche un minuteur ou un compteur de répétitions.
4. Termine la séance pour mettre à jour son statut et le pourcentage d’avancement du programme.

## Installer et lancer GetFit

Il faut **Git**, **Android Studio**, le **SDK Android 35**, un **JDK 21** pour Gradle et un émulateur ou un téléphone sous **Android 8.0 (API 26) ou version ultérieure**. L’accès en lecture à ce dépôt est requis pour le cloner.

```bash
git clone https://github.com/do24h/GetFit.git
cd GetFit
```

1. Ouvre le dossier `GetFit` dans Android Studio et attends la fin de la synchronisation Gradle.
2. Sélectionne la configuration `app` et un appareil Android.
3. Clique sur **Run**. L’application initialise sa base SQLite au premier lancement. Elle fonctionne sans serveur à configurer.

### Compiler l’APK sous Windows

```powershell
.\gradlew.bat :app:assembleDebug
```

L’APK de débogage est généré dans `app/build/outputs/apk/debug/app-debug.apk`. Cette commande et l’ouverture de l’écran d’accueil ont été vérifiées sur un Pixel 7 émulé.

## Technologies et structure

- **Kotlin et vues XML**, avec Material Components, ConstraintLayout et RecyclerView.
- **Architecture MVP** avec les dossiers `model`, `view`, `presenter` et `contract`.
- **SQLite** via `SQLiteOpenHelper` pour les données locales, et **SharedPreferences** pour les préférences.

Le code Android se trouve dans [`app/src/main`](app/src/main). Les tests unitaires sont dans [`app/src/test`](app/src/test) et les tests d’interface dans [`app/src/androidTest`](app/src/androidTest).

## Crédits

GetFit a été réalisé en équipe par Jean Philippe Racine, Doha Hajji, Arielle Côté et Gregor Zamor. [Dépôt GitLab d’origine](https://git.dti.crosemont.quebec/jracine/getfit)
