@echo off
echo [1/2] Пересобираем проект (Maven)...
call mvnw.cmd clean package -DskipTests

echo [2/2] Собираем образ и запускаем...
docker-compose up --build

echo Готово! Приложение запущено в фоне.
pause

