@echo off
chcp 65001 >nul
cd /d D:\hotel-server
echo ============================================
echo  MAX 酒店预订服务
echo  启动后访问: http://localhost:8080/api/bookings
echo  关闭窗口即停止服务
echo ============================================
echo.
"D:\WebPrograme\bin\java.exe" -jar target\hotel-server-1.0.0.jar
pause
