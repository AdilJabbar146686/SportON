<?php
/**
 * Create a simple test user for password testing
 */

// Database connection
$host = 'localhost';
$username = 'root';
$password = '';
$database = 'sporton';

try {
    $pdo = new PDO("mysql:host=$host;dbname=$database", $username, $password);
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
} catch(PDOException $e) {
    die("Connection failed: " . $e->getMessage());
}

// Create test user
$test_email = 'testuser@example.com';
$test_password = 'testpass123';
$test_name = 'Test User';

// Delete existing test user if exists
$stmt = $pdo->prepare("DELETE FROM users WHERE user_email = ?");
$stmt->execute([$test_email]);

// Insert new test user
$stmt = $pdo->prepare("INSERT INTO users (user_email, user_password, user_name, user_active_status, created_at) VALUES (?, ?, ?, 1, NOW())");
$stmt->execute([$test_email, md5($test_password), $test_name]);
$user_id = $pdo->lastInsertId();

echo "Created test user:\n";
echo "User ID: $user_id\n";
echo "Email: $test_email\n";
echo "Password: $test_password\n";
echo "Password Hash: " . md5($test_password) . "\n";
echo "Ready for testing!\n";
?>
