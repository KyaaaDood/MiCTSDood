@echo off
setlocal
cd /d "%~dp0"
set "GV=9.1.0"
if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
if not defined JAVA_HOME (echo No encuentro Java. Instala Android Studio. & goto fin)
if not defined ANDROID_HOME set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
if not exist "%ANDROID_HOME%\platform-tools" (echo No encuentro el SDK en "%ANDROID_HOME%". Abre Android Studio una vez para instalarlo. & goto fin)

if not exist ".gradle-dist\gradle-%GV%\bin\gradle.bat" (
  echo Descargando Gradle %GV%, solo la primera vez...
  if not exist .gradle-dist mkdir .gradle-dist
  curl.exe -L -f -o .gradle-dist\gradle.zip https://services.gradle.org/distributions/gradle-%GV%-bin.zip || goto error
  tar -xf .gradle-dist\gradle.zip -C .gradle-dist || goto error
)

call ".gradle-dist\gradle-%GV%\bin\gradle.bat" assembleDebug || goto error
copy /y app\build\outputs\apk\debug\app-debug.apk MiCTSDood.apk >nul
echo.
echo APK listo: MiCTSDood.apk

set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
"%ADB%" get-state >nul 2>&1 || (echo Sin telefono conectado, no se instalo. & goto fin)
"%ADB%" install -r MiCTSDood.apk || goto error
"%ADB%" shell pm grant com.kyaaadood.mictsdood android.permission.WRITE_SECURE_SETTINGS || goto error
"%ADB%" shell am start -n com.kyaaadood.mictsdood/.MainActivity >nul
echo Instalada y con permiso.
goto fin
:error
echo.
echo Algo fallo. Copia el error y pegalo en el chat.
:fin
pause
