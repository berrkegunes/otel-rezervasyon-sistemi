@echo off
setlocal

set "APPDIR=%~dp0"
set "APPDRIVE="

for %%D in (Z Y X W V U T S R Q P O N M L K J I H G F E) do (
    if not exist %%D:\nul (
        set "APPDRIVE=%%D:"
        goto :drive_found
    )
)

echo Kullanilabilir gecici surucu harfi bulunamadi.
pause
exit /b 1

:drive_found
subst %APPDRIVE% "%APPDIR%"
if %errorlevel% neq 0 (
    echo Gecici surucu olusturulamadi.
    pause
    exit /b 1
)

cd /d %APPDRIVE%\

where javac >nul 2>nul
if %errorlevel% neq 0 (
    echo JDK bulunamadi. Lutfen Java JDK kurulu ve PATH'e ekli olsun.
    subst %APPDRIVE% /d
    pause
    exit /b 1
)

echo Derleniyor...

if not exist bin mkdir bin

javac -encoding UTF-8 --release 11 -cp "lib\UCanAccess-5.0.1.bin\ucanaccess-5.0.1.jar;lib\UCanAccess-5.0.1.bin\lib\commons-lang3-3.8.1.jar;lib\UCanAccess-5.0.1.bin\lib\commons-logging-1.2.jar;lib\UCanAccess-5.0.1.bin\lib\hsqldb-2.5.0.jar;lib\UCanAccess-5.0.1.bin\lib\jackcess-3.0.1.jar" -d bin src\db\DatabaseConnection.java src\db\DatabaseSetup.java src\model\Oda.java src\model\Musteri.java src\model\Rezervasyon.java src\model\BufeKullanim.java src\dao\OdaDAO.java src\dao\MusteriDAO.java src\dao\RezervasyonDAO.java src\dao\BufeDAO.java src\gui\TakvimDialog.java src\gui\OdaListePanel.java src\gui\RezervasyonPanel.java src\gui\CikisPanel.java src\gui\MainFrame.java src\Main.java

if %errorlevel% neq 0 (
    echo DERLEME HATASI!
    subst %APPDRIVE% /d
    pause
    exit /b 1
)

echo Derleme basarili. Uygulama baslatiliyor...
java -cp "bin;lib\UCanAccess-5.0.1.bin\ucanaccess-5.0.1.jar;lib\UCanAccess-5.0.1.bin\lib\commons-lang3-3.8.1.jar;lib\UCanAccess-5.0.1.bin\lib\commons-logging-1.2.jar;lib\UCanAccess-5.0.1.bin\lib\hsqldb-2.5.0.jar;lib\UCanAccess-5.0.1.bin\lib\jackcess-3.0.1.jar" Main

subst %APPDRIVE% /d
pause
