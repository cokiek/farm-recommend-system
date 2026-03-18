import sys
sys.argv = ['test.py', 'recommend', '1']

# 模拟stdin数据
test_data = '[{"user_id":1,"crop_id":1,"behavior_type":"VIEW","weight":1.0},{"user_id":1,"crop_id":2,"behavior_type":"FAVORITE","weight":2.0},{"user_id":2,"crop_id":1,"behavior_type":"VIEW","weight":1.0},{"user_id":2,"crop_id":4,"behavior_type":"FAVORITE","weight":2.0}]'

import json
exec(open(r'd:\Graduation Project\.java\farm-recommend-system\src\main\resources\static\scripts\collaborative_filtering.py', encoding='utf-8').read())
