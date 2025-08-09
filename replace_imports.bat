@echo off
setlocal EnableDelayedExpansion

:: Ask for old import
set /p OLD_IMPORT=Enter old import string (e.g., com.old.package.databinding): 

:: Ask for new import
set /p NEW_IMPORT=Enter new import string (e.g., com.new.package.databinding): 

echo.
echo Searching and replacing in project files...
echo.

:: Loop over supported file types
for %%F in (kt java xml) do (
    for /r %%i in (*.%%F) do (
        set "file=%%i"
        powershell -Command ^
        "$path = '%%i';" ^
        "$text = Get-Content -Raw -Encoding UTF8 $path;" ^
        "$text = $text -replace '%OLD_IMPORT%', '%NEW_IMPORT%';" ^
        "[System.IO.File]::WriteAllText($path, $text, [System.Text.UTF8Encoding]::new($false))"
        echo Updated: %%i
    )
)

echo.
echo All matching imports replaced successfully!
pause
