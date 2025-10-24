<?php
// Script to create a test user for immediate testing
require_once 'vendor/autoload.php';

use CodeIgniter\Config\Services;

echo "=== Creating Test User for SportON ===\n\n";

try {
    $db = \Config\Database::connect();
    
    // Test user data
    $testEmail = 'test@sporton.com';
    $testPassword = 'test123';
    $testName = 'Test User';
    
    // Check if user already exists
    $builder = $db->table('tbl_users');
    $builder->where('user_email', $testEmail);
    $query = $builder->get();
    
    if ($query->getNumRows() > 0) {
        echo "✓ Test user already exists: $testEmail\n";
        echo "  Password: $testPassword\n\n";
    } else {
        // Create test user
        $userData = [
            'user_email' => $testEmail,
            'user_name' => $testName,
            'user_login_name' => 'testuser',
            'user_password' => md5($testPassword),
            'user_active_status' => 1,
            'user_location' => 'Test City',
            'user_sex' => '1',
            'user_dob' => '1990-01-01',
            'user_about' => 'Test user for SportON app',
            'user_sports' => '',
            'user_image' => '',
            'user_notification' => 1,
            'user_token' => '',
            'user_social_login' => 0,
            'user_status' => 1,
            'user_added' => date('Y-m-d H:i:s')
        ];
        
        if ($db->table('tbl_users')->insert($userData)) {
            $userId = $db->insertID();
            echo "✓ Test user created successfully!\n";
            echo "  Email: $testEmail\n";
            echo "  Password: $testPassword\n";
            echo "  User ID: $userId\n\n";
        } else {
            echo "✗ Failed to create test user\n\n";
        }
    }
    
    // Also create a user with your email if you want
    echo "Would you like to create a user with your email? (y/n): ";
    $handle = fopen("php://stdin", "r");
    $line = fgets($handle);
    fclose($handle);
    
    if (trim($line) === 'y' || trim($line) === 'Y') {
        echo "Enter your email: ";
        $handle = fopen("php://stdin", "r");
        $yourEmail = trim(fgets($handle));
        fclose($handle);
        
        if (filter_var($yourEmail, FILTER_VALIDATE_EMAIL)) {
            // Check if user already exists
            $builder = $db->table('tbl_users');
            $builder->where('user_email', $yourEmail);
            $query = $builder->get();
            
            if ($query->getNumRows() > 0) {
                echo "✓ User with email $yourEmail already exists\n";
            } else {
                $yourPassword = 'password123'; // Default password
                $yourName = explode('@', $yourEmail)[0];
                
                $userData = [
                    'user_email' => $yourEmail,
                    'user_name' => $yourName,
                    'user_login_name' => $yourName,
                    'user_password' => md5($yourPassword),
                    'user_active_status' => 1,
                    'user_location' => 'Your City',
                    'user_sex' => '',
                    'user_dob' => '',
                    'user_about' => 'Welcome to SportON!',
                    'user_sports' => '',
                    'user_image' => '',
                    'user_notification' => 1,
                    'user_token' => '',
                    'user_social_login' => 0,
                    'user_status' => 1,
                    'user_added' => date('Y-m-d H:i:s')
                ];
                
                if ($db->table('tbl_users')->insert($userData)) {
                    echo "✓ User created with your email!\n";
                    echo "  Email: $yourEmail\n";
                    echo "  Password: $yourPassword\n";
                    echo "  (You can change the password later in the app)\n\n";
                } else {
                    echo "✗ Failed to create user with your email\n\n";
                }
            }
        } else {
            echo "✗ Invalid email format\n\n";
        }
    }
    
    echo "=== Test Users Ready ===\n";
    echo "You can now test the app with these credentials:\n";
    echo "1. Email: test@sporton.com, Password: test123\n";
    echo "2. Or register with your own email in the app\n\n";
    
} catch (Exception $e) {
    echo "✗ Error: " . $e->getMessage() . "\n";
}
?>
