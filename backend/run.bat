@echo off
cd /d E:\school\智慧校园综合服务平台\backend
set JAVA_HOME=E:\school\jdk
set PATH=%JAVA_HOME%\bin;%PATH%
java -Xms256m -Xmx512m -cp "target/classes;target/dependency/*" com.campus.lostandfound.LostAndFoundApplication
pause
