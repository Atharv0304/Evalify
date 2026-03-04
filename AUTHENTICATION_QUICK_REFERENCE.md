# Quick Reference: Spring Security Authentication

## ✅ Correct Way to Get Authenticated User

### In Controller

```java
@RestController
@RequiredArgsConstructor
public class MyController {
    
    private final MyService myService;
    
    @PostMapping("/endpoint")
    public ResponseEntity<?> myEndpoint(Authentication auth) {
        // 1. Validate authentication
        if (auth == null || auth.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Authentication required"));
        }
        
        // 2. Extract email (principal)
        String email = auth.getName();
        
        // 3. Pass to service
        myService.doSomething(email);
        
        return ResponseEntity.ok("Success");
    }
}
```

### In Service

```java
@Service
@RequiredArgsConstructor
public class MyService {
    
    private final UserRepository userRepository;
    
    public void doSomething(String userEmail) {
        // Fetch user from database
        User user = userRepository.findByEmail(userEmail)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Now you have the full user object
        Integer userId = user.getUserId();
        String role = user.getRole().getRoleName();
        
        // Perform operations
    }
}
```

## ❌ Common Mistakes

### Mistake 1: Using Credentials
```java
// ❌ WRONG - credentials are null after authentication
Integer userId = (Integer) auth.getCredentials(); // Returns null!
```

### Mistake 2: Default Fallback
```java
// ❌ WRONG - security vulnerability
Integer userId = 1; // Default
if (auth != null) {
    userId = extractId(auth);
}
```

### Mistake 3: No Validation
```java
// ❌ WRONG - NullPointerException risk
String email = auth.getName(); // What if auth is null?
```

## 🔐 Authentication Object Structure

```java
Authentication auth = SecurityContextHolder.getContext().getAuthentication();

// Available methods:
auth.getName()           // ✅ Returns email (principal)
auth.getPrincipal()      // ✅ Returns email or UserDetails
auth.getAuthorities()    // ✅ Returns granted authorities/roles
auth.isAuthenticated()   // ✅ Returns true if authenticated

auth.getCredentials()    // ❌ Returns null (cleared after auth)
auth.getDetails()        // ⚠️  Returns request details (not user info)
```

## 📋 Complete Example

```java
@RestController
@RequestMapping("/api/batch")
@RequiredArgsConstructor
public class BatchController {
    
    private final BatchService batchService;
    
    @PostMapping("/request-delete/{batchId}")
    public ResponseEntity<?> requestBatchDeletion(
            @PathVariable Integer batchId, 
            Authentication auth) {
        
        // Step 1: Validate authentication
        if (auth == null || auth.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Authentication required"));
        }
        
        // Step 2: Extract email
        String email = auth.getName();
        
        // Step 3: Call service with email
        try {
            String message = batchService.requestBatchDeletion(batchId, email);
            return ResponseEntity.ok(ApiResponse.success(message, null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}
```

```java
@Service
@RequiredArgsConstructor
public class BatchService {
    
    private final UserRepository userRepository;
    private final BatchRepository batchRepository;
    private final JavaMailSender mailSender;
    
    public String requestBatchDeletion(Integer batchId, String creatorEmail) {
        // Step 1: Fetch user from database
        User creator = userRepository.findByEmail(creatorEmail)
            .orElseThrow(() -> new RuntimeException("Creator not found"));
        
        // Step 2: Verify authorization
        Batch batch = batchRepository.findById(batchId)
            .orElseThrow(() -> new RuntimeException("Batch not found"));
        
        if (!batch.getCreatorId().equals(creator.getUserId())) {
            throw new RuntimeException("Not authorized");
        }
        
        // Step 3: Generate OTP
        String otp = generateOtp();
        
        // Step 4: Send to authenticated user's email
        sendOtpEmail(creatorEmail, otp);
        
        return "OTP sent to " + creatorEmail;
    }
}
```

## 🛡️ Security Checklist

- [ ] Never use default fallback IDs
- [ ] Always validate `auth != null`
- [ ] Always validate `auth.getName() != null`
- [ ] Use `auth.getName()` to get email
- [ ] Fetch user from database using email
- [ ] Return 401 for missing/invalid authentication
- [ ] Pass email to service layer, not ID
- [ ] Verify authorization in service layer

## 🧪 Testing Commands

```bash
# Test with valid token
curl -X POST http://localhost:9999/api/batch/request-delete/1 \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json"

# Test without token (should fail)
curl -X POST http://localhost:9999/api/batch/request-delete/1 \
  -H "Content-Type: application/json"
```

## 📚 Additional Resources

- Spring Security Reference: https://docs.spring.io/spring-security/reference/
- JWT Best Practices: https://tools.ietf.org/html/rfc8725
- OWASP Authentication Cheat Sheet: https://cheatsheetseries.owasp.org/

---

**Remember:** `auth.getName()` is your friend! 🎯
