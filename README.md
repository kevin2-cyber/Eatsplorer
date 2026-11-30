# Eatsplorer - Android Restaurant Discovery App

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![XML](https://img.shields.io/badge/UI-XML_Views-blue?style=for-the-badge&logo=android)
![Geoapify](https://img.shields.io/badge/Geoapify-1E88E5?style=for-the-badge&logo=openstreetmap&logoColor=white)
![MapLibre](https://img.shields.io/badge/MapLibre-396CB2?style=for-the-badge&logo=maplibre&logoColor=white)

> **Eat. Explore. Repeat.**
> An Android application that helps users discover "hidden gem" restaurants based on vibe and mood, powered by the Geoapify Places API and OpenStreetMap data.

---

## Project Overview

**Eatsplorer** is a discovery tool for indecisive foodies. Unlike standard apps that filter merely by cuisine, Eatsplorer focuses on the **Vibe** (e.g., "Date Night," "Digital Nomad").

It features a **"Spin the Wheel"** decision-maker for groups and uses a smart data-fetching strategy to minimize API costs while delivering rich content.

## Key Features

- **Vibe-First Search:** Filter restaurants by mood (Romantic, Quiet, Lively) rather than just "Italian" or "Burgers."
- **Spin the Wheel:** Can't decide? The app randomly selects a highly-rated nearby spot for you.
- **Local Favorites:** Save your top picks directly to your device for offline access using a Room database.
- **Smart Map Exploration:** Interactive MapLibre map with Geoapify tiles to view spots around you.
- **Instant Details:** Tap a card to reveal contact info (phone, website, opening hours) on demand.
- **Onboarding Flow:** First-launch walkthrough featuring **ViewPager2** with a **Dots Indicator**.

---

## Architecture & Design

The app is built using **Java 17** and **XML Views**, following the **MVVM** architecture pattern. It leverages **Hilt** for robust dependency injection and is structured using a **Package by Feature** approach to maximize modularity and maintainability.

### Key Architectural Concepts

- **Package by Feature:** Instead of grouping files by their layer, the UI codebase is organized by feature (`ui.home`, `ui.detail`, `ui.map`, `ui.favorites`, `ui.onboarding`). This makes features highly cohesive and easier to scale.
- **Dependency Injection (Hilt):** Hilt manages the instantiation and lifecycle of dependencies across the app, ensuring view models, repositories, and local/remote data sources are decoupled and easily testable.
- **Data & Domain Separation:** 
  - **`data`** handles all remote networking (Retrofit) and local persistence (Room, DataStore, Repositories, Mappers).
  - **`model`** contains pure domain objects that are independent of the data source format and business logic details.

### Package Structure

```text
com.kimikevin.eatsplorer
├── EatsplorerApplication.java    # Application class (Hilt Initialization)
├── data/
│   ├── local/                    # Room Database, DAOs, and Entity models
│   ├── remote/                   # Retrofit service interfaces and API models
│   ├── repository/               # Repository implementations (Preferences, Favorites, etc.)
│   └── mapper/                   # Mappers (Remote/Local models ↔ Domain models)
├── di/                           # Hilt Dependency Injection modules
├── model/                        # Pure domain objects (POJOs)
└── ui/                           # Package by Feature (Views, ViewModels, Adapters)
    ├── common/                   # Shared UI components across features
    ├── detail/                   # Place detail screens and logic
    ├── favorites/                # Saved restaurants UI and logic
    ├── home/                     # Main search and wheel-spin logic
    ├── map/                      # MapLibre map integration
    └── onboarding/               # First-launch experience and splash
```

---

## Tech Stack

| Component | Library / Tool | Details |
| :--- | :--- | :--- |
| **Language** | Java 17 | Robust, object-oriented development |
| **UI Framework** | XML Views | Classic Android View system with View Binding |
| **Dependency Injection** | Hilt | Standardized Dagger-based dependency injection |
| **Local Database** | Room | SQLite object mapping for local favorites |
| **Preferences** | DataStore + RxJava | Reactive data storage for user preferences |
| **Navigation** | Navigation Component 2.9.8 | Fragment-based navigation with Safe Args |
| **Network** | Retrofit 3.0.0 + OkHttp 5.5.0 | Geoapify Places & Place Details APIs |
| **Image Loading** | Glide 5.0.9 | Efficient image fetching and caching |
| **Onboarding** | ViewPager2 + DotsIndicator | Smooth walkthrough experience |
| **Maps** | MapLibre Android SDK 13.8.0 | Vector map rendering with Geoapify map tiles |
| **Location** | Play Services Location 21.4.0 | GPS and network-based positioning |
| **Splash Screen** | AndroidX SplashScreen 1.2.0 | Standardized launch experience |

---

## Setup & Installation

### Prerequisites

- [Android Studio Meerkat](https://developer.android.com/studio) or newer.
- **JDK 17**.
- A free [Geoapify](https://myprojects.geoapify.com/) account and API key (used for both the Places API and map tiles).

### API Key Configuration

1. Open (or create) `local.properties` in the project root.
2. Add your Geoapify API key:
   ```properties
   API_KEY=YOUR_GEOAPIFY_API_KEY
   ```
3. `app/build.gradle` reads this key and exposes it as `BuildConfig.GEOAPIFY_API_KEY`.

---

## Contributing

1. Fork the project.
2. Create your feature branch: `git checkout -b feature/AmazingFeature`
3. Commit your changes: `git commit -m 'Add some AmazingFeature'`
4. Push to the branch: `git push origin feature/AmazingFeature`
5. Open a Pull Request.

---

## License

Distributed under the MIT License. See `LICENSE` for more information.

---

*Built with love by Kelvin Eduful*