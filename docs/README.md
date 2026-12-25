# Minecraft Requiem: Projektdokumentation

*Stand: 25.12.2026. Diese Datei wird bei jedem Release aus dem Projektdokument neu erzeugt, Änderungen hier gehen dabei verloren.*

Aus einer 1.19.2-Mod vom September 2023 sind vier Mods für zwei Minecraft-Versionen geworden. Zwei Ideen tragen sie alle: Guerk ist ein Erz, das man essen kann, und die Stands aus JoJo’s Bizarre Adventure bezahlen ihre Fähigkeiten mit Hunger.

Teil 1 erzählt, wann was dazukam. Die Teile 2 bis 5 beschreiben jedes Thema einmal ausführlich, der Anhang listet jeden behobenen Fehler.

- [Überblick](#überblick)
- [Teil 1: Geschichte](#teil-1-geschichte)
  - [Das Original (September bis Dezember 2023)](#das-original-september-bis-dezember-2023)
  - [Der Port auf 1.7.10 (27. und 28.11.2026)](#der-port-auf-1710-27-und-28112026)
  - [Aufteilung in zwei Mods (ab 27.11.2026)](#aufteilung-in-zwei-mods-ab-27112026)
  - [1.19.2 zieht nach (ab 04.12.2026)](#1192-zieht-nach-ab-04122026)
  - [Feinschliff und Releases (ab 07.12.2026)](#feinschliff-und-releases-ab-07122026)
  - [Versionstabelle](#versionstabelle)
- [Teil 2: Guerk](#teil-2-guerk)
  - [Erz, Barren, Staub und Klumpen](#erz-barren-staub-und-klumpen)
  - [Werkzeuge und Food Leech](#werkzeuge-und-food-leech)
  - [Rüstung](#rüstung)
  - [Guerk in Truhen](#guerk-in-truhen)
  - [Blöcke wie Gold](#blöcke-wie-gold)
  - [Verstopfung](#verstopfung)
  - [Texturen und Palette](#texturen-und-palette)
- [Teil 3: Stands](#teil-3-stands)
  - [Pfeile und Erwachen](#pfeile-und-erwachen)
  - [HUD](#hud)
  - [Entities und Skins](#entities-und-skins)
  - [Die zehn Stands](#die-zehn-stands)
    - [The World](#the-world)
    - [D4C](#d4c)
    - [Magician’s Red](#magicians-red)
    - [C-Moon](#c-moon)
    - [Weather Report](#weather-report)
    - [Echoes Act 3](#echoes-act-3)
    - [Highway to Hell](#highway-to-hell)
    - [Killer Queen](#killer-queen)
    - [King Crimson](#king-crimson)
    - [Green Day](#green-day)
- [Teil 4: Mod-Kompatibilität](#teil-4-mod-kompatibilität)
  - [Tinkers’ Construct](#tinkers-construct)
    - [Hungry](#hungry)
  - [Erz-Maschinen](#erz-maschinen)
  - [Thaumcraft 4 (nur 1.7.10)](#thaumcraft-4-nur-1710)
  - [ProjectE (nur in 1.4.0 und 1.3.0)](#projecte-nur-in-140-und-130)
  - [Andere Mods](#andere-mods)
- [Teil 5: Technik](#teil-5-technik)
  - [Netzwerk](#netzwerk)
  - [Config](#config)
  - [Was 1.7.10 anders macht](#was-1710-anders-macht)
  - [Anbindung ohne Abhängigkeit](#anbindung-ohne-abhängigkeit)
  - [Tests](#tests)
    - [GameTests](#gametests)
    - [Startprobe](#startprobe)
    - [Im Spiel](#im-spiel)
  - [Bauen und Releases](#bauen-und-releases)
- [Anhang: Behobene Fehler](#anhang-behobene-fehler)
  - [Fehler des Originals](#fehler-des-originals)
    - [Server, Daten und Netzwerk](#server-daten-und-netzwerk)
    - [Fähigkeiten](#fähigkeiten)
    - [Effekte, Rezepte und Config](#effekte-rezepte-und-config)
    - [Der Stand als Zombie](#der-stand-als-zombie)
  - [Später gefunden](#später-gefunden)

## Überblick

Jede Fassung ist auf dem gleichen Stand, soweit ihre Minecraft-Version das zulässt.

| Mod | Minecraft | Version | Inhalt | Branch |
| --- | --- | --- | --- | --- |
| Minecraft Requiem | 1.19.2 | [1.3.11](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/releases/tag/minecraftrequiem-1.3.11-1.19.2) | Guerk und Stands | [`claude/minecraft-requiem-1.19.2-fixes`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-1.19.2-fixes) |
| Minecraft Requiem, Kombi | 1.7.10 | [1.4.10](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/releases/tag/minecraftrequiem-combined-1.4.10-1.7.10) | Guerk und Stands | [`claude/minecraft-requiem-combined-1.7.10`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-combined-1.7.10) |
| Gastrolithic Guerk | 1.7.10 | [1.4.8](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/releases/tag/gastrolithicguerk-1.4.8-1.7.10) | nur Guerk | [`claude/gastrolithic-guerk-1.7.10`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/gastrolithic-guerk-1.7.10) |
| Minecraft Requiem | 1.7.10 | [1.2.6](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/releases/tag/minecraftrequiem-1.2.6-1.7.10) | nur Stands | [`claude/minecraft-requiem-1.7.10`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-1.7.10) |

![Stammbaum der Fassungen: aus dem Original wurden die Kombi-Mod, zwei Einzelmods und die heutige 1.19.2-Fassung](img/stammbaum.png)

*Stammbaum der Fassungen*

In 1.7.10 gehören entweder die Kombi-Mod oder die beiden Einzelmods in den `mods`-Ordner, nie beides: Die Item-IDs unterscheiden sich (`minecraftrequiem:` und `gastrolithicguerk:`). Das Original 1.0.2 steht unverändert auf [`master`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/master).

# Teil 1: Geschichte

## Das Original (September bis Dezember 2023)

Minecraft Requiem begann am 25.09.2023 als kleine Beigabe zu einem Modpack unter Freunden und als Einstieg ins Modding. Nach 79 Commits stand Version 1.0.2, der letzte Stand des Originals.

| Zeitraum 2023 | Was dazukam |
| --- | --- |
| 25. bis 27.09. | Guerk-Erz und Tiefenschiefer-Erz samt Weltgenerierung, Guerk-Barren, Guerk-Block, essbarer Goldblock, Standpfeil und Requiem-Pfeil mit ihren Spitzen, eigener Kreativ-Tab |
| 27.09. | Das Netzwerk funktioniert, die Fähigkeiten laufen auf dem Server; dazu der Stand-Entferner-Pfeil und die Feuerresistenz von Magician’s Red |
| 27. bis 30.09. | D4C, der Feuerball von Magician’s Red, The World, Weather Report, C-Moon, Echoes Act 3 |
| 01. und 02.10. | Highway to Hell und Killer Queen; Fähigkeiten kosten jetzt Hunger und haben Töne |
| 05. bis 12.10. | Stands werden sichtbar, als unsichtbarer Zombie in gefärbter Lederrüstung, der seinem Besitzer folgt; erster eigener Ton (The World) |
| 12. bis 20.10. | King Crimson, Green Day, Sheer Heart Attack, weitere eigene Töne, ein eigener Effekt für Three Freeze, Gold Infused Obsidian |
| 21. bis 25.10. | Verstopfung, Guerk-Werkzeuge mit Food Leech und ihre Rezepte, Mod-Logo |
| 30.10. bis 07.11. | Config, Enum statt Stand-Nummern im Fähigkeiten-Code, großes Aufräumen, erstes HUD, deutsche Übersetzung |
| 29.11. bis 15.12. | Überarbeitetes Netzwerk und neue Erztexturen (1.0.0), danach Tags und Guerk Nugget (1.0.2) |

Vieles davon gilt bis heute unverändert: die zehn Stands, die Kosten und Reichweiten ihrer Fähigkeiten und die Nährwerte von Guerk.

## Der Port auf 1.7.10 (27. und 28.11.2026)

Drei Jahre später kam die Mod in zwei Tagen von 1.19.2 nach 1.7.10. Was die alte Version nicht kennt, etwa Tiefenschiefer, Schweben oder unsichtbare Zombies ohne KI, bekam einen Ersatz; Teil 5 stellt beide Versionen gegenüber.

Beim Portieren fielen 21 Fehler des Originals auf, vom verlorenen Stand beim Tod bis zur wirkungslosen Erz-Config. Sie wurden zuerst in 1.7.10 behoben und stehen im Anhang.

Die 1.0.0 brachte außerdem viel Neues: die Anbindung an acht andere Mods, ein HUD statt Chatnachrichten, eigene Skins für die Stands und ein Rezept für den Entferner-Pfeil.

## Aufteilung in zwei Mods (ab 27.11.2026)

Noch am ersten Tag wurde die 1.7.10-Mod geteilt: Das Erz wurde zu Gastrolithic Guerk, die Stands blieben Minecraft Requiem. Jede der beiden läuft auch ohne die andere.

Die ungeteilte Fassung blieb als Kombi-Mod bestehen und erscheint seit 1.2.0 als eigene Jar. Seit dem 30.11. liegen fertige Jars im Branch [`claude/releases`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/releases); in denselben Tagen bekam das Repository seinen heutigen Namen.

## 1.19.2 zieht nach (ab 04.12.2026)

Seit dem 04.12. hat die 1.19.2 einen eigenen Branch mit allen Fixes, `master` bleibt das Original. Die erste Version dort, 1.1.0, behob die 21 Fehler und übernahm, was in 1.7.10 dazugekommen war.

Seitdem geht jede Änderung in jede Fassung, in die sie passt. Die Stands als eigene Entity-Typen, der echte Schlag von Highway to Hell und die Guerk-Rüstung kamen am 05.12. überall gleichzeitig.

## Feinschliff und Releases (ab 07.12.2026)

Im Dezember wuchs vor allem das Drumherum: Amboss-Reparatur, Truhenfunde, Einschmelzen bei Tinkers’ Construct, Create und Bonus-Nuggets in Thaumcraft. ProjectE war nur in 1.4.0 (1.7.10) und 1.3.0 (1.19.2) dabei und flog am selben Tag wieder heraus, weil die Werte nicht an der Mod selbst geprüft waren.

Zwei Durchsichten des ganzen Projekts am 07. und 08.12. brachten eine Reihe kleiner Fehler ans Licht, danach bekamen die Guerk-Blöcke die Werte von Gold. Am 18.12. folgten die ersten GitHub-Releases, ein neues Logo und richtige Krümel beim Essen, am 20.12. die heutige Form von Hungry, am 25.12. ein Three Freeze, dem man nicht mehr davonspringt.

## Versionstabelle

Jede Zeile ist ein Schwung von Versionen, der neueste oben. Leere Felder heißen: In dieser Fassung gab es dazu nichts zu ändern.

| Datum | 1.19.2 | Kombi 1.7.10 | Guerk 1.7.10 | Stands 1.7.10 | Inhalt |
| --- | --- | --- | --- | --- | --- |
| 25.12.2026 | 1.3.11 | 1.4.10 |  | 1.2.6 | Config-Kommentar zu Echoes wieder im alten Wortlaut |
| 25.12.2026 | 1.3.10 | 1.4.9 |  | 1.2.5 | Three Freeze hält Spieler fest und kostet nur noch einmal |
| 20.12.2026 | 1.3.9 |  |  |  | Hungry mit dem Flavor-Text „Gastrolithisch!“ |
| 20.12.2026 | 1.3.8 | 1.4.8 | 1.4.8 |  | Hungry frisst, wofür das Werkzeug gemacht ist |
| 18.12.2026 |  | 1.4.7 | 1.4.7 |  | Krümel-Symbol nur noch beim Essen |
| 18.12.2026 |  | 1.4.6 | 1.4.6 |  | Beim Essen von Erz und Block fliegen Krümel des Blocks |
| 18.12.2026 | 1.3.7 | 1.4.5 |  |  | Neues Logo: Requiem-Pfeil in Guerk-Violett |
| 18.12.2026 | 1.3.6 |  |  |  | Tinkers-Textfarben für Hungry und Guerk |
| 08.12.2026 | 1.3.5 | 1.4.4 | 1.4.5 | 1.2.4 | Guerk-Blöcke so hart wie Gold, Gold Infused Obsidian sprengfest wie Obsidian |
| 08.12.2026 | 1.3.4 | 1.4.3 | 1.4.4 | 1.2.3 | Zweite Durchsicht: Highway to Hell nennt den Verursacher, Food Leech nur im Nahkampf, weniger Effekt-Pakete |
| 07.12.2026 | 1.3.3 |  |  |  | Sheer Heart Attack fällt zu Boden, Verstopfung während des Essens, neue Netzwerkversion |
| 07.12.2026 | 1.3.2 | 1.4.2 | 1.4.3 | 1.2.2 | Erste Durchsicht: Bombe kostet nur, wenn etwas hochgeht, D4C-Kosten im HUD, in 1.7.10 kein Teleport mehr in Wände |
| 07.12.2026 |  |  | 1.4.2 |  | Neue Beschreibung in der Mod-Liste |
| 07.12.2026 | 1.3.1 | 1.4.1 | 1.4.1 |  | ProjectE entfernt, hellere Rüstungstextur |
| 07.12.2026 | 1.3.0 | 1.4.0 | 1.4.0 |  | Amboss, Truhen, Einschmelzen, Create (1.19.2), Thaumcraft-Bonus (1.7.10), ProjectE |
| 05.12.2026 | 1.2.0 | 1.3.0 | 1.3.0 |  | Guerk-Rüstung |
| 05.12.2026 | 1.1.1 | 1.2.1 |  | 1.2.1 | Jeder Stand ein eigener Entity-Typ, Highway to Hell als echter Schlag |
| 04.12.2026 | 1.1.0 |  |  |  | Alle 21 Fixes und die Neuerungen aus 1.7.10 |
| 04.12.2026 |  | 1.2.0 | 1.2.0 | 1.2.0 | Guerk Dust, neue Blocktexturen, überarbeitete Texte, Highway to Hell auch bei ausgeschaltetem PvP |
| 04.12.2026 |  | 1.1.0 | 1.1.0 | 1.1.0 | Abklingzeit, keine Angriffe in angehaltener Zeit, Bomben mit Besitzer, Config im Spiel |
| 01.12.2026 |  | 1.0.1 | 1.0.1 | 1.0.1 | Hungry als eine Fähigkeit, `/stand`-Befehl |
| 28.11.2026 |  | 1.0.0 | 1.0.0 | 1.0.0 | Erste Version für 1.7.10 |
| 15.12.2023 | 1.0.2 |  |  |  | Guerk Nugget und Tags; letzter Stand des Originals |
| 29.11.2023 | 1.0.0 |  |  |  | Netzwerk überarbeitet, neue Erztexturen, deutsche Übersetzung |
| 30.10.2023 | 0.14.2 |  |  |  | Erste Config, Rezepte für die Werkzeuge |
| 24.10.2023 | 0.12.4 |  |  |  | Guerk-Werkzeuge mit Food Leech, Verstopfung, Logo |
| 20.10.2023 | 0.12.2 |  |  |  | King Crimson, Green Day, Sheer Heart Attack, eigene Töne |
| 05.10.2023 | 0.2.8 |  |  |  | Erste sichtbare Stands |
| 25.09.2023 | 0.0.1 |  |  |  | Erster Commit |

Jede Einzelheit seit dem Port steht in den CHANGELOGs: [1.19.2](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/blob/claude/minecraft-requiem-1.19.2-fixes/CHANGELOG.md), [Kombi](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/blob/claude/minecraft-requiem-combined-1.7.10/CHANGELOG.md), [Gastrolithic Guerk](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/blob/claude/gastrolithic-guerk-1.7.10/CHANGELOG.md), [Minecraft Requiem 1.7.10](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/blob/claude/minecraft-requiem-1.7.10/CHANGELOG.md).

# Teil 2: Guerk

## Erz, Barren, Staub und Klumpen

Guerk ist ein violettes Erz, das satt macht. Man findet es dort, wo es Stein gibt, zum Abbauen reicht eine Steinspitzhacke, und jede Form davon ist essbar.

| Speise | Hungerkeulen | Nebenwirkung | Fassung |
| --- | --- | --- | --- |
| Guerkklumpen (Guerk Nugget) | ½ | keine, geht schneller | alle |
| Rohguerk (Raw Guerk) | 1 | 80 % Chance auf 5 s Abbaulähmung, geht schneller | 1.19.2 |
| Guerkstaub (Guerk Dust) | 1 | wie Rohguerk | alle |
| Guerkerz (Guerk Ore), auch in Tiefenschiefer | 1 | 5 s Langsamkeit II | alle, Tiefenschiefer nur 1.19.2 |
| Guerkbarren (Guerk Ingot) | 2½ | keine | alle |
| Guerkblock (Block of Guerk) | 10 | 80 % Chance auf 15 s Verstopfung | alle |
| Essbarer Goldblock (Edible Block of Gold) | 10 | 1 min Absorption, auch mit vollem Magen essbar | 1.19.2 |

**Rohguerk und Staub.** In 1.19.2 droppt das Erz Rohguerk, Glück wirkt wie bei Eisen, und Erz-Maschinen machen Guerkstaub. 1.7.10 kennt kein Roherz: Dort droppt das Erz sich selbst, und Maschinen machen zwei Staub daraus. In den ersten 1.7.10-Versionen hieß dieser Staub noch Raw Guerk; seit 1.2.0 trägt er den Namen aus dem Ore-Dictionary, `dustGuerk`, und eine passende Textur.

**Vorkommen.** Pro Chunk entstehen fünf Adern mit bis zu fünf Blöcken. In 1.7.10 lassen sich beide Zahlen in der Config ändern, in 1.19.2 per Datapack ([`worldgen`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-1.19.2-fixes/src/main/resources/data/minecraftrequiem/worldgen)). Im Original war die Config wirkungslos.

|  | 1.19.2 | 1.7.10 |
| --- | --- | --- |
| Welten | Oberwelt-Biome | jede Dimension mit Stein, auch die anderer Mods |
| Höhe | bis Y 86, am häufigsten um Y −14 | bis Y 86, am häufigsten um Y 28 |

**Essbares Gold.** In 1.19.2 macht Guerk auch anderes essbar: Acht Guerkbarren um einen Goldblock ergeben den essbaren Goldblock, acht davon um einen Apfel den verzauberten goldenen Apfel. 1.7.10 hat das Vanilla-Rezept für den Apfel noch, deshalb gibt es dort beides nicht.

**Krümel.** In 1.7.10 flogen beim Essen von Erz und Block falsche Bilder, etwa ein Skelettschädel: Ess-Partikel kommen aus dem Item-Atlas, Block-Items liegen aber nur im Block-Atlas. Seit 1.4.6 sind die beiden Texturen auch im Item-Atlas, seit 1.4.7 benutzen wirklich nur noch die Krümel dieses Bild.

## Werkzeuge und Food Leech

Guerk-Werkzeuge sind so stark wie die aus Stein und stehlen mit jedem Nahkampftreffer eine halbe Hungerkeule. Ein getroffener Spieler verliert sie, bei Tieren und Monstern entsteht sie einfach.

- **Reparatur:** am Amboss mit Guerkbarren, seit 1.4.0 (1.7.10) und 1.3.0 (1.19.2). Vorher brauchte es Bruchstein, weil die Werkzeuge ihre Stufe komplett von Stein liehen.
- **Nur im Nahkampf:** Lange zählte auch ein Pfeil, wenn dabei ein Guerk-Werkzeug in der Haupthand lag, ebenso Dornen und die Explosionen von Killer Queen. Seit der zweiten Durchsicht prüft Food Leech die Schadensart.
- **Anzeige:** eine Zeile bei den Attributen, in 1.7.10 blau als `+1 Food Leech`, in 1.19.2 dunkelgrün als `1 Food Leech`, jeweils im Stil des Angriffsschadens. Auf Deutsch heißt der Wert „Nahrungsentzug“.

Bei Tinkers-Werkzeugen mit Guerk-Teilen übernimmt das die Fähigkeit Hungry (Teil 4).

## Rüstung

Die Guerk-Rüstung schützt wie Kettenrüstung und kam am 05.12.2026 in alle Fassungen mit Guerk. Sie wird wie Eisenrüstung hergestellt, mit Guerkbarren repariert und hat bewusst keinen eigenen Effekt.

| Teil | Rüstung | Haltbarkeit |
| --- | --- | --- |
| Guerkhelm | 2 | 165 |
| Guerkharnisch | 5 | 240 |
| Guerkbeinschutz | 4 | 225 |
| Guerkstiefel | 1 | 195 |

## Guerk in Truhen

Wo eine Truhe einen Eisenbarren, ein Eisenwerkzeug oder ein Eisen-Rüstungsteil enthalten kann, liegt seit 1.4.0 und 1.3.0 mit derselben Chance das Gegenstück aus Guerk. In 1.7.10 bekommt dafür jeder Eisen-Eintrag in `ChestGenHooks` einen Guerk-Eintrag mit gleichem Gewicht.

Forge 1.19.2 kann einem Truhen-Pool nichts hinzufügen. [`GuerkLoot`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/blob/claude/minecraft-requiem-1.19.2-fixes/src/main/java/net/guerkhd/minecraftrequiem/event/GuerkLoot.java) kopiert die Eisen-Einträge deshalb beim Laden der Tabelle, samt Menge, Bedingungen und Verzauberungen. Tabellen aus Datapacks bleiben unberührt.

## Blöcke wie Gold

Guerkerz und Guerkblock haben seit dem 08.12.2026 die Werte ihrer Gold-Gegenstücke. Im Original hatten alle Blöcke Härte und Sprengfestigkeit 6, das Erz war damit zäher als ein Eisenblock.

| Block | Härte | Sprengfestigkeit |
| --- | --- | --- |
| Guerkerz | 3 | 3 |
| Tiefenschiefer-Guerkerz | 4,5 | 3 |
| Guerkblock, essbarer Goldblock | 3 | 6 |

Die Blöcke klingen seitdem nach Metall, der Guerkblock ist auf Karten magenta, und das Tiefenschiefer-Erz klingt und kartiert wie Tiefenschiefer. Als Abbaustufe reicht weiterhin Stein.

## Verstopfung

Wer verstopft ist, kann nichts essen. Den Effekt gibt es seit Oktober 2023, und nur ein Bissen vom Guerkblock löst ihn aus; in 1.7.10 taten das bis 1.0.0 auch manche Tinkers-Werkzeuge.

Im Original galt Verstopfung als nützlicher Effekt und ließ Kuchen durch, weil Kuchen als Block gegessen wird. Heute ist sie schädlich und sperrt auch den Kuchen. Beginnt sie mitten in einer Mahlzeit, endet diese ganz normal.

## Texturen und Palette

Alles aus Guerk trägt die fünf Farben des Guerkbarrens. Neue Texturen entstehen nur aus ihnen, dem Zwischenton des Guerkblocks und Weiß.

| Farbe | Verwendung |
| --- | --- |
| `#660066`, `#800080` | dunkle Töne |
| `#BE29EC` | Hauptton, färbt auch die Tinkers-Teile |
| `#D896FF`, `#EFBBFF` | helle Töne |
| `#8F1B8E` | Zwischenton des Guerkblocks, auch in der Rüstung |

![Die fünf Palettenfarben neben dem Guerk-Barren und Molten Guerk](img/palette.png)

*Links der Guerkbarren, aus dem die Palette stammt, rechts das geschmolzene Guerk für Tinkers’ Construct.*

- **Guerkblock:** die Zeichnung des Vanilla-Gold- und Diamantblocks in den Farben des alten Guerkblocks, seit dem 04.12.2026.
- **Essbarer Goldblock:** der Vanilla-Goldblock, die dunklere Hälfte in Guerk-Farben.
- **Rüstung:** die Vanilla-Eisenrüstung, jeder Grauton gegen eine Guerk-Farbe getauscht. Die erste Fassung wirkte am Rand zu dunkel; seit 1.4.1 und 1.3.1 bleiben die beiden dunkelsten Töne am Körper weg.
- **Guerkstaub:** ein Häufchen, geformt wie die Stäube von Vanilla, Thermal Foundation und Mekanism.

[`tools/guerk_palette.py`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/blob/claude/gastrolithic-guerk-1.7.10/tools/guerk_palette.py) prüft neue Texturen auf die Palette und erzeugt die Textur des geschmolzenen Guerks.

# Teil 3: Stands

## Pfeile und Erwachen

Ein Pfeil weckt in seinem Benutzer einen zufälligen der zehn Stands. Danach ruft `G` den Stand herbei oder schickt ihn weg, `V` löst seine Fähigkeit aus.

| Gegenstand | Herstellung | Wirkung |
| --- | --- | --- |
| Standpfeilspitze (Stand Arrow Tip) | 5 Golddurchsetzter Obsidian, 1 Netherstern | Zutat |
| Requiem-Pfeilspitze (Requiem Arrow Tip) | wie oben, aber ein Obsidian ist durch einen verzauberten goldenen Apfel ersetzt | Zutat |
| Standpfeil (Stand Arrow) | Spitze, Stock, Feder | weckt einen Stand und kostet die Erfahrung von 30 Leveln; wer weniger hat, stirbt |
| Requiem-Pfeil (Requiem Arrow) | Requiem-Spitze, Stock, Feder | weckt einen Stand ohne Kosten |
| Stand-Entferner-Pfeil (Stand Remover Arrow) | Requiem-Pfeil, Milcheimer | nimmt den Stand und kostet zwei Herzen |
| Golddurchsetzter Obsidian (Gold Infused Obsidian) | 1 Obsidian, 8 Goldbarren | Zutat, so sprengfest wie Obsidian |

**Erwachen.** Beim Erhalt eines Stands erscheint seit 1.0.0 ein dreifaches ゴ in der Farbe des Stands. Welcher es ist, zeigt sich erst beim Rufen. Wer keinen Stand hat, bekommt auf `G` keine Reaktion; das Original antwortete noch mit „Skill issue.“

**Entferner-Pfeil.** Im Original gab es ihn nur im Kreativmodus, und er verbrauchte sich nicht. Rezept und Verbrauch kamen mit dem Port.

**Befehle.** Operatoren vergeben Stands seit 1.0.1 mit `/stand give <Spieler> <Stand|random>` und nehmen sie mit `/stand remove <Spieler>`.

## HUD

Oben links steht bei gerufenem Stand sein Kopf, sein Name und was die Fähigkeit kostet. Das ersetzt die Chatnachrichten der ersten Fassung.

- **Kosten:** als Hungerkeulen wie in der Hungerleiste, grau, solange die Nahrung nicht reicht.
- **Fehlversuch:** Die Keulen blitzen rot auf und zittern, dazu ertönt ein Rülpser.
- **Highway to Hell** kostet Leben statt Nahrung und zeigt deshalb den gehaltenen Gegenstand.
- **Server-Werte:** Angezeigt werden die Kosten des Servers, nicht die der eigenen Config-Datei.

Seit 1.1.0 wirkt `V` höchstens einmal pro Sekunde. Die Abklingzeit steht in der Config, 0 schaltet sie ab.

## Entities und Skins

Jeder Stand ist eine eigene Entity, die der Server jeden Tick am Leben hält. Fehlt sie, etwa nach einem Relog oder Dimensionswechsel, entsteht sie sofort neu.

![Der Server besitzt den Stand, der Client zeichnet ihn nur](img/entities.png)

*Eigene Stand-Entities: wer was macht (1.19.2; in 1.7.10 genauso aufgebaut)*

Im Original war der sichtbare Stand ein unsichtbarer Zombie ohne KI in gefärbter Lederrüstung. Er blockierte Betten, provozierte Golems, verlor nach 3600 Ticks seine Unsichtbarkeit und blieb nach einem Relog verschwunden.

1.7.10 kann Zombies nicht ohne KI betreiben, deshalb bekamen die Stands dort eine eigene Entity. Die 1.19.2 übernahm sie mit 1.1.0.

![Alle neun Stands als eigene Entities in der 1.7.10-Fassung](img/stands.png)

*Die neun Stands mit menschlicher Gestalt in 1.7.10. Echoes Act 3 ist absichtlich kleiner; Highway to Hell, der zehnte, hat eine eigene Form.*

**Skins.** Jeder Stand trägt seit 1.0.0 (1.7.10) und 1.1.0 (1.19.2) einen eigenen Skin, erzeugt von [`tools/stand_textures.py`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/blob/claude/minecraft-requiem-1.7.10/tools/stand_textures.py). D4C hat Hasenohren, Killer Queen Katzenohren, Magician’s Red einen Schnabel, und Highway to Hell, im Original unsichtbar, ist eine violette Knolle mit vier Propellern auf Stielen.

![Die neun Stand-Skins von vorn, von hinten und als Texturdatei](img/skins.png)

**Wer Stands sieht.** Wie in der Serie sehen nur Stand-Nutzer die Stands anderer. Diese Regel und die Deckkraft (50 %) lassen sich in der Config ändern.

**Namen.** Seit 1.2.1 (1.7.10) und 1.1.1 (1.19.2) hat jeder Stand einen eigenen Entity-Typ. Davor zeigten Mods mit Lebensbalken bei allen nur „Stand“ an.

**Position.** Der Stand schwebt 1,5 Blöcke hinter seinem Nutzer und einen halben Block höher. Im Original rückte er beim Blick nach oben oder unten in den Spieler hinein, weil der volle Blickvektor zählte statt nur der Blickrichtung.

## Die zehn Stands

Jede Fähigkeit außer der von Highway to Hell kostet Nahrung. Die Kosten lassen sich in der Config ändern, hier stehen die Standardwerte in Hungerkeulen.

| Stand | Kosten | Fähigkeit in einem Satz |
| --- | --- | --- |
| The World | 3 | teleportiert und hält die Zeit an |
| D4C | 8½, sonst 3 | springt aus anderen Dimensionen in die Oberwelt |
| Magician’s Red | 2½ | wirft Feuerbälle und schützt vor Feuer |
| C-Moon | 3½ | kehrt die Schwerkraft um |
| Weather Report | 3 | ruft Gewitter und Blitze |
| Echoes Act 3 | 6 pro Einfrieren | macht Getroffene unbeweglich |
| Highway to Hell | Leben | reicht jeden Schaden weiter |
| Killer Queen | 3½ | macht Getroffene zu Bomben |
| King Crimson | 4½ | überspringt den nächsten Treffer |
| Green Day | 6 | lässt Schimmel wachsen, wenn man nach unten geht |

Die Logik aller Fähigkeiten steht in `StandAbilities` ([1.19.2](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/blob/claude/minecraft-requiem-1.19.2-fixes/src/main/java/net/guerkhd/minecraftrequiem/stand/StandAbilities.java), [1.7.10](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/blob/claude/minecraft-requiem-1.7.10/src/main/java/net/guerkhd/minecraftrequiem/stand/StandAbilities.java)). Was an ihnen repariert wurde, steht mit Ursache im Anhang.

### The World

The World teleportiert bis zu 20 Blöcke weit in Blickrichtung und hält für eine Sekunde alles an, was im Umkreis von 10 Blöcken lebt.

- Angehaltene bleiben seit dem Port wirklich stehen, vorher krochen laufende Mobs weiter.
- Seit 1.1.0 greifen sie auch nicht mehr an: keine Schläge, Pfeile oder Feuerbälle.
- Der Landeplatz liegt auf dem freien Block vor dem angesehenen, nicht in Wand oder Decke.

### D4C

Außerhalb der Oberwelt bringt D4C seinen Nutzer zum Einstiegspunkt der Oberwelt. In der Oberwelt, oder wenn die Nahrung für den Sprung nicht reicht, teleportiert er wie eine Chorusfrucht zum Preis von The World.

Das HUD zeigt seit 1.2.2 (1.7.10) und 1.3.2 (1.19.2) immer die Kosten, die gerade wirklich anfallen.

### Magician’s Red

Ein Druck auf `V` wirft einen Feuerball mit Stärke 3. Solange der Stand gerufen ist, kann Feuer seinem Nutzer nichts anhaben; im Original endete der Schutz nach 30 Minuten, mit Milch oder beim Tod.

### C-Moon

C-Moon lässt alles im Umkreis von 15 Blöcken zwei Sekunden lang nach oben fallen. 1.7.10 kennt kein Schweben und bekam dafür einen eigenen Effekt namens „Umgekehrte Schwerkraft“.

### Weather Report

Der erste Einsatz ruft ein Gewitter von 60 Sekunden. Während es donnert, schlägt jeder weitere einen Blitz bis zu 30 Blöcke entfernt ein, und das Wegschicken des Stands beendet das Gewitter.

### Echoes Act 3

Wer von einem Nutzer mit gerufenem Echoes getroffen wird, ist eine Sekunde lang unbeweglich, und zwar immer wieder neu, solange er näher als 5 Blöcke ist. `V` hat keine Funktion, denn schon das Einfrieren kostet. Weitere Treffer auf ein eingefrorenes Ziel sind frei.

Früher gab der Effekt jeden Tick Langsamkeit, was unnötig viele Pakete verschickte. Seit der zweiten Durchsicht setzt er die Geschwindigkeit von Mobs selbst auf 0 und wird nur erneuert, wenn er zur Hälfte abgelaufen ist. Für Spieler reicht das nicht: Das Sichtfeld hängt am Tempo, Springen und Schwimmen dagegen nicht. Ihr Tempo bleibt deshalb, wie es ist, und ihr Client ignoriert die Bewegungstasten.

### Highway to Hell

Jeder Schaden, den der Nutzer nimmt, trifft auch das nächste Lebewesen im Umkreis von 20 Blöcken. Das Opfer leuchtet in 1.19.2, in 1.7.10 umgeben es violette Partikel.

Mit `V` schlägt der Nutzer sich selbst. Dieser Schlag hat die längste Geschichte aller Fähigkeiten:

| Version | Wie der Schaden entstand | Was fehlte |
| --- | --- | --- |
| Original | Grundschaden von Schwertern und Werkzeugen, als Angriff des Spielers auf sich selbst | bei ausgeschaltetem PvP wirkungslos, andere Waffen zählten wie die leere Hand |
| 1.2.0 (1.7.10), 1.1.0 (1.19.2) | Angriffsschaden aus dem Tooltip als allgemeiner Schaden | manche Mod-Waffen rechnen ihren Schaden erst beim Treffer aus |
| seit 1.2.1 (1.7.10), 1.1.1 (1.19.2) | ein echter Schlag mit der gehaltenen Waffe |  |

Der echte Schlag trifft eine Kopie des Stands außerhalb der Welt, und die Kopie gibt den Schaden an den Nutzer weiter. So rechnet jede Waffe selbst, samt kritischer Treffer und Abnutzung, und Flächenschaden findet dort niemanden.

```java
StandEntity copy = ModEntities.STANDS.get(StandType.HIGHWAY_TO_HELL).get().create(user.level);
copy.takesHit = user;
copy.setInvulnerable(false);
copy.setPos(user.getX(), -256, user.getZ());
user.attack(copy);
copy.discard();
```

*Gekürzt aus `StandEntity.hitUser` (1.19.2).*

Seit der zweiten Durchsicht gilt der Nutzer außerdem als Verursacher des weitergereichten Schadens. Abschüsse zählen für ihn, und wen der Server vor ihm schützt, etwa bei ausgeschaltetem PvP, den trifft nichts.

### Killer Queen

Ein Treffer macht das Ziel zur Bombe, `V` zündet sie bis zu 50 Blöcke entfernt. Die Explosion hat Stärke 2 und lässt Blöcke heil.

- **Besitzer:** Seit 1.1.0 weiß jede Bombe, wer sie gelegt hat. Nur dieser Spieler hält sie scharf und kann sie zünden.
- **Neue Bombe:** Stirbt das Ziel, verschwindet es oder ist es zu weit weg, darf sofort die nächste gelegt werden.
- **Kosten:** Nahrung kostet die Fähigkeit nur, wenn wirklich etwas hochgeht.

**Sheer Heart Attack.** Schleichen und `V` setzt den kleinen Panzer ab. Er bleibt als Bombe liegen, bis ihn der nächste Tastendruck mit Stärke 3 zündet. Dabei gehen auch Blöcke kaputt; für beide Bombenarten lässt sich das in der Config ändern.

![Sheer Heart Attack von vorn und schräg von vorn](img/sheer_heart_attack.png)

Im Original war er eine Babyschildkröte. 1.7.10 kennt keine Schildkröten, deshalb bekam er ein eigenes Modell, das auch die 1.19.2 übernahm. Er fällt inzwischen zu Boden, statt in der Luft zu schweben, und wird nicht mehr mit dem Chunk gespeichert.

### King Crimson

`V` startet Epitaph für 5 Sekunden. Der nächste Treffer in dieser Zeit wird ausgelöscht, und der Nutzer steht 1,5 Blöcke hinter dem Angreifer, mit Stärke II für zwei Sekunden.

### Green Day

Green Day befällt Spieler im Umkreis von 15 Blöcken für 25 Sekunden mit Schimmel. Wer unter die Höhe sinkt, auf der es ihn erwischt hat, wird vergiftet, je tiefer, desto stärker (höchstens Stufe 5). Monster bekommen stattdessen 25 Sekunden lang einfaches Gift.

# Teil 4: Mod-Kompatibilität

Guerk verhält sich in anderen Mods wie ein gewöhnliches Metall, nur dass man es essen kann. Fehlt eine dieser Mods, passiert nichts.

## Tinkers’ Construct

Aus Guerk lassen sich Werkzeugteile gießen, und jedes Teil bringt die Fähigkeit Hungry mit.

| Eigenschaft | Wert |
| --- | --- |
| Abbaustufe | Stein |
| Haltbarkeit | 131 |
| Abbautempo | 4 |
| Angriff | 1 |
| Griffmultiplikator | 1,0 |

Geschmolzenes Guerk entsteht aus allem, was Guerk ist. Seit 1.4.0 (1.7.10) und 1.3.0 (1.19.2) schmelzen auch Werkzeuge und Rüstung zurück in ihre Barren; in 1.7.10 nur unbeschädigte, in 1.19.2 geben beschädigte entsprechend weniger.

### Hungry

Ein hungriges Werkzeug frisst mit. Jedes Guerk-Teil gibt ein Drittel Chance, ab drei Teilen klappt es immer, und jeder Bissen bringt eine halbe Hungerkeule.

- **Angriff:** Jeder Nahkampftreffer kann eine halbe Keule stehlen, wie Food Leech.
- **Abbau:** Jeder abgebaute Block kann satt machen, wenn er eine Speise ist, das Werkzeug für ihn gemacht ist und er etwas fallen lässt. Bei Flächenwerkzeugen würfelt jeder Block einzeln.

| Speise | Wer sie frisst | Merkmal in 1.19.2 | Merkmal in 1.7.10 |
| --- | --- | --- | --- |
| Erze | Spitzhacke, Hammer | `Tags.Blocks.ORES` | OreDict `ore*` |
| Stämme | Äxte | `BlockTags.LOGS` | OreDict `logWood` |
| Melonen und Kürbisse | Äxte | `Material.VEGETABLE` | `Material.gourd` |
| Lehm | Schaufeln | `Material.CLAY`, mit Schaufel abbaubar | `Material.clay`, Werkzeug „shovel“ |
| Reife Feldfrüchte | Sense, Kama | `CropBlock.isMaxAge` | `BlockCrops` ab Meta 7 |

Die Merkmale stehen statt einer festen Liste, damit Blöcke anderer Mods von selbst dazugehören:

```java
private static boolean isFood(BlockState state)
{
    Material material = state.getMaterial();
    return state.is(Tags.Blocks.ORES) || state.is(BlockTags.LOGS) || material == Material.VEGETABLE
            || material == Material.CLAY && state.is(BlockTags.MINEABLE_WITH_SHOVEL)
            || state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state);
}
```

*Aus [`HungryModifier`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/blob/claude/minecraft-requiem-1.19.2-fixes/src/main/java/net/guerkhd/minecraftrequiem/compat/tconstruct/HungryModifier.java) (1.19.2). Lehm braucht die zweite Bedingung, weil befallener Stein dasselbe Material hat.*

Bis dahin war es ein Weg in mehreren Schritten:

| Version | Hungry |
| --- | --- |
| 1.0.0 (1.7.10) | drei Fähigkeiten je nach Teil: Kopf mit Food Leech, Griff als Snack (Schleichen und Rechtsklick, eine halbe Keule für 5 % Haltbarkeit), Verbindung mit Verstopfung beim Treffer |
| 1.0.1 (1.7.10), 1.1.0 (1.19.2) | eine Fähigkeit für alle Teile, je ein Drittel Chance bei Treffern und abgebauten Erzen |
| 1.4.4 und 1.3.4 | nur noch im Nahkampf, nicht mehr mit Pfeilen oder Explosionen |
| 1.4.8 und 1.3.8 | frisst, wofür das Werkzeug gemacht ist; Erz mit der Axt macht nicht mehr satt |
| 1.3.9 (1.19.2) | Flavor-Text „Gastrolithisch!“ |

Die Rechtsklick-Ernte zählt nur in 1.19.2; die Sense aus dem GTNH-Fork von Tinkers’ erntet in 1.7.10 so, dass die Mod es nicht mitbekommt.

## Erz-Maschinen

Erz-Maschinen holen aus Guerkerz zwei Staub, wie aus Eisen. In 1.7.10 erledigt das bei manchen Mods schon das Ore-Dictionary.

| Mod | 1.7.10 | 1.19.2 |
| --- | --- | --- |
| Mekanism | Anreicherungskammer: Erz zu 2 Staub; Brecher: Barren zu Staub | dasselbe, dazu 3 Rohguerk zu 4 Staub |
| Thermal Expansion | über das Ore-Dictionary | Pulverisierer: Erz zu 2 Staub und 20 % Kies, Rohguerk zu 1,25 Staub, Barren zu Staub |
| Immersive Engineering | über das Ore-Dictionary | Brecher: Erz zu 2 Staub, Rohguerk zu 1 Staub und 33 % einem zweiten, Barren zu Staub |
| Create | gibt es nicht | Brechräder: Erz und Rohguerk zu Staub, dazu Erfahrungsklumpen; Mühlstein: Barren zu Staub |
| IndustrialCraft 2 | Mazerator: Erz zu 2 Staub | nicht eingebunden |
| Ender IO | SAG-Mühle: Erz zu 2 Staub und 15 % Bruchstein | nicht eingebunden |
| Applied Energistics 2 | Mahlstein: Erz zu 1 Staub und 90 % einem zweiten | nicht eingebunden |
| Railcraft | Gesteinsbrecher: Erz zu 2 Staub | nicht eingebunden |

## Thaumcraft 4 (nur 1.7.10)

Alle Gegenstände und Blöcke haben Aspekte und lassen sich scannen, Guerk zum Beispiel als Metallum mit Fames, dem Aspekt des Hungers. Stand-Nutzer können auch Stands und Sheer Heart Attack scannen, und der Höllenofen gibt seit 1.4.0 Bonus-Klumpen wie bei Eisen.

## ProjectE (nur in 1.4.0 und 1.3.0)

Guerkbarren, Rohguerk, Staub und Erz waren für einen Tag 256 EMC wert, wie Eisen. Mit 1.4.1 und 1.3.1 verschwand die Anbindung restlos.

## Andere Mods

- **Lebensbalken** wie Neat und Damage Indicators nennen Stands beim Namen, weil jeder seinen eigenen Entity-Typ hat.
- **Mod-Waffen**, etwa aus Draconic Evolution oder GregTech, zählen bei Highway to Hell mit ihrem echten Schaden.

# Teil 5: Technik

Alles, was den Spielstand ändert, entscheidet der Server. Der Client meldet nur Tastendrücke und zeichnet.

## Netzwerk

Fünf Paketarten reichen für die ganze Mod: zwei für die Tasten `G` und `V`, drei zurück an den Client.

| Paket | Richtung | Inhalt |
| --- | --- | --- |
| `StandC2SPacket`, `AbilityC2SPacket` | zum Server | nur „Taste gedrückt“ |
| `StandDataSyncS2CPacket` | zum Client | alle Stand-Daten des Spielers auf einmal; im Original waren das fünf einzelne Pakete |
| `StandFeedbackS2CPacket` | zum Client | Erwachen und Fehlversuch für das HUD |
| `StandSettingsS2CPacket` | zum Client | Kosten und Sichtbarkeit laut Server |

In 1.19.2 trägt der Kanal eine eigene Versionsnummer, die mit jedem geänderten Paket steigt. Seit 1.3.3 ist es Version 4: Ältere Clients und Server kommen mit neueren nicht mehr zusammen, statt sich falsch zu verstehen. In 1.7.10 vergleicht FML von sich aus die Mod-Versionen.

## Config

Seit 1.1.0 lassen sich alle Einstellungen im Hauptmenü unter Mods ändern. Auf einem fremden Server sperrt der Bildschirm in 1.19.2 seit 1.3.4 alles, was der Server bestimmt.

| Einstellung | Standard | Gilt für |
| --- | --- | --- |
| Kosten je Fähigkeit | siehe Teil 3 | alle, laut Server |
| `abilityCooldown` | 20 Ticks | alle, laut Server |
| `firstBombBlockDamage`, `secondBombBlockDamage` | `NONE`, `BREAK` | alle, laut Server |
| `onlyStandUsersSeeStands` | an | alle, laut Server |
| `standOpacity` | 0,5 | eigener Client |
| `veinsPerChunk`, `veinSize` | 5, 5 | nur 1.7.10, neue Chunks |
| Trank-IDs | 70 bis 76 | nur 1.7.10, nach Neustart |
| `tinkersMaterialId` | 218 | nur 1.7.10, nach Neustart |

Die Dateien heißen `minecraftrequiem-common.toml` und `minecraftrequiem-client.toml` in 1.19.2, `minecraftrequiem-common.cfg` und `gastrolithicguerk-common.cfg` in 1.7.10.

## Was 1.7.10 anders macht

Zwischen beiden Versionen liegen acht Jahre Minecraft. Was es 2014 noch nicht gab, ist ersetzt oder fällt weg.

| 1.19.2 | 1.7.10 |
| --- | --- |
| Tiefenschiefer-Guerkerz | entfällt |
| Rohguerk als Drop, Glück wirkt | das Erz droppt sich selbst |
| Schmelzofen und Ofen | nur Ofen |
| Essbarer Goldblock und Apfel-Rezept | entfällt, der Apfel hat noch sein Vanilla-Rezept |
| Schweben (C-Moon) | eigener Effekt, samt Ausnahme vom Rauswurf wegen Fliegens |
| Leuchten (Highway to Hell) | violette Partikel |
| Auftauchgeräusch des Wärters (D4C) | Netherportal |
| Leuchtfeuer-Geräusch (Weather Report) | Donner |
| Pfeile überstehen Lava | Pfeile verbrennen |
| 30 Level sind 1395 Erfahrungspunkte | 825 Erfahrungspunkte |
| Angriffs-Abklingzeit | gibt es nicht |
| Effekte mit Namen registriert | feste Nummern, in der Config änderbar |
| Rezepte, Beute und Erzadern als Daten | im Code, mit Ore-Dictionary statt Tags |

## Anbindung ohne Abhängigkeit

Keine der Mods braucht eine andere, um zu laufen. Nur beim Kompilieren der 1.19.2 lädt Gradle von selbst Tinkers’ mit herunter: Die Klasse für Hungry erbt von einer Tinkers-Klasse, und die muss der Compiler kennen.

- **1.7.10:** [`ModCompat`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/blob/claude/gastrolithic-guerk-1.7.10/src/main/java/net/guerkhd/gastrolithicguerk/compat/ModCompat.java) lädt jede Anbindung nur, wenn ihre Mod da ist, und spricht sie über IMC-Nachrichten, Reflection und das Ore-Dictionary an. Scheitert eine, steht das im Log, und das Spiel läuft weiter.
- **1.19.2:** Rezepte und Material sind [JSON-Dateien](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-1.19.2-fixes/src/main/resources/data/minecraftrequiem/recipes/compat) mit der Bedingung `forge:mod_loaded`.

## Tests

Seit dem 22.12.2026 werden beide Minecraft-Versionen auf dieselbe Weise geprüft, in drei Stufen. Zu einem neuen Fehler entsteht erst der Test, der an ihm scheitert, dann der Fix.

| Stufe | Wann | Was sie prüft |
| --- | --- | --- |
| GameTests | bei jeder Änderung | die Spielregeln, automatisch auf einem Testserver |
| Startprobe | bei jedem Release | das fertige Jar auf einem normalen Forge-Server, allein und mit den unterstützten Mods |
| Im Spiel | wenn sich etwas Sichtbares ändert | Darstellung und Bedienung, von Hand nach fester Liste |

### GameTests

GameTests spielen kleine Szenen auf einem echten Server nach und vergleichen das Ergebnis, etwa ob ein Stand nach 3605 Ticks noch hinter seinem Nutzer schwebt. `./gradlew runGameTestServer` führt alle aus.

| Mod | Tests |
| --- | --- |
| Minecraft Requiem, 1.19.2 | [34](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-1.19.2-fixes/src/gametest) |
| Kombi-Mod, 1.7.10 | [31](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-combined-1.7.10/src/gametest) |
| Minecraft Requiem, 1.7.10 | [20](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-1.7.10/src/gametest) |
| Gastrolithic Guerk, 1.7.10 | [11](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/gastrolithic-guerk-1.7.10/src/gametest) |

- **Gleiche Namen:** Ein Test heißt in beiden Minecraft-Versionen gleich. Drei gibt es nur in 1.19.2, weil 1.7.10 das Geprüfte nicht kennt: Erz per Datapack, die Versionsprüfung des Netzwerkkanals und die Rechtsklick-Ernte mit der Kama.
- **1.7.10** hat von Haus aus keine GameTests. Dort spielt ein kleiner eigener Nachbau sie ab, alle zugleich in einer flachen Welt und so schnell, wie der Server rechnen kann.
- **Hungry** wird mit dem echten Tinkers’ Construct geprüft. Nur die Tests brauchen es, die Mods selbst nicht.
- **Gegenprobe:** Zehn der 21 Fehler des Originals ließen sich mit den Tests am unveränderten Code nachweisen. In 1.7.10 wurden die alten Fehler probeweise wieder eingebaut, und jeder der damals 28 Tests schlug an.

### Startprobe

[`tools/start_check.sh`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/blob/claude/releases/tools/start_check.sh) startet ein fertiges Jar so, wie Spieler es bekommen. Bestanden ist die Probe, wenn der Server hochfährt, die Mod geladen ist, kein Fehler von ihr im Log steht und der Server sauber wieder herunterfährt.

Alle vier aktuellen Jars haben bestanden, Gastrolithic Guerk am 22.12.2026 und die übrigen am 25.12.2026, allein und mit diesen Mods:

| Jar | Gestartet mit |
| --- | --- |
| Gastrolithic Guerk und Kombi-Mod, 1.7.10 | Tinkers’ Construct, IndustrialCraft 2, Mekanism, Thermal Expansion, Railcraft und Thaumcraft 4; in einem zweiten Lauf Applied Energistics 2 und Ender IO |
| Minecraft Requiem, 1.7.10 | Thaumcraft 4 |
| Minecraft Requiem, 1.19.2 | Tinkers’ Construct, Mekanism, Create, Immersive Engineering und Thermal Expansion |

### Im Spiel

Was nur ein Auge beurteilen kann, wird im Client nach dieser Liste angesehen, in 1.7.10 wie in 1.19.2:

- **Stands:** richtiges Modell und richtiger Skin, hinter dem Nutzer, in der eingestellten Deckkraft und für Spieler ohne Stand unsichtbar
- **HUD:** Kopf, Name und Kosten; graue Keulen bei zu wenig Nahrung, rotes Zittern beim Fehlversuch, der gehaltene Gegenstand bei Highway to Hell
- **Partikel:** ゴ beim Erwachen, Schimmel bei Green Day, Krümel beim Essen des Guerkblocks
- **Three Freeze:** Das Sichtfeld bleibt gleich, gehaltene Tasten bewegen nichts, auch nicht im Wasser, und danach geht alles wieder.
- **Texturen:** Blöcke, Gegenstände, die Rüstung am Körper, geschmolzenes Guerk und die Tinkers-Teile
- **Config:** Der Bildschirm unter Mods öffnet sich, und geänderte Werte wirken.
- **Texte:** Namen und Tooltips auf Deutsch und Englisch

## Bauen und Releases

Wie man die Mods baut, steht in der README jedes Branches. Jede Version hat die Form `x.y.z-<Minecraft-Version>`.

Die fertigen Jars liegen im Branch [`claude/releases`](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/releases) samt Prüfsumme. Auf der [Release-Seite](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/releases) steht von jedem Mod nur die neueste; ein GitHub-Workflow gleicht sie seit dem 18.12.2026 mit dem Branch ab.

# Anhang: Behobene Fehler

Behoben sind die 21 Fehler des Originals und alles, was danach auffiel. Bekannte offene Fehler gibt es derzeit keine.

## Fehler des Originals

Alle 21 steckten in Version 1.0.2 und sind in 1.7.10 seit 1.0.0 und in 1.19.2 seit 1.1.0 behoben. Einzige Ausnahme ist Nummer 7, die 1.7.10 erst mit 1.2.2 (Stands) und 1.4.2 (Kombi) loswurde.

### Server, Daten und Netzwerk

| # | Was schiefging | Warum | Lösung |
| --- | --- | --- | --- |
| 1 | Ein manipulierter Client konnte sich jederzeit einen Stand geben | Der Server führte das Pfeil-Paket ungeprüft aus | Die Pfeile wirken im Item selbst, auf dem Server |
| 2 | Die Erfahrung für den Standpfeil kam nach dem Relog zurück | Sie wurde nur im Client abgezogen | Der Server zieht sie ab |
| 3 | Beim Tod war der Stand weg | Das Clone-Event kopierte die Daten des toten Spielers auf sich selbst | Daten gehen vom alten zum neuen Spieler |
| 4 | Regelmäßige Abläufe liefen doppelt oder unregelmäßig | Keine Prüfung der Tick-Phase, ein Zähler für alle Lebewesen zusammen | Einmal pro Tick und Spieler, nur auf dem Server |
| 5 | Clients mit alter Mod-Version kamen auf den Server | Der Kanal nahm jede Version an | Feste Kanalversion |

### Fähigkeiten

| # | Was schiefging | Warum | Lösung |
| --- | --- | --- | --- |
| 6 | Laufende Mobs krochen in angehaltener Zeit weiter | Sie wurden an ihre jeweils aktuelle Position gesetzt | Die Position beim Start gilt, der Weg wird abgebrochen |
| 7 | The World landete in Wänden und Decken | Ziel war der Punkt auf der Blockfläche | Ziel ist der freie Block davor |
| 8 | King Crimson landete im Angreifer | Der Abstand schrumpfte, wenn der Angreifer nach unten sah | Nur die waagerechte Blickrichtung zählt |
| 9 | Nach dem Tod des Ziels ließ sich keine neue Bombe legen | Die Bombe galt weiter als gelegt | Der Server prüft, ob es sie noch gibt |
| 10 | Bomben blieben nach dem Entferner-Pfeil für immer | Der Pfeil setzte die Bombe nicht zurück | Ohne Killer Queen keine Bombe |
| 11 | Green Days Gift kam verspätet, und beim Auftauchen verschwand auch fremdes Gift | Gift wurde nur gegeben, wenn keines da war, und pauschal entfernt | Es verstärkt sich sofort und beendet nur sich selbst |
| 12 | Magician’s Red brannte nach 30 Minuten, Milch oder Tod wieder | Die Feuerresistenz gab es nur einmal beim Rufen | Sie wird aufgefrischt, solange der Stand da ist |
| 13 | Highway to Hells Schaden verpuffte | Fremde Stands und Sheer Heart Attack zählten als nächstes Ziel | Beide sind ausgenommen |

### Effekte, Rezepte und Config

| # | Was schiefging | Warum | Lösung |
| --- | --- | --- | --- |
| 14 | Verstopfung galt als nützlich | Falsche Kategorie beim Registrieren | Als schädlich registriert |
| 15 | Verstopfte konnten Kuchen essen | Kuchen wird als Block gegessen, nicht als Gegenstand | Der Klick auf den Kuchen ist mitgesperrt |
| 16 | Den Entferner-Pfeil konnte man nicht herstellen, und er verbrauchte sich nicht | Rezept und Verbrauch fehlten | Requiem-Pfeil und Milcheimer, einmal benutzbar |
| 17 | Die Erz-Einstellungen wirkten nicht | Gelesen wurden immer die Standardwerte | Config in 1.7.10, Datapack in 1.19.2 |

### Der Stand als Zombie

| # | Was schiefging | Warum | Lösung |
| --- | --- | --- | --- |
| 18 | Nach drei Minuten stand ein sichtbarer Zombie in Lederrüstung herum | Die Unsichtbarkeit lief nach 3600 Ticks ab | Eigene Stand-Entity |
| 19 | Man konnte neben einem Stand nicht schlafen, Eisengolems griffen ihn an | Für Minecraft war er ein Monster | Eigene Stand-Entity |
| 20 | Nach Relog oder Dimensionswechsel fehlte der Stand | Er wurde ab 50 Blöcken Abstand entfernt und nie neu gerufen | Der Server prüft jeden Tick und ruft ihn neu |
| 21 | Beim Blick nach unten verdeckte der Stand die Sicht | Der Abstand hing an der Neigung des Kopfes, wie bei Nummer 8 | Nur die waagerechte Blickrichtung zählt |

Nebenbei verschwanden Kleinigkeiten: der Dateiname `minecraftrequien`, das HUD über dem F3-Bildschirm, getrennt geschriebene deutsche Namen wie „Guerk Schwert“ und Stand-Namen, die nicht wie in der Serie geschrieben waren („Magicians Red“, „Echos Act 3“).

## Später gefunden

Die neuesten Fixes stehen oben. Ein Strich heißt, dass die Fassung den Fehler nicht hatte; Gastrolithic Guerk (G), Stands (S) und Kombi (K) zählen ihre Versionen getrennt.

| Was schiefging | Lösung | 1.7.10 | 1.19.2 |
| --- | --- | --- | --- |
| Aus Three Freeze konnte man herausspringen oder -schwimmen, und das Sichtfeld wurde kleiner | Spieler behalten ihr Tempo, dafür ignoriert ihr Client die Bewegungstasten | S 1.2.5, K 1.4.9 | 1.3.10 |
| Jeder Treffer auf ein schon eingefrorenes Ziel kostete wieder den vollen Preis | Bezahlt wird nur das Einfrieren | S 1.2.5, K 1.4.9 | 1.3.10 |
| Eingefrorene Schleime hüpften einfach weiter | Sie springen nur noch auf der Stelle | S 1.2.5, K 1.4.9 | – |
| Hungry gab auch für Erz Nahrung, das mit der Axt abgebaut wurde | Das Werkzeug muss für den Block gemacht sein, und er muss etwas fallen lassen | G und K 1.4.8 | 1.3.8 |
| Beim Essen von Erz und Block flogen Krümel fremder Gegenstände | Blocktexturen auch im Item-Atlas, nur für die Krümel | G und K 1.4.6, 1.4.7 | – |
| Hungry und Guerk hatten im Tooltip keine eigene Farbe | Farben eingetragen | – | 1.3.6 |
| Golddurchsetzter Obsidian hielt Explosionen schlecht stand (30 statt 1200) | Sprengfestigkeit wie Obsidian | S 1.2.4, K 1.4.4 | 1.3.5 |
| Highway to Hell traf auch Spieler, die der Server schützt, und Abschüsse zählten für niemanden | Der Nutzer gilt als Verursacher | S 1.2.3, K 1.4.3 | 1.3.4 |
| Food Leech wirkte auch mit Pfeilen, Dornen und Explosionen | Nur noch im Nahkampf | G 1.4.4, K 1.4.3 | 1.3.4 |
| Three Freeze und Bombe schickten jeden Tick Effekt-Pakete | Erneuert wird nur, was fehlt oder halb abgelaufen ist | S 1.2.3, K 1.4.3 | 1.3.4 |
| Der Config-Bildschirm bot auf fremden Servern Einstellungen an, die nichts bewirkten | Sie sind dort gesperrt | – | 1.3.4 |
| Tiefenschiefer-Erz klang wie Stein | Klang und Kartenfarbe von Tiefenschiefer | – | 1.3.4 |
| 1.3.2 änderte ein Paket, ohne die Kanalversion zu erhöhen | Kanalversion 4 | – | 1.3.3 |
| Setzte Verstopfung während einer Mahlzeit ein, endete diese sofort (1.7.10) oder wurde blockiert (1.19.2) | Die Mahlzeit endet normal | G 1.4.3, K 1.4.2 | 1.3.3 |
| Sheer Heart Attack schwebte in der Luft und wurde mit dem Chunk gespeichert | Er fällt zu Boden und wird nicht gespeichert | S 1.2.2, K 1.4.2 | 1.3.3 |
| Das HUD ließ eine Grafikeinstellung (Blending) an, die danach andere Anzeigen traf | Sie wird zurückgesetzt | S 1.2.2, K 1.4.2 | 1.3.3 |
| Killer Queens Taste kostete Nahrung, auch wenn nichts hochging | Kosten nur bei einer Explosion | S 1.2.2, K 1.4.2 | 1.3.2 |
| Das HUD zeigte bei D4C die falschen Kosten, wenn die Nahrung nicht für den Sprung reichte | Es zeigt, was wirklich anfällt | S 1.2.2, K 1.4.2 | 1.3.2 |
| Stands blieben an Wänden hängen | Sie schweben durch Blöcke | S 1.2.2, K 1.4.2 | – |
| Lebensbalken-Mods nannten jeden Stand nur „Stand“ | Eigener Entity-Typ je Stand | S und K 1.2.1 | 1.1.1 |
| Manche Mod-Waffen machten bei Highway to Hell nur 1 Schaden | Echter Schlag mit der Waffe | S und K 1.2.1 | 1.1.1 |
| Highway to Hells Schlag war bei ausgeschaltetem PvP wirkungslos und konnte dem Nutzer Nahrung stehlen | Der Schaden gilt nicht mehr als Angriff des Spielers | S und K 1.2.0 | 1.1.0 |
| Angehaltene Wesen griffen weiter an | Ihre Angriffe werden abgebrochen | S und K 1.1.0 | 1.1.0 |
| Jeder Killer-Queen-Nutzer zündete alle Bomben im Umkreis | Bomben merken sich ihren Besitzer | S und K 1.1.0 | 1.1.0 |
