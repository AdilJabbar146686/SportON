<?php
/**
 * Create a test user for password change testing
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

// Create or update test user
$test_email = 'passwordtest@example.com';
$test_password = 'testpassword123';
$test_name = 'Password Test User';

// Check if user exists
$stmt = $pdo->prepare("SELECT user_id FROM users WHERE user_email = ?");
$stmt->execute([$test_email]);
$existing_user = $stmt->fetch(PDO::FETCH_ASSOC);

if ($existing_user) {
    // Update existing user
    $stmt = $pdo->prepare("UPDATE users SET user_password = ?, user_name = ? WHERE user_email = ?");
    $stmt->execute([md5($test_password), $test_name, $test_email]);
    echo "<p>✅ Updated existing user with ID: " . $existing_user['user_id'] . "</p>\n";
    $user_id = $existing_user['user_id'];
} else {
    // Create new user
    $stmt = $pdo->prepare("INSERT INTO users (user_email, user_password, user_name, user_active_status, created_at) VALUES (?, ?, ?, 1, NOW())");
    $stmt->execute([$test_email, md5($test_password), $test_name]);
    $user_id = $pdo->lastInsertId();
    echo "<p>✅ Created new user with ID: " . $user_id . "</p>\n";
}

echo "<h3>Test User Details:</h3>\n";
echo "<p><strong>User ID:</strong> " . $user_id . "</p>\n";
echo "<p><strong>Email:</strong> " . $test_email . "</p>\n";
echo "<p><strong>Name:</strong> " . $test_name . "</p>\n";
echo "<p><strong>Password:</strong> " . $test_password . "</p>\n";
echo "<p><strong>Password Hash:</strong> " . md5($test_password) . "</p>\n";

echo "<h3>Ready for Testing:</h3>\n";
echo "<p>You can now use these credentials to test the change password functionality:</p>\n";
echo "<ul>\n";
echo "<li>User ID: <code>" . $user_id . "</code></li>\n";
echo "<li>Email: <code>" . $test_email . "</code></li>\n";
echo "<li>Current Password: <code>" . $test_password . "</code></li>\n";
echo "</ul>\n";
?>
