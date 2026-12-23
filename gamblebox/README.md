# GambleBox (Fabric, Minecraft 1.21.11)

## Bauen (Windows)
1. Java JDK 21 installieren: https://adoptium.net (Version 21, "Set JAVA_HOME" anhaken).
2. ZIP entpacken, Doppelklick auf `build.bat` (Internet nötig, beim ersten Mal dauert es einige Minuten).
3. Die Datei `build/libs/gamblebox-1.0.0.jar` in `%appdata%\.minecraft\mods` legen (nicht die `-sources.jar`).
4. Fabric Loader für 1.21.11 (https://fabricmc.net/use) und die Fabric API für 1.21.11 müssen installiert sein.

Mac/Linux: `./gradlew build`

## Benutzen
- **O** öffnet das Menü (Minimum, Maximum, Titel, Design, Farben, Größe, Position).
- Beträge im Menü: `10m`, `1.5b`, `500k` oder `10.000.000`. Leer = keine Grenze.
- **/win** zahlt dem obersten Spieler das Doppelte. **/lose** überspringt ihn, du behältst alles.
- Mehrere Zahlungen werden nacheinander abgearbeitet (älteste zuerst).
- **Test** im Menü legt einen Probe-Eintrag an; dabei wird bei /win nichts gesendet.

## Gut zu wissen
- Zahlungen außerhalb von Min/Max behältst du zunächst. Du siehst einen Hinweis und kannst sie selbst zurückzahlen.
- Die Mod rundet nie. Sie rechnet exakt mit dem Betrag aus der PAY-Nachricht (10.5M = 10.500.000, /win sendet 21000000).
- Die Liste liegt nur im Speicher: Nach einem Neustart des Spiels ist sie leer.
- Wird eine Zahlung nicht erkannt: in `.minecraft/logs/latest.log` nach `PAY-Zeile` suchen.
- Iris nutzt O ebenfalls. Dann die Taste in den Minecraft-Steuerungsoptionen ändern.
