# Grama-Suvidha (ಗ್ರಾಮ-ಸುವಿಧಾ)

**Grama-Suvidha** is a comprehensive village management and rural governance platform built to bridge the gap between citizens and local administration. It enables transparent monitoring of public works, efficient grievance reporting, and streamlined project management for village officials.

---

## 🌟 Key Features

### 👥 Citizen Portal
*   **Project Discovery**: View a list of all ongoing and upcoming village development projects.
*   **Live Progress Tracking**: See real-time progress bars and photo updates for public works.
*   **Complaint Management**: Report issues (like broken street lights or water leaks) with GPS coordinates and photos.
*   **Map Integration**: Visualize project locations across the village using Google Maps.
*   **Bilingual Support**: Full support for **Kannada** and **English**.

### 🛠️ Admin Portal
*   **Project Lifecycle Management**: Add new projects, update budgets, and track contractor performance.
*   **Status Updates**: Post live updates and progress percentages for transparency.
*   **Complaint Resolution**: Review, assign, and resolve citizen complaints directly within the app.
*   **Analytics**: Overview of total projects, budget spending, and completion rates.

---

## 🚀 Tech Stack

*   **Language**: Kotlin
*   **UI Framework**: Jetpack Compose (Modern Declarative UI)
*   **Architecture**: MVVM with Clean Architecture principles
*   **Dependency Injection**: Hilt
*   **Database**: Room (Offline-first data persistence)
*   **Networking**: Retrofit & OkHttp
*   **AI Support**: Integrated with Google Gemini API for automated reporting.
*   **Location**: Google Maps SDK for Android
*   **Design**: Material 3 (Modern Android Design)

---

## 📂 Project Structure

```
app/src/main/java/com/keshava/gramasuvidha/
├── data/           # Database, API, and Repository implementations
├── di/             # Hilt Dependency Injection modules
├── domain/         # Business logic: Models and Use Cases
├── presentation/   # UI: Screens, ViewModels, and Navigation
│   ├── screens/    # Jetpack Compose Screens (Auth, Admin, Dashboard)
│   ├── theme/      # App Colors, Typography, and Themes
│   └── navigation/ # Navigation Graph and Routes
└── util/           # Helper classes (Location, AI, Files)
```

---

## 🛠️ Installation & Setup

### Prerequisites
*   Android Studio (Iguana or newer)
*   JDK 17
*   A Google Maps API Key

### Steps to Run
1.  **Clone the Repository**:
    ```bash
    git clone https://github.com/YOUR_USERNAME/GramaSuvidhaApp.git
    ```
2.  **API Configuration**:
    *   Create a `local.properties` file in the root directory if it doesn't exist.
    *   Add your API keys:
        ```properties
        maps.key=YOUR_GOOGLE_MAPS_KEY
        gemini.api.key=YOUR_GEMINI_API_KEY
        ```
3.  **Build**: Open the project in Android Studio and let Gradle sync.
4.  **Run**: Click the **Run** button to install on an emulator or physical device.

---

## 📸 Screenshots

### 🔐 Authentication & Roles
| Login Page | Role Selection |
| :---: | :---: |
| <img src="screenshot/login page.jpeg" width="300"> | <img src="screenshot/admin portal.jpeg" width="300"> |

### 🏘️ Citizen Experience
| Saved Projects | Geo-Tracking | Report Issue |
| :---: | :---: | :---: |
| <img src="screenshot/saved projects.jpeg" width="250"> | <img src="screenshot/geotrack.jpeg" width="250"> | <img src="screenshot/report issuse.jpeg" width="250"> |

### 🛠️ Administrative Control
| Project Details & Management |
| :---: |
| <img src="screenshot/project detail.jpeg" width="400"> |

---

## 📄 License
Distributed under the MIT License. See `LICENSE` for more information.
