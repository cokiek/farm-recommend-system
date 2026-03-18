@echo off
chcp 65001 >nul
python "D:/Graduation Project/.java/farm-recommend-system/src/main/resources/static/scripts/random_forest.py" --stdin < "D:/Graduation Project/input.json"
