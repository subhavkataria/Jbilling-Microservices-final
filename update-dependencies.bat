@echo off
echo ========================================
echo Updating Dependencies for All Services
echo ========================================

cd services\customer-service
echo [1/6] Updating customer-service...
call mvn versions:use-latest-releases -DallowSnapshots=false
cd ..\..

cd services\product-catalog-service
echo [2/6] Updating product-catalog-service...
call mvn versions:use-latest-releases -DallowSnapshots=false
cd ..\..

cd services\api-gateway
echo [3/6] Updating api-gateway...
call mvn versions:use-latest-releases -DallowSnapshots=false
cd ..\..

cd services\mediation-service
echo [4/6] Updating mediation-service...
call mvn versions:use-latest-releases -DallowSnapshots=false
cd ..\..

cd services\notification-service
echo [5/6] Updating notification-service...
call mvn versions:use-latest-releases -DallowSnapshots=false
cd ..\..

cd services\eureka-server
echo [6/6] Updating eureka-server...
call mvn versions:use-latest-releases -DallowSnapshots=false
cd ..\..

cd frontend
echo [Frontend] Updating npm packages...
call npm update
cd ..

echo ========================================
echo Dependencies Updated Successfully!
echo ========================================
