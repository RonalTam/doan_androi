-- =========================================================
-- FIX NGAY: Emulator Không Có Internet
-- =========================================================
-- Vì Chrome không mở được link, emulator không có internet tốt
-- → Dùng HTTP Placeholder URLs (simple, works without good internet)
-- =========================================================

-- Top 24 products với màu sắc khác nhau
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FF6B6B/FFFFFF?text=iPhone+15' WHERE id = 1;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/4ECDC4/FFFFFF?text=Samsung+S24' WHERE id = 2;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/45B7D1/FFFFFF?text=Tai+nghe+Sony' WHERE id = 3;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/96CEB4/FFFFFF?text=MacBook+Pro' WHERE id = 4;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FFEAA7/000000?text=iPad+Air' WHERE id = 5;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/DFE6E9/000000?text=AirPods+Pro' WHERE id = 6;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/74B9FF/FFFFFF?text=Apple+Watch' WHERE id = 7;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/A29BFE/FFFFFF?text=PS5' WHERE id = 8;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FD79A8/FFFFFF?text=Nintendo+Switch' WHERE id = 9;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FDCB6E/000000?text=Laptop+Dell' WHERE id = 10;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/E17055/FFFFFF?text=Camera+Sony' WHERE id = 11;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/00B894/FFFFFF?text=Smart+TV' WHERE id = 12;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/6C5CE7/FFFFFF?text=Speaker' WHERE id = 13;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FD79A8/000000?text=Keyboard' WHERE id = 14;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/00CEC9/000000?text=Mouse' WHERE id = 15;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FF7675/FFFFFF?text=Monitor' WHERE id = 16;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FDCB6E/000000?text=Tablet' WHERE id = 17;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/74B9FF/FFFFFF?text=Drone' WHERE id = 18;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/A29BFE/FFFFFF?text=GoPro' WHERE id = 19;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/55EFC4/000000?text=Smartwatch' WHERE id = 20;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FF6B9D/FFFFFF?text=Headphone' WHERE id = 21;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/C7ECEE/000000?text=Router' WHERE id = 22;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FF7979/FFFFFF?text=Webcam' WHERE id = 23;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/BADC58/000000?text=Microphone' WHERE id = 24;

-- Verify
SELECT id, name, thumbnail FROM products ORDER BY id LIMIT 10;

-- =========================================================
-- SAU KHI CHẠY SQL NÀY:
-- 1. Restart app
-- 2. Login
-- 3. Vào Home → Sẽ thấy 24 sản phẩm với hình màu khác nhau!
-- =========================================================

-- Màu sắc:
-- #FF6B6B = Đỏ
-- #4ECDC4 = Xanh dương
-- #45B7D1 = Xanh blue
-- #96CEB4 = Xanh lá
-- #FFEAA7 = Vàng
-- #DFE6E9 = Xám nhạt
-- #74B9FF = Xanh
-- #A29BFE = Tím
-- #FD79A8 = Hồng
-- #FDCB6E = Vàng cam
-- #E17055 = Cam
-- #00B894 = Xanh lá đậm
-- #6C5CE7 = Tím đậm
-- #00CEC9 = Xanh ngọc
-- #FF7675 = Đỏ nhạt
-- #55EFC4 = Xanh mint
-- #FF6B9D = Hồng đậm
-- #C7ECEE = Xanh nhạt
-- #FF7979 = Đỏ cam
-- #BADC58 = Xanh vàng

