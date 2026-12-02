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
- Ich konnte mir am Anfang schwer vorstellen, wie ein HTTP-Server funktioniert. Deshalb habe ich kleine Teile nacheinander gebaut: zuerst den Server, dann den Router, dann die Controller.
- Ich musste den Unterschied zwischen Docker und Docker Compose erst lernen.
- Ich kenne IntelliJ noch nicht gut genug. Ich habe oft Zeit gebraucht, um Funktionen zu finden.
- Beim Testen lief noch ein alter Server auf Port 8080. Deshalb haben die neuen Routen scheinbar nicht funktioniert. Gelernt: Vor jedem Neustart den alten Server stoppen.
- Ein Fehler in `Json.read()` wurde einfach verschluckt. Ich habe nur „Ungültige Media-Daten“ gesehen, aber nicht den Grund. Jetzt wird die Fehlermeldung in der Konsole ausgegeben.
