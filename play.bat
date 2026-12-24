@echo off
setlocal
set "JAVA_EXE=java"
if defined JAVA_HOME set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe" set "JAVA_EXE=%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe"
pushd "%~dp0assets"
"%JAVA_EXE%" -cp "..\preview\game.jar;..\preview\lib\*" ru.gameschool.address.DesktopLauncher %*
set "GAME_EXIT=%ERRORLEVEL%"
popd
if not "%GAME_EXIT%"=="0" if "%~1"=="" pause
exit /b %GAME_EXIT%
