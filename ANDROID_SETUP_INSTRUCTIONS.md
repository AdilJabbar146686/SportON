# 🏃 SportON Android App - Complete Setup Guide

## ✅ Everything is Configured and Ready!

I've set up everything for you. Just follow these simple steps:

---

## 🚀 Quick Start (3 Steps)

### Step 1: Start the Backend Server
**Double-click** `START_SERVER.bat`

Or run in Command Prompt:
```cmd
cd D:\sporton-project
php -S 0.0.0.0:8000
```

You should see:
```
Starting PHP server on port 8000...
Android emulator will connect to: http://10.0.2.2:8000/
```

### Step 2: Test the API
Open `TEST_API.html` in your browser

1. Click "🔌 Test Connection" - should show ✅ SUCCESS
2. Enter your email and click "📝 Register"
3. Click "🔐 Login" to test login

### Step 3: Run Android App
1. Open Android Studio
2. Open project: `D:\sporton-project\sporton-mobile-2025-new-main`
3. Run on emulator
4. Register with your email!

---

## 📱 What's Been Configured

### ✅ Backend API (`mobile_api.php`)
- ✅ Registration endpoint
- ✅ Login endpoint
- ✅ Forgot password endpoint
- ✅ Get events endpoint
- ✅ Get sports categories endpoint
- ✅ Connection test endpoint

### ✅ Android App (`SportsOnConstants.java`)
- ✅ Base URL: `http://10.0.2.2:8000/mobile_api.php?action=`
- ✅ All API endpoints configured
- ✅ CORS headers enabled
- ✅ Emulator-ready configuration

### ✅ Database
- ✅ Database: `sporton`
- ✅ All tables created
- ✅ Ready for users

---

## 🎯 API Endpoints

All endpoints are accessible via: `http://10.0.2.2:8000/mobile_api.php?action=ENDPOINT`

| Endpoint | Method | Description |
|----------|--------|-------------|
| `test_connection` | GET | Test if API is online |
| `register` | POST | Register new user |
| `login` | POST | Login user |
| `forgot_password` | POST | Reset password |
| `get_events` | GET/POST | Get all events |
| `get_sports_categories` | GET | Get sports categories |

---

## 📝 Test Credentials

After registration, use your email:
- **Email:** your-email@example.com
- **Password:** password123 (or whatever you chose)

---

## 🐛 Troubleshooting

### Server won't start
- Make sure port 8000 is not in use
- Check if MySQL is running
- Try restarting your computer

### Android app can't connect
- Make sure server is running (`START_SERVER.bat`)
- Use emulator, not real device
- Check if `10.0.2.2:8000` is accessible

### Database error
- Make sure MySQL is running
- Database name: `sporton`
- Username: `root`
- Password: (empty)

---

## ✅ Ready to Go!

1. **Start server:** Double-click `START_SERVER.bat`
2. **Test API:** Open `TEST_API.html`
3. **Run Android app:** Open in Android Studio

Everything is configured! Just start the server and run the app.

---

## 📞 Quick Reference

**Backend Server:** http://localhost:8000/mobile_api.php
**Android Emulator:** http://10.0.2.2:8000/mobile_api.php
**Test Page:** D:\sporton-project\TEST_API.html
**Start Script:** D:\sporton-project\START_SERVER.bat

---

## 🎉 You're All Set!

The app is ready to use. Just start the server and launch the Android app in the emulator.

