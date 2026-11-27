<template>
	<div class="nf-page orderdetails-page">
		<!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
		<div class="nf-page-hero orderdetails-hero">
			<span class="orderdetails-hero__badge">订单管理</span>
			<h2 class="orderdetails-hero__title">订单详情</h2>
			<p class="orderdetails-hero__desc">查看订单信息、商品明细、收货地址、物流轨迹与用户评价</p>
		</div>

		<!-- 概要白卡 -->
		<div class="nf-filter-card orderdetails-summary">
			<div class="orderdetails-summary__head">订单概要</div>
			<div class="orderdetails-summary__body">
				<div class="orderdetails-summary__item">
					<span class="orderdetails-summary__label">订单号</span>
					<span class="orderdetails-summary__value">{{ tableData.orderNum || '—' }}</span>
				</div>
				<div class="orderdetails-summary__item">
					<span class="orderdetails-summary__label">订单状态</span>
					<span class="orderdetails-summary__value">
						<span v-if="tableData.status == 1">待付款</span>
						<span v-if="tableData.status == 2">待发货</span>
						<span v-if="tableData.status == 3">已发货</span>
						<span v-if="tableData.status == 4">已收货</span>
						<span v-if="tableData.status == 5">已取消</span>
						<span v-if="tableData.status == 6">退款中</span>
						<span v-if="tableData.status == 7">已退款</span>
						<span v-if="tableData.status == 8">已驳回</span>
												<span v-if="tableData.status == 10">已评价</span>
						<span v-if="tableData.status === 11">已同意退款待上传退款单号</span>
						<span v-if="tableData.status === 12">用户已上传单号待商家确认</span>
					</span>
				</div>
				<div class="orderdetails-summary__item">
					<span class="orderdetails-summary__label">订单类型</span>
					<span class="orderdetails-summary__value">
						<span v-if="tableData.orderType == 1">普通订单</span>
					</span>
				</div>
				<div class="orderdetails-summary__item">
					<span class="orderdetails-summary__label">创建时间</span>
					<span class="orderdetails-summary__value">{{ tableData.createAt || '—' }}</span>
				</div>
			</div>
		</div>

		<el-row :gutter="12" class="orderdetails-main">
			<el-col :span="15">
				<!-- 订单信息白卡 -->
				<div class="nf-table-card orderdetails-section">
					<div class="orderdetails-section__head">订单信息</div>
					<div class="orderdetails-section__body">
						<el-row class="orderdetails-row">
							<el-col :span="16">
								<span class="orderdetails-row__label">订单号:</span>
								<span class="orderdetails-row__value">{{ tableData.orderNum }}</span>
							</el-col>
							<el-col :span="8">
								<span class="orderdetails-row__label">订单备注:</span>
								<span class="orderdetails-row__value">{{ tableData.descrition ? tableData.descrition : '未填写' }}</span>
							</el-col>
						</el-row>
						<el-row class="orderdetails-row">
							<el-col :span="16">
								<span class="orderdetails-row__label">订单状态:</span>
								<span class="orderdetails-row__value">
									<span v-if="tableData.status == 1">待付款</span>
									<span v-if="tableData.status == 2">待发货</span>
									<span v-if="tableData.status == 3">已发货</span>
									<span v-if="tableData.status == 4">已收货</span>
									<span v-if="tableData.status == 5">已取消</span>
									<span v-if="tableData.status == 6">退款中</span>
									<span v-if="tableData.status == 7">已退款 (<span class="orderdetails-refund-reason">*原因：{{ tableData.refund }}</span>)</span>
									<span v-if="tableData.status == 8">已驳回</span>
																		<span v-if="tableData.status == 10">已评价</span>
									<span v-if="tableData.status === 11">已同意退款待上传退款单号</span>
									<span v-if="tableData.status === 12">用户已上传单号待商家确认</span>
								</span>
								<el-button size="mini" class="orderdetails-btn-text" type="primary" @click="chakanBtn()">查看</el-button>
							</el-col>
							<el-col :span="8">
								<span class="orderdetails-row__label">支付方式:</span>
								<span class="orderdetails-row__value">
									<span v-if="tableData.payWay === 1">微信</span>
									<span v-if="tableData.payWay === 2">微信公众号</span>
									<span v-if="tableData.payWay === 3">微信小程序</span>
									<span v-if="tableData.payWay === 4">app支付宝</span>
									<span v-if="tableData.payWay === 5">H5支付宝</span>
									<span v-if="tableData.payWay === 6">零钱</span>
																		<span v-if="tableData.payWay === null || tableData.payWay === ''">未支付</span>
								</span>
							</el-col>
						</el-row>
						<el-row class="orderdetails-row">
							<el-col :span="16">
								<span class="orderdetails-row__label">创建时间:</span>
								<span class="orderdetails-row__value">{{ tableData.createAt }}</span>
							</el-col>
							<el-col :span="8">
								<span class="orderdetails-row__label">付款时间:</span>
								<span class="orderdetails-row__value">{{ tableData.payTime ? tableData.payTime : '未付款' }}</span>
							</el-col>
						</el-row>
						<el-row class="orderdetails-row">
							<el-col :span="16">
								<span class="orderdetails-row__label">订单类型:</span>
								<span class="orderdetails-row__value">
									<span v-if="tableData.orderType == 1">普通订单</span>
								</span>
							</el-col>
						</el-row>
					</div>
				</div>

				<!-- 商品信息白卡 -->
				<div class="nf-table-card orderdetails-section">
					<div class="orderdetails-section__head">商品信息</div>
					<div class="orderdetails-goods-table">
						<div class="orderdetails-goods-table__head">
							<div class="orderdetails-goods-table__col orderdetails-goods-table__col--img">商品图片</div>
							<div class="orderdetails-goods-table__col orderdetails-goods-table__col--title">商品标题</div>
							<div class="orderdetails-goods-table__col">商品价格</div>
							<div class="orderdetails-goods-table__col">优惠券抵扣金额</div>
							<div class="orderdetails-goods-table__col">支付金额</div>
						</div>
						<div class="orderdetails-goods-table__row">
							<div class="orderdetails-goods-table__col orderdetails-goods-table__col--img">
								<img :src="tableData.img" alt="" class="orderdetails-goods-table__img">
							</div>
							<div class="orderdetails-goods-table__col orderdetails-goods-table__col--title">
								<span class="orderdetails-goods-table__title">{{ tableData.title }}</span>
								<div class="orderdetails-goods-table__spec">规格：{{ tableData.detailJson ? tableData.detailJson : '-' }}</div>
							</div>
							<div class="orderdetails-goods-table__col">￥{{ tableData.price }} x {{ tableData.number }}</div>
							<div class="orderdetails-goods-table__col">￥{{ tableData.couponMoney ? tableData.couponMoney : 0 }}</div>
							<div class="orderdetails-goods-table__col">￥{{ tableData.payMoney }}</div>
						</div>
					</div>
				</div>
			</el-col>

			<el-col :span="9">
				<!-- 收货信息白卡 -->
				<div class="nf-table-card orderdetails-section">
					<div class="orderdetails-section__head">收货信息</div>
					<div class="orderdetails-section__body">
						<el-row class="orderdetails-row">
							<el-col :span="14">
								<span class="orderdetails-row__label">收货人:</span>
								<span class="orderdetails-row__value">{{ tableData.consignee }}</span>
							</el-col>
							<el-col :span="10">
								<span class="orderdetails-row__label">手机号:</span>
								<span class="orderdetails-row__value">{{ tableData.mobile }}</span>
							</el-col>
						</el-row>
						<el-row class="orderdetails-row">
							<el-col :span="24">
								<span class="orderdetails-row__label">收货地址:</span>
								<span class="orderdetails-row__value">{{ tableData.provinces }}{{ tableData.city }}{{ tableData.district }}{{ tableData.detail }}</span>
								<el-button size="mini" v-if="tableData.status == 1 || tableData.status == 2" class="orderdetails-btn-text" type="primary" @click="updatesvideo()">修改</el-button>
							</el-col>
						</el-row>
					</div>
				</div>

				<!-- 物流信息白卡 -->
				<div class="nf-table-card orderdetails-section">
					<div class="orderdetails-section__head">物流信息</div>
					<div class="orderdetails-section__body">
						<template v-if="tableData.expressName || tableData.expressNumber">
							<el-row class="orderdetails-row">
								<el-col :span="12">
									<span class="orderdetails-row__label">物流公司:</span>
									<span class="orderdetails-row__value">{{ tableData.expressName }}</span>
								</el-col>
								<el-col :span="12">
									<span class="orderdetails-row__label">运单号:</span>
									<span class="orderdetails-express-link" @click="refresh">{{ tableData.expressNumber }}</span>
									<el-button size="mini" class="orderdetails-btn-text" type="primary" @click="updateexpress()">修改</el-button>
								</el-col>
							</el-row>
							<el-row class="orderdetails-row">
								<el-col :span="24">
									<el-button size="mini" type="primary" class="orderdetails-btn-text" icon="document" @click="refresh">查看物流信息</el-button>
								</el-col>
							</el-row>
						</template>
						<div v-else class="orderdetails-empty">暂无信息</div>
					</div>
				</div>

				<!-- 评价信息白卡 -->
				<div class="nf-table-card orderdetails-section">
					<div class="orderdetails-section__head">评价信息</div>
					<div class="orderdetails-section__body">
						<template v-if="discussData">
							<el-row class="orderdetails-row">
								<el-col :span="24">
									<span class="orderdetails-row__label">评价用户:</span>
									<span class="orderdetails-row__value">{{ discussData.userName }}</span>
								</el-col>
							</el-row>
							<el-row class="orderdetails-row">
								<el-col :span="24">
									<span class="orderdetails-row__label">用户图像:</span>
									<img :src="discussData.img" alt="" class="orderdetails-avatar">
								</el-col>
							</el-row>
							<el-row class="orderdetails-row">
								<el-col :span="24">
									<span class="orderdetails-row__label">评价内容:</span>
									<span class="orderdetails-row__value">{{ discussData.content }}</span>
								</el-col>
							</el-row>
							<el-row class="orderdetails-row">
								<el-col :span="24">
									<span class="orderdetails-row__label">评价时间:</span>
									<span class="orderdetails-row__value">{{ discussData.createTime }}</span>
								</el-col>
							</el-row>
						</template>
						<div v-else class="orderdetails-empty">暂无评价</div>
					</div>
				</div>
			</el-col>
		</el-row>

		<el-dialog title="物流信息" :visible.sync="dialogVisible" width="60%">
			<div class="block" v-if="wuliuDate.result">
				<el-steps direction="vertical" :active="1" :reverse="reverse">
					<el-step v-for="(activity, index) in wuliuDate.result.list" :key="index" :title="activity.time" :description="activity.status"></el-step>
				</el-steps>
			</div>
			<div class="block" v-else>
				暂无物流信息
			</div>
		</el-dialog>
		<el-dialog title="修改收货信息" :visible.sync="dialogVisibleDz" width="60%">
			<div class="orderdetails-dialog-row">
				<span class="orderdetails-dialog-row__label">收货人：</span>
				<el-input class="orderdetails-dialog-row__input" v-model="consignee" placeholder="请输入收货人"></el-input>
			</div>
			<div class="orderdetails-dialog-row">
				<span class="orderdetails-dialog-row__label">手机号：</span>
				<el-input class="orderdetails-dialog-row__input" v-model="mobile" placeholder="请输入手机号"></el-input>
			</div>
			<div class="orderdetails-dialog-row">
				<span class="orderdetails-dialog-row__label">城市：</span>
				<el-cascader class="orderdetails-dialog-row__input" size="large" :options="options" ref="cascaderAddr" v-model="storeAddress"
					:placeholder="storeAddre" @change="handleChange55" :value="storeAddre">
				</el-cascader>
			</div>
			<div class="orderdetails-dialog-row">
				<span class="orderdetails-dialog-row__label">详细地址：</span>
				<el-input class="orderdetails-dialog-row__input" v-model="detail" placeholder="请输入详细地址">
				</el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogVisibleDz = false">取 消</el-button>
				<el-button type="primary" @click="specificationTo()">确 定</el-button>
			</div>
		</el-dialog>
		<!-- 退货信息 -->
		<el-dialog :title="titles" :visible.sync="dialogFormVisibleXx" center>
			<el-row>
				<el-col :span="8" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">退货退款类型</div>
							<div class="text_color">
								<span v-if="tableData.refundType == 1">退货退款</span>
								<span v-if="tableData.refundType == 2">仅退款</span>
							</div>
						</div>
					</div>
				</el-col>
				<el-col :span="8" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">退款原因</div>
							<div class="text_color">{{ tableData.refund }}</div>
						</div>
					</div>
				</el-col>
				<el-col :span="8" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">退款图片</div>
							<div class="text_color">
								<div class="orderdetails-refund-imgs" v-if="tableData.refundImg">
									<div v-for="item in tableData.refundImg.split(',')" :key="item" class="orderdetails-refund-imgs__item">
										<el-popover placement="top-start" title="" trigger="hover">
											<img class="orderdetails-refund-imgs__thumb" :src="item" alt="" slot="reference">
											<img class="orderdetails-refund-imgs__preview" :src="item" alt="">
										</el-popover>
									</div>
								</div>
							</div>
						</div>
					</div>
				</el-col>
				<el-col :span="8" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">退款金额</div>
							<div class="text_color">{{ tableData.refundMoney }}</div>
						</div>
					</div>
				</el-col>
				<el-col :span="8" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">退款联系方式</div>
							<div class="text_color">{{ tableData.refundPhone }}</div>
						</div>
					</div>
				</el-col>
				<el-col :span="8" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">退货退款单号</div>
							<div class="text_color">{{ tableData.refundOrderNum }}</div>
						</div>
					</div>
				</el-col>
				<el-col :span="8" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">退款申请原因</div>
							<div class="text_color">{{ tableData.refundReason }}</div>
						</div>
					</div>
				</el-col>
				<el-col :span="8" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">驳回原因</div>
							<div class="text_color">{{ tableData.refusedRefund }}</div>
						</div>
					</div>
				</el-col>
			</el-row>
		</el-dialog>
		<!-- 修改物流信息 -->
		<el-dialog title="修改物流信息" :visible.sync="dialogFormVisibleWl" center>
			<div class="orderdetails-dialog-row">
				<span class="orderdetails-dialog-row__label">物流公司：</span>
				<el-select v-model="expressName" filterable remote :remote-method="remoteMethod" :loading="loading"
					class="orderdetails-dialog-row__input orderdetails-dialog-row__select" placeholder="请选择物流公司">
					<el-option v-for="(item,index) in classtyData" :key="index" :label="item" :value="item">
					</el-option>
				</el-select>
			</div>
			<div class="orderdetails-dialog-row">
				<span class="orderdetails-dialog-row__label">运单号：</span>
				<el-input class="orderdetails-dialog-row__input" v-model="expressNumber" placeholder="请输入运单号">
				</el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisibleWl = false">取 消</el-button>
				<el-button type="primary" @click="deliverNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	import {
		jsonp
	} from 'vue-jsonp'
	import {
		provinceAndCityData,
		regionData,
		provinceAndCityDataPlus,
		regionDataPlus,
		CodeToText,
		TextToCode
	} from 'element-china-area-data'
	var geocoder, map, markersArray = [];
	export default {
		data() {
			return {
				id: '',
				expressName: '',
				expressNumber: '',
				orderName: '',
				orderNumber: '',
				dialogFormVisible: false,
				dialogVisible: false,
				dialogVisibleDz: false,
				tableData: {},
				discussData: {},
				wuliuDate: {},
				kdName:'快递单号',
				reverse:true,
				consignee:'',
				mobile:'',
				names:'',
				detail:'',
				province: '',
				city: '', //市
				district: '', //区
				options: regionData,
				storeAddress: [],
				storeAddre: '请选择城市',
				titles:'退款信息',
				dialogFormVisibleXx:false,
				dialogFormVisibleWl:false,
				classtyData:[],
				loading: false,
				list: [],
				ordersId:'',
			}
		},

		methods: {
			// 返回上一级
			prev() {
				this.$router.back()
			},
			// 获取订单详情数据
			dataSelect() {
				let id = this.$route.query.id
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/orders/find'),
					method: 'get',
					params: this.$http.adornParams({
						'id': id
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.tableData = returnData
					// data.data.expressNumber = 'SF1147281864701'
					// data.data.mobile = '15533248239'
					if (data.data.expressNumber) {
						console.log('``````````````````````',data.data.expressNumber)
						var exNum = data.data.expressNumber.slice(0, 2)
						var phNum = data.data.mobile.slice(6, 10)
						if (exNum == 'SF') {
							var expressNumber = data.data.expressNumber + ':' + phNum
						} else {
							var expressNumber = data.data.expressNumber
						}
						this.wuliu(expressNumber, data.data.mobile)
					}
				})
			},
			// 获取地址数据
			discusselect() {
				let id = this.$route.query.id
				let page = this.page - 1
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/selfGoodsComment/findByOrderId'),
					method: 'get',
					params: this.$http.adornParams({
						'orderId': id
					})
				}).then(({
					data
				}) => {
					if (data && data.status == 0) {
						this.tableDataLoading = false
						let returnData = data.data;
						this.discussData = returnData
					} else {
						this.$message.error(data.msg)
					}

				})
			},
			// 查看物流信息
			refresh() {
				this.dialogVisible = true
			},
			// 获取物流信息
			wuliu(expressNumber, mobile) {
				console.log('`````````', expressNumber)
				this.$http({
					url: this.$http.adornUrl2('/orders/findExpress'),
					// url:'https://pcshop.xianmxkj.com/tao/orders/findExpress',
					method: 'get',
					params: this.$http.adornParams({
						'expressNumber': expressNumber,
						'mobile': mobile
					})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.wuliuDate = data.data;
						this.wuliuDate.result.list[0].icon = 'el-icon-success'
						this.wuliuDate.result.list[0].type = 'success'
						this.kdName = this.wuliuDate.result.expName
					} else {
						this.$message(data.msg);
					}
				})
			},
			// 修改地址弹框
			updatesvideo(){
				this.consignee = this.tableData.consignee
				this.mobile = this.tableData.mobile
				this.storeAddress = []
				this.names = this.tableData.provinces
				this.city = this.tableData.city
				this.district= this.tableData.district
				this.detail = this.tableData.detail
				this.storeAddre = this.tableData.provinces+'/'+this.tableData.city+'/'+this.tableData.district
				this.dialogVisibleDz = true
			},
			specificationTo(){
				var datas = {}
				datas.id = this.$route.query.id
				
					var url = '/orders/updateOrdersAddress'
					datas.consignee = this.consignee
					datas.mobile = this.mobile
					datas.provinces = this.names
					datas.city = this.city
					datas.district = this.district
					datas.detail = this.detail
				this.$http({
					url: this.$http.adornUrl2(url),
					method: 'post',
					params: this.$http.adornParams(datas)
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogVisibleDz = false
								this.dataSelect()
							}
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500,
							onClose: () => {}
						})
					}
				
				})
			},
			// 获取省市区
			handleChange55(value) {
				value = this.$refs['cascaderAddr'].currentLabels
				this.province = value[0]
				this.city = value[1]
				this.district = value[2]
				if (this.city == '市辖区') {
					this.city = this.province
				}
				console.log(this.$refs['cascaderAddr'].currentLabels)
			},
			// 查看退款信息
			chakanBtn(){
				this.titles = '退款信息'
				this.dialogFormVisibleXx = true
			},
			// 修改物流信息
			updateexpress(){
				this.xianshi()
				this.id = this.tableData.id
				this.expressName = this.tableData.expressName
				this.expressNumber = this.tableData.expressNumber
				this.dialogFormVisibleWl = true
			},
			remoteMethod(query) {
				if (query !== '') {
					this.loading = true;
					setTimeout(() => {
						this.loading = false;
						this.classtyData = this.list.filter(item => {
							return item.toLowerCase()
								.indexOf(query.toLowerCase()) > -1;
						});
					}, 200);
				} else {
					this.classtyData = this.list
				}
			},
			xianshi () {
			  this.$http({
			   url: this.$http.adornUrl2('/common/type/367'),
			   method: 'get',
			   data: this.$http.adornData({})
			  }).then(({data}) => {
				if (data.status == 0) {
					this.classtyData = data.data.value.split(',')
					this.list = this.classtyData
				}
			  })
			},
			// 修改物流公司
			deliverNoticeTo(row) {
				if (this.expressName == '') {
					this.$message({
						message: '请输入快递公司',
						type: 'error',
						duration: 1500
					})
					return
				}
				if (this.expressNumber == '') {
					this.$message({
						message: '请输入快递单号',
						type: 'error',
						duration: 1500
					})
					return
				}
				let id = this.$route.query.id
				this.$http({
					url: this.$http.adornUrl2('/orders/updateExpress'),
					method: 'get',
					params: this.$http.adornParams({
						'id': id,
						'expressName': this.expressName,
						'expressNumber': this.expressNumber
					})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.dialogFormVisibleWl = false
						let returnData = data.data;
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.expressName = ''
								this.expressNumber = ''
								this.dataSelect()
								this.discusselect()
							}
						})
					}
				})
			},
		},
		activated() {
			this.dataSelect()
			this.discusselect()
			
		}
	};
</script>

<style scoped="scoped">
.orderdetails-page {
	padding: 0;
	overflow-x: hidden;
}

.orderdetails-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.orderdetails-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.orderdetails-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.orderdetails-summary__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.orderdetails-summary__body {
	display: flex;
	flex-wrap: wrap;
	gap: 12px 24px;
}

.orderdetails-summary__item {
	display: flex;
	align-items: center;
	gap: 8px;
	min-width: 0;
}

.orderdetails-summary__label {
	flex-shrink: 0;
	font-size: 13px;
	color: #909399;
}

.orderdetails-summary__value {
	font-size: 13px;
	color: #303133;
	word-break: break-all;
}

.orderdetails-main {
	margin-bottom: 0;
}

.orderdetails-section {
	margin-bottom: 12px;
}

.orderdetails-section:last-child {
	margin-bottom: 0;
}

.orderdetails-section__head {
	font-size: 14px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
	padding-bottom: 8px;
	border-bottom: 1px solid #e8eaed;
}

.orderdetails-section__body {
	padding: 0;
}

.orderdetails-row {
	font-size: 14px;
	color: #606266;
	padding: 10px 0;
	line-height: 1.6;
}

.orderdetails-row:first-child {
	padding-top: 0;
}

.orderdetails-row:last-child {
	padding-bottom: 0;
}

.orderdetails-row__label {
	color: #909399;
	margin-right: 6px;
}

.orderdetails-row__value {
	color: #303133;
}

.orderdetails-refund-reason {
	color: #f56c6c;
}

.orderdetails-btn-text {
	color: #FE580D;
	background-color: transparent;
	border: 1px solid #FE580D;
	margin-left: 8px;
	vertical-align: middle;
}

.orderdetails-btn-text:hover,
.orderdetails-btn-text:focus {
	color: #D94A0A;
	border-color: #D94A0A;
	background-color: #FFF1E8;
}

.orderdetails-express-link {
	color: #303133;
	cursor: pointer;
	margin-right: 8px;
}

.orderdetails-express-link:hover {
	color: #FE580D;
}

.orderdetails-empty {
	font-size: 14px;
	color: #909399;
	padding: 4px 0;
}

.orderdetails-goods-table {
	border: 1px solid #e8eaed;
	border-radius: 6px;
	overflow: hidden;
}

.orderdetails-goods-table__head,
.orderdetails-goods-table__row {
	display: flex;
	align-items: stretch;
}

.orderdetails-goods-table__head {
	background: #f7f8fa;
	font-size: 13px;
	font-weight: 600;
	color: #606266;
}

.orderdetails-goods-table__row {
	border-top: 1px solid #e8eaed;
	background: #ffffff;
	font-size: 14px;
	color: #303133;
}

.orderdetails-goods-table__col {
	flex: 1;
	padding: 12px;
	display: flex;
	flex-direction: column;
	justify-content: center;
	min-width: 0;
	word-break: break-all;
}

.orderdetails-goods-table__col--img {
	flex: 0 0 80px;
	max-width: 80px;
	align-items: center;
}

.orderdetails-goods-table__col--title {
	flex: 2;
}

.orderdetails-goods-table__img {
	width: 40px;
	height: 40px;
	border-radius: 4px;
	object-fit: cover;
}

.orderdetails-goods-table__title {
	line-height: 1.5;
	margin-bottom: 4px;
}

.orderdetails-goods-table__spec {
	font-size: 12px;
	color: #909399;
	line-height: 1.5;
}

.orderdetails-avatar {
	width: 40px;
	height: 40px;
	border-radius: 50%;
	object-fit: cover;
	vertical-align: middle;
	margin-left: 4px;
}

.orderdetails-dialog-row {
	margin-bottom: 12px;
	display: flex;
	align-items: center;
}

.orderdetails-dialog-row__label {
	width: 200px;
	flex-shrink: 0;
	text-align: right;
	padding-right: 12px;
	font-size: 14px;
	color: #606266;
}

.orderdetails-dialog-row__input {
	width: 50%;
}

.orderdetails-dialog-row__select {
	margin-left: 0;
}

.orderdetails-user-link {
	color: #FE580D;
	cursor: pointer;
	font-size: 14px;
}

.orderdetails-user-link:hover {
	color: #D94A0A;
}

.orderdetails-refund-imgs {
	display: flex;
	flex-wrap: wrap;
}

.orderdetails-refund-imgs__item {
	margin: 2px;
}

.orderdetails-refund-imgs__thumb {
	width: 50px;
	height: 50px;
	border-radius: 4px;
	object-fit: cover;
}

.orderdetails-refund-imgs__preview {
	width: 300px;
	height: 300px;
	object-fit: contain;
}

.box {
	height: 110px;
	padding: 16px;
	border: 1px solid #e8eaed;
	border-radius: 6px;
	margin: 8px;
	background: #ffffff;
}

.box_num {
	font-size: 14px;
	color: #FE580D;
}

.box_num .box_color {
	color: #303133;
	font-size: 14px;
	margin-bottom: 12px;
	font-weight: 600;
}

.box_num div span {
	font-size: 20px;
	margin-left: 5px;
}

.text_color {
	color: #FE580D;
}

.text_color span {
	margin-right: 5px;
}

.orderdetails-page >>> .el-button + .el-button {
	margin-left: 8px;
	margin-top: 0;
}

@media (max-width: 992px) {
	.orderdetails-summary__body {
		flex-direction: column;
		gap: 8px;
	}

	.orderdetails-goods-table__head {
		display: none;
	}

	.orderdetails-goods-table__row {
		flex-direction: column;
	}

	.orderdetails-goods-table__col {
		flex: none;
		max-width: none;
		border-bottom: 1px solid #f0f0f0;
	}

	.orderdetails-goods-table__col:last-child {
		border-bottom: none;
	}
}
</style>
