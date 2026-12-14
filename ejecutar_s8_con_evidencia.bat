@echo off
setlocal
cd /d "%~dp0"
title PetSalud S8 - evidencia
if not exist evidencia mkdir evidencia
if not exist openapi mkdir openapi

echo ============================================================
echo  [1/4] Pruebas unitarias + cobertura (mvnw clean verify)
echo ============================================================
powershell -NoProfile -Command "& { .\mvnw.cmd clean verify 2>&1 | Tee-Object -FilePath evidencia\mvn_verify_s8.log }"
if exist target\site\jacoco\jacoco.csv copy /y target\site\jacoco\jacoco.csv evidencia\jacoco_s8.csv >nul

echo.
echo ============================================================
echo  [2/4] Iniciando la API con el perfil dev (H2, sin MySQL)
echo ============================================================
start "PetSalud API S8 (cerrar esta ventana al terminar)" cmd /k mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"

set /a intentos=0
:espera
curl.exe -s -o nul -w "%%{http_code}" http://localhost:8080/v3/api-docs > evidencia\_http.txt 2>nul
set /p codigo=<evidencia\_http.txt
if "%codigo%"=="200" goto listo
set /a intentos+=1
if %intentos% GEQ 60 goto fallo
echo   esperando a que la API este lista... (%intentos%/60)
timeout /t 3 /nobreak >nul
goto espera

:fallo
echo La API no respondio en 3 minutos. Revise la ventana "PetSalud API S8".
pause
exit /b 1

:listo
del evidencia\_http.txt >nul 2>&1
echo.
echo ============================================================
echo  [3/4] Exportando el contrato OpenAPI y respuestas HATEOAS
echo ============================================================
curl.exe -s http://localhost:8080/v3/api-docs -o openapi\api-docs.json
curl.exe -s http://localhost:8080/v3/api-docs.yaml -o openapi\api-docs.yaml
set "AUTH=admin@petsalud.cl:Admin123!"
set "HAL=Accept: application/hal+json"
curl.exe -s -u %AUTH% -H "%HAL%" http://localhost:8080/api/citas -o evidencia\hateoas_citas.json
curl.exe -s -u %AUTH% -H "%HAL%" http://localhost:8080/api/citas/1 -o evidencia\hateoas_cita_1.json
curl.exe -s -u %AUTH% -H "%HAL%" http://localhost:8080/api/citas/2 -o evidencia\hateoas_cita_2_completada.json
curl.exe -s -u %AUTH% -H "%HAL%" http://localhost:8080/api/mascotas/1 -o evidencia\hateoas_mascota_1.json
curl.exe -s -u %AUTH% -H "%HAL%" http://localhost:8080/api/expedientes -o evidencia\hateoas_expedientes.json
curl.exe -s -u %AUTH% -H "%HAL%" http://localhost:8080/api/expedientes/1 -o evidencia\hateoas_expediente_1.json
curl.exe -s -u %AUTH% -H "%HAL%" http://localhost:8080/api/productos/1 -o evidencia\hateoas_producto_1.json
curl.exe -s -u %AUTH% -H "%HAL%" http://localhost:8080/api/ventas -o evidencia\hateoas_ventas.json
curl.exe -s -u %AUTH% -H "%HAL%" http://localhost:8080/api/ventas/1 -o evidencia\hateoas_venta_1.json
curl.exe -s -i -X POST -u %AUTH% -H "%HAL%" "http://localhost:8080/api/citas?mascotaId=1&veterinarioId=2&fechaHora=2026-12-29T09:00:00&motivo=Prueba+script" -o evidencia\hateoas_post_cita_201.txt

echo Codigos HTTP de seguridad y errores > evidencia\codigos_http.txt
for /f %%c in ('curl.exe -s -o nul -w "%%{http_code}" http://localhost:8080/api/citas') do echo GET /api/citas sin credenciales: %%c >> evidencia\codigos_http.txt
for /f %%c in ('curl.exe -s -o nul -w "%%{http_code}" -u cliente@petsalud.cl:Cliente123! http://localhost:8080/api/expedientes') do echo GET /api/expedientes como CLIENTE: %%c >> evidencia\codigos_http.txt
for /f %%c in ('curl.exe -s -o nul -w "%%{http_code}" -u vet@petsalud.cl:Vet123! http://localhost:8080/api/expedientes') do echo GET /api/expedientes como VETERINARIO: %%c >> evidencia\codigos_http.txt
for /f %%c in ('curl.exe -s -o nul -w "%%{http_code}" -u %AUTH% http://localhost:8080/api/citas/999') do echo GET /api/citas/999 (inexistente): %%c >> evidencia\codigos_http.txt
for /f %%c in ('curl.exe -s -o nul -w "%%{http_code}" -X PUT -u %AUTH% "http://localhost:8080/api/citas/1/estado?estado=Inventado"') do echo PUT /api/citas/1/estado?estado=Inventado: %%c >> evidencia\codigos_http.txt
for /f %%c in ('curl.exe -s -o nul -w "%%{http_code}" http://localhost:8080/swagger-ui.html') do echo GET /swagger-ui.html (publico): %%c >> evidencia\codigos_http.txt
type evidencia\codigos_http.txt

echo.
echo ============================================================
echo  [4/4] Abriendo Swagger UI en el navegador
echo ============================================================
start "" http://localhost:8080/swagger-ui.html
echo.
echo LISTO. Archivos generados:
echo   openapi\api-docs.json  y  openapi\api-docs.yaml   (contrato OpenAPI)
echo   evidencia\mvn_verify_s8.log, jacoco_s8.csv, hateoas_*.json, codigos_http.txt
echo.
echo La API sigue corriendo en la otra ventana: use Swagger UI / Postman y,
echo al terminar, CIERRE la ventana "PetSalud API S8".
pause
