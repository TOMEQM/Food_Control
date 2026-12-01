# Food Control - Aplikacja do zarządzania żywnością, datami ważności i przepisami

Food Control to natywna aplikacja na system Android stworzona w języku Kotlin z wykorzystaniem frameworka Jetpack Compose (Material 3). Aplikacja ułatwia zarządzanie domową spiżarnią, zapobiega marnowaniu żywności poprzez powiadomienia o kończących się terminach ważności oraz sugeruje dopasowane przepisy kulinarne.

---

## Kluczowe funkcjonalności

* **Zarządzanie spiżarnią**:
  - Dodawanie, edytowanie i usuwanie produktów spożywczych.
  - Wybór daty ważności za pomocą natywnego kalendarza `DatePickerDialog`.
  - Wskaźniki wizualne dla produktów przeterminowanych lub z bliskim terminem ważności (≤ 3 dni).

* **Skaner kodów kreskowych**:
  - Skanowanie opakowań produktów z użyciem Google Code Scanner API.
  - Automatyczne pobieranie nazwy produktu w tle z bazy Open Food Facts API.

* **System powiadomień**:
  - Sprawdzanie terminów w tle za pomocą WorkManager w cyklu raz na dobę.
  - Jednorazowe alerty wysyłane na 3 dni przed upływem terminu oraz po jego przekroczeniu.
  - Otwieranie aplikacji po kliknięciu powiadomienia (`PendingIntent`).

* **Sugerowane przepisy i własna książka kucharska**:
  - Algorytm faworyzujący dania zawierające produkty o krótkim terminie ważności.
  - Wbudowana baza gotowych przepisów z czasem przygotowania.
  - Tworzenie własnych przepisów z dynamiczną listą składników (nazwa, ilość `Double`, jednostka) i instrukcją do 2000 znaków.
  - Wyszukiwanie przepisów w internecie jednym kliknięciem (`Intent.ACTION_VIEW`).

---

## Stos technologiczny

| Kategoria | Wykorzystane technologie |
| :--- | :--- |
| **Język i platforma** | Kotlin 2.1.10, Android SDK (minSdk: 26, targetSdk: 37) |
| **Interfejs użytkownika (UI)** | Jetpack Compose, Material Design 3, Material Icons Extended |
| **Architektura** | MVVM (Model-View-ViewModel), StateFlow, Coroutines, Repository Pattern |
| **Baza danych** | Room Database 2.8.5 (SQLite ORM), TypeConverters (JSON / LocalDate) |
| **Zadania w tle** | WorkManager 2.10.0, NotificationCompat, PendingIntent |
| **Skaner i API** | Google Play Services Code Scanner 16.1.0, Open Food Facts REST API |
| **Testy** | JUnit4, Kotlin Coroutines Test, Room In-Memory Testing |

---

## Architektura projektu

Projekt opiera się na 5 współzależnych modułach:
1. **Moduł UI (Prezentacji)**: `MainActivity.kt`, `ProductScreen`, `RecipeScreen`.
2. **Moduł Logiki (ViewModel)**: `ProductViewModel.kt` z reaktywnym stanem `StateFlow`.
3. **Moduł Danych (Room)**: `AppDatabase.kt`, `ProductDao`, `RecipeDao`, `Converters`.
4. **Moduł Powiadomień**: `ExpirationWorker.kt`, `NotificationHelper.kt`.
5. **Moduł Skanera i Sieci**: `BarcodeScannerHelper.kt`, `RecipeRepository.kt`.

---

## Jak uruchomić projekt?

### Wymagania wstępne
* Android Studio (Jellyfish, Koala, Ladybug lub nowsze).
* JDK 17 lub JDK 21.
* Urządzenie z systemem Android 8.0 (API 26) lub nowszym (lub emulator).

### Krok po kroku
1. Sklonuj repozytorium:
   ```bash
   git clone https://github.com/twoj-login/Food-Control.git
   ```
2. Otwórz projekt w Android Studio.
3. Odczekaj na zakończenie synchronizacji Gradle.
4. Uruchom aplikację na emulatorze lub fizycznym telefonie.

---

## Uruchamianie testów jednostkowych

Aplikacja posiada pakiet automatycznych testów jednostkowych i bazy danych. Aby je uruchomić z poziomu terminala:

```bash
./gradlew testDebugUnitTest
```

---

## Licencja
Projekt udostępniany na licencji **GNU GPLv3**.


