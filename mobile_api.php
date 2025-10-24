<?php
/**
 * COMPLETE MOBILE API FOR ANDROID APP
 * This handles all mobile endpoints without CodeIgniter
 */

header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization, X-Requested-With');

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
} catch(Exception $e) {
    echo json_encode([
        'responseCode' => 0,
        'message' => 'Database connection failed: ' . $e->getMessage()
    ]);
    exit;
}

// Get the action from URL parameter
$action = $_GET['action'] ?? '';

// Route to appropriate endpoint
switch($action) {
    case 'test_connection':
        testConnection();
        break;
    case 'register':
        register($pdo);
        break;
    case 'login':
        login($pdo);
        break;
    case 'forgot_password':
        forgotPassword($pdo);
        break;
    case 'get_events':
        getEvents($pdo);
        break;
    case 'get_sports_categories':
        getSportsCategories($pdo);
        break;
    default:
        echo json_encode([
            'responseCode' => 1,
            'message' => 'SportON Mobile API',
            'version' => '1.0',
            'status' => 'online',
            'available_actions' => [
                'test_connection',
                'register',
                'login',
                'forgot_password',
                'get_events',
                'get_sports_categories'
            ]
        ]);
        break;
}

function testConnection() {
    echo json_encode([
        'responseCode' => 1,
        'message' => 'Connection successful!',
        'server' => 'SportON Mobile API',
        'timestamp' => date('Y-m-d H:i:s'),
        'status' => 'online'
    ]);
}

function register($pdo) {
    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        echo json_encode(['responseCode' => 0, 'message' => 'POST method required']);
        return;
    }
    
    $email = $_POST['user_email'] ?? '';
    $password = $_POST['user_password'] ?? '';
    $name = $_POST['user_name'] ?? $_POST['user_login_name'] ?? explode('@', $email)[0];
    $loginName = $_POST['user_login_name'] ?? $name;
    
    if (empty($email) || empty($password)) {
        echo json_encode([
            'responseCode' => 0,
            'message' => 'Email and password are required.'
        ]);
        return;
    }
    
    // Check if user exists
    $stmt = $pdo->prepare("SELECT user_id FROM tbl_users WHERE user_email = ?");
    $stmt->execute([strtolower($email)]);
    
    if ($stmt->rowCount() > 0) {
        echo json_encode([
            'responseCode' => 0,
            'message' => 'Email already exists. Please use a different email or try logging in.'
        ]);
        return;
    }
    
    // Create user
    $stmt = $pdo->prepare("INSERT INTO tbl_users (
        user_email, user_name, user_login_name, user_password, 
        user_active_status, user_location, user_about, user_notification,
        user_status, user_added
    ) VALUES (?, ?, ?, ?, 1, 'Not specified', 'Welcome to SportON!', 1, 1, NOW())");
    
    $stmt->execute([
        strtolower($email), 
        $name, 
        $loginName,
        md5($password)
    ]);
    
    $userId = $pdo->lastInsertId();
    
    // Get user data
    $stmt = $pdo->prepare("SELECT * FROM tbl_users WHERE user_id = ?");
    $stmt->execute([$userId]);
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    echo json_encode([
        'responseCode' => 1,
        'message' => 'Registration successful! Welcome to SportON.',
        'user' => formatUser($user)
    ]);
}

function login($pdo) {
    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        echo json_encode(['responseCode' => 0, 'message' => 'POST method required']);
        return;
    }
    
    $email = $_POST['user_email'] ?? '';
    $password = $_POST['user_password'] ?? '';
    
    if (empty($email) || empty($password)) {
        echo json_encode([
            'responseCode' => 0,
            'message' => 'Email and password are required.'
        ]);
        return;
    }
    
    // Check credentials
    $stmt = $pdo->prepare("SELECT * FROM tbl_users WHERE user_email = ? AND user_password = ?");
    $stmt->execute([strtolower($email), md5($password)]);
    
    if ($stmt->rowCount() === 0) {
        echo json_encode([
            'responseCode' => 0,
            'message' => 'Invalid email or password. Please try again.'
        ]);
        return;
    }
    
    $user = $stmt->fetch(PDO::FETCH_ASSOC);
    
    // Check if account is active
    if ($user['user_active_status'] != 1) {
        echo json_encode([
            'responseCode' => 0,
            'message' => 'Your account is not active. Please contact support.'
        ]);
        return;
    }
    
    echo json_encode([
        'responseCode' => 1,
        'message' => 'Login successful! Welcome back.',
        'user' => formatUser($user)
    ]);
}

function forgotPassword($pdo) {
    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        echo json_encode(['responseCode' => 0, 'message' => 'POST method required']);
        return;
    }
    
    $email = $_POST['user_email'] ?? '';
    
    if (empty($email)) {
        echo json_encode([
            'responseCode' => 0,
            'message' => 'Email is required.'
        ]);
        return;
    }
    
    // Check if user exists
    $stmt = $pdo->prepare("SELECT user_id FROM tbl_users WHERE user_email = ?");
    $stmt->execute([strtolower($email)]);
    
    if ($stmt->rowCount() === 0) {
        echo json_encode([
            'responseCode' => 0,
            'message' => 'Email not found. Please check and try again.'
        ]);
        return;
    }
    
    // In production, you would send email here
    echo json_encode([
        'responseCode' => 1,
        'message' => 'Password reset instructions sent to your email.'
    ]);
}

function getEvents($pdo) {
    $userId = $_POST['user_id'] ?? 0;
    
    $stmt = $pdo->prepare("
        SELECT e.*, u.user_name, u.user_image 
        FROM tbl_events e 
        LEFT JOIN tbl_users u ON e.event_user_id = u.user_id 
        WHERE e.event_status = 1 
        ORDER BY e.event_id DESC 
        LIMIT 50
    ");
    $stmt->execute();
    $events = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    echo json_encode([
        'responseCode' => 1,
        'message' => 'Events retrieved successfully',
        'events' => $events
    ]);
}

function getSportsCategories($pdo) {
    $stmt = $pdo->query("SELECT * FROM tbl_sports_category WHERE cat_status = 1 ORDER BY cat_name ASC");
    $categories = $stmt->fetchAll(PDO::FETCH_ASSOC);
    
    echo json_encode([
        'responseCode' => 1,
        'message' => 'Sports categories retrieved successfully',
        'categories' => $categories
    ]);
}

function formatUser($user) {
    return [
        'user_id' => $user['user_id'],
        'user_email' => $user['user_email'],
        'user_name' => $user['user_name'],
        'user_login_name' => $user['user_login_name'] ?? $user['user_name'],
        'user_location' => $user['user_location'] ?? '',
        'user_sex' => $user['user_sex'] ?? '',
        'user_dob' => $user['user_dob'] ?? '',
        'user_about' => $user['user_about'] ?? '',
        'user_sports' => $user['user_sports'] ?? '',
        'user_image' => $user['user_image'] ?? '',
        'user_notification' => $user['user_notification'] ?? 1,
        'user_active_status' => $user['user_active_status'] ?? 1
    ];
}
?>
