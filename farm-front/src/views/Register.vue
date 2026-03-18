<template>
  <div class="register-container">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <div class="register-wrapper">
      <!-- 左侧介绍 -->
      <div class="register-intro">
        <div class="intro-content">
          <h1>加入我们</h1>
          <p>注册账号，开启智慧农业之旅</p>
          <div class="benefits">
            <div class="benefit-item">
              <i class="el-icon-check"></i>
              <span>免费使用所有功能</span>
            </div>
            <div class="benefit-item">
              <i class="el-icon-check"></i>
              <span>智能作物推荐</span>
            </div>
            <div class="benefit-item">
              <i class="el-icon-check"></i>
              <span>数据可视化分析</span>
            </div>
            <div class="benefit-item">
              <i class="el-icon-check"></i>
              <span>耕地信息管理</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧注册表单 -->
      <div class="register-form-wrapper">
        <el-card shadow="hover" class="register-card">
          <div class="form-header">
            <img src="https://cdn-icons-png.flaticon.com/512/2917/2917995.png" alt="logo" class="logo" />
            <h2>创建账号</h2>
            <p>填写以下信息完成注册</p>
          </div>
          <el-form
            :model="registerForm"
            :rules="registerRules"
            ref="registerFormRef"
            class="register-form"
          >
            <el-form-item prop="username">
              <el-input
                v-model="registerForm.username"
                placeholder="用户名 (3-20个字符)"
                prefix-icon="el-icon-user"
                size="large"
              ></el-input>
            </el-form-item>
            <el-form-item prop="email">
              <el-input
                v-model="registerForm.email"
                placeholder="邮箱地址"
                prefix-icon="el-icon-message"
                size="large"
              >
              </el-input>
            </el-form-item>
            <el-form-item prop="verifyCode">
              <el-input
                v-model="registerForm.verifyCode"
                placeholder="邮箱验证码"
                prefix-icon="el-icon-lock"
                size="large"
                class="verify-code-input"
              >
                <template #append>
                  <el-button
                    @click="sendVerifyCode"
                    :disabled="countdown > 0"
                    class="verify-code-btn"
                  >
                    {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
                  </el-button>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="密码 (6-20个字符)"
                prefix-icon="el-icon-lock"
                show-password
                size="large"
              ></el-input>
            </el-form-item>
            <el-form-item prop="nickname">
              <el-input
                v-model="registerForm.nickname"
                placeholder="昵称 (选填)"
                prefix-icon="el-icon-s-custom"
                size="large"
              ></el-input>
            </el-form-item>
            <el-form-item prop="phone">
              <el-input
                v-model="registerForm.phone"
                placeholder="手机号 (选填)"
                prefix-icon="el-icon-phone"
                size="large"
              ></el-input>
            </el-form-item>
            <el-form-item>
              <el-button
                type="primary"
                @click="handleRegister"
                class="register-btn"
                :loading="loading"
              >
                {{ loading ? '注册中...' : '立即注册' }}
              </el-button>
            </el-form-item>
            <div class="form-footer">
              <span>已有账号？</span>
              <el-button type="text" @click="goToLogin">立即登录</el-button>
            </div>
          </el-form>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "UserRegister",
  data() {
    return {
      loading: false,
      countdown: 0,
      registerForm: {
        username: "",
        password: "",
        nickname: "",
        phone: "",
        email: "",
        verifyCode: ""
      },
      registerRules: {
        username: [
          { required: true, message: "请输入用户名", trigger: "blur" },
          { min: 3, max: 20, message: "用户名长度为3-20个字符", trigger: "blur" }
        ],
        email: [
          { required: true, message: "请输入邮箱地址", trigger: "blur" },
          { type: "email", message: "请输入正确的邮箱格式", trigger: "blur" }
        ],
        verifyCode: [
          { required: true, message: "请输入邮箱验证码", trigger: "blur" },
          { len: 6, message: "验证码为6位数字", trigger: "blur" }
        ],
        password: [
          { required: true, message: "请输入密码", trigger: "blur" },
          { min: 6, max: 20, message: "密码长度为6-20个字符", trigger: "blur" }
        ]
      }
    };
  },
  methods: {
    async sendVerifyCode() {
      const email = this.registerForm.email;
      if (!email) {
        this.$message.error("请先输入邮箱地址");
        return;
      }
      const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
      if (!emailRegex.test(email)) {
        this.$message.error("请输入正确的邮箱格式");
        return;
      }

      try {
        const res = await this.$axios({
          method: "post",
          url: "/user/sendVerifyCode",
          data: { email }
        });
        if (res.data.code === 200) {
          this.$message.success("验证码已发送到您的邮箱");
          this.countdown = 60;
          const timer = setInterval(() => {
            this.countdown--;
            if (this.countdown <= 0) {
              clearInterval(timer);
            }
          }, 1000);
        } else {
          this.$message.error(res.data.msg || "发送失败");
        }
      } catch (error) {
        this.$message.error("发送失败：" + (error.response?.data?.msg || error.message));
      }
    },
    handleRegister() {
      this.$refs.registerFormRef.validate(async valid => {
        if (valid) {
          this.loading = true;
          try {
            const res = await this.$axios({
              method: "post",
              url: "/user/register",
              data: this.registerForm
            });
            if (res.data.code === 200) {
              this.$message.success("注册成功，请登录");
              this.$router.push("/login");
            } else {
              this.$message.error(res.data.msg);
            }
          } catch (error) {
            this.$message.error("注册失败：" + (error.response?.data?.msg || error.message));
          } finally {
            this.loading = false;
          }
        }
      });
    },
    goToLogin() {
      this.$router.push("/login");
    }
  }
};
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  overflow: hidden;
}

/* 背景装饰圆 */
.bg-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  pointer-events: none;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.circle-1 {
  width: 400px;
  height: 400px;
  top: -100px;
  right: -100px;
}

.circle-2 {
  width: 300px;
  height: 300px;
  bottom: -50px;
  left: -50px;
}

.circle-3 {
  width: 200px;
  height: 200px;
  top: 40%;
  right: 30%;
}

/* 注册包装器 */
.register-wrapper {
  display: flex;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.25);
  max-width: 900px;
  width: 90%;
}

/* 左侧介绍 */
.register-intro {
  width: 380px;
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  padding: 60px 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.intro-content {
  color: #fff;
}

.intro-content h1 {
  font-size: 32px;
  margin-bottom: 15px;
}

.intro-content > p {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 40px;
}

.benefits {
  margin-top: 30px;
}

.benefit-item {
  display: flex;
  align-items: center;
  margin-bottom: 18px;
  font-size: 14px;
}

.benefit-item i {
  font-size: 18px;
  margin-right: 12px;
  background: rgba(255, 255, 255, 0.25);
  padding: 6px;
  border-radius: 50%;
}

/* 右侧表单 */
.register-form-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.register-card {
  width: 100%;
  max-width: 400px;
  border: none;
  box-shadow: none;
}

.register-card >>> .el-card__body {
  padding: 20px 30px;
}

.form-header {
  text-align: center;
  margin-bottom: 25px;
}

.form-header .logo {
  width: 50px;
  height: 50px;
  margin-bottom: 12px;
}

.form-header h2 {
  font-size: 22px;
  color: #303133;
  margin-bottom: 6px;
}

.form-header p {
  color: #909399;
  font-size: 13px;
}

.register-form >>> .el-input__inner {
  height: 44px;
  line-height: 44px;
  border-radius: 8px;
}

.register-form >>> .el-form-item {
  margin-bottom: 18px;
}

.verify-code-input >>> .el-input__inner {
  border-radius: 8px 0 0 8px;
}

.verify-code-btn {
  background: #11998e !important;
  color: #fff !important;
  border: none !important;
  border-radius: 0 8px 8px 0;
}

.verify-code-btn:hover {
  background: #0e8a7d !important;
}

.verify-code-btn:disabled {
  background: #ccc !important;
  cursor: not-allowed;
}

.register-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  border-radius: 8px;
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  border: none;
  margin-top: 5px;
}

.register-btn:hover {
  opacity: 0.9;
}

.form-footer {
  text-align: center;
  color: #909399;
  font-size: 14px;
}

/* 响应式 */
@media (max-width: 768px) {
  .register-intro {
    display: none;
  }

  .register-wrapper {
    max-width: 400px;
  }
}
</style>
