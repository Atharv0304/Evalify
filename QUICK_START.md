# 🚀 Quick Start Guide

## ✅ System Ready!

Your role-based online exam system is now complete with:
- ✅ Role selection page
- ✅ Student registration (FREE)
- ✅ Creator registration (₹500 with payment)
- ✅ Test access control
- ✅ Whitelist management
- ✅ Password-protected tests

---

## 📋 Before You Start

### 1. Get Razorpay API Keys
```
1. Go to https://razorpay.com
2. Sign up for an account
3. Navigate to Settings → API Keys
4. Copy your Key ID and Key Secret
5. For testing, use TEST mode keys (rzp_test_...)
```

### 2. Update Configuration
Edit `src/main/resources/application.properties`:
```properties
razorpay.key.id=rzp_test_YOUR_KEY_ID
razorpay.key.secret=YOUR_KEY_SECRET
```

---

## 🏃 Run the Application

```bash
# Start the application
mvn spring-boot:run
```

Application will start on: **http://localhost:8081**

---

## 🧪 Test the System

### Test 1: Student Registration (FREE)
1. Open http://localhost:8081/register
2. Click **"Register as Student"**
3. Fill the form:
   - Username: `john_student`
   - Email: `john@example.com`
   - Password: `password123`
   - Confirm Password: `password123`
   - First Name: `John`
   - Last Name: `Doe`
4. Click **Register**
5. Check your email for OTP
6. Enter OTP and verify
7. ✅ Account created! Login at http://localhost:8081/login

### Test 2: Creator Registration (₹500)
1. Open http://localhost:8081/register
2. Click **"Register as Creator"**
3. Fill the form:
   - Username: `teacher_smith`
   - Email: `teacher@example.com`
   - Password: `password123`
   - Confirm Password: `password123`
   - First Name: `Sarah`
   - Last Name: `Smith`
4. Click **Register**
5. Check your email for OTP
6. Enter OTP and verify
7. Razorpay payment page opens
8. Complete payment (₹500)
9. ✅ Account created! Login at http://localhost:8081/login

---

## 🎯 User Journeys

### As a Student
```
1. Register (FREE) → Verify Email → Login
2. Browse available tests
3. Click "Start Test"
4. Enter password if required
5. Take test
6. Submit answers
7. View results
```

### As a Creator
```
1. Register (₹500) → Verify Email → Pay → Login
2. Create new test
3. Add questions
4. Set test password (optional)
5. Add student emails to whitelist (optional)
6. Publish test
7. View student results
```

---

## 🔐 Test Access Scenarios

### Scenario 1: Practice Test (Open to All)
```
Creator:
- Create test
- Set "Practice Mode" = true
- Publish

Student:
- Can access without password
- Can access without being whitelisted
```

### Scenario 2: Password-Protected Test
```
Creator:
- Create test
- Set test password: "exam2024"
- Publish

Student:
- Must enter password "exam2024" to start
- No whitelist check
```

### Scenario 3: Whitelist-Only Test
```
Creator:
- Create test
- Add student emails: john@example.com, jane@example.com
- Publish

Student:
- Only john@example.com and jane@example.com can access
- No password required
```

### Scenario 4: Password + Whitelist
```
Creator:
- Create test
- Set test password: "secure123"
- Add student emails to whitelist
- Publish

Student:
- Must be in whitelist AND provide correct password
```

---

## 📊 Database Check

### Check Registered Users
```bash
mysql -u root -p"root" -D online_exam_db -e "SELECT user_id, username, email, role_id FROM users;"
```

### Check Pending Registrations
```bash
# Student pending
mysql -u root -p"root" -D online_exam_db -e "SELECT email, email_verified FROM pending_registrations;"

# Creator pending
mysql -u root -p"root" -D online_exam_db -e "SELECT email, email_verified, payment_completed FROM pending_creator_registrations;"
```

### Check Payments
```bash
mysql -u root -p"root" -D online_exam_db -e "SELECT user_id, amount, status, paid_at FROM payments;"
```

---

## 🐛 Troubleshooting

### Issue: Email OTP not received
**Solution:** Check terminal/console output. OTP is printed there for testing.

### Issue: Payment page not opening
**Solution:** 
1. Check Razorpay keys in application.properties
2. Ensure keys start with `rzp_test_` for test mode
3. Check browser console for errors

### Issue: "Registration expired"
**Solution:** Registrations expire after 24 hours. Start fresh registration.

### Issue: Port 8081 already in use
**Solution:**
```bash
# Windows
netstat -ano | findstr :8081
taskkill /PID <PID> /F

# Or change port in application.properties
server.port=8082
```

---

## 📱 URLs Reference

| Page | URL | Access |
|------|-----|--------|
| Home | http://localhost:8081 | Public |
| Role Selection | http://localhost:8081/register | Public |
| Student Registration | http://localhost:8081/register-student | Public |
| Creator Registration | http://localhost:8081/register-creator | Public |
| Login | http://localhost:8081/login | Public |
| Student Dashboard | http://localhost:8081/student/dashboard | Student Only |
| Creator Dashboard | http://localhost:8081/creator/dashboard | Creator Only |
| Admin Dashboard | http://localhost:8081/admin/dashboard | Admin Only |

---

## 🎨 Features Summary

### Student Features
- ✅ Free registration
- ✅ Email verification
- ✅ Practice tests
- ✅ Password-protected tests
- ✅ Whitelist-based access
- ✅ View own results
- ✅ Progress tracking

### Creator Features
- ✅ One-time ₹500 payment
- ✅ Email verification
- ✅ Secure payment via Razorpay
- ✅ Create unlimited tests
- ✅ Set test passwords
- ✅ Whitelist students
- ✅ View student results
- ✅ Edit/delete own tests

### Security Features
- ✅ JWT authentication
- ✅ Bcrypt password encryption
- ✅ Role-based access control
- ✅ Payment signature verification
- ✅ Email verification
- ✅ Test password encryption

---

## 📞 Support

For issues or questions:
1. Check ARCHITECTURE.md for detailed documentation
2. Check IMPLEMENTATION_SUMMARY.md for feature details
3. Check application logs in terminal
4. Check database for data verification

---

## ✅ Pre-Launch Checklist

- [ ] Razorpay keys configured
- [ ] Email SMTP configured
- [ ] Database created and running
- [ ] Application compiles successfully
- [ ] Student registration tested
- [ ] Creator registration tested
- [ ] Payment flow tested
- [ ] Test access control tested
- [ ] Email OTPs working
- [ ] Login working for both roles

---

**🎉 You're all set! Start testing your application now!**

**Default Admin Login:**
- Username: `admin`
- Password: `admin123`
- URL: http://localhost:8081/login
