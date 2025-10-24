# 🧪 Test Event Creation - Step by Step

## 📋 Complete Testing Steps:

### **Step 1: Make Sure Backend is Ready**

**1.1 Check XAMPP is Running:**
```
- Open XAMPP Control Panel
- Apache: GREEN ✅
- MySQL: GREEN ✅
```

**1.2 Check Sports Exist:**
```
Open: http://localhost/check_sports.php
Should show: "Total sports found: 20"

If not:
Open: http://localhost/add_sports_final.php
Then refresh
```

**1.3 Test API:**
```
Open: http://localhost/mobile_api.php?action=test_connection
Should show: {"responseCode":1,"message":"Connection successful!"...}
```

---

### **Step 2: Login to App**

```
1. Open app in emulator
2. Login with your account
3. Should see event listing screen
4. Ready to create event ✅
```

---

### **Step 3: Create New Event**

**3.1 Click Create Event Button:**
```
- Look for "+" button (usually bottom-right)
- Or "Create Event" in menu
- Click it
```

**3.2 Check What Opens:**
```
Should see: "New Event" or "Create Event" screen
If you see verification error:
  - Logout
  - Run: http://localhost/activate_all_users.php
  - Login again
```

---

### **Step 4: Fill Event Details**

**4.1 Event Title:**
```
Enter: "Basketball Game at Central Park"
```

**4.2 Description:**
```
Enter: "Join us for a friendly basketball game. All skill levels welcome!"
```

**4.3 Category Selection:**
```
THIS IS WHERE THE ISSUE IS!

You should see:
- Radio buttons for each sport
- With icons (if available)
- Like: ⚽ Football, 🏀 Basketball, etc.

Currently showing:
- Only text names
- No icons visible

I'll fix this below.
```

**4.4 Location:**
```
Option A - Type Manually:
  Enter: "Central Park, New York"

Option B - Use Map (if map button shows):
  1. Click 🗺️ map button
  2. Tap on map
  3. Click Confirm
  4. Address auto-fills
```

**4.5 Start Date & Time:**
```
1. Click on "Start Date" field
2. Select date from calendar
3. Click OK
4. Select time
5. Click OK
6. Should show: "2025-10-25 14:00:00"
```

**4.6 End Date & Time:**
```
1. Click on "End Date" field
2. Select date (same or later than start)
3. Click OK
4. Select time
5. Click OK
```

**4.7 Additional Parameters (Click to expand):**
```
- Privacy: Public / Friends Only
- Gender: All / Male / Female
- Min Players: 4
- Price: 0 (free) or enter amount
```

**4.8 Event Image (Optional):**
```
1. Click camera/upload icon
2. Select Gallery or Camera
3. Choose image
4. Image appears
```

---

### **Step 5: Submit Event**

```
1. Scroll to bottom
2. Click "Submit" or "Create Event" button
3. Wait for response
```

**Expected Results:**
```
✅ "Event created successfully!"
✅ Goes back to event list
✅ Your new event appears in the list
```

**If Error:**
```
Check Logcat for error message
Common issues:
- Missing required fields
- Invalid date format
- No category selected
- No location entered
```

---

### **Step 6: Verify Event Was Created**

**6.1 Check Event List:**
```
Your event should appear at the top of the list
Should show:
- Event title
- Location
- Date/time
- Category
- Image (if uploaded)
```

**6.2 Check Database:**
```
Open: http://localhost/view_database.php
OR
Open: http://localhost/phpmyadmin
  → sporton → tbl_events
  → Should see your event
```

---

## 🐛 **Category UI Issue - Fix Needed:**

### **Problem:**
Only category names showing, no icons

### **Why:**
Icons need to be in drawable resources, or code needs fallback

### **What You See:**
```
Category Section:
○ Football       (text only, no icon)
○ Basketball     (text only, no icon)
○ Tennis         (text only, no icon)
```

### **What You Should See:**
```
Category Section:
○ ⚽ Football    (with icon)
○ 🏀 Basketball (with icon)
○ 🎾 Tennis     (with icon)
```

---

## 🔧 **Quick Diagnostic:**

### **Check Logcat for Category Loading:**

```
Android Studio → Logcat
Filter: "CreateEvent" or "category"

Look for:
"Icon not found for: football, using text only"

This tells us if icons are missing from drawable folder.
```

---

## ✅ **What Should Work (Even Without Icons):**

The categories should still be **functional** even without icons:
- [ ] Radio buttons display
- [ ] Category names show
- [ ] Can select a category
- [ ] Selected category highlighted
- [ ] Event saves with category_id

---

## 📊 **Common Issues & Solutions:**

### **Issue 1: "Please verify your account"**
```
Solution:
1. Open: http://localhost/activate_all_users.php
2. Logout from app
3. Login again
4. Should work now ✅
```

### **Issue 2: "No categories showing"**
```
Solution:
1. Check: http://localhost/check_sports.php
2. If empty: http://localhost/add_sports_final.php
3. Restart app
4. Categories should load ✅
```

### **Issue 3: "Event not submitting"**
```
Check Logcat for:
- "Missing required field"
- API response errors

Make sure all required fields filled:
- Title ✅
- Description ✅
- Category ✅
- Location ✅
- Start Date ✅
```

### **Issue 4: "Map button not showing"**
```
Rebuild app:
1. Build → Clean Project
2. Build → Rebuild Project
3. Run
4. Map button should appear ✅
```

---

## 🎯 **Expected Complete Flow:**

```
1. Click "+" Create Event
   ↓
2. Fill Title & Description
   ↓
3. Select Category (Football, Basketball, etc.)
   ↓
4. Enter Location (type or use map)
   ↓
5. Select Start Date & Time
   ↓
6. Select End Date & Time
   ↓
7. Set Parameters (optional)
   ↓
8. Upload Image (optional)
   ↓
9. Click Submit
   ↓
10. "Event created successfully!" ✅
   ↓
11. Event appears in list
   ↓
12. Click on event to view details
   ↓
13. All data saved correctly ✅
```

---

## 📝 **What to Report:**

If event creation fails, tell me:

1. **At which step did it fail?**
2. **What error message showed?**
3. **Check Logcat** - any errors?
4. **Are categories showing?** (even without icons)
5. **Did you fill all required fields?**

---

## 🚀 **Start Testing Now:**

1. **Make sure XAMPP running**
2. **Open:** http://localhost/check_sports.php (verify 20 sports)
3. **Open app**
4. **Login**
5. **Click Create Event**
6. **Follow steps above**
7. **Report any issues!**

---

## ✅ Quick Checklist Before Testing:

- [ ] XAMPP Apache running
- [ ] XAMPP MySQL running
- [ ] 20 sports in database (check_sports.php)
- [ ] User account active (activate_all_users.php)
- [ ] App running in emulator
- [ ] Logged in successfully

**Now try creating an event and let me know what happens at each step!** 🎯

