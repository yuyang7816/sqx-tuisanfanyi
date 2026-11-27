<template>
	<div class="nf-page expresslist-page">
		<!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
		<div class="nf-page-hero expresslist-hero">
			<span class="expresslist-hero__badge">订单管理</span>
			<h2 class="expresslist-hero__title">快递列表</h2>
			<p class="expresslist-hero__desc">管理快递公司信息，支持添加、修改与删除快递配置</p>
		</div>

		<!-- 快捷操作白卡 -->
		<div class="nf-filter-card expresslist-filter">
			<div class="expresslist-filter__head">快捷操作</div>
			<div class="expresslist-filter__body">
				<div class="expresslist-filter__actions">
					<el-button size="small" type="primary" icon="document" @click="dataSelect">刷新</el-button>
					<el-button size="small" type="primary" icon="document" :disabled="!isAuth('expressList:add')"
						@click="addNotice">添加</el-button>
				</div>
			</div>
		</div>

		<!-- 表格白卡 -->
		<div class="nf-table-card expresslist-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData" class="expresslist-table">
				<el-table-column fixed prop="memberId" label="编号" width="50">
				</el-table-column>
				<el-table-column prop="memberImg" label="图片">
					<template slot-scope="scope">
						<img :src="scope.row.memberImg" width="60" height="60" class="expresslist-table__img" />
					</template>
				</el-table-column>
				<el-table-column prop="memberName" label="名称">
				</el-table-column>
				<el-table-column prop="sort" label="排序">
				</el-table-column>
				<el-table-column label="操作" width="180">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('expressList:update')"
							@click="amendBanner(scope.$index, scope.row)">修改
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('expressList:delete')"
							@click="deletes(scope.row)">删除
						</el-button>
					</template>
				</el-table-column>
			</el-table>
		</div>

		<!-- <div style="text-align: center;margin-top: 10px;">
			<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
				:page-sizes="[10, 20, 30, 40]" :page-size="limit" :current-page="page"
				layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
			</el-pagination>
		</div> -->
		<el-dialog :title="title" :visible.sync="dialogFormVisible" center>
			<div style="margin-bottom: 10px;display: flex;">
				<span style="width: 200px;display: inline-block;text-align: right;">图片：</span>
				<div
					style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
					<el-upload class="avatar-uploader" v-model="memberImg"
						:action="$http.adornUrl2('/alioss/upload')" :show-file-list="false"
						:on-success="handleAvatarSuccess">
						<img v-if="memberImg" :src="memberImg" class="avatar"
							style="border-radius: 6px;width: 148px;height: 148px;" />
						<i v-else class="el-icon-plus avatar-uploader-icon"></i>
					</el-upload>
				</div>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">名称：</span>
				<el-input style="width:50%;" v-model="memberName" placeholder="请输入名称"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">排序：</span>
				<el-input style="width:50%;" v-model="sort" placeholder="请输入排序"
					onkeyup="value=value.replace(/^(0+)|[^\d]+/g,'')"></el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="addNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				page: 1,
				limit: 10,
				tableDataLoading: true,
				dialogFormVisible: false,
				tableData: [],
				memberName: '',
				memberImg: '',
				memberId: '',
				sort: '',
				title: '添加',
			}
		},
		methods: {
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/member/selectMemberList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit
					})
				}).then(({
					data
				}) => {
					if (data && data.status === 0) {
						console.log('会员列表', data)
						this.tableDataLoading = false
						let returnData = data.data;
						this.tableData = returnData;
					}

				})
			},
			//上传成功
			handleAvatarSuccess(file) {
				this.memberImg = file.data
			},
			addNotice() {
				this.memberImg = ''
				this.memberId = ''
				this.memberName = ''
				this.sort = ''
				this.title = '添加'
				this.dialogFormVisible = true
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			handleSizeChange(val) {
				this.limit = val
				this.dataSelect()
			},
			// 添加banner图
			addNoticeTo() {
				if (this.memberImg == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请上传图片',
						type: 'warning'
					});
					return
				}
				if (this.memberName == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入名称',
						type: 'warning'
					});
					return
				}
				// this.classify = 1
				// if (this.title == '添加') {
				// 	var url = 'member/insertMember'
				// } else {
				// 	var url = 'member/updateMember'
				// }
				this.$http({
					url: this.$http.adornUrl2('/member/saveMember'),
					method: 'post',
					data: this.$http.adornData({
						'memberImg': this.memberImg,
						'memberId': this.memberId,
						'memberName': this.memberName,
						'sort': this.sort,
					})
				}).then(({
					data
				}) => {
					this.dialogFormVisible = false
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
			// 修改
			amendBanner(index, rows, a) {
				if (a == 1) {
					this.pl = 1
				} else {
					this.pl = 0
				}
				this.dialogFormVisible = true
				this.id = rows.id
				this.memberImg = rows.memberImg
				this.memberId = rows.memberId
				this.sort = rows.sort
				this.memberName = rows.memberName
				this.title = '修改'
			},
			// 修改
			amendNoticeTo() {
				this.$http({
					url: this.$http.adornUrl2(
						`?memberId=${this.memberId}&memberImg=${this.memberImg}&sort=${this.sort}&memberName=${this.memberName}`
						),
					method: 'post',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					this.dialogFormVisible = false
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
			//删除一级
			deletes(row) {
				let delid = row.memberId
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2(`/member/deleteMember?memberId=${delid}`),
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
								this.dataSelect()
							}
						})
					})
				}).catch(() => {})
			},
		},
		mounted() {
			this.dataSelect()
		}
	}
</script>

<style scoped="scoped">
.expresslist-page {
	padding: 0;
}

.expresslist-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.expresslist-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.expresslist-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.expresslist-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.expresslist-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: flex-end;
	gap: 12px;
}

.expresslist-filter__actions {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
}

.expresslist-table-card {
	margin-bottom: 0;
}

.expresslist-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.expresslist-table >>> .el-table__body td {
	background: #ffffff;
}

.expresslist-table__img {
	border-radius: 4px;
	object-fit: cover;
}
</style>
