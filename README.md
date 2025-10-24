# SporTON App

## 📱 Overview
SporTON is a comprehensive sports event management mobile application built with Android and a PHP/CodeIgniter backend. The app allows users to create, discover, and participate in sports events, connect with other sports enthusiasts, and manage their sports profiles.

## 🏗️ Project Structure
```
sporton-project/
├── sporton-mobile-2025-new-main/    # Android Application
│   ├── app/                          # Main app module
│   │   └── src/                      # Source code
│   │       └── main/
│   │           ├── java/             # Java source files
│   │           ├── res/              # Android resources
│   │           └── AndroidManifest.xml
│   └── build.gradle                  # Android build configuration
│
└── sporton-backend-2025-main/       # Backend API (PHP/CodeIgniter)
    ├── app/                          # CodeIgniter application
    ├── public/                       # Public web assets
    ├── database/                     # Database migrations/seeds
    └── uploads/                      # User uploaded files
```

## ✨ Features

### Mobile App
- **User Authentication**: Register, login with email/password and social media
- **Event Management**: Create, browse, and join sports events
- **Profile Management**: Customize user profiles with sports preferences
- **Friend System**: Connect with other users, send friend requests
- **Real-time Notifications**: Stay updated on events and friend activities
- **Location-based Search**: Find events near you with Google Maps integration
- **Event Chat**: Communicate with event participants
- **Rating System**: Rate other users after events
- **Image Uploads**: Share photos from events

### Backend API
- **RESTful API**: Complete API for mobile app
- **User Management**: Authentication and profile management
- **Event CRUD**: Create, read, update, delete events
- **Friend Management**: Handle friend requests and relationships
- **Notification System**: Push notifications to mobile devices
- **Image Processing**: Upload and resize images
- **Admin Panel**: Manage users, events, and content

## 🚀 Tech Stack

### Mobile (Android)
- **Language**: Java
- **Min SDK**: 21 (Android 5.0 Lollipop)
- **Target SDK**: 30
- **Key Libraries**:
  - Google Maps SDK
  - Google Play Services
  - Volley (Networking)
  - Picasso (Image Loading)
  - Firebase Cloud Messaging

### Backend
- **Framework**: CodeIgniter 4
- **Language**: PHP 7.4+
- **Database**: MySQL 5.7+
- **Server**: Apache/Nginx with PHP-FPM
- **Dependencies**: Composer packages

## 📋 Prerequisites

### For Android Development
- Android Studio Arctic Fox or later
- JDK 8 or higher
- Android SDK with API Level 30
- Google Maps API Key
- Firebase project configuration

### For Backend Development
- PHP 7.4 or higher
- MySQL 5.7 or higher
- Composer
- Apache/Nginx web server
- XAMPP (for local development)

## 🔧 Installation & Setup

### 1. Clone the Repository
```bash
git clone https://github.com/YOUR_USERNAME/SporTON-app.git
cd SporTON-app
```

### 2. Backend Setup
```bash
cd sporton-backend-2025-main

# Install dependencies
composer install

# Configure database
cp env .env
# Edit .env with your database credentials

# Run database migrations
php spark migrate

# Start the server (if using PHP built-in server)
php spark serve
```

### 3. Mobile App Setup
```bash
cd sporton-mobile-2025-new-main

# Open in Android Studio
# File > Open > Select the sporton-mobile-2025-new-main directory

# Add your Google Maps API Key in:
# app/src/main/res/values/google_maps_api.xml

# Add Firebase configuration:
# Place google-services.json in app/ directory

# Update API base URL in:
# app/src/main/java/com/dev/sporton/common/data/SportsOnConstants.java

# Build and run the app
```

### 4. Configure API Endpoint
Update the `BASE_URL` in the Android app to point to your backend:
```java
// SportsOnConstants.java
public static final String BASE_URL = "http://your-server.com/api/";
```

## 📱 Building the APK

### Debug Build
```bash
cd sporton-mobile-2025-new-main
./gradlew assembleDebug
# APK will be in: app/build/outputs/apk/debug/
```

### Release Build
```bash
./gradlew assembleRelease
# APK will be in: app/build/outputs/apk/release/
```

## 🗄️ Database Setup
1. Import the SQL schema file (if provided)
2. Or run CodeIgniter migrations:
   ```bash
   php spark migrate
   ```

## 🔑 API Configuration
- Google Maps API Key: Required for location features
- Firebase: Required for push notifications
- Facebook App ID: Required for Facebook login (optional)

## 📖 API Documentation
The backend provides RESTful endpoints for:
- `/api/auth/register` - User registration
- `/api/auth/login` - User login
- `/api/events` - Event management
- `/api/users` - User profile management
- `/api/friends` - Friend system
- `/api/notifications` - Notifications

## 🤝 Contributing
Contributions are welcome! Please follow these steps:
1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## 📄 License
[Add your license information here]

## 👥 Contact & Support
For questions or support, please contact:
- Email: adiljabbar146686@gmail.com
- GitHub Issues: [Create an issue](https://github.com/YOUR_USERNAME/SporTON-app/issues)

## 🎯 Future Enhancements
- iOS version of the app
- Video sharing for events
- In-app payment integration
- Advanced event filtering
- Social media sharing improvements
- Multi-language support

---

**Note**: This is a complete, production-ready application. Please update configuration files with your own API keys and credentials before deploying to production.

