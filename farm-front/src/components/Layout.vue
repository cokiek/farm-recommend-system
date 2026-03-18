<template>
  <div class="layout-container">
    <el-container style="min-height: 100vh;">
      <!-- 侧边栏 -->
      <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
        <!-- Logo区域 -->
        <div class="logo-area">
          <img src="https://cdn-icons-png.flaticon.com/512/2917/2917995.png" alt="logo" class="logo-icon" />
          <span v-show="!isCollapse" class="logo-text">{{ logoTitle }}</span>
        </div>

        <!-- 导航菜单 -->
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          background-color="#ffffff"
          text-color="#606266"
          active-text-color="#67c23a"
          :collapse="isCollapse"
          router
        >
          <!-- AI助手 - 需要VIP权限 -->
          <el-menu-item index="/ai-assistant" v-if="canAccessVip">
            <i class="el-icon-service"></i>
            <span slot="title">AI助手</span>
          </el-menu-item>

          <!-- 普通农户菜单 -->
          <template v-if="isFarmer">
            <el-menu-item index="/">
              <i class="el-icon-s-home"></i>
              <span slot="title">作物推荐</span>
            </el-menu-item>
            <el-menu-item index="/recommend">
              <i class="el-icon-magic-stick"></i>
              <span slot="title">智能推荐</span>
            </el-menu-item>
            <el-menu-item index="/farmland">
              <i class="el-icon-place"></i>
              <span slot="title">耕地管理</span>
            </el-menu-item>
            <el-menu-item index="/crop">
              <i class="el-icon-cherry"></i>
              <span slot="title">作物管理</span>
            </el-menu-item>
            <el-menu-item index="/favorite">
              <i class="el-icon-star-off"></i>
              <span slot="title">我的收藏</span>
            </el-menu-item>
            <el-menu-item index="/feedback">
              <i class="el-icon-chat-dot-round"></i>
              <span slot="title">推荐反馈</span>
            </el-menu-item>
            <el-menu-item index="/planting">
              <i class="el-icon-notebook-2"></i>
              <span slot="title">种植记录</span>
            </el-menu-item>
          </template>

          <!-- 工厂农场菜单 - 包含高级数据分析 -->
          <template v-if="isFactory || isAdmin">
            <el-menu-item index="/">
              <i class="el-icon-s-home"></i>
              <span slot="title">作物推荐</span>
            </el-menu-item>
            <el-menu-item index="/recommend">
              <i class="el-icon-magic-stick"></i>
              <span slot="title">智能推荐</span>
            </el-menu-item>
            <el-submenu index="/data-analysis-group">
              <template slot="title">
                <i class="el-icon-data-analysis"></i>
                <span>数据分析</span>
              </template>
              <el-menu-item index="/dashboard">
                <i class="el-icon-pie-chart"></i>
                <span slot="title">数据仪表盘</span>
              </el-menu-item>
              <el-menu-item index="/cluster">
                <i class="el-icon-connection"></i>
                <span slot="title">聚类可视化</span>
              </el-menu-item>
              <el-menu-item index="/advanced-analysis" v-if="isFactory || isAdmin">
                <i class="el-icon-data-line"></i>
                <span slot="title">高级数据分析</span>
              </el-menu-item>
            </el-submenu>
            <el-menu-item index="/farmland">
              <i class="el-icon-place"></i>
              <span slot="title">耕地管理</span>
            </el-menu-item>
            <el-menu-item index="/crop">
              <i class="el-icon-cherry"></i>
              <span slot="title">作物管理</span>
            </el-menu-item>
            <el-menu-item index="/favorite">
              <i class="el-icon-star-off"></i>
              <span slot="title">我的收藏</span>
            </el-menu-item>
            <el-menu-item index="/feedback">
              <i class="el-icon-chat-dot-round"></i>
              <span slot="title">推荐反馈</span>
            </el-menu-item>
            <el-menu-item index="/planting">
              <i class="el-icon-notebook-2"></i>
              <span slot="title">种植记录</span>
            </el-menu-item>
            <!-- 特征工程 - 仅管理员和工厂可见 -->
            <el-menu-item index="/feature-engineering" v-if="isFactory || isAdmin">
              <i class="el-icon-s-grid"></i>
              <span slot="title">特征工程</span>
            </el-menu-item>
          </template>
        </el-menu>

        <!-- 折叠按钮 -->
        <div class="collapse-btn" @click="toggleCollapse">
          <i :class="isCollapse ? 'el-icon-s-unfold' : 'el-icon-s-fold'"></i>
        </div>
      </el-aside>

      <!-- 右侧主区域 -->
      <el-container>
        <!-- 顶部导航栏 -->
        <el-header class="header">
          <div class="header-left">
            <span class="page-title">{{ pageTitle }}</span>
          </div>
          <div class="header-right">
            <!-- VIP标识 -->
            <el-tag type="warning" size="small" style="margin-right: 12px;" v-if="isVip">
              <i class="el-icon-star-on"></i> VIP
            </el-tag>
            <!-- 用户角色标签 -->
            <el-tag :type="roleTagType" size="small" style="margin-right: 12px;">
              {{ roleName }}
            </el-tag>
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" icon="el-icon-user-solid"></el-avatar>
                <span class="username">{{ username }}</span>
                <i class="el-icon-arrow-down"></i>
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="admin" icon="el-icon-setting" v-if="isAdmin">管理控制台</el-dropdown-item>
                <el-dropdown-item command="logout" icon="el-icon-switch-button">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
        </el-header>

        <!-- 主内容区 -->
        <el-main class="main-content">
          <router-view />
        </el-main>

        <!-- 底部 -->
        <el-footer class="footer">
          耕地特征分析与作物智能推荐系统 &copy; 2026
        </el-footer>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: "MainLayout",
  data() {
    return {
      isCollapse: false,
      username: "",
      role: "FARMER",
      vipStatus: false
    };
  },
  computed: {
    activeMenu() {
      return this.$route.path;
    },
    isAdmin() {
      return this.role === "ADMIN";
    },
    isFactory() {
      return this.role === "FACTORY";
    },
    isFarmer() {
      return this.role === "FARMER";
    },
    isVip() {
      return this.role === "ADMIN" || this.vipStatus === true || this.vipStatus === 1;
    },
    canAccessVip() {
      return this.isVip;
    },
    roleName() {
      if (this.role === "ADMIN") return "管理员";
      if (this.role === "FACTORY") return "工厂农场";
      return "农户";
    },
    roleTagType() {
      if (this.role === "ADMIN") return "danger";
      if (this.role === "FACTORY") return "primary";
      return "success";
    },
    logoTitle() {
      if (this.role === "ADMIN") return "管理后台";
      if (this.role === "FACTORY") return "工厂农场系统";
      return "智慧农业系统";
    },
    pageTitle() {
      const titles = {
        "/": "作物智能推荐",
        "/ai-assistant": "AI智能助手",
        "/recommend": "智能推荐分析",
        "/dashboard": "数据仪表盘",
        "/cluster": "聚类可视化分析",
        "/advanced-analysis": "高级数据分析",
        "/farmland": "耕地数据管理",
        "/crop": "作物信息管理",
        "/favorite": "我的收藏",
        "/feedback": "推荐反馈",
        "/planting": "种植记录",
        "/feature-engineering": "特征工程"
      };
      return titles[this.$route.path] || "智慧农业系统";
    }
  },
  created() {
    const userInfo = JSON.parse(localStorage.getItem("userInfo") || "{}");
    this.username = userInfo.nickname || userInfo.username || "用户";
    this.role = userInfo.role || "FARMER";
    this.vipStatus = userInfo.vipStatus;
  },
  methods: {
    toggleCollapse() {
      this.isCollapse = !this.isCollapse;
    },
    handleCommand(command) {
      if (command === "logout") {
        this.$confirm("确定要退出登录吗？", "提示", { type: "warning" })
          .then(() => {
            localStorage.removeItem("token");
            localStorage.removeItem("userInfo");
            this.$router.push("/login");
            this.$message.success("退出成功");
          })
          .catch(() => {});
      } else if (command === "admin") {
        this.$router.push("/admin");
      }
    }
  }
};
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
}

/* 侧边栏样式 */
.sidebar {
  background: #ffffff;
  transition: width 0.3s;
  position: relative;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.08);
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 15px;
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
}

.logo-icon {
  width: 32px;
  height: 32px;
}

.logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  margin-left: 10px;
  white-space: nowrap;
}

.sidebar-menu {
  border-right: none;
  height: calc(100vh - 110px);
  overflow-y: auto;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 220px;
}

/* 菜单项悬浮样式 */
.sidebar-menu >>> .el-menu-item:hover,
.sidebar-menu >>> .el-submenu__title:hover {
  background-color: #f5f7fa !important;
}

.sidebar-menu >>> .el-menu-item.is-active {
  background-color: #f0f9eb !important;
  border-right: 3px solid #67c23a;
}

/* 子菜单样式 */
.sidebar-menu >>> .el-submenu__title {
  color: #606266;
}

.sidebar-menu >>> .el-menu-item {
  color: #606266;
}

.collapse-btn {
  position: absolute;
  bottom: 0;
  width: 100%;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  cursor: pointer;
  background: #f5f7fa;
  transition: background 0.3s;
}

.collapse-btn:hover {
  background: #e8f5e9;
  color: #67c23a;
}

/* 顶部导航栏 */
.header {
  background: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  z-index: 10;
}

.page-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #606266;
}

.username {
  margin: 0 8px;
  font-size: 14px;
}

/* 主内容区 */
.main-content {
  background: linear-gradient(180deg, #f0f9eb 0%, #e8f5e9 100%);
  padding: 20px;
  min-height: calc(100vh - 120px);
}

/* 底部 */
.footer {
  background: #fff;
  text-align: center;
  color: #909399;
  font-size: 13px;
  line-height: 60px;
  border-top: 1px solid #e4e7ed;
}
</style>
