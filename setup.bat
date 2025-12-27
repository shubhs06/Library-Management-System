@echo off
echo Library Management System Setup
echo ================================

echo.
echo Checking Java installation...
java -version
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java JDK and add it to your PATH
    pause
    exit /b 1
)

echo.
echo Java is installed successfully!

echo.
echo Checking for MySQL Connector...
if not exist "mysql-connector-j-8.0.33.jar" (
    echo MySQL Connector JAR not found!
    echo.
    echo Please download MySQL Connector/J from:
    echo https://dev.mysql.com/downloads/connector/j/
    echo.
    echo Download the ZIP file, extract it, and copy mysql-connector-j-8.0.33.jar
    echo to this directory.
    echo.
    pause
    exit /b 1
)

echo MySQL Connector found!

echo.
echo Compiling Java files...
javac -cp ".;mysql-connector-j-8.0.33.jar" -d build src\com\library\**\*.java
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Compilation failed
    pause
    exit /b 1
)

echo Compilation successful!

echo.
echo Setup complete! You can now run the application:
echo.
echo For Console Interface:
echo java -cp ".;build;mysql-connector-j-8.0.33.jar" com.library.console.ConsoleApp
echo.
echo For GUI Interface:
echo java -cp ".;build;mysql-connector-j-8.0.33.jar" com.library.gui.LibraryGUI
echo.

pause
