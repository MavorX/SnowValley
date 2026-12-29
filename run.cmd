@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0"
set "JAVAC=javac"
set "JAVA=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    set "JAVA=%JAVA_HOME%\bin\java.exe"
)
"%JAVAC%" -version >nul 2>&1
if errorlevel 1 (
    echo 需要 JDK 8 或更高版本。也可直接使用单独提供的免安装试玩版。
    pause
    exit /b 1
)
if not exist "bin" mkdir "bin"
"%JAVAC%" -encoding UTF-8 -d bin src\snowvalley\*.java src\snowvalley\core\*.java src\snowvalley\console\*.java src\snowvalley\ui\*.java src\snowvalley\world\*.java test\snowvalley\core\*.java test\snowvalley\world\*.java test\snowvalley\ui\*.java
if errorlevel 1 goto failed
if /i "%~1"=="test" goto test
"%JAVA%" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "bin;resources" snowvalley.ChristmasAdventure %1
if errorlevel 1 goto failed
exit /b 0

:test
for %%C in (core.RegressionTest core.JournalTest world.WorldTest ui.ControlsTest ui.LayoutTest core.SleighTest ui.SleighControlsTest core.NightTest ui.NightControlsTest core.DeadLetterTest ui.PostControlsTest) do (
    "%JAVA%" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp "bin;resources" snowvalley.%%C
    if errorlevel 1 goto failed
)
exit /b 0

:failed
echo 运行失败，请检查上面的错误信息及 JDK 配置。
pause
exit /b 1
