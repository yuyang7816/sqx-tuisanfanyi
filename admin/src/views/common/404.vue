<template>
  <div class="site-wrapper site-page--not-found nf-not-found-page">
    <div class="nf-not-found-page__decor" aria-hidden="true">
      <span class="nf-not-found-page__circle nf-not-found-page__circle--1"></span>
      <span class="nf-not-found-page__circle nf-not-found-page__circle--2"></span>
      <span class="nf-not-found-page__circle nf-not-found-page__circle--3"></span>
    </div>
    <div class="nf-not-found-card">
      <div class="nf-not-found-card__accent"></div>
      <div class="nf-not-found-card__body">
        <span class="nf-not-found-card__badge">页面异常</span>
        <div class="nf-not-found-card__code">404</div>
        <h2 class="nf-not-found-card__title">页面未找到</h2>
        <p class="nf-not-found-card__desc">抱歉！您访问的页面<em>失联</em>啦 ...</p>
        <div class="nf-not-found-card__actions">
          <el-button class="nf-not-found-card__btn-back" @click="$router.go(-1)">返回上一页</el-button>
          <el-button type="primary" class="nf-not-found-card__btn-home" @click="$router.push({ name: 'home' })">进入首页</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
}
</script>

<style lang="scss">
.site-wrapper.site-page--not-found.nf-not-found-page {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
  background: var(--nf-page-bg, #f4f6fa);
  overflow: hidden;

  .nf-not-found-page__decor {
    position: absolute;
    inset: 0;
    pointer-events: none;
  }

  .nf-not-found-page__circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(254, 88, 13, 0.08);
  }

  .nf-not-found-page__circle--1 {
    width: 360px;
    height: 360px;
    top: -100px;
    left: -80px;
  }

  .nf-not-found-page__circle--2 {
    width: 240px;
    height: 240px;
    bottom: -60px;
    right: 10%;
    background: rgba(254, 88, 13, 0.06);
  }

  .nf-not-found-page__circle--3 {
    width: 160px;
    height: 160px;
    top: 20%;
    right: -40px;
    background: rgba(58, 169, 71, 0.06);
  }

  .nf-not-found-card {
    position: relative;
    z-index: 1;
    width: 100%;
    max-width: 480px;
    background: var(--nf-card-bg, #fff);
    border-radius: var(--nf-radius-md, 8px);
    box-shadow: var(--nf-shadow-card, 0 1px 4px rgba(0, 0, 0, 0.06));
    border: 1px solid var(--nf-border, #e8eaed);
    overflow: hidden;
  }

  .nf-not-found-card__accent {
    height: 4px;
    background: var(--nf-brand, #FE580D);
  }

  .nf-not-found-card__body {
    padding: 32px 28px 28px;
    text-align: center;
  }

  .nf-not-found-card__badge {
    display: inline-block;
    padding: 4px 12px;
    font-size: 12px;
    line-height: 1.5;
    color: var(--nf-brand-deep, #D94A0A);
    background: var(--nf-brand-lite, #FFF1E8);
    border-radius: var(--nf-radius-sm, 6px);
  }

  .nf-not-found-card__code {
    margin: 20px 0 8px;
    font-size: 72px;
    font-weight: 600;
    line-height: 1;
    letter-spacing: 2px;
    color: var(--nf-brand, #FE580D);
  }

  .nf-not-found-card__title {
    margin: 0 0 12px;
    font-size: 20px;
    font-weight: 600;
    line-height: 1.4;
    color: #37474f;
  }

  .nf-not-found-card__desc {
    margin: 0 0 28px;
    font-size: 15px;
    line-height: 1.6;
    color: #76838f;

    > em {
      font-style: normal;
      color: var(--nf-brand-deep, #D94A0A);
      font-weight: 500;
    }
  }

  .nf-not-found-card__actions {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: center;
    gap: 12px;
  }

  .nf-not-found-card__btn-back {
    min-width: 120px;
    border-color: var(--nf-border, #e8eaed);
    color: #37474f;

    &:hover,
    &:focus {
      color: var(--nf-brand, #FE580D);
      border-color: var(--nf-brand, #FE580D);
      background-color: var(--nf-brand-lite, #FFF1E8);
    }
  }

  .nf-not-found-card__btn-home {
    min-width: 120px;
    background-color: var(--nf-brand, #FE580D) !important;
    border-color: var(--nf-brand, #FE580D) !important;
    color: #fff !important;

    &:hover,
    &:focus {
      background-color: var(--nf-brand-deep, #D94A0A) !important;
      border-color: var(--nf-brand-deep, #D94A0A) !important;
      color: #fff !important;
    }
  }
}

@media (max-width: 480px) {
  .site-wrapper.site-page--not-found.nf-not-found-page {
    .nf-not-found-card__body {
      padding: 24px 20px 20px;
    }

    .nf-not-found-card__code {
      font-size: 56px;
    }

    .nf-not-found-card__actions {
      flex-direction: column;
      width: 100%;

      .el-button {
        width: 100%;
        margin-left: 0 !important;
      }
    }
  }
}
</style>
