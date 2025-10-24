================================================================================
                  🗺️ GOOGLE MAPS API KEY SETUP GUIDE
================================================================================

## 🔴 CURRENT ISSUE:
Map UI loads correctly but map tiles are blank/beige.
This means the API key needs to be enabled and configured.

## ✅ YOUR API KEY INFO:
```
Current Key: AIzaSyBFaSKWZhKTOC7vZF6m5eUVkKr_lxN29nI
Package Name: com.dev.sporton
SHA-1 Fingerprint: 3F:34:31:99:CE:A5:80:D4:A8:26:36:7D:81:B6:31:DC:56:EF:C4:AB
```

================================================================================
                        🚀 SETUP STEPS (5 MINUTES)
================================================================================

### STEP 1: Go to Google Cloud Console
```
https://console.cloud.google.com/
```

If you don't have a Google Cloud account, create one (free tier available).

---

### STEP 2: Enable Maps SDK for Android

**Go to:**
```
https://console.cloud.google.com/google/maps-apis/api-list
```

**Search for:** "Maps SDK for Android"

**Click:** ENABLE button

✅ This allows your app to display maps

---

### STEP 3: Configure Your API Key

**Go to:**
```
https://console.cloud.google.com/google/maps-apis/credentials
```

**Find your key:**
`AIzaSyBFaSKWZhKTOC7vZF6m5eUVkKr_lxN29nI`

**Click:** ✏️ (Edit icon)

---

### STEP 4: Set Application Restrictions

**In the API key edit page:**

1. **Scroll to "Application restrictions"**

2. **Select:** "Android apps"

3. **Click:** "+ ADD AN ITEM"

4. **Enter:**
   ```
   Package name: com.dev.sporton
   SHA-1 certificate fingerprint: 3F:34:31:99:CE:A5:80:D4:A8:26:36:7D:81:B6:31:DC:56:EF:C4:AB
   ```

5. **Click:** "DONE"

---

### STEP 5: Set API Restrictions

**In the same edit page:**

1. **Scroll to "API restrictions"**

2. **Select:** "Restrict key"

3. **Check:** "Maps SDK for Android"

4. **Click:** "SAVE" at the bottom

---

### STEP 6: Wait & Test

**⏱️ Wait:** 2-5 minutes for changes to propagate

**Then:**
1. Close and reopen your app
2. Go to Create Event
3. Tap map icon
4. ✅ Map should now display!

================================================================================
                    📋 QUICK COPY-PASTE VALUES
================================================================================

**For Google Cloud Console:**

```
Package name:
com.dev.sporton

SHA-1 fingerprint:
3F:34:31:99:CE:A5:80:D4:A8:26:36:7D:81:B6:31:DC:56:EF:C4:AB

API to enable:
Maps SDK for Android
```

================================================================================
                  🆓 DOES THIS COST MONEY?
================================================================================

### FREE TIER:
- ✅ **$200 free credit per month**
- ✅ First 28,500 map loads FREE
- ✅ Perfect for testing/development
- ✅ **No billing needed for basic testing!**

### WHAT WE USE:
- ✅ Maps SDK for Android (covered by free tier)
- ❌ Places API (NOT USED - we disabled search to avoid this!)

### BILLING:
- **For testing:** You likely won't hit limits
- **For production:** May need billing if you get many users
- **Current setup:** Free tier should be sufficient

================================================================================
                  🔧 ALTERNATIVE: CREATE NEW API KEY
================================================================================

If you want to start fresh:

### 1. Create New Key:
```
https://console.cloud.google.com/google/maps-apis/credentials
→ CREATE CREDENTIALS
→ API Key
```

### 2. Copy the new key

### 3. Update your project:

**Edit file:**
```
sporton-mobile-2025-new-main/app/src/main/res/values/google_maps_api.xml
```

**Replace line 11 with your new key:**
```xml
<string name="google_maps_key" translatable="false">YOUR_NEW_KEY_HERE</string>
```

### 4. Follow Steps 2-6 above with your new key

================================================================================
                  ✅ CHECKLIST
================================================================================

Complete each step:

□ Logged into Google Cloud Console
□ Enabled "Maps SDK for Android"
□ Found API key in credentials
□ Set application restrictions to "Android apps"
□ Added package name: com.dev.sporton
□ Added SHA-1: 3F:34:31:99:CE:A5:80:D4:A8:26:36:7D:81:B6:31:DC:56:EF:C4:AB
□ Set API restrictions to "Maps SDK for Android"
□ Clicked SAVE
□ Waited 2-5 minutes
□ Tested app - map now displays!

================================================================================
                  🎯 EXPECTED RESULT
================================================================================

### BEFORE (Current):
- ❌ Map area is blank/beige
- ✅ Green banner shows
- ✅ Buttons work
- ❌ No map tiles

### AFTER (Once API key configured):
- ✅ Map area shows actual map
- ✅ Streets, buildings visible
- ✅ Your location (blue dot)
- ✅ Green circle (2km radius)
- ✅ Can tap to select location
- ✅ Everything works!

================================================================================
                  🆘 TROUBLESHOOTING
================================================================================

### Issue: "Still showing blank map after 5 minutes"

**Try:**
1. Check API key is saved in Google Cloud Console
2. Verify "Maps SDK for Android" is ENABLED
3. Double-check package name: `com.dev.sporton`
4. Double-check SHA-1 fingerprint matches
5. Close app completely and reopen
6. Uninstall app and reinstall

---

### Issue: "API key not found in Google Cloud Console"

**Solution:**
Create a new API key (see "Alternative: Create New API Key" above)

---

### Issue: "Getting billing error"

**Solution:**
For basic testing, you shouldn't hit limits. But if you do:
1. Go to: https://console.cloud.google.com/billing
2. Set up billing with $200 free credit
3. You likely won't be charged for testing

================================================================================
                  📞 NEED HELP?
================================================================================

If you're stuck on any step:
1. Screenshot the Google Cloud Console page you're on
2. Tell me what step you're stuck on
3. I'll guide you through it!

================================================================================
                  🎉 YOU'RE ALMOST THERE!
================================================================================

The map picker UI is working perfectly!
Just need to enable the API key and you're done! 🗺️✅

Follow the steps above and your map will display in 5-10 minutes!

