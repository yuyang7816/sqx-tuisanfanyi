<template>
	<div class="nf-page brandshop-page">
		<!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
		<div class="nf-page-hero brandshop-hero">
			<span class="brandshop-hero__badge">自营商城</span>
			<h2 class="brandshop-hero__title">配送方式</h2>
			<p class="brandshop-hero__desc">管理自营商品配送方式，支持添加、修改与删除配送方式名称及关键字</p>
		</div>

		<!-- 快捷操作白卡 -->
		<div class="nf-filter-card brandshop-filter">
			<div class="brandshop-filter__head">快捷操作</div>
			<div class="brandshop-filter__body">
				<div class="brandshop-filter__actions">
					<el-button size="small" type="primary" icon="document" @click="dataSelect">刷新</el-button>
					<el-button size="small" type="primary" icon="document" :disabled="!isAuth('brandShop:add')"
						@click="addNotice">添加配送方式</el-button>
				</div>
			</div>
		</div>

		<!-- 表格白卡 -->
		<div class="nf-table-card brandshop-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.content" class="brandshop-table">
				<el-table-column prop="brandId" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="brandName" label="配送方式名称">
				</el-table-column>
				<el-table-column prop="names" label="配送方式关键字">
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="180">
				</el-table-column>
				<el-table-column label="操作" width="150">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('brandShop:update')"
							@click="updates(scope.$index, scope.row)">修改
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('brandShop:delete')"
							@click="deletes(scope.row)">删除
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="brandshop-pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
				</el-pagination>
			</div>
		</div>

		<!-- 添加配送方式 -->
		<el-dialog title="添加配送方式" customClass="customWidth" :visible.sync="dialogFormVisible" center>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">配送方式名称：</span>
				<el-input style="width:50%;" v-model="brandName" placeholder="请输入配送方式名称"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span
					style="width: 200px;display: inline-block;text-align: right;position: relative;top: -75px;">配送方式关键字：</span>
				<el-input style="width:50%;" type="textarea" :rows="4" v-model="names" placeholder="请输入配送方式关键字">
				</el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="specificationTo()">确 定</el-button>
			</div>
		</el-dialog>
		<!-- 修改弹框 -->
		<el-dialog title="修改配送方式" :visible.sync="dialogFormVisible1" center>
			<el-form :model="form">
				<el-form-item label="配送方式名称：" :label-width="formLabelWidth">
					<el-input v-model="form.brandName" placeholder="请输入配送方式名称" style="width:65%;"></el-input>
				</el-form-item>
				<el-form-item label="配送方式关键字：" :label-width="formLabelWidth">
					<el-input v-model="form.names" type="textarea" :rows="4" placeholder="请输入配送方式关键字" style="width:65%;">
					</el-input>
				</el-form-item>
			</el-form>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible1 = false">取 消</el-button>
				<el-button type="primary" @click="amendNoticeTo()">确 定</el-button>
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
				brandId: '',
				brandName: '',
				names: '',
				form: {
					brandId: '',
					brandName: '',
					names: '',
					createTime: ''
				},
				formLabelWidth: '200px',
				tableDataLoading: false,
				dialogFormVisible1: false,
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
			// 添加配送方式弹框
			addNotice() {
				this.dialogFormVisible = true
			},
			// 添加配送方式
			specificationTo() {
				if (this.brandName == '') {
					this.$message({
						title: '提示',
						type: 'error',
						duration: 1800,
						message: '请输入配送方式名称',
						type: 'warning'
					});
					return
				}
				if (this.names == '') {
					this.$message({
						title: '提示',
						type: 'error',
						duration: 1800,
						message: '请输入配送方式关键字',
						type: 'warning'
					});
					return
				}
				this.$http({
					url: this.$http.adornUrl2('/selfGoodsBrand/save'),
					method: 'post',
					data: this.$http.adornData({
						'brandName': this.brandName,
						'names': this.names,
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
							this.brandName = ''
							this.names = ''
							this.dataSelect()
						}
					})
				})
			},
			// 修改配送方式弹框
			updates(index, rows) {
				this.dialogFormVisible1 = true;
				this.form.brandId = rows.brandId;
				this.form.brandName = rows.brandName;
				this.form.names = rows.names;
				this.form.createTime = rows.createTime;
			},
			// 修改配送方式
			amendNoticeTo() {
				this.$http({
					url: this.$http.adornUrl2('/selfGoodsBrand/update'),
					method: 'post',
					data: this.$http.adornData({
						'brandId': this.form.brandId,
						'brandName': this.form.brandName,
						'names': this.form.names,
						'createTime': this.form.createTime,
					})
				}).then(({
					data
				}) => {
					this.dialogFormVisible1 = false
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
			// 删除配送方式
			deletes(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2(`/selfGoodsBrand/delete?id=${row.brandId}`),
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
						}
					})
				}).catch(() => {})
			},
			// 获取地址数据
			dataSelect() {
				let page = this.page - 1
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/selfGoodsBrand/list'),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'size': this.size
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
.brandshop-page {
	padding: 0;
}

.brandshop-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.brandshop-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.brandshop-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.brandshop-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.brandshop-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: flex-end;
	gap: 12px;
}

.brandshop-filter__actions {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
}

.brandshop-table-card {
	margin-bottom: 0;
}

.brandshop-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.brandshop-table >>> .el-table__body td {
	background: #ffffff;
}

.brandshop-pagination {
	text-align: center;
	margin-top: 12px;
}
</style>
