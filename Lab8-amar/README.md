# Lab 8 – Map (ICT602 Mobile Technology and Development)

Android app built for **Lab 8** of ICT602, combining both parts of the lab into a single project:

1. **Map integration with Google Maps API** – display a Google Map, customize map type/zoom, add multiple markers, and search a location by name (Geocoder).
2. **Location awareness with Google Places API** – detect the user's current GPS location, search nearby places (mosque / school / hospital) using the Places Nearby Search API via Volley, and tap a marker to view full place details (photo, address, phone, rating, website, open/closed status) fetched from the Places Details API.

## Project Structure

```
Lab8-iqbal/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/lab8_iqbal/
│   │   │   ├── MainActivity.java        # Landing screen with "OPEN MAP" button
│   │   │   ├── MapsActivity.java        # Map, search bar, current location, nearby places
│   │   │   └── PlaceDetailActivity.java # Place details screen (Glide + Volley)
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   ├── activity_maps.xml
│   │   │   │   └── activity_place_detail.xml
│   │   │   └── values/
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── gradle/libs.versions.toml
├── build.gradle
├── settings.gradle
└── local.properties   # <-- contains MAPS_API_KEY, see below
```

## Setup Instructions

1. **Clone the repo** and open it in Android Studio (Ladybug or newer).
2. Wait for Gradle sync to finish.
3. **Google Maps / Places API key**
   - A pre-generated lab key (from the slides) is already placed in `local.properties` as `MAPS_API_KEY=...` for convenience, and is injected into the manifest automatically via `manifestPlaceholders`.
   - ⚠️ **This key is for academic/lab use only.** If you plan to keep this repo public on GitHub, you should:
     1. [Generate your own API key](https://developers.google.com/maps/documentation/android-sdk/get-api-key) with a billing-enabled project + **Maps SDK for Android** and **Places API** enabled.
     2. Replace the value of `MAPS_API_KEY` in `local.properties` with your own key.
     3. Make sure `local.properties` stays out of git history (it's already in `.gitignore` going forward — see note below).
4. Run the app on a device/emulator with Google Play Services and an internet connection.
5. Grant location permission when prompted, and turn on GPS for the "current location" / "nearby places" features to work.

> **Note on `local.properties`:** Android Studio normally keeps this file out of version control (and it's listed in `.gitignore`). It's included once here just so the project builds immediately after cloning for lab/demo purposes — swap in your own key before relying on this long-term or sharing the repo widely.

## Features Implemented

- [x] Display Google Map (`MapsActivity` + `SupportMapFragment`)
- [x] Customize map type (roadmap / satellite / hybrid / terrain) and zoom level
- [x] Add multiple markers on the map
- [x] Search bar to find and pin any location by name (Geocoder)
- [x] Detect current location via `FusedLocationProviderClient`
- [x] Runtime location permission handling
- [x] Search nearby Mosques / Schools / Hospitals via Google Places **Nearby Search API** (Volley)
- [x] Tap a nearby-place marker → view full details via Google Places **Details API**
- [x] Place details screen: photo (Glide), name, clickable address (opens Google Maps), clickable phone (opens dialer), rating, clickable website, open/closed status

## Libraries Used

| Library | Purpose |
|---|---|
| `play-services-maps` | Google Maps SDK for Android |
| `play-services-location` | FusedLocationProviderClient for GPS |
| `volley` | Lightweight HTTP networking for Places API calls |
| `glide` | Image loading for place photos |

## Known Build Note (AAR Metadata issue)

If you see an **AAR metadata** error mentioning `compileSdk`, open SDK Manager, install **SDK 36**, then click the suggested "Update minCompileSdk" quick-fix (or ensure `compileSdk 36` is set in `app/build.gradle`, already done in this project) and re-sync.

---
Built for **ICT602 Mobile Technology and Development**, Faculty of Computer and Mathematical Sciences, Universiti Teknologi MARA.
