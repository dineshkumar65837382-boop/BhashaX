BHASHAX - Offline Translator (Android project)

Features:
- Google ML Kit on-device translation
- Hindi, English and additional supported languages
- First-time language model download, then offline translation
- Copy translation
- Android 6.0+ (minSdk 23)

IMPORTANT:
This ZIP is Android source code, NOT an APK. This environment does not have the Android SDK/Gradle build setup needed to compile and sign an APK directly.
A cloud build workflow is included at .github/workflows/build-apk.yml. Upload this project to a GitHub repository, open Actions, run "Build BhashaX APK", then download the BhashaX-debug-apk artifact and install app-debug.apk on your Android phone.
The first model download requires internet. Once downloaded, translation for that language pair works offline.
