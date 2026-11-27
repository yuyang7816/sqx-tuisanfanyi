<template>
  <div class="site-wrapper site-page--login login-page">
    <div class="login-page__bg">
      <span class="login-page__blob login-page__blob--1"></span>
      <span class="login-page__blob login-page__blob--2"></span>
      <span class="login-page__blob login-page__blob--3"></span>
    </div>
    <div class="login-page__shell">
      <aside class="login-page__aside">
        <div class="login-page__aside-inner">
          <span class="login-page__aside-badge">管理端</span>
          <div class="login-page__brand-logo" aria-label="省SQX">
            <span class="login-page__brand-logo-char">省</span>
            <span class="login-page__brand-logo-text">SQX</span>
          </div>
          <h1 class="login-page__brand-title">{{ entryName }}</h1>
          <p class="login-page__brand-desc">安全、高效的管理后台，助力业务运营与数据决策</p>
          <ul class="login-page__features">
            <li><i class="el-icon-circle-check"></i><span>统一权限与菜单管理</span></li>
            <li><i class="el-icon-circle-check"></i><span>实时数据监控与分析</span></li>
            <li><i class="el-icon-circle-check"></i><span>安全登录与验证码保护</span></li>
          </ul>
        </div>
      </aside>
      <main class="login-page__main">
        <div class="login-card">
          <div class="login-card__body">
            <span class="login-card__badge">管理端登录</span>
            <h3 class="login-title">账号登录</h3>
            <p class="login-subtitle">欢迎回来，请登录您的管理账号</p>
            <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" status-icon>
              <el-form-item prop="userName">
                <el-input v-model="dataForm.userName" placeholder="帐号" prefix-icon="el-icon-user"></el-input>
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="dataForm.password" type="password" placeholder="密码" prefix-icon="el-icon-lock"></el-input>
              </el-form-item>
              <el-form-item prop="captcha">
                <div class="login-captcha-row">
                  <el-input v-model="dataForm.captcha" placeholder="验证码" prefix-icon="el-icon-key"></el-input>
                  <div class="login-captcha" @click="getCaptcha()">
                    <img :src="captchaPath" alt="验证码">
                  </div>
                </div>
              </el-form-item>
              <el-form-item>
                <el-button class="login-btn-submit nf-login-submit" type="primary" @click="dataFormSubmit()">登录</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </main>
    </div>
    <el-dialog title="商家入驻" :visible.sync="dialogFormVisible" center>
      <div style="margin-bottom: 15px;">
        <span style="width: 200px;display: inline-block;text-align: right;">商户选择：</span>
        <el-radio-group v-model="isWindow" @change="merchClick">
          <el-radio :label="1">新商户入驻</el-radio>
          <el-radio :label="2">商户修改</el-radio>
        </el-radio-group>
      </div>
      <div style="margin-bottom: 15px;" v-if="isWindow == 2">
        <span style="width: 200px;display: inline-block;text-align: right;">商户编号：</span>
        <el-input style="width:50%;" type="text" v-model="id" placeholder="请输入商户编号"></el-input>
      </div>
      <div slot="footer" class="dialog-footer" v-if="isWindow == 1">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="merchoneTo()">确 定</el-button>
      </div>
      <div slot="footer" class="dialog-footer" v-if="isWindow == 2">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="merchtwoTo()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import { getUUID } from '@/utils'
  import { entryName } from '@/utils/httpRequest'
  export default {
    data () {
      return {
        dataForm: {
          userName: '',
          password: '',
          uuid: '',
          captcha: ''
        },
        id: '',
        isWindow: 1,
        dialogFormVisible: false,
        dataRule: {
          userName: [
            { required: true, message: '帐号不能为空', trigger: 'blur' }
          ],
          password: [
            { required: true, message: '密码不能为空', trigger: 'blur' }
          ],
          captcha: [
            { required: true, message: '验证码不能为空', trigger: 'blur' }
          ]
        },
        captchaPath: '',
        entryName: ''
      }
    },
    created () {
      this.entryName = entryName
      this.getCaptcha()
    },
    methods: {
      merchadd () {
        this.dialogFormVisible = true
      },
      merchClick (val) {
        console.log(val)
      },
      dataFormSubmit () {
        this.$refs['dataForm'].validate((valid) => {
          if (valid) {
            this.$http({
              url: this.$http.adornUrl2(`/admin/login/${this.dataForm.userName}/${this.dataForm.password}`),
              method: 'post',
              params: this.$http.adornParams({
                'uuid': this.dataForm.uuid,
                'captcha': this.dataForm.captcha
              })
            }).then(({data}) => {
              if (data.status === 0) {
                this.$cookie.set('token', data.data.uuid)
                this.$cookie.set('userId', data.data.adminId)
                this.getRouter(data.data.adminId)
              } else {
                this.$message.error(data.msg)
                this.getCaptcha()
              }
            })
          }
        })
      },
      getRouter (userId) {
        this.$http({
          url: this.$http.adornUrl2(`/sys/menu/nav?userId=${userId}`),
          method: 'get',
          params: this.$http.adornData()
        }).then(({data}) => {
          if (data && data.status === 0) {
            sessionStorage.setItem('menuList', JSON.stringify(data.data.menuList || '[]'))
            sessionStorage.setItem('permissions', JSON.stringify(data.data.permissions || '[]'))
            this.$router.replace({ name: 'home' })
          } else {
            sessionStorage.setItem('menuList', '[]')
            sessionStorage.setItem('permissions', '[]')
          }
        })
      },
      merchoneTo () {
        this.$router.push({ path: '/merchant' })
      },
      merchtwoTo () {
        this.$router.push({ path: '/merchantClone', query: { id: this.id } })
      },
      getCaptcha () {
        this.dataForm.uuid = getUUID()
        this.captchaPath = this.$http.adornUrl2(`/captcha/captcha.jpg?uuid=${this.dataForm.uuid}`)
      }
    }
  }
</script>

<style lang="scss">
  .site-wrapper.site-page--login.login-page {
    position: fixed;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    overflow: auto;
    background: var(--nf-page-bg, #f4f6fa);
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 32px 24px;
    box-sizing: border-box;
    min-width: auto;

    .login-page__bg {
      position: absolute;
      inset: 0;
      background: linear-gradient(145deg, var(--nf-brand-lite, #FFF1E8) 0%, #f4f6fa 50%, #ffffff 100%);
      z-index: 0;
      overflow: hidden;

      &::after {
        content: '';
        position: absolute;
        inset: 0;
        background-image: radial-gradient(circle, rgba(254, 88, 13, 0.08) 1px, transparent 1px);
        background-size: 24px 24px;
        pointer-events: none;
      }
    }

    .login-page__blob {
      position: absolute;
      border-radius: 50%;
      filter: blur(60px);
      opacity: 0.4;
      pointer-events: none;
    }

    .login-page__blob--1 {
      width: 320px;
      height: 320px;
      top: -80px;
      left: -60px;
      background: var(--nf-brand, #FE580D);
    }

    .login-page__blob--2 {
      width: 240px;
      height: 240px;
      bottom: 10%;
      left: 28%;
      background: var(--nf-brand-lite, #FFF1E8);
    }

    .login-page__blob--3 {
      width: 180px;
      height: 180px;
      top: 20%;
      right: 8%;
      background: var(--nf-brand, #FE580D);
      opacity: 0.22;
    }

    .login-page__shell {
      position: relative;
      z-index: 1;
      display: flex;
      width: 100%;
      max-width: 920px;
      min-height: 520px;
      margin: 0;
      align-items: stretch;
      border-radius: 16px;
      overflow: hidden;
      background: #fff;
      border: 1px solid rgba(254, 88, 13, 0.18);
      box-shadow: 0 16px 48px rgba(26, 36, 51, 0.12);
    }

    .login-page__aside {
      flex: 1;
      min-width: 0;
      padding: 48px 40px;
      background: linear-gradient(160deg, var(--nf-brand, #FE580D) 0%, var(--nf-brand-deep, #D94A0A) 55%, #B83C08 100%);
      display: flex;
      align-items: center;
    }

    .login-page__aside-inner {
      position: relative;
      max-width: 400px;
      width: 100%;
      padding-bottom: 16px;
    }

    .login-page__aside-badge {
      display: inline-block;
      padding: 4px 11px;
      margin-bottom: 14px;
      font-size: 12px;
      font-weight: 600;
      letter-spacing: 0.06em;
      color: rgba(255, 255, 255, 0.95);
      background: rgba(255, 255, 255, 0.14);
      border: 1px solid rgba(255, 255, 255, 0.22);
      border-radius: 999px;
      line-height: 1.4;
      backdrop-filter: blur(6px);
    }

    /* 省SQX 字标：绿底白字，与原 logo 结构一致，色相统一 */
    .login-page__brand-logo {
      width: 68px;
      height: 68px;
      margin-bottom: 16px;
      border-radius: 14px;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      gap: 3px;
      padding: 6px 0 4px;
      color: #fff;
      background: linear-gradient(165deg, var(--nf-brand, #FE580D) 0%, var(--nf-brand-deep, #D94A0A) 100%);
      border: 1px solid rgba(255, 255, 255, 0.22);
      box-shadow:
        0 8px 24px rgba(0, 0, 0, 0.14),
        inset 0 1px 0 rgba(255, 255, 255, 0.28);
      user-select: none;
    }

    .login-page__brand-logo-char {
      font-size: 28px;
      font-weight: 700;
      line-height: 1.05;
      letter-spacing: 0.02em;
      font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
    }

    .login-page__brand-logo-text {
      margin-top: 0;
      font-size: 12px;
      font-weight: 800;
      line-height: 1;
      letter-spacing: 0.14em;
      text-indent: 0.14em;
      font-family: 'Segoe UI', 'Helvetica Neue', Arial, sans-serif;
      opacity: 0.96;
    }

    .login-page__brand-title {
      margin: 0 0 10px;
      font-size: 28px;
      font-weight: 600;
      color: #fff;
      line-height: 1.35;
      letter-spacing: -0.02em;
    }

    .login-page__brand-desc {
      margin: 0 0 32px;
      font-size: 15px;
      line-height: 1.7;
      color: rgba(255, 255, 255, 0.82);
    }

    .login-page__features {
      list-style: none;
      margin: 0;
      padding: 0;

      li {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-bottom: 14px;
        font-size: 14px;
        color: rgba(255, 255, 255, 0.95);

        i {
          font-size: 16px;
          color: #fff;
          flex-shrink: 0;
        }
      }
    }

    .login-page__main {
      flex-shrink: 0;
      width: 420px;
      display: flex;
      align-items: center;
      padding: 28px;
      background: #fff;
    }

    .login-card {
      position: relative;
      width: 100%;
      background-color: #fff;
      box-shadow: none;
      border: none;
    }

    .login-card__body {
      padding: 32px 32px 28px;
    }

    .login-card__badge {
      display: inline-block;
      padding: 4px 10px;
      margin-bottom: 16px;
      font-size: 12px;
      font-weight: 500;
      color: var(--nf-brand-deep, #D94A0A);
      background: var(--nf-brand-lite, #FFF1E8);
      border-radius: 6px;
      line-height: 1.4;
    }

    .login-title {
      font-size: 22px;
      font-weight: 600;
      text-align: left;
      margin: 0 0 6px;
      color: var(--nf-text-primary, #1a2433);
    }

    .login-subtitle {
      margin: 0 0 24px;
      font-size: 13px;
      color: var(--nf-text-secondary, #909399);
      line-height: 1.5;
    }

    .login-captcha-row {
      display: flex;
      align-items: stretch;
      gap: 12px;

      .el-input {
        flex: 1;
        min-width: 0;
      }
    }

    .login-captcha {
      flex: 0 0 128px;
      width: 128px;
      height: 44px;
      box-sizing: border-box;
      overflow: hidden;
      border-radius: 8px;
      border: 1px solid var(--nf-border, #e8eaed);
      background: #f7f8fa;
      cursor: pointer;
      transition: border-color 0.2s;

      &:hover {
        border-color: var(--nf-brand, #FE580D);
      }

      > img {
        display: block;
        width: 100%;
        height: 100%;
        object-fit: fill;
      }
    }

    .login-btn-submit {
      width: 100%;
      margin-top: 4px;
      height: 44px;
      font-size: 15px;
      font-weight: 500;
      border-radius: 8px;
      letter-spacing: 0.04em;
      transition: background-color 0.2s, border-color 0.2s, transform 0.15s;

      &:active {
        transform: scale(0.985);
      }
    }

    .el-input__inner {
      height: 44px;
      line-height: 44px;
      border-radius: 8px;
      border-color: var(--nf-border, #e8eaed);
      background: #f3f7fb;
      transition: border-color 0.2s, box-shadow 0.2s, background-color 0.2s;

      &:focus {
        border-color: var(--nf-brand, #FE580D);
        background: #fff;
        box-shadow: 0 0 0 2px rgba(254, 88, 13, 0.12);
      }
    }

    .el-input__prefix {
      left: 12px;
    }

    .el-input--prefix .el-input__inner {
      padding-left: 38px;
    }

    .el-form-item {
      margin-bottom: 18px;
    }

    .el-form-item.is-error .el-input__inner {
      border-color: #f56c6c;

      &:focus {
        box-shadow: 0 0 0 2px rgba(245, 108, 108, 0.12);
      }
    }
  }

  @media (max-width: 860px) {
    .site-wrapper.site-page--login.login-page {
      align-items: flex-start;
      padding: 16px 12px;
      min-width: 0 !important;
      overflow-x: hidden;
      overflow-y: auto;

      .login-page__shell {
        flex-direction: column;
        min-height: 0;
        max-width: none;
        width: 100%;
        border-radius: 14px;
      }

      .login-page__aside {
        padding: 28px 20px 24px;
        text-align: center;
        justify-content: center;
      }

      .login-page__aside-inner {
        max-width: none;
      }

      .login-page__brand-title {
        font-size: 22px;
      }

      .login-page__brand-desc {
        font-size: 13px;
        margin-bottom: 20px;
      }

      .login-page__brand-logo {
        margin-left: auto;
        margin-right: auto;
        width: 60px;
        height: 60px;
        margin-bottom: 14px;
        border-radius: 12px;
      }

      .login-page__brand-logo-char {
        font-size: 24px;
      }

      .login-page__brand-logo-text {
        margin-top: -2px;
        font-size: 10px;
        letter-spacing: 0.12em;
        text-indent: 0.12em;
      }

      .login-page__features {
        display: inline-block;
        text-align: left;

        li {
          font-size: 13px;
          margin-bottom: 10px;
        }
      }

      .login-page__main {
        width: 100%;
        max-width: none;
        padding: 20px 16px 24px;
      }

      .login-card__body {
        padding: 0;
      }

      .login-captcha {
        flex-basis: 110px;
        width: 110px;
      }
    }
  }

  @media (max-width: 480px) {
    .site-wrapper.site-page--login.login-page {
      padding: 12px 10px;

      .login-page__aside {
        padding: 22px 16px 18px;
      }

      .login-page__brand-title {
        font-size: 20px;
      }

      .login-page__main {
        padding: 18px 14px 22px;
      }

      .login-captcha-row {
        flex-direction: column;
        gap: 10px;
      }

      .login-captcha {
        flex: none;
        width: 100%;
        height: 44px;
      }
    }
  }
</style>
