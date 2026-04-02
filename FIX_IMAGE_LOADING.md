# Fix Lỗi Không Hiển Thị Hình Ảnh Sản Phẩm

## Vấn Đề
Hình ảnh sản phẩm không hiển thị, chỉ thấy ô màu xám mặc định.

## Nguyên Nhân
1. **Backend trả về URL hình ảnh không đúng format**
   - Có thể là đường dẫn tương đối (vd: `/images/product.jpg`)
   - Có thể là URL localhost không thể truy cập từ emulator
   - Có thể là null hoặc empty string

2. **Picasso không có placeholder/error drawable phù hợp**
   - Sử dụng `android.R.color.darker_gray` không hiển thị tốt
   - Cần drawable tùy chỉnh

3. **ImageView có thể có kích thước 0 nếu dùng `wrap_content`**

## Giải Pháp Đã Áp Dụng

### 1. Cập nhật `ImageUtils.kt`
```kotlin
fun buildImageUrl(thumbnail: String?): String {
    // Nếu thumbnail null/blank → trả về placeholder URL
    if (thumbnail.isNullOrBlank()) {
        return "https://via.placeholder.com/400x400.png?text=No+Image"
    }
    
    // Xử lý các trường hợp:
    // - localhost → 10.0.2.2 (emulator)
    // - Relative path → Full URL
    // - Full URL → giữ nguyên
}
```

### 2. Tạo Placeholder Drawable
**File: `res/drawable/ic_placeholder_image.xml`**
```xml
<layer-list>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="#F5F5F5" />
            <corners android:radius="8dp" />
        </shape>
    </item>
    <item android:width="48dp" android:height="48dp" android:gravity="center">
        <shape android:shape="rectangle">
            <solid android:color="#BDBDBD" />
        </shape>
    </item>
</layer-list>
```

### 3. Cập nhật Picasso Loading
**ProductAdapter.kt, ProductDetailActivity.kt, CartAdapter.kt:**
```kotlin
PicassoClient.get()
    .load(imageUrl)
    .placeholder(R.drawable.ic_placeholder_image)  // ✅ Placeholder tùy chỉnh
    .error(R.drawable.ic_placeholder_image)        // ✅ Error drawable
    .fit()
    .centerCrop()
    .into(imageView)
```

### 4. Thêm Logging
```kotlin
val imageUrl = ImageUtils.buildImageUrl(product.thumbnail)
Log.d("ProductAdapter", "Loading image: $imageUrl")
```

## Kiểm Tra Backend

### Đảm bảo API trả về thumbnail đúng format:

#### ✅ Cách 1: URL đầy đủ từ internet
```json
{
  "id": 1,
  "name": "Sản phẩm",
  "thumbnail": "https://images.unsplash.com/photo-xxx.jpg"
}
```

#### ✅ Cách 2: Đường dẫn tương đối (app sẽ tự thêm base URL)
```json
{
  "thumbnail": "/images/products/product1.jpg"
}
```

#### ✅ Cách 3: Tên file (app sẽ tự thêm base URL + folder)
```json
{
  "thumbnail": "product1.jpg"
}
```

#### ❌ Tránh:
```json
{
  "thumbnail": null  // ❌
}
{
  "thumbnail": ""    // ❌
}
{
  "thumbnail": "http://localhost:8080/..."  // ❌ (không truy cập được từ emulator)
}
```

## Cấu Hình Backend Để Serve Static Images

### Spring Boot Configuration
```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:./uploads/images/")
                .setCachePeriod(3600);
    }
}
```

### Hoặc trong `application.properties`:
```properties
# Static resources
spring.web.resources.static-locations=file:./uploads/,classpath:/static/
spring.mvc.static-path-pattern=/images/**
```

## Kiểm Tra Kết Nối Mạng

### 1. Kiểm tra emulator có thể truy cập backend:
```bash
# Từ emulator browser, truy cập:
http://10.0.2.2:8080/api/products
```

### 2. Kiểm tra hình ảnh trực tiếp:
```bash
# Nếu backend trả về: "thumbnail": "/images/product1.jpg"
# Thử truy cập:
http://10.0.2.2:8080/images/product1.jpg
```

### 3. AndroidManifest.xml phải có quyền INTERNET:
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

### 4. Network Security Config (nếu dùng HTTP không phải HTTPS):
**File: `res/xml/network_security_config.xml`**
```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="true">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>
```

**AndroidManifest.xml:**
```xml
<application
    android:networkSecurityConfig="@xml/network_security_config"
    ...>
```

## Debug Tips

### Xem Log để kiểm tra URL:
```bash
adb logcat | grep -E "ImageUtils|ProductAdapter|Picasso"
```

### Log sẽ hiển thị:
```
ImageUtils: buildImageUrl: 'https://...' → 'https://...'
ProductAdapter: Loading image for Sản phẩm: https://...
Picasso: created [R0] Request{https://...}
```

### Nếu load fail:
```
Picasso: LOAD FAILED: https://... | java.net.UnknownHostException
```

## Test với Placeholder.com

Để test nhanh, có thể hardcode URL từ placeholder.com trong database:
```sql
UPDATE products 
SET thumbnail = 'https://via.placeholder.com/400x400.png?text=Product+Image'
WHERE id = 1;
```

Hoặc từ Unsplash (miễn phí):
```sql
UPDATE products 
SET thumbnail = 'https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400'
WHERE id = 1;
```

## Kết Quả

✅ Hình ảnh hiển thị từ URL hợp lệ
✅ Placeholder hiển thị khi đang loading
✅ Error drawable hiển thị khi load fail
✅ Log rõ ràng để debug

## Lưu Ý Quan Trọng

1. **Emulator dùng 10.0.2.2** thay vì localhost
2. **Real device** phải dùng IP máy tính trong LAN (vd: 192.168.1.100)
3. **HTTPS URLs** không cần config thêm
4. **HTTP URLs** cần network security config
5. **Picasso cache** có thể cần clear nếu đổi URL: `.memoryPolicy(MemoryPolicy.NO_CACHE)`

