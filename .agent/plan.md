# Project Plan

Local Weather Data App with gRPC stub backend and modern Jetpack Compose UI.

## Project Brief

# Local Weather Data App - Project Brief

## Features
1. **Dynamic Central Weather Illustration:** A prominent, central visual indicator on the main screen that clearly reflects the current general outdoor weather condition (e.g., sunny, cloudy, rainy, or night) using a flat, minimalist style.
2. **Comprehensive Environmental Dashboard:** An extended, scrollable flat-design interface that displays a wide array of precise environmental metrics, including indoor/outdoor temperatures, humidity, pressure, solar radiation, UV index, detailed wind data (speed, gust, max daily gust, direction), and comprehensive precipitation totals (daily, weekly, monthly, and yearly).
3. **gRPC Data Consumption (Stubs):** Retrieves structured environmental metrics from a cloud-hosted gRPC API, currently implemented as local stubs to facilitate rapid, data-driven UI development for the MVP.

## High-Level Tech Stack
* **UI Framework & Theming:** Kotlin, Jetpack Compose, and Material Design 3 (emphasizing a flat aesthetic, muted color palette, and full Edge-to-Edge display).
* **Architecture & Concurrency:** MVVM (Model-View-ViewModel) architecture utilizing Kotlin Coroutines and StateFlow for robust, asynchronous state management.
* **Networking:** gRPC Kotlin and Protocol Buffers (using stubs for the MVP data layer).
* **Code Generation:** KSP (Kotlin Symbol Processing) to ensure highly optimized build speeds, completely replacing KAPT.

## UI Design Image
Image path = C:/Users/JonasWiener/AndroidStudioProjects/localweather2/input_images/weather_dashboard_extended_metrics.jpg

## Implementation Steps
**Total Duration:** 17m 54s

### Task_1_DataLayer: Setup Data Layer and ViewModel with gRPC stubs. Create domain models, repository returning stubbed data for indoor/outdoor temp, humidity, and rainfall, and ViewModel using StateFlow.
- **Status:** COMPLETED
- **Updates:** Completed Domain Model (EnvironmentalData), Repository Interface (EnvironmentalDataRepository), Stub Implementation (StubEnvironmentalDataRepository), and ViewModel (WeatherDashboardViewModel). Build succeeds.
- **Acceptance Criteria:**
  - Domain models created
  - Stubbed repository implemented
  - ViewModel exposes StateFlow with mock data
- **Duration:** 1m 32s

### Task_2_DashboardUI: Implement the Environmental Data Dashboard UI using Jetpack Compose. Display indoor/outdoor temperatures, humidity, and rainfall metrics according to the mockups.
- **Status:** COMPLETED
- **Updates:** Completed WeatherDashboardScreen with Compose. Layout matches the mockup including gradient cards for temperatures and custom rainfall widgets. Bound to WeatherDashboardViewModel states. Setup MainActivity and Previews. Build succeeded.
- **Acceptance Criteria:**
  - Dashboard UI created with Compose
  - Displays indoor/outdoor temperature side-by-side
  - Displays humidity and rainfall metrics
  - The implemented UI must match the design provided in input_images/weather_dashboard_mockup.jpg.
- **Duration:** 1m 54s

### Task_3_ThemingAndIcon: Apply Material 3 vibrant color scheme, configure Edge-to-Edge display, and create an adaptive app icon.
- **Status:** COMPLETED
- **Updates:** Applied Material 3 vibrant theme (light/dark), configured Edge-to-Edge display with appropriate Scaffold padding, and generated an adaptive app icon using app_icon_agent. Built successfully.
- **Acceptance Criteria:**
  - Material 3 vibrant theme implemented (light/dark)
  - Edge-to-Edge display configured
  - Adaptive app icon generated
- **Duration:** 2m 36s

### Task_4_RunAndVerify: Run the app to verify stability, confirm alignment with requirements, check UI fidelity, and run existing tests.
- **Status:** COMPLETED
- **Updates:** App verified successfully. No crashes found, UI matches the mockup with high fidelity, and features are working. Critic noted a minor contrast issue in dark mode (white text on light blue) but overall deemed it a success.
- **Acceptance Criteria:**
  - build pass
  - make sure all existing tests pass
  - app does not crash
  - The implemented UI must match the design provided in input_images/weather_dashboard_mockup.jpg.
- **Duration:** 2m 1s

### Task_5_DataUpdate: Update domain models, repository stubs, and ViewModel to include outdoor weather condition state (e.g., sunny, cloudy, rainy, snowy, night) to support the central visual indicator.
- **Status:** COMPLETED
- **Updates:** Updated EnvironmentalData with WeatherCondition enum. Updated StubEnvironmentalDataRepository to emit randomized weather conditions alongside other metrics. Verified WeatherDashboardViewModel seamlessly exposes this data in UI state. Fixed preview parameters in UI. Build verified and successful.
- **Acceptance Criteria:**
  - Domain model includes weather condition enum or string
  - Stub repository returns mock weather condition
  - ViewModel exposes weather condition state
- **Duration:** 1m 24s

### Task_6_UIRefactorAndVerify: Refactor Dashboard UI to use a flat design and muted colors. Add a central dynamic weather illustration. Run and verify stability and UI fidelity against new mockups.
- **Status:** COMPLETED
- **Updates:** Theme successfully updated with muted colors. UI updated to flat design without 3D/gradients. Central dynamic weather illustration implemented prominently. App builds, runs, and does not crash. Layout matched new mockup with high fidelity. Tested and verified successfully.
- **Acceptance Criteria:**
  - Theme updated with muted colors
  - UI updated to flat design without 3D/gradients
  - Central dynamic weather illustration implemented
  - build pass
  - make sure all existing tests pass
  - app does not crash
  - The implemented UI must match the design provided in input_images/weather_dashboard_flat_muted.jpg.
- **Duration:** 6m 54s

### Task_7_ExtendDataModel: Extend Domain Model and Stub Repository with new environmental metrics: pressure, solar radiation, UV index, wind data (speed, gust, max daily gust, direction), and monthly/yearly rainfall.
- **Status:** COMPLETED
- **Updates:** Domain model includes new environmental fields. Stub repository generates mock data for new fields. ViewModel passes updated data to UI state. Build verified and successful.
- **Acceptance Criteria:**
  - Domain model includes new environmental fields
  - Stub repository generates mock data for new fields
  - ViewModel passes updated data to UI state
- **Duration:** 1m 33s

### Task_8_ExtendedDashboardUIAndVerify: Update WeatherDashboardScreen to display extended metrics using flat-design cards/grids in a scrollable layout. Verify application stability and layout fidelity.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - UI displays extended metrics (pressure, wind, solar, etc.)
  - Scrollable dashboard implemented
  - build pass
  - make sure all existing tests pass
  - app does not crash
  - The implemented UI must match the design provided in input_images/weather_dashboard_extended_metrics.jpg.
- **StartTime:** 2026-04-06 19:48:04 CEST

