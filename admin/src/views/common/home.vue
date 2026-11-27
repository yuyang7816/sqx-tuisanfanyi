<template>
	<div class="nf-page home-page">
		<div class="nf-page-hero home-hero">
			<span class="home-hero__badge">数据中心</span>
			<h2 class="home-hero__title">数据概览</h2>
			<p class="home-hero__desc">用户、订单收入与推三返一核心指标</p>
		</div>
		<div class="nf-filter-card home-filter">
			<div class="home-filter__head">查询条件</div>
			<div class="home-filter__body">
				<el-select v-model="way" class="home-filter__select" @change="orderfenxi">
					<el-option v-for="item in ways" :key="item.value" :label="item.label" :value="item.value">
					</el-option>
				</el-select>
				<el-date-picker
					class="home-filter__date"
					v-model="info.stockDate"
					align="right"
					type="date"
					format="yyyy-MM-dd"
					value-format="yyyy-MM-dd"
					placeholder="选择开始时间"
					@change="animeOrder">
				</el-date-picker>
				<el-button type="primary" size="small" icon="el-icon-refresh" class="home-filter__refresh" @click="onRefresh">刷新</el-button>
			</div>
		</div>

		<!-- 用户 / 订单 -->
		<div class="nf-kpi-grid">
			<div class="nf-kpi-card">
				<div class="nf-kpi-card__icon"><i class="el-icon-user"></i></div>
				<div class="nf-kpi-card__body">
					<div class="nf-kpi-card__label">总用户</div>
					<div class="nf-kpi-card__value"><span>{{skillNumber || 0}}</span>人</div>
				</div>
			</div>
			<div class="nf-kpi-card">
				<div class="nf-kpi-card__icon"><i class="el-icon-chat-dot-round"></i></div>
				<div class="nf-kpi-card__body">
					<div class="nf-kpi-card__label">公众号关注</div>
					<div class="nf-kpi-card__value"><span>{{consultNumber || 0}}</span>人</div>
				</div>
			</div>
			<div class="nf-kpi-card">
				<div class="nf-kpi-card__icon"><i class="el-icon-s-order"></i></div>
				<div class="nf-kpi-card__body">
					<div class="nf-kpi-card__label">订单日成交量</div>
					<div class="nf-kpi-card__value"><span>{{ordersum2 || 0}}</span>件</div>
				</div>
			</div>
			<div class="nf-kpi-card">
				<div class="nf-kpi-card__icon"><i class="el-icon-money"></i></div>
				<div class="nf-kpi-card__body">
					<div class="nf-kpi-card__label">总收入</div>
					<div class="nf-kpi-card__value"><span>{{sumincome | numFilter}}</span>元</div>
				</div>
			</div>
		</div>

		<!-- 推三返一 KPI -->
		<div class="nf-kpi-grid">
			<div class="nf-kpi-card">
				<div class="nf-kpi-card__icon"><i class="el-icon-s-flag"></i></div>
				<div class="nf-kpi-card__body">
					<div class="nf-kpi-card__label">进行中活动单</div>
					<div class="nf-kpi-card__value"><span>{{tsfy.campaignActive || 0}}</span>单</div>
				</div>
			</div>
			<div class="nf-kpi-card">
				<div class="nf-kpi-card__icon"><i class="el-icon-share"></i></div>
				<div class="nf-kpi-card__body">
					<div class="nf-kpi-card__label">邀请累计</div>
					<div class="nf-kpi-card__value"><span>{{tsfy.inviteTotal || 0}}</span>人</div>
				</div>
			</div>
			<div class="nf-kpi-card">
				<div class="nf-kpi-card__icon"><i class="el-icon-present"></i></div>
				<div class="nf-kpi-card__body">
					<div class="nf-kpi-card__label">累计发放返现</div>
					<div class="nf-kpi-card__value"><span>{{tsfy.grantTotal | numFilter}}</span>元</div>
				</div>
			</div>
			<div class="nf-kpi-card">
				<div class="nf-kpi-card__icon"><i class="el-icon-refresh-left"></i></div>
				<div class="nf-kpi-card__body">
					<div class="nf-kpi-card__label">累计追回 / 净发放</div>
					<div class="nf-kpi-card__value"><span>{{tsfy.clawbackTotal | numFilter}}</span> / <span>{{tsfy.netTotal | numFilter}}</span>元</div>
				</div>
			</div>
		</div>

		<div class="home-detail">
			<el-tabs v-model="activeName" @tab-click="handleClick" class="home-tabs">
				<el-tab-pane label="用户分析" name="first">
					<div class="nf-stat-grid">
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">总用户（筛选时段）</div>
							<div class="nf-stat-tile__value"><span>{{userStat || 0}}</span>人</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">手机号用户</div>
							<div class="nf-stat-tile__value"><span>{{phoneStat || 0}}</span>人</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">未绑定手机号</div>
							<div class="nf-stat-tile__value"><span>{{(userStat || 0) - (phoneStat || 0)}}</span>人</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">小程序用户</div>
							<div class="nf-stat-tile__value"><span>{{mp || 0}}</span>人</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">App 用户</div>
							<div class="nf-stat-tile__value"><span>{{app || 0}}</span>人</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">微信用户</div>
							<div class="nf-stat-tile__value"><span>{{weixin || 0}}</span>人</div>
						</div>
					</div>
				</el-tab-pane>
				<el-tab-pane label="订单分析" name="ziying">
					<div class="nf-stat-grid">
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">当前时段收入</div>
							<div class="nf-stat-tile__value"><span>{{income | numFilter}}</span>元</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">微信收入</div>
							<div class="nf-stat-tile__value"><span>{{wxincome | numFilter}}</span>元</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">支付宝收入</div>
							<div class="nf-stat-tile__value"><span>{{zfbincome | numFilter}}</span>元</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">零钱收入</div>
							<div class="nf-stat-tile__value"><span>{{yueicome | numFilter}}</span>元</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">订单年 / 月 / 日成交</div>
							<div class="nf-stat-tile__value">
								<span>{{ordersum0 || 0}}</span> /
								<span>{{ordersum1 || 0}}</span> /
								<span>{{ordersum2 || 0}}</span>件
							</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">扣除退款后收益</div>
							<div class="nf-stat-tile__value"><span>{{refundIncome | numFilter}}</span>元</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">已退款金额</div>
							<div class="nf-stat-tile__value"><span>{{refundMoney | numFilter}}</span>元</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">退款订单量</div>
							<div class="nf-stat-tile__value"><span>{{refundNum || 0}}</span>件</div>
						</div>
					</div>
				</el-tab-pane>
				<el-tab-pane label="推三返一" name="tsfy">
					<div class="nf-stat-grid">
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">活动单总数</div>
							<div class="nf-stat-tile__value"><span>{{tsfy.campaignTotal || 0}}</span>单</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">进行中 / 已关闭</div>
							<div class="nf-stat-tile__value">
								<span>{{tsfy.campaignActive || 0}}</span> /
								<span>{{tsfy.campaignClosed || 0}}</span>
							</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">邀请待收货</div>
							<div class="nf-stat-tile__value"><span>{{tsfy.invitePending || 0}}</span>人</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">邀请已收货</div>
							<div class="nf-stat-tile__value"><span>{{tsfy.inviteReceived || 0}}</span>人</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">邀请已退款</div>
							<div class="nf-stat-tile__value"><span>{{tsfy.inviteRefunded || 0}}</span>人</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">已完成轮次合计</div>
							<div class="nf-stat-tile__value"><span>{{tsfy.completedRoundsTotal || 0}}</span>轮</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">参与推三返一商品</div>
							<div class="nf-stat-tile__value"><span>{{tsfy.goodsTsfyCount || 0}}</span>个</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">发放 / 追回笔数</div>
							<div class="nf-stat-tile__value">
								<span>{{tsfy.grantCount || 0}}</span> /
								<span>{{tsfy.clawbackCount || 0}}</span>
							</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">筛选时段发放</div>
							<div class="nf-stat-tile__value"><span>{{tsfy.grantPeriod | numFilter}}</span>元</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">筛选时段追回</div>
							<div class="nf-stat-tile__value"><span>{{tsfy.clawbackPeriod | numFilter}}</span>元</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">筛选时段净发放</div>
							<div class="nf-stat-tile__value"><span>{{tsfy.netPeriod | numFilter}}</span>元</div>
						</div>
						<div class="nf-stat-tile">
							<div class="nf-stat-tile__label">累计净发放</div>
							<div class="nf-stat-tile__value"><span>{{tsfy.netTotal | numFilter}}</span>元</div>
						</div>
					</div>
				</el-tab-pane>
			</el-tabs>
		</div>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				consultNumber: 0,
				skillNumber: 0,
				activeName: 'first',
				userStat: 0,
				sumincome: '',
				income: '',
				wxincome: '',
				zfbincome: '',
				yueicome: '',
				ordersum0: '',
				ordersum1: '',
				ordersum2: '',
				refundMoney: '',
				refundIncome: '',
				refundNum: '',
				phoneStat: 0,
				way: 3,
				info: {
					stockDate: this.getNowTime()
				},
				ways: [
					{ value: 3, label: '按天查询' },
					{ value: 2, label: '按月查询' },
					{ value: 1, label: '按年查询' }
				],
				mp: 0,
				app: 0,
				weixin: 0,
				oldTime: '',
				tsfy: {}
			}
		},
		filters: {
			numFilter(value) {
				if (!isNaN(value) && value !== '' && value !== null && value !== undefined) {
					return parseFloat(value).toFixed(2)
				}
				return '--'
			}
		},
		mounted() {
			this.oldTime = this.info.stockDate
			this.refreshAll()
		},
		methods: {
			refreshAll() {
				this.consultData()
				this.skillData()
				this.phoneData()
				this.moneySelect()
				this.orderSelect()
				this.usersSelect()
				this.userPeriodStat()
				this.tsfyDashboard()
			},
			onRefresh() {
				this.syncOldTime()
				this.refreshAll()
			},
			animeOrder() {
				this.syncOldTime()
				this.refreshAll()
			},
			orderfenxi(value) {
				this.syncOldTime()
				this.refreshAll()
			},
			syncOldTime() {
				const d = this.info.stockDate || this.getNowTime()
				if (this.way === 2) this.oldTime = d.substring(0, 7)
				else if (this.way === 1) this.oldTime = d.substring(0, 4)
				else this.oldTime = d
			},
			handleClick(tab) {
				if (tab.name === 'first') {
					this.usersSelect()
					this.userPeriodStat()
					this.phoneData()
				} else if (tab.name === 'ziying') {
					this.moneySelect()
					this.orderSelect()
				} else if (tab.name === 'tsfy') {
					this.tsfyDashboard()
				}
			},
			getNowTime() {
				const now = new Date()
				const year = now.getFullYear()
				const month = String(now.getMonth() + 1).padStart(2, '0')
				const date = String(now.getDate()).padStart(2, '0')
				return `${year}-${month}-${date}`
			},
			consultData() {
				this.$http({
					url: this.$http.adornUrl2('/wx/getUserTotal'),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({ data }) => {
					this.consultNumber = data.data || 0
				})
			},
			skillData() {
				this.$http({
					url: this.$http.adornUrl2('/user/getCountNumber'),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({ data }) => {
					this.skillNumber = data.data || 0
				})
			},
			userPeriodStat() {
				this.$http({
					url: this.$http.adornUrl2('/statistics/getUserTotal'),
					method: 'get',
					params: this.$http.adornParams({
						time: this.oldTime,
						platform: 'all',
						type: -1
					})
				}).then(({ data }) => {
					this.userStat = data.data || 0
				})
			},
			phoneData() {
				this.$http({
					url: this.$http.adornUrl2('/statistics/getCountNumberByTimeByPhone'),
					method: 'get',
					params: this.$http.adornParams({ time: this.oldTime })
				}).then(({ data }) => {
					this.phoneStat = data.data || 0
				})
			},
			moneySelect() {
				this.$http({
					url: this.$http.adornUrl2('/orders/income'),
					method: 'get',
					params: this.$http.adornParams({
						data: this.info.stockDate,
						way: this.way
					})
				}).then(({ data }) => {
					const d = data.data || {}
					this.sumincome = d.sum0
					this.income = d.sum1
					this.wxincome = d.pay1
					this.zfbincome = d.pay2
					this.yueicome = d.pay3
					this.refundIncome = d.refundIncome
					this.refundMoney = d.refundMoney
					this.refundNum = d.refundNum
				})
			},
			orderSelect() {
				this.$http({
					url: this.$http.adornUrl2('/orders/statistical'),
					method: 'get',
					params: this.$http.adornParams({ data: this.oldTime })
				}).then(({ data }) => {
					const d = data.data || {}
					this.ordersum0 = d.sum0
					this.ordersum1 = d.sum1
					this.ordersum2 = d.sum2
				})
			},
			usersSelect() {
				this.$http({
					url: this.$http.adornUrl2('/statistics/getUserPlatformByTime'),
					method: 'get',
					params: this.$http.adornParams({ time: this.oldTime })
				}).then(({ data }) => {
					const d = data.data || {}
					this.mp = d.mp || 0
					this.app = d.app || 0
					this.weixin = d.weixin || 0
				})
			},
			tsfyDashboard() {
				this.$http({
					url: this.$http.adornUrl2('/admin/tsfy/dashboard'),
					method: 'get',
					params: this.$http.adornParams({ timePrefix: this.oldTime || null })
				}).then(({ data }) => {
					this.tsfy = data.data || {}
				}).catch(() => { this.tsfy = {} })
			}
		}
	}
</script>

<style scoped>
.home-page {
	padding: 0;
}

.home-hero {
	margin-bottom: 12px;
}

.home-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.home-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.home-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.home-filter {
	width: 100%;
	margin-bottom: 12px;
}

.home-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.home-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 12px;
}

.home-filter__select {
	width: 160px;
}

.home-filter__date {
	width: 220px;
}

.home-filter__refresh {
	margin-left: auto;
}

.nf-kpi-grid {
	display: grid;
	grid-template-columns: repeat(4, 1fr);
	gap: 12px;
	margin-bottom: 12px;
}

.nf-kpi-card {
	display: flex;
	align-items: flex-start;
	gap: 12px;
	padding: 16px;
	background: #ffffff;
	border: 1px solid #e8eaed;
	border-radius: 8px;
	box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.nf-kpi-card__icon {
	flex-shrink: 0;
	width: 40px;
	height: 40px;
	display: flex;
	align-items: center;
	justify-content: center;
	background: #FFF1E8;
	color: #FE580D;
	border-radius: 8px;
	font-size: 20px;
}

.nf-kpi-card__body {
	flex: 1;
	min-width: 0;
}

.nf-kpi-card__label {
	font-size: 13px;
	color: #606266;
	margin-bottom: 6px;
	line-height: 1.4;
}

.nf-kpi-card__value {
	font-size: 14px;
	color: #303133;
	line-height: 1.4;
}

.nf-kpi-card__value span {
	font-size: 22px;
	font-weight: 600;
	color: #FE580D;
	margin-right: 4px;
}

.home-detail {
	background: #ffffff;
	border: 1px solid #e8eaed;
	border-radius: 8px;
	box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
	padding: 0 16px 16px;
}

.home-tabs {
	margin-bottom: 0;
}

.home-tabs >>> .el-tabs__header {
	margin-bottom: 12px;
}

.nf-stat-grid {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 12px;
}

.nf-stat-tile {
	padding: 16px;
	background: #ffffff;
	border: 1px solid #e8eaed;
	border-radius: 8px;
	box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.nf-stat-tile__label {
	font-size: 13px;
	color: #606266;
	margin-bottom: 8px;
	line-height: 1.4;
}

.nf-stat-tile__value {
	font-size: 14px;
	color: #303133;
	line-height: 1.4;
}

.nf-stat-tile__value span {
	font-size: 20px;
	font-weight: 600;
	color: #FE580D;
	margin-right: 4px;
}

@media (max-width: 1200px) {
	.nf-kpi-grid {
		grid-template-columns: repeat(2, 1fr);
	}
}

@media (max-width: 900px) {
	.home-filter__select,
	.home-filter__date {
		width: 100%;
	}

	.nf-stat-grid {
		grid-template-columns: 1fr;
	}
}
</style>
