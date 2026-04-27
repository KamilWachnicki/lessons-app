# Dokumentacja Projektu "Lessons"

Projekt "Lessons" to aplikacja mobilna na system Android służąca do przeglądania planu lekcji. Aplikacja umożliwia logowanie, pobieranie danych z serwera, cachowanie ich lokalnie oraz przeglądanie planu na poszczególne dni tygodnia.

## Architektura

Aplikacja została zbudowana zgodnie z zasadami **Clean Architecture** oraz wzorcem **MVVM (Model-View-ViewModel)**. Wykorzystuje nowoczesne biblioteki Androidowe:
- **Jetpack Compose**: UI deklaratywny.
- **Hilt (Dagger)**: Wstrzykiwanie zależności.
- **Retrofit & OkHttp**: Komunikacja sieciowa.
- **Room**: Lokalna baza danych SQL.
- **DataStore**: Przechowywanie prostych danych (poświadczenia).
- **Coroutines & Flow**: Programowanie asynchroniczne i reaktywne strumienie danych.

## Opis Plików Projektu

### Główne Pliki Aplikacji
- `LessonApplication.kt`: Klasa bazowa aplikacji, wymagana przez Hilt do generowania kodu wstrzykiwania zależności.
- `MainActivity.kt`: Główna i jedyna aktywność aplikacji. Odpowiada za wyświetlanie odpowiedniego ekranu (Logowanie lub Plan Lekcji) w zależności od stanu uwierzytelnienia.
- `MainViewModel.kt`: ViewModel zarządzający globalnym stanem aplikacji, m.in. sprawdzaniem czy użytkownik jest zalogowany przy starcie.

### Warstwa Danych (Data)
- **Modele (`data/TimetableModels.kt`)**: Definiują struktury danych używane w warstwie UI, takie jak `Lesson` (Lekcja), `LessonStatus` (Status lekcji: normalna, odwołana, itp.) oraz `Timetable` (cały plan).
- **Lokalna Baza Danych (`data/local/`)**:
    - `TimetableEntities.kt`: Definicje tabel bazy danych Room.
    - `TimetableDaos.kt`: Interfejsy dostępu do danych (DAO) dla lekcji i metadanych planu.
    - `TimetableDatabase.kt`: Główna klasa bazy danych Room.
    - `CredentialDatastore.kt`: Obsługa Jetpack DataStore do bezpiecznego przechowywania loginu i hasła.
- **Komunikacja Zdalna (`data/remote/`)**:
    - `TimetableApi.kt`: Interfejs Retrofit definiujący endpointy API (np. pobieranie planu).
    - `dto/`: Obiekty transferu danych (DTO) odzwierciedlające strukturę JSON z serwera.
- **Repozytorium (`data/repository/`)**:
    - `TimetableRepository.kt`: Interfejs definiujący źródło prawdy dla danych.
    - `TimetableRepositoryImpl.kt`: Implementacja repozytorium, która decyduje, czy pobrać dane z sieci, czy z lokalnej bazy danych.

### Wstrzykiwanie Zależności (DI)
- `AppModule.kt`: Zawiera moduły Hilt (`NetworkModule`, `DatabaseModule`, `RepositoryModule`), które instruują framework, jak tworzyć instancje takich klas jak Retrofit, Room czy Repozytorium.

### Interfejs Użytkownika (UI)
- **Ekran Logowania (`ui/login/`)**:
    - `LoginScreen.kt`: Komponenty Compose budujące formularz logowania.
    - `LoginViewModel.kt`: Obsługa logiki logowania i walidacji pól.
- **Ekran Planu Lekcji (`ui/timetable/`)**:
    - `TimetableScreen.kt`: Główny ekran wyświetlający lekcje. Wykorzystuje animacje przejść między dniami.
    - `DaySelector.kt`: Komponent do wyboru dnia tygodnia (Poniedziałek - Piątek).
    - `LessonCard.kt`: Karta wyświetlająca szczegóły pojedynczej lekcji (przedmiot, sala, nauczyciel, czas).
    - `TimetableViewModel.kt`: Zarządza pobieraniem i odświeżaniem planu lekcji.
- **Motyw (`ui/theme/`)**:
    - `Color.kt`, `Theme.kt`: Definicje kolorów i motywu graficznego aplikacji (Material Design 3).

## Funkcjonalności
1. **Logowanie**: Użytkownik podaje dane, które są weryfikowane przez serwer.
2. **Offline First**: Pobrany plan jest zapisywany w bazie Room, co pozwala na jego przeglądanie bez dostępu do Internetu.
3. **Automatyczne Odświeżanie**: Aplikacja sprawdza, czy dane są starsze niż godzinę i w razie potrzeby próbuje je odświeżyć w tle.
4. **Obsługa Zmian w Planie**: System rozpoznaje lekcje odwołane, zastępstwa oraz przesunięcia.

---
*Dokumentacja wygenerowana automatycznie.*
