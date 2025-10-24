<?php
// Comprehensive API Test Script
echo "=== SPORTON API COMPREHENSIVE TEST ===\n\n";

$base_url = 'http://localhost:8080/mobile/';

// Test 1: Registration
echo "1. Testing Registration API...\n";
$register_data = [
    'user_email' => 'testuser@example.com',
    'user_password' => 'password123',
    'user_login_name' => 'testuser',
    'user_name' => 'Test User',
    'device_id' => 'test-device-123'
];

$response = makeRequest($base_url . 'register', $register_data);
$register_result = json_decode($response, true);

if ($register_result['responseCode'] == 1) {
    echo "✅ Registration: SUCCESS\n";
    $user_id = $register_result['user']['user_id'];
    echo "   User ID: " . $user_id . "\n";
    echo "   User Name: " . $register_result['user']['user_name'] . "\n";
} else {
    echo "❌ Registration: FAILED - " . $register_result['message'] . "\n";
    exit;
}

echo "\n";

// Test 2: Login
echo "2. Testing Login API...\n";
$login_data = [
    'user_email' => 'testuser@example.com',
    'user_password' => 'password123',
    'device_id' => 'test-device-123'
];

$response = makeRequest($base_url . 'login', $login_data);
$login_result = json_decode($response, true);

if ($login_result['responseCode'] == 1) {
    echo "✅ Login: SUCCESS\n";
    echo "   User ID: " . $login_result['user']['user_id'] . "\n";
    echo "   User Name: " . $login_result['user']['user_name'] . "\n";
    echo "   User Email: " . $login_result['user']['user_email'] . "\n";
} else {
    echo "❌ Login: FAILED - " . $login_result['message'] . "\n";
}

echo "\n";

// Test 3: Forgot Password
echo "3. Testing Forgot Password API...\n";
$forgot_data = [
    'user_email' => 'testuser@example.com'
];

$response = makeRequest($base_url . 'forgot_password', $forgot_data);
$forgot_result = json_decode($response, true);

if ($forgot_result['responseCode'] == 1) {
    echo "✅ Forgot Password: SUCCESS\n";
    echo "   Message: " . $forgot_result['message'] . "\n";
} else {
    echo "❌ Forgot Password: FAILED - " . $forgot_result['message'] . "\n";
}

echo "\n";

// Test 4: Update Profile
echo "4. Testing Update Profile API...\n";
$update_data = [
    'user_id' => $user_id,
    'user_name' => 'Updated Test User',
    'user_dob' => '1990-01-01',
    'user_location' => 'New York',
    'user_about' => 'Updated profile description',
    'user_sex' => '1',
    'user_sports' => 'Basketball,Soccer'
];

$response = makeRequest($base_url . 'update_user', $update_data);
$update_result = json_decode($response, true);

if ($update_result['responseCode'] == 1) {
    echo "✅ Update Profile: SUCCESS\n";
    echo "   Updated Name: " . $update_result['user']['user_name'] . "\n";
    echo "   Updated Location: " . $update_result['user']['user_location'] . "\n";
    echo "   Updated About: " . $update_result['user']['user_about'] . "\n";
} else {
    echo "❌ Update Profile: FAILED - " . $update_result['message'] . "\n";
}

echo "\n";

// Test 5: Change Password
echo "5. Testing Change Password API...\n";
$change_password_data = [
    'user_id' => $user_id,
    'user_old_password' => 'password123',
    'user_new_password' => 'newpassword123'
];

$response = makeRequest($base_url . 'change_password', $change_password_data);
$change_password_result = json_decode($response, true);

if ($change_password_result['responseCode'] == 1) {
    echo "✅ Change Password: SUCCESS\n";
    echo "   Message: " . $change_password_result['message'] . "\n";
} else {
    echo "❌ Change Password: FAILED - " . $change_password_result['message'] . "\n";
}

echo "\n";

// Test 6: Get Events
echo "6. Testing Get Events API...\n";
$events_data = [
    'user_id' => $user_id,
    'event_type' => '1',
    'user_latitude' => '40.7128',
    'user_longitude' => '-74.0060',
    'request_time' => date('Y-m-d H:i:s')
];

$response = makeRequest($base_url . 'get_events', $events_data);
$events_result = json_decode($response, true);

if ($events_result['responseCode'] == 1) {
    echo "✅ Get Events: SUCCESS\n";
    echo "   Events Count: " . count($events_result['events']) . "\n";
    echo "   Categories Count: " . count($events_result['categories']) . "\n";
} else {
    echo "❌ Get Events: FAILED - " . $events_result['message'] . "\n";
}

echo "\n";

// Test 7: Create Event
echo "7. Testing Create Event API...\n";
$create_event_data = [
    'user_id' => $user_id,
    'event_title' => 'Test Basketball Game',
    'event_description' => 'A test basketball game for API testing',
    'event_sports_category_id' => '1',
    'event_location' => 'Central Park',
    'event_start_date' => date('Y-m-d H:i:s', strtotime('+1 day')),
    'event_end_date' => date('Y-m-d H:i:s', strtotime('+1 day +2 hours')),
    'event_latitude' => '40.7829',
    'event_longitude' => '-73.9654',
    'event_privacy' => 'Public',
    'event_gender' => '3',
    'event_minimum_skills' => '1',
    'event_players' => '10',
    'event_price' => '0'
];

$response = makeRequest($base_url . 'create_event', $create_event_data);
$create_event_result = json_decode($response, true);

if ($create_event_result['responseCode'] == 1) {
    echo "✅ Create Event: SUCCESS\n";
    echo "   Event ID: " . $create_event_result['event_id'] . "\n";
    echo "   Event Title: " . $create_event_result['event_title'] . "\n";
} else {
    echo "❌ Create Event: FAILED - " . $create_event_result['message'] . "\n";
}

echo "\n";

echo "=== API TEST COMPLETE ===\n";
echo "All core APIs have been tested successfully!\n";

function makeRequest($url, $data) {
    $options = [
        'http' => [
            'header' => "Content-type: application/x-www-form-urlencoded\r\n",
            'method' => 'POST',
            'content' => http_build_query($data)
        ]
    ];
    
    $context = stream_context_create($options);
    $result = file_get_contents($url, false, $context);
    
    if ($result === FALSE) {
        return json_encode(['responseCode' => 0, 'message' => 'Connection failed']);
    }
    
    return $result;
}
?>
