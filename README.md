# 📱 PicPay Android Challenge - Refactored Edition

![Kotlin](https://img.shields.io/badge/Kotlin-2.3.0-purple?logo=kotlin)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Enabled-green?logo=android)
![Architecture](https://img.shields.io/badge/Clean%20Architecture-MVVM-blue)
![Coverage](https://img.shields.io/badge/Tests-100%25%20Passing-success)

This repository contains the **refactored solution** for the PicPay Android Technical Challenge.
The primary goal was to take the legacy codebase and transform it into a modern, secure, and scalable application, resolving chronic architectural and lifecycle issues to make it **Production-Ready**.

---

## 🎬 App Demo & Functionality

Check out the application behavior below in different scenarios, demonstrating UI fluidity (Compose), state management, and data flow robustness (Repository/Flow).

<details>
  <summary><b>🎬 Click to expand: Demo GIFs</b></summary>
  <br>
  <div align="center">
    <table>
      <tr>
        <td align="center"><b>Loading & Cache (Offline-first)</b></td>
        <td align="center"><b>Full List (Scroll & Performance)</b></td>
        <td align="center"><b>State Persistence</b></td>
      </tr>
      <tr>
        <td align="center">
          <img src="assets/picpay_list_screen_cache.gif" width="250" alt="Loading and Cache Demo"/>
          <br/>
          <sub><i>Instant loading from local cache while syncing with the API.</i></sub>
        </td>
        <td align="center">
          <img src="assets/picpay_list_screen_scroll.gif" width="250" alt="Scroll and UI Demo"/>
          <br/>
          <sub><i>Fluid list with optimized image loading (Crossfade).</i></sub>
        </td>
        <td align="center">
          <img src="assets/picpay_list_screen_state.gif" width="250" alt="State and Rotation Demo"/>
          <br/>
          <sub><i>UI State preserved during configuration changes (Screen Rotation).</i></sub>
        </td>
      </tr>
    </table>
  </div>
</details>

---

## 🎯 Challenge Requirements Resolution

Below, I detail how each problem pointed out in the original challenge description was technically solved:

| Original Legacy Problem | Refactored Solution |
| :--- | :--- |
| **"Loss of state upon screen rotation"** | Implemented **ViewModel** with **StateFlow**. The UI state now survives configuration changes. Using `rememberSaveable` in Compose ensures fine-grained UI persistence (scroll position, inputs). |
| **"Crashes (NullSafety and Lifecycle)"** | Strict use of **Kotlin Null Safety** in the data layer (safe mappers) and adoption of *Lifecycle-Aware* APIs (`flowWithLifecycle`) in the presentation layer, eliminating memory leaks and view crashes. |
| **"Cache data from server"** | Implemented the **Repository** pattern with **Room Database** serving as the *Single Source of Truth (SSoT)*. The app works offline-first, prioritizing local data. |
| **"Changes in business logic"** | Adoption of **Clean Architecture**. The *Domain* layer (UseCases) is pure and isolated, allowing rule changes without breaking the UI or Database. |
| **"Changes in presentation logic"** | Total migration to **Jetpack Compose**. The UI is completely decoupled from logic and reactive to state, facilitating drastic visual refactors with minimal code impact. |
| **"Need for Automated Tests"** | Implementation of robust unit tests covering *ViewModel*, *Repository*, and *UseCases*, solving complex concurrency issues in Coroutine tests. |

---

## 🛠 Tech Stack & Technical Decisions

* **Language:** Kotlin
* **UI:** Jetpack Compose (Material Design 3)
* **Architecture:** Clean Architecture + MVVM
* **Dependency Injection:** Koin (chosen for its simplicity and lightweight runtime)
* **Concurrency:** Coroutines & Flow
* **Networking:** Ktor Client 
* **Persistence:** Room Database
* **Images:** Coil (with Crossfade and optimized memory caching)

### 🔐 Security Layer (Bonus)
Beyond the functional requirements, a security layer was implemented to ensure a "Production-Ready" app:
* **SQLCipher:** Full encryption of the local database (Data at Rest). The `.db` file is inaccessible externally.
* **CryptoManager:** Cryptographic key management using the **Android Keystore System** (hardware-backed), avoiding hardcoded keys in the source code.
* **Certificate Pinning:** Network security configuration within **Ktor Client**, ensuring the app communicates only with trusted servers (MitM mitigation).
* **R8/ProGuard:** Custom rules for code obfuscation and sensitive log removal in Release builds.

---

## 🏗️ Architecture

The project was logically modularized following Clean Architecture principles:

```mermaid
graph TD
    UI["Presentation (Compose + ViewModel)"] --> Domain["Domain (UseCases + Models)"]
    Domain --> Data["Data (Repository Implementation)"]
    Data --> Remote["Remote Source (Ktor Client)"]
    Data --> Local["Local Source (Room + SQLCipher)"]
```
---

* **Domain:** The core layer, with no Android framework dependencies. Contains Business Rules and Interfaces.
* **Data:** Responsible for orchestrating data sources (Cache vs. API), implementing the SSoT, and converting models (DTO -> Domain -> Entity).
* **Presentation:** Responsible solely for rendering the screen reactively based on the state (`UiState`) provided by the ViewModel.

---

## 🧪 Testing Strategy

Test coverage was a primary focus to guarantee the stability of the refactoring, especially when dealing with asynchronous operations.

* **Stack:** JUnit 4, MockK, Kotlin Coroutines Test (Turbine optional).
* **Technical Highlight:** Solving *Race Conditions* in Repository tests. Using `UnconfinedTestDispatcher` and controlled network latency simulation (`delay` + `coAnswers`) to ensure the **Cache -> Loading -> API** flow is tested in a correct and deterministic order.

To run the unit tests:
```bash
./gradlew testDebugUnitTest
```

## 🚀 How to Run the Project

1. Clone the repository:
   ```bash
   git clone [https://github.com/GiovannaAmatucci/picpay-android-challenge.git](https://github.com/GiovannaAmatucci/picpay-android-challenge.git)

2. Open in **Android Studio Ladybug** (or newer).
3. Wait for the Gradle sync to complete.
4. Run on an emulator or physical device.

---

<div align="center">

### Developed by Giovanna Amatucci

[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-blue?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/giovanna-amatucci2001/)

*Solution crafted with a focus on scalability, security, and high-quality engineering standards.*

</div>
