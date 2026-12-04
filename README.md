# Location Simulation Lab

Proiect Android minimal pentru testarea internă a unei aplicații care consumă coordonate simulate.

## Ce include

- hartă satelitară Esri afișată în WebView;
- selecție Start / Finish pe coordonate reale;
- routing rutier real prin OSRM, cu geometrie GeoJSON, distanță și ETA;
- deplasare internă pe traseul rutat;
- orbită vizuală de 20 m în jurul punctului Finish;
- control de viteză și butoane Start / Stop / Reset.

## Limită intenționată

Aplicația nu cere permisiuni de locație, nu implementează `MockLocationProvider`, nu pornește serviciu foreground și nu injectează coordonate în Android sau în alte aplicații. Este un simulator vizual și de logică pentru propria aplicație. Harta satelitară folosește Esri World Imagery, iar routing-ul folosește endpoint-ul public OSRM; pentru producție trebuie configurate furnizori și limite de utilizare proprii.

## Build

```bash
./gradlew assembleDebug
```

APK-ul rezultat va fi în `app/build/outputs/apk/debug/app-debug.apk`.

## Deschidere în Android Studio

Deschide folderul proiectului, nu fișierul APK:

`/home/sebi/Documents/Codex/2026-12-04/yo-x20`

În Android Studio alege **Open**, selectează acest folder și lasă Gradle Sync să se finalizeze. Aplicația este un simulator intern; harta satelitară și OSRM au nevoie de internet pe dispozitiv.
