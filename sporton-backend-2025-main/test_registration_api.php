<?php
// Test registration API directly
echo "=== TESTING REGISTRATION API ===\n";

// Test data for adil111
$postData = [
    'user_email' => 'adil111@gmail.com',
    'user_name' => 'adil111',
    'user_login_name' => 'adil111',
    'user_password' => 'password123',
    'device_id' => 'android-device-' . time()
];

echo "1. Testing registration API with data:\n";
echo "   - Email: " . $postData['user_email'] . "\n";
echo "   - Username: " . $postData['user_name'] . "\n";
echo "   - Password: " . $postData['user_password'] . "\n\n";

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
    echo "❌ API call failed - server not responding\n";
    echo "Error: " . error_get_last()['message'] . "\n";
} else {
    echo "✅ API call successful!\n";
    echo "Response: " . $result . "\n";
    
    // Parse response
    $response = json_decode($result, true);
    if ($response) {
        echo "\nParsed Response:\n";
        echo "Response Code: " . ($response['responseCode'] ?? 'N/A') . "\n";
        echo "Message: " . ($response['message'] ?? 'N/A') . "\n";
        
        if (isset($response['user'])) {
            echo "User Data:\n";
            foreach ($response['user'] as $key => $value) {
                echo "   - $key: $value\n";
            }
        }
    } else {
        echo "❌ Invalid JSON response\n";
    }
}

echo "\n2. Checking database after API call...\n";

// Check database
try {
    $pdo = new PDO('mysql:host=localhost;dbname=sporton', 'root', '');
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    
    $stmt = $pdo->prepare('SELECT * FROM tbl_users WHERE user_email = ?');
    $stmt->execute(['adil111@gmail.com']);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if ($user) {
        echo "✅ User found in database after API call!\n";
        echo "   - ID: " . $user['user_id'] . "\n";
        echo "   - Name: " . $user['user_name'] . "\n";
        echo "   - Email: " . $user['user_email'] . "\n";
    } else {
        echo "❌ User still not found in database\n";
    }
    
} catch (PDOException $e) {
    echo "❌ Database error: " . $e->getMessage() . "\n";
}

echo "\n=== TEST COMPLETE ===\n";
?>


