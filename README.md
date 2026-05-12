# Projekttitel: SmartCook

## Projektbeschreibung:
-   SmartCook leitet durch Rezepte und integriert eine Bluetooth-Waage, die live anzeigt, wie viel abgewogen wird.
-   Bei Erreichen des Zielgewichts erfolgt eine visuelle und akustische Anzeige, anschließend wird der nächste Schritt freigegeben.
-   Die Waage setzt sich automatisch digital zurück, sodass jede Zutat neu gewogen werden kann.
-   Das Gewicht von Behältnissen kann separat berücksichtigt werden (Tara-Funktion).
-   Die App passt Rezepte automatisch an, beispielsweise für vegane Alternativen.


## Zeitrahmen:
-   Pro Person 10h/Woche in 30 Wochen (Gesamt: 50h x 30) 
-   Wöchentliches Treffen per Webex/vor Ort (Trello-Board) 
-   Prüfungszeitraum: WiSe I – Noteneintragung: 05.10.2025

## Starten des Dockercontainers:
1. Docker desktop herunterladen
2. Docker öffnen
3. Über das Terminal in den Ordner SmartCookBackend wechseln und  folgenden Befehl eingeben:

```
docker compose up -d
```

## Frontend starten:
1. Sicherstellen das SmartCookFrontend ein Modul ist und über Project st
2. Im SmartCookFrontend Ordner neue Datei erstellen mit dem Namen local.properties mit folgenden Inhalt:
```
sdk.dir=C\:\\Users\\Username\\AppData\\Local\\Android\\Sdk  //hier Pfad angeben in der die Android SDK gespeichert ist
```

## Hochschulserver:
- In Eudorom(Hochschulnetzwerk) kann man nicht auf den Server zugreifen

