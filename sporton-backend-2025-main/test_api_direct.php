<?php
// Test APIs directly without server
echo "=== DIRECT API TEST (WITHOUT SERVER) ===\n";

// Include CodeIgniter bootstrap
require_once 'app/Config/Paths.php';
$paths = new Config\Paths();
require_once $paths->systemDirectory . '/bootstrap.php';

// Test registration directly
echo "\n1. Testing Registration API directly...\n";

// Simulate POST data
$_POST = [
    'user_email' => 'testdirect@example.com',
    'user_name' => 'Test Direct User',
    'user_login_name' => 'testdirect',
    'user_password' => 'password123',
    'user_location' => 'Test City',
    'user_sex' => '1',
    'user_dob' => '1990-01-01',
    'user_about' => 'Test user for direct API testing',
    'user_sports' => 'Basketball,Football'
];

// Set request method
$_SERVER['REQUEST_METHOD'] = 'POST';

// Create controller instance
$controller = new \App\Controllers\Mobile();
$controller->initController(new \CodeIgniter\HTTP\IncomingRequest(new \Config\App(), new \CodeIgniter\HTTP\URI()), new \CodeIgniter\HTTP\Response(new \Config\App()), new \CodeIgniter\Log\Logger(new \Config\Logger()));

// Capture output
ob_start();
$controller->register();
$output = ob_get_clean();

echo "Registration Response:\n";
echo $output . "\n";

// Test login directly
echo "\n2. Testing Login API directly...\n";

$_POST = [
    'user_email' => 'testdirect@example.com',
    'user_password' => 'password123'
];

ob_start();
$controller->login();
$output = ob_get_clean();

echo "Login Response:\n";
echo $output . "\n";

// Test profile update directly
echo "\n3. Testing Profile Update API directly...\n";

// First get user ID from login response
$loginResponse = json_decode($output, true);
if (isset($loginResponse['user']['user_id'])) {
    $userId = $loginResponse['user']['user_id'];
    
    $_POST = [
        'user_id' => $userId,
        'user_name' => 'Updated Test User',
        'user_about' => 'Updated about me',
        'user_location' => 'Updated City',
        'user_dob' => '1990-01-01',
        'user_sex' => '1',
        'user_sports' => 'Basketball,Football,Tennis'
    ];
    
    ob_start();
    $controller->update_user();
    $output = ob_get_clean();
    
    echo "Profile Update Response:\n";
    echo $output . "\n";
} else {
    echo "❌ Could not get user ID for profile update test\n";
}

// Test forgot password directly
echo "\n4. Testing Forgot Password API directly...\n";

$_POST = [
    'user_email' => 'testdirect@example.com'
];

ob_start();
$controller->forgot_password();
$output = ob_get_clean();

echo "Forgot Password Response:\n";
echo $output . "\n";

// Test change password directly
echo "\n5. Testing Change Password API directly...\n";

if (isset($userId)) {
    $_POST = [
        'user_id' => $userId,
        'user_old_password' => 'password123',
        'user_new_password' => 'newpassword123'
    ];
    
    ob_start();
    $controller->change_password();
    $output = ob_get_clean();
    
    echo "Change Password Response:\n";
    echo $output . "\n";
} else {
    echo "❌ Could not get user ID for change password test\n";
}

// Test get events directly
echo "\n6. Testing Get Events API directly...\n";

$_POST = [
    'user_id' => $userId ?? '1',
    'latitude' => '40.7128',
    'longitude' => '-74.0060'
];

ob_start();
$controller->get_events();
$output = ob_get_clean();

echo "Get Events Response:\n";
echo $output . "\n";

echo "\n=== DIRECT API TEST COMPLETE ===\n";
?>
