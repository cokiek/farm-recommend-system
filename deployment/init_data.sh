#!/bin/bash
# 初始化脚本 - 复制数据文件到部署目录
# 使用方法: ./init_data.sh

echo "========== 初始化数据文件 =========="

# 复制作物推荐数据
cp -r ../data/* ./data/
echo "数据文件已复制到 deployment/data 目录"

# 复制数据库初始化脚本（如果存在）
if [ -f "../.java/farm-recommend-system/src/main/resources/db/init.sql" ]; then
    cp ../.java/farm-recommend-system/src/main/resources/db/init.sql ./init/
    echo "数据库初始化脚本已复制到 deployment/init 目录"
else
    echo "警告: 未找到数据库初始化脚本 init.sql"
fi

echo "========== 初始化完成 =========="
