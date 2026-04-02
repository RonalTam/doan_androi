# 🔐 FIX: 401 Unauthorized khi vào Cart (Đã Login)

## 🐛 VẤN ĐỀ

```
✅ Login thành công
✅ Vào Home OK
❌ Vào Cart → 401 Unauthorized
❌ Log: "Chưa đăng nhập hoặc session hết hạn"
```

---

## 🔍 NGUYÊN NHÂN CÓ THỂ

### 1. Backend Dùng Session Cookie (Không Phải JWT)
Từ log trước: `LoginResponse(token=null, ...)`
→ Backend **KHÔNG** trả về JWT token
→ Backend dùng **session-based authentication**
→ Cookie session không được lưu/gửi đúng cách

### 2. Cookie Bị Mất Sau Khi Đóng App
OkHttp CookieJar lưu cookies trong memory
→ Đóng app → cookies mất
→ Mở lại → không có session cookie
→ Request → 401

### 3. Cookie Persistence Không Có
App không lưu cookies vào SharedPreferences
→ Chỉ lưu trong RAM
→ Restart app = mất session

---

## ✅ GIẢI PHÁP

### Solution 1: Implement Persistent CookieJar (RECOMMEND)

Lưu cookies vào SharedPreferences thay vì memory.

**Tạo file mới:** `PersistentCookieJar.kt`

```kotlin
package tam.dev.appshopdientu.utils

import android.content.Context
import android.content.SharedPreferences
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

class PersistentCookieJar(context: Context) : CookieJar {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "cookie_prefs", 
        Context.MODE_PRIVATE
    )
    
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val editor = prefs.edit()
        
        cookies.forEach { cookie ->
            val key = "${url.host}_${cookie.name}"
            val value = "${cookie.value}|${cookie.expiresAt}|${cookie.path}|${cookie.domain}"
            editor.putString(key, value)
        }
        
        editor.apply()
    }
    
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val cookies = mutableListOf<Cookie>()
        val allCookies = prefs.all
        
        allCookies.forEach { (key, value) ->
            if (key.startsWith(url.host) && value is String) {
                val parts = value.split("|")
                if (parts.size >= 4) {
                    val cookieName = key.substringAfter("_")
                    val cookieValue = parts[0]
                    val expiresAt = parts[1].toLongOrNull() ?: 0L
                    
                    // Check if cookie expired
                    if (expiresAt > System.currentTimeMillis()) {
                        val cookie = Cookie.Builder()
                            .name(cookieName)
                            .value(cookieValue)
                            .domain(url.host)
                            .expiresAt(expiresAt)
                            .build()
                        cookies.add(cookie)
                    }
                }
            }
        }
        
        return cookies
    }
    
    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
```

**Update RetrofitClient.kt:**

```kotlin
private lateinit var persistentCookieJar: PersistentCookieJar

fun init(context: Context) {
    tokenManager = TokenManager(context)
    persistentCookieJar = PersistentCookieJar(context)
}

private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
    .cookieJar(persistentCookieJar)  // ← Use persistent instead of memory
    // ...rest
```

---

### Solution 2: Backend Cần Cấu Hình CORS + Credentials

Spring Boot backend cần config để gửi cookies:

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("*")  // Production: specify exact origins
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowCredentials(true)  // ← QUAN TRỌNG cho cookies!
                .maxAge(3600);
    }
}
```

---

### Solution 3: Check Cookie Domain và Path

Cookies phải có domain/path đúng:

**Backend (Spring):**
```java
Cookie cookie = new Cookie("JSESSIONID", session.getId());
cookie.setPath("/");
cookie.setHttpOnly(true);
cookie.setMaxAge(3600);  // 1 hour
response.addCookie(cookie);
```

---

## 🧪 DEBUG STEPS

### Step 1: Check Log Sau Khi Login

Sau khi login, xem log:

```
🍪 Saving X cookies from 10.0.2.2
   Cookie: JSESSIONID = abc123...
🔐 JWT Token: NONE
```

**Nếu thấy:**
- ✅ "Saving 1-2 cookies" → Backend gửi cookie session
- ❌ "Saving 0 cookies" → Backend không gửi cookie

### Step 2: Check Log Khi Vào Cart

```
🍪 Loading X cookies for 10.0.2.2
   Sending cookie: JSESSIONID
🔐 JWT Token: NONE
```

**Nếu thấy:**
- ✅ "Loading 1-2 cookies" → Cookies được gửi kèm
- ❌ "Loading 0 cookies" → Cookies bị mất!

### Step 3: Test Persistence

1. Login
2. Đóng app hoàn toàn
3. Mở lại app
4. Vào Cart

**Expected:**
- ✅ Với PersistentCookieJar → Vẫn thấy cookies → Cart OK
- ❌ Với Memory CookieJar → Không có cookies → 401

---

## 🚀 QUICK FIX (ĐÃ THÊM VÀO CODE)

### Đã Thêm Logging Chi Tiết

File `RetrofitClient.kt` đã được update với:
- ✅ Log số cookies saved/loaded
- ✅ Log JWT token status
- ✅ Log cookie names

### Test Ngay:

1. **Reinstall app** (build đang chạy)
2. **Login**
3. **Xem Logcat:**
   ```bash
   # Filter:
   tag:RetrofitClient
   ```
4. **Tìm:**
   ```
   🍪 Saving X cookies
   🔐 JWT Token: NONE hoặc EXISTS
   ```
5. **Vào Cart**
6. **Xem log:**
   ```
   🍪 Loading X cookies
   ```

**Nếu X = 0 khi load → Đó là vấn đề!**

---

## 💡 WORKAROUND TẠM THỜI

Nếu không muốn implement PersistentCookieJar ngay:

### Option A: Lưu Session ID Thủ Công

```kotlin
// Sau login, lưu JSESSIONID
val sessionId = response.headers()["Set-Cookie"]
    ?.find { it.startsWith("JSESSIONID") }
    ?.split(";")?.get(0)
    ?.split("=")?.get(1)

tokenManager.saveToken(sessionId)  // Lưu như token

// Trong interceptor:
.addHeader("Cookie", "JSESSIONID=$sessionId")
```

### Option B: Force Re-login

```kotlin
// Check isLoggedIn flag + có token/cookie không
if (isLoggedIn && !hasCookieOrToken()) {
    // Force re-login
    navigateToLogin()
}
```

---

## 📊 EXPECTED RESULTS

### Sau Fix (PersistentCookieJar):

```
✅ Login → Cookies saved to SharedPreferences
✅ Close app → Cookies persist
✅ Open app → Cookies loaded
✅ Vào Cart → Cookies sent → 200 OK
```

### Log Expected:

```
Login:
🍪 Saving 1 cookies from 10.0.2.2
   Cookie: JSESSIONID = xyz123...

Cart:
🍪 Loading 1 cookies for 10.0.2.2
   Sending cookie: JSESSIONID
→ 200 OK
```

---

## 🎯 ACTION PLAN

### Ngay Bây Giờ:

1. **App đang build** với logging
2. **Install xong** → Test
3. **Login** → Xem log cookies
4. **Vào Cart** → Xem log cookies load
5. **Cho tôi biết:**
   - Số cookies saved sau login?
   - Số cookies loaded khi vào cart?

### Nếu Cookies = 0:

→ Implement **PersistentCookieJar** (tôi sẽ làm ngay)

### Nếu Cookies > 0 nhưng vẫn 401:

→ Check backend CORS config
→ Check cookie domain/path

---

**Status:** ✅ Build với logging enhanced
**Next:** Test và cho tôi biết log cookies

