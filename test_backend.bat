@echo off
echo ======================================
echo TEST BACKEND API - Products Thumbnails
echo ======================================
echo.

echo Testing: http://localhost:8080/api/products
echo.

curl -s http://localhost:8080/api/products > response.json

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Cannot connect to backend!
    echo.
    echo Make sure Spring Boot backend is running on port 8080
    echo.
    pause
    exit /b 1
)

echo [SUCCESS] Connected to backend
echo.

echo Checking first product thumbnail...
echo.

findstr /C:"thumbnail" response.json > thumbnails.txt

if %ERRORLEVEL% EQU 0 (
    echo Found thumbnails in response:
    type thumbnails.txt
    echo.
    echo.
    echo [IMPORTANT] Check if thumbnails have valid URLs!
    echo.
    echo Valid examples:
    echo   - https://images.unsplash.com/photo-xxx.jpg
    echo   - http://localhost:8080/images/product.jpg
    echo   - /images/product.jpg
    echo.
    echo Invalid:
    echo   - null
    echo   - "" (empty string)
    echo.
) else (
    echo [WARNING] No thumbnails found in response!
    echo.
    echo You need to update your database with:
    echo   UPDATE products SET thumbnail = 'https://images.unsplash.com/photo-xxx.jpg' WHERE id = 1;
    echo.
)

echo.
echo Full response saved to: response.json
echo Thumbnails saved to: thumbnails.txt
echo.
echo Press any key to view full response...
pause > nul
type response.json
echo.
echo.
pause

