# Trading Window

Android aplikácia na sledovanie kryptomenových trhov. Umožňuje prezerať živé cenové dáta, spravovať watchlist, archivovať trhy a nastavovať cenové upozornenia na pozadí.

## Screenshots

<p align="center">
  <img src="dokumentacia/pdf_images/1.png" width="23%" />
  <img src="dokumentacia/pdf_images/2.png" width="23%" />
  <img src="dokumentacia/pdf_images/3.png" width="23%" />
  <img src="dokumentacia/pdf_images/4.png" width="23%" />
</p>

<p align="center">
  <img src="dokumentacia/pdf_images/5.png" width="23%" />
  <img src="dokumentacia/pdf_images/6.png" width="23%" />
  <img src="dokumentacia/pdf_images/7.png" width="23%" />
  <img src="dokumentacia/pdf_images/8.png" width="23%" />
</p>

<p align="center">
  <img src="dokumentacia/pdf_images/9.png" width="23%" />
</p>

## Požiadavky

- **Android Studio** Ladybug (2024.2) alebo novší
- **JDK 11** alebo novší
- **Android SDK** — compileSdk 36, minSdk 24 (Android 7.0+)
- Internet pripojenie (API: CoinGecko)

## Spustenie projektu

1. Naklonuj repozitár:
   ```bash
   git clone https://github.com/xuradnik/Trading_Window.git
   cd Trading_Window
   ```

2. Otvor projekt v Android Studio:
   `File → Open` → vyber koreňový priečinok projektu

3. Počkaj kým Gradle stiahne všetky závislosti (prvé spustenie môže trvať dlhšie)

4. Spusti na emulátore alebo fyzickom zariadení:
   - Klikni na zelené tlačidlo **Run** (▶) alebo `Shift+F10`
   - Zariadenie musí mať Android 7.0 (API 24) alebo vyšší

### Build z príkazového riadku

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Spustenie testov
./gradlew test
```

Výsledný APK sa nachádza v `app/build/outputs/apk/debug/app-debug.apk`.

## Tech stack

- **Kotlin** + **Jetpack Compose** — UI
- **Room** — lokálna databáza (watchlist, archív, alertov)
- **Retrofit** + **OkHttp** — sieťová vrstva (CoinGecko API)
- **WorkManager** — cenové upozornenia na pozadí
- **Navigation Compose** — navigácia medzi obrazovkami
- **ViewModel** + **Kotlin Flow** — state management
