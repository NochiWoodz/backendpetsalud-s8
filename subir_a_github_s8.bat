@echo off
cd /d "%~dp0"
echo === Subiendo PetSalud S8 a GitHub ===
if not exist .git git init
git branch -M main
git add .
git commit -m "Semana 8: OpenAPI, Swagger UI y HATEOAS"
git remote remove origin 2>nul
git remote add origin https://github.com/NochiWoodz/backendpetsalud-s8.git
git push -u origin main
echo.
echo Listo. Revisa https://github.com/NochiWoodz/backendpetsalud-s8
pause
