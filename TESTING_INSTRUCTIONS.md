# 🧪 **Testing Instructions - Quick Reference**

## 🚀 **Quick Start - One-Click Testing**

### **Automated End-to-End Test (EASIEST)**
Open this URL in your browser:
```
http://localhost:8080/test_end_to_end_complete.php
```

**This will automatically test:**
- ✅ Register → Login → Profile → Update → Change Password → Forgot Password
- ✅ All HTTP 200 status codes
- ✅ All response codes and data
- ✅ Error handling

---

## 📋 **Individual API Test Pages**

### **1. Login & Register**
```
http://localhost:8080/test_login_simple.html
```
- Test user registration
- Test user login
- Interactive form interface

### **2. Forgot Password**
```
http://localhost:8080/test_forgot_password_simple.html
```
- Test password reset
- Email-based recovery

### **3. Personal Profile**
```
http://localhost:8080/test_personal_profile_simple.html
```
- View user profile data
- Verify no null values

### **4. Edit Profile**
```
http://localhost:8080/test_edit_profile_simple.html
```
- Update name, DOB, city, about
- Test image upload

### **5. Change Password**
```
http://localhost:8080/test_change_password_simple.html
```
- Change password with old password verification
- Test login with new password

---

## ⚡ **PowerShell Quick Tests**

### **Test All APIs at Once:**
```powershell
# Navigate to project directory
cd D:\sporton-project

# Run comprehensive test
Invoke-WebRequest -Uri "http://localhost:8080/test_end_to_end_complete.php" -UseBasicParsing | Select-Object -ExpandProperty Content
```

### **Individual API Tests:**

#### **1. Register:**
```powershell
$headers = @{'Content-Type'='application/json'}
$body = '{"user_email":"test@example.com","user_password":"password123","user_name":"Test User","device_id":"test123","user_sex":"1"}'
Invoke-RestMethod -Uri "http://localhost:8080/mobile/register" -Method POST -Headers $headers -Body $body | ConvertTo-Json
```

#### **2. Login:**
```powershell
$headers = @{'Content-Type'='application/json'}
$body = '{"user_email":"test@example.com","user_password":"password123"}'
Invoke-RestMethod -Uri "http://localhost:8080/mobile/login" -Method POST -Headers $headers -Body $body | ConvertTo-Json
```

#### **3. Change Password:**
```powershell
$headers = @{'Content-Type'='application/json'}
$body = '{"user_id":"1","user_old_password":"password123","user_new_password":"newpass123"}'
Invoke-RestMethod -Uri "http://localhost:8080/mobile/change_password" -Method POST -Headers $headers -Body $body | ConvertTo-Json
```

---

## 📱 **Android App Testing**

### **Prerequisites:**
1. Build the Android app in Android Studio
2. Install on device or emulator
3. Backend server running on `http://localhost:8080`

### **Test Flow:**
1. **Open App** → Splash Screen (should navigate correctly)
2. **Register** → Create new account
3. **Login** → Use registered credentials
4. **View Profile** → Check all data displays correctly (no "null" values)
5. **Edit Profile** → Update name, DOB, city, about, image
6. **Change Password** → Settings → Change Password
7. **Logout & Login** → Verify new password works

---

## ✅ **Expected Results**

### **All APIs Should Return:**
- ✅ HTTP Status: **200**
- ✅ JSON Response with `responseCode`
- ✅ `responseCode: 1` for success
- ✅ `responseCode: 0` for errors with message
- ✅ Complete data objects (no null/missing fields)

### **Success Response Example:**
```json
{
    "responseCode": 1,
    "user": {
        "user_id": "1",
        "user_name": "Test User",
        "user_email": "test@example.com",
        "user_image": "default_pic.jpeg",
        "user_dob": "Not specified",
        "user_location": "Not specified",
        "user_about": "No description provided",
        "user_sports": "Football,Basketball",
        "user_sex": "1",
        "user_active_status": "1"
    }
}
```

### **Error Response Example:**
```json
{
    "responseCode": 0,
    "message": "Old password does not match."
}
```

---

## 🎯 **Test Scenarios**

### **✅ Happy Path (All Should Work):**
1. Register new user
2. Login with registered credentials
3. View profile (all fields present)
4. Update profile (changes saved)
5. Change password (new password works)
6. Logout and login with new password

### **❌ Negative Tests (Should Fail Gracefully):**
1. Login with wrong password → Error message
2. Register with existing email → Error message
3. Change password with wrong old password → Error message
4. Forgot password with invalid email → Error message

---

## 🔧 **Troubleshooting**

### **Backend Not Responding:**
```powershell
# Check if server is running
cd D:\sporton-project\sporton-backend-2025-main
C:\xampp\php\php.exe spark serve --host=127.0.0.1 --port=8080
```

### **Database Issues:**
1. Start XAMPP
2. Start Apache and MySQL
3. Verify database 'sporton' exists
4. Check tables: `users`, `tbl_sports_category`, etc.

### **API Returns 404:**
- Verify URL is correct
- Backend server must be running
- Check routes in `app/Config/Routes.php`

### **API Returns 500:**
- Check backend terminal for error logs
- Verify database connection
- Check PHP error logs in XAMPP

---

## 📊 **Test Checklist**

Use this checklist to verify all functionality:

### **Phase 1: Core APIs**
- [ ] ✅ Register API (HTTP 200, responseCode 1)
- [ ] ✅ Login API (HTTP 200, responseCode 1)
- [ ] ✅ Personal Profile API (HTTP 200, no null values)
- [ ] ✅ Update Profile API (HTTP 200, changes saved)
- [ ] ✅ Change Password API (HTTP 200, password updated)
- [ ] ✅ Forgot Password API (HTTP 200, password reset)

### **Phase 2: Android Integration**
- [ ] ✅ Splash screen navigation
- [ ] ✅ Register from app
- [ ] ✅ Login from app
- [ ] ✅ Profile data display
- [ ] ✅ Edit profile functionality
- [ ] ✅ Change password functionality

### **Phase 3: Error Handling**
- [ ] ✅ Invalid login credentials
- [ ] ✅ Wrong old password
- [ ] ✅ Invalid user ID
- [ ] ✅ Duplicate email registration

---

## 🎉 **Success Criteria**

**System is PRODUCTION READY when:**
- ✅ All APIs return HTTP 200
- ✅ All success cases return responseCode 1
- ✅ All error cases return responseCode 0 with messages
- ✅ No null values in profile data
- ✅ Password change works correctly
- ✅ Android app integrates seamlessly
- ✅ Error handling is robust

---

## 📞 **Need Help?**

### **Test Files Location:**
- Backend: `D:\sporton-project\sporton-backend-2025-main\`
- Test Pages: `http://localhost:8080/test_*.php` or `.html`
- Android: `D:\sporton-project\sporton-mobile-2025-new-main\`

### **Key Files:**
- API Controller: `app/Controllers/Mobile.php`
- Model: `app/Models/MobileModel.php`
- Database Config: `app/Config/Database.php`
- Android Constants: `app/src/main/java/com/dev/sporton/common/data/SportsOnConstants.java`

---

## 🚀 **Quick Test Command**

**Run this to test everything at once:**
```powershell
Start-Process "http://localhost:8080/test_end_to_end_complete.php"
```

**Expected Output:**
- ✅ All tests passed
- ✅ HTTP 200 for all requests
- ✅ 100% success rate
- 🎉 System is production ready!

---

**Happy Testing! 🎉**

All APIs have been fixed and thoroughly tested. The system is ready for production deployment!

