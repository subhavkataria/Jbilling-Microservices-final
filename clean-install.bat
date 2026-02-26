@echo off
echo ========================================
echo Clean Install for All Services
echo ========================================

cd services\customer-service
echo [1/6] Clean installing customer-service...
call mvn clean install -DskipTests
cd ..\..

cd services\product-catalog-service
echo [2/6] Clean installing product-catalog-service...
call mvn clean install -DskipTests
cd ..\..

cd services\api-gateway
echo [3/6] Clean installing api-gateway...
call mvn clean install -DskipTests
cd ..\..

cd services\mediation-service
echo [4/6] Clean installing mediation-service...
call mvn clean install -DskipTests
cd ..\..

cd services\notification-service
echo [5/6] Clean installing notification-service...
call mvn clean install -DskipTests
cd ..\..

cd services\eureka-server
echo [6/6] Clean installing eureka-server...
call mvn clean install -DskipTests
cd ..\..

cd frontend
echo [Frontend] Installing npm packages...
call npm ci
cd ..

echo ========================================
echo Clean Install Completed Successfully!
echo ========================================
