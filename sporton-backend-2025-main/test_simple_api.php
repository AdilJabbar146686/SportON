<?php

// Simple test API to check if basic functionality works
header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: POST, GET, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    exit(0);
}

// Test basic response
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $input = json_decode(file_get_contents('php://input'), true);
    
    $response = [
        'responseCode' => 1,
        'message' => 'API is working!',
        'received_data' => $input,
        'timestamp' => date('Y-m-d H:i:s')
    ];
    
    echo json_encode($response);
} else {
    $response = [
        'responseCode' => 0,
        'message' => 'Please use POST method',
        'available_endpoints' => [
            'POST /test_simple_api.php' => 'Test endpoint'
        ]
    ];
    
    echo json_encode($response);
}
?>
