# Rush Hour NxM

Konzolos, körökre osztott **Rush Hour NxM** játék Java nyelven, Maven build rendszerrel.

## Játékmenet és szabályok
- A tábla mérete $N \times M$ (alapértelmezetten $6 \times 12$).
- **Humán játékos (`A`):** célja eljuttatni az `A` azonosítójú céljárművet a humán kijárathoz.
- **Gépi ellenfél (`B`):** célja eljuttatni a `B` azonosítójú céljárművet a gépi kijárathoz.
- A járművek csak saját orientációjuk (`HORIZONTAL` / `VERTICAL`) mentén mozoghatnak, más járműveket nem ugorhatnak át, és nem hagyhatják el a táblát.
- A humán játékos győzelmeit a program **H2 relációs adatbázisban** rögzíti, és ranglistát (`scores`) vezet.

## Elérhető parancsok
- `<jármű> <lépés>` – Jármű mozgatása (pl. `A 2`, `1 -1`)
- `save <fájlnév>` – Aktuális pályaállás mentése szövegfájlba
- `load <fájlnév>` – Pálya betöltése szövegfájlból
- `scores` – High Score ranglista megjelenítése
- `help` – Súgó megjelenítése
- `exit` – Kilépés a játékból

## Architektúra és technológiák
- `hu.nye.progtech.rushhour.model` – Immutábilis modell osztályok (`Board`, `Vehicle`, `Move`, `Coordinate`, `Orientation`)
- `hu.nye.progtech.rushhour.service` – Üzleti logika, szabálymotor, gépi játékos és játékvezérlés (`GameService`, `AiPlayerService`, `Game`)
- `hu.nye.progtech.rushhour.persistence` – Fájlkezelés és H2 JDBC adatbázis-réteg (`BoardFileRepository`, `ScoreRepository`)
- `hu.nye.progtech.rushhour.ui` – Konzolos megjelenítés és bemenetkezelés (`ConsoleUI`)
- **Technológiák:** Java 21, Maven, H2 Database, SLF4J + Logback, JUnit 5, Mockito

## Fordítás, tesztelés és futtatás (Maven)
```bash
mvn clean test
mvn exec:java -Dexec.mainClass="hu.nye.progtech.rushhour.Main"