<template>
  <div class="admin-login-container">
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <div class="login-wrapper">
      <div class="login-intro">
        <div class="intro-content">
          <h1>管理员控制台</h1>
          <p>智慧农业推荐系统 - 后台管理</p>
          <div class="features">
            <div class="feature-item">
              <i class="el-icon-s-custom"></i>
              <span>用户行为监控</span>
            </div>
            <div class="feature-item">
              <i class="el-icon-s-data"></i>
              <span>系统数据管理</span>
            </div>
            <div class="feature-item">
              <i class="el-icon-s-operation"></i>
              <span>运营数据分析</span>
            </div>
          </div>
        </div>
      </div>

      <div class="login-form-wrapper">
        <el-card shadow="hover" class="login-card">
          <div class="form-header">
            <div class="admin-icon">
              <i class="el-icon-setting"></i>
            </div>
            <h2>管理员登录</h2>
            <p>请使用管理员账号登录</p>
          </div>
          <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" class="login-form">
            <el-form-item prop="username">
              <el-input v-model="loginForm.username" placeholder="管理员账号" prefix-icon="el-icon-user" size="large"></el-input>
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="管理员密码" prefix-icon="el-icon-lock"
                show-password size="large" @keyup.enter.native="handleLogin"></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleLogin" class="login-btn" :loading="loading">
                {{ loading ? '登录中...' : '登 录' }}
              </el-button>
            </el-form-item>
            <div class="form-footer">
              <el-button type="text" @click="goUserLogin">返回用户登录</el-button>
            </div>
          </el-form>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "AdminLogin",
  data() {
    return {
      loading: false,
      loginForm: { username: "", password: "" },
      loginRules: {
        username: [{ required: true, message: "请输入管理员账号", trigger: "blur" }],
        password: [{ required: true, message: "请输入密码", trigger: "blur" }]
      }
    };
  },
  methods: {
    handleLogin() {
      this.$refs.loginFormRef.validate(async valid => {
        if (!valid) return;
        this.loading = true;
        try {
          const res = await this.$axios.post("/user/login", this.loginForm);
          if (res.data.code === 200) {
            const { token, user, vipStatus, role } = res.data.data;
            if (user.role !== "ADMIN") {
              this.$message.error("该账号不是管理员，请使用管理员账号登录");
              return;
            }
            localStorage.setItem("token", token);
            // 存储用户信息（包括VIP状态和角色）
            const userInfo = {
              ...user,
              vipStatus: vipStatus,
              role: role
            };
            localStorage.setItem("userInfo", JSON.stringify(userInfo));
            this.$message.success("管理员登录成功");
            this.$router.push("/admin");
          } else {
            this.$message.error(res.data.msg || "登录失败");
          }
        } catch (error) {
          this.$message.error("登录失败：" + (error.response?.data?.msg || error.message));
        } finally {
          this.loading = false;
        }
      });
    },
    goUserLogin() {
      this.$router.push("/login");
    }
  }
};
</script>

<style scoped>
.admin-login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a2332 0%, #2c3e50 50%, #1a2332 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  overflow: hidden;
}

.bg-decoration { position: absolute; top: 0; left: 0; width: 100%; height: 100%; overflow: hidden; pointer-events: none; }
.circle { position: absolute; border-radius: 50%; background: rgba(64, 158, 255, 0.08); }
.circle-1 { width: 400px; height: 400px; top: -100px; left: -100px; }
.circle-2 { width: 300px; height: 300px; bottom: -50px; right: -50px; }
.circle-3 { width: 200px; height: 200px; top: 50%; left: 30%; }

.login-wrapper {
  display: flex;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.4);
  max-width: 900px;
  width: 90%;
}

.login-intro {
  width: 400px;
  background: linear-gradient(135deg, #1a2332 0%, #304156 100%);
  padding: 60px 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.intro-content { color: #fff; }
.intro-content h1 { font-size: 28px; margin-bottom: 15px; }
.intro-content > p { font-size: 14px; opacity: 0.9; line-height: 1.8; margin-bottom: 40px; }
.features { margin-top: 30px; }
.feature-item { display: flex; align-items: center; margin-bottom: 20px; font-size: 14px; }
.feature-item i { font-size: 24px; margin-right: 15px; background: rgba(64, 158, 255, 0.3); padding: 10px; border-radius: 10px; }

.login-form-wrapper { flex: 1; display: flex; align-items: center; justify-content: center; padding: 40px; }
.login-card { width: 100%; max-width: 380px; border: none; box-shadow: none; }
.login-card >>> .el-card__body { padding: 20px 30px; }

.form-header { text-align: center; margin-bottom: 30px; }
.admin-icon {
  width: 60px; height: 60px; margin: 0 auto 15px;
  background: linear-gradient(135deg, #1a2332, #304156);
  border-radius: 50%; display: flex; align-items: center; justify-content: center;
}
.admin-icon i { font-size: 28px; color: #409EFF; }
.form-header h2 { font-size: 24px; color: #303133; margin-bottom: 8px; }
.form-header p { color: #909399; font-size: 14px; }

.login-form >>> .el-input__inner { height: 48px; line-height: 48px; border-radius: 8px; }
.login-btn {
  width: 100%; height: 48px; font-size: 16px; border-radius: 8px;
  background: linear-gradient(135deg, #1a2332, #304156);
  border: none; margin-top: 10px;
}
.login-btn:hover { opacity: 0.9; }
.form-footer { text-align: center; color: #909399; font-size: 14px; }

@media (max-width: 768px) {
  .login-intro { display: none; }
  .login-wrapper { max-width: 400px; }
}
</style>
