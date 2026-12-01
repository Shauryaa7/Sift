<div align="center">
  <img src="app/ChatGPT%20Image%20Nov%2030,%202026,%2005_43_38%20PM.png" alt="Sift app banner" width="100%" />
</div>

<div align="center">

# 🌿 Sift

*Your screenshots, finally organized.*

A privacy-focused Android screenshot manager that organizes screenshots and makes them searchable using on-device OCR.

The launcher artwork was AI-generated and adapted into Android launcher assets.

[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-34A853?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

</div>

---

## 🪴 About Sift

Sift is an Android application designed to make managing screenshots easier. It automatically detects screenshots, extracts text locally using OCR, and lets you search through your screenshot collection.

Instead of scrolling endlessly through your gallery, Sift helps you find the screenshots you need.

## ✨ Features

- **Automatic Screenshot Detection** – Detects screenshots saved by other apps.
- **On-Device OCR** – Extracts text from screenshots using Google ML Kit.
- **Full-Text Search** – Find screenshots using text recognized from their contents.
- **Local Organization** – Organize and manage screenshots directly on your device.
- **Favorites** – Save important screenshots for quick access.
- **Filtering and Sorting** – Browse screenshots more efficiently.
- **Screenshot Viewer** – View screenshots in full screen.
- **Privacy-Focused** – Screenshot recognition and organization are designed to run locally on your device.

## 🛠️ Tech Stack

| Category | Technologies |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Platform | Android |
| Database | Room, SQLite |
| OCR | Google ML Kit Text Recognition |
| Background Tasks | WorkManager |
| Image Loading | Coil |
| Build System | Gradle |
| Version Control | Git, GitHub |

## 📸 Screenshots

<!-- Add actual Sift application screenshots here -->

*Screenshots coming soon.*

## 📥 Installation

No downloadable APK release has been published yet. When one is available, it will be listed in the [Releases](../../releases) section.

**Requirements:** Android 8.0 (API 26) or later.

### Build from source

1. Clone this repository and open it in Android Studio, or use the Gradle wrapper from the project root.
2. Install the Android SDK platform required by the project (API 37) if it is not already installed.
3. Use JDK 25. The committed Gradle daemon configuration requests JDK 25, and the Gradle wrapper downloads the configured Gradle distribution.
4. Build a debug APK with `./gradlew :app:assembleDebug` on macOS/Linux or `gradlew.bat :app:assembleDebug` on Windows.
5. Find the APK at `app/build/outputs/apk/debug/app-debug.apk` and install it on an Android device.

## 🚀 Usage

1. Install and launch Sift on your Android device.
2. Grant full photo-library access for Sift's current library-wide indexing and background screenshot detection. On Android 14 and later, selected-photo-only access is not sufficient for this workflow.
3. Take screenshots as you normally would.
4. Sift detects new screenshots and processes them locally.
5. Browse your screenshot collection in the gallery.
6. Use search to find screenshots through their recognized text.
7. Mark important screenshots as favorites and use filters to organize your collection.

## 🔒 Privacy

Sift is designed around local screenshot management.

- Screenshot organization and OCR are performed on-device.
- Screenshot contents are not intentionally uploaded to an external server by Sift.
- The application uses Google ML Kit, whose SDK may communicate with Google for service updates and performance metrics.

See [Google ML Kit Terms](https://developers.google.com/ml-kit/terms) for further details.

## 🤝 Contributing

Contributions, suggestions and bug reports are welcome!

If you would like to contribute:

1. Fork the repository.
2. Create a new branch for your changes.
3. Make your changes and test them.
4. Submit a pull request with a clear description of your changes.

For major changes, please open an issue first to discuss what you would like to improve.

Please ensure that contributions respect Sift's privacy-focused approach and do not introduce unnecessary external processing of screenshot contents.

## 📄 License

This project is licensed under the **Apache License 2.0**. See the [LICENSE](LICENSE) file for details.

## 🌻 Author

**Shaurya**

[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Shauryaa7)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/shauryaa21/)
[![Email](https://img.shields.io/badge/Email-EA4335?style=for-the-badge&logo=gmail&logoColor=white)](mailto:shaurya7op@gmail.com)

---

<div align="center">

**Made with care 🌿**

</div>
