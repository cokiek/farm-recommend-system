# 部署配置说明
# 
# 本配置包含：
# 1. 后端 Dockerfile - Spring Boot 应用
# 2. 前端 Dockerfile - Vue.js 构建后的静态文件
# 3. docker-compose.yml - 容器编排（包含MySQL）
# 4. .env - 环境变量配置
# 5. nginx.conf - 前端反向代理配置

# ==================== 使用说明 ====================
# 
# 1. 确保服务器已安装 Docker 和 Docker Compose
# 2. 将整个 deployment 文件夹复制到服务器
# 3. 修改 .env 文件中的配置（数据库密码、API密钥等）
# 4. 在服务器上执行：
#    docker-compose up -d --build
# 
# 5. 后续更新部署：
#    - 修改本地代码后
#    - 重新构建：docker-compose build
#    - 重启服务：docker-compose down && docker-compose up -d
#    或者使用提供的 deploy.sh 脚本
#
# 6. 访问地址：http://你的服务器IP:80
#    后端API：http://你的服务器IP:8080

# ==================== 端口说明 ====================
# 80   - 前端 Nginx (用户访问)
# 8080 - 后端 Spring Boot API
# 3306 - MySQL数据库
