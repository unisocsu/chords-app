# Chords App – אקורדים ונגן לאנדרואיד

אפליקציית Android בג'אווה (פרויקט `com.chords.app`, `minSdk 19`, `targetSdk 34`) להצגת אקורדים של שירים, ניגון לפי אקורדים וזיהוי אקורדים חי מהמיקרופון.

## מסכים ראשיים

| מסך | תפקיד |
|---|---|
| `MainActivity` | בחירת קובץ שמע מסייר הקבצים, כניסה לספריית המדיה או לחיפוש שירים ברשת |
| `MediaLibraryActivity` | עיון בספריית המוזיקה של המכשיר (אמנים, אלבומים, חיפוש) |
| `WebSearchActivity` | דפדפן פנימי (WebView) לחיפוש שירים |
| `PlayerActivity` | הצגת השיר והאקורדים, גלילה אוטומטית לפי קצב, סנכרון קולי, טרנספוזיציה (Transpose ±), שינוי מהירות נגינה וניגון השמע |
| `JamModeActivity` | "מצב גאם חי" – האזנה למיקרופון (`AudioRecord`, 16kHz) וזיהוי אקורדים בזמן אמת |

## יכולות נוספות

- מנוע זיהוי אקורדים מקומי ב-C++ (`chord_recognizer.cpp`, `FileChordsAnalyzer`, `RealtimeChordsAnalyzer`, `FileLyricsAnalyzer`) עם ספריית KissFFT
- הערכת זמן ניתוח (`AnalysisTimeEstimator`), זיהוי יכולות מכשיר (`DeviceCapabilityDetector`)
- שמירה/טעינה של שירים כ-JSON וייצוא/ייבוא חבילות שיר כ-ZIP (`SongZipExporter`, `SongZipLoader`, `JsonSongSerializer`, `JsonSongParser`)
- טרנספוזיציה של אקורדים (`ChordTransposer`) וניהול נגינה (`SongPlaybackManager`)

## בנייה

- `Actions → Android Build & Package APK` – בונה `app-debug.apk` ומעלה אותו כ-Artifact (`ChordsApp-Debug-APK`).
- `Actions → Fetch Native Libraries` – מוריד ומעלה לריפו את ספריות המקור `KissFFT` ו-`whisper.cpp` אל `app/src/main/cpp/third_party/`.

לבנייה מקומית: פתחו ב-Android Studio עם NDK ו-CMake 3.22.1 (מוגדר ב-`app/build.gradle`).
