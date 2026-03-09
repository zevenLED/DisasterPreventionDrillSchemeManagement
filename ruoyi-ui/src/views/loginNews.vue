<template>
  <div class="login">
    <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form">
      <h3 class="title">{{title}}</h3>
      <el-form-item prop="username">
        <el-input
            v-model="loginForm.username"
            type="text"
            auto-complete="off"
            placeholder="账号"
        >
          <svg-icon slot="prefix" icon-class="user" class="el-input__icon input-icon" />
        </el-input>
      </el-form-item>
      <el-form-item prop="password">
        <el-input
            v-model="loginForm.password"
            type="password"
            auto-complete="off"
            placeholder="密码"
            @keyup.enter.native="handleLogin"
        >
          <svg-icon slot="prefix" icon-class="password" class="el-input__icon input-icon" />
        </el-input>
      </el-form-item>
      <el-form-item prop="code" v-if="captchaEnabled" class="captcha-item">
        <el-input
            v-model="loginForm.code"
            auto-complete="off"
            placeholder="验证码"
            @keyup.enter.native="handleLogin"
        >
          <svg-icon slot="prefix" icon-class="validCode" class="el-input__icon input-icon" />
        </el-input>
        <div class="login-code">
          <img :src="codeUrl" @click="getCode" class="login-code-img"/>
        </div>
      </el-form-item>
      <el-checkbox v-model="loginForm.rememberMe" style="margin:0px 0px 25px 0px;">记住密码</el-checkbox>
<!--      <el-form-item style="width:100%;">-->
<!--        <el-button-->
<!--            :loading="loading"-->
<!--            size="medium"-->
<!--            type="primary"-->
<!--            style="width:100%;"-->
<!--            @click.native.prevent="handleLogin"-->
<!--        >-->
<!--          <span v-if="!loading">登 录</span>-->
<!--          <span v-else>登 录 中...</span>-->
<!--        </el-button>-->
<!--        <div style="float: right;" v-if="register">-->
<!--          <router-link class="link-type" :to="'/register'">立即注册</router-link>-->
<!--        </div>-->
<!--      </el-form-item>-->
      <el-form-item style="width:100%; margin-bottom: 20px;">
        <el-button
            :loading="loading"
            size="medium"
            type="primary"
            style="width:100%;"
            @click.native.prevent="handleLogin"
        >
          <span v-if="!loading">登 录</span>
          <span v-else>登 录 中...</span>
        </el-button>
      </el-form-item>
      <!--  底部  -->
      <div class="register-container" v-if="register">
        <span class="register-tip">还没有账号?</span>
        <router-link class="register-link" :to="'/register'">立即注册</router-link>
      </div>
    </el-form>
  </div>
</template>

<script>
import { getCodeImg } from "@/api/login"
import Cookies from "js-cookie"
import { encrypt, decrypt } from '@/utils/jsencrypt'

export default {
  name: "Login",
  data() {
    return {
      title: "欢迎登录红色文旅资源平台",
      codeUrl: "",
      loginForm: {
        username: "",
        password: "",
        rememberMe: false,
        code: "",
        uuid: ""
      },
      loginRules: {
        username: [
          { required: true, trigger: "blur", message: "请输入您的账号" }
        ],
        password: [
          { required: true, trigger: "blur", message: "请输入您的密码" }
        ],
        code: [{ required: true, trigger: "change", message: "请输入验证码" }]
      },
      loading: false,
      // 验证码开关
      captchaEnabled: true,
      // 注册开关
      register: true,
      redirect: undefined
    }
  },
  watch: {
    $route: {
      handler: function(route) {
        this.redirect = route.query && route.query.redirect
      },
      immediate: true
    }
  },
  created() {
    this.getCode()
    this.getCookie()
  },
  methods: {
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled === undefined ? true : res.captchaEnabled
        if (this.captchaEnabled) {
          this.codeUrl = "data:image/gif;base64," + res.img
          this.loginForm.uuid = res.uuid
        }
      })
    },
    getCookie() {
      const username = Cookies.get("username")
      const password = Cookies.get("password")
      const rememberMe = Cookies.get('rememberMe')
      this.loginForm = {
        username: username === undefined ? this.loginForm.username : username,
        password: password === undefined ? this.loginForm.password : decrypt(password),
        rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
      }
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true
          if (this.loginForm.rememberMe) {
            Cookies.set("username", this.loginForm.username, { expires: 30 })
            Cookies.set("password", encrypt(this.loginForm.password), { expires: 30 })
            Cookies.set('rememberMe', this.loginForm.rememberMe, { expires: 30 })
          } else {
            Cookies.remove("username")
            Cookies.remove("password")
            Cookies.remove('rememberMe')
          }
          this.$store.dispatch("Login", this.loginForm).then(() => {
            // 替换 this.redirect || "/" 为固定路径
            this.$router.push("/dashboard").catch(()=>{})
          }).catch(() => {
            this.loading = false
            if (this.captchaEnabled) {
              this.getCode()
            }
          })
        }
      })
    }
  }
}
</script>

<style scoped lang="scss">
/* ==================================
 * 红色文旅主题 - 登录页面样式
 * ================================== */
$primary: #d32f2f;          // 主色 - 品牌红
$accent: #b71c1c;           // 辅色 - 深红
$light: #f5f0f0;           // 浅红背景
$card: rgba(255, 255, 255, 0.98); // 卡片背景
$radius: 16px;

.login {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f0f0 0%, #f0ebeb 100%);
  position: relative;
  overflow: hidden;

  /* 几何装饰 - 红色主题动效 */
  &::before,
  &::after {
    content: "";
    position: absolute;
    width: 600px;
    height: 600px;
    background: linear-gradient(135deg, rgba(211, 47, 47, 0.08) 0%, rgba(183, 28, 28, 0.12) 100%);
    border-radius: 50%;
    filter: blur(100px);
    animation: floatGentle 20s infinite ease-in-out;
  }
  &::before {
    top: -15%;
    left: -15%;
  }
  &::after {
    bottom: -15%;
    right: -15%;
    animation-delay: -10s;
    background: linear-gradient(135deg, rgba(211, 47, 47, 0.05) 0%, rgba(183, 28, 28, 0.08) 100%);
  }
}

@keyframes floatGentle {
  0%, 100% { transform: translate(0, 0) scale(1) rotate(0deg); }
  50% { transform: translate(20px, -30px) scale(1.1) rotate(2deg); }
}

/* 登录卡片 - 红色主题设计 */
.login-form {
  width: 460px;
  max-width: 90vw;
  padding: 60px 50px;
  background: $card;
  backdrop-filter: blur(20px);
  border: 1px solid rgba(211, 47, 47, 0.1);
  border-radius: $radius;
  box-shadow:
    0 25px 50px rgba(211, 47, 47, 0.1),
    0 0 0 1px rgba(255, 255, 255, 0.8);
  z-index: 2;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 标题 */
.title {
  font-size: 32px;
  font-weight: 600;
  color: $primary;
  margin: 0 0 40px;
  letter-spacing: 1px;
  text-align: center;
  position: relative;

  &::after {
    content: "";
    position: absolute;
    bottom: -12px;
    left: 50%;
    transform: translateX(-50%);
    width: 60px;
    height: 3px;
    background: linear-gradient(90deg, $primary 0%, $accent 100%);
    border-radius: 2px;
  }
}

/* 输入框组 - 统一尺寸和样式 */
.el-form-item {
  .el-form-item__content {
    width: 100%;
    
    .el-input {
      width: 100% !important;
      height: 52px;
      background: transparent;
      border-radius: $radius;
      border: 0;
      transition: all 0.3s ease;
      position: relative;
      box-sizing: border-box !important;

      &:hover .el-input__inner {
        border-color: rgba(211, 47, 47, 0.2);
        background: rgba(248, 250, 252, 1);
      }

      .el-input__inner {
        width: 100% !important;
        height: 52px !important;
        line-height: 52px;
        border: 1px solid rgba(211, 47, 47, 0.1) !important;
        background: rgba(248, 250, 252, 0.8) !important;
        color: #334155;
        font-size: 16px;
        padding-left: 50px !important;
        padding-right: 15px;
        border-radius: $radius;
        box-sizing: border-box !important;

        &:-webkit-autofill {
          -webkit-text-fill-color: #334155;
          transition: background-color 5000s ease-in-out 0s;
          -webkit-box-shadow: 0 0 0 1000px rgba(248, 250, 252, 0.8) inset;
        }

        &::placeholder {
          color: #94a3b8;
        }

        &:focus {
          outline: none !important;
          border-color: $primary !important;
          background: rgba(248, 250, 252, 1) !important;
          box-shadow: 0 0 0 3px rgba(211, 47, 47, 0.1) !important;
        }
      }

      &.is-focus .el-input__inner {
        border-color: $primary !important;
        box-shadow: 0 0 0 3px rgba(211, 47, 47, 0.1) !important;
      }
    }
  }
}

/* 图标 */
.input-icon {
  position: absolute !important;
  left: 16px !important;
  top: 50% !important;
  transform: translateY(-50%) !important;
  color: $primary;
  font-size: 18px;
  opacity: 0.7;
  z-index: 2;
  pointer-events: none;
  width: 18px;
  height: 18px;
}

/* Element UI 输入框前缀图标覆盖 */
.el-input__prefix {
    left: 16px !important;
    top: 50% !important;
    transform: translateY(-50%) !important;
    height: 100% !important;
    width: 48px !important; /* 预留更宽的前缀图标占位，避免首字贴近图标 */
    display: flex !important;
    align-items: center !important;
    justify-content: center !important;
    pointer-events: none !important;
}

.el-input__inner {
    padding-left: 64px !important; /* 增加与图标的安全间距，确保首字符不重叠 */
}

/* 验证码 - 统一高度和样式 */
.captcha-item .el-form-item__content {
  display: flex;
  align-items: center;
  gap: 12px;
  box-sizing: border-box;
  
  .el-input {
    width: calc(100% - 142px) !important; /* 减去验证码图片宽度和间距 */
    margin-bottom: 0;
    box-sizing: border-box !important;
  }
  
  .login-code {
    height: 52px;
    width: 130px;
    border-radius: $radius;
    overflow: hidden;
    border: 1px solid rgba(211, 47, 47, 0.1);
    background: rgba(248, 250, 252, 0.8);
    transition: all 0.3s ease;
    box-sizing: border-box;

    &:hover {
      border-color: rgba(211, 47, 47, 0.2);
      background: rgba(248, 250, 252, 1);
    }

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      cursor: pointer;
      transition: transform 0.3s;

      &:hover {
        transform: scale(1.05);
      }
    }
  }
}

/* 记住密码 */
.el-checkbox {
  color: #64748b;
  margin: 0 0 28px !important;
  font-size: 14px;

  &__input.is-checked + &__label {
    color: $primary !important;
  }

  &__inner {
    border-color: rgba(211, 47, 47, 0.3);

    &:hover {
      border-color: $primary;
    }
  }

  &__input.is-checked &__inner {
    background-color: $primary;
    border-color: $primary;
  }
}

/* 登录按钮 */
.el-button--primary {
  width: 100%;
  height: 52px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 1px;
  border: 0;
  border-radius: $radius;
  background: linear-gradient(135deg, $primary 0%, $accent 100%);
  box-shadow: 0 8px 25px rgba(211, 47, 47, 0.3);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 12px 35px rgba(211, 47, 47, 0.4);
    background: linear-gradient(135deg, $accent 0%, $primary 100%);
  }

  &:active {
    transform: translateY(0);
  }

  &.is-loading {
    background: linear-gradient(135deg, rgba(211, 47, 47, 0.8) 0%, rgba(183, 28, 28, 0.8) 100%);
  }
}

/* 响应式 */
@media (max-width: 576px) {
  .login-form {
    width: 90vw;
    padding: 40px 30px;
  }

  .title {
    font-size: 28px;
  }
}

/* 表单项对齐 */
.el-form-item__content {
  display: flex;
  align-items: center;
}

/* 注册链接样式 */
.register-container {
  text-align: center;
  margin-top: 0;
  padding-top: 5px;
  padding-bottom: 0;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  flex-wrap: wrap;
}

.register-tip {
  color: #64748b;
  font-size: 14px;
  margin-right: 6px;
  white-space: nowrap;
}

.register-link {
  color: $primary;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  transition: all 0.3s;
  white-space: nowrap;

  &:hover {
    color: $accent;
    text-decoration: underline;
  }
}

/* 确保底部链接不受表单项样式影响 */
.register-container {
  position: relative;
  z-index: 1;
}

/* 按钮区域间距 */
.el-form-item:last-of-type {
  margin-bottom: 20px !important;
}

/* 表单验证错误样式优化 */
.el-form-item.is-error .el-input__inner {
  border-color: #f56565 !important;
  box-shadow: 0 0 0 3px rgba(245, 101, 101, 0.1) !important;
}

/* 表单项间距优化 */
.el-form-item {
  margin-bottom: 24px;
}

/* 整体布局优化 */
.login {
  align-items: center;
  padding: 40px 20px;
}

/* 响应式设计 */
@media (max-width: 576px) {
  .login-form {
    width: 90vw;
    padding: 40px 30px;
  }

  .title {
    font-size: 28px;
  }
}

/* 表单项对齐 */
.el-form-item__content {
  display: flex;
  align-items: center;
}
</style>
