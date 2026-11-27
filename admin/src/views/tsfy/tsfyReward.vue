<template>
  <div class="nf-page">
    <div class="nf-page-hero">
      <span class="order-hero__badge">推三返一</span>
      <h2 class="order-hero__title">返现流水</h2>
      <p class="order-hero__desc">发放与追回记录</p>
    </div>
    <div class="nf-filter-card" style="padding:16px 20px;margin-bottom:16px;">
      <el-input v-model="campaignId" placeholder="活动单ID" clearable style="width:160px;margin-right:8px;"></el-input>
      <el-input v-model="keyword" placeholder="用户昵称/手机号" clearable style="width:200px;margin-right:8px;"></el-input>
      <el-select v-model="type" clearable placeholder="类型" style="width:120px;margin-right:8px;">
        <el-option :value="1" label="发放"></el-option>
        <el-option :value="2" label="追回"></el-option>
      </el-select>
      <el-button type="primary" size="small" @click="search">查询</el-button>
    </div>
    <div class="nf-table-card">
      <el-table v-loading="loading" :data="list">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="campaignId" label="活动单" width="100"></el-table-column>
        <el-table-column prop="roundNo" label="轮次" width="80"></el-table-column>
        <el-table-column label="用户" min-width="140">
          <template slot-scope="scope">
            <el-button type="text" @click="goUser(scope.row.userId)">{{ scope.row.userNickName || scope.row.nickName || '-' }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="100"></el-table-column>
        <el-table-column label="类型" width="80">
          <template slot-scope="scope">{{ scope.row.type === 1 ? '发放' : '追回' }}</template>
        </el-table-column>
        <el-table-column prop="relatedInviteIds" label="关联邀请" min-width="140"></el-table-column>
        <el-table-column prop="createAt" label="时间" width="160"></el-table-column>
      </el-table>
      <div style="padding:12px;text-align:right;">
        <el-pagination @current-change="p=>{page=p-1;load()}" :current-page="page+1" :page-size="size"
          layout="total, prev, pager, next" :total="total"></el-pagination>
      </div>
    </div>
  </div>
</template>
<script>
export default {
  data() {
    return { loading: false, list: [], page: 0, size: 10, total: 0, campaignId: '', keyword: '', type: null }
  },
  created() { this.load() },
  methods: {
    search() { this.page = 0; this.load() },
    goUser(userId) {
      if (!userId) return
      this.$router.push({ path: '/userDetail', query: { userId } })
    },
    load() {
      this.loading = true
      this.$http({
        url: this.$http.adornUrl2('/admin/tsfy/reward/page'),
        method: 'get',
        params: this.$http.adornParams({
          page: this.page, size: this.size,
          campaignId: this.campaignId || null,
          keyword: this.keyword || null,
          type: this.type
        })
      }).then(({ data }) => {
        this.loading = false
        const d = data.data || {}
        this.list = d.content || []
        this.total = d.totalElements || 0
      }).catch(() => { this.loading = false })
    }
  }
}
</script>
