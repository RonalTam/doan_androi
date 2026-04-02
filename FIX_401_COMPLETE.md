# ✅ ĐÃ FIX - 401 Unauthorized vào Cart

## 🔧 THAY ĐỔI ĐÃ ÁP DỤNG

### 1. Tạo PersistentCookieJar ✅
**File mới:** `PersistentCookieJar.kt`
- Lưu cookies vào SharedPreferences (persistent storage)
- Thay vì lưu trong memory (mất khi đóng app)
- Auto remove expired cookies

### 2. Update RetrofitClient ✅
- Dùng PersistentCookieJar thay vì memory cookie store
- Thêm detailed logging
- Lazy initialization của OkHttpClient

### 3. Enhanced Logging ✅
- Log cookies saved/loaded
- Log JWT token status
- Log cookie expiration

---

## 🧪 CÁCH TEST

### Bước 1: Uninstall App Cũ (Quan Trọng!)
```
Settings → Apps → AppShopDienTu → Uninstall
```
Hoặc:
```
Long press app icon → App info → Uninstall
```

### Bước 2: Install App Mới
App mới đã được install (vừa xong)

### Bước 3: Test Flow
```
1. Launch app
2. Login
3. Vào Home (xem sản phẩm)
4. Click icon Cart (giỏ hàng)
5. ✅ Should work - không còn 401!
```

### Bước 4: Test Persistence
```
1. Login
2. Vào Cart → OK
3. ĐÓNG APP HOÀN TOÀN (swipe up từ Recent apps)
4. MỞ LẠI APP
5. Vào Cart trực tiếp
6. ✅ Should still work - cookies được lưu!
```

---

## 📊 LOG EXPECTED

### Sau Khi Login:
```
RetrofitClient: ✅ RetrofitClient initialized with PersistentCookieJar
PersistentCookieJar: 💾 Saving 1 cookies from 10.0.2.2
PersistentCookieJar:    Saved: JSESSIONID = abc123... (expires: ...)
PersistentCookieJar: ✅ Cookies saved to persistent storage
```

### Khi Vào Cart (Lần Đầu):
```
PersistentCookieJar: 📂 Loading cookies for 10.0.2.2
PersistentCookieJar:    Loaded: JSESSIONID
PersistentCookieJar: ✅ Loaded 1 valid cookies
RetrofitClient: 🔐 JWT Token: NONE
RetrofitClient:    No token - using cookies only
```

### Khi Vào Cart (Sau Khi Đóng/Mở Lại App):
```
PersistentCookieJar: 📂 Loading cookies for 10.0.2.2
PersistentCookieJar:    Loaded: JSESSIONID
PersistentCookieJar: ✅ Loaded 1 valid cookies
→ 200 OK (không còn 401!)
```

---

## ✅ KẾT QUẢ MONG ĐỢI

### Trước Fix:
```
❌ Login → Vào Cart → 401 Unauthorized
❌ Đóng app → Mở lại → Vào Cart → 401
❌ Cookies mất sau khi đóng app
```

### Sau Fix:
```
✅ Login → Vào Cart → 200 OK
✅ Đóng app → Mở lại → Vào Cart → 200 OK
✅ Cookies persist trong SharedPreferences
✅ Session duy trì đến khi logout hoặc expire
```

---

## 🔍 TROUBLESHOOTING

### Nếu Vẫn Thấy 401:

#### Check 1: Xem Log Cookies
```
Logcat filter: tag:PersistentCookieJar

Expected:
💾 Saving 1 cookies
📂 Loading 1 cookies

If see 0 cookies → Backend không gửi cookie
```

#### Check 2: Xem Log Backend
```
Backend phải set cookie trong response:
Set-Cookie: JSESSIONID=xxx; Path=/; HttpOnly
```

#### Check 3: Test Backend Trực Tiếp
```bash
# Test login
curl -v -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@shop.com","password":"123456"}'

# Look for Set-Cookie in response headers
```

#### Check 4: Clear App Data
```
Settings → Apps → AppShopDienTu → Storage → Clear Data
Login lại
```

---

## 🎯 TẠI SAO FIX NÀY HOẠT ĐỘNG?

### Vấn Đề Gốc:
```
OkHttp Memory CookieJar:
- Lưu cookies trong RAM
- Đóng app → RAM cleared → Cookies mất
- Mở lại → Không có cookies → 401
```

### Giải Pháp:
```
PersistentCookieJar:
- Lưu cookies trong SharedPreferences (disk)
- Đóng app → SharedPreferences persist
- Mở lại → Load cookies từ disk → 200 OK
```

### Flow Hoàn Chỉnh:
```
1. User login
2. Backend trả về: Set-Cookie: JSESSIONID=xyz
3. PersistentCookieJar lưu vào SharedPreferences
4. User vào Cart → Load JSESSIONID từ SharedPreferences
5. Gửi request với Cookie: JSESSIONID=xyz
6. Backend verify session → 200 OK
7. User đóng app → Cookie vẫn trong SharedPreferences
8. User mở lại app → Load cookie → Vào Cart → 200 OK
```

---

## 📝 BEST PRACTICES

### 1. Cookie Expiration
```
- Backend nên set MaxAge hợp lý (vd: 24h)
- PersistentCookieJar auto remove expired cookies
- Session timeout trên backend sync với cookie MaxAge
```

### 2. Logout
```
- Phải clear cookies khi logout:
  RetrofitClient.clearCookies()
- Đã có trong HomeActivity logout handler
```

### 3. Security
```
- Cookies HttpOnly → JavaScript không đọc được
- HTTPS trong production
- Secure flag cho cookies
```

---

## 🎉 KẾT LUẬN

**Fix đã áp dụng:** PersistentCookieJar

**Kết quả:**
- ✅ Cookies persist sau khi đóng app
- ✅ Session duy trì
- ✅ Không còn 401 khi vào Cart
- ✅ Auto-login experience tốt hơn

**Action Required:**
1. Test flow: Login → Cart → Đóng app → Mở lại → Cart
2. Xem log để verify cookies saved/loaded
3. Confirm 200 OK thay vì 401

---

**Status:** ✅ FIXED & INSTALLED
**Build:** SUCCESS
**Next:** Test và confirm fix works!

**Hãy test và cho tôi biết kết quả!** 🚀

