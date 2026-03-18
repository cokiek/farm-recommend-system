<template>
  <div class="login-container">
    <!-- 动态背景 -->
    <div class="bg-animation">
      <div class="wave wave1"></div>
      <div class="wave wave2"></div>
      <div class="wave wave3"></div>
    </div>

    <!-- 浮动装饰元素 -->
    <div class="floating-elements">
      <div class="float-item item-1">
        <i class="el-icon-grape"></i>
      </div>
      <div class="float-item item-2">
        <i class="el-icon-apple"></i>
      </div>
      <div class="float-item item-3">
        <i class="el-icon-cherry"></i>
      </div>
      <div class="float-item item-4">
        <i class="el-icon-watermelon"></i>
      </div>
      <div class="float-item item-5">
        <i class="el-icon-orange"></i>
      </div>
    </div>

    <div class="login-wrapper">
      <!-- 左侧介绍 -->
      <div class="login-intro">
        <div class="intro-content">
          <div class="logo-area">
            <img src="https://cdn-icons-png.flaticon.com/512/2917/2917995.png" alt="logo" class="main-logo" />
          </div>
          <h1>智慧农业推荐系统</h1>
          <p>基于K-means聚类算法的耕地特征分析与作物智能推荐平台</p>
          <div class="features">
            <div class="feature-item" v-for="(item, index) in features" :key="index" :style="{animationDelay: index * 0.1 + 's'}">
              <div class="feature-icon">
                <i :class="item.icon"></i>
              </div>
              <div class="feature-text">
                <h4>{{ item.title }}</h4>
                <p>{{ item.desc }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧登录表单 -->
      <div class="login-form-wrapper">
        <el-card shadow="hover" class="login-card">
          <div class="form-header">
            <div class="avatar-wrapper">
              <img src="https://cdn-icons-png.flaticon.com/512/2917/2917995.png" alt="avatar" class="avatar" />
            </div>
            <h2>欢迎回来</h2>
            <p>登录您的账号继续</p>
          </div>
          <el-form
            :model="loginForm"
            :rules="loginRules"
            ref="loginFormRef"
            class="login-form"
          >
            <el-form-item prop="username">
              <div class="input-wrapper">
                <i class="el-icon-user"></i>
                <el-input
                  v-model="loginForm.username"
                  placeholder="请输入用户名"
                  size="large"
                ></el-input>
              </div>
            </el-form-item>
            <el-form-item prop="password">
              <div class="input-wrapper">
                <i class="el-icon-lock"></i>
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  show-password
                  size="large"
                  @keyup.enter.native="handleLogin"
                ></el-input>
              </div>
            </el-form-item>
            <div class="extra-options">
              <el-checkbox v-model="rememberMe">记住我</el-checkbox>
              <el-link type="primary" :underline="false">忘记密码?</el-link>
            </div>
            <el-form-item>
              <el-button
                type="primary"
                @click="handleLogin"
                class="login-btn"
                :loading="loading"
              >
                <span v-if="!loading">
                  <i class="el-icon-right"></i> 登 录
                </span>
                <span v-else>登录中...</span>
              </el-button>
            </el-form-item>
            <div class="form-footer">
              <span>还没有账号?</span>
              <el-button type="text" @click="goToRegister" class="footer-link">立即注册</el-button>
              <el-divider direction="vertical"></el-divider>
              <el-button type="text" @click="goToAdminLogin" class="footer-link admin-link">管理员入口</el-button>
            </div>
          </el-form>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "UserLogin",
  data() {
    return {
      loading: false,
      rememberMe: false,
      loginForm: {
        username: "",
        password: ""
      },
      loginRules: {
        username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
        password: [{ required: true, message: "请输入密码", trigger: "blur" }]
      },
      features: [
        { icon: "el-icon-data-analysis", title: "数据可视化分析", desc: "多维度数据展示" },
        { icon: "el-icon-magic-stick", title: "智能作物推荐", desc: "AI算法精准推荐" },
        { icon: "el-icon-place", title: "耕地信息管理", desc: "全面的耕地档案" }
      ]
    };
  },
  methods: {
    handleLogin() {
      this.$refs.loginFormRef.validate(async valid => {
        if (valid) {
          this.loading = true;
          try {
            const res = await this.$axios({
              method: "post",
              url: "/user/login",
              data: this.loginForm
            });
            if (res.data.code === 200) {
              this.$message.success("登录成功");
              const { token, user, vipStatus, role } = res.data.data;
              localStorage.setItem("token", token);
              // 存储用户信息（包括VIP状态和角色）
              const userInfo = {
                ...user,
                vipStatus: vipStatus,
                role: role
              };
              localStorage.setItem("userInfo", JSON.stringify(userInfo));
              this.$router.push("/");
            } else {
              this.$message.error(res.data.msg);
            }
          } catch (error) {
            this.$message.error("登录失败：" + (error.response?.data?.msg || error.message));
          } finally {
            this.loading = false;
          }
        }
      });
    },
    goToRegister() {
      this.$router.push("/register");
    },
    goToAdminLogin() {
      this.$router.push("/admin-login");
    }
  }
};
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  background: #111318;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  overflow: hidden;
}

/* 动态波浪背景 */
.bg-animation {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 45vh;
  min-height: 260px;
  overflow: hidden;
  pointer-events: none;
  z-index: 0;
}

.wave {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 200%;
  height: 100%;
  background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 1440 320'%3E%3Cpath fill='%23e94560' fill-opacity='0.1' d='M0,192L48,197.3C96,203,192,213,288,229.3C384,245,480,267,576,250.7C672,235,768,181,864,181.3C960,181,1056,235,1152,234.7C1248,235,1344,181,1392,154.7L1440,128L1440,320L1392,320C1344,320,1248,320,1152,320C1056,320,960,320,864,320C768,320,672,320,576,320C480,320,384,320,288,320C192,320,96,320,48,320L0,320Z'%3E%3C/path%3E%3C/svg%3E") repeat-x;
  background-size: 50% 100%;
  animation: wave 22s linear infinite;
  will-change: transform;
  transform: translate3d(0, 0, 0);
}

.wave1 { bottom: 0; opacity: 0.55; animation-delay: 0s; }
.wave2 { bottom: 12px; opacity: 0.32; animation-delay: -6s; animation-duration: 18s; filter: hue-rotate(18deg); }
.wave3 { bottom: 24px; opacity: 0.22; animation-delay: -12s; animation-duration: 28s; filter: hue-rotate(-12deg); }

@keyframes wave {
  0% { transform: translateX(0); }
  100% { transform: translateX(-50%); }
}

/* 浮动装饰元素 */
.floating-elements {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  pointer-events: none;
  overflow: hidden;
  z-index: 0;
}

.float-item {
  position: absolute;
  font-size: 34px;
  color: rgba(233, 69, 96, 0.14);
  animation: float 7.5s ease-in-out infinite;
  will-change: transform;
}

.item-1 { top: 12%; left: 10%; animation-delay: -0.5s; }
.item-2 { top: 22%; right: 15%; animation-delay: -2.2s; animation-duration: 8.5s; }
.item-3 { bottom: 28%; left: 8%; animation-delay: -3.6s; animation-duration: 9.2s; }
.item-4 { top: 52%; right: 10%; animation-delay: -1.4s; animation-duration: 10.2s; }
.item-5 { bottom: 16%; right: 22%; animation-delay: -4.8s; animation-duration: 11s; }

@keyframes float {
  0%, 100% { transform: translate3d(0, 0, 0) rotate(0deg); }
  50% { transform: translate3d(0, -18px, 0) rotate(8deg); }
}

/* 登录包装器 */
.login-wrapper {
  display: flex;
  background: rgba(24, 26, 33, 0.98);
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.4), 0 0 1px rgba(255, 255, 255, 0.5);
  max-width: 1000px;
  width: 92%;
  position: relative;
  z-index: 10;
}

/* 左侧介绍 */
.login-intro {
  width: 420px;
  background: #151821;
  padding: 50px 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.login-intro::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: rgba(255,255,255,0.03);
}

@keyframes rotate {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.intro-content {
  color: #fff;
  position: relative;
  z-index: 1;
}

.logo-area {
  text-align: center;
  margin-bottom: 30px;
}

.main-logo {
  width: 80px;
  height: 80px;
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

.intro-content h1 {
  font-size: 26px;
  margin-bottom: 12px;
  text-align: center;
  font-weight: 600;
}

.intro-content > p {
  font-size: 13px;
  opacity: 0.9;
  line-height: 1.7;
  margin-bottom: 35px;
  text-align: center;
}

.features {
  margin-top: 20px;
}

.feature-item {
  display: flex;
  align-items: center;
  margin-bottom: 22px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  backdrop-filter: blur(10px);
  animation: slideIn 0.5s ease-out forwards;
  opacity: 0;
  transform: translateX(-20px);
}

@keyframes slideIn {
  to { opacity: 1; transform: translateX(0); }
}

.feature-icon {
  width: 44px;
  height: 44px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 14px;
}

.feature-icon i {
  font-size: 22px;
}

.feature-text h4 {
  font-size: 14px;
  margin-bottom: 3px;
  font-weight: 600;
}

.feature-text p {
  font-size: 11px;
  opacity: 0.8;
  margin: 0;
}

/* 右侧表单 */
.login-form-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 45px 50px;
}

.login-card {
  width: 100%;
  max-width: 380px;
  border: none;
  box-shadow: none;
  background: transparent;
}

.login-card >>> .el-card__body {
  padding: 0;
}

.form-header {
  text-align: center;
  margin-bottom: 35px;
}

.avatar-wrapper {
  margin-bottom: 18px;
}

.avatar {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.3);
  border: 3px solid #fff;
}

.form-header h2 {
  font-size: 26px;
  color: #f5f5f5;
  margin-bottom: 8px;
  font-weight: 600;
}

.form-header p {
  color: #b4b6c4;
  font-size: 14px;
}

.input-wrapper {
  position: relative;
  background: #1e2027;
  border-radius: 12px;
  padding: 0 15px;
  border: 1px solid #2b2d36;
  transition: background 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.input-wrapper:focus-within {
  background: #23252e;
  border-color: #46c47c;
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.4);
}

.input-wrapper i {
  font-size: 18px;
  color: #9094a3;
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  z-index: 1;
}

.input-wrapper >>> .el-input__inner {
  background: transparent;
  border: none;
  height: 52px;
  line-height: 52px;
  padding-left: 40px;
  color: #f5f5f5;
}

.input-wrapper >>> .el-input__inner:focus {
  box-shadow: none;
}

.extra-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.extra-options >>> .el-checkbox__label {
  color: #d0d3de;
  font-size: 13px;
}

.login-btn {
  width: 100%;
  height: 52px;
  font-size: 16px;
  border-radius: 12px;
  background: #46c47c;
  border: none;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(70, 196, 124, 0.45);
}

.login-btn i {
  margin-right: 8px;
}

.form-footer {
  text-align: center;
  color: #909399;
  font-size: 14px;
  margin-top: 10px;
}

.footer-link {
  font-size: 14px;
  padding: 0 4px;
}

.admin-link {
  color: #909399;
}

/* 响应式 */
@media (max-width: 900px) {
  .login-intro {
    display: none;
  }

  .login-wrapper {
    max-width: 420px;
  }

  .login-form-wrapper {
    padding: 40px 30px;
  }
}
</style>
