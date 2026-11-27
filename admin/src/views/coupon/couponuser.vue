<template>
	<div class="nf-page couponuser-page">
		<!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
		<div class="nf-page-hero couponuser-hero">
			<span class="couponuser-hero__badge">营销管理</span>
			<h2 class="couponuser-hero__title">优惠券领取记录</h2>
			<p class="couponuser-hero__desc">查看用户已领取的优惠券记录，支持按优惠券名称筛选查询</p>
		</div>

		<!-- 筛选白卡 -->
		<div class="nf-filter-card couponuser-filter">
			<div class="couponuser-filter__head">筛选条件</div>
			<div class="couponuser-filter__body">
				<div class="couponuser-filter__fields">
					<div class="couponuser-filter__item">
						<span class="couponuser-filter__label">优惠券名称</span>
						<el-input class="couponuser-filter__input" @keydown.enter.native="select" clearable
							placeholder="请输入优惠券名称" v-model="couponName"></el-input>
					</div>
				</div>
				<div class="couponuser-filter__actions">
					<el-button size="small" type="primary" icon="document" @click="select">查询</el-button>
					<el-button size="small" type="primary" icon="document" @click="cleans">重置</el-button>
					<el-button size="small" type="primary" icon="document" :disabled="!isAuth('shopAdmin:add')"
						@click="refresh">刷新</el-button>
				</div>
			</div>
		</div>

		<!-- 表格白卡 -->
		<div class="nf-table-card couponuser-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.content" class="couponuser-table">
				<el-table-column prop="couponName" label="优惠券名称" width="150">
				</el-table-column>
				<el-table-column prop="nickName" label="所属用户">
				</el-table-column>
				<el-table-column prop="lessMoney" label="优惠券面值">
				</el-table-column>
				<el-table-column prop="minMoney" label="优惠券最低消费">
				</el-table-column>
				<el-table-column prop="failureTime" label="优惠券失效时间" width="150">
				</el-table-column>
				<el-table-column label="状态">
					<template slot-scope="scope">
						<span class="couponuser-table__brand-text" v-if="scope.row.status == 1">未使用</span>
						<span v-if="scope.row.status == 2">已使用</span>
						<span v-if="scope.row.status == 3">已过期</span>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="150">
				</el-table-column>
			</el-table>
			<div class="couponuser-pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
				</el-pagination>
			</div>
		</div>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				size: 10,
				page: 1,
				couponName: '',
				formLabelWidth: '200px',
				tableDataLoading: false,
				dialogFormVisible: false,
				tableData: [],
			}
		},

		methods: {
			handleSizeChange(val) {
				this.size = val;
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val;
				this.dataSelect()
			},
			// 查询
			select() {
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.couponName = ''
				this.dataSelect()
			},
			// 刷新
			refresh() {
				this.dataSelect()
			},
			//获取已发布优惠券数据
			dataSelect() {
				let page = this.page - 1
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/selfCouponUser/list'),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'size': this.size,
						'couponName': this.couponName
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tableData = returnData
				})
			}
		},
		mounted() {
			this.dataSelect()
		}
	};
</script>

<style scoped="scoped">
.couponuser-page {
	padding: 0;
}

.couponuser-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.couponuser-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.couponuser-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.couponuser-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.couponuser-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: flex-end;
	gap: 12px;
}

.couponuser-filter__fields {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	flex: 1;
	min-width: 0;
}

.couponuser-filter__item {
	display: flex;
	align-items: center;
	gap: 8px;
}

.couponuser-filter__label {
	flex-shrink: 0;
	font-size: 13px;
	color: #606266;
	white-space: nowrap;
}

.couponuser-filter__input {
	width: 200px;
}

.couponuser-filter__actions {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
	flex-shrink: 0;
}

.couponuser-table-card {
	margin-bottom: 0;
}

.couponuser-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.couponuser-table >>> .el-table__body td {
	background: #ffffff;
}

.couponuser-table__brand-text {
	color: #FE580D;
}

.couponuser-pagination {
	text-align: center;
	margin-top: 12px;
}

@media (max-width: 768px) {
	.couponuser-filter__body {
		flex-direction: column;
		align-items: stretch;
	}

	.couponuser-filter__fields {
		flex-direction: column;
	}

	.couponuser-filter__item {
		flex-direction: column;
		align-items: flex-start;
	}

	.couponuser-filter__input {
		width: 100%;
	}

	.couponuser-filter__actions {
		width: 100%;
	}
}
</style>
