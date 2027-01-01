# ShopSphere — Modern Android Shopping Experience

![ShopSphere Banner](https://capsule-render.vercel.app/api?type=rect&color=0B1220&height=190&section=header&text=ShopSphere&fontSize=58&fontColor=FFFFFF&fontAlignY=42&desc=Your%20Digital%20Shopping%20Experience&descSize=16&descAlignY=68&animation=fadeIn)

<p align="center">
<strong>DISCOVER. EXPLORE. SHOP.</strong>
<br/>
A modern Android storefront engineered with Kotlin and Jetpack Compose.
</p>

![Version](https://img.shields.io/badge/Version-1.1.2-2563EB?style=for-the-badge)
![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge)
![MVVM](https://img.shields.io/badge/Architecture-MVVM-0EA5E9?style=for-the-badge)

**Repository:** [Paras367/ShopSphere](https://github.com/Paras367/ShopSphere)  
**Developer:** [Paras Dhiman (CyberVex)](https://github.com/Paras367)

[Overview](#overview) · [Features](#features) · [Technology](#technology-stack) · [Architecture](#project-architecture) · [Installation](#installation) · [Author](#author)

---

## Overview

**ShopSphere** is a modern, native Android **demo storefront** developed by **Paras Dhiman (CyberVex)** as a practical Kotlin development learning project.

Built using Kotlin, Jetpack Compose and Material Design 3, ShopSphere demonstrates how a contemporary e-commerce application can be structured using modern Android development practices.

The application combines an editorial shopping experience, locally bundled product imagery, persistent guest shopping functionality, a demonstration checkout journey and optional Firebase-powered authentication and cloud synchronization.

Its visual identity revolves around a **Deep Navy & Electric Blue** design language, supported by animated interfaces, carefully structured product experiences and responsive layouts.

### Project Highlights

| Component | Implementation |
|:--|:--|
| Application | Native Android |
| Interface | Jetpack Compose + Material 3 |
| Architecture | MVVM |
| Product Catalog | 32 curated demo products |
| Image Assets | 100% locally bundled |
| Local Persistence | Room Database |
| Preferences | DataStore |
| Authentication | Firebase + Google Sign-In |
| Cloud Database | Cloud Firestore |
| Shopping Mode | Guest Demo Mode |
| Checkout | Simulated payment experience |

---

## Features

### 01. Animated Launch Experience

- Deep Navy and Electric Blue visual identity.
- Rotating orbital ring animations.
- Animated brand mark reveal.
- Progress shimmer track.
- Application version badge.
- Creator attribution.

### 02. Home Discovery Hub

- Editorial brand header.
- Delivery location selection through a bottom sheet.
- Floating search interface.
- Animated shopping cart indicator.
- Auto-advancing promotional banner carousel.
- Animated carousel pagination.
- Direct promotional category navigation.
- Shopping assurance strip:
  - Free Delivery
  - Curated Quality
  - Easy Returns
- Eight photographic shopping departments.
- Curated product collections:
  - Trending Now
  - Best Sellers
  - Special Discounts
  - Recommended for You
  - Recently Viewed

### 03. Product Catalog & Discovery

- Responsive grid and list presentation.
- Animated product interactions.
- Popularity-based sorting.
- Rating-based sorting.
- Price-based sorting.
- Advanced filtering bottom sheet.
- Price range selection.
- Minimum rating filters.
- Brand filtering.
- In-stock filtering.

### 04. Search Experience

- Dedicated search screen.
- Category selection chips.
- Recent search history.
- Popular search suggestions.
- Product discovery integration.

### 05. Product Details

- Rounded product image gallery.
- Interactive image thumbnails.
- Image position counter.
- Color and edition selection.
- Size selectors.
- Accessible quantity controls.
- Product assurance indicators.
- Alternating-row specification tables.
- Verified customer review presentation.
- Similar product recommendations.
- Live order savings calculation.
- Elevated Add to Cart and Buy Now action bar.

### 06. Shopping Cart & Wishlist

- Animated free-delivery progress indicator.
- Free delivery on qualifying orders of ₹999 or above.
- Cart quantity management.
- Individual item removal.
- Product discount calculations.
- Itemized shopping summary.
- Total savings display.
- Persistent wishlist.
- One-tap Move to Cart functionality.

### 07. Checkout & Order Management

A connected four-stage checkout experience:

**Address → Summary → Payment → Confirmation**

Features include:

- Saved delivery addresses.
- Order summary.
- Multiple simulated payment methods.
- Cash on Delivery Demo.
- UPI Demo.
- Card Demo.
- Unique order ID generation.
- Order history.
- Visual order tracking timeline.

> **Payment Disclaimer:** All checkout payment methods are simulated. No real transactions are performed, and no financial credentials are collected.

### 08. Profile & Account Management

- Guest Demo Mode by default.
- Optional Google Sign-In.
- Jetpack Credential Manager integration.
- Firebase Authentication.
- Cloud Firestore synchronization.
- Profile avatar header.
- Order, wishlist and cart statistics.
- Payment preferences.
- Notification settings.
- Help and Support FAQs.
- About screen.

### 09. Offline-First Visual Assets

ShopSphere uses locally bundled image resources instead of externally hosted product imagery.

- Product images bundled in Android resources.
- Promotional banners stored locally.
- Category photographs stored locally.
- Coil 2 integration.
- Local asset resolution through `resolveProductDrawableRes(...)`.
- Graceful fallback for legacy product and order records.
- Zero external product-image network requests.

---

## Visual Identity

![ShopSphere Design System](https://img.shields.io/badge/DESIGN%20SYSTEM-Deep%20Navy%20%2B%20Electric%20Blue-0B1220?style=for-the-badge)

| Design Element | Direction |
|:--|:--|
| Primary Identity | Deep Navy |
| Accent Identity | Electric Blue |
| UI Framework | Material Design 3 |
| Navigation | Animated Navigation Compose |
| Components | Reusable Compose Components |
| Interaction | Animated and tactile feedback |
| Layout | Responsive Grid and List |
| Images | Local Drawable Resources |

---

## Technology Stack

| Layer | Technology |
|:--|:--|
| Programming Language | Kotlin |
| UI Framework | Jetpack Compose |
| Design System | Material Design 3 |
| Architecture | MVVM |
| State Management | StateFlow |
| Lifecycle | collectAsStateWithLifecycle |
| Navigation | Navigation Compose |
| Image Loading | Coil 2 |
| Authentication | Firebase Authentication |
| Google Login | Jetpack Credential Manager |
| Cloud Persistence | Cloud Firestore |
| Local Database | Room |
| Preferences | DataStore |
| Build System | Gradle Kotlin DSL |
| Dependency Management | Gradle Version Catalog |

---

## Project Architecture

ShopSphere follows the Model-View-ViewModel (MVVM) architectural pattern.

The application separates its presentation, business logic, data access and domain responsibilities into dedicated packages.

### Architecture Overview

```text
ShopSphere
    |
    +-- Presentation Layer
    |      |
    |      +-- Jetpack Compose Screens
    |      +-- Reusable UI Components
    |      +-- Navigation
    |      +-- ViewModels
    |
    +-- Domain Layer
    |      |
    |      +-- Pricing Calculator
    |      +-- Business Logic
    |
    +-- Data Layer
           |
           +-- Repository
           |
           +-- Local Data
           |      +-- Room Database
           |      +-- DataStore
           |
           +-- Remote Data
                  +-- Firebase Authentication
                  +-- Cloud Firestore
```

### Project Structure

```text
app/src/main/
│
├── java/com/example/
│   │
│   ├── ShopSphereApp.kt
│   ├── MainActivity.kt
│   │
│   ├── auth/
│   │   └── GoogleAuthHelper.kt
│   │
│   ├── data/
│   │   ├── local/
│   │   ├── remote/
│   │   ├── repository/
│   │   └── sample/
│   │       └── SampleCatalogData.kt
│   │
│   ├── domain/
│   │   └── PricingCalculator.kt
│   │
│   ├── model/
│   │
│   ├── ui/
│   │   ├── components/
│   │   │   ├── CommonComponents.kt
│   │   │   ├── ProductCard.kt
│   │   │   └── ProductImage.kt
│   │   │
│   │   ├── navigation/
│   │   │
│   │   ├── screens/
│   │   │   ├── auth/
│   │   │   ├── cart/
│   │   │   ├── catalog/
│   │   │   ├── checkout/
│   │   │   ├── detail/
│   │   │   ├── home/
│   │   │   ├── profile/
│   │   │   ├── search/
│   │   │   └── wishlist/
│   │   │
│   │   └── theme/
│   │
│   └── viewmodel/
│
└── res/
    └── drawable/
        ├── img_banner_tech_1795888052081.jpg
        ├── img_banner_fashion_1795888051733.jpg
        ├── img_banner_home_1795888053447.jpg
        ├── img_cat_shoes.jpg
        ├── img_cat_beauty.jpg
        ├── img_cat_sports.jpg
        ├── img_cat_accessories.jpg
        └── img_cat_books.jpg
```

---

## Local Asset Strategy

ShopSphere follows a local-first image delivery approach.

Every product in `SampleCatalogData.kt` references a local drawable key instead of a remote web URL.

Example:

```kotlin
local://img_cat_shoes
```

Product detail galleries combine primary product photography with complementary local lifestyle imagery.

All visual assets are compiled into the Android application package under:

```text
app/src/main/res/drawable/
```

The `resolveProductDrawableRes(...)` resolver handles local asset mapping and provides fallback support for older product and order records.

### Benefits

- No dependency on third-party image CDNs.
- Offline image availability.
- Faster local resource access.
- Consistent visual presentation.
- Predictable asset management.

---

## Firebase & Data Security

ShopSphere supports optional authenticated cloud synchronization.

### Cloud Data Organization

```text
users/
    └── {uid}/
        ├── cartItems/
        ├── wishlist/
        ├── addresses/
        └── orders/
```

### Security Implementation

- User-scoped Firestore collections.
- Firebase Authentication.
- Google Sign-In integration.
- Anonymous authentication intentionally disabled.
- Firestore security rules.
- Database schema documentation.
- Local emulator-based security rules testing.

### Security Files

| File | Purpose |
|:--|:--|
| `firestore.rules` | Firestore access control |
| `firestore.test.js` | Security rules tests |
| `firebase-blueprint.json` | Database schema documentation |

### Run Firestore Security Tests

When the Firebase Emulator is available:

```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

---

## Installation

### Requirements

- Android Studio or compatible Android build environment.
- Android SDK.
- JDK compatible with the project's Gradle configuration.
- Firebase project (only if cloud authentication and synchronization are required).

### Step 1 — Clone Repository

```bash
git clone https://github.com/Paras367/ShopSphere.git
```

### Step 2 — Open Project

Open the cloned project directory in Android Studio.

### Step 3 — Configure Firebase (Optional)

Configure your Firebase project and place the configuration file at:

```text
app/google-services.json
```

Ensure Google Sign-In is enabled and the debug SHA-1 fingerprint is registered in your Firebase project.

### Step 4 — Build Application

On Windows:

```powershell
.\gradlew.bat assembleDebug
```

On Linux/macOS:

```bash
./gradlew assembleDebug
```

### Step 5 — Install

Install the generated debug APK on a compatible Android device or emulator.

---

## Important Project Notes

| Item | Details |
|:--|:--|
| Project Type | Educational Demo Storefront |
| Default Experience | Guest Demo Mode |
| Authentication | Optional |
| Cloud Synchronization | Firebase |
| Local Persistence | Room Database |
| Product Imagery | Locally Bundled |
| Payment Processing | Not Implemented |
| Real Orders | Not Processed |

ShopSphere is intended for learning, experimentation and demonstrating Android application development techniques. It is not presented as a production-ready commercial shopping platform.

---

## About the Project

ShopSphere was developed to explore modern Android application engineering through a comprehensive shopping application.

The project brings together:

- Native Android development.
- Kotlin programming.
- Jetpack Compose UI engineering.
- MVVM application architecture.
- Database persistence.
- Authentication systems.
- Cloud integration.
- Product discovery interfaces.
- Shopping and checkout workflows.

The primary objective is to demonstrate how multiple Android development concepts can be combined into a cohesive application.

---

## Author

### Paras Dhiman

**CyberVex · Student Developer · Software Developer**

[![GitHub](https://img.shields.io/badge/GitHub-Paras367-181717?style=for-the-badge&logo=github)](https://github.com/Paras367)

[![ShopSphere Repository](https://img.shields.io/badge/PROJECT-ShopSphere-2563EB?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Paras367/ShopSphere)

**Built with Kotlin. Designed with Compose. Developed by CyberVex.**

---

<p align="center">
<strong>ShopSphere v1.1.2</strong>
<br/>
Educational Android Development Project
<br/><br/>
© 2027 Paras Dhiman. All rights reserved.
</p>
