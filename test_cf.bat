@echo off
chcp 65001 >nul
python "d:\Graduation Project\prepare_cf_test.py"
type "d:\Graduation Project\input_cf.json" | python "D:\Graduation Project\.java\farm-recommend-system\src\main\resources\static\scripts\collaborative_filtering.py" recommend 1
