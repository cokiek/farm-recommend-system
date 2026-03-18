<template>
  <div class="admin-layout-container">
    <el-container style="min-height: 100vh;">
      <!-- 管理员侧边栏 -->
      <el-aside :width="isCollapse ? '64px' : '220px'" class="sidebar">
        <div class="logo-area">
          <div class="admin-badge">
            <i class="el-icon-setting"></i>
          </div>
          <span v-show="!isCollapse" class="logo-text">管理控制台</span>
        </div>

        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          background-color="#1a2332"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          :collapse="isCollapse"
          router
        >
          <el-menu-item index="/admin">
            <i class="el-icon-s-home"></i>
            <span slot="title">管理总览</span>
          </el-menu-item>

          <el-submenu index="user-sub">
            <template slot="title">
              <i class="el-icon-s-custom"></i>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/admin/users">
              <i class="el-icon-user"></i>
              <span slot="title">用户列表</span>
            </el-menu-item>
            <el-menu-item index="/admin/activity">
              <i class="el-icon-view"></i>
              <span slot="title">用户行为监控</span>
            </el-menu-item>
          </el-submenu>

          <el-submenu index="data-sub">
            <template slot="title">
              <i class="el-icon-s-data"></i>
              <span>数据管理</span>
            </template>
            <el-menu-item index="/admin/farmland">
              <i class="el-icon-place"></i>
              <span slot="title">耕地管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/crop">
              <i class="el-icon-cherry"></i>
              <span slot="title">作物管理</span>
            </el-menu-item>
          </el-submenu>

          <el-submenu index="record-sub">
            <template slot="title">
              <i class="el-icon-notebook-2"></i>
              <span>业务记录</span>
            </template>
            <el-menu-item index="/admin/planting">
              <i class="el-icon-document"></i>
              <span slot="title">种植记录</span>
            </el-menu-item>
            <el-menu-item index="/admin/feedback">
              <i class="el-icon-chat-dot-round"></i>
              <span slot="title">用户反馈</span>
            </el-menu-item>
          </el-submenu>

          <el-submenu index="analysis-sub">
            <template slot="title">
              <i class="el-icon-data-analysis"></i>
              <span>数据分析</span>
            </template>
            <el-menu-item index="/admin/statistics">
              <i class="el-icon-pie-chart"></i>
              <span slot="title">数据统计</span>
            </el-menu-item>
            <el-menu-item index="/admin/cluster">
              <i class="el-icon-connection"></i>
              <span slot="title">聚类可视化</span>
            </el-menu-item>
            <el-menu-item index="/admin/data-analysis">
              <i class="el-icon-s-management"></i>
              <span slot="title">数据分析后台</span>
            </el-menu-item>
          </el-submenu>

          <el-menu-item index="/admin/logs">
            <i class="el-icon-document"></i>
            <span slot="title">系统日志</span>
          </el-menu-item>
        </el-menu>

        <div class="collapse-btn" @click="isCollapse = !isCollapse">
          <i :class="isCollapse ? 'el-icon-s-unfold' : 'el-icon-s-fold'"></i>
        </div>
      </el-aside>

      <el-container>
        <!-- 顶部导航栏 -->
        <el-header class="header">
          <div class="header-left">
            <span class="page-title">{{ pageTitle }}</span>
          </div>
          <div class="header-right">
            <el-tag type="danger" size="small" effect="dark" style="margin-right: 12px;">
              <i class="el-icon-s-check"></i> 管理员
            </el-tag>
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" icon="el-icon-user-solid" style="background: #f56c6c;"></el-avatar>
                <span class="username">{{ username }}</span>
                <i class="el-icon-arrow-down"></i>
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="goUser" icon="el-icon-monitor">切换到用户端</el-dropdown-item>
                <el-dropdown-item command="logout" icon="el-icon-switch-button" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
        </el-header>

        <el-main class="main-content">
          <router-view />
        </el-main>

        <el-footer class="footer">
          智慧农业推荐系统 - 管理控制台 &copy; 2026
        </el-footer>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: "AdminLayout",
  data() {
    return {
      isCollapse: false,
      username: ""
    };
  },
  computed: {
    activeMenu() {
      return this.$route.path;
    },
    pageTitle() {
      const titles = {
        "/admin": "管理总览",
        "/admin/users": "用户列表",
        "/admin/activity": "用户行为监控",
        "/admin/farmland": "耕地数据管理",
        "/admin/crop": "作物信息管理",
        "/admin/planting": "种植记录管理",
        "/admin/feedback": "用户反馈管理",
        "/admin/statistics": "数据统计分析",
        "/admin/cluster": "聚类可视化分析",
        "/admin/data-analysis": "数据分析后台",
        "/admin/logs": "系统日志"
      };
      return titles[this.$route.path] || "管理控制台";
    }
  },
  created() {
    const userInfo = JSON.parse(localStorage.getItem("userInfo") || "{}");
    this.username = userInfo.nickname || userInfo.username || "管理员";
    if (userInfo.role !== "ADMIN") {
      this.$message.warning("无管理员权限");
      this.$router.push("/admin-login");
    }
  },
  methods: {
    handleCommand(command) {
      if (command === "logout") {
        this.$confirm("确定要退出登录吗？", "提示", { type: "warning" })
          .then(() => {
            localStorage.removeItem("token");
            localStorage.removeItem("userInfo");
            this.$router.push("/admin-login");
            this.$message.success("退出成功");
          })
          .catch(() => {});
      } else if (command === "goUser") {
        this.$router.push("/");
      }
    }
  }
};
</script>

<style scoped>
.admin-layout-container { min-height: 100vh; }

.sidebar {
  background: linear-gradient(180deg, #1a2332 0%, #0d1520 100%);
  transition: width 0.3s;
  position: relative;
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.3);
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 15px;
  background: rgba(0, 0, 0, 0.3);
}

.admin-badge {
  width: 32px; height: 32px;
  background: linear-gradient(135deg, #409EFF, #667eea);
  border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
}
.admin-badge i { color: #fff; font-size: 18px; }

.logo-text {
  color: #fff;
  font-size: 15px;
  font-weight: bold;
  margin-left: 10px;
  white-space: nowrap;
}

.sidebar-menu {
  border-right: none;
  height: calc(100vh - 110px);
  overflow-y: auto;
}
.sidebar-menu:not(.el-menu--collapse) { width: 220px; }

.collapse-btn {
  position: absolute;
  bottom: 0;
  width: 100%;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #bfcbd9;
  cursor: pointer;
  background: rgba(0, 0, 0, 0.3);
  transition: background 0.3s;
}
.collapse-btn:hover { background: rgba(64, 158, 255, 0.3); color: #409EFF; }

.header {
  background: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  z-index: 10;
}
.page-title { font-size: 18px; font-weight: 600; color: #303133; }
.header-right { display: flex; align-items: center; }
.user-info { display: flex; align-items: center; cursor: pointer; color: #606266; }
.username { margin: 0 8px; font-size: 14px; }
.main-content { background: #f0f2f5; padding: 20px; min-height: calc(100vh - 120px); }
.footer {
  background: #fff;
  text-align: center;
  color: #909399;
  font-size: 13px;
  line-height: 60px;
  border-top: 1px solid #e4e7ed;
}
</style>
