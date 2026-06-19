# TikiShop Android App - Implementation Guide

## Project Overview
This is an Android implementation of the TikiShop mobile app, which serves as a client for the WebService-TikiShop REST API (built with Node.js/Express/Prisma).

**Architecture**: Java + Groovy with Material Design Components, Retrofit, Glide, and MVVM pattern.

---

## Project Structure

```
tiki_app/
├── app/src/main/
│   ├── java/com/ptithcm/tiki_app/
│   │   ├── data/
│   │   │   ├── model/              ← POJO data classes
│   │   │   │   ├── Product.java
│   │   │   │   ├── Category.java
│   │   │   │   ├── User.java
│   │   │   │   ├── CartItem.java
│   │   │   │   ├── Order.java
│   │   │   │   ├── AuthResponse.java
│   │   │   │   ├── ProductListResponse.java
│   │   │   │   ├── LoginRequest.java
│   │   │   │   ├── RegisterRequest.java
│   │   │   │   └── ... (other request/response models)
│   │   │   └── network/
│   │   │       ├── TikiApiService.java    ← Retrofit API interface
│   │   │       └── ApiClient.java         ← Retrofit configuration
│   │   ├── ui/
│   │   │   ├── home/
│   │   │   │   ├── HomeFragment.java
│   │   │   │   └── HomeViewModel.java
│   │   │   ├── search/
│   │   │   │   └── SearchFragment.java
│   │   │   ├── cart/
│   │   │   │   └── CartFragment.java
│   │   │   ├── account/
│   │   │   │   └── AccountFragment.java
│   │   │   └── adapters/
│   │   │       └── ProductAdapter.java
│   │   ├── utils/
│   │   │   └── AuthPrefs.java          ← SharedPreferences wrapper
│   │   └── MainActivity.java           ← Main activity with navigation
│   └── res/
│       ├── layout/
│       │   ├── activity_main.xml
│       │   ├── fragment_home.xml
│       │   ├── fragment_search.xml
│       │   ├── fragment_cart.xml
│       │   ├── fragment_account.xml
│       │   └── item_product.xml
│       ├── values/
│       │   ├── colors.xml
│       │   ├── themes.xml
│       │   └── strings.xml
│       ├── menu/
│       │   └── bottom_nav_menu.xml
│       ├── drawable/
│       │   ├── ic_home.xml
│       │   ├── ic_search.xml
│       │   ├── ic_cart.xml
│       │   ├── ic_account.xml
│       │   └── ... (other drawables)
│       └── navigation/
│           └── nav_graph.xml
└── build.gradle (app-level)
```

---

## Key Features Implemented

### 1. **Data Layer**
- **POJO Models**: Fully typed data classes matching the REST API schema
- **Retrofit Service**: Complete API interface with all endpoints
- **ApiClient**: Singleton Retrofit instance with OkHttp interceptor for Bearer token authentication

### 2. **Authentication**
- **AuthPrefs**: SharedPreferences wrapper to store/retrieve auth tokens and user data
- **Automatic Token Injection**: All API requests include `Authorization: Bearer <token>` header
- **Auto-login**: Token is restored on app startup from SharedPreferences

### 3. **UI Layer**
- **Bottom Navigation**: 4 main tabs (Home, Search, Cart, Account)
- **Fragment Navigation**: Using Android Navigation Component
- **Material Design**: Material Components for modern UI

### 4. **Home Screen**
- Search bar with app logo
- Hero banner section
- Category horizontal scroll
- Product grid (2 columns)
- Pull-to-refresh functionality
- Load more button

### 5. **Product Display**
- Product card with image, name, price, rating, and sold count
- Image loading with Glide (with placeholder)
- Vietnamese currency formatting (₫)
- Click handling for navigation

### 6. **Other Screens**
- **Search**: Search input with product grid results
- **Cart**: Product list with subtotal and checkout button
- **Account**: User info display with logout option

---

## Dependencies Added

```gradle
// Networking
implementation 'com.squareup.retrofit2:retrofit:2.9.0'
implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
implementation 'com.squareup.okhttp3:logging-interceptor:4.12.0'

// Image Loading
implementation 'com.github.bumptech.glide:glide:4.16.0'

// UI Components
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'

// Navigation
implementation 'androidx.navigation:navigation-fragment:2.7.6'
implementation 'androidx.navigation:navigation-ui:2.7.6'

// ViewModel + LiveData
implementation 'androidx.lifecycle:lifecycle-viewmodel:2.7.0'
implementation 'androidx.lifecycle:lifecycle-livedata:2.7.0'
implementation 'androidx.activity:activity:1.8.1'

// SharedPreferences
implementation 'androidx.security:security-crypto:1.1.0-alpha06'
```

---

## Backend Configuration

The app connects to the REST API via:
- **Development (Emulator)**: `http://10.0.2.2:3000` (Android Emulator gateway)
- **Physical Device**: Update `BASE_URL` in `build.gradle` to your server IP (e.g., `http://192.168.x.x:3000`)
- **Production**: Update to HTTPS endpoint in `build.gradle`

---

## API Endpoints Used

### Authentication
```
POST   /api/auth/register
POST   /api/auth/login
GET    /api/auth/me
```

### Products
```
GET    /api/products              (with pagination & filtering)
GET    /api/products/slug/{slug}
GET    /api/categories
GET    /api/categories/{slug}
GET    /api/search
```

### Cart (Requires Authentication)
```
GET    /api/cart
POST   /api/cart
PATCH  /api/cart/{id}
DELETE /api/cart/{id}
POST   /api/cart/clear/all
```

### Orders (Requires Authentication)
```
GET    /api/orders
POST   /api/orders/checkout
GET    /api/orders/{id}
```

### User (Requires Authentication)
```
PATCH  /api/user/profile
POST   /api/user/change-password
```

---

## Next Steps to Complete Implementation

### Phase 2: Authentication
1. Create **LoginActivity** & **RegisterActivity**
2. Implement login/register API calls
3. Save token using `AuthPrefs` on successful login
4. Add auto-login redirect flow

### Phase 3: Product Details & Cart
1. Create **ProductDetailActivity** with ViewPager for images
2. Implement "Add to Cart" functionality
3. Complete **CartFragment** with add/remove/update logic
4. Create **CheckoutActivity** for order placement

### Phase 4: Orders & Account
1. Complete **OrdersFragment** to list user orders
2. Create **OrderDetailActivity** for order tracking
3. Implement profile editing in **AccountFragment**
4. Add change password functionality

### Phase 5: Search & Filtering
1. Complete **SearchFragment** with search API integration
2. Add category filtering
3. Add price range filtering
4. Add sorting options

---

## UI Theme & Styling

**Color Scheme**:
- Primary: Tiki Blue (`#1A94FF`)
- Secondary: Price Red (`#F53D2D`)
- Background: Light Gray (`#F4F6F8`)
- Card: White (`#FFFFFF`)
- Text Primary: Dark Gray (`#1A1A1A`)
- Text Secondary: Medium Gray (`#707070`)

**Material Design Styles**:
- Primary button (solid Tiki blue)
- Outline button (blue stroke)
- Card view with elevation
- Text input with outlined box style

---

## Testing the App

### Build & Run
```bash
cd D:\Code Mobile App\tiki_app
.\gradlew.bat build              # Build the project
.\gradlew.bat installDebug       # Install on emulator/device
```

### Update Backend URL
Edit `app/build.gradle` (line with `BASE_URL`):
```gradle
buildConfigField "String", "BASE_URL", '"http://YOUR_IP:3000"'
```

### Check Build Reports
```
file:///D:/Code Mobile App/tiki_app/build/reports/lint-results-debug.html
```

---

## Important Notes

1. **Manifest Permissions**: `android.permission.INTERNET` is already added
2. **Cleartext Traffic**: Enabled for development (HTTP). Disable for production in `AndroidManifest.xml`
3. **Data Binding**: Enabled in `build.gradle` for view binding support
4. **ViewBinding**: Used in all fragments/activities for type-safe view references
5. **Minimum SDK**: 26+ required for adaptive icons
6. **Java Version**: 17 (modern Java with helpful features)

---

## TODO Checklist

- [ ] Phase 1: Foundation (✓ Completed)
- [ ] Phase 2: Authentication & Login
- [ ] Phase 3: Product Details & Cart
- [ ] Phase 4: Orders & Account Profile
- [ ] Phase 5: Search & Advanced Filtering
- [ ] Phase 6: Testing & Bug Fixes
- [ ] Phase 7: Performance Optimization
- [ ] Phase 8: Release Build & Publishing

---

## Build Status
✅ **BUILD SUCCESSFUL** - All dependencies resolved, layouts validated, fragments compiled.

Ready for Phase 2 authentication implementation!

