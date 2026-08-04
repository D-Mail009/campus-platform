@echo off
echo 开始执行智慧校园综合服务平台测试...
echo.

cd /d "%~dp0"

echo 1. 执行功能测试...
mvn test -Dtest=AuthControllerTest,PostControllerTest,SecondHandControllerTest -q
echo 功能测试完成
echo.

echo 2. 执行性能测试...
mvn test -Dtest=PerformanceTest -q
echo 性能测试完成
echo.

echo 3. 执行安全性测试...
mvn test -Dtest=SecurityTest -q
echo 安全性测试完成
echo.

echo 所有测试执行完毕！
pause