# Location Simulation Lab

Proiect Android minimal pentru testarea internă a unei aplicații care consumă coordonate simulate.

## Ce include

- suprafață de simulare cu selecție Start / Finish;
- deplasare internă între puncte;
- orbită vizuală de 20 m în jurul punctului Finish;
- control de viteză și butoane Start / Stop / Reset.

## Limită intenționată

Aplicația nu cere permisiuni de locație, nu implementează `MockLocationProvider`, nu pornește serviciu foreground și nu injectează coordonate în Android sau în alte aplicații. Este un simulator vizual și de logică pentru propria aplicație.

## Build

```bash
./gradlew assembleDebug
```

APK-ul rezultat va fi în `app/build/outputs/apk/debug/app-debug.apk`.
