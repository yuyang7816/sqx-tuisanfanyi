<template>
	<div class="nf-page discuss-page">
		<!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
		<div class="nf-page-hero discuss-hero">
			<span class="discuss-hero__badge">自营商城</span>
			<h2 class="discuss-hero__title">商品评论</h2>
			<p class="discuss-hero__desc">查看与管理当前商品的买家评价，支持按评价状态筛选、回复与删除评论</p>
		</div>

		<!-- 筛选白卡 -->
		<div class="nf-filter-card discuss-filter">
			<div class="discuss-filter__head">筛选条件</div>
			<div class="discuss-filter__body">
				<div class="discuss-filter__fields">
					<div class="discuss-filter__item">
						<span class="discuss-filter__label">评价状态</span>
						<el-select v-model="scoreType" placeholder="请选择评价状态" class="discuss-filter__select"
							@change="select(scoreType)">
							<el-option v-for="item in scoreTypes" :key="item.value" :label="item.label"
								:value="item.value">
							</el-option>
						</el-select>
					</div>
				</div>
				<div class="discuss-filter__actions">
					<el-button size="small" type="primary" icon="document" @click="prev">返回上一页</el-button>
					<el-button size="small" type="primary" icon="document" @click="refresh">刷新</el-button>
				</div>
			</div>
		</div>

		<!-- 表格白卡 -->
		<div class="nf-table-card discuss-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.content" class="discuss-table">
				<el-table-column prop="commentId" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="userName" label="昵称">
					<template slot-scope="scope">
						<span class="discuss-table__link"
							@click="updates(scope.row)">{{scope.row.userName ? scope.row.userName : '未绑定'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="userHeader" label="头像">
					<template slot-scope="scope">
						<img :src="scope.row.userHeader" alt="" width="60" height="60" class="discuss-table__avatar">
					</template>
				</el-table-column>
				<el-table-column prop="content" label="评论内容" width="180">
				</el-table-column>
				<el-table-column label="评论图片" width="150">
					<template slot-scope="scope">
						<div v-if="scope.row.img == null || scope.row.img == ''">
							暂无图片
						</div>
						<div v-else-if="scope.row.img.includes(',')" class="discuss-table__imgs">
							<div v-for="item in scope.row.img.split(',')" :key="item" class="discuss-table__img-item">
								<el-popover placement="top-start" title="" trigger="hover">
									<img class="discuss-table__thumb" :src="item" alt="" slot="reference">
									<img class="discuss-table__preview" :src="item" alt="">
								</el-popover>
							</div>
						</div>
						<div v-else>
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="discuss-table__thumb" :src="scope.row.img" alt="" slot="reference">
								<img class="discuss-table__preview" :src="scope.row.img" alt="">
							</el-popover>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="score" label="评分">
					<template slot-scope="scope">
						<span>{{scope.row.score?scope.row.score:'暂无评分'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="score" label="评价状态">
					<template slot-scope="scope">
						<span class="discuss-table__status discuss-table__status--good" v-if="scope.row.scoreType==1">好评</span>
						<span class="discuss-table__status discuss-table__status--mid" v-if="scope.row.scoreType==2">中评</span>
						<span class="discuss-table__status discuss-table__status--bad" v-if="scope.row.scoreType==3">差评</span>
					</template>
				</el-table-column>
				<el-table-column prop="sku" label="商品规格" width="180">
					<template slot-scope="scope">
						<span v-if="scope.row.sku==''">无</span>
						<span v-else>{{scope.row.sku}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="reply" label="回复内容" width="180">
					<template slot-scope="scope">
						<span>{{scope.row.reply?scope.row.reply:'未回复'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="180">
				</el-table-column>
				<el-table-column fixed="right" label="操作" width="150">
					<template slot-scope="scope">
						<el-button size="mini" type="danger" :disabled="!isAuth('brandShop:delete')"
							@click="deletes(scope.row)">删除
						</el-button>
						<el-button size="mini" type="primary" :disabled="!isAuth('brandShop:delete')"
							@click="replyClick(scope.row)">回复
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="discuss-pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
				</el-pagination>
			</div>
		</div>

		<!-- 回复 -->
		<el-dialog title="回复" :visible.sync="dialogFormVisible" center>
			<el-form :model="form">
				<el-form-item label="回复内容：" :label-width="formLabelWidth">
					<el-input v-model="form.reply" type="textarea" :rows="4" style="width:65%;" placeholder="请输入回复内容">
					</el-input>
				</el-form-item>
			</el-form>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="replyNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				size: 10,
				page: 1,
				goodsId: '',
				form: {
					commentId: '',
					reply: ''
				},
				scoreType: 0,
				scoreTypes: [{
						value: 0,
						label: '全部'
					},
					{
						value: 1,
						label: '好评'
					},
					{
						value: 2,
						label: '中评'
					},
					{
						value: 3,
						label: '差评'
					}
				],
				formLabelWidth: '200px',
				tableDataLoading: false,
				dialogFormVisible: false,
				tableData: [],
			}
		},
		methods: {
			// 返回上一级
			prev() {
				this.$router.back()
			},
			handleSizeChange(val) {
				this.size = val;
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val;
				this.dataSelect()
			},
			// 刷新
			refresh() {
				this.dataSelect()
			},
			//搜索
			select() {
				this.dataSelect()
			},
			// 回复
			replyClick(row) {
				this.dialogFormVisible = true
				this.form.commentId = row.commentId
				this.form.reply = row.reply
			},
			replyNoticeTo() {
				this.$http({
					url: this.$http.adornUrl2('/selfGoodsComment/reply'),
					method: 'get',
					params: this.$http.adornParams({
						'commentId': this.form.commentId,
						'reply': this.form.reply,
					})
				}).then(({
					data
				}) => {
					this.$message({
						message: '回复成功',
						type: 'success',
						duration: 1500,
						onClose: () => {
							this.dataSelect()
						}
					})
					this.dialogFormVisible = false
				})
			},
			// 删除评论
			deletes(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2(`/selfGoodsComment/delete?id=${row.commentId}`),
						method: 'get',
						params: this.$http.adornParams({})
					}).then(({
						data
					}) => {
						if (data.status == 0) {
							this.$message({
								message: '删除成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						}else{
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500,
								onClose: () => {
								}
							})
						}
					})
				}).catch(() => {})
			},
			// 获取地址数据
			dataSelect() {
				let goodsId = this.$route.query.goodsId
				let page = this.page - 1
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/selfGoodsComment/list'),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'size': this.size,
						'goodsId': goodsId,
						'scoreType': this.scoreType
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tableData = returnData
				})
			},
			// 详情跳转
			updates(row) {
			  this.$router.push({
			    path: '/userDetail',
			    query: {
			      userId: row.userId
			    }
			  })
			},
		},
		activated() {
			this.dataSelect()
		}
	};
</script>

<style scoped="scoped">
.discuss-page {
	padding: 0;
}

.discuss-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.discuss-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.discuss-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.discuss-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.discuss-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: flex-end;
	gap: 12px;
}

.discuss-filter__fields {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	flex: 1;
	min-width: 0;
}

.discuss-filter__item {
	display: flex;
	align-items: center;
	gap: 8px;
}

.discuss-filter__label {
	flex-shrink: 0;
	font-size: 13px;
	color: #606266;
	white-space: nowrap;
}

.discuss-filter__select {
	width: 150px;
}

.discuss-filter__actions {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
	flex-shrink: 0;
}

.discuss-table-card {
	margin-bottom: 0;
}

.discuss-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.discuss-table >>> .el-table__body td {
	background: #ffffff;
}

.discuss-table__link {
	color: #FE580D;
	cursor: pointer;
}

.discuss-table__avatar {
	border-radius: 4px;
	object-fit: cover;
}

.discuss-table__imgs {
	display: flex;
	flex-wrap: wrap;
}

.discuss-table__img-item {
	margin: 2px;
}

.discuss-table__thumb {
	width: 50px;
	height: 50px;
}

.discuss-table__preview {
	width: 200px;
	height: 200px;
}

.discuss-table__status--good {
	color: #FE580D;
}

.discuss-table__status--mid {
	color: #e6a23c;
}

.discuss-table__status--bad {
	color: #f56c6c;
}

.discuss-pagination {
	text-align: center;
	margin-top: 12px;
}

@media (max-width: 768px) {
	.discuss-filter__body {
		flex-direction: column;
		align-items: stretch;
	}

	.discuss-filter__fields {
		flex-direction: column;
	}

	.discuss-filter__item {
		flex-direction: column;
		align-items: flex-start;
	}

	.discuss-filter__select {
		width: 100%;
	}

	.discuss-filter__actions {
		width: 100%;
	}
}
</style>
