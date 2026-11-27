<template>
  <div class="nf-page">
    <div class="nf-page-hero">
      <span class="order-hero__badge">推三返一</span>
      <h2 class="order-hero__title">活动配置</h2>
      <p class="order-hero__desc">总开关、达标人数、发放方式与追回策略；返现按商品基础价（非 SKU 价）</p>
    </div>
    <div class="nf-table-card" style="padding:24px;max-width:640px;">
      <el-form label-width="140px" v-loading="loading">
        <el-form-item label="功能开关">
          <el-switch v-model="form.enable" :active-value="1" :inactive-value="0"></el-switch>
        </el-form-item>
        <el-form-item label="达标人数">
          <el-input-number v-model="form.needCount" :min="1" :max="99"></el-input-number>
          <span style="margin-left:8px;color:#909399;font-size:12px;">满员后返一次，多邀不多返</span>
        </el-form-item>
        <el-form-item label="返现口径">
          <span>商品基础价（与规格/SKU 无关，开单时锁定）</span>
        </el-form-item>
        <el-form-item label="结算节点">
          <span>达标人数皆确认收货后进入发放流程</span>
        </el-form-item>
        <el-form-item label="发放方式">
          <el-radio-group v-model="rewardMode">
            <el-radio label="immediate">立即到账</el-radio>
            <el-radio label="delay">延迟到账</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="延迟天数" v-if="rewardMode === 'delay'">
          <el-input-number v-model="form.rewardDelayDays" :min="1" :max="365"></el-input-number>
          <span style="margin-left:8px;color:#909399;font-size:12px;">达标后 N 天入账；期间有人退款则取消发放</span>
        </el-form-item>
        <el-form-item label="退款追回">
          <el-switch v-model="form.clawbackEnable" :active-value="1" :inactive-value="0"></el-switch>
          <span style="margin-left:8px;color:#909399;font-size:12px;">仅对已到账返现生效</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="save">保存</el-button>
          <el-button @click="load">刷新</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>
<script>
export default {
  data() {
    return {
      loading: false,
      rewardMode: 'immediate',
      form: { enable: 1, needCount: 3, clawbackEnable: 1, rewardDelayDays: 0 }
    }
  },
  created() { this.load() },
  methods: {
    load() {
      this.loading = true
      this.$http({ url: this.$http.adornUrl2('/admin/tsfy/config'), method: 'get' }).then(({ data }) => {
        this.loading = false
        if (data && data.data) {
          this.form = Object.assign({}, this.form, data.data)
          this.rewardMode = (this.form.rewardDelayDays || 0) > 0 ? 'delay' : 'immediate'
        }
      }).catch(() => { this.loading = false })
    },
    save() {
      const payload = Object.assign({}, this.form)
      if (this.rewardMode === 'immediate') {
        payload.rewardDelayDays = 0
      } else if (!payload.rewardDelayDays || payload.rewardDelayDays < 1) {
        payload.rewardDelayDays = 15
      }
      this.$http({
        url: this.$http.adornUrl2('/admin/tsfy/config'),
        method: 'post',
        data: this.$http.adornData(payload)
      }).then(({ data }) => {
        if (data.status === 0) {
          this.$message.success('保存成功')
          this.load()
        } else {
          this.$message.error(data.msg || '保存失败')
        }
      })
    }
  }
}
</script>
