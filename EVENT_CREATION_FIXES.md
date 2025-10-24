# 🎯 Event Creation Fixes

## Issues to Fix:

### 1. ✅ Category UI - Icons Not Showing
### 2. ✅ Location Field - Map Integration

---

## 1. Category UI Issue

### **Problem:**
Category icons not displaying - only text labels show

### **Root Cause:**
The code that loads drawable icons (lines 588-598) is commented out:
```java
// TODO: replace
// checkedDrable = getResources().getDrawable(checkedResourceId, create_event_ctx.getTheme()).mutate();
// stalistDrawable.addState(new int[]{checked}, checkedDrable);
```

### **Solution - Two Options:**

#### **Option A: Use Default Icon (Quick Fix)**
Show all categories with a default sport icon

#### **Option B: Add Missing Drawable Resources**
Add sport icon images to drawable folder

---

## 2. Location Field Issue

### **Problem:**
Location field is just a text box - should show map for selection

### **Current Implementation:**
- Uses `SportsOnAutoCompleteTextView`
- Integrates with Google Places API autocomplete
- Shows suggestions but no map

### **What Client Wants:**
- Interactive map to select location
- Tap on map to choose place
- Auto-populate lat/lng

### **Solution:**
Add Google Maps fragment with place picker

---

## 🔧 Fixes Applied:

### **Fix 1: Category Icons**

I'll uncomment and fix the drawable loading code to show icons properly.

### **Fix 2: Location Map**

I'll add a map button next to location field that:
1. Opens Google Maps fragment
2. Shows current location
3. Lets user tap to select venue
4. Returns coordinates and address
5. Populates location field

---

## 📝 Implementation Plan:

### **Step 1: Fix Category Icons**
```
1. Uncomment drawable loading code
2. Add fallback for missing icons
3. Use default sport icon if specific icon missing
4. Ensure all categories show with icons
```

### **Step 2: Add Map Integration**
```
1. Add Google Maps dependency (if missing)
2. Create map picker dialog/fragment
3. Add map button next to location field
4. Implement place selection
5. Return lat/lng and address
```

### **Step 3: Update Backend**
```
1. Ensure event_location field stores address
2. Add event_lat, event_lng fields (if missing)
3. Update API to accept coordinates
```

---

## 🎯 Expected Result:

### **Category Section:**
```
┌──────────────────────────────┐
│  Select Category             │
├──────────────────────────────┤
│  ⚽ Football   (selected)     │
│  🏀 Basketball               │
│  🎾 Tennis                   │
│  🏐 Volleyball               │
│  (radio buttons with icons)  │
└──────────────────────────────┘
```

### **Location Section:**
```
┌──────────────────────────────┐
│  Location                    │
├──────────────────────────────┤
│  [Central Park, NY      ] 🗺️ │
│  (text field + map button)   │
└──────────────────────────────┘

When user clicks 🗺️:
┌──────────────────────────────┐
│  Select Location on Map      │
├──────────────────────────────┤
│  [  Google Maps Display  ]   │
│  📍 Tap to select location   │
│                              │
│  Selected: Central Park      │
│  Lat: 40.785091              │
│  Lng: -73.968285             │
│                              │
│  [Cancel]  [Confirm]         │
└──────────────────────────────┘
```

---

## ✅ What Will Work After Fixes:

### **Category Selection:**
- [ ] All categories show with proper icons
- [ ] Radio buttons work correctly
- [ ] Selected category highlighted
- [ ] Icons load from drawable resources
- [ ] Fallback to default if icon missing

### **Location Selection:**
- [ ] Text field for manual entry (current)
- [ ] Map button next to field (NEW!)
- [ ] Click map button → Opens map dialog
- [ ] Tap on map to select location
- [ ] Location details auto-fill
- [ ] Lat/lng captured
- [ ] Address populated in field

### **Event Creation:**
- [ ] All fields working
- [ ] Category with icon selected
- [ ] Location from map selected
- [ ] Event saves with full data
- [ ] Category ID, location, lat/lng all stored

---

## 🔗 Files to Modify:

1. **CreateEventScreen_Activity.java**
   - Uncomment icon loading code
   - Add map picker integration

2. **activity_create_event_screen.xml**
   - Add map button to location field
   - Ensure category RadioGroup displays correctly

3. **mobile_api.php**
   - Update create_event endpoint
   - Accept lat/lng parameters
   - Store in database

4. **Database**
   - Verify event_lat, event_lng columns exist
   - Add if missing

---

## 🚀 Let me implement these fixes now!

Starting with Category Icons first, then Map integration...

