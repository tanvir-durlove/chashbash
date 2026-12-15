# চাষবাস (Chashbash)

বাংলাদেশের নতুন কৃষি উদ্যোক্তাদের জন্য planning, visual training ও step-by-step tracking Android app।

শিক্ষিত তরুণদের মধ্যে যারা নতুন করে কৃষি বা খামারভিত্তিক উদ্যোগ শুরু করতে চান, তাদের জন্য চাষবাস একটি planning ও decision-making সহকারী:

**User-এর অবস্থা → Analysis → সম্ভাব্য option-এর তুলনা → Suggestion → Step-by-step visual training → Progress tracking → রোগের ক্ষেত্রে নিরাপদ সহায়তা**

## অবস্থা

Initial Android scaffold তৈরি হয়েছে। Planning engine, visual training, tracking ও disease-triage feature ধাপে ধাপে যোগ হবে। Target: জানুয়ারি ২০২৭-এর মধ্যে MVP, প্রথমে APK দিয়ে test।

## Technical ভিত্তি

- **Android:** Kotlin + Jetpack Compose (native), Material 3
- **Package name:** `com.tanvir.chashbash` (আপাতত; পরে বদলানো যাবে)
- **minSdk 26** (Android 8.0) — বাংলাদেশের সাধারণ low-end ফোনে চলার জন্য; compile/target SDK 37
- **ভাষা:** বাংলা default (`res/values`), English option (`res/values-en`)
- **Structure:** feature package অনুযায়ী — `feature/planning`, `feature/training`, `feature/tracking`, `feature/disease`, `feature/home`, সঙ্গে `domain` ও `data` layer
- **Backend (পরিকল্পনা):** Firebase (Auth: Facebook/Google, Firestore, Storage)। Firebase project এখনো তৈরি হয়নি, তাই `google-services.json` এখনো যোগ করা হয়নি। Firebase setup হলে config যোগ হবে; কোনো secret বা signing key এই public repo-তে রাখা হবে না — GitHub Secrets ব্যবহার হবে।
- **Data নীতি:** সব হিসাব range আকারে, source/তারিখ/confidenceসহ; manual price শুধু নিজের plan-এর জন্য। পশুর রোগে triage মাত্র — diagnosis বা ওষুধের dose নয়।

## Build ও CI

GitHub Actions workflow (`.github/workflows/android.yml`) প্রতিটি pull request-এ lint, unit test ও debug APK build চালায় এবং APK artifact হিসেবে upload করে।

Local build-এর জন্য JDK 17 ও Android SDK লাগবে:

```bash
gradle lintDebug testDebugUnitTest assembleDebug
```

> নোট: Gradle wrapper jar এখনো commit করা হয়নি; CI-তে নির্দিষ্ট Gradle version (9.6.0) ব্যবহার হয়। Wrapper যোগ করা পরের ধাপে হবে।

## Code review

প্রতিটি pull request-এ CodeRabbit automated review চালু আছে (`.coderabbit.yaml`)।
