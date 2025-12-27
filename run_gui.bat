@echo off
echo Starting Library Management System - GUI Interface
echo ================================================

java -cp ".;build;mysql-connector-j-9.5.0.jar" com.library.gui.LibraryGUI

pause
