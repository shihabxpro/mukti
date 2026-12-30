# মুক্তি · Mukti

> পর্ন ছাড়ার পথে শান্ত, ব্যক্তিগত একটি সঙ্গী — রোজ একটু একটু করে এগোনোর হিসাব রাখে, চিৎকার করে না, আর আপনার ফোন ছেড়ে কোথাও যায় না।

Mukti (মুক্তি) একটি সম্পূর্ণ অফলাইন স্ট্রিক ট্র্যাকার — Android 8.0 (API 26) বা তার উপরে চলে, Kotlin ও Jetpack Compose দিয়ে বানানো, পুরোপুরি Material 3 Expressive।

**ওয়েবসাইট:** [shihabxpro.github.io/mukti](https://shihabxpro.github.io/mukti/)

## বৈশিষ্ট্য

- **লাইভ স্ট্রিক টাইমার** — দিন, ঘণ্টা, মিনিট, সেকেন্ড এক নজরে; অ্যাপ বন্ধ থাকলেও হিসাব ঠিক থাকে।
- **তাড়না এসওএস** — টপ বারের "তাড়না এলে" বাটনে এক ট্যাপে তিনটি পথ:
  - **শ্বাস** — ৪-৪-৬ ছন্দে পাঁচ রাউন্ড ধীর শ্বাস; শুরুর আগে একটু থামার জায়গা।
  - **টাইমার** — ৫ / ১০ / ১৫ মিনিটের কাউন্টডাউন; বিরতি, চালিয়ে যাওয়া বা বাতিল।
  - **কাজ** — ঘর ছেড়ে বেরোনো, ঠান্ডা পানিতে মুখ ধোয়া, ১০টা পুশ-আপ, ফোন দূরে রেখে হাঁটা, কাউকে ফোন করা, পাঁচটা জিনিস নামানো।
  - ডায়ালগে কোনো হিসাব বা লগ থাকে না; বন্ধ করলেই কোনো চিহ্ন থাকে না; খোলা থাকা অবস্থায় স্ক্রিন জেগে থাকে।
- **স্তর ও অগ্রগতি** — নবীন থেকে চ্যাম্পিয়ন পর্যন্ত ১২টি স্তর, পরের মাইলস্টোনের দূরত্ব, ওয়েভি প্রগ্রেস রিং; নতুন স্তরে পৌঁছালে একবার হালকা সেলিব্রেশন।
- **হোম স্ক্রিন উইজেট (২×২)** — চলমান স্তরের ব্যাজ, শুদ্ধ দিনের সংখ্যা ও স্তরের নাম; অ্যাপের থিম, ভাষা ও ডায়নামিক কালার অনুসরণ করে, ট্যাপে Mukti খোলে।
- **রিসেট হিস্টোরি ও কারণ** — প্রতিবার রিসেটের সময়, স্ট্রিকের দৈর্ঘ্য ও কারণ সংরক্ষিত; মোট শুদ্ধ দিন ও সেরা স্ট্রিক আলাদা থাকে।
- **থিম ও ভাষা** — সিস্টেম / হালকা / গাঢ়, AMOLED পিওর ব্ল্যাক, ডায়নামিক কালার (Android 12+), বাংলা ও English।
- **"নতুন কী" ডায়ালগ** — নতুন সংস্করণে প্রথমবার খুললে একবার দেখায়; About পেজ থেকে যেকোনো সময় আবার খোলা যায়।
- **গোপনীয়তা** — সম্পূর্ণ অফলাইন, ইন্টারনেট পারমিশন নেই, বিজ্ঞাপন নেই, ট্র্যাকার নেই, কোনো ডেটা কোথাও যায় না।

## ইনস্টল

সর্বশেষ APK: [GitHub Releases](https://github.com/shihabxpro/mukti/releases/latest) — বর্তমানে `mukti-1.1.apk` (release build, R8-অপ্টিমাইজড, signed)।

- Android 8.0 (API 26) বা তার উপরে; targetSdk 35
- APK খুলে ইনস্টল করুন (অজানা সোর্স থেকে ইনস্টল অনুমতি লাগতে পারে)
- আগের সংস্করণের উপরেই আপগ্রেড হয়; স্ট্রিক ও সেটিংস অটুট থাকে

## প্রযুক্তি

- **ভাষা:** Kotlin (stdlib 2.4.0)
- **UI:** Jetpack Compose — UI/Foundation 1.12.0, Material3 1.5.0 (Expressive), Activity Compose 1.13.0
- **SDK:** minSdk 26, compileSdk 36, targetSdk 35
- **ফন্ট:** একমাত্র Onest (`app/src/main/res/font/onest.ttf`)
- **ডিপেন্ডেন্সি:** কোনো বাহ্যিক লাইব্রেরি নেই; উইজেট ও ডায়ালগ সব stdlib/Android API দিয়ে বানানো
- **বিল্ড:** CodeAssist (Android) প্রকল্প — `app/module.toml`-এ `versionCode` ও `versionName`, রিলিজে R8 minify + resource shrink

## প্রকল্পের গঠন

```
app/src/main/
├── AndroidManifest.xml
├── kotlin/com/shihab/mukti/
│   ├── MainActivity.kt              # Activity → ViewModel → Compose
│   ├── Strings.kt                   # সব টেক্সট (বাংলা + English)
│   ├── di/
│   │   └── AppContainer.kt          # ম্যানুয়াল DI: repository ও ViewModel
│   ├── data/
│   │   ├── MuktiRepository.kt       # ডেটা ও ডোমেইনের সমন্বয়
│   │   ├── PreferencesRepository.kt # একমাত্র SharedPreferences মালিক
│   │   └── model/                   # Language, ThemeMode, ResetEvent
│   ├── domain/
│   │   ├── Journey.kt               # স্ট্রিক, রিসেট ও অগ্রগতির হিসাব
│   │   ├── Rank.kt                  # ১২টি স্তর ও মাইলফলক
│   │   └── Time.kt                  # সময়ের হিসাব
│   ├── ui/
│   │   ├── MuktiApp.kt              # নেভিগেশন, টপ বার, ডায়ালগ হোস্ট
│   │   ├── MuktiViewModel.kt        # UiState ও ইভেন্ট
│   │   ├── MuktiUiState.kt          # এক ইমিউটেবল স্টেট
│   │   ├── Previews.kt              # Compose প্রিভিউ
│   │   ├── navigation/AppTabs.kt    # ট্যাব ও রুট
│   │   ├── home/HomePage.kt         # স্ট্রিক টাইমার ও পরিসংখ্যান
│   │   ├── rank/RankPage.kt         # ১২টি স্তর ও অগ্রগতি
│   │   ├── history/HistoryPage.kt   # রিসেট ইতিহাস
│   │   ├── settings/SettingsPage.kt # থিম, ভাষা, যাত্রার শুরু
│   │   ├── about/AboutPage.kt       # ডেভেলপার, সাপোর্ট, গোপনীয়তা
│   │   ├── dialogs/                 # UrgeSosDialog, TierUpDialog, WhatsNewDialog, JourneyDialogs
│   │   ├── components/              # টপ বার, নেভ টুলবার, সেগমেন্ট কন্ট্রোল, শেপ, স্ট্যাট
│   │   ├── common/                  # Formatting, SystemBars
│   │   └── theme/                   # Color, Theme, Type (Material 3 Expressive)
│   └── widget/
│       ├── StreakWidgetProvider.kt  # ২×২ উইজেট
│       └── WidgetPaletteStore.kt    # উইজেটের রঙ সংরক্ষণ
└── res/                             # ড্রয়েবল, লেআউট, মান, ফন্ট
```

## ওয়েবসাইট

প্রকল্পের ল্যান্ডিং পেজ: [shihabxpro.github.io/mukti](https://shihabxpro.github.io/mukti/) — Android অ্যাপের আসল স্ক্রিনশট ও দ্বিভাষিক (বাংলা / English) পরিচিতিসহ একটি দ্রুত, সম্পূর্ণ স্ট্যাটিক সাইট।

সাইটের সোর্স কোড আলাদা প্রাইভেট রিপোতে রাখা; বিল্ড করা স্ট্যাটিক সাইট এই রিপোর `gh-pages` ব্রাঞ্চ থেকে GitHub Pages-এ প্রকাশিত হয়। সাইটের লাইভ লিঙ্কটি রিপোর About সেকশনের Website ফিল্ডেও যুক্ত করা আছে।

## পরিবর্তনের ইতিহাস

সংস্করণভিত্তিক সব পরিবর্তন দেখুন: [CHANGELOG.md](CHANGELOG.md) — বর্তমান সংস্করণ **1.1**।

## ডেভেলপার

**Muhammad Shihab**

- GitHub: [@shihabxpro](https://github.com/shihabxpro)
- Telegram: [@shihabxai](https://t.me/shihabxai)
- Facebook: [Muhammad Shihab](https://www.facebook.com/muhammadshihabjht)

ঐচ্ছিক সাপোর্ট: bKash `01614998052` — Mukti ফ্রি, অফলাইন ও বিজ্ঞাপনমুক্তই থাকবে; সাপোর্ট শুধু কফির খরচ জোগায়।
