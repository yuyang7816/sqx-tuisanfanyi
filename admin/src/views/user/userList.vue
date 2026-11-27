<template>
	<div class="nf-page userlist-page">
		<div class="nf-page-hero userlist-hero">
			<span class="userlist-hero__badge">用户管理</span>
			<h2 class="userlist-hero__title">用户列表</h2>
			<p class="userlist-hero__desc">查看与管理平台用户，支持按手机号、昵称、邀请码与时间筛选</p>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClick" class="userlist-tabs">
		<el-tab-pane label="全部用户" name="first">
			<div class="nf-filter-card userlist-filter">
				<div class="userlist-filter__head">筛选条件</div>
				<div class="userlist-filter__body">
					<div class="userlist-filter__fields">
						<div class="userlist-filter__item">
							<span class="userlist-filter__label">手机号</span>
							<el-input class="userlist-filter__input" @keydown.enter.native="select" clearable placeholder="请输入手机号" v-model="phone"></el-input>
						</div>
						<div class="userlist-filter__item">
							<span class="userlist-filter__label">昵称</span>
							<el-input class="userlist-filter__input" @keydown.enter.native="select" clearable placeholder="请输入昵称" v-model="nickName"></el-input>
						</div>
						<div class="userlist-filter__item">
							<span class="userlist-filter__label">邀请码</span>
							<el-input class="userlist-filter__input" @keydown.enter.native="select" clearable placeholder="请输入邀请码" v-model="isInvitation"></el-input>
						</div>
						<div class="userlist-filter__item">
							<span class="userlist-filter__label">邀请人邀请码</span>
							<el-input class="userlist-filter__input" @keydown.enter.native="select" clearable placeholder="请输入邀请人邀请码" v-model="invitation"></el-input>
						</div>
						<div class="userlist-filter__item">
							<span class="userlist-filter__label">开始时间</span>
							<el-date-picker class="userlist-filter__date" v-model="startTime" align="right" type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"></el-date-picker>
						</div>
						<div class="userlist-filter__item">
							<span class="userlist-filter__label">截止时间</span>
							<el-date-picker class="userlist-filter__date" v-model="endTime" align="right" type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间"></el-date-picker>
						</div>
					</div>
					<div class="userlist-filter__actions">
						<el-button size="small" type="primary" icon="document" @click="select">查询</el-button>
						<el-button size="small" type="primary" icon="document" @click="cleans">重置</el-button>
						<el-button size="small" type="primary" icon="document" @click="refresh">刷新</el-button>
					</div>
				</div>
			</div>
			<div class="nf-table-card userlist-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.content" class="userlist-table">
				<el-table-column fixed prop="nickName" label="昵称" width="120">
					<template slot-scope="scope">
						<span style="color: #f56c6c;">{{scope.row.nickName ? scope.row.nickName : '未设置'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="phone" label="手机号" width="120">
					<template slot-scope="scope">
						<span style="color: #FE580D;cursor: pointer;"
							@click="updates(scope.row)">{{scope.row.phone ? scope.row.phone : '未绑定'}}</span>
					</template>
				</el-table-column>

																
				<el-table-column prop="gender" label="性别" width="100">
					<template slot-scope="scope">
						<span v-if="scope.row.gender == 1">男</span>
						<span v-if="scope.row.gender == 2">女</span>
						<span v-if="!scope.row.gender">未知</span>
					</template>
				</el-table-column>
				<el-table-column prop="relationId" label="邀请码" width="100">
					<template slot-scope="scope">
						<span>{{scope.row.isInvitation === 0 ? '未授权' : scope.row.relationId ? scope.row.relationId : '未绑定'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="invitation" label="邀请人" width="170">
					<template slot-scope="scope">
						<span style="color: #FE580D;cursor: pointer;"
							@click="colonelClick(scope.row.invitation)">{{scope.row.invitation ? scope.row.invitation : '未设置'}}</span>
					</template>
				</el-table-column>
				<!-- <el-table-column prop="grade" label="佣金比例" width="150">
					<template slot-scope="scope">
						<span>{{scope.row.grade * 100}}%</span>
						<div>
							<el-input type="text" @keydown.enter.native="addition(scope.row)" v-model="scope.row.grade"
								clearable placeholder="例0.3" style="width: 120px;font-size:14px;">
								<i slot="suffix" class="el-input__icon el-icon-search" @click="addition(scope.row)"></i>
							</el-input>
						</div>
					</template>
				</el-table-column> -->
				<el-table-column prop="zhifubao" label="支付宝">
					<template slot-scope="scope">
						<span>{{scope.row.zhifubaoName}}{{scope.row.zhifubao ? scope.row.zhifubao : '未绑定'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="jifen" label="余额" width="120">
				</el-table-column>
								<el-table-column prop="name" label="备注" width="150">
					<template slot-scope="scope">
						<span>{{scope.row.name}}</span>
						<div>
							<el-input type="text" @keydown.enter.native="remark(scope.row)" v-model="scope.row.name"
								clearable placeholder="备注" style="width: 120px;font-size:14px;">
								<i slot="suffix" class="el-input__icon el-icon-search" @click="remark(scope.row)"></i>
							</el-input>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="address" label="所在地址">
				</el-table-column>
				<el-table-column fixed='right' prop="state " label="状态">
					<template slot-scope="scope">
						<el-switch v-model="scope.row.state" @change="change(scope.row.state,scope.row.id)"
							:active-value="openValue" :inactive-value="closeValue"
							:disabled="!isAuth('userList:updateStatus')" active-color="#FE580D"
							inactive-color="#ff4949">
						</el-switch>
					</template>
				</el-table-column>
								<el-table-column prop="createAt" label="创建时间" width="100">
				</el-table-column>
				<el-table-column label="操作" fixed='right' width="160">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" @click="updates(scope.row)">用户详情
						</el-button>
						<el-button :disabled="!isAuth('userList:delete')" size="mini" type="danger"
							@click="deleteuser(scope.row)">
							删除用户
						</el-button>
					</template>
				</el-table-column>
			</el-table>
						<div class="userlist-pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
				</el-pagination>
			</div>
			</div>
		</el-tab-pane>
		</el-tabs>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				openValue: 'true',
				closeValue: 'false',
				state: 'false',
				size: 10,
				page: 1,
				phone: '',
				nickName: '',
				relationId: '',
				nickNam: '',
				platform: 'all',
				isRelation: -1,
				value: '',
				grade: '',
				name: '',
				userData: [],
				activeName: 'first',
				tableDataLoading: true,
				tableData: [],
				platforms: [{
					value: 'all',
					label: '全部'
				}, {
					value: 'wap',
					label: '网站'
				}, {
					value: 'app',
					label: 'APP'
				}, {
					value: 'weixin',
					label: '微信公众号'
				}, {
					value: 'mp',
					label: '微信小程序'
				}],
				isInvitation:'',
				invitation:'',
				info: {
					stockDate: this.getNowTime(), //日期
				},
				info2: {
					stockDate2: this.getNowTime2(), //日期
				},
				startTime: '',
				endTime: '',
			}
		},
		methods: {
			//处理默认选中当前日期
			getNowTime() {
				var now = new Date()
				var year = now.getFullYear() //得到年份
				var month = now.getMonth() //得到月份
				var date = now.getDate() //得到日期
				month = month + 1
				month = month.toString().padStart(2, '0')
				date = date.toString().padStart(2, '0')
				var defaultDate = `${year}-${month}-${date}`
				return defaultDate
				this.$set(this.info, 'stockDate', defaultDate)
			},
			//处理默认选中当前日期
			getNowTime2() {
				var now = new Date()
				var year = now.getFullYear() //得到年份
				var month = now.getMonth() - now.getMonth() //得到月份
				var date = now.getDate() - now.getDate() + 1 //得到日期
				month = month + 1
				month = month.toString().padStart(2, '0')
				date = date.toString().padStart(2, '0')
				var defaultDate = `${year}-${month}-${date}`
				return defaultDate
				this.$set(this.info, 'stockDate', defaultDate)
			},
			// 邀请人跳转详情页
			colonelClick(relationId) {
				this.$http({
					url: this.$http.adornUrl2('/user/relationId'),
					method: 'get',
					params: this.$http.adornParams({
						'relationId': relationId,
					})
				}).then(({
					data
				}) => {
					let returnData = data.data
					let id = returnData.id
					this.$router.push({
						path: '/userDetail',
						query: {
							userId: id
						}
					})
				})
			},
			// 修改等级
			addition(row) {
				let userId = row.id
				let grade = row.grade
				this.$confirm(`确定要修改等级吗?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2('/user/updateGrades'),
						method: 'get',
						params: this.$http.adornParams({
							'userId': userId,
							'grade': grade
						})
					}).then(({
						data
					}) => {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					})
				}).catch(() => {})
			},
			// 修改备注
			remark(row) {
				let userId = row.id
				let name = row.name
				this.$confirm(`确定要修改备注吗?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2('/user/updateName'),
						method: 'get',
						params: this.$http.adornParams({
							'userId': userId,
							'name': name
						})
					}).then(({
						data
					}) => {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					})
				}).catch(() => {})
			},
			// 状态
			change(val, id) {
				this.$http({
					url: this.$http.adornUrl2(`user/updateState/${id}`),
					method: 'post',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					this.$message({
						message: '操作成功',
						type: 'success',
						duration: 1500,
						onClose: () => {
							this.dataSelect()
						}
					})
				})
			},
			// 详情跳转
			updates(row) {
				this.$router.push({
					path: '/userDetail',
					query: {
						userId: row.id
					}
				})
			},
			handleSizeChange(val) {
				this.size = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			handleClick(tab, event) {
				this.page = 1
				this.size = 10
				this.isRelation = -1
				this.dataSelect()
			},
			// select自动选择
			selectTrigger() {
				this.dataSelect()
			},
			// 查询
			select() {
				this.page = 1
				this.size = 10
				this.isRelation = -1
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.platform = 'all'
				this.phone = ''
				this.isRelation = -1
				this.nickName = ''
				this.startTime = ''
				this.endTime = ''
				this.isInvitation = ''
				this.invitation = ''
				this.dataSelect()
			},
			// 刷新
			refresh() {
				this.page = 1
				this.size = 10
				this.isRelation = -1
				this.dataSelect()
			},
			//删除用户
			deleteuser(row) {
				let delid = row.id
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2(`/user/deleteByUserId/?userId=${delid}`),
						method: 'post',
						data: this.$http.adornData({})
					}).then(({
						data
					}) => {
						this.$message({
							message: '删除成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.name = ''
								this.dataSelect()
							}
						})
					})
				}).catch(() => {})
			},
			// 获取数据列表
			dataSelect() {
				let phone = -1
				if (this.phone) {
					phone = this.phone
				}
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2(`/user/userList/${this.page-1}/${this.size}`),
					method: 'get',
					params: this.$http.adornParams({
						'phone': phone,
						'platform': this.platform,
						'isRelation': this.isRelation,
						'isTuan': -1,
						'nickName': this.nickName,
						'isAgency': 0,
						'startTime': this.startTime,
						'endTime': this.endTime,
						'relationId':this.isInvitation,
						'invitation':this.invitation,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.tableData = returnData
				})
			},
		},
		mounted() {
			this.dataSelect()
		}
	}
</script>

<style scoped="scoped">
.userlist-page {
	padding: 0;
}

.userlist-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.userlist-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.userlist-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.userlist-tabs {
	margin-bottom: 0;
}

.userlist-tabs >>> .el-tabs__header {
	margin-bottom: 12px;
}

.userlist-tabs >>> .el-tabs__item.is-active {
	color: #FE580D;
}

.userlist-tabs >>> .el-tabs__active-bar {
	background-color: #FE580D;
}

.userlist-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.userlist-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: flex-end;
	gap: 12px;
}

.userlist-filter__fields {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	flex: 1;
	min-width: 0;
}

.userlist-filter__item {
	display: flex;
	align-items: center;
	gap: 8px;
}

.userlist-filter__label {
	flex-shrink: 0;
	font-size: 13px;
	color: #606266;
	white-space: nowrap;
}

.userlist-filter__input {
	width: 150px;
}

.userlist-filter__date {
	width: 160px;
}

.userlist-filter__actions {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
	flex-shrink: 0;
}

.userlist-table-card {
	margin-bottom: 0;
}

.userlist-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.userlist-table >>> .el-table__body td {
	background: #ffffff;
}

.userlist-pagination {
	text-align: center;
	margin-top: 12px;
}

.userlist-table-card .el-button+.el-button {
	margin-left: 0;
	margin-top: 5px;
}

@media (max-width: 768px) {
	.userlist-filter__body {
		flex-direction: column;
		align-items: stretch;
	}

	.userlist-filter__fields {
		flex-direction: column;
	}

	.userlist-filter__item {
		flex-direction: column;
		align-items: flex-start;
	}

	.userlist-filter__input,
	.userlist-filter__date {
		width: 100%;
	}

	.userlist-filter__actions {
		width: 100%;
	}
}
</style>
