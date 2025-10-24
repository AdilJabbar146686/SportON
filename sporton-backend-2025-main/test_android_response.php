<?php
// Test what Android app receives for adil111 registration
echo "=== TESTING ANDROID APP RESPONSE ===\n";

// Test data exactly as Android app would send
$postData = [
    'user_email' => 'adil111@gmail.com',
    'user_name' => 'adil111',
    'user_login_name' => 'adil111',
    'user_password' => 'password123',
    'device_id' => 'android-device-' . time()
];

echo "1. Testing with exact Android app data:\n";
foreach ($postData as $key => $value) {
    echo "   - $key: $value\n";
}

// Test API call
$url = 'http://localhost:8080/mobile/register';
$options = [
    'http' => [
        'header' => "Content-type: application/x-www-form-urlencoded\r\n",
        'method' => 'POST',
        'content' => http_build_query($postData)
    ]
];

$context = stream_context_create($options);
$result = file_get_contents($url, false, $context);

if ($result === FALSE) {
    echo "\n❌ API call failed\n";
    echo "Error: " . error_get_last()['message'] . "\n";
} else {
    echo "\n✅ API Response received:\n";
    echo $result . "\n";
    
    // Parse and validate response
    $response = json_decode($result, true);
    if ($response) {
        echo "\n2. Parsed Response Analysis:\n";
        echo "   - responseCode: " . ($response['responseCode'] ?? 'MISSING') . "\n";
        echo "   - message: " . ($response['message'] ?? 'MISSING') . "\n";
        
        if (isset($response['user'])) {
            echo "   - user object: PRESENT\n";
            $user = $response['user'];
            echo "     * user_id: " . ($user['user_id'] ?? 'MISSING') . "\n";
            echo "     * user_name: " . ($user['user_name'] ?? 'MISSING') . "\n";
            echo "     * user_email: " . ($user['user_email'] ?? 'MISSING') . "\n";
            echo "     * user_image: " . ($user['user_image'] ?? 'MISSING') . "\n";
        } else {
            echo "   - user object: MISSING\n";
        }
        
        // Check if Android app would navigate
        if (($response['responseCode'] ?? '') == '1' && isset($response['user'])) {
            echo "\n✅ Android app SHOULD navigate to next screen\n";
            echo "   - Response code is 1 (success)\n";
            echo "   - User object is present\n";
        } else {
            echo "\n❌ Android app would NOT navigate\n";
            echo "   - Response code: " . ($response['responseCode'] ?? 'MISSING') . "\n";
            echo "   - User object: " . (isset($response['user']) ? 'PRESENT' : 'MISSING') . "\n";
        }
    } else {
        echo "\n❌ Invalid JSON response\n";
    }
}

echo "\n3. Checking if user exists in database:\n";
try {
    $pdo = new PDO('mysql:host=localhost;dbname=sporton', 'root', '');
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    
    $stmt = $pdo->prepare('SELECT user_id, user_name, user_email, user_added FROM tbl_users WHERE user_email = ?');
    $stmt->execute(['adil111@gmail.com']);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if ($user) {
        echo "✅ User exists in database:\n";
        echo "   - ID: " . $user['user_id'] . "\n";
        echo "   - Name: " . $user['user_name'] . "\n";
        echo "   - Email: " . $user['user_email'] . "\n";
        echo "   - Added: " . $user['user_added'] . "\n";
    } else {
        echo "❌ User not found in database\n";
    }
    
} catch (PDOException $e) {
    echo "❌ Database error: " . $e->getMessage() . "\n";
}

echo "\n=== TEST COMPLETE ===\n";
?>


