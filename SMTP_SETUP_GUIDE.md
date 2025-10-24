# 📧 SMTP Email Setup Guide for SportON

## 🔧 **SMTP Configuration for Forgot Password**

### **Step 1: Choose Your Email Provider**

#### **Option A: Gmail (Recommended)**
1. **Enable 2-Factor Authentication** on your Gmail account
2. **Generate App Password:**
   - Go to Google Account settings
   - Security → 2-Step Verification → App passwords
   - Generate password for "Mail"
   - Copy the 16-character password

3. **Update Configuration:**
   ```php
   // In forgot_password_simple_smtp.php, update these lines:
   $smtp_host = 'smtp.gmail.com';
   $smtp_port = 587;
   $smtp_username = 'your-email@gmail.com';
   $smtp_password = 'your-16-character-app-password';
   $from_email = 'your-email@gmail.com';
   ```

#### **Option B: Outlook/Hotmail**
1. **Enable SMTP** in Outlook settings
2. **Update Configuration:**
   ```php
   $smtp_host = 'smtp-mail.outlook.com';
   $smtp_port = 587;
   $smtp_username = 'your-email@outlook.com';
   $smtp_password = 'your-password';
   $from_email = 'your-email@outlook.com';
   ```

#### **Option C: Yahoo**
1. **Enable App Passwords** in Yahoo settings
2. **Update Configuration:**
   ```php
   $smtp_host = 'smtp.mail.yahoo.com';
   $smtp_port = 587;
   $smtp_username = 'your-email@yahoo.com';
   $smtp_password = 'your-app-password';
   $from_email = 'your-email@yahoo.com';
   ```

#### **Option D: Custom SMTP Server**
```php
$smtp_host = 'mail.yourdomain.com';
$smtp_port = 587; // or 465 for SSL
$smtp_username = 'noreply@yourdomain.com';
$smtp_password = 'your-password';
$from_email = 'noreply@yourdomain.com';
```

---

### **Step 2: Install Email Libraries (Optional but Recommended)**

#### **Install PHPMailer:**
```bash
# Download PHPMailer
cd C:\xampp\htdocs\mobile\
mkdir PHPMailer
# Download from: https://github.com/PHPMailer/PHPMailer
# Extract to C:\xampp\htdocs\mobile\PHPMailer\
```

#### **Install SwiftMailer:**
```bash
# Download SwiftMailer
cd C:\xampp\htdocs\mobile\
mkdir swiftmailer
# Download from: https://github.com/swiftmailer/swiftmailer
# Extract to C:\xampp\htdocs\mobile\swiftmailer\
```

---

### **Step 3: Update the Forgot Password Script**

1. **Edit the file:** `C:\xampp\htdocs\mobile\forgot_password_simple_smtp.php`

2. **Update these lines (around line 60):**
   ```php
   // SMTP Configuration - UPDATE THESE VALUES
   $smtp_host = 'smtp.gmail.com';  // Your SMTP server
   $smtp_port = 587;               // Your SMTP port
   $smtp_username = 'your-email@gmail.com';  // Your email
   $smtp_password = 'your-app-password';     // Your password
   $from_email = 'your-email@gmail.com';    // From email
   $from_name = 'SportON';                   // From name
   ```

3. **Update .htaccess to use the new script:**
   ```apache
   # In C:\xampp\htdocs\mobile\.htaccess
   RewriteRule ^forgot_password$ forgot_password_simple_smtp.php [L]
   ```

---

### **Step 4: Test Email Functionality**

1. **Test the API:**
   ```bash
   curl -X POST -H "Content-Type: application/json" -d "{\"user_email\":\"test@example.com\"}" http://localhost/mobile/forgot_password
   ```

2. **Check the logs:**
   - Look in `C:\xampp\logs\php_error_log`
   - Look in `C:\xampp\logs\apache_error.log`

3. **Test with real email:**
   - Use a real email address that exists in your database
   - Check inbox and spam folder

---

### **Step 5: Troubleshooting**

#### **If emails don't send:**

1. **Check PHP mail() function:**
   ```php
   // Test basic mail function
   $test = mail('test@example.com', 'Test', 'Test message');
   var_dump($test);
   ```

2. **Check SMTP settings:**
   - Verify host, port, username, password
   - Check firewall settings
   - Ensure 2FA is enabled for Gmail

3. **Check PHP configuration:**
   - Open `C:\xampp\php\php.ini`
   - Find `[mail function]` section
   - Ensure `sendmail_path` is configured

4. **Enable error logging:**
   ```php
   // Add to top of forgot_password_simple_smtp.php
   error_reporting(E_ALL);
   ini_set('display_errors', 1);
   ```

#### **Common Issues:**

- **Gmail:** Use App Password, not regular password
- **Outlook:** Enable "Less secure app access" or use App Password
- **Yahoo:** Use App Password
- **Custom SMTP:** Check server settings and credentials

---

### **Step 6: Production Setup**

For production, consider:
1. **Use a dedicated email service** (SendGrid, Mailgun, Amazon SES)
2. **Set up proper email templates**
3. **Add email queuing** for high volume
4. **Implement rate limiting** to prevent abuse
5. **Add email verification** before password reset

---

## ✅ **Quick Setup Checklist**

- [ ] Choose email provider (Gmail recommended)
- [ ] Get SMTP credentials (username/password)
- [ ] Update `forgot_password_simple_smtp.php` with your settings
- [ ] Update `.htaccess` to use new script
- [ ] Test with real email address
- [ ] Check email delivery (inbox/spam)
- [ ] Verify reset code works in app

**Once configured, the forgot password feature will send real emails with reset codes!** 📧✅



