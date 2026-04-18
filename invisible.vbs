Set WshShell = CreateObject("WScript.Shell")
' El 0 al final significa "Ocultar ventana"
WshShell.Run "cmd.exe /c ejecutarLAUNCHER.bat", 0, True
Set WshShell = Nothing