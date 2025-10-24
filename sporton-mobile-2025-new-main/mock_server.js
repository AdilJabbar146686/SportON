const http = require('http');
const url = require('url');

const PORT = 8080;

// Mock response for events API
const mockEventsResponse = {
    "responseCode": "1",
    "message": "Events retrieved successfully",
    "events": [
        {
            "event_id": "1",
            "event_user_id": "1",
            "event_title": "Basketball Game",
            "event_description": "Join us for a fun basketball game!",
            "event_start_date": "2025-01-15 18:00:00",
            "event_end_date": "2025-01-15 20:00:00",
            "event_image": "basketball.jpg",
            "event_location": "Central Park Basketball Court",
            "category_name": "Basketball",
            "start_time": "18:00",
            "end_time": "20:00",
            "distance": "2.5 km away",
            "user_save_status": "0"
        },
        {
            "event_id": "2",
            "event_user_id": "2",
            "event_title": "Soccer Match",
            "event_description": "Weekly soccer match for all skill levels",
            "event_start_date": "2025-01-16 19:00:00",
            "event_end_date": "2025-01-16 21:00:00",
            "event_image": "soccer.jpg",
            "event_location": "Sports Complex Field A",
            "category_name": "Soccer",
            "start_time": "19:00",
            "end_time": "21:00",
            "distance": "1.2 km away",
            "user_save_status": "0"
        }
    ],
    "categories": [
        {
            "category_id": "1",
            "category_name": "Basketball",
            "category_icon": "basketball.png"
        },
        {
            "category_id": "2",
            "category_name": "Soccer",
            "category_icon": "soccer.png"
        },
        {
            "category_id": "3",
            "category_name": "Tennis",
            "category_icon": "tennis.png"
        }
    ],
    "friends": [],
    "notification_count": "0",
    "request_count": "0",
    "user_active_status": "1"
};

const server = http.createServer((req, res) => {
    const parsedUrl = url.parse(req.url, true);
    const path = parsedUrl.pathname;

    // Set CORS headers
    res.setHeader('Access-Control-Allow-Origin', '*');
    res.setHeader('Access-Control-Allow-Methods', 'GET, POST, PUT, DELETE, OPTIONS');
    res.setHeader('Access-Control-Allow-Headers', 'Content-Type, Authorization');

    if (req.method === 'OPTIONS') {
        res.writeHead(200);
        res.end();
        return;
    }

    console.log(`Request: ${req.method} ${path}`);

    if (path === '/mobile/get_events') {
        res.writeHead(200, { 'Content-Type': 'application/json' });
        res.end(JSON.stringify(mockEventsResponse));
    } else if (path === '/mobile/login') {
        res.writeHead(200, { 'Content-Type': 'application/json' });
        res.end(JSON.stringify({
            "responseCode": "1",
            "message": "Login successful",
            "user": {
                "user_id": "1",
                "user_name": "Test User",
                "user_email": "test@example.com",
                "user_image": "default.jpg",
                "user_dob": "1990-01-01",
                "user_location": "New York",
                "user_about": "Sports enthusiast",
                "user_sports": "Basketball,Soccer",
                "user_sex": "Male",
                "user_active_status": "1"
            }
        }));
    } else if (path === '/mobile/register') {
        res.writeHead(200, { 'Content-Type': 'application/json' });
        res.end(JSON.stringify({
            "responseCode": "1",
            "message": "Registration successful",
            "user": {
                "user_id": "2",
                "user_name": "New User",
                "user_email": "newuser@example.com",
                "user_image": "default.jpg",
                "user_dob": "1995-01-01",
                "user_location": "Los Angeles",
                "user_about": "New to sports",
                "user_sports": "Tennis",
                "user_sex": "Female",
                "user_active_status": "1"
            }
        }));
    } else {
        res.writeHead(404, { 'Content-Type': 'application/json' });
        res.end(JSON.stringify({ "error": "Not found" }));
    }
});

server.listen(PORT, () => {
    console.log(`Mock server running on http://localhost:${PORT}`);
    console.log('Available endpoints:');
    console.log('- GET /mobile/get_events');
    console.log('- POST /mobile/login');
    console.log('- POST /mobile/register');
});
