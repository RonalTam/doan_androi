-- ============================================
-- QUICK FIX: Test với HTTP Placeholder Images
-- ============================================
-- Các ảnh này CHẮC CHẮN hoạt động (HTTP, không cần SSL)

-- Top 10 products với màu khác nhau
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FF6B6B/FFFFFF?text=Product+1' WHERE id = 1;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/4ECDC4/FFFFFF?text=Product+2' WHERE id = 2;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/45B7D1/FFFFFF?text=Product+3' WHERE id = 3;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/96CEB4/FFFFFF?text=Product+4' WHERE id = 4;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FFEAA7/000000?text=Product+5' WHERE id = 5;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/DFE6E9/000000?text=Product+6' WHERE id = 6;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/74B9FF/FFFFFF?text=Product+7' WHERE id = 7;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/A29BFE/FFFFFF?text=Product+8' WHERE id = 8;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FD79A8/FFFFFF?text=Product+9' WHERE id = 9;
UPDATE products SET thumbnail = 'http://via.placeholder.com/400/FDCB6E/000000?text=Product+10' WHERE id = 10;

-- Verify
SELECT id, name, thumbnail FROM products LIMIT 10;

-- ============================================
-- Sau khi chạy SQL này:
-- 1. Restart app
-- 2. Sẽ thấy 10 ảnh màu khác nhau với text
-- 3. Nếu VẪN không thấy → Emulator không có internet
-- ============================================

