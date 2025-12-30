# POS Project Structure

This repository now contains two separate, independent projects:

## 1. POS Client (`pos_client/`)
The Android application.
*   **Path**: `./pos_client`
*   **Build**: Open `pos_client` in Android Studio or run `./gradlew :app:assembleDebug` inside the folder.
*   **Configuration**: `pos_client/app/src/main/assets/config.properties`.

## 2. POS Server (`pos_server/`)
The Ktor Standalone Server (Production).
*   **Path**: `./pos_server`
*   **Build**: Open `pos_server` in IntelliJ IDEA or run `./gradlew shadowJar` inside the folder.
*   **Artifact**: `pos_server/build/libs/pos-server-all.jar`.

## Notes
*   These projects do not share Gradle files. They are completely decoupled.
*   Documentation is in the `documentation/` folder at the root.
