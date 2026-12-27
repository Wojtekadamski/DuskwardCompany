# Duskward Company
**Kronika Trzynastej Godziny** • fabularny taktyczny RPG roguelike na Androida.

Od trzynastu lat nie wschodzi słońce. Dzwon Godzin wymazuje wspomnienia. W ostatnim mieście ktoś odnajduje podpis zmarłego kapitana. Poprowadź trzyosobową kompanię przez szlak i dokonaj wyborów, których następstwa poznasz w kolejnych wyprawach.

## Obecna alpha 0.2.1
- 24 oryginalnych bohaterów, 12 dostępnych na początku i 12 odblokowywanych przez historię oraz reputację. Każdy ma własną przeszłość, dwie umiejętności, pasywkę i statystyki.
- Trzy osoby w drużynie, naprzemienne akcje gracza i przeciwnika; dwóch kolejnych akcji nie może wykonać ten sam bohater, chyba że jest jedynym ocalałym.
- Trzech zleceniodawców w mieście, 13 kontraktów (cztery główne, siedem pobocznych i dwa powtarzalne), decyzje na szlaku, konsekwencje i dwa zakończenia.
- Zdrowie, stres, krwawienie, trucizna, ogłuszenie, osłona, permanentna śmierć, XP i awanse.
- Pięć slotów wyposażenia, cztery poziomy rzadkości, losowy łup, sklep, sprzedaż, kuźnia (+1–+3), odpoczynek.
- Kronika kampanii, rozbudowane dialogi NPC, 24 osobiste historie z trwałymi wyborami i skutki wcześniejszych decyzji w późniejszych starciach.
- Lokalny zapis po każdej akcji, wznawianie walki oraz odczyt zapisów z 0.1.
- Ilustrowane nocne miasto, klikalne budynki, arena walki, 24 grafiki bohaterów, 6 przeciwników, ikony ekwipunku i efekty trafień. [Oprawa graficzna](docs/ART.md).
- Obsługa dotyku i podstawowa nawigacja D-padem / A / B. Kontroler fizyczny nie był jeszcze testowany.

[Zarys historii i świata](docs/STORY.md).

## Uruchomienie
Otwórz główny katalog projektu w Android Studio (JDK 17, Android SDK 35). Synchronizuj Gradle, wybierz konfigurację `app`, podłącz telefon lub tablet i uruchom aplikację. Wersja debug ma osobny pakiet `pl.duskward.company.debug`.
```bash
./scripts/test-core.sh
./gradlew :app:assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions buduje i testuje wersje debug. Podpisane wydania publiczne są dostępne na [Releases](https://github.com/Wojtekadamski/DuskwardCompany/releases). W menu gry istnieje sprawdzanie aktualizacji; instalację APK potwierdza użytkownik.

## Kierunek rozwoju
Rozszerzenie wątków, wydarzeń i konsekwencji, większa różnorodność przeciwników i bossów, animacje i interfejs, testy balansu, osobiste wątki bohaterów i dalszy rozwój ekwipunku. To grywalny prototyp, nie ukończona gra.


