# 🚀 Login & Register API - Testing Guide (For Flutter Developers)

## ✅ What I Fixed:
1. **Backend database connection** - Now connected to your local MySQL
2. **Password verification** - Now works with MD5 passwords (original format)
3. **API endpoints** - Login and Register ready to use

---

## 📱 HOW TO TEST (Step-by-Step for Non-Java Developers)

### **Option 1: Test on Android Emulator (Recommended)**

#### **Step 1: Open the Android Project**
1. Open **Android Studio**
2. Click **File** → **Open**
3. Select: `D:\sporton-project\sporton-mobile-2025-new-main`
4. Click **OK**
5. Wait for "Gradle Sync" to finish (bottom right corner - shows progress)

#### **Step 2: Start the Emulator**
1. Look for the device dropdown at the top (next to the green play button)
2. If no device showing, click **Device Manager** (phone icon) → **Create Device**
3. Choose any phone (like Pixel 4) → Click **Next** → **Finish**

#### **Step 3: Run the App**
1. Click the green **Play** button ▶ at the top
2. Wait for app to build and install (1-2 minutes first time)
3. App will open automatically

#### **Step 4: Test Login**
1. App should show login screen
2. Try to login with:
   - **Email:** `user@user.com`
   - **Password:** You'll need to check what password was set

**If you see an error about the server, that means the app is trying to connect to the old server (`twoconnect.me`). Let me know and I'll fix that.**

---

### **Option 2: Quick Test Without Android Studio**

#### **If you don't have Android Studio or want a faster test:**

**I can create a simple web page for you to test the backend APIs directly.**
**Just open it in your browser and test login/register.**

Would you prefer this option?

---

## 🔧 Current Status:

✅ Backend database: **Connected**  
✅ Backend login API: **Fixed** (supports MD5 passwords)  
✅ Backend register API: **Ready**  
⚠️ Android app: **Still pointing to old server** (needs update for local testing)

---

## 📝 Next Steps:

**Choose one:**

**A) Test with Android Studio** (see steps above)
- Pros: Tests the actual app
- Cons: Takes longer, need to set up emulator

**B) Test with web page** (I can create for you)
- Pros: Very fast, just open in browser
- Cons: Doesn't test the actual Android app

**Which option do you prefer?**

