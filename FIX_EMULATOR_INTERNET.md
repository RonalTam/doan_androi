# 🌐 FIX INTERNET TRÊN EMULATOR - CÁCH ĐÚNG ĐẮN

## ❓ TẠI SAO NÊN FIX INTERNET THAY VÌ DÙNG WORKAROUND?

### ✅ Lợi Ích:
1. **Ảnh đẹp hơn** - Dùng ảnh thật từ Unsplash thay vì placeholder
2. **Giống production** - App sẽ hoạt động như thật
3. **Test đầy đủ** - Có thể test mọi tính năng cần internet
4. **Không phải thay đổi database** - Giữ nguyên URLs đẹp

### ❌ Workaround (HTTP Placeholder):
- Chỉ là giải pháp tạm thời
- Ảnh không đẹp (chỉ là màu + text)
- Không giống môi trường thật
- Vẫn phải fix sau

---

## 🔧 CÁCH FIX INTERNET TRÊN EMULATOR

### **Method 1: Restart Emulator (Nhanh Nhất - 2 phút)**

#### Bước 1: Stop Emulator hiện tại
```
Android Studio → AVD Manager → Pixel_6 → Stop (nếu đang chạy)
```

#### Bước 2: Cold Boot
```
AVD Manager → Pixel_6 → Dropdown bên cạnh ▶️ → Cold Boot Now
```

**Cold Boot sẽ:**
- Restart hoàn toàn emulator
- Reset network stack
- Clear network cache
- Thường fix được 80% vấn đề internet

#### Bước 3: Kiểm tra sau khi boot
```
1. Emulator mở xong
2. Mở Settings → Network & Internet → WiFi
3. Check "AndroidWifi" connected
4. Mở Chrome → truy cập google.com
5. Nếu load được → ✅ Internet OK!
```

---

### **Method 2: Wipe Data (Mạnh Hơn - 5 phút)**

**Cảnh báo:** Sẽ mất tất cả data trong emulator (bao gồm app đã cài)

#### Bước 1: Wipe Data
```
Android Studio → AVD Manager → Pixel_6 → Dropdown → Wipe Data
```

#### Bước 2: Start lại
```
Click ▶️ Play để start emulator
```

#### Bước 3: Cài lại app
```bash
cd D:\androistudio\AppShopDienTu
.\gradlew installDebug
```

#### Bước 4: Test internet
```
Chrome → google.com
Nếu load được → ✅ Done!
```

---

### **Method 3: Check Network Settings (Chi Tiết)**

#### Bước 1: Check WiFi trong Emulator
```
Emulator → Settings → Network & Internet → WiFi
```

**Expected:**
- WiFi: ON
- AndroidWifi: Connected
- Internet: Available

**Nếu không connected:**
1. Toggle WiFi off/on
2. Forget network → Reconnect
3. Restart emulator

#### Bước 2: Check Emulator Network Mode
```
Android Studio → AVD Manager → Pixel_6 → Edit (icon bút chì)
→ Show Advanced Settings
→ Network → Mode: "NAT" (mặc định)
```

Nếu không phải NAT, đổi thành NAT và restart.

---

### **Method 4: Fix từ Command Line (Advanced)**

#### Check ADB connection
```bash
# PowerShell
cd D:\androistudio\AppShopDienTu

# List devices
adb devices

# Should show:
# emulator-5554   device
```

#### Restart ADB
```bash
adb kill-server
adb start-server
```

#### Set emulator DNS
```bash
# Connect to emulator shell
adb shell

# Inside emulator shell:
setprop net.dns1 8.8.8.8
setprop net.dns2 8.8.4.4
exit
```

---

### **Method 5: Check Host Machine Network**

Emulator dùng internet từ máy tính host. Nếu máy tính không có internet → emulator cũng không có.

#### Bước 1: Check máy tính có internet
```
Mở browser trên máy tính → google.com
Nếu không load → Fix máy tính trước!
```

#### Bước 2: Check Firewall
```
Windows Firewall có thể block emulator:
1. Control Panel → Windows Defender Firewall
2. Advanced Settings → Outbound Rules
3. Tìm "qemu" hoặc "emulator"
4. Ensure rule is Allowed
```

#### Bước 3: Check Antivirus
Antivirus có thể block emulator network. Thử:
1. Tạm thời disable antivirus
2. Test emulator internet
3. Nếu OK → Add emulator to whitelist

---

## 🧪 TEST INTERNET SAU KHI FIX

### Test 1: Browser Test
```
1. Mở Chrome trên emulator
2. Truy cập: https://www.google.com
3. ✅ Load được → Internet OK
4. ❌ Không load → Tiếp tục fix
```

### Test 2: Unsplash Test (Chính Xác)
```
1. Chrome trên emulator
2. Paste: https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400
3. ✅ Thấy ảnh điện thoại → Internet + HTTPS OK
4. ❌ Không thấy → Check DNS hoặc SSL
```

### Test 3: App Test
```
1. Launch app
2. Menu → Test Images (Debug)
3. Click "Test 2: HTTPS (Unsplash)"
4. Xem log:
   - "✅ SUCCESS" → Perfect!
   - "❌ FAILED" → Check log error
```

---

## 📊 TROUBLESHOOTING

### Vấn đề: Google.com load OK, nhưng Unsplash không load

**Nguyên nhân:** SSL/HTTPS certificate issue

**Fix:**
```
Emulator → Settings → Date & Time
→ Use network-provided time: ON
→ Restart emulator
```

Time sai có thể gây SSL certificate invalid.

---

### Vấn đề: WiFi connected nhưng vẫn không có internet

**Fix:**
```bash
# Reset network trong emulator
adb shell

# Inside shell:
su
settings put global captive_portal_mode 0
settings put global airplane_mode_on 1
am broadcast -a android.intent.action.AIRPLANE_MODE
settings put global airplane_mode_on 0
am broadcast -a android.intent.action.AIRPLANE_MODE
exit
```

---

### Vấn đề: Proxy/VPN trên máy tính

Nếu máy tính dùng proxy/VPN, emulator có thể không kết nối được.

**Fix:**
```
Option 1: Disable proxy/VPN tạm thời
Option 2: Configure emulator proxy:
  AVD Manager → Edit → Show Advanced Settings
  → Proxy → Manual proxy configuration
  → Enter proxy details
```

---

## ✅ SAU KHI FIX XONG

### Verify Internet Hoạt Động:
```
✅ Chrome load google.com
✅ Chrome load Unsplash URLs
✅ App Test Images → Test 2 SUCCESS
```

### Launch App:
```
1. App đã cài sẵn (không cần reinstall)
2. Launch → Login
3. Vào Home
4. Sẽ thấy hình ảnh từ Unsplash! 🎉
```

**Database đã có URLs Unsplash sẵn rồi, không cần thay đổi gì!**

---

## 🎯 LỘ TRÌNH FIX

### Priority 1: Quick Fix (Nên thử trước)
```
1. Cold Boot emulator (2 phút)
2. Test Chrome → google.com
3. Test Chrome → Unsplash URL
4. Launch app → Xem có hình không
```

### Priority 2: Deep Fix (Nếu Quick Fix không work)
```
1. Wipe Data emulator (5 phút)
2. Set DNS to 8.8.8.8
3. Check firewall/antivirus
4. Test lại
```

### Priority 3: Workaround (Nếu không fix được)
```
1. Dùng HTTP Placeholder URLs
2. Chạy SQL: fix_images_no_internet.sql
3. Restart app
```

---

## 📁 FILES REFERENCE

1. **FIX_EMULATOR_INTERNET.md** ← File này
2. **fix_images_no_internet.sql** ← Workaround (nếu không fix được)
3. **FINAL_SOLUTION_NO_INTERNET.md** ← Workaround guide

---

## 💡 KẾT LUẬN

**Nên làm:** Fix internet trên emulator (đúng đắn, lâu dài)

**Workaround:** Dùng HTTP placeholder (tạm thời, nhanh chóng)

**Recommend:**
1. Thử Cold Boot trước (2 phút)
2. Nếu OK → Keep Unsplash URLs (đẹp)
3. Nếu không → Dùng HTTP placeholder (functional)

---

**Bạn muốn:**
- [ ] Option A: Thử fix internet (Cold Boot) - tôi hướng dẫn chi tiết
- [ ] Option B: Dùng HTTP placeholder ngay (chạy SQL) - nhanh hơn

**Cho tôi biết bạn chọn option nào!** 🚀

