# 测试数据
test_data = '[{"user_id":1,"crop_id":1,"behavior_type":"VIEW","weight":1.0},{"user_id":1,"crop_id":2,"behavior_type":"FAVORITE","weight":2.0},{"user_id":2,"crop_id":1,"behavior_type":"VIEW","weight":1.0},{"user_id":2,"crop_id":4,"behavior_type":"FAVORITE","weight":2.0}]'

# 写入临时文件供脚本读取
with open('d:/Graduation Project/input_cf.json', 'w', encoding='utf-8') as f:
    f.write(test_data)
