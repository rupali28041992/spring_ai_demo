@echo off
SETLOCAL

REM === Configuration ===
SET PORT=3307
SET ZIPFILE=%~dp0mariadb-11.7.2-winx64.zip
SET INSTALLDIR=%~dp0
SET BASEDIR=%INSTALLDIR%mariadb-11.7.2-winx64
SET DATADIR=%BASEDIR%\data
SET MYINI=%DATADIR%\my.ini
SET PATH=%BASEDIR%\bin;%PATH%

REM === Extract ZIP if MariaDB not already extracted ===
IF NOT EXIST "%BASEDIR%\bin\mysqld.exe" (
    echo Extracting MariaDB...
    powershell -Command "Expand-Archive -Path '%ZIPFILE%' -DestinationPath '%INSTALLDIR%'"
)

REM === Initialize DB using mariadb-install-db.exe if not initialized ===
IF NOT EXIST "%DATADIR%\ibdata1" (
    echo Initializing MariaDB data directory using mariadb-install-db.exe...
    "%BASEDIR%\bin\mariadb-install-db.exe" --datadir="%DATADIR%"
)

REM === Create my.ini ===
echo Creating my.ini...
(
    echo [mysqld]
    echo basedir=%BASEDIR:\=\\%
    echo datadir=%DATADIR:\=\\%
    echo port=%PORT%
    echo log-error=%DATADIR:\=\\%\mariadb.err
    echo.
    echo [client]
    echo plugin-dir=%BASEDIR:\=\\%\lib\plugin
    echo port=%PORT%
) > "%MYINI%"

REM === Start MariaDB server ===
echo Starting MariaDB...
start "" "%BASEDIR%\bin\mysqld.exe" --defaults-file="%MYINI%" --console

echo.

REM === Wait for server to start before setting root password ===
echo Waiting for MariaDB to start...
ping -n 8 127.0.0.1 >nul

REM Create SQL script to set the root password
echo ALTER USER 'root'@'localhost' IDENTIFIED BY 'root'; > "%DATADIR%\init-root-pass.sql"
echo FLUSH PRIVILEGES; >> "%DATADIR%\init-root-pass.sql"

REM Run the script (assumes --initialize-insecure was used)
"%BASEDIR%\bin\mysql.exe" -u root -P %PORT% < "%DATADIR%\init-root-pass.sql"

REM Cleanup
del "%DATADIR%\init-root-pass.sql"

echo MariaDB is now started on port %PORT%
