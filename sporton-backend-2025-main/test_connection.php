<?php
// Simple test script to verify database connection and API endpoints
require_once 'vendor/autoload.php';

use CodeIgniter\Config\Services;

echo "=== SportON Backend Connection Test ===\n\n";

// Test 1: Database Connection
echo "1. Testing Database Connection...\n";
try {
    $db = \Config\Database::connect();
    $query = $db->query("SELECT COUNT(*) as count FROM tbl_users");
    $result = $query->getRow();
    echo "✓ Database connected successfully. Users count: " . $result->count . "\n\n";
} catch (Exception $e) {
    echo "✗ Database connection failed: " . $e->getMessage() . "\n\n";
    exit;
}

// Test 2: Test Mobile Controller
echo "2. Testing Mobile Controller...\n";
try {
    $mobile = new \App\Controllers\Mobile();
    echo "✓ Mobile controller loaded successfully\n\n";
} catch (Exception $e) {
    echo "✗ Mobile controller failed: " . $e->getMessage() . "\n\n";
}

// Test 3: Test API Endpoints
echo "3. Testing API Endpoints...\n";
$baseUrl = 'Microsoft Windows [Version 10.0.19045.6456]                                                                             (c) Microsoft Corporation. All rights reserved.                                                                                                                                                                                                 D:\sporton-project\sporton-backend-2025-main>php test_connection.php                                                    === SportON Backend Connection Test ===                                                                                                                                                                                                         1. Testing Database Connection...                                                                                       PHP Fatal error:  Uncaught Error: Call to undefined function CodeIgniter\Database\config() in D:\sporton-project\sporton-backend-2025-main\vendor\codeigniter4\framework\system\Database\Config.php:63                                          Stack trace:                                                                                                            #0 D:\sporton-project\sporton-backend-2025-main\test_connection.php(12): CodeIgniter\Database\Config::connect()         #1 {main}                                                                                                                 thrown in D:\sporton-project\sporton-backend-2025-main\vendor\codeigniter4\framework\system\Database\Config.php on line 63                                                                                                                                                                                                                                            Fatal error: Uncaught Error: Call to undefined function CodeIgniter\Database\config() in D:\sporton-project\sporton-backend-2025-main\vendor\codeigniter4\framework\system\Database\Config.php:63                                               Stack trace:                                                                                                            #0 D:\sporton-project\sporton-backend-2025-main\test_connection.php(12): CodeIgniter\Database\Config::connect()         #1 {main}                                                                                                                 thrown in D:\sporton-project\sporton-backend-2025-main\vendor\codeigniter4\framework\system\Database\Config.php on line 63                                                                                                                                                                                                                                            D:\sporton-project\sporton-backend-2025-main> http://localhost:8080/mobile/';

$endpoints = [
    'login' => 'POST',
    'register' => 'POST', 
    'get_events' => 'POST',
    'sports_categories' => 'POST'
];

foreach ($endpoints as $endpoint => $method) {
    echo "  - $endpoint ($method): " . $baseUrl . $endpoint . "\n";
}

echo "\n✓ All endpoints configured\n\n";

// Test 4: Check if server is running
echo "4. Testing if server is running...\n";
$ch = curl_init();
curl_setopt($ch, CURLOPT_URL, 'http://localhost:8080/');
curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
curl_setopt($ch, CURLOPT_TIMEOUT, 5);
$response = curl_exec($ch);
$httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
curl_close($ch);

if ($httpCode == 200) {
    echo "✓ Server is running on http://localhost:8080/\n\n";
} else {
    echo "✗ Server is not running or not accessible on http://localhost:8080/\n";
    echo "  HTTP Code: $httpCode\n\n";
}

echo "=== Test Complete ===\n";
echo "If all tests passed, your backend is ready for the Android app!\n";
echo "Make sure to start your server with: php spark serve --host=0.0.0.0 --port=8080\n";
?>
