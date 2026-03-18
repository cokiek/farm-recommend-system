@echo off
cd /d "d:\Graduation Project\.java\farm-recommend-system"
echo [{"landCode":"FL001","soilFertility":75,"soilPh":6.5,"rainfall":800,"sunshine":2000,"nitrogen":50,"phosphorus":30,"potassium":40,"avgTemperature":20}] | "C:\Users\86191\AppData\Local\Programs\Python\Python39\python.exe" src/main/resources/static/scripts/random_forest.py --stdin
