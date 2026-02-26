@echo off
echo ========================================
echo Update Dependencies and Clean Install
echo ========================================
echo.

call update-dependencies.bat
echo.
echo ========================================
echo Starting Clean Install...
echo ========================================
echo.
call clean-install.bat

echo.
echo ========================================
echo All Operations Completed!
echo ========================================
