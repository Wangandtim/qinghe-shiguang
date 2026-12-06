<template>
  <div class="login">
    <div class="login-story"><span class="login-brand">QINGHE / 青禾食光</span><div><span class="login-eyebrow">EAT WELL. LIVE WELL.</span><h1>好好吃饭，<br>也是好好生活。</h1><p>用食物连接健康，<br>让每一个小习惯，成为日常的美好。</p></div><span class="login-story-footer">新鲜食材 · 均衡日常 · 校园生活</span></div>
    <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form">
      <span class="login-eyebrow">WELCOME BACK</span>
      <img class="login-brand-mark" src="@/assets/logo/qinghe.png" alt="青禾食光" />
      <h3 class="title">欢迎回到管理工作台</h3>
      <p class="login-subtitle">从这里，开启今天的健康饮食管理。</p>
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
      <el-form-item prop="code" v-if="captchaEnabled">
        <el-input
          v-model="loginForm.code"
          auto-complete="off"
          placeholder="验证码"
          style="width: 63%"
          @keyup.enter.native="handleLogin"
        >
          <svg-icon slot="prefix" icon-class="validCode" class="el-input__icon input-icon" />
        </el-input>
        <div class="login-code">
          <img :src="codeUrl" @click="getCode" class="login-code-img"/>
        </div>
      </el-form-item>
      <el-checkbox v-model="loginForm.rememberMe" style="margin:0px 0px 25px 0px;">记住密码</el-checkbox>
      <el-form-item style="width:100%;">
        <el-button
          :loading="loading"
          size="medium"
          type="primary"
          class="gradient-button"
          style="width:100%;"
          @click.native.prevent="handleLogin"
        >
          <span v-if="!loading">登录工作台 <i class="el-icon-right" /></span>
          <span v-else>登 录 中...</span>
        </el-button>
        <div style="float: right;" v-if="register">
          <router-link class="link-type" :to="'/register'">立即注册</router-link>
        </div>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import { getCodeImg } from "@/api/login";
import Cookies from "js-cookie";
import { encrypt, decrypt } from '@/utils/jsencrypt'

export default {
  name: "Login",
  data() {
    return {
      codeUrl: "",
      loginForm: {
        username: "admin",
        password: "admin123",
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
      register: false,
      redirect: undefined
    };
  },
  watch: {
    $route: {
      handler: function(route) {
        this.redirect = route.query && route.query.redirect;
      },
      immediate: true
    }
  },
  created() {
    this.getCode();
    this.getCookie();
  },
  methods: {
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled === undefined ? true : res.captchaEnabled;
        if (this.captchaEnabled) {
          this.codeUrl = "data:image/gif;base64," + res.img;
          this.loginForm.uuid = res.uuid;
        }
      });
    },
    getCookie() {
      const username = Cookies.get("username");
      const password = Cookies.get("password");
      const rememberMe = Cookies.get('rememberMe')
      this.loginForm = {
        username: username === undefined ? this.loginForm.username : username,
        password: password === undefined ? this.loginForm.password : decrypt(password),
        rememberMe: rememberMe === undefined ? false : Boolean(rememberMe)
      };
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          this.loading = true;
          if (this.loginForm.rememberMe) {
            Cookies.set("username", this.loginForm.username, { expires: 30 });
            Cookies.set("password", encrypt(this.loginForm.password), { expires: 30 });
            Cookies.set('rememberMe', this.loginForm.rememberMe, { expires: 30 });
          } else {
            Cookies.remove("username");
            Cookies.remove("password");
            Cookies.remove('rememberMe');
          }
          this.$store.dispatch("Login", this.loginForm).then(() => {
            this.$router.push({ path: this.redirect || "/" }).catch(()=>{});
          }).catch(() => {
            this.loading = false;
            if (this.captchaEnabled) {
              this.getCode();
            }
          });
        }
      });
    }
  }
};
</script>

<style lang="scss">
.login { min-height: 100vh; display: grid; grid-template-columns: 1.15fr 1fr; background: #fafbf5; color: #2d4a35; }
.login-story { min-height: 100vh; padding: 52px 64px; background: linear-gradient(180deg, rgba(21,48,29,.27), rgba(21,48,29,.78)), url('../assets/images/login-background.jpg') center/cover; color: #fffef6; display: flex; flex-direction: column; justify-content: space-between; }
.login-brand { font-size: 13px; letter-spacing: 2px; } .login-story .login-eyebrow { color: #dce9cb; } .login-story h1 { font-size: 49px; font-weight: 500; line-height: 1.5; letter-spacing: 2px; margin: 22px 0; } .login-story p { font-size: 14px; line-height: 2.2; color: #dce5d2; } .login-story-footer { font-size: 12px; letter-spacing: 3px; color: #cbd5be; }
.login-form { align-self: center; width: 390px; max-width: calc(100% - 60px); margin: 70px auto; } .login-eyebrow { font-size: 10px; color: #94a184; letter-spacing: 2px; } .login .title { font-size: 25px; font-weight: 600; margin: 20px 0 12px; color: #31563b; } .login-subtitle { font-size: 12px; color: #99a18e; margin: 0 0 36px; }
.login-form .el-input__inner { height: 48px; border-radius: 9px; background: #fffefb; border-color: #e1e7d8; padding-left: 35px; } .login-form .el-input__inner:focus { border-color: #66845a; } .login-form .input-icon { height: 48px; margin-left: 7px; color: #9aa78b; } .login-form .el-form-item { margin-bottom: 24px; } .login-form .el-checkbox__label { color: #89967b; font-size: 12px; }
.login-code { width: 32%; height: 48px; float: right; } .login-code-img { width: 100%; height: 48px; cursor: pointer; border-radius: 8px; border: 1px solid #e5e9df; } .gradient-button { height: 48px; border-radius: 9px; background: #2c684a !important; border: 0 !important; } .gradient-button:hover { background: #3e7a58 !important; } .gradient-button i { margin-left: 12px; }
@media (max-width: 850px) { .login { grid-template-columns: 1fr; } .login-story { display: none; } .login-form { margin: 65px auto; } }
</style>
