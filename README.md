# Beležke 📝

Aplikacija **Beležke** je šolski projekt pri predmetu **Mobilne aplikacije** na Elektrotehniški in računalniški šoli Nova Gorica. 
Namenjena je preprostejšemu in preglednejšemu organiziranju osebnih, šolskih in idejnih zapisov na mobilnih napravah Android.

---

## 🌟 Glavne funkcionalnosti

- **Kategorizacija zapiskov:** Razvrščanje zapiskov v 3 kategorije (*Šola*, *Osebno*, *Ideje*) ali prikaz vseh zapiskov skupaj.
- **Shranjevanje podatkov:** Samodejno shranjevanje v notranji pomnilnik telefona (`zapiski.json`) v JSON formatu (podatki se ne izgubijo ob zaprtju aplikacije ali ponovnem zagonu).
- **Napredno dodajanje in urejanje:**
  - Barvanje zapiskov s 6 pastelno-materialnimi barvami.
  - Pripenjanje pomembnih zapiskov na vrh seznama (📌).
  - Štetje besed, znakov in datum zadnje spremembe v realnem času.
  - Avtomatsko zaznavanje neshranjenih sprememb z opozorilnim dialogom.
- **Uporabniške operacije nad zapiski (Dolg klik):**
  - Urejanje, pripenjanje/odpenjanje, hitra sprememba barve, podvajanje zapiska, deljenje vsebine (ACTION_SEND), kopiranje besedila v odložišče in izbris.
- **Iskanje in razvrščanje:**
  - Iskanje med tipkanjem po naslovu in besedilu (SearchView).
  - Razvrščanje: Najnovejši najprej, Najstarejši najprej, Po naslovu (A–Ž z ustreznim razvrščanjem slovenskih črk Č, Š, Ž).
- **Prilagodljiv prikaz:**
  - Preklop med mrežnim prikazom (Grid - 2 stolpca) in seznamom (List).
  - Značke (Badges) na zavihkih z prikazom števila zapiskov.
- **Orodja in statistika:**
  - Prikaz podrobne statistike zapiskov (skupno število, po kategorijah, število besed, najdaljši zapisek).
  - Izvoz vseh zapiskov v enotno besedilno datoteko/sporočilo.
- **Moderni UI/UX:**
  - Popolna podpora za svetli in temni način (DayNight tema).
  - Edge-to-Edge prilagoditev za sistemske vrstice in tipkovnico.
  - Pravilni slovenski skloni (1 zapisek, 2 zapiska, 3 zapiski, 5 zapiskov).

---

## 🛠️ Uporabljene tehnologije in knjižnice

- **Jezik:** Java 11 (Čista Java brez Kotlina ali Jetpack Compose)
- **Komponente Android SDK:**
  - `AppCompatActivity`, `Fragment`, `ViewPager2`, `TabLayout`, `RecyclerView`, `DrawerLayout`, `NavigationView`, `ConstraintLayout`
  - `MaterialCardView`, `ExtendedFloatingActionButton`, `ChipGroup`, `MaterialAlertDialogBuilder`, `Snackbar`, `Toast`, `SearchView`
  - `OnBackPressedDispatcher`, `ActivityResultLauncher` (`registerForActivityResult`)
- **Shranjevanje:** `openFileOutput` / `openFileInput`, `SharedPreferences`, `org.json` (`JSONArray`, `JSONObject`)

---

## 📁 Struktura projekta

```
app/src/main/
├── AndroidManifest.xml
├── java/com/maj/belezke/
│   ├── Note.java               # Model zapiska in pretvorbe JSON
│   ├── NoteStorage.java        # Upravljanje z datoteko zapiski.json
│   ├── MainActivity.java       # Glavno okno z zavihki in stranskim menijem
│   ├── TabsPagerAdapter.java   # Adapter za ViewPager2
│   ├── NotesFragment.java      # Fragment posameznega zavihka z RecyclerView
│   ├── NotesAdapter.java       # Adapter za kartice zapiskov
│   └── EditNoteActivity.java   # Urejevalnik za dodajanje/urejanje zapiska
└── res/
    ├── layout/                 # activity_main, activity_edit_note, fragment_notes, item_note, nav_header
    ├── menu/                   # main_menu, drawer_menu, context_menu, edit_menu
    ├── drawable/               # Vektorske ikone in obliki ozadij
    ├── color/                  # tab_ikona (selector)
    ├── values/                 # colors.xml, themes.xml, strings.xml
    └── values-night/           # colors.xml za temni način
```

---

## 🚀 Navodila za zagon v Android Studiu

1. Odpri Android Studio in izberi **Open** ter izberi mapo projekta.
2. Počakaj, da Gradle zaključi sinhronizacijo (Gradle Sync).
3. Poveži mobilno napravo ali zaženi Android Virtual Device (EMULATOR) z API 24 (Android 7.0) ali novejšim.
4. Klikni gumb **Run 'app'** (zeleni trikotnik ali `Shift + F10`).

---

## 📦 Kako zgenerirati APK datoteko

1. V Android Studiu izberi v zgornjem meniju:
   `Build` -> `Generate App Bundles or APKs` -> `Generate APKs`.
2. Ko se gradnja zaključi, se v spodnjem desnem kotu pojavi obvestilo. Klikni **locate**, da odpreš mapo z datoteko `app-debug.apk`.
3. Datoteko `app-debug.apk` prenesi na telefon in jo namesti.

---

## 📱 Zaslonske slike (Screenshots)

| Glavni zaslon (Seznam) | Mrežni prikaz (Grid) | Urejevalnik zapiska | Meni & Statistika |
|:----------------------:|:--------------------:|:-------------------:|:-----------------:|
| ![Glavni zaslon](screenshots/glavni.png) | ![Mrežni prikaz](screenshots/mreza.png) | ![Urejevalnik](screenshots/urejevalnik.png) | ![Meni](screenshots/meni.png) |

---

**Avtor:** Maj  
**Šola:** Elektrotehniška in računalniška šola Nova Gorica  
**Predmet:** Mobilne aplikacije  
**Šolsko leto:** 2024/2025  
