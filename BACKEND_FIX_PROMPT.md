# 🔧 PROMPT SỬA BACKEND API - ĐĂNG KÝ TÀI KHOẢN

## VẤN ĐỀ HIỆN TẠI

Khi gọi API đăng ký từ Android app:
```
POST http://10.0.2.2:8080/api/auth/register
Content-Type: application/json
Body: {"fullName":"Ngo Nhat Tin","email":"tincode2mm@gmail.com","password":"tin123","phone":"0388475698"}
```

**Kết quả:** Server redirect về `/login` (HTTP 302) thay vì xử lý đăng ký.

**Nguyên nhân:** Spring Security đang chặn endpoint `/api/auth/register` và yêu cầu authentication.

---

## YÊU CẦU SỬA BACKEND

### 1. Cấu hình Spring Security cho phép public access đến endpoint đăng ký

Trong file **SecurityConfig.java** hoặc **WebSecurityConfig.java**, thêm:

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Cho phép public access đến các endpoint auth
                .requestMatchers("/api/auth/login").permitAll()
                .requestMatchers("/api/auth/register").permitAll()  // ⭐ THÊM DÒNG NÀY
                .requestMatchers("/register").permitAll()           // ⭐ THÊM DÒNG NÀY (nếu có)
                
                // Các endpoint khác
                .requestMatchers("/api/products/**").permitAll()
                .requestMatchers("/api/categories/**").permitAll()
                .anyRequest().authenticated()
            )
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/auth/**")  // ⭐ Disable CSRF cho API auth
            )
            .formLogin(form -> form
                .loginPage("/login")
                .permitAll()
            )
            .logout(logout -> logout.permitAll());

        return http.build();
    }
}
```

### 2. Đảm bảo Controller đúng cấu trúc

Trong **AuthController.java**:

```java
@RestController
@RequestMapping("/api/auth")  // ⭐ Base path
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")  // ⭐ Full path: /api/auth/register
    public ResponseEntity<LoginResponse> register(
        @Valid @RequestBody UserRegistrationDto registrationDto
    ) {
        try {
            User user = userService.registerNewUser(registrationDto);
            
            UserDto userDto = new UserDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getAddress(),
                user.getRole()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(new LoginResponse(true, "Đăng ký thành công", userDto));
                
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new LoginResponse(false, e.getMessage()));
                
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new LoginResponse(false, "Có lỗi xảy ra: " + e.getMessage()));
        }
    }
}
```

### 3. Kiểm tra LoginResponse có đúng cấu trúc

```java
public class LoginResponse {
    private boolean success;
    private String message;
    private String token;      // Optional - JWT token
    private UserDto user;      // Optional - user info
    
    // Constructors
    public LoginResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
    
    public LoginResponse(boolean success, String message, UserDto user) {
        this.success = success;
        this.message = message;
        this.user = user;
    }
    
    public LoginResponse(boolean success, String message, String token, UserDto user) {
        this.success = success;
        this.message = message;
        this.token = token;
        this.user = user;
    }
    
    // Getters and Setters
    // ...
}
```

### 4. Disable CSRF cho API endpoints (nếu cần)

Nếu vẫn gặp vấn đề, thêm:

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins("*")
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
            .allowedHeaders("*")
            .allowCredentials(false);
    }
}
```

---

## KIỂM TRA SAU KHI SỬA

### Test bằng Postman hoặc curl:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Test User",
    "email": "test@example.com",
    "password": "password123",
    "phone": "0123456789"
  }'
```

### Response mong đợi (Success):

```json
{
  "success": true,
  "message": "Đăng ký thành công",
  "token": "jwt_token_here",
  "user": {
    "id": 1,
    "email": "test@example.com",
    "fullName": "Test User",
    "phone": "0123456789",
    "address": null,
    "role": "USER"
  }
}
```

### Response mong đợi (Error - Email đã tồn tại):

```json
{
  "success": false,
  "message": "Email đã tồn tại",
  "token": null,
  "user": null
}
```

---

## CHECKLIST SỬA BACKEND

- [ ] Thêm `.requestMatchers("/api/auth/register").permitAll()` vào SecurityConfig
- [ ] Thêm `.requestMatchers("/register").permitAll()` vào SecurityConfig (nếu có)
- [ ] Disable CSRF cho `/api/auth/**` endpoints
- [ ] Kiểm tra `@RequestMapping("/api/auth")` ở class level
- [ ] Kiểm tra `@PostMapping("/register")` ở method level
- [ ] Đảm bảo LoginResponse có trường `success`, `message`, `token`, `user`
- [ ] Test endpoint bằng Postman/curl
- [ ] Kiểm tra không bị redirect về `/login`
- [ ] Verify response trả về JSON, không phải HTML

---

## LƯU Ý QUAN TRỌNG

1. **Endpoint phải là PUBLIC** - không yêu cầu authentication
2. **Response phải là JSON** - không phải HTML redirect
3. **CSRF phải được disable** cho API endpoints
4. **CORS phải được cấu hình** nếu gọi từ domain khác
5. **HTTP Status Code:**
   - 201 (CREATED) cho đăng ký thành công
   - 400 (BAD REQUEST) cho lỗi validation
   - 409 (CONFLICT) cho email đã tồn tại
   - 500 (INTERNAL SERVER ERROR) cho lỗi server

---

## NẾU VẪN GẶP VẤN ĐỀ

Kiểm tra log của Spring Boot để xem:
1. Request có đến controller không?
2. Spring Security có chặn không?
3. Exception nào được throw?

Enable debug logging:
```properties
# application.properties
logging.level.org.springframework.security=DEBUG
logging.level.org.springframework.web=DEBUG
```

---

**Sau khi sửa xong backend, test lại từ Android app để đảm bảo đăng ký hoạt động bình thường!**
