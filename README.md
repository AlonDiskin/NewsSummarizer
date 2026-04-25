# News Summarizer 📰 ✨
### A Case Study in Clean Architecture & Reactive Domain Events

An Android application demonstrating a robust, production-ready architecture. It fetches news via Feedly and leverages Google's Gemini AI for concise summarization, all while maintaining a strict separation of concerns in a multi-module environment.

---

## 🚀 Product Features

### 📰 Smart News Feed
- **Dynamic Listing:** Fetches the latest global and tech news using the Feedly API.
- **Visual Clarity:** Clean, Material 3 card-based design with high-quality image loading via Glide.

### 🤖 AI-Powered Summarization
- **Intelligent Extraction:** Automatically strips complex HTML tags from raw news entries to extract meaningful content.
- **Gemini AI Integration:** Generates concise, summaries of long-form articles using Google's Generative AI.
- **Short-Circuit Logic:** Seamlessly handles the transition from remote data fetching to AI processing with robust error handling.

### ⚙️ User Personalization
- **Theme Support:** Fully compatible with Light and Dark mode using Material Design 3.
- **App Settings:** Dedicated settings management for API configurations and UI preferences.
- **State Persistence:** Graceful handling of configuration changes (like rotation) using LiveData and Flow orchestration.

---

## 📱 Screenshots

| News Feed | AI Summary | Settings | Article Details |
| :---: | :---: | :---: | :---: |
| ![News Feed](img/Screenshot_20260425_123050_TechNews.jpg) | ![AI Summary](img/Screenshot_20260425_123105_TechNews.jpg) | ![Settings](img/Screenshot_20260425_123112_TechNews.jpg) | ![Article Details](img/Screenshot_20260425_123124_TechNews.jpg) |

---

## 🏗 Architectural Design & Engineering Standards

### Multi-Module Clean Architecture
The project is strictly partitioned into layers to ensure high maintainability and scalability:
- **`app`**: The entry point, orchestrating Hilt dependencies.
- **`features:feed:ui`**: News feature-specific UI logic, ViewModels, and Data Binding.
- **`features:feed:application`**: Pure Kotlin module containing Business Logic, Use Cases, and handle of **Domain Events**.
- **`features:feed:data`**: Implementation of repositories, API services, and local storage.
- **`features:settings:ui`**: Settings feature-specific UI logic, ViewModels, and Data Binding.
- **`features:settings:api`**: Settings feature public interface for feature domain events.

### Domain Events Communication
A core highlight of this project is the **Reactive Domain Event Pipeline**.
- **The Pattern:** We use an observable flow to connect event publishers with observing clients.
- **The Impl:** We use **Dependency inversion** where api, publisher, and client, all reside in different modules. 
- **The Benefit:** This ensures a **Good measure of Decoupling**, between system modules.

### Design Patterns Applied
- **Repository Pattern**: Abstracting data sources from the business logic.
- **Mapper Pattern**: Converting Data Transfer Objects (DTOs) to Domain Entities to prevent API leakage into the UI.
- **Singleton Pattern**: Managed via Hilt for services like `GeminiSummarizer`.
- **Observer Pattern**: Leveraging `Flow` and `LiveData` to react to state changes.

---

## 🛠 Tech Stack
- **Language:** Kotlin 2.2.10
- **Asynchronous Logic:** Kotlin Coroutines & Reactive Flows.
- **UI:** Data Binding, Material 3, Navigation Component.
- **DI:** Hilt (Dagger).
- **Networking:** Retrofit & OkHttp.
- **AI Integration:** Google Generative AI SDK (Gemini).
- **CI/CD:** GitHub Actions (Automated Build & Unit Testing).

---

## 🧪 Testing Strategy
The project follows a **Behavior-Driven Development (BDD)** testing style using **MockK** and **JUnit5**:
- **ViewModel Tests:** Verifying the "Reaction" of the UI state to different Model emissions (Success/Failure).
- **UseCase Tests:** Ensuring business rules are applied correctly in isolation.
- **Naming Convention:** Uses backtick descriptive naming (e.g., `` `initialization should automatically trigger news fetch` ``) to serve as living documentation.

---

## 💎 SOLID Principles Implementation
1. **Single Responsibility (SRP):** Each UseCase handles exactly one business action (e.g., `GetNewsFeed`).
2. **Open/Closed (OCP):** The `Result` and `Error` types are extensible without modifying existing repository logic.
3. **Liskov Substitution (LSP):** Repositories are defined by interfaces, allowing `RemoteNewsStore` to be swapped with `LocalNewsStore` seamlessly.
4. **Interface Segregation (ISP):** ViewModels interact only with specific UseCase interfaces rather than "God Repositories."
5. **Dependency Inversion (DIP):** High-level modules (Domain) do not depend on low-level modules (Data). Both depend on abstractions.

---

## ⚙️ Setup & Installation
1. Clone the repository.
2. Get a **Gemini API Key** from [Google AI Studio](https://aistudio.google.com/).
3. Add the key as a secret or environment variable: `GEMINI_API_KEY`.
4. Build using Android Studio or `./gradlew assembleDebug`.

---

## 📈 CI/CD Pipeline
- **Automated Verification:** Every commit triggers a GitHub Action to verify the APK build.
- **Test Gate:** All Unit Tests must pass before code is eligible for merging, ensuring the integrity of the Domain logic.