const http = require('http');
const fs = require('fs');
const path = require('path');

const server = http.createServer((req, res) => {
    console.log(`${new Date().toISOString()} - ${req.method} ${req.url}`);

    // Enable CORS
    res.setHeader('Access-Control-Allow-Origin', '*');
    res.setHeader('Access-Control-Allow-Methods', 'GET, POST, PUT, DELETE, OPTIONS');
    res.setHeader('Access-Control-Allow-Headers', 'Content-Type, Authorization');

    if (req.method === 'OPTIONS') {
        res.writeHead(200);
        res.end();
        return;
    }

    if (req.url === '/test') {
        res.writeHead(200, { 'Content-Type': 'application/json' });
        res.end(JSON.stringify({
            status: 'success',
            message: 'Mobile connection working!',
            timestamp: new Date().toISOString(),
            ip: req.connection.remoteAddress
        }));
        return;
    }

    if (req.url === '/mobile/test_connection') {
        res.writeHead(200, { 'Content-Type': 'application/json' });
        res.end(JSON.stringify({
            responseCode: "1",
            message: "Connection test successful",
            timestamp: new Date().toISOString()
        }));
        return;
    }
    
    if (req.url === '/mobile/login' && req.method === 'POST') {
        let body = '';
        req.on('data', chunk => {
            body += chunk.toString();
        });
        req.on('end', () => {
            console.log('Login request body:', body);
            res.writeHead(200, { 'Content-Type': 'application/json' });
            res.end(JSON.stringify({
                responseCode: "1",
                message: "Login successful",
                user: {
                    user_id: "1",
                    user_name: "Test User",
                    user_email: "test@example.com",
                    user_image: "default_pic.jpeg",
                    user_dob: "1990-01-01",
                    user_location: "Test Location",
                    user_about: "Test User",
                    user_sports: "Football",
                    user_sex: "Male",
                    user_active_status: "1"
                }
            }));
        });
        return;
    }
    
    if (req.url === '/mobile/register' && req.method === 'POST') {
        let body = '';
        req.on('data', chunk => {
            body += chunk.toString();
        });
        req.on('end', () => {
            console.log('Register request body:', body);
            res.writeHead(200, { 'Content-Type': 'application/json' });
            res.end(JSON.stringify({
                responseCode: "1",
                message: "Registration successful",
                user: {
                    user_id: "2",
                    user_name: "New User",
                    user_email: "newuser@example.com",
                    user_image: "default_pic.jpeg",
                    user_dob: "1990-01-01",
                    user_location: "Test Location",
                    user_about: "New User",
                    user_sports: "Football",
                    user_sex: "Male",
                    user_active_status: "1"
                }
            }));
        });
        return;
    }

    // Serve simple HTML page
    res.writeHead(200, { 'Content-Type': 'text/html' });
    res.end(`
        <!DOCTYPE html>
        <html>
        <head>
            <title>Mobile Test Server</title>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>
                body { font-family: Arial, sans-serif; padding: 20px; text-align: center; }
                .success { color: green; font-size: 24px; margin: 20px 0; }
                .test-btn { background: #4CAF50; color: white; padding: 15px 30px; border: none; border-radius: 5px; cursor: pointer; font-size: 16px; margin: 10px; }
                .result { margin: 20px 0; padding: 15px; background: #f0f0f0; border-radius: 5px; text-align: left; }
            </style>
        </head>
        <body>
            <h1>Mobile Connection Test Server</h1>
            <div class="success">✅ CONNECTION SUCCESSFUL!</div>
            <p>If you can see this page, your mobile can reach the server!</p>
            
            <button class="test-btn" onclick="testAPI()">Test API Connection</button>
            <button class="test-btn" onclick="testMobileAPI()">Test Mobile API</button>
            
            <div id="result" class="result"></div>
            
            <script>
                function testAPI() {
                    document.getElementById('result').innerHTML = 'Testing...';
                    fetch('/test')
                        .then(response => response.json())
                        .then(data => {
                            document.getElementById('result').innerHTML = 
                                '<strong>API Test Result:</strong><br>' + 
                                JSON.stringify(data, null, 2);
                        })
                        .catch(error => {
                            document.getElementById('result').innerHTML = 
                                '<strong>Error:</strong> ' + error.message;
                        });
                }
                
                function testMobileAPI() {
                    document.getElementById('result').innerHTML = 'Testing Mobile API...';
                    fetch('/mobile/test_connection')
                        .then(response => response.json())
                        .then(data => {
                            document.getElementById('result').innerHTML = 
                                '<strong>Mobile API Test Result:</strong><br>' + 
                                JSON.stringify(data, null, 2);
                        })
                        .catch(error => {
                            document.getElementById('result').innerHTML = 
                                '<strong>Error:</strong> ' + error.message;
                        });
                }
            </script>
        </body>
        </html>
    `);
});

const PORT = 3000;
server.listen(PORT, '192.168.1.9', () => {
    console.log(`Server running at http://192.168.1.9:${PORT}/`);
    console.log('Test URLs:');
    console.log(`- http://192.168.1.9:${PORT}/`);
    console.log(`- http://192.168.1.9:${PORT}/test`);
    console.log(`- http://192.168.1.9:${PORT}/mobile/test_connection`);
});
