# Mahila Shakti Unnati

Mahila Shakti Unnati is an Android application designed to manage group finances, specifically tailored for women's self-help groups (SHGs). The app provides tools to track members, manage loans, record repayments, and features an AI Financial Assistant powered by Google Gemini to help with financial queries.

## Features

- **Member Management**: Add and manage members with roles (Admin/Member).
- **Loan Tracking**: Issue loans to members and record repayments.
- **AI Financial Assistant**: Ask financial questions and get context-aware answers powered by Gemini AI.
- **Sharing**: Easily share financial summaries via text or other messaging apps.
- **Local Persistence**: All data is stored locally using Room Database.

## Tech Stack

- **UI**: Jetpack Compose
- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel)
- **Local Database**: Room
- **Networking**: HttpURLConnection (for Gemini API)
- **AI**: Google Gemini Pro (Flash)
- **Dependency Injection**: Manual / ViewModelProvider

## Getting Started

### Prerequisites

- Android Studio (Koala or newer recommended)
- JDK 17
- A latest LLM Model API Key (get it from [Google AI Studio](https://aistudio.google.com/))

### Installation & Configuration

1. **Clone the project** to your local machine.
2. **Setup API Key**:
   - Create a file named `local.properties` in the root directory (if it doesn't exist).
   - Add your Gemini API key:
     ```properties
     GEMINI_API_KEY=YOUR_API_KEY_HERE
     ```
   - *Note: The `build.gradle.kts` is configured to read this key automatically and inject it into `BuildConfig`.*

### Running the App

1. Open the project in Android Studio.
2. Let Gradle synchronize the project.
3. Select an Android emulator or connect a physical device.
4. Click the **Run** button (`Shift + F10`).

## Project Structure

- `app/src/main/java/com/mahilashakti/unnati/data`: Contains Room entities, DAOs, and database configuration.
- `app/src/main/java/com/mahilashakti/unnati/network`: Contains `GeminiService` for AI communication.
- `app/src/main/java/com/mahilashakti/unnati/ui`: Contains Compose screens and UI themes.
- `app/src/main/java/com/mahilashakti/unnati/viewmodel`: Contains ViewModels for business logic.
- `app/src/main/java/com/mahilashakti/unnati/utils`: Helper classes like `ShareUtil`.

## Dependencies

Major dependencies used in this project:

- `androidx.core:core-ktx`
- `androidx.compose.ui:ui`
- `androidx.compose.material3:material3`
- `androidx.room:room-runtime`
- `androidx.lifecycle:lifecycle-viewmodel-compose`
- `androidx.navigation:navigation-compose`
- `org.json:json` (for manual JSON parsing)

---
Developed for Mahila Shakti Unnati.
