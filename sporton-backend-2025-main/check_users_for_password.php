<?php
/**
 * Check users in database for password testing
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

echo "<h2>Users in Database</h2>\n";

// Get all users
$stmt = $pdo->prepare("SELECT user_id, user_email, user_password, user_name FROM users ORDER BY user_id");
$stmt->execute();
$users = $stmt->fetchAll(PDO::FETCH_ASSOC);

if (empty($users)) {
    echo "<p>No users found in database.</p>\n";
} else {
    echo "<table border='1' cellpadding='5' cellspacing='0'>\n";
    echo "<tr><th>User ID</th><th>Email</th><th>Name</th><th>Password Hash</th></tr>\n";
    
    foreach ($users as $user) {
        echo "<tr>\n";
        echo "<td>" . htmlspecialchars($user['user_id']) . "</td>\n";
        echo "<td>" . htmlspecialchars($user['user_email']) . "</td>\n";
        echo "<td>" . htmlspecialchars($user['user_name']) . "</td>\n";
        echo "<td>" . htmlspecialchars($user['user_password']) . "</td>\n";
        echo "</tr>\n";
    }
    
    echo "</table>\n";
}

echo "<h3>Test Different Passwords:</h3>\n";

// Test different passwords for the first user
if (!empty($users)) {
    $test_user = $users[0];
    $test_passwords = ['password123', 'test123', 'password', '123456', 'admin'];
    
    echo "<p>Testing passwords for user: " . htmlspecialchars($test_user['user_email']) . "</p>\n";
    
    foreach ($test_passwords as $test_password) {
        $md5_hash = md5($test_password);
        $match = ($md5_hash === $test_user['user_password']) ? "✅ MATCH" : "❌ NO MATCH";
        echo "<p>Password: <strong>$test_password</strong> → MD5: $md5_hash → $match</p>\n";
    }
}
?>
