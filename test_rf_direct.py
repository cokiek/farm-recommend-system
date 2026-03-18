import sys
sys.argv = ['test.py', '--stdin']
import json

data = '[{"landCode":"FL001","soilFertility":75,"soilPh":6.5,"rainfall":800,"sunshine":2000,"nitrogen":50,"phosphorus":30,"potassium":40,"avgTemperature":20}]'

exec(open(r'd:\Graduation Project\.java\farm-recommend-system\src\main\resources\static\scripts\random_forest.py').read())
