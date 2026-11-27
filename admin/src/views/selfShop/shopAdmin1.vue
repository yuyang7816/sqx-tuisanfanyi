<template>
	<div class="nf-page shopadmin1-page">
		<!-- hero：返回 + badge + 标题 + 说明 + 底 Brand 细条 -->
		<div class="nf-page-hero shopadmin1-hero">
			<a href="#" class="shopadmin1-hero__back" @click.prevent="prev">
				<icon-svg name="jiantou" class="shopadmin1-hero__back-icon"></icon-svg>
				返回
			</a>
			<span class="shopadmin1-hero__badge">自营商城</span>
			<h2 class="shopadmin1-hero__title">商品列表</h2>
			<p class="shopadmin1-hero__desc">查看与管理商品信息，支持按标题、类型与状态筛选，发布、修改与上下架操作</p>
		</div>

		<!-- 筛选白卡 -->
		<div class="nf-filter-card shopadmin1-filter">
			<div class="shopadmin1-filter__head">筛选条件</div>
			<div class="shopadmin1-filter__body">
				<div class="shopadmin1-filter__fields">
					<div class="shopadmin1-filter__item">
						<span class="shopadmin1-filter__label">商品标题</span>
						<el-input class="shopadmin1-filter__input" @keydown.enter.native="select" clearable
							placeholder="请输入商品标题" v-model="title"></el-input>
					</div>
					<div class="shopadmin1-filter__item">
						<span class="shopadmin1-filter__label">商品类型</span>
						<el-cascader class="shopadmin1-filter__cascader" v-model="value" :options="classDatas"
							:show-all-levels="false" :change-on-select="true"
							:props="{ expandTrigger: 'hover' }" @change="handleChange">
						</el-cascader>
					</div>
					<div class="shopadmin1-filter__item">
						<span class="shopadmin1-filter__label">商品状态</span>
						<el-select v-model="status" placeholder="请选择商品状态" class="shopadmin1-filter__select"
							@change="select(status)">
							<el-option v-for="item in statusmain" :key="item.value" :label="item.label"
								:value="item.value">
							</el-option>
						</el-select>
					</div>
				</div>
				<div class="shopadmin1-filter__actions">
					<el-button size="small" type="primary" icon="document" @click="select">查询</el-button>
					<el-button size="small" type="primary" icon="document" @click="cleans">重置</el-button>
					<el-button size="small" type="primary" icon="document" :disabled="!isAuth('shopAdmin:add')"
						@click="addShop">发布商品</el-button>
					<el-button size="small" type="primary" icon="document" @click="refresh">刷新</el-button>
				</div>
			</div>
		</div>

		<!-- 表格白卡 -->
		<div class="nf-table-card shopadmin1-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.content" class="shopadmin1-table">
				<el-table-column fixed prop="id" label="编号" width="80">
				</el-table-column>
				<el-table-column fixed prop="coverImg" label="商品图片">
					<template slot-scope="scope">
						<img :src="scope.row.coverImg" alt="" width="60" height="60" class="shopadmin1-table__img">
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
				<el-table-column prop="originalPrice" label="商品原价">
					<template slot-scope="scope">
						<span class="shopadmin1-table__price">{{scope.row.originalPrice | numFilter}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="price" label="商品价格">
					<template slot-scope="scope">
						<span class="shopadmin1-table__price">{{scope.row.price | numFilter}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="sales" label="商品销量">
				</el-table-column>
				<el-table-column prop="buyReason" label="必买理由" width="200">
				</el-table-column>
				<el-table-column label="精选好物" width="120">
					<template slot-scope="scope">
						<span v-if="scope.row.isSelect == 0">否</span>
						<span v-if="scope.row.isSelect == 1">是</span>
					</template>
				</el-table-column>
				<el-table-column label="首页商品" width="120">
					<template slot-scope="scope">
						<span v-if="scope.row.homeGoods== 0">否</span>
						<span v-if="scope.row.homeGoods == 1">是</span>
					</template>
				</el-table-column>
				<el-table-column label="每日推荐" width="120">
					<template slot-scope="scope">
						<span v-if="scope.row.isRecommend== 0">否</span>
						<span v-if="scope.row.isRecommend == 1">是</span>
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
						<el-switch v-model="scope.row.status" @change="change(scope.row.id)"
							:active-value="openValue" :inactive-value="closeValue" active-color="#FE580D"
							inactive-color="#ff4949">
						</el-switch>
					</template>
				</el-table-column>
				<el-table-column prop="status" label="商品状态" fixed="right">
					<template slot-scope="scope">
						<span class="shopadmin1-table__status" v-if="scope.row.status === 1 ">上架</span>
						<span class="shopadmin1-table__status" v-if="scope.row.status === 2 ">下架</span>
					</template>
				</el-table-column>
				<el-table-column fixed="right" label="操作" width="180">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" @click="discuss(scope.$index, scope.row)">商品评价
						</el-button>
						<el-button size="mini" type="primary" :disabled="!isAuth('shopAdmin:update')"
							@click="shopUpdates(scope.$index, scope.row)">修改
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="shopadmin1-pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="totalnum">
				</el-pagination>
			</div>
		</div>
	</div>
</template>

<script>
	export default {
	    data() {
	      return {
				size:10,
				// page:1,
				pagelist:[],
				openValue: 1,
				closeValue: 2,
				id:'',
				img:'',
				title:'',
				type:'',
				typeId:'',
				readonly:true,
				merchants:'',
				price:'',
				memberPrice:'',
				originalPrice:'',
				sales:'',
				status:0,
				status2:'',
				descrition:'',
				totalnum:0,
				imgUrl:'',
				linkUrl:'',
				value:[],
				classDatas:[],
				form1:{
					id:'',
					title:'',
					img:'',
					typeId:'',
					merchants:'',
					price:'',
					memberPrice:'',
					status:'',
					sales:'',
					descrition:'',
					originalPrice:'',
					createAt:''
				},
				statusmain:[
					{
						value:0,
						label:'全部'
					},
					{
						value:1,
						label:'上架'
					},
					{
						value:2,
						label:'下架'
					}
				],
				statusmain2:[
					{
						value:1,
						label:'上架'
					},
					{
						value:2,
						label:'下架'
					}
				],
				formLabelWidth:'200px',
				tableDataLoading:false,
				dialogFormVisible2:false,
				dialogFormVisible3:false,
				typeDatas:[],
				advertData:[],
				tableData:[],
			}
		},
		filters: {
		  numFilter (value) {
		    let realVal = ''
		    if (!isNaN(value) && value!== '') {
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
		    for(let val of this.pagelist) {
		      if(val.router == "shopAdmin") {
		        page = val.page;
		      }
		    }
			return page;
		  }
		},
		methods: {
			// 上下架
			change (id) {
			  this.$http({
			    url: this.$http.adornUrl2('/goods/updateStatus'),
			    method: 'get',
			    params: this.$http.adornParams({
					'goodsId':id
				})
			  }).then(({data}) => {
			    this.$message({
			      message: '操作成功',
			      type: 'success',
			      duration: 1500,
			    })
			  })
			},
			// 刷新
			refresh(){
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
				for(let item of this.pagelist) {
				  if(item.router == "shopAdmin") {
				    item.page = val;
				  }
				}
				this.$store.commit("common/updataPage", this.pagelist);
				this.shopSelect()
			},
			//搜索
			select(){
				// this.page = 1
				for(let item of this.pagelist) {
				  if(item.router == "shopAdmin") {
				    item.page = 1;
				  }
				}
				this.$store.commit("common/updataPage", this.pagelist);
				this.size = 10
			  this.shopSelect()
			},
			// 重置
			cleans(){
				this.title = ''
				this.status = 0
				this.typeId = ''
				this.value = []
				this.shopSelect()
			},
			//发布商品
			addShop(){
				this.$router.push({path: '/shopPublish'})
			},
			// 修改商品
			shopUpdates(index,rows){
				this.$router.push({path: '/shopAmend', query: {id: rows.id}});
			},
			  // 商品评价跳转
			  discuss(index,rows){
				this.$router.push({path: '/discuss', query: {goodsId: rows.id}});
			  },
			// 删除商品
			shopdeletes(row){
				this.$confirm(`确定删除此条信息?`, '提示', {
				  confirmButtonText: '确定',
				  cancelButtonText: '取消',
				  type: 'warning'
				}).then(() => {
				  this.$http({
				    url: this.$http.adornUrl2('/goods/delete'),
				    method: 'get',
				    params: this.$http.adornParams({
						'id':row.id
				    })
				  }).then(({data}) => {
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
			shopSelect () {
			  let page = this.page-1
			  this.tableDataLoading = true
			  this.$http({
				url: this.$http.adornUrl2('/goods/list'),
				method: 'get',
				params: this.$http.adornParams({
					'page':page,
					'size':this.size,
					'title':this.title,
					'type':this.typeId,
					'status':this.status
				})
			  }).then(({data}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tableData = returnData
					this.totalnum = returnData.totalElements
			  })
			},
			// 商品分类
			dataSelect () {
			  this.tableDataLoading = true
			  this.$http({
				url: this.$http.adornUrl2('/goodsType/result'),
				method: 'get',
				params: this.$http.adornParams({
				})
			  }).then(({data}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.classDatas = returnData
			  })
			},
			// 返回上一级
			prev() {
				this.$router.back()
			},
		},
		mounted() {
			this.title = this.$route.query.title
			console.log('标题：',this.title)
			this.shopSelect()
			this.dataSelect()
		},
		watch: {
		  '$route':'title',
		  '$route':'shopSelect'
		}
	  };
</script>

<style scoped="scoped">
.shopadmin1-page {
	padding: 0;
	overflow-x: hidden;
}

.shopadmin1-hero__back {
	display: inline-flex;
	align-items: center;
	gap: 4px;
	font-size: 13px;
	color: #606266;
	text-decoration: none;
	margin-bottom: 10px;
	transition: color 0.2s;
}

.shopadmin1-hero__back:hover {
	color: #FE580D;
}

.shopadmin1-hero__back-icon {
	width: 1.2em;
	height: 1.2em;
}

.shopadmin1-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.shopadmin1-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.shopadmin1-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.shopadmin1-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.shopadmin1-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: flex-end;
	gap: 12px;
}

.shopadmin1-filter__fields {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	flex: 1;
	min-width: 0;
}

.shopadmin1-filter__item {
	display: flex;
	align-items: center;
	gap: 8px;
}

.shopadmin1-filter__label {
	flex-shrink: 0;
	font-size: 13px;
	color: #606266;
	white-space: nowrap;
}

.shopadmin1-filter__select,
.shopadmin1-filter__cascader {
	width: 150px;
}

.shopadmin1-filter__input {
	width: 150px;
}

.shopadmin1-filter__actions {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
	flex-shrink: 0;
}

.shopadmin1-table-card {
	margin-bottom: 0;
}

.shopadmin1-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.shopadmin1-table >>> .el-table__body td {
	background: #ffffff;
}

.shopadmin1-table__img {
	border-radius: 6px;
	object-fit: cover;
}

.shopadmin1-table__price {
	color: #f56c6c;
}

.shopadmin1-table__status {
	color: #FE580D;
	cursor: pointer;
}

.shopadmin1-pagination {
	text-align: center;
	margin-top: 12px;
}

@media (max-width: 768px) {
	.shopadmin1-filter__body {
		flex-direction: column;
		align-items: stretch;
	}

	.shopadmin1-filter__fields {
		flex-direction: column;
	}

	.shopadmin1-filter__item {
		flex-direction: column;
		align-items: flex-start;
	}

	.shopadmin1-filter__select,
	.shopadmin1-filter__cascader,
	.shopadmin1-filter__input {
		width: 100%;
	}

	.shopadmin1-filter__actions {
		width: 100%;
	}
}
</style>
