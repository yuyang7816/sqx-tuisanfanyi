<template>
	<div class="nf-page shopadmin-page">
		<!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
		<div class="nf-page-hero shopadmin-hero">
			<span class="shopadmin-hero__badge">自营商城</span>
			<h2 class="shopadmin-hero__title">商品管理</h2>
			<p class="shopadmin-hero__desc">管理自营商城商品信息，支持按标题、类型与状态筛选，发布、修改、上下架与批量操作</p>
		</div>

		<!-- 筛选白卡 -->
		<div class="nf-filter-card shopadmin-filter">
			<div class="shopadmin-filter__head">筛选条件</div>
			<div class="shopadmin-filter__body">
				<div class="shopadmin-filter__fields">
					<div class="shopadmin-filter__item">
						<span class="shopadmin-filter__label">商品标题</span>
						<el-input class="shopadmin-filter__input" @keydown.enter.native="select" clearable
							placeholder="请输入商品标题" v-model="title"></el-input>
					</div>
					<div class="shopadmin-filter__item">
						<span class="shopadmin-filter__label">商品类型</span>
						<el-select v-model="typeId" filterable :remote-method="remoteMethod" :loading="loading"
							placeholder="请选择商品类型" class="shopadmin-filter__select" @change="select(typeId)">
							<el-option v-for="item in classDatas" :key="item.value" :label="item.label"
								:value="item.value">
							</el-option>
						</el-select>
					</div>
					<div class="shopadmin-filter__item">
						<span class="shopadmin-filter__label">商品状态</span>
						<el-select v-model="status" placeholder="请选择商品状态" class="shopadmin-filter__select"
							@change="select(status)">
							<el-option v-for="item in statusmain" :key="item.value" :label="item.label"
								:value="item.value">
							</el-option>
						</el-select>
					</div>
				</div>
				<div class="shopadmin-filter__actions">
					<el-button size="small" type="primary" icon="document" @click="select">查询</el-button>
					<el-button size="small" type="primary" icon="document" @click="cleans">重置</el-button>
					<el-button size="small" type="primary" icon="document" :disabled="!isAuth('shopAdmin:add')"
						@click="addShop">发布商品</el-button>
					<el-button size="small" type="primary" icon="document" @click="refresh">刷新</el-button>
					<el-button size="small" type="primary" icon="document" @click="transferClcik()"
						:disabled="checkBoxData.length <= 0 || !isAuth('financeList:accounts')">批量上下架</el-button>
				</div>
			</div>
		</div>

		<!-- 表格白卡 -->
		<div class="nf-table-card shopadmin-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.content" @selection-change="changeFun"
				class="shopadmin-table">
				<el-table-column type="selection">
				</el-table-column>
				<el-table-column fixed prop="id" label="编号" width="80">
				</el-table-column>
				<el-table-column fixed prop="coverImg" label="商品图片">
					<template slot-scope="scope">
						<img :src="scope.row.coverImg" alt="" width="60" height="60" class="shopadmin-table__img">
					</template>
				</el-table-column>
				<el-table-column prop="type" label="商品类型">
					<template slot-scope="scope">
						<span v-if="scope.row.type == null ">无数据</span>
						<span v-else>{{scope.row.type.name}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="title" label="商品标题" width="200">
				</el-table-column>
				<el-table-column prop="price" label="商品价格">
					<template slot-scope="scope">
						<span class="shopadmin-table__price">{{scope.row.price | numFilter}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="sales" label="商品销量">
				</el-table-column>
				<el-table-column prop="buyReason" label="必买理由" width="200">
				</el-table-column>
				<el-table-column label="首页商品" width="120">
					<template slot-scope="scope">
						<span v-if="scope.row.homeGoods== 0">否</span>
						<span v-if="scope.row.homeGoods == 1">是</span>
					</template>
				</el-table-column>
				<el-table-column label="推三返一" width="100">
					<template slot-scope="scope">
						<span>{{ scope.row.isTsfy == 1 ? '参与' : '否' }}</span>
					</template>
				</el-table-column>
				<el-table-column label="是否需要发货" width="150">
					<template slot-scope="scope">
						<span v-if="scope.row.isExpress == 1">普通商品需要发货</span>
						<span v-if="scope.row.isExpress== 2">虚拟商品无需发货</span>
						<span v-if="scope.row.isExpress == 3">门店核销无需发货</span>
					</template>
				</el-table-column>
				<el-table-column prop="createAt" label="创建时间" width="160">
				</el-table-column>
				<el-table-column fixed='right' label="上下架">
					<template slot-scope="scope">
						<el-switch v-model="scope.row.status" @change="change(scope.row.id)" :active-value="openValue"
							:inactive-value="closeValue" active-color="#FE580D" inactive-color="#ff4949">
						</el-switch>
					</template>
				</el-table-column>
				<el-table-column prop="status" label="商品状态" fixed="right">
					<template slot-scope="scope">
						<span class="shopadmin-table__status" v-if="scope.row.status === 1 ">上架</span>
						<span class="shopadmin-table__status" v-if="scope.row.status === 2 ">下架</span>
					</template>
				</el-table-column>
				<el-table-column fixed="right" label="操作" width="180">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" @click="discuss(scope.$index, scope.row)"
							style="margin: 5px;">商品评价
						</el-button>
						<el-button size="mini" type="primary" :disabled="!isAuth('shopAdmin:update')"
							@click="shopUpdates(scope.$index, scope.row)" style="margin: 5px;">修改
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('shopAdmin:delete')"
							@click="shopdeletes(scope.row)" style="margin: 5px;">删除
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="shopadmin-pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="totalnum">
				</el-pagination>
			</div>
		</div>

		<!-- 批量上下架 -->
		<el-dialog title="批量上下架" :visible.sync="dialogFormVisible3" center>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">操作：</span>
				<el-radio-group v-model="statusT">
					<el-radio :label="1">上架</el-radio>
					<el-radio :label="2">下架</el-radio>
				</el-radio-group>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible3 = false">取 消</el-button>
				<el-button type="primary" @click="addmissionNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				size: 10,
				// page:1,
				pagelist: [],
				openValue: 1,
				closeValue: 2,
				id: '',
				img: '',
				title: '',
				type: '',
				typeId: '',
				readonly: true,
				merchants: '',
				price: '',
				memberPrice: '',
				originalPrice: '',
				sales: '',
				status: 0,
				status2: '',
				descrition: '',
				totalnum: 0,
				imgUrl: '',
				linkUrl: '',
				value: [],
				classDatas: [],
				form1: {
					id: '',
					title: '',
					img: '',
					typeId: '',
					merchants: '',
					price: '',
					memberPrice: '',
					status: '',
					sales: '',
					descrition: '',
					originalPrice: '',
					createAt: ''
				},
				statusmain: [{
						value: 0,
						label: '全部'
					},
					{
						value: 1,
						label: '上架'
					},
					{
						value: 2,
						label: '下架'
					}
				],
				statusmain2: [{
						value: 1,
						label: '上架'
					},
					{
						value: 2,
						label: '下架'
					}
				],
				formLabelWidth: '200px',
				tableDataLoading: false,
				dialogFormVisible2: false,
				dialogFormVisible3: false,
				typeDatas: [],
				advertData: [],
				tableData: [],
				loading: false,
				list: [],
				checkBoxData: [], //多选框选择的值
				statusT:'',
			}
		},
		filters: {
			numFilter(value) {
				let realVal = ''
				if (!isNaN(value) && value !== '') {
					// 截取当前数据到小数点后三位
					let tempVal = parseFloat(value).toFixed(3)
					realVal = tempVal.substring(0, tempVal.length - 1)
				} else {
					realVal = '--'
				}
				return realVal
			}
		},
		computed: {
			page() {
				this.pagelist = this.$store.state.common.pagelist;
				var page = 1;
				for (let val of this.pagelist) {
					if (val.router == "shopAdmin") {
						page = val.page;
					}
				}
				return page;
			}
		},
		methods: {
			// 上下架
			change(id) {
				this.$http({
					url: this.$http.adornUrl2('/goods/updateStatus'),
					method: 'get',
					params: this.$http.adornParams({
						'goodsId': id
					})
				}).then(({
					data
				}) => {
					this.$message({
						message: '操作成功',
						type: 'success',
						duration: 1500,
					})
				})
			},
			// 刷新
			refresh() {
				this.shopSelect()
			},
			handleChange(value) {
				this.value.forEach(element => {
					this.typeId = element;
				});
			},

			handleAvatarSuccess(file) {
				this.img = file.data;
			},
			handleAvatarSuccess2(file) {
				this.form1.img = file.data;
			},
			handleSizeChange(val) {
				this.size = val;
				this.shopSelect()
			},
			handleCurrentChange(val) {
				// this.page = val;
				for (let item of this.pagelist) {
					if (item.router == "shopAdmin") {
						item.page = val;
					}
				}
				this.$store.commit("common/updataPage", this.pagelist);
				this.shopSelect()
			},
			//搜索
			select() {
				// this.page = 1
				for (let item of this.pagelist) {
					if (item.router == "shopAdmin") {
						item.page = 1;
					}
				}
				this.$store.commit("common/updataPage", this.pagelist);
				this.size = 10
				this.shopSelect()
			},
			// 重置
			cleans() {
				this.title = ''
				this.status = 0
				this.typeId = ''
				this.value = []
				this.shopSelect()
			},
			//发布商品
			addShop() {
				this.$router.push({
					path: '/shopPublish'
				})
			},
			// 修改商品
			shopUpdates(index, rows) {
				this.$router.push({
					path: '/shopAmend',
					query: {
						id: rows.id
					}
				});
			},
			// 商品评价跳转
			discuss(index, rows) {
				this.$router.push({
					path: '/discuss',
					query: {
						goodsId: rows.id
					}
				});
			},
			// 删除商品
			shopdeletes(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2('/goods/delete'),
						method: 'get',
						params: this.$http.adornParams({
							'id': row.id
						})
					}).then(({
						data
					}) => {
						this.$message({
							message: '删除成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.shopSelect()
							}
						})
					})
				}).catch(() => {})
			},
			// 获取商品数据
			shopSelect() {
				let page = this.page - 1
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/goods/list'),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'size': this.size,
						'title': this.title,
						'type': this.typeId,
						'status': this.status
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tableData = returnData
					this.totalnum = returnData.totalElements
				})
			},
			// 商品分类
			dataSelect() {
				this.$http({
					url: this.$http.adornUrl2('/goodsType/result'),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					let returnData = data.data;
					this.classDatas = returnData
					this.list = this.classDatas
				})
			},
			remoteMethod(query) {
				console.log('query',query)
				if (query !== '') {
					this.loading = true;
					setTimeout(() => {
						this.loading = false;
						this.classDatas = this.list.filter(item => {
							return item.label.toLowerCase()
								.indexOf(query.toLowerCase()) > -1;
						});
					}, 200);
					
				} else {
					query = ''
					this.classDatas = this.list
				}
			},
			// 批量上下架
			transferClcik() {
				this.statusT = ''
				this.dialogFormVisible3 = true
				
			},
			// 多选
			changeFun(val) {
				this.checkBoxData = val
			},
			// 确认上下架
			addmissionNoticeTo(id){
				if (this.statusT == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择上下架',
						type: 'warning'
					});
					return
				}
				let _this = this
				var ids = id ? [id] : this.checkBoxData.map(item => {
					return item.id
				})
				console.log('this.ids',ids)
				
					_this.$http({
						url: _this.$http.adornUrl2('/goods/updateGoodsStatus'),
						method: 'post',
						params: _this.$http.adornParams({
							'goodsIds':ids.toString(),
							'status':this.statusT
						})
					}).then(({
						data
					}) => {
						if (data.status == 0) {
							this.dialogFormVisible3 = false
							_this.$message({
								title: '提示',
								duration: 1800,
								message: '操作成功',
								type: 'success',
								onClose: () => {
									this.shopSelect()
								}
							})
						}else{
							_this.$message({
								title: '提示',
								duration: 1800,
								message: data.msg,
								type: 'error'
							})
							return
						}
					})
			}
		},
		mounted() {
			this.title = this.$route.query.title
			console.log('标题：', this.title)
			this.shopSelect()
			this.dataSelect()
		},
		watch: {
			'$route': 'title',
			'$route': 'shopSelect'
		}
	};
</script>

<style scoped="scoped">
.shopadmin-page {
	padding: 0;
}

.shopadmin-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.shopadmin-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.shopadmin-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.shopadmin-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.shopadmin-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: flex-end;
	gap: 12px;
}

.shopadmin-filter__fields {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	flex: 1;
	min-width: 0;
}

.shopadmin-filter__item {
	display: flex;
	align-items: center;
	gap: 8px;
}

.shopadmin-filter__label {
	flex-shrink: 0;
	font-size: 13px;
	color: #606266;
	white-space: nowrap;
}

.shopadmin-filter__select {
	width: 200px;
}

.shopadmin-filter__input {
	width: 150px;
}

.shopadmin-filter__actions {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
	flex-shrink: 0;
}

.shopadmin-table-card {
	margin-bottom: 0;
}

.shopadmin-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.shopadmin-table >>> .el-table__body td {
	background: #ffffff;
}

.shopadmin-table__img {
	border-radius: 6px;
	object-fit: cover;
}

.shopadmin-table__price {
	color: #f56c6c;
}

.shopadmin-table__status {
	color: #FE580D;
	cursor: pointer;
}

.shopadmin-pagination {
	text-align: center;
	margin-top: 12px;
}

@media (max-width: 768px) {
	.shopadmin-filter__body {
		flex-direction: column;
		align-items: stretch;
	}

	.shopadmin-filter__fields {
		flex-direction: column;
	}

	.shopadmin-filter__item {
		flex-direction: column;
		align-items: flex-start;
	}

	.shopadmin-filter__select,
	.shopadmin-filter__input {
		width: 100%;
	}

	.shopadmin-filter__actions {
		width: 100%;
	}
}
</style>
