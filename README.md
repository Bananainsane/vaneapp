# Lommepenge App

En simpel Android app til at styre opgaver, vaner og lommepenge.

## Features

### Opgaver (ToDo)
- Tilføj nye opgaver
- Marker opgaver som færdige (+10 kr belønning)
- Slet opgaver
- Viser oprettelsesdato
- Data gemmes lokalt

### Vaner (Habits)
- Opret daglige eller ugentlige vaner
- Marker vaner som udført (+2 kr belønning)
- Streak tracking (dage i træk)
- Statistik: sidste 7 og 30 dage
- Data gemmes lokalt

### Lommepenge (Økonomi)
- Se nuværende saldo
- Automatisk optjening fra opgaver og vaner
- Registrer køb/forbrug
- Transaktionshistorik
- Data gemmes lokalt

## Navigation

Bottom Navigation med 3 tabs:
- Opgaver
- Vaner
- Økonomi

## Teknisk

- **Sprog**: Java
- **Min SDK**: 24
- **Target SDK**: 36
- **UI**: Material Design 3
- **Storage**: SharedPreferences med JSON

## Screenshots

| Opgaver | Vaner | Økonomi |
|---------|-------|---------|
| ![Opgaver](screenshots/tasks.png) | ![Vaner](screenshots/habits.png) | ![Økonomi](screenshots/money.png) |

## Kør projektet

1. Åbn i Android Studio
2. Sync Gradle
3. Run på emulator eller enhed
