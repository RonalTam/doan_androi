# 🔍 DEBUG: Tại Sao Hình Ảnh Không Hiển Thị?

## ✅ Đã Kiểm Tra

1. **Backend đang chạy** ✅
   - URL: http://localhost:8080/api/products
   - Response: 24 products
   - Thumbnails: Có URLs hợp lệ từ Unsplash

2. **Code đã được update** ✅
   - ImageUtils: Xử lý URLs
   - ProductAdapter: Load images với Picasso
   - Placeholder drawable: Tạo rồi
   - Logging: Đã thêm chi tiết

3. **Network config** ✅
   - AndroidManifest: có INTERNET permission
   - network_security_config.xml: cho phép cleartext traffic
   - App.kt: Picasso được init

4. **Build & Install** ✅
   - Build successful
   - Installed on emulator

## 🚨 VẤN ĐỀ CÓ THỂ

### Khả Năng 1: Emulator Không Có Internet
**Test:**
1. Mở Chrome browser trên emulator
2. Truy cập: https://www.google.com
3. Nếu không load được → emulator không có internet

**Fix:**
- Settings → Network & Internet → check WiFi connected
- Hoặc restart emulator

### Khả Năng 2: HTTPS Certificate Issues
Unsplash dùng HTTPS, emulator có thể có vấn đề với certificate.

**Test:**
Thử load ảnh từ HTTP thay vì HTTPS:
```sql
-- Update database với HTTP placeholder thay vì HTTPS Unsplash:
UPDATE products 
SET thumbnail = 'http://via.placeholder.com/400x400.png?text=Product'
WHERE id = 1;
```

### Khả Năng 3: Picasso Cache
Picasso có thể đang cache placeholder cũ.

**Fix:**
```kotlin
// Trong code, thêm:
.memoryPolicy(MemoryPolicy.NO_CACHE)
.networkPolicy(NetworkPolicy.NO_CACHE)
```

### Khả Năng 4: ImageView Không Được Render
Layout có thể có vấn đề.

**Fix:** Kiểm tra ImageView có `layout_height="180dp"` (fixed height)

## 📋 ACTION PLAN

### Bước 1: Check Internet on Emulator
```bash
# Từ Android Browser trên emulator:
https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400

# Nếu load được → internet OK
# Nếu không → emulator không có internet
```

### Bước 2: View Logcat
Mở Android Studio → Logcat → Filter: "ImageUtils|Picasso"

**Tìm:**
- ✅ "🔗 'https://...' → 'https://...'"
- ✅ "✅ Loaded: Product name"
- ❌ "❌ LOAD FAILED" hoặc "Exception"

### Bước 3: Test với Simple URL
Update 1 product trong DB với URL đơn giản:
```sql
UPDATE products 
SET thumbnail = 'http://via.placeholder.com/400/FF0000/FFFFFF?text=TEST'
WHERE id = 1;
```

Restart app, xem product đầu tiên có màu đỏ không.

### Bước 4: Check Picasso Indicators
App đã bật `indicatorsEnabled(true)`:
- **Xanh lá**: Load từ network thành công
- **Đỏ**: Load từ disk cache
- **Vàng**: Load từ memory cache

Nếu không thấy indicator gì → Picasso không load

## 🛠️ QUICK FIX OPTIONS

### Option A: Dùng Drawable Thay Vì URL (Tạm Thời)
1. Download 4 images về máy
2. Đặt vào `res/drawable/`
3. Update code load từ drawable thay vì URL

### Option B: Dùng Backend Local Images
1. Tạo folder: `backend/uploads/images/`
2. Copy images vào đó
3. Config Spring serve static:
```java
registry.addResourceHandler("/images/**")
        .addResourceLocations("file:./uploads/images/");
```
4. Update DB:
```sql
UPDATE products SET thumbnail = '/images/product1.jpg';
```

### Option C: Test với Glide Thay Vì Picasso
Có thể Picasso có bug, thử Glide:
```kotlin
Glide.with(context)
    .load(imageUrl)
    .placeholder(R.drawable.ic_placeholder_image)
    .error(R.drawable.ic_placeholder_image)
    .into(imageView)
```

## 📱 DEBUG VỚI ANDROID STUDIO

### 1. Open Logcat
Android Studio → Logcat → chọn device "Pixel_6"

### 2. Filter
Logcat filter: `tag:ImageUtils | tag:Picasso | tag:ProductAdapter`

### 3. Launch App
Mở app → vào HomeActivity (product list)

### 4. Xem Log
Sẽ thấy logs như:
```
ImageUtils: 🔗 'https://...' → 'https://...'
ProductAdapter: 📸 [1] iPhone 15 Pro Max
ProductAdapter:    thumbnail='https://images.unsplash.com/...'
ProductAdapter:    imageUrl='https://images.unsplash.com/...'
PicassoClient: ✅ Picasso initialized
```

**Nếu thấy:**
```
Picasso: ❌ LOAD FAILED: https://...
Picasso: ❌ Exception: UnknownHostException
```
→ Emulator không có internet hoặc không truy cập được domain

**Nếu thấy:**
```
Picasso: ❌ Exception: SSLException
```
→ HTTPS certificate issue

## 🎯 EXPECTED BEHAVIOR

Khi load ảnh thành công:
1. Placeholder xám hiển thị (ngay lập tức)
2. Loading... (vài giây)
3. Hình ảnh thật hiển thị
4. Có indicator màu xanh lá (góc trên phải)

Khi load fail:
1. Placeholder xám hiển thị (ngay lập tức)
2. Loading... (vài giây)
3. Placeholder vẫn ở đó (không đổi)
4. Log có error

## 📞 NEXT STEPS

1. **Launch app** trên emulator
2. **Mở Logcat** trong Android Studio
3. **Filter logs**: `ImageUtils|Picasso`
4. **Screenshot logs** và gửi lại
5. **Screenshot app** để xem có placeholder không

Nếu thấy placeholder (ô xám) → code OK, vấn đề là network/URL
Nếu không thấy gì → vấn đề là layout hoặc ImageView

---

**Status:** Waiting for test results
**Next:** Check logcat output

