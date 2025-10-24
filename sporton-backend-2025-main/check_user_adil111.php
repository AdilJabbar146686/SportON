<?php
// Check if user adil111 was created in database
echo "=== CHECKING USER ADIL111 ===\n";

try {
    $pdo = new PDO('mysql:host=localhost;dbname=sporton', 'root', '');
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    
    echo "✅ Database connection successful!\n\n";
    
    // Check by email
    echo "1. Checking by email: adil111@gmail.com\n";
    $stmt = $pdo->prepare('SELECT * FROM tbl_users WHERE user_email = ?');
    $stmt->execute(['adil111@gmail.com']);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if ($user) {
        echo "✅ User found by email!\n";
        echo "   - ID: " . $user['user_id'] . "\n";
        echo "   - Name: " . $user['user_name'] . "\n";
        echo "   - Email: " . $user['user_email'] . "\n";
        echo "   - Login Name: " . $user['user_login_name'] . "\n";
        echo "   - Status: " . $user['user_status'] . "\n";
        echo "   - Added: " . $user['user_added'] . "\n";
        echo "   - Location: " . $user['user_location'] . "\n";
        echo "   - About: " . $user['user_about'] . "\n";
    } else {
        echo "❌ User NOT found by email\n";
    }
    
    // Check by username
    echo "\n2. Checking by username: adil111\n";
    $stmt = $pdo->prepare('SELECT * FROM tbl_users WHERE user_login_name = ?');
    $stmt->execute(['adil111']);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    if ($user) {
        echo "✅ User found by username!\n";
        echo "   - ID: " . $user['user_id'] . "\n";
        echo "   - Name: " . $user['user_name'] . "\n";
        echo "   - Email: " . $user['user_email'] . "\n";
        echo "   - Login Name: " . $user['user_login_name'] . "\n";
        echo "   - Status: " . $user['user_status'] . "\n";
        echo "   - Added: " . $user['user_added'] . "\n";
    } else {
        echo "❌ User NOT found by username\n";
    }
    
    // Check all recent users
    echo "\n3. Checking all recent users (last 10):\n";
    $stmt = $pdo->prepare('SELECT user_id, user_name, user_email, user_login_name, user_added FROM tbl_users ORDER BY user_added DESC LIMIT 10');
    $stmt->execute();
    $users = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    foreach ($users as $u) {
        echo "   - ID: " . $u['user_id'] . " | Name: " . $u['user_name'] . " | Email: " . $u['user_email'] . " | Added: " . $u['user_added'] . "\n";
    }
    
    // Check if there are any registration errors in logs
    echo "\n4. Checking for any registration issues...\n";
    $stmt = $pdo->prepare('SELECT COUNT(*) as count FROM tbl_users WHERE user_email LIKE ? OR user_login_name LIKE ?');
    $stmt->execute(['%adil%', '%adil%']);
    $count = $stmt->fetch(PDO::FETCH_ASSOC)['count'];
    echo "   - Users with 'adil' in email or username: $count\n";
    
} catch (PDOException $e) {
    echo "❌ Database error: " . $e->getMessage() . "\n";
}

echo "\n=== CHECK COMPLETE ===\n";
?>


