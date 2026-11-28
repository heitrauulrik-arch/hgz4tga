# Obsidian Basefinder

Eigenständige Fabric-Mod für **Minecraft Java 1.21.11** mit zwei Modulen des Obsidian Client:

- **Activity Inspector**: meldet frisch gegrabene, gerade Schächte nach unten (jede Breite, nur die letzten 15 min) und Abbau mit Item-Drop.
- **Chunk Finder**: meldet auffällige Chunks (Truhen, Betten, gedrehtes Deepslate, Portale, frischer Abbau und Bau …), wenn genug Verdachtsfälle zusammenkommen.

Funde erscheinen **oben rechts als Meldung**, **im Chat** und in einer **Liste am rechten Bildschirmrand** mit Entfernung und Richtung (z. B. `Schacht 3×3, 14 tief · 230 m NO`).

---

## So kommst du an die .jar

1. Auf GitHub ein **neues Repository** anlegen, z. B. `obsidian-basefinder`. Nimm nicht das Repo deines Clients, sonst kommen sich die zwei Projekte in die Quere.
2. Den **Inhalt** dieses Ordners hochladen: „Add file“ → „Upload files“ und alles hineinziehen. Wichtig: Der versteckte Ordner `.github` muss mit hoch.
3. Oben auf **Actions** klicken. Der Build startet von selbst und dauert beim ersten Mal ein paar Minuten.
4. Wenn er grün ist: auf den Lauf klicken → unten bei **Artifacts** `obsidian-basefinder` herunterladen → ZIP entpacken.
5. Die Datei `obsidian-basefinder-2.0.0.jar` in deinen **mods**-Ordner legen. **Fabric API** muss dort auch liegen.

## Erster Start

Beim ersten Start entsteht `config/obsidian/basefinder.json`. Die Module laufen nur im **Singleplayer** und auf Servern, die du dort freigibst:

```json
"allowedServers": ["localhost", "127.0.0.1", "dein.server.de"]
```

Danach im Spiel `/basefinder reload` eingeben.

## Befehle im Chat

Die Befehle laufen nur bei dir, nichts wird an den Server geschickt.

| Befehl | Wirkung |
|---|---|
| `/basefinder` | Status anzeigen |
| `/basefinder reload` | Einstellungsdatei neu laden |
| `/basefinder chunkfinder an` / `aus` | Chunk Finder schalten |
| `/basefinder inspector an` / `aus` | Activity Inspector schalten |
| `/basefinder itemalarm an` / `aus` | Item-Alarm schalten |
| `/basefinder hud an` / `aus` | Liste am Bildschirmrand schalten |
| `/basefinder alarm 3` | Chunk-Alarm ab 3 Verdachtsfällen (1–10) |

Alle anderen Werte (Zeitfenster, Mindesttiefe, Füllgrad, Suchradius, Farben …) stehen in `basefinder.json`.

## Noch nicht drin

- **Leuchten in der Welt** (türkise Chunks, orange Schacht-Rahmen): Dafür braucht es den ESP-Renderer deines Clients. Die Daten liefert `BaseFinderRenderData.collect(...)`. Bis dahin zeigt die Liste am Rand Entfernung und Richtung.
- **Kacheln in der Obsidian-GUI**: Die Einstellungen sind in `BaseFinderSettings` fertig beschrieben und können später an die GUI angeschlossen werden.

## Technisches

- Fabric Loader 0.20.1 · Fabric API 0.141.6+1.21.11 · Yarn 1.21.11+build.6 · Loom 1.19 · Gradle 9.8.2 · Java 21
- Der Analyse-Kern hat einen Selbsttest (35 Prüfungen), der vor jedem Build in der Action läuft:
  ```bash
  javac -encoding UTF-8 -d out $(find src/main/java -path '*basefinder/analysis/*.java') devtools/AnalysisSelfTest.java
  java -cp out AnalysisSelfTest
  ```
- Wenn der Build rot wird: die Fehlermeldung aus dem Actions-Log kopieren und an Claude schicken.
