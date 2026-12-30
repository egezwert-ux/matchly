# Matchly Predictions - Implementation Plan

This document outlines how to assemble the provided code components into a fully functional Android app with a Node.js backend.

## 1. Backend Setup (Node.js)

The backend handles logic, caching, and the mock API.

1.  **Navigate to backend directory**:
    ```bash
    cd backend
    ```

2.  **Install Dependencies**:
    You need `express`, `axios`, `cors`, and `node-cache`.
    ```bash
    npm install express axios cors node-cache
    ```

3.  **Run the Server**:
    ```bash
    node server.js
    ```
    The server mimics the behavior of the Metryx API and handles the VIP logic.
    *   **Endpoint**: `http://localhost:3000/api/predictions`
    *   **Logic**: Returns varying predictions, some locked (VIP only).

## 2. Android App Setup (Android Studio)

### A. Create Project
1.  Open Android Studio.
2.  Create a **New Project** -> **Empty Activity**.
3.  Language: **Kotlin**.
4.  Build Configuration Language: **Kotlin DSL (build.gradle.kts)** recommended.
5.  Package Name: `com.matchly.predictions` (Matches the provided code).

### B. Add Dependencies (`build.gradle.kts` - Module level)
Add these dependencies for Compose, Navigation, Coroutines, and AdMob:

```kotlin
dependencies {
    // ... existing dependencies

    // Navigation & Serialization
    implementation("androidx.navigation:navigation-compose:2.7.4")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")

    // AdMob (Google Mobile Ads)
    implementation("com.google.android.gms:play-services-ads:22.5.0")
    
    // Retrofit (Networking) - Recommended for API calls
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
}
```

### C. Configure Manifest (`AndroidManifest.xml`)
Add internet permission and AdMob metadata:

```xml
<manifest ...>
    <uses-permission android:name="android.permission.INTERNET" />

    <application ...>
        <!-- AdMob App ID (Test ID) -->
        <meta-data
            android:name="com.google.android.gms.ads.APPLICATION_ID"
            android:value="ca-app-pub-3940256099942544~3347511713"/>
            
        <activity ...>
             <!-- Main Activity -->
        </activity>
    </application>
</manifest>
```

### D. File Placement
Copy the generated files into the corresponding package structure `src/main/java/com/matchly/predictions/`:

*   **Data Models**: `data/model/MatchModels.kt`
*   **UI Screens**: 
    *   `ui/MainScreen.kt`
    *   `ui/MatchDetailScreen.kt`
    *   `ui/KuponScreen.kt`
*   **ViewModel**: `viewmodel/MatchViewModel.kt`
*   **Ads Helper**: `ads/AdManager.kt`

### E. Connect UI in `MainActivity.kt`
Update your `MainActivity` to use the `MatchViewModel` and setup Navigation:

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val viewModel: MatchViewModel = viewModel() // Use Koin/Hilt or simple factory
            
            NavHost(navController = navController, startDestination = "main") {
                composable("main") {
                    val matches by viewModel.matches.collectAsState()
                    MainScreen(
                        matches = matches,
                        onMatchClick = { match -> navController.navigate("detail/${match.match_id}") },
                        onKuponClick = { navController.navigate("kupon") }
                    )
                }
                composable("detail/{matchId}") { backStackEntry ->
                    val matchId = backStackEntry.arguments?.getString("matchId")
                    val match = viewModel.matches.value.find { it.match_id == matchId }
                    if (match != null) {
                        MatchDetailScreen(
                            match = match, 
                            onUnlock = { viewModel.unlockMatch(match.match_id) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
                composable("kupon") {
                    val kupon by viewModel.kupon.collectAsState()
                    KuponScreen(
                        kupon = kupon,
                        onRemoveItem = { viewModel.removeFromKupon(it) }, 
                        onClearKupon = { viewModel.clearKupon() }
                    )
                }
            }
        }
    }
}
```

## 3. Connecting Real Data
1.  **Mock vs Real**: The current `MatchViewModel` uses mock data. Replace the `fetchPredictions` mock with a Retrofit call to your Node.js backend (`http://10.0.2.2:3000/api/predictions` for emulator access to localhost).
2.  **API Key**: In `server.js`, uncomment the `axios` call and add your Metryx API key.

## 4. Multi-Language Support
To support EN, TR, DE, etc., use Android's resource system:
1.  Create `res/values-tr/strings.xml`, `res/values-de/strings.xml`.
2.  Replace hardcoded strings in Composable functions with `stringResource(id = R.string.my_string)`.
