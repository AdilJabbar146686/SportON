<?php
// Delete user adil111 for fresh test
echo "=== DELETING USER ADIL111 ===\n";

try {
    $pdo = new PDO('mysql:host=localhost;dbname=sporton', 'root', '');
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    
    // Delete user
    $stmt = $pdo->prepare('DELETE FROM tbl_users WHERE user_email = ?');
    $result = $stmt->execute(['adil111@gmail.com']);
    
    if ($result) {
        echo "✅ User adil111 deleted successfully!\n";
    } else {
        echo "❌ Failed to delete user\n";
    }
    
    // Verify deletion
    $stmt = $pdo->prepare('SELECT COUNT(*) as count FROM tbl_users WHERE user_email = ?');
    $stmt->execute(['adil111@gmail.com']);
    $count = $stmt->fetch(PDO::FETCH_ASSOC)['count'];
    
    if ($count == 0) {
        echo "✅ User confirmed deleted from database\n";
    } else {
        echo "❌ User still exists in database\n";
    }
    
} catch (PDOException $e) {
    echo "❌ Database error: " . $e->getMessage() . "\n";
}

echo "\n=== DELETION COMPLETE ===\n";
?>


