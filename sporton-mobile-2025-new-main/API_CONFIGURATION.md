# 🔧 API Configuration Guide

## 📱 Android App API URL Configuration

The Android app is now configured to use the **CodeIgniter backend** instead of the old backend.

### 📍 Current Configuration

**File:** `app/src/main/java/com/dev/sporton/common/data/SportsOnConstants.java`

**Current Setting:**
```java
public static final String BASE_VPS_URL = "http://localhost:8080/";
```

### 🌐 API Endpoints

With the current configuration, the app will use these CodeIgniter API endpoints:

- **Login:** `http://localhost:8080/mobile/login`
- **Register:** `http://localhost:8080/mobile/register`
- **Forgot Password:** `http://localhost:8080/mobile/forgot_password`
- **Personal Profile:** `http://localhost:8080/mobile/personal_profile`
- **Public Profile:** `http://localhost:8080/mobile/public_profile`
- **Update User:** `http://localhost:8080/mobile/update_user`
- **Change Password:** `http://localhost:8080/mobile/change_password`

### 🔄 How to Change API URL

#### For Development (Local Testing):
```java
public static final String BASE_VPS_URL = "http://localhost:8080/";
```

#### For Production (Live Server):
```java
public static final String BASE_VPS_URL = "http://your-server-ip:8080/";
// OR
public static final String BASE_VPS_URL = "http://your-domain.com:8080/";
```

#### For Different Environments:
```java
// Development
public static final String BASE_VPS_URL = "http://localhost:8080/";

// Staging
public static final String BASE_VPS_URL = "http://staging-server.com:8080/";

// Production
public static final String BASE_VPS_URL = "http://production-server.com:8080/";
```

### 📋 Steps to Update URL:

1. **Open the file:** `app/src/main/java/com/dev/sporton/common/data/SportsOnConstants.java`
2. **Find line 15:** `public static final String BASE_VPS_URL = "http://localhost:8080/";`
3. **Replace with your server URL:** `public static final String BASE_VPS_URL = "http://your-server-url/";`
4. **Build and install the APK**

### ✅ Verification

After updating the URL, verify the endpoints are working:

1. **Test Login API:** `POST {BASE_VPS_URL}mobile/login`
2. **Test Register API:** `POST {BASE_VPS_URL}mobile/register`
3. **Test Profile API:** `POST {BASE_VPS_URL}mobile/personal_profile`

### 🚀 Ready for Production

The Android app is now fully configured to work with the CodeIgniter backend. All API endpoints are properly mapped and ready for production use.

---

**Note:** Make sure your CodeIgniter backend server is running on the specified URL and port before testing the Android app.
