# 📚 Online Examination System

A secure, scalable online examination platform built with Spring Boot, Spring Security, JPA/Hibernate, and modern web technologies.

## 🎯 Features

### 👥 User Roles
- **Admin**: Create & manage exams, add questions, view results, manage users
- **Student**: Register, take exams, view results, track progress

### 🔐 Security
- JWT-based authentication
- Bcrypt password encryption
- Role-based access control (RBAC)
- CORS protection
- Secure session management

### 📝 Exam Features
- Automatic answer evaluation
- Real-time exam timer with auto-submit
- Multiple question types (MCQ, True/False, Short Answer)
- Instant result calculation
- Question navigation
- Responsive design with Bootstrap

## 🛠️ Tech Stack

**Backend:**
- Spring Boot 3.1.5
- Spring Security
- Spring Data JPA / Hibernate
- MySQL 8.0
- JWT (JSON Web Tokens)
- Apache Commons Lang

**Frontend:**
- HTML5, CSS3, JavaScript (ES6+)
- Bootstrap 5
- Font Awesome Icons
- Fetch API for REST calls

**Build Tool:**
- Maven 3.8+

## 📦 Prerequisites

- Java 17 or higher
- MySQL 8.0+
- Maven 3.8+
- Git

## ⚙️ Installation & Setup

### 1. Clone the Repository
```bash
git clone https://github.com/yourusername/online-exam-system.git
cd online-exam-system
```

### 2. Database Setup

**Create MySQL Database:**
```bash
mysql -u root -p
```

```sql
CREATE DATABASE online_exam_db;
USE online_exam_db;
```

**Run Schema Script:**
```bash
source src/main/resources/database/schema.sql
```

### 3. Configure Database Connection

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/online_exam_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password
```

### 4. Build the Project
```bash
mvn clean install
```

### 5. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## 📖 Usage Guide

### Admin Operations

1. **Login as Admin**
   - Username: `admin`
   - Password: `admin123`

2. **Create an Exam**
   - Go to Admin Dashboard → Manage Exams
   - Click "Create New Exam"
   - Fill exam details (name, duration, marks, questions)

3. **Add Questions**
   - Select exam → Add Questions
   - Enter question text and options
   - Mark correct answer
   - Set marks and difficulty level

4. **Publish Exam**
   - Click "Publish" button
   - Exam becomes available for students

5. **View Results**
   - Go to "View Results" tab
   - See all student results with analytics

### Student Operations

1. **Register Account**
   - Click "Register Now"
   - Fill required fields
   - Click Register

2. **Login**
   - Enter credentials
   - Check "Available Exams"

3. **Take Exam**
   - Select exam from list
   - Click "Start Exam"
   - Answer questions (timer starts automatically)
   - Click "Submit Exam" when done

4. **View Results**
   - Go to "My Results"
   - See score, percentage, and detailed analysis

## 📁 Project Structure

```
online-exam-system/
├── src/
│   ├── main/
│   │   ├── java/com/exam/online/
│   │   │   ├── config/              # Configuration classes
│   │   │   ├── controller/          # REST API Controllers
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   ├── entity/              # JPA Entities
│   │   │   ├── exception/           # Custom Exceptions
│   │   │   ├── repository/          # Data Access Layer
│   │   │   ├── security/            # Security Configuration
│   │   │   ├── service/             # Business Logic Layer
│   │   │   └── OnlineExamSystemApplication.java
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/             # Stylesheets
│   │       │   └── js/              # JavaScript files
│   │       ├── templates/           # HTML pages
│   │       ├── application.properties
│   │       └── database/schema.sql
│   └── test/
├── pom.xml
├── README.md
└── .gitignore
```

## 🔑 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration
- `POST /api/auth/validate` - Validate JWT token

### Exams
- `GET /api/exams` - Get all exams
- `GET /api/exams/{examId}` - Get exam details
- `GET /api/exams/published` - Get published exams
- `POST /api/exams` - Create exam (Admin only)
- `PUT /api/exams/{examId}` - Update exam (Admin only)
- `DELETE /api/exams/{examId}` - Delete exam (Admin only)
- `PUT /api/exams/{examId}/publish` - Publish exam (Admin only)

### Questions
- `GET /api/questions/exam/{examId}` - Get exam questions
- `POST /api/questions/exam/{examId}` - Create question (Admin only)
- `PUT /api/questions/{questionId}` - Update question (Admin only)
- `DELETE /api/questions/{questionId}` - Delete question (Admin only)

### Results
- `POST /api/results/exam/{examId}/submit` - Submit exam
- `GET /api/results/exam/{examId}/student/{studentId}` - Get result
- `GET /api/results/student/{studentId}` - Get all student results
- `GET /api/results/exam/{examId}` - Get exam results (Admin only)

### Users
- `GET /api/users/{userId}` - Get user details
- `GET /api/users` - Get all users (Admin only)
- `PUT /api/users/{userId}` - Update user profile
- `DELETE /api/users/{userId}` - Delete user (Admin only)

## 📊 Database Schema

### Tables
1. **roles** - User roles (ADMIN, STUDENT)
2. **users** - System users
3. **exams** - Examination details
4. **questions** - Exam questions
5. **exam_sessions** - Student exam sessions
6. **student_answers** - Student's submitted answers
7. **results** - Exam results and scores

### Entity Relationships
```
User (1) ──→ (Many) Exam
User (1) ──→ (Many) ExamSession
Exam (1) ──→ (Many) Question
Exam (1) ──→ (Many) Result
ExamSession (1) ──→ (Many) StudentAnswer
```

## 🔒 Authentication Flow

1. User submits login credentials
2. Server validates credentials and checks user role
3. Server generates JWT token (valid for 24 hours)
4. Client stores token in localStorage
5. Token is sent in Authorization header for protected requests
6. Server validates token for each protected request

## ⏱️ Exam Timer Implementation

- Timer starts when exam begins
- Remaining time displayed at top of exam page
- Timer color changes:
  - **Green**: > 5 minutes
  - **Yellow**: 1-5 minutes
  - **Red**: < 1 minute
- Auto-submit triggered when timer reaches 0

## 📈 Result Calculation

```
Percentage = (Obtained Marks / Total Marks) × 100

Status = 
  - PASS if Percentage ≥ Passing Percentage
  - FAIL if Percentage < Passing Percentage
```

## 🧪 Testing

### Sample Test Cases

**Login Test:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Fetch Exams:**
```bash
curl -X GET http://localhost:8080/api/exams/published \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 🐛 Troubleshooting

### Database Connection Error
- Verify MySQL is running
- Check connection string in application.properties
- Ensure database exists

### Port Already in Use
```bash
# Change port in application.properties
server.port=8081
```

### JWT Token Expired
- Token validity: 24 hours
- Login again to get new token

## 🚀 Deployment

### Docker Deployment

Create `Dockerfile`:
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

Build and run:
```bash
docker build -t online-exam-system .
docker run -p 8080:8080 online-exam-system
```

### Cloud Deployment

**AWS:**
- Deploy to AWS Elastic Beanstalk
- Use RDS for MySQL
- Configure security groups

**Azure:**
- Deploy to App Service
- Use Azure Database for MySQL
- Configure networking

## 📝 Configuration

### JWT Settings
Edit `application.properties`:
```properties
app.jwt.secret=YourSecretKeyHere
app.jwt.expiration=86400000  # 24 hours in milliseconds
```

### Database Settings
```properties
spring.jpa.hibernate.ddl-auto=update  # auto | create | create-drop | none
spring.jpa.show-sql=false
```

## 👨‍💻 Development

### Code Style Guidelines
- Use meaningful variable names
- Write javadoc for public methods
- Follow Spring Boot conventions
- Use DTOs for API responses

### Git Workflow
```bash
git checkout -b feature/exam-feature
git commit -m "Add new feature"
git push origin feature/exam-feature
# Create Pull Request
```

## 📄 License

This project is licensed under the MIT License - see LICENSE file for details.

## 🤝 Contributing

Contributions are welcome! Please:
1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📧 Support

For questions or issues:
- Create an issue on GitHub
- Email: support@onlineexam.com
- Documentation: [Wiki](link-to-wiki)

## 📚 Learning Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security Guide](https://spring.io/guides/gs/securing-web/)
- [JPA/Hibernate Tutorial](https://www.baeldung.com/hibernate-tutorial)
- [JWT Authentication](https://jwt.io)
- [Bootstrap Documentation](https://getbootstrap.com/docs)

## 🎓 Next Steps

1. Deploy to cloud platform
2. Add email notifications
3. Implement progress tracking
4. Add analytics dashboard
5. Support for file upload questions
6. Mobile app development

---

**Version**: 1.0.0  
**Last Updated**: February 2024  
**Author**: Your Name  
**Status**: Production Ready ✅
