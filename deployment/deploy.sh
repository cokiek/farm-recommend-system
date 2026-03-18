#!/bin/bash
# 部署脚本 - 用于更新部署
# 使用方法: ./deploy.sh

echo "========== 农业推荐系统部署脚本 =========="

# 颜色定义
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# 检查 .env 文件是否存在
if [ ! -f ".env" ]; then
    echo -e "${RED}错误: .env 文件不存在${NC}"
    echo "请先复制 env.txt 为 .env 并修改配置"
    exit 1
fi

# 构建并启动容器
echo -e "${YELLOW}正在构建并启动容器...${NC}"
docker-compose up -d --build

# 等待服务启动
echo -e "${YELLOW}等待服务启动...${NC}"
sleep 10

# 检查容器状态
echo -e "\n${YELLOW}容器状态:${NC}"
docker-compose ps

echo -e "\n${GREEN}========== 部署完成 ==========${NC}"
echo "前端地址: http://你的服务器IP:80"
echo "后端API: http://你的服务器IP:8080"
echo "MySQL端口: 3306"
echo -e "\n查看日志: docker-compose logs -f"
echo "停止服务: docker-compose down"
