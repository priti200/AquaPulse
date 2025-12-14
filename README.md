
# AquaPulse - Water Quality Monitoring App

A novel and practical Kotlin-based Android app that leverages community participation, location-based reporting, and crowd-sourced data to track and improve water quality for neighborhoods and rural communities.

## 🌊 Overview

AquaPulse empowers citizens to contribute meaningful data on water quality, helping direct expert help to overlooked problem areas and educating the public about water safety issues in their communities.

## ✨ Key Features

### 📍 Location-Based Reporting
- GPS-tagged water quality reports from taps, wells, public fountains, or natural sources
- Anonymous reporting to encourage participation
- Photo upload capability for visual documentation
- Cloud photo storage with Firebase

### 🗺️ Interactive Map
- Real-time visualization of water quality reports
- Color-coded severity indicators
- Alert zones for areas with multiple reports
- Cluster view for high-density areas
- Real-time sync across all users

### 🎯 Issue Tracking
- Multiple issue types: discoloration, bad smell, visible pollution, etc.
- Severity levels: Low, Medium, High, Critical
- Water source categorization (tap, well, fountain, river, lake, etc.)
- Status tracking (Pending, Verified, Investigating, Resolved)
- AI-powered automatic issue detection from photos

### 🏆 Gamification & Engagement
- Community points system
- User profiles with impact statistics

### 🔔 Smart Alerts
- Real-time notifications for nearby water quality issues
- Pattern detection for recurring problems
- Community-driven and official alerts
- Push notifications via Firebase Cloud Messaging


### 🌍 Global Accessibility
- Multi-language support (English, Spanish, French, Hindi)
- Easy to add more languages
- Offline-first architecture
- Background synchronization

## 🏗️ Technical Architecture

### Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Modern declarative UI)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Dependency Injection**: Hilt
- **Database**: Room (SQLite)
- **Maps**: Google Maps SDK
- **Location**: Google Play Services Location
- **Image Loading**: Coil
- **Async**: Kotlin Coroutines & Flow
- **Navigation**: Jetpack Navigation Compose

### Project Structure
```
app/
├── data/
│   ├── local/          # Room database, DAOs, Converters
│   ├── model/          # Data models (WaterReport, UserProfile, etc.)
│   └── repository/     # Repository pattern implementations
├── di/                 # Dependency injection modules
├── ui/
│   ├── screens/        # Composable screens
│   ├── viewmodel/      # ViewModels
│   ├── navigation/     # Navigation graph
│   └── theme/          # Material3 theming
└── MainActivity.kt
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK with minimum API 24 (Android 7.0)
- Google Maps API Key

### Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd AquaPulse
   ```

2. **Get Google Maps API Key**
   - Go to [Google Cloud Console](https://console.cloud.google.com/)
   - Create a new project or select existing one
   - Enable "Maps SDK for Android"
   - Create credentials (API Key)
   - Restrict the key to Android apps

3. **Configure API Key**
   - Open `local.properties`
   - Replace `YOUR_GOOGLE_MAPS_API_KEY_HERE` with your actual API key
   ```properties
   MAPS_API_KEY=AIzaSy...your-actual-key
   ```

4. **Build and Run**
   - Open project in Android Studio
   - Sync Gradle files
   - Run on emulator or physical device

## 📱 App Screens

### Home Screen
- Dashboard with recent reports
- Active water quality alerts
- Quick access to report submission

### Map Screen
- Interactive Google Maps integration
- Markers for all water quality reports
- Alert zones visualization
- Report details on marker click

### Report Screen
- Location picker (GPS or manual)
- Water source type selection
- Issue type multi-select
- Severity rating
- Description text field
- Photo upload

### Profile Screen
- User statistics (points, reports, verified)
- Badges and achievements
- Report history
- Settings and preferences

## 🎨 Design Principles

- **Material Design 3**: Modern, accessible UI components
- **User-Centric**: Simple, intuitive interface for all age groups
- **Accessibility**: High contrast, readable fonts, screen reader support
- **Offline-First**: Local database with sync capability
- **Privacy-Focused**: Anonymous reporting by default

## ✅ Advanced Features (Phase 2 & 3 - IMPLEMENTED!)

### Phase 2: Backend Integration ✅
- ✅ **Firebase Integration** - Firestore, Storage, Cloud Messaging
- ✅ **Real-time Synchronization** - Background sync every 15 minutes
- ✅ **Push Notifications** - Location-based alerts
- ✅ **Cloud Photo Storage** - Firebase Storage with CDN
- ✅ **Offline Mode** - Works without internet, syncs when online

### Phase 3: AI & Analytics ✅
- ✅ **AI Image Analysis** - ML Kit for automatic issue detection
- ✅ **Pattern Detection** - Identify recurring issues and hotspots
- ✅ **Predictive Analytics** - Trend analysis and risk scoring
- ✅ **Multi-Language Support** - Spanish, French, Hindi + more
- ✅ **Color Analysis** - Detect water discoloration automatically
- ✅ **Severity Prediction** - AI suggests severity levels

### Phase 4: Future Enhancements
- [ ] Custom TensorFlow Lite model (higher accuracy)
- [ ] IoT sensor integration (water testing kits)
- [ ] Web dashboard for authorities
- [ ] Export reports to PDF/CSV
- [ ] Integration with weather data
- [ ] Community forums and discussions
- [ ] Social sharing features
- [ ] API for third-party integrations

## 🤝 Contributing

This is a sustainability-focused project. Contributions are welcome!

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## 📄 License

This project is open source and available under the MIT License.

## 🌍 Impact

AquaPulse aims to:
- Empower communities to monitor their water sources
- Provide early warning for water quality issues
- Direct resources to areas most in need
- Educate the public about water safety
- Create a collaborative platform for water conservation

## 📞 Support

For issues, questions, or suggestions, please open an issue on GitHub.

---

**Built with ❤️ for sustainable communities**

