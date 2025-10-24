<?php
// SIMPLE REGISTRATION - NO FRAMEWORK, NO ISSUES
header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type');

// Handle preflight OPTIONS request
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

// Database connection
$host = 'localhost';
$dbname = 'sporton';
$username = 'root';
$password = '';

try {
    $pdo = new PDO("mysql:host=$host;dbname=$dbname", $username, $password);
    $pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    
    if ($_SERVER['REQUEST_METHOD'] === 'POST') {
        // Registration
        $email = $_POST['user_email'] ?? '';
        $password = $_POST['user_password'] ?? 'password123';
        $name = $_POST['user_name'] ?? explode('@', $email)[0];
        
        if (empty($email)) {
            echo json_encode(['responseCode' => 0, 'message' => 'Email is required']);
            exit;
        }
        
        // Check if user exists
        $stmt = $pdo->prepare("SELECT user_id FROM tbl_users WHERE user_email = ?");
        $stmt->execute([$email]);
        
        if ($stmt->rowCount() > 0) {
            echo json_encode([
                'responseCode' => 0,
                'message' => 'Email already exists. Please use a different email.'
            ]);
        } else {
            // Create user
            $stmt = $pdo->prepare("INSERT INTO tbl_users (user_email, user_name, user_password, user_active_status, user_added) VALUES (?, ?, ?, 1, NOW())");
            $stmt->execute([$email, $name, md5($password)]);
            
            $userId = $pdo->lastInsertId();
            
            echo json_encode([
                'responseCode' => 1,
                'message' => 'Registration successful! Welcome to SportON.',
                'user' => [
                    'user_id' => $userId,
                    'user_name' => $name,
                    'user_email' => $email
                ]
            ]);
        }
    } else {
        // Connection test
        echo json_encode([
            'responseCode' => 1,
            'message' => 'Connection successful!',
            'server' => 'SportON Simple API',
            'timestamp' => date('Y-m-d H:i:s'),
            'status' => 'online'
        ]);
    }
    
} catch(Exception $e) {
    echo json_encode([
        'responseCode' => 0,
        'message' => 'Database error: ' . $e->getMessage()
    ]);
}
?>

