Ejecutar

```make build```

En Windows Configurar lo siguiente:

Habilitar la caracteristica Shell Launcher en Windows

![Turn Windows Features on or off](img/WindowsConfig.png)

En el Editor de Registro (regedit) cargar en HKEY_USER el HIVE del Usuario que correra el examen y proporcionarle un nombre temporal (EXAMEN).
Se debe de seleccionar el archivo NTUSER.dat que esta oculto.

![Windows regedit](img/WindowsRegedit.png)

Agregar un nuevo String Value en la ruta `Computer\HKEY_USERS\EXAMEN\Software\Microsoft\Windows NT\CurrentVersion\Winlogon`

Name: Shell

En Value colocar la ruta absoluta del archivo ejecutarLAUNCHER.bat, como el siguiente ejemplo.

Value: C:\0 Clases\Github\Examenes\ejecutarLAUNCHER.bat

![Turn Windows Features on or off](img/WindowsShellLauncher.png)

Editar la ruta absoluta del archivo ejecutarLAUNCHER.bat a su ruta absoluta.

```
@echo off
cd "C:\0 Clases\Github\Examenes"  ::<--- EDITAR ESTA RUTA
start javaw -jar MyJar.jar Cliente
exit
```

Asegurarse que el archivo MyJar.jar tenga permisos de lectura y ejecución para cualquier usuario.

```
icacls "C:\Examenes\MyJar.jar" /grant Everyone:(M)
```
