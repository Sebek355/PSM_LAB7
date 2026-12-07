# Aplikacja Pogodowa (OpenWeatherMap API)

Dwuekranowa aplikacja mobilna na system Android napisana w języku **Kotlin** z wykorzystaniem **Jetpack Compose**, pobierająca aktualne dane pogodowe z zewnętrznego serwisu REST API (**OpenWeatherMap**).

## Funkcjonalności

* **Wyszukiwanie pogody dla wybranego miasta:** Obsługa nazw zawierających polskie znaki oraz spacje dzięki kodowaniu parametrów adresu (`URLEncoder`).
* **Asynchroniczna komunikacja sieciowa:** Wykonywanie żądań HTTP/HTTPS na wątku roboczym (`Dispatchers.IO`) za pomocą `HttpURLConnection` z ustawionymi limitami czasu (`connectTimeout`, `readTimeout`) oraz parsowanie odpowiedzi JSON (`JSONObject`).
* **Komunikacja między ekranami (`ActivityResultContracts`):** Przekazywanie nazwy miasta do ekranu szczegółów (`WeatherActivity`) oraz automatyczny powrót do ekranu głównego (`MainActivity`) z opisem przyczyny w przypadku wystąpienia błędu.
* **Pełna obsługa błędów:** Rozróżnianie kodów odpowiedzi serwera oraz wyjątków sieciowych (brak miasta `HTTP 404`, błąd klucza API `HTTP 401`, brak połączenia z internetem, przekroczenie czasu oczekiwania, nieprawidłowy format odpowiedzi).
* **Trwały zapis ostatniego poprawnego miasta (`SharedPreferences`):** Zapamiętywanie nazwy miejscowości wyłącznie po udanym pobraniu danych — błędne zapytania (literówki) nie nadpisują zapisanej wartości.
* **Bezpieczne przechowywanie klucza API:** Przechowywanie klucza w pliku `local.properties` (wykluczonym w `.gitignore`) i udostępnianie go w kodzie przez `BuildConfig`.

## Zrzuty ekranu

| Ekran główny (`MainActivity`) | Szczegóły pogody (`WeatherActivity`) |
| :---: | :---: |
| ![Ekran główny](screenshots/1_2.png) | ![Szczegóły pogody](screenshots/2_2.png) |

| Obsługa błędnej nazwy miasta (`HTTP 404`) | Obsługa braku połączenia z siecią |
| :---: | :---: |
| ![Błędna nazwa miasta](screenshots/3_2.png) | ![Brak internetu](screenshots/4_2.png) |

## Technologie i architektura

* **Język:** Kotlin
* **Interfejs użytkownika:** Jetpack Compose (Material 3)
* **Współbieżność:** Kotlin Coroutines (`Dispatchers.IO`, `LaunchedEffect`)
* **Sieć i parsowanie:** `HttpURLConnection`, `URLEncoder`, `org.json.JSONObject`
* **Nawigacja i stan:** `ActivityResultContracts.StartActivityForResult`, `rememberSaveable`, `SharedPreferences`
* **API:** [OpenWeatherMap Current Weather Data API](https://openweathermap.org/current)

## Konfiguracja i uruchomienie

1. Sklonuj repozytorium:
   ```bash
   git clone <adres-repozytorium>
