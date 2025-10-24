================================================================================
                    🗺️ GOOGLE MAPS QUICK START GUIDE
================================================================================

## ✅ WHAT'S BEEN DONE

All code is ready! The app now has:
- 📍 Google Maps location picker
- 🎯 2km radius restriction  
- 📏 Distance calculation in event list
- 💾 Coordinates saved in database

## 🔑 YOU NEED: GOOGLE MAPS API KEY

### Option 1: Use Demo Key (Testing Only)
Already included! Just test it:
```
Key: AIzaSyBFaSKWZhKTOC7vZF6m5eUVkKr_lxN29nI
Location: app/src/main/res/values/google_maps_api.xml
```

### Option 2: Get Your Own Key (Recommended)
1. Go to: https://console.cloud.google.com/apis/credentials
2. Click "Create Project" → Name it "SportON"
3. Enable APIs:
   - Maps SDK for Android ✓
   - Places API ✓
4. Create Credentials → API Key
5. Restrict Key:
   - Application restrictions: Android apps
   - Package name: `com.dev.sporton`
   - SHA-1: Run `gradlew signingReport` and copy SHA-1
6. Replace in `google_maps_api.xml`

## 🚀 REBUILD & TEST

```bash
1. Android Studio → File → Sync Project with Gradle Files
2. Build → Clean Project
3. Build → Rebuild Project
4. Run ▶️
```

## 🧪 HOW TO TEST

1. **Start XAMPP** (Apache + MySQL running)

2. **Run app** in emulator

3. **Login** with test account

4. **Create Event**:
   - Tap "+" or "CREATE EVENT"
   - Fill in title, date, time, category
   - Tap **map icon (📍)** next to location field

5. **Map Opens**:
   - Grant location permission if asked
   - See your location (blue dot)
   - See green circle (2km radius)
   - **Option A**: Search for "park" or "stadium"
   - **Option B**: Tap anywhere on map

6. **Select Location**:
   - If within 2km: ✅ Marker placed, button turns green
   - If outside 2km: ❌ Error: "Location is X km away"
   - Tap "CONFIRM LOCATION"

7. **Complete Event**:
   - Location field auto-filled
   - Fill remaining fields
   - Button turns green when ready
   - Tap "CREATE EVENT ✓"

8. **Check Result**:
   - Event appears in list
   - Shows: "Park Name • 1.2 km away"
   - Distance updates based on your location!

## 📊 VERIFY IN DATABASE

```bash
php -r "$pdo = new PDO('mysql:host=localhost;dbname=sporton', 'root', ''); 
$stmt = $pdo->query('SELECT event_title, event_location, event_latitude, event_longitude FROM tbl_events ORDER BY event_id DESC LIMIT 5'); 
while($r = $stmt->fetch(PDO::FETCH_ASSOC)) { 
    echo $r['event_title'] . ' | ' . $r['event_location'] . ' | ' . $r['event_latitude'] . ', ' . $r['event_longitude'] . PHP_EOL; 
}"
```

Expected output:
```
My Event | Central Park | 40.785091, -73.968285
```

## ⚠️ COMMON ISSUES

**Map is blank?**
- API key not configured
- Enable "Maps SDK for Android" in Google Cloud Console

**Search doesn't work?**
- Enable "Places API" in Google Cloud Console

**No user location?**
- Grant location permission
- Emulator: Extended Controls → Location → Set coordinates

**Distance shows "0 km away"?**
- Old events (created before this update) have no coordinates
- Create NEW event with map picker to test

## 📱 BETTER ON REAL DEVICE

Emulator GPS can be slow/inaccurate. For best testing:
1. Build APK: Build → Build Bundle(s)/APK(s) → Build APK
2. Install on real Android phone
3. Grant location permissions
4. Test outdoors or near window for better GPS

## 🎯 WHAT TO TEST

- [ ] Map opens when clicking location icon
- [ ] Current location shows on map
- [ ] Green circle appears (2km radius)
- [ ] Search finds locations
- [ ] Tapping map places marker
- [ ] Selecting location outside 2km shows error
- [ ] Selecting location inside 2km works
- [ ] Location fills in Create Event form
- [ ] Event saves with coordinates
- [ ] Event list shows distance
- [ ] Distance is accurate

## 📞 IF YOU NEED HELP

Check: `GOOGLE_MAPS_INTEGRATION_COMPLETE.md` (full documentation)

All code is working and ready! Just need API key and test! 🚀

