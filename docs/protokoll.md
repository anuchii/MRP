# Protokoll MRP

**GitHub:** https://github.com/anuchii/MRP

## 1. Projektstruktur

Das Projekt hat drei Schichten: Presentation → Service → Data Access.
Alle Klassen liegen im Package `at.anaflorea`.

| Package                   | Aufgabe                                                                                                                                            |
|---------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------|
| `presentation.server`     | Eigener HTTP-Server mit `com.sun.net.httpserver`. Enthält `MrpServer`, `Router`, `Route`, `Request`, `Response`, `RequestParser` und `HttpStatus`. |
| `presentation.controller` | `UserController` und `MediaController` nehmen Requests an und rufen die Services auf. `Json` liest und schreibt JSON mit Jackson.                  |
| `service`                 | Die Logik. `UserService`: Registrierung, Login, Token. `MediaService`: Medien anlegen, lesen, ändern, löschen.                                     |
| `dal`                     | Speichert die Daten in PostgreSQL: `Database` (Verbindung), `UserRepository`, `MediaRepository`, `DataAccessException`.                            |
| `dto`                     | Daten aus Requests: `Credentials`, `MediaRequest`.                                                                                                 |
| `model`                   | Die Fachklassen: `User`, `Rating`, `MediaEntry` mit `Movie`, `Series`, `Game` und die Enums `Genre`, `MediaType`, `AgeRatingSystem`.               |
| `App`                     | Startet das Programm. Erzeugt alle Objekte, verbindet sie und registriert die Routen.                                                              |

Weitere Dateien:

- `docker-compose.yml`: startet PostgreSQL 17 in Docker (Port 5433).
- `db/init/01-schema.sql`: legt die Tabellen an.
- `docs/openapi-mrp.yaml`: die API-Spezifikation.
- `postman/MRP.postman_collection.json`: Postman-Collection mit Tests für Registrierung, Login und Media-CRUD, auch für
  Fehlerfälle (400, 401, 403, 404, 409).
  Voraussetzung: Docker (`docker compose up -d`) und der Server laufen auf Port 8080.
    - In Postman: Collection importieren, dann „Run collection“.
    - Im Terminal (Node.js nötig): `npx newman run postman/MRP.postman_collection.json`
- `.github/workflows/build.yml`: GitHub Actions baut das Projekt bei Pushes auf `main` und bei Pull Requests. Dabei
  laufen Tests und PMD.

### Funktionierende Endpunkte

| Methode | Pfad                   | Was passiert                       |
|---------|------------------------|------------------------------------|
| POST    | `/api/users/register`  | User registrieren                  |
| POST    | `/api/users/login`     | Einloggen, gibt einen Token zurück |
| GET     | `/api/media`           | Alle Medien anzeigen               |
| POST    | `/api/media`           | Medium anlegen                     |
| GET     | `/api/media/{mediaId}` | Ein Medium anzeigen                |
| PUT     | `/api/media/{mediaId}` | Medium ändern (nur der Ersteller)  |
| DELETE  | `/api/media/{mediaId}` | Medium löschen (nur der Ersteller) |

## 2. Technische Entscheidungen

- **HTTP-Server ohne Framework:** Spring und andere Web-Frameworks sind nicht erlaubt. Deshalb nutze ich den
  `HttpServer` aus dem JDK. Routing, Pfadparameter und Statuscodes habe ich selbst programmiert.

- **Eigener Router:** Jede Route hat eine Methode, einen Pfad und einen Handler. Beispiel:
  `router.post("/api/media", mediaController::create)`. Gibt es den Pfad nicht, kommt 404. Gibt es den Pfad, aber nicht
  die Methode, kommt 405.

- **Schichten und Single Responsibility:** Jede Schicht hat eine Aufgabe. Controller: HTTP. Service: Logik. Repository:
  Speichern. So kann ich eine Schicht ändern, ohne die anderen zu ändern.

- **Dependency Injection:** Keine Klasse erzeugt ihre Abhängigkeiten selbst. Alles wird in `App` erzeugt und über den
  Konstruktor übergeben. So nutzen beide Controller denselben `UserService` und damit dieselben Tokens. Im Test kann ich
  dem Server einen eigenen Router geben.

- **Vererbung bei MediaEntry:** `MediaEntry` ist abstrakt. Es gibt kein „allgemeines“ Medium, nur Filme, Serien und
  Spiele. Gemeinsame Felder liegen in der Oberklasse. Filme und Serien nutzen FSK (0, 6, 12, 16, 18). Spiele nutzen PEGI
  (3, 7, 12, 16, 18).

- **Records für DTOs:** `Credentials` und `MediaRequest` sind Records. Sie halten nur die Daten aus dem Request und sind
  unveränderlich.

- **Jackson für JSON:** Jackson ist nur eine JSON-Bibliothek, kein Framework. Groß- und Kleinschreibung bei Enums ist
  egal (`movie` → `MOVIE`). `sci-fi` wird mit `@JsonProperty` zu `SCI_FI`.

- **Lombok:** spart Code für Getter und Builder. `@SuperBuilder` funktioniert auch mit Vererbung.

- **Passwort-Hash:** Passwörter werden mit SHA-256 gehasht und nie im Klartext gespeichert. Wenn jemand die Daten
  stiehlt, sieht er nur die Hashes. Beim Login wird das Passwort wieder gehasht und verglichen.

- **Token:** Nach dem Login gibt es einen Token im Format `<username>-mrpToken`. Geschützte Endpunkte brauchen ihn im
  Header `Authorization: Bearer <token>`. Ohne gültigen Token kommt 401.

- **Datenbank mit JDBC:** Die Repositories speichern User und Medien in PostgreSQL. Ich nutze JDBC direkt, ohne
  Framework. Die Klasse `Database` kennt als einzige die Zugangsdaten und gibt Verbindungen heraus. Die Methoden der
  Repositories sind gleich geblieben, deshalb mussten Services und Controller nicht geändert werden.

- **Schutz vor SQL-Injection:** Alle SQL-Befehle nutzen `PreparedStatement` mit `?`. Die Werte werden getrennt vom
  SQL-Befehl an die Datenbank geschickt. So wird eine Eingabe nie als SQL-Code ausgeführt.

- **Transaktion beim Speichern von Medien:** Ein Medium liegt in zwei Tabellen (`media` und `media_genres`). Beim
  Speichern laufen mehrere SQL-Befehle in einer Transaktion: Entweder alles wird gespeichert oder nichts. Mit
  `ON CONFLICT ... DO UPDATE` funktioniert dieselbe Methode zum Anlegen und Ändern.

- **Fehler aus der Datenbank:** `SQLException` wird in eine eigene `DataAccessException` verpackt. So müssen Services
  und Controller nichts über SQL wissen. Der Router fängt sie ab und antwortet mit 500.

- **Ports:** Der Server läuft auf Port 8080. Mit `MRP_PORT` kann man den Port ändern. PostgreSQL läuft auf Port 5433,
  damit es keinen Konflikt mit einer lokalen Datenbank gibt.

- **Tests:** `MrpServerTest` startet den Server auf Port 18080 mit einer Test-Route. Er prüft: Bekannte Route → 200,
  unbekannte Route → 404.

- **PMD:** PMD prüft den Code bei jedem `mvn verify` automatisch. Bei Problemen schlägt der Build fehl. Ein Fehlalarm
  ist mit `@SuppressWarnings` und einem Kommentar unterdrückt.

## 3. Aktueller Stand und offene Punkte

- User und Medien werden in PostgreSQL gespeichert und bleiben nach einem Neustart erhalten.
- Die Tokens liegen nur im Arbeitsspeicher (`UserService`). Nach einem Neustart muss man sich neu einloggen.
- `findAll()` lädt die Genres für jedes Medium mit einer eigenen Abfrage (N+1-Problem). Für die aktuelle Datenmenge ist
  das in Ordnung.
- Für die Endabgabe fehlen noch: Ratings, Likes, Favoriten, Profil, Empfehlungen, Leaderboard, Suche und Filter,
  Unit-Tests.

## 4. Schwierigkeiten

- Das Maven-Setup hat länger gedauert. Ich habe das Projekt zuerst remote und dann lokal aufgesetzt.
- Ich konnte mir am Anfang schwer vorstellen, wie ein HTTP-Server funktioniert. Deshalb habe ich kleine Teile
  nacheinander gebaut: zuerst den Server, dann den Router, dann die Controller.
- Ich musste den Unterschied zwischen Docker und Docker Compose erst lernen.
- Ich kenne IntelliJ noch nicht gut genug. Ich habe oft Zeit gebraucht, um Funktionen zu finden.
- Beim Testen lief noch ein alter Server auf Port 8080. Deshalb haben die neuen Routen scheinbar nicht funktioniert.
  Gelernt: Vor jedem Neustart den alten Server stoppen.
- Ein Fehler in `Json.read()` wurde einfach verschluckt. Ich habe nur „Ungültige Media-Daten“ gesehen, aber nicht den
  Grund. Jetzt wird die Fehlermeldung in der Konsole ausgegeben.

## 5. Verwendung von KI

Ich habe Claude (Anthropic) als Lernhilfe verwendet: für Erklärungen (z. B. JDBC, Dependency Injection, PMD),
für die Fehlersuche und für Code-Vorschläge, vor allem bei den Repositories und der Postman-Collection.
Den Code habe ich selbst eingebaut, getestet und kann ihn erklären.

## 6. Zeiterfassung

Zeiten bis 18.12.2026 sind nachträglich geschätzt (anhand der Commit-Zeiten in der Git-History).
Ab 18.12.2026 werden sie direkt mitgeschrieben.

| Datum          | Aufgabe                                                                                                                  | Git-Zeiten (erster → letzter Commit) | Git-Stunden | Stunden (bis 10.12. geschätzt, ab 18.12. gemessen) |
|----------------|--------------------------------------------------------------------------------------------------------------------------|--------------------------------------|-------------|----------------------------------------------------|
| vor 10.11.2026 | Vorbereitung: Spezifikation gelesen, Vorgehen geplant, Schichtenarchitektur und Lombok angesehen (verteilt auf 2–3 Tage) | – (kein Commit)                      | –           | 8:00                                               |
| 10.11.2026     | Repository anlegen, Maven-Projekt, Lombok einrichten                                                                     | 21:38 → 23:40                        | 2:02        | 3:30                                               |
| 11.11.2026     | Modell `MediaEntry` (Builder, Defaults), `AgeRatingSystem`, Schichtenstruktur                                            | 10:16 → 13:42                        | 3:26        | 6:30                                               |
| 13.11.2026     | Altersfreigabe-Validierung, CI (GitHub Actions), `User`/`Rating`-Modell, Docker + PostgreSQL mit Schema                  | 14:25 → 20:14                        | 5:49        | 7:49                                               |
| 29.11.2026     | HTTP-Server, Router, Request/Response, DTOs, Repositories, Services                                                      | 13:31 → 16:42                        | 3:11        | 5:11                                               |
| 01.12.2026     | Controller, JSON-Helfer, Verdrahtung in `App`                                                                            | 20:28 → 20:36 (gesammelt committet)  | 0:08        | 0:30                                               |
| 02.12.2026     | PMD, Persistenz über JDBC, Postman-Collection, Protokoll                                                                 | 20:31 → 20:48 (gesammelt committet)  | 0:17        | 0:30                                               |
| 06.12.2026     | Feedback zur Zwischenabgabe gelesen, nächste Schritte notiert                                                            | – (kein Commit)                      | –           | 2:00                                               |
| 08.12.2026     | SOLID-Aufgaben (SRP, sealed Hierarchie, Code Smells, ISP)                                                                | 17:00 → 22:30                        | 5:30        | 7:30                                               |
| 10.12.2026     | Stash und Arbeitsstand geprüft, Protokoll zurückgeholt, Ziele gesetzt                                                    | – (kein Commit)                      | –           | 0:45                                               |
| 18.12.2026     | Lektor-Feedback auswerten, Git aufräumen, Zeiterfassung anlegen, Planung fürs Final                                      | 13:47 → 14:20                        | 0:33        | 1:04 (13:20–14:24)                                 |
| 19.12.2026     | RouteTest repariert, Arbeitsplan und Kanban-Board erstellt                                                               | – (kein Commit)                      | –           | 1:00 (17:30–18:30)                                 |
| 21.12.2026     | Restliche 4 RouteTests geschrieben, `Route.match` auf `Optional` umgestellt                                              | 12:57 → 12:59                        | 0:02        | 2:10 (10:50–13:33)                                 |
| **Summe**      |                                                                                                                          |                                      | **20:58**   | **46:29**                                          |

**Info:** Die Zeiterfassung habe ich nicht von Anfang an geführt. Da ich aber von Beginn an
sauber mit Git gearbeitet habe, habe ich die Commit-Zeiten als Grundlage für meine Schätzung verwendet.
Die Spalte „Git-Stunden“ zeigt die Zeit zwischen dem ersten und dem letzten Commit eines Tages.
Vor dem ersten Commit habe ich aber bereits gearbeitet, gelesen und recherchiert. Deshalb ist die
geschätzte Zeit meist höher als die Git-Zeit. An Tagen mit „gesammelt committet“ wurde die Arbeit
vorher erledigt und erst am Ende in mehreren Commits gespeichert. Ab dem 18.12.2026 erfasse ich
meine Zeiten direkt.
---

## 7. Notizen des Tages

### 06.12.2026

- Feedback zur Zwischenabgabe: Die Datenbank-Verbindungsparameter sollen über Umgebungsvariablen
  konfiguriert werden, statt fest im Code zu stehen.
- Entscheidung: Diesen Punkt setze ich als Nächstes um.

### 10.12.2026

- Meinen Git-Stash angesehen, um den letzten Arbeitsstand nachzuvollziehen. Die Änderungen hatte ich
  gestasht, weil sie für die Zwischenabgabe noch nicht fertig waren.
- Die Änderungen am Protokoll aus dem Stash zurückgeholt.
- Nächstes Ziel: die fehlenden Must-Haves der Final-Checkliste (vor allem mindestens 20 Unit-Tests).

### 18.12.2026

- Lektor-Feedback zur Zwischenabgabe durchgearbeitet und mit der Final-Checkliste abgeglichen.
- Git-Stand geprüft (`git status`, Branches, Stashes) und offene Änderungen sauber committet:
    - `.gitignore`: `.idea/` explizit als Ordner ignoriert
    - `App.java`: Hilfsmethode `env(...)` zum Lesen von Umgebungsvariablen mit Default-Wert
- Prioritäten für das Final festgelegt:
    1. Branch `SOLID-tasks` per Pull Request nach `main` mergen
    2. Repository-Interfaces einführen (bessere Testbarkeit, Lektor-Feedback)
    3. Lektor-Fixes (Token, Passwort-Hashing mit Salt, Validierung, Umgebungsvariablen) jeweils mit Unit-Tests
    4. Fehlende Features (Ratings, Favoriten, Suche, Empfehlungen …)
- Der angefangene `RouteTest` ist noch nicht committet, weil er als Nächstes fertiggestellt wird.
