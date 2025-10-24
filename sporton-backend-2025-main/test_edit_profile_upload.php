<?php

// Test script for edit profile with image upload
header('Content-Type: application/json');

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    try {
        // Test basic profile update without image
        $user_id = $_POST['user_id'] ?? '1';
        $user_name = $_POST['user_name'] ?? 'Test User';
        $user_dob = $_POST['user_dob'] ?? '1990-01-01';
        $user_about = $_POST['user_about'] ?? 'Test about me';
        $user_location = $_POST['user_location'] ?? 'Test City';
        $user_sex = $_POST['user_sex'] ?? '1';
        
        $response = [
            'status' => 'success',
            'message' => 'Profile update test successful',
            'data' => [
                'user_id' => $user_id,
                'user_name' => $user_name,
                'user_dob' => $user_dob,
                'user_about' => $user_about,
                'user_location' => $user_location,
                'user_sex' => $user_sex,
                'image_uploaded' => false
            ]
        ];
        
        // Check if image was uploaded
        if (isset($_FILES['image']) && $_FILES['image']['error'] == 0) {
            $uploadDir = './uploads/mobile/original/';
            $fileName = time() . '-' . $_FILES['image']['name'];
            $uploadPath = $uploadDir . $fileName;
            
            if (move_uploaded_file($_FILES['image']['tmp_name'], $uploadPath)) {
                $response['data']['image_uploaded'] = true;
                $response['data']['image_name'] = $fileName;
                
                // Create thumbnail
                $thumbDir = './uploads/mobile/thumb/';
                $thumbPath = $thumbDir . $fileName;
                copy($uploadPath, $thumbPath);
            }
        }
        
        echo json_encode($response, JSON_PRETTY_PRINT);
        
    } catch (Exception $e) {
        $response = [
            'status' => 'error',
            'message' => $e->getMessage()
        ];
        echo json_encode($response, JSON_PRETTY_PRINT);
    }
} else {
    $response = [
        'status' => 'info',
        'message' => 'Please use POST method',
        'usage' => [
            'method' => 'POST',
            'fields' => [
                'user_id' => 'User ID',
                'user_name' => 'User Name',
                'user_dob' => 'Date of Birth (YYYY-MM-DD)',
                'user_about' => 'About Me',
                'user_location' => 'City/Location',
                'user_sex' => 'Gender (1 for male, 0 for female)',
                'image' => 'Profile Image (optional)'
            ]
        ]
    ];
    echo json_encode($response, JSON_PRETTY_PRINT);
}
?>
