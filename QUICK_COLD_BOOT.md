# ⚡ QUICK GUIDE: Cold Boot Emulator

## 🎯 Mục Đích
Fix internet trên emulator bằng cách restart hoàn toàn.

---

## 📋 BƯỚC LÀM (2 PHÚT)

### **Bước 1: Mở AVD Manager**
```
Android Studio → Tools → Device Manager
hoặc
Click icon điện thoại bên phải toolbar
```

### **Bước 2: Stop Emulator (nếu đang chạy)**
```
Tìm "Pixel_6" trong danh sách
Nếu đang chạy (có icon ■ Stop) → Click Stop
Đợi emulator tắt hoàn toàn
```

### **Bước 3: Cold Boot**
```
Bên cạnh Pixel_6:
Click dropdown ▼ bên cạnh icon ▶️
Chọn: "Cold Boot Now"
```

**Hoặc:**
```
Right-click vào Pixel_6 → Cold Boot Now
```

### **Bước 4: Đợi Boot Xong**
```
Emulator sẽ khởi động (mất ~1-2 phút)
Đợi đến khi thấy màn hình Home
```

---

## 🧪 TEST NGAY

### **Test 1: Google.com**
```
1. Mở Chrome trên emulator
2. Gõ: google.com
3. Enter
4. ✅ Load được → Internet works!
5. ❌ Không load → Thử Method 2
```

### **Test 2: Unsplash Image**
```
1. Chrome vẫn mở
2. Paste URL: https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400
3. Enter
4. ✅ Thấy ảnh điện thoại → Perfect!
5. ❌ Không thấy → SSL issue, dùng workaround
```

### **Test 3: App**
```
1. Launch app (đã cài sẵn)
2. Login
3. Vào Home
4. ✅ Thấy hình ảnh sản phẩm → SUCCESS! 🎉
5. ❌ Vẫn xám → Check logcat
```

---

## ✅ NẾU THÀNH CÔNG

```
✅ Chrome load google.com
✅ Chrome load Unsplash
✅ App hiển thị hình ảnh

→ DONE! Giữ nguyên URLs Unsplash trong database
→ App sẽ hoạt động bình thường
→ Không cần chạy SQL gì thêm
```

---

## ❌ NẾU VẪN THẤT BẠI

### Option 1: Wipe Data (Mạnh hơn)
```
AVD Manager → Pixel_6 → Dropdown → Wipe Data
→ Sẽ mất hết data, phải cài lại app
→ Nhưng thường fix được internet
```

### Option 2: Workaround (Nhanh nhất)
```
Chạy SQL:
fix_images_no_internet.sql

Restart app

Thấy hình màu placeholder
```

---

## 🎯 TÓM TẮT

| Action | Time | Success Rate |
|--------|------|--------------|
| Cold Boot | 2 phút | 80% |
| Wipe Data | 5 phút | 95% |
| Workaround SQL | 1 phút | 100% |

**Recommend:** Thử Cold Boot trước → Nếu không được → Dùng SQL

---

**Hãy thử Cold Boot ngay và cho tôi biết:**
- ✅/❌ Chrome load google.com?
- ✅/❌ Chrome load Unsplash?
- ✅/❌ App hiển thị hình?

