<template>
  <div class="nf-page">
    <div class="nf-page-hero">
      <span class="order-hero__badge">推三返一</span>
      <h2 class="order-hero__title">活动单</h2>
      <p class="order-hero__desc">查看发起人活动单进度、是否已返现与累计金额（每个活动仅返一次）</p>
    </div>
    <div class="nf-filter-card" style="padding:16px 20px;margin-bottom:16px;">
      <el-input v-model="keyword" placeholder="发起人昵称/手机号" clearable style="width:200px;margin-right:8px;"></el-input>
      <el-input v-model="goodsTitle" placeholder="商品名称" clearable style="width:200px;margin-right:8px;"></el-input>
      <el-select v-model="status" clearable placeholder="状态" style="width:120px;margin-right:8px;">
        <el-option :value="0" label="进行中"></el-option>
        <el-option :value="1" label="已关闭"></el-option>
      </el-select>
      <el-button type="primary" size="small" @click="search">查询</el-button>
    </div>
    <div class="nf-table-card">
      <el-table v-loading="loading" :data="list">
        <el-table-column prop="id" label="活动单ID" width="90"></el-table-column>
        <el-table-column label="发起人" min-width="140">
          <template slot-scope="scope">
            <el-button type="text" @click="goUser(scope.row.promoterUserId)">{{ scope.row.promoterNickName || scope.row.nickName || '-' }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="sourceOrderId" label="源订单" width="100"></el-table-column>
        <el-table-column prop="goodsId" label="商品ID" width="90"></el-table-column>
        <el-table-column prop="title" label="商品" min-width="160"></el-table-column>
        <el-table-column prop="goodsPrice" label="返现单价" width="100">
          <template slot-scope="scope">
            <span>{{ scope.row.goodsPrice }}</span>
            <el-tooltip content="按商品基础价，与规格无关" placement="top">
              <i class="el-icon-info" style="margin-left:4px;color:#909399;"></i>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="progressCount" label="邀请进度" width="90"></el-table-column>
        <el-table-column label="是否已返" width="90">
          <template slot-scope="scope">{{ (scope.row.completedRounds || 0) >= 1 ? '已返' : '未返' }}</template>
        </el-table-column>
        <el-table-column prop="rewardStatusText" label="发放状态" min-width="160"></el-table-column>
        <el-table-column prop="rewardReleaseAt" label="预计到账" width="160"></el-table-column>
        <el-table-column prop="totalRewardAmount" label="累计已返" width="100"></el-table-column>
        <el-table-column label="状态" width="90">
          <template slot-scope="scope">{{ scope.row.status === 1 ? '已关闭' : '进行中' }}</template>
        </el-table-column>
        <el-table-column prop="createAt" label="创建时间" width="160"></el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" @click="reconcile(scope.row)">对账追回</el-button>
          </template>
        </el-table-column>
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
    return { loading: false, list: [], page: 0, size: 10, total: 0, keyword: '', goodsTitle: '', status: null }
  },
  created() { this.load() },
  methods: {
    search() { this.page = 0; this.load() },
    goUser(userId) {
      if (!userId) return
      this.$router.push({ path: '/userDetail', query: { userId } })
    },
    reconcile(row) {
      if (!row || !row.id) return
      this.$confirm('将根据邀请人订单退款状态重新对账，未达标则追回已返金额，是否继续？', '对账追回', {
        type: 'warning'
      }).then(() => {
        this.$http({
          url: this.$http.adornUrl2('/admin/tsfy/campaign/' + row.id + '/reconcile'),
          method: 'post'
        }).then(({ data }) => {
          if (data.status === 0) {
            const d = data.data || {}
            this.$message.success(
              '对账完成：作废邀请 ' + (d.invalidatedInvites || 0) +
              '，轮次 ' + d.completedRoundsBefore + '→' + d.completedRoundsAfter +
              '，已返 ' + d.totalRewardBefore + '→' + d.totalRewardAfter
            )
            this.load()
          } else {
            this.$message.error(data.msg || '对账失败')
          }
        })
      }).catch(() => {})
    },
    load() {
      this.loading = true
      this.$http({
        url: this.$http.adornUrl2('/admin/tsfy/campaign/page'),
        method: 'get',
        params: this.$http.adornParams({
          page: this.page, size: this.size,
          keyword: this.keyword || null,
          goodsTitle: this.goodsTitle || null,
          status: this.status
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
