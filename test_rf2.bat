@echo off
chcp 65001 >nul
set PYTHON=C:\Users\86191\AppData\Local\Programs\Python\Python39\python.exe
set SCRIPT=d:\Graduation Project\.java\farm-recommend-system\src\main\resources\static\scripts\random_forest.py
echo [{"landCode":"FL001","soilFertility":75,"soilPh":6.5,"rainfall":800,"sunshine":2000,"nitrogen":50,"phosphorus":30,"potassium":40,"avgTemperature":20}] | %PYTHON% %SCRIPT% --stdin
