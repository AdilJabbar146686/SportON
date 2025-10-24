<?php
// Test registration endpoint
$url = 'http://localhost:8080/mobile/register';

$data = [
    'user_email' => 'test@example.com',
    'user_password' => 'password123',
    'user_login_name' => 'testuser',
    'user_name' => 'Test User',
    'device_id' => 'test-device-123'
];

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
    echo "Error: Could not connect to server\n";
} else {
    echo "Response: " . $result . "\n";
    
    $response = json_decode($result, true);
    if ($response['responseCode'] == 1) {
        echo "✅ Registration successful!\n";
        echo "User ID: " . $response['user']['user_id'] . "\n";
        echo "User Name: " . $response['user']['user_name'] . "\n";
        echo "User Email: " . $response['user']['user_email'] . "\n";
    } else {
        echo "❌ Registration failed: " . $response['message'] . "\n";
    }
}
?>
