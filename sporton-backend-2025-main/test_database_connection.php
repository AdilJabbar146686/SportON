<?php
// Test database connection with XAMPP
echo "=== DATABASE CONNECTION TEST ===\n";

// Test MySQL connection
try {
    $host = 'localhost';
    $dbname = 'sporton';
    $username = 'root';
    $password = '';
    
    $pdo = new PDO("mysql:host=$host;dbname=$dbname", $username, $password);
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    
    echo "✅ Database connection successful!\n";
    
    // Test if tables exist
    $tables = ['tbl_users', 'tbl_events', 'tbl_sports_category'];
    
    foreach ($tables as $table) {
        $stmt = $pdo->query("SHOW TABLES LIKE '$table'");
        if ($stmt->rowCount() > 0) {
            echo "✅ Table '$table' exists\n";
            
            // Count records
            $countStmt = $pdo->query("SELECT COUNT(*) as count FROM $table");
            $count = $countStmt->fetch(PDO::FETCH_ASSOC)['count'];
            echo "   - Records: $count\n";
        } else {
            echo "❌ Table '$table' does not exist\n";
        }
    }
    
    // Test user registration
    echo "\n=== TESTING USER REGISTRATION ===\n";
    
    $testUser = [
        'user_email' => 'test@example.com',
        'user_name' => 'Test User',
        'user_login_name' => 'testuser',
        'user_password' => md5('password123'),
        'user_added' => date('Y-m-d H:i:s'),
        'user_location' => 'Test City',
        'user_notification' => 1,
        'user_token' => '',
        'user_social_login' => 0,
        'user_status' => 1
    ];
    
    // Check if user already exists
    $checkStmt = $pdo->prepare("SELECT user_id FROM tbl_users WHERE user_email = ?");
    $checkStmt->execute([$testUser['user_email']]);
    
    if ($checkStmt->rowCount() > 0) {
        echo "ℹ️  Test user already exists, skipping registration\n";
    } else {
        // Insert test user
        $insertSql = "INSERT INTO tbl_users (user_email, user_name, user_login_name, user_password, user_added, user_location, user_notification, user_token, user_social_login, user_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        $insertStmt = $pdo->prepare($insertSql);
        
        if ($insertStmt->execute([
            $testUser['user_email'],
            $testUser['user_name'],
            $testUser['user_login_name'],
            $testUser['user_password'],
            $testUser['user_added'],
            $testUser['user_location'],
            $testUser['user_notification'],
            $testUser['user_token'],
            $testUser['user_social_login'],
            $testUser['user_status']
        ])) {
            $userId = $pdo->lastInsertId();
            echo "✅ Test user created successfully! ID: $userId\n";
        } else {
            echo "❌ Failed to create test user\n";
        }
    }
    
    // Test user login
    echo "\n=== TESTING USER LOGIN ===\n";
    $loginStmt = $pdo->prepare("SELECT * FROM tbl_users WHERE user_email = ? AND user_password = ?");
    $loginStmt->execute([$testUser['user_email'], $testUser['user_password']]);
    
    if ($loginStmt->rowCount() > 0) {
        $user = $loginStmt->fetch(PDO::FETCH_ASSOC);
        echo "✅ User login successful!\n";
        echo "   - User ID: " . $user['user_id'] . "\n";
        echo "   - Name: " . $user['user_name'] . "\n";
        echo "   - Email: " . $user['user_email'] . "\n";
    } else {
        echo "❌ User login failed\n";
    }
    
    // Test profile update
    echo "\n=== TESTING PROFILE UPDATE ===\n";
    $updateStmt = $pdo->prepare("UPDATE tbl_users SET user_about = ?, user_location = ? WHERE user_email = ?");
    if ($updateStmt->execute(['Test about me', 'Updated City', $testUser['user_email']])) {
        echo "✅ Profile update successful!\n";
    } else {
        echo "❌ Profile update failed\n";
    }
    
    // Test image upload path
    echo "\n=== TESTING IMAGE UPLOAD PATHS ===\n";
    $uploadPaths = [
        './uploads/mobile/original' => 'Mobile original images',
        './uploads/mobile/thumb' => 'Mobile thumbnails'
    ];
    
    foreach ($uploadPaths as $path => $description) {
        if (!file_exists($path)) {
            if (mkdir($path, 0755, true)) {
                echo "✅ Created directory: $path ($description)\n";
            } else {
                echo "❌ Failed to create directory: $path\n";
            }
        } else {
            echo "✅ Directory exists: $path ($description)\n";
        }
    }
    
} catch (PDOException $e) {
    echo "❌ Database connection failed: " . $e->getMessage() . "\n";
    echo "Make sure XAMPP MySQL is running and the 'sporton' database exists.\n";
}

echo "\n=== TEST COMPLETE ===\n";
?>
