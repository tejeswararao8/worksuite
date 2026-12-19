@echo off
set DB_USERNAME=vveadmin
set DB_PASSWORD=vve@admin123
set KC_ADMIN_USERNAME=admin
set KC_ADMIN_PASSWORD=admin123
set MINIO_ACCESS_KEY=admin
set MINIO_SECRET_KEY=admin123456
set RABBITMQ_USER=admin
set RABBITMQ_PASS=admin123
set SMTP_USERNAME=
set SMTP_PASSWORD=

cd /d "d:\Vinit P\VTTHRMS\worksuite\platform\app\target"
"C:\Program Files\Java\jdk-21.0.11\bin\java.exe" -Dspring.profiles.active=docker -jar app-1.0.0-SNAPSHOT.jar
