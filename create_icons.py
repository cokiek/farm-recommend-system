from PIL import Image, ImageDraw
import os

images_dir = r'd:\Graduation Project\wechat-miniprogram\images'
size = 81

# 颜色定义
gray = '#888888'
green = '#1a936f'

def create_icon(filename, color):
    img = Image.new('RGBA', (size, size), (255, 255, 255, 0))
    draw = ImageDraw.Draw(img)
    
    # 根据文件名绘制不同图标
    if 'home' in filename:
        # 房子图标
        margin = 20
        points = [
            (size//2, margin),
            (margin, size-margin+5),
            (size-margin, size-margin+5)
        ]
        draw.polygon(points, outline=color, width=3)
        draw.rectangle([margin+10, size-margin, size-margin-10, size-margin+10], outline=color, width=3)
    elif 'chart' in filename:
        # 图表图标 - 简单的柱状图
        bar_width = 12
        gap = 8
        left = 15
        heights = [25, 45, 35, 55]
        y_base = size - 15
        for i, h in enumerate(heights):
            x = left + i * (bar_width + gap)
            draw.rectangle([x, y_base-h, x+bar_width, y_base], fill=color)
    elif 'favorite' in filename:
        # 心形图标
        draw.ellipse([20, 25, 35, 40], fill=color)
        draw.ellipse([45, 25, 60, 40], fill=color)
        draw.polygon([(20, 32), (40, 55), (60, 32)], fill=color)
    elif 'record' in filename:
        # 记录图标 - 列表
        line_height = 8
        gap = 10
        top = 20
        for i in range(3):
            y = top + i * gap
            draw.rectangle([20, y, 60, y+line_height], fill=color)
    
    img.save(os.path.join(images_dir, filename), 'PNG')

# 创建普通图标（灰色）
create_icon('home.png', gray)
create_icon('chart.png', gray)
create_icon('favorite.png', gray)
create_icon('record.png', gray)

# 创建激活图标（绿色）
create_icon('home-active.png', green)
create_icon('chart-active.png', green)
create_icon('favorite-active.png', green)
create_icon('record-active.png', green)

print('Icons created successfully!')
