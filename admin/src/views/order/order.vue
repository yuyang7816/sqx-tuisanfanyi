<template>
	<div class="nf-page order-page">
		<!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
		<div class="nf-page-hero order-hero">
			<span class="order-hero__badge">订单管理</span>
			<h2 class="order-hero__title">订单中心</h2>
			<p class="order-hero__desc">管理全部订单、待发货与待退款，支持多条件筛选、导出与发货操作</p>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClick" class="order-tabs">
		<el-tab-pane label="全部订单" name="first">
			<!-- 筛选白卡 -->
			<div class="nf-filter-card order-filter">
				<div class="order-filter__head">筛选条件</div>
				<div class="order-filter__body">
					<div class="order-filter__fields">
						<div class="order-filter__item">
							<span class="order-filter__label">订单状态</span>
							<el-select v-model="status" placeholder="请选择订单状态" class="order-filter__select"
								@change="select()">
								<el-option v-for="item in statusmain" :key="item.value" :label="item.label"
									:value="item.value">
								</el-option>
							</el-select>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">订单号</span>
							<el-input class="order-filter__input" @keydown.enter.native="select" clearable
								placeholder="请输入订单号" v-model="orderNum"></el-input>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">手机号</span>
							<el-input class="order-filter__input" @keydown.enter.native="select" clearable
								placeholder="请输入手机号" v-model="mobile"></el-input>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">地址</span>
							<el-input class="order-filter__input" @keydown.enter.native="select" clearable
								placeholder="请输入地址" v-model="detail"></el-input>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">订单类型</span>
							<el-select v-model="orderType" placeholder="请选择订单类型" class="order-filter__select"
								@change="select()">
								<el-option v-for="item in orderTypes" :key="item.value" :label="item.label"
									:value="item.value">
								</el-option>
							</el-select>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">运单号</span>
							<el-input class="order-filter__input" @keydown.enter.native="select" clearable
								placeholder="请输入运单号" v-model="expressNumber"></el-input>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">开始时间</span>
							<el-date-picker class="order-filter__date" v-model="startTime" align="right" type="datetime"
								format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
							</el-date-picker>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">截止时间</span>
							<el-date-picker class="order-filter__date" v-model="endTime" align="right" type="datetime"
								format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间">
							</el-date-picker>
						</div>
					</div>
					<div class="order-filter__actions">
						<el-button size="small" type="primary" icon="document" @click="select">查询</el-button>
						<el-button size="small" type="primary" icon="document" @click="cleans">重置</el-button>
						<el-button size="small" type="primary" icon="document" @click="refresh">刷新</el-button>
						<el-button size="small" type="success" icon="document" @click="exportBtn">导出</el-button>
					</div>
				</div>
				<p class="order-filter__tip">* 导出订单提示：导出订单前请进行时间或者状态等筛选，否则导出订单量过多易出现卡顿或系统崩溃</p>
			</div>

			<!-- 表格白卡 -->
			<div class="nf-table-card order-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.content" class="order-table">
				<el-table-column prop="id" label="编号" width="80" fixed>
				</el-table-column>
				<el-table-column fixed prop="img" label="商品图片">
					<template slot-scope="scope">
						<img :src="scope.row.img" alt="" width="60" height="60">
					</template>
				</el-table-column>
				<el-table-column prop="title" label="商品标题" width="200">
				</el-table-column>
				<el-table-column prop="detailJson" label="商品规格" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.detailJson ? scope.row.detailJson : '无'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="number" label="商品个数">
				</el-table-column>

				<el-table-column label="订单类型">
					<template slot-scope="scope">
						<span v-if="scope.row.orderType == 1">普通订单</span>
					</template>
				</el-table-column>
				<el-table-column prop="orderNum" label="订单号" width="200">
					<template slot-scope="scope">
						<span>{{scope.row.orderNum}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="consignee" label="收货人姓名" width="120">
				</el-table-column>
				<el-table-column prop="mobile" label="收货人手机号" width="120">
				</el-table-column>
				<el-table-column prop="detail" label="收货人地址" width="180">
					<template slot-scope="scope">
						<!-- <span>{{scope.row.details}}</span> -->
						<span>{{scope.row.provinces}}{{scope.row.city}}{{scope.row.district}}{{scope.row.detail}}</span>
					</template>
				</el-table-column>

				<el-table-column prop="price" label="商品价格">
					<template slot-scope="scope">
						<span style="color: #f56c6c;">{{scope.row.price | numFilter}}</span>
					</template>
				</el-table-column>
				<!-- <el-table-column prop="postagePrice" label="配送费">
					<template slot-scope="scope">
						<span style="color: #f56c6c;">{{scope.row.postagePrice | numFilter}}</span>
					</template>
				</el-table-column> -->
				<el-table-column prop="couponMoney" label="优惠券抵扣金额">
					<template slot-scope="scope">
						<span style="color: #f56c6c;"
							v-if="scope.row.couponMoney">{{scope.row.couponMoney | numFilter}}</span>
						<span v-else style="color: #f56c6c;">0.00</span>
					</template>
				</el-table-column>
				<el-table-column prop="payMoney" label="支付金额" width="120">
					<template slot-scope="scope">
						<span style="color: #f56c6c;cursor:pointer;">{{scope.row.payMoney | numFilter}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="descrition" label="订单备注">
					<template slot-scope="scope">
						<span>{{scope.row.descrition ? scope.row.descrition : '未填写'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="expressName" label="快递公司" width="120">
				</el-table-column>
				<el-table-column prop="expressNumber" label="运单号" width="200">
					<template slot-scope="scope">
						<span>{{scope.row.expressNumber}}</span>
					</template>
				</el-table-column>
				
				<el-table-column prop="refund" label="退款原因" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.refund ? scope.row.refund : '未退款'}}</span>
					</template>
				</el-table-column>
				<el-table-column label="退货退款类型">
					<template slot-scope="scope">
						<span v-if="scope.row.refundType == 1">退货退款</span>
						<span v-if="scope.row.refundType == 2">仅退款</span>
					</template>
				</el-table-column>
				<el-table-column prop="refundImg" label="退款图片" width="160">
					<template slot-scope="scope">
						<div style="display:flex;flex-wrap: wrap;" v-if="scope.row.refundImg">
							<div v-for="item in scope.row.refundImg.split(',')" style="margin: 2px;">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
									<img style="width: 300px; height: 300px" :src="item" alt="">
								</el-popover>
							</div>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="refundMoney" label="退款金额">
				</el-table-column>
				<el-table-column prop="refundPhone" label="退款联系方式">
				</el-table-column>
				<el-table-column prop="refundOrderNum" label="退货退款单号">
				</el-table-column>
				<!-- <el-table-column prop="refundGoodsStatus" label="退款货物状态">
					<template slot-scope="scope">
						<span v-if="scope.row.refundGoodsStatus == 1">收到货</span>
						<span v-if="scope.row.refundGoodsStatus == 2">未收到货</span>
					</template>
				</el-table-column> -->
				<el-table-column prop="refundReason" label="退款申请原因">
				</el-table-column>
				<el-table-column prop="refusedRefund" label="驳回原因" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.refusedRefund ? scope.row.refusedRefund : '未拒绝'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="payWay" label="支付方式" width="120">
					<template slot-scope="scope">
						<span style="color: #FE580D;" v-if="scope.row.payWay === 1 ">微信</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 2 ">微信公众号</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 3 ">微信小程序</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 4 ">app支付宝</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 5 ">H5支付宝</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 6 ">零钱</span>						<span style="color: #FE580D;" v-if="scope.row.payWay === null ">未支付</span>
					</template>
				</el-table-column>
				<el-table-column fixed="right" prop="status" label="订单状态">
					<template slot-scope="scope">
						<span style="color: #FE580D;" v-if="scope.row.status === 1 ">待付款</span>
						<span style="color: #FE580D;" v-if="scope.row.status === 2 ">待发货 </span>
						<span style="color: #999999;" v-if="scope.row.status === 3 ">已发货<span
								v-if="scope.row.isThirdParty === 1 ">(第三方配送中)</span></span>
						<span style="color: #999999;" v-if="scope.row.status === 4 ">已收货</span>
						<span style="color: #999999;" v-if="scope.row.status === 5 ">已取消</span>
						<span style="color: #FE580D;" v-if="scope.row.status === 6 ">退款中</span>
						<span style="color: #999999;" v-if="scope.row.status === 7 ">已退款</span>
						<span style="color: #999999;" v-if="scope.row.status === 8 ">已驳回</span>
						<span style="color: #999999;" v-if="scope.row.status === 10 ">已评价</span>
						<span style="color: #999999;" v-if="scope.row.status === 11 ">已同意退款待上传退款单号</span>
						<span style="color: #999999;" v-if="scope.row.status === 12 ">用户已上传单号待商家确认</span>

					</template>
				</el-table-column>
				<el-table-column prop="createAt" label="创建时间" width="160">
				</el-table-column>
				<el-table-column prop="payTime" label="付款时间" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.payTime ? scope.row.payTime : '未付款'}}</span>
					</template>
				</el-table-column>
				<!-- <el-table-column prop="finishTime" label="收货时间" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.finishTime ? scope.row.finishTime : '未收货'}}</span>
					</template>
				</el-table-column> -->
				<el-table-column fixed="right" label="操作" width="200">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" @click="orderDetails(scope.row.id)">订单详情
						</el-button>
						<el-button size="mini" type="primary" @click="contact(scope.row)">联系买家
						</el-button>
						<el-button size="mini" type="warning" :disabled="!isAuth('orderAdmin:deliver')"
							@click="shouClick(scope.row)" v-if="scope.row.status === 2 ||scope.row.status === 3">确认收货
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('orderAdmin:refund')"
							@click="refundClick(scope.row)"
							v-if="scope.row.status === 2 ||scope.row.status === 3||scope.row.status === 4 ||scope.row.status === 12">
							确认退款
						</el-button>
						<!-- <el-button size="mini" type="primary" @click="dayinClick(scope.row)"
							v-if="scope.row.status === 2 ||scope.row.status === 3||scope.row.status === 4 ">打印订单
						</el-button> -->
						<el-button size="mini" type="warning" :disabled="!isAuth('orderAdmin:quxiao')" v-if="scope.row.status === 1" @click="quxiaoOrder(scope.row.id)">取消订单
						</el-button>
						<el-button size="mini" type="primary" :disabled="!isAuth('orderAdmin:update')"
							@click="beizhuClick(scope.row,1)" v-if="scope.row.status === 2">修改备注
						</el-button>
						<el-button size="mini" type="primary" :disabled="!isAuth('orderAdmin:update')"
							@click="beizhuClick(scope.row,2)" v-if="scope.row.status === 2">修改地址
						</el-button>
						<el-button size="mini" type="warning" :disabled="!isAuth('orderAdmin:refund')"
							@click="refundClickTh(scope.row)" v-if="scope.row.refundType == 1&&scope.row.status == 6">
							同意退款
						</el-button>
						<!-- <el-button size="mini" type="primary" :disabled="!isAuth('orderAdmin:deliver')"
							@click="hujiaoClick(scope.row)" v-if="scope.row.status === 2">呼叫跑腿
						</el-button>
						<el-button size="mini" type="primary" :disabled="!isAuth('orderAdmin:deliver')"
							@click="yichangBtn(scope.row)" v-if="scope.row.status === 3">异常收货
						</el-button>
						<el-button size="mini" type="warning" :disabled="!isAuth('orderAdmin:deliver')"
							@click="quxiaoBtn(scope.row)" v-if="scope.row.status === 3">取消订单
						</el-button>
						<el-button size="mini" type="primary" @click="peisongClick(scope.row)"
							v-if="scope.row.isThirdParty === 1 ">配送信息
						</el-button> -->


					</template>
				</el-table-column>
			</el-table>
			<div class="order-table__stat">本页累计交易统计：{{totalMoney.toFixed(2)}}元</div>
			<div class="order-pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
				</el-pagination>
			</div>
			</div>
		</el-tab-pane>
		<el-tab-pane label="待发货订单" name="thirdly">
		    <span slot="label"> 待发货订单<el-badge v-if="chatNumDhh>0" :value="chatNumDhh" class="item">
			</el-badge></span>

			<!-- 筛选白卡 -->
			<div class="nf-filter-card order-filter">
				<div class="order-filter__head">筛选条件</div>
				<div class="order-filter__body">
					<div class="order-filter__fields">
						<div class="order-filter__item">
							<span class="order-filter__label">订单号</span>
							<el-input class="order-filter__input" @keydown.enter.native="select" clearable
								placeholder="请输入订单号" v-model="orderNum"></el-input>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">订单类型</span>
							<el-select v-model="orderType" placeholder="请选择订单类型" class="order-filter__select"
								@change="select()">
								<el-option v-for="item in orderTypes" :key="item.value" :label="item.label"
									:value="item.value">
								</el-option>
							</el-select>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">地址</span>
							<el-input class="order-filter__input" @keydown.enter.native="select" clearable
								placeholder="请输入地址" v-model="detail"></el-input>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">开始时间</span>
							<el-date-picker class="order-filter__date" v-model="startTime" align="right" type="datetime"
								format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
							</el-date-picker>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">截止时间</span>
							<el-date-picker class="order-filter__date" v-model="endTime" align="right" type="datetime"
								format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间">
							</el-date-picker>
						</div>
					</div>
					<div class="order-filter__actions">
						<el-button size="small" type="primary" icon="document" @click="select">查询</el-button>
						<el-button size="small" type="primary" icon="document" @click="cleans">重置</el-button>
						<el-button size="small" type="primary" icon="document" @click="refresh">刷新</el-button>
						<el-button size="small" type="success" icon="document" @click="exportBtn">导出</el-button>
					</div>
				</div>
				<p class="order-filter__tip">* 导出订单提示：导出订单前请进行时间或者状态等筛选，否则导出订单量过多易出现卡顿或系统崩溃</p>
			</div>

			<!-- 表格白卡 -->
			<div class="nf-table-card order-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.content" class="order-table">
				<el-table-column prop="id" label="编号" width="80" fixed>
				</el-table-column>
				<el-table-column fixed prop="img" label="商品图片">
					<template slot-scope="scope">
						<img :src="scope.row.img" alt="" width="60" height="60">
					</template>
				</el-table-column>
				<el-table-column prop="title" label="商品标题" width="200">
				</el-table-column>
				<el-table-column prop="detailJson" label="商品规格" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.detailJson ? scope.row.detailJson : '无'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="number" label="商品个数">
				</el-table-column>
				<!-- <el-table-column prop="descrition" label="订单备注">
					<template slot-scope="scope">
						<span>{{scope.row.descrition ? scope.row.descrition : '未填写'}}</span>
					</template>
				</el-table-column> -->
				<el-table-column label="订单类型">
					<template slot-scope="scope">
						<span v-if="scope.row.orderType == 1">普通订单</span>
					</template>
				</el-table-column>
				<el-table-column prop="orderNum" label="订单号" width="200">
					<template slot-scope="scope">
						<span>{{scope.row.orderNum}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="consignee" label="收货人姓名" width="120">
				</el-table-column>
				<el-table-column prop="mobile" label="收货人手机号" width="120">
				</el-table-column>
				<el-table-column prop="detail" label="收货人地址" width="180">
					<template slot-scope="scope">
						<!-- <span>{{scope.row.details}}</span> -->
						<span>{{scope.row.provinces}}{{scope.row.city}}{{scope.row.district}}{{scope.row.detail}}</span>
					</template>
				</el-table-column>

				<el-table-column prop="price" label="商品价格">
					<template slot-scope="scope">
						<span style="color: #f56c6c;">{{scope.row.price | numFilter}}</span>
					</template>
				</el-table-column>
				<!-- <el-table-column prop="postagePrice" label="配送费">
					<template slot-scope="scope">
						<span style="color: #f56c6c;">{{scope.row.postagePrice | numFilter}}</span>
					</template>
				</el-table-column> -->
				<el-table-column prop="couponMoney" label="优惠券抵扣金额">
					<template slot-scope="scope">
						<span style="color: #f56c6c;"
							v-if="scope.row.couponMoney">{{scope.row.couponMoney | numFilter}}</span>
						<span v-else style="color: #f56c6c;">0.00</span>
					</template>
				</el-table-column>
				<el-table-column prop="payMoney" label="支付金额" width="120">
					<template slot-scope="scope">
						<span style="color: #f56c6c;cursor:pointer;">{{scope.row.payMoney | numFilter}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="payWay" label="支付方式" width="120">
					<template slot-scope="scope">
						<span style="color: #FE580D;" v-if="scope.row.payWay === 1 ">微信</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 2 ">微信公众号</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 3 ">微信小程序</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 4 ">app支付宝</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 5 ">H5支付宝</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 6 ">零钱</span>						<span style="color: #FE580D;" v-if="scope.row.payWay === null ">未支付</span>
					</template>
				</el-table-column>
				<el-table-column prop="descrition" label="订单备注">
					<template slot-scope="scope">
						<span>{{scope.row.descrition ? scope.row.descrition : '未填写'}}</span>
					</template>
				</el-table-column>
				<el-table-column fixed="right" prop="status" label="订单状态">
					<template slot-scope="scope">
						<span style="color: #FE580D;" v-if="scope.row.status === 1 ">待付款</span>
						<span style="color: #FE580D;" v-if="scope.row.status === 2 ">待发货 </span>
						<span style="color: #999999;" v-if="scope.row.status === 3 ">已发货<span
								v-if="scope.row.isThirdParty === 1 ">(第三方配送中)</span></span>
						<span style="color: #999999;" v-if="scope.row.status === 4 ">已收货</span>
						<span style="color: #999999;" v-if="scope.row.status === 5 ">已取消</span>
						<span style="color: #FE580D;" v-if="scope.row.status === 6 ">退款中</span>
						<span style="color: #999999;" v-if="scope.row.status === 7 ">已退款</span>
						<span style="color: #999999;" v-if="scope.row.status === 8 ">已驳回</span>
						<span style="color: #999999;" v-if="scope.row.status === 10 ">已评价</span>
						<span style="color: #999999;" v-if="scope.row.status === 11 ">已同意退款待上传退款单号</span>
						<span style="color: #999999;" v-if="scope.row.status === 12 ">用户已上传单号待商家确认</span>
					</template>
				</el-table-column>
				<el-table-column prop="createAt" label="创建时间" width="160">
				</el-table-column>
				<el-table-column prop="payTime" label="付款时间" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.payTime ? scope.row.payTime : '未付款'}}</span>
					</template>
				</el-table-column>
				<el-table-column fixed="right" label="操作" width="200">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('orderAdmin:deliver')"
							@click="deliverNoticeToF(scope.row)">立即发货
							<!-- @click="colonelClick(scope.row)" -->
						</el-button>
						<el-button size="mini" type="primary" @click="orderDetails(scope.row.id)">订单详情
						</el-button>
						<el-button size="mini" type="primary" @click="contact(scope.row)">联系买家
						</el-button>
						<el-button size="mini" type="primary" :disabled="!isAuth('orderAdmin:deliver')"
							@click="shouClick(scope.row)" v-if="scope.row.status === 2 ||scope.row.status === 3">确认收货
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('orderAdmin:refund')"
							@click="refundClick(scope.row)"
							v-if="scope.row.status === 2 ||scope.row.status === 3||scope.row.status === 4 ">退款
						</el-button>
						<!-- <el-button size="mini" type="primary" @click="dayinClick(scope.row)"
							v-if="scope.row.status === 2 ||scope.row.status === 3||scope.row.status === 4 ">打印订单
						</el-button> -->
						<el-button size="mini" type="primary" :disabled="!isAuth('orderAdmin:update')"
							@click="beizhuClick(scope.row,1)" v-if="scope.row.status === 2">修改备注
						</el-button>
						<el-button size="mini" type="primary" :disabled="!isAuth('orderAdmin:update')"
							@click="beizhuClick(scope.row,2)" v-if="scope.row.status === 2">修改地址
						</el-button>
						<!-- <el-button size="mini" type="primary" :disabled="!isAuth('orderAdmin:deliver')"
							@click="hujiaoClick(scope.row)" v-if="scope.row.status === 2">呼叫跑腿
						</el-button> -->
					</template>
				</el-table-column>
			</el-table>
			<div class="order-table__stat">本页累计交易统计：{{totalMoney.toFixed(2)}}元</div>
			<div class="order-pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
				</el-pagination>
			</div>
			</div>
			<!-- 发货弹框 -->
			<el-dialog title="发货" :visible.sync="dialogFormVisible" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">快递公司：</span>
					<!-- <el-input style="width:50%;" v-model="expressName" placeholder="请输入快递公司"></el-input> -->

					<el-select v-model="expressName" filterable remote :remote-method="remoteMethod" :loading="loading"
						style="width:200px;margin-left: 10px;">
						<el-option v-for="(item,index) in classDatas" :key="index" :label="item" :value="item">
						</el-option>
					</el-select>&nbsp;&nbsp;&nbsp;
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">快递单号：</span>
					<el-input style="width: 50%;" v-model="expressNumber" placeholder="请输入快递单号"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible = false">取 消</el-button>
					<el-button type="primary" @click="deliverNoticeTo()">确 定</el-button>
				</div>
			</el-dialog>
		</el-tab-pane>
		<el-tab-pane label="待退款订单" name="second">
		    <span slot="label"> 待退款订单<el-badge v-if="chatNumDtk>0" :value="chatNumDtk" class="item">
			</el-badge></span>

			<!-- 筛选白卡 -->
			<div class="nf-filter-card order-filter">
				<div class="order-filter__head">筛选条件</div>
				<div class="order-filter__body">
					<div class="order-filter__fields">
						<div class="order-filter__item">
							<span class="order-filter__label">订单号</span>
							<el-input class="order-filter__input" @keydown.enter.native="select" clearable
								placeholder="请输入订单号" v-model="orderNum"></el-input>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">地址</span>
							<el-input class="order-filter__input" @keydown.enter.native="select" clearable
								placeholder="请输入地址" v-model="detail"></el-input>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">订单类型</span>
							<el-select v-model="orderType" placeholder="请选择订单类型" class="order-filter__select"
								@change="select()">
								<el-option v-for="item in orderTypes" :key="item.value" :label="item.label"
									:value="item.value">
								</el-option>
							</el-select>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">开始时间</span>
							<el-date-picker class="order-filter__date" v-model="startTime" align="right" type="datetime"
								format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
							</el-date-picker>
						</div>
						<div class="order-filter__item">
							<span class="order-filter__label">截止时间</span>
							<el-date-picker class="order-filter__date" v-model="endTime" align="right" type="datetime"
								format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间">
							</el-date-picker>
						</div>
					</div>
					<div class="order-filter__actions">
						<el-button size="small" type="primary" icon="document" @click="select">查询</el-button>
						<el-button size="small" type="primary" icon="document" @click="cleans">重置</el-button>
						<el-button size="small" type="primary" icon="document" @click="refresh">刷新</el-button>
						<el-button size="small" type="success" icon="document" @click="exportBtn">导出</el-button>
					</div>
				</div>
				<p class="order-filter__tip">* 导出订单提示：导出订单前请进行时间或者状态等筛选，否则导出订单量过多易出现卡顿或系统崩溃</p>
			</div>

			<!-- 表格白卡 -->
			<div class="nf-table-card order-table-card">
			<el-table v-loading="tableDataLoading" :data="tableData.content" class="order-table">
				<el-table-column prop="id" label="编号" width="80" fixed>
				</el-table-column>
				<el-table-column fixed prop="img" label="商品图片">
					<template slot-scope="scope">
						<img :src="scope.row.img" alt="" width="60" height="60">
					</template>
				</el-table-column>
				<el-table-column prop="title" label="商品标题" width="200">
				</el-table-column>
				<el-table-column prop="detailJson" label="商品规格" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.detailJson ? scope.row.detailJson : '无'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="number" label="商品个数">
				</el-table-column>

				<el-table-column label="订单类型">
					<template slot-scope="scope">
						<span v-if="scope.row.orderType == 1">普通订单</span>
					</template>
				</el-table-column>

				<el-table-column prop="orderNum" label="订单号" width="200">
					<template slot-scope="scope">
						<span>{{scope.row.orderNum}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="consignee" label="收货人姓名" width="120">
				</el-table-column>
				<el-table-column prop="mobile" label="收货人手机号" width="120">
				</el-table-column>
				<el-table-column prop="detail" label="收货人地址" width="180">
					<template slot-scope="scope">
						<!-- <span>{{scope.row.details}}</span> -->
						<span>{{scope.row.provinces}}{{scope.row.city}}{{scope.row.district}}{{scope.row.detail}}</span>
					</template>
				</el-table-column>

				<el-table-column prop="price" label="商品价格">
					<template slot-scope="scope">
						<span style="color: #f56c6c;">{{scope.row.price | numFilter}}</span>
					</template>
				</el-table-column>
				<!-- <el-table-column prop="postagePrice" label="配送费">
					<template slot-scope="scope">
						<span style="color: #f56c6c;">{{scope.row.postagePrice | numFilter}}</span>
					</template>
				</el-table-column> -->
				<el-table-column prop="couponMoney" label="优惠券抵扣金额">
					<template slot-scope="scope">
						<span style="color: #f56c6c;"
							v-if="scope.row.couponMoney">{{scope.row.couponMoney | numFilter}}</span>
						<span v-else style="color: #f56c6c;">0.00</span>
					</template>
				</el-table-column>
				<el-table-column prop="payMoney" label="支付金额" width="120">
					<template slot-scope="scope">
						<span style="color: #f56c6c;cursor:pointer;">{{scope.row.payMoney | numFilter}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="payWay" label="支付方式" width="120">
					<template slot-scope="scope">
						<span style="color: #FE580D;" v-if="scope.row.payWay === 1 ">微信</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 2 ">微信公众号</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 3 ">微信小程序</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 4 ">app支付宝</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 5 ">H5支付宝</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 6 ">零钱</span>						<span style="color: #FE580D;" v-if="scope.row.payWay === null ">未支付</span>
					</template>
				</el-table-column>

				<el-table-column prop="descrition" label="订单备注">
					<template slot-scope="scope">
						<span>{{scope.row.descrition ? scope.row.descrition : '未填写'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="refund" label="退款原因">
					<template slot-scope="scope">
						<span>{{scope.row.refund ? scope.row.refund : '未退款'}}</span>
					</template>
				</el-table-column>
				<el-table-column label="退货退款类型">
					<template slot-scope="scope">
						<span v-if="scope.row.refundType == 1">退货退款</span>
						<span v-if="scope.row.refundType == 2">仅退款</span>
					</template>
				</el-table-column>
				<el-table-column prop="refundImg" label="退款图片" width="160">
					<template slot-scope="scope">
						<div style="display:flex;flex-wrap: wrap;" v-if="scope.row.refundImg">
							<div v-for="item in scope.row.refundImg.split(',')" style="margin: 2px;">
								<el-popover placement="top-start" title="" trigger="hover">
									<img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
									<img style="width: 300px; height: 300px" :src="item" alt="">
								</el-popover>
							</div>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="refundMoney" label="退款金额">
				</el-table-column>
				<el-table-column prop="refundPhone" label="退款联系方式">
				</el-table-column>
				<el-table-column prop="refundOrderNum" label="退货退款单号">
				</el-table-column>
				<!-- <el-table-column prop="refundGoodsStatus" label="退款货物状态">
					<template slot-scope="scope">
						<span v-if="scope.row.refundGoodsStatus == 1">收到货</span>
						<span v-if="scope.row.refundGoodsStatus == 2">未收到货</span>
					</template>
				</el-table-column> -->
				<el-table-column prop="refundReason" label="退款申请原因">
				</el-table-column>
				<el-table-column fixed="right" prop="status" label="订单状态">
					<template slot-scope="scope">
						<span style="color: #FE580D;" v-if="scope.row.status === 1 ">待付款</span>
						<span style="color: #FE580D;" v-if="scope.row.status === 2 ">待发货 </span>
						<span style="color: #999999;" v-if="scope.row.status === 3 ">已发货<span
								v-if="scope.row.isThirdParty === 1 ">(第三方配送中)</span></span>
						<span style="color: #999999;" v-if="scope.row.status === 4 ">已收货</span>
						<span style="color: #999999;" v-if="scope.row.status === 5 ">已取消</span>
						<span style="color: #FE580D;" v-if="scope.row.status === 6 ">退款中</span>
						<span style="color: #999999;" v-if="scope.row.status === 7 ">已退款</span>
						<span style="color: #999999;" v-if="scope.row.status === 8 ">已驳回</span>
						<span style="color: #999999;" v-if="scope.row.status === 10 ">已评价</span>
						<span style="color: #999999;" v-if="scope.row.status === 11 ">已同意退款待上传退款单号</span>
						<span style="color: #999999;" v-if="scope.row.status === 12 ">用户已上传单号待商家确认</span>
					</template>
				</el-table-column>
				<el-table-column prop="createAt" label="创建时间" width="160">
				</el-table-column>
				<el-table-column prop="payTime" label="付款时间" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.payTime ? scope.row.payTime : '未付款'}}</span>
					</template>
				</el-table-column>
				<el-table-column fixed="right" label="操作" width="100">
					<template slot-scope="scope">
						<el-button size="mini" type="warning" :disabled="!isAuth('orderAdmin:refund')"
							@click="refundClickTh(scope.row)" v-if="scope.row.refundType == 1&&scope.row.status == 6">
							同意退款
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('orderAdmin:refund')"
							@click="refundClick(scope.row)" v-if="scope.row.status === 6||scope.row.status === 12">确定退款
						</el-button>
						<el-button size="mini" type="primary" :disabled="!isAuth('orderAdmin:refuse')"
							@click="refuseClick(scope.row)" v-if="scope.row.status === 6||scope.row.status === 12">拒绝退款
						</el-button>
						<el-button size="mini" type="primary" @click="orderDetails(scope.row.id)">订单详情
						</el-button>
						<el-button size="mini" type="primary" @click="contact(scope.row)">联系买家
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="order-table__stat">本页累计交易统计：{{totalMoney.toFixed(2)}}元</div>
			<div class="order-pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
				</el-pagination>
			</div>
			</div>
			<!-- 拒绝退款 -->
			<el-dialog title="拒绝退款" :visible.sync="dialogFormVisible1" center>
				<div style="margin-bottom: 10px;">
					<span
						style="width: 200px;display: inline-block;text-align: right;position: relative;top: -65px;">拒绝退款理由：</span>
					<el-input style="width:50%;" type="textarea" rows="4" v-model="refusedRefund"
						placeholder="请输入拒绝退款理由">
					</el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible1 = false">取 消</el-button>
					<el-button type="primary" @click="refuseNoticeTo()">确 定</el-button>
				</div>
			</el-dialog>
		</el-tab-pane>
		<!-- <el-tab-pane label="待核销订单" name="cancel">
			<div style="margin:2% 0;display: inline-block;">
				<span>订单号：</span>
				<el-input style="width: 150px;" @keydown.enter.native="select2" clearable placeholder="请输入订单号"
					v-model="orderNum"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
				<span>手机号：</span>
				<el-input style="width: 150px;" @keydown.enter.native="select2" clearable placeholder="请输入手机号"
					v-model="mobile">
				</el-input>&nbsp;&nbsp;&nbsp;&nbsp;
				<span>订单类型：</span>
				<el-select v-model="orderType" placeholder="请选择订单状态" style="width:150px;" @change="select2()">
					<el-option v-for="item in orderTypes" :key="item.value" :label="item.label" :value="item.value">
					</el-option>
				</el-select>
			</div>
			<div style="margin:5px;display: inline-block;">
				<span>开始时间：</span>
				<el-date-picker style="width: 160px;margin-left: 10px;" v-model="startTime" align="right"
					type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
				</el-date-picker>&nbsp;&nbsp;&nbsp;
			</div>
			<div style="margin:5px;display: inline-block;">
				<span>截止时间：</span>
				<el-date-picker style="width: 160px;margin-left: 10px;" v-model="endTime" align="right" type="datetime"
					format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间">
				</el-date-picker>
			</div>
			<div style="display: inline-block;">
				<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select2">查询
				</el-button>
				<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans2">重置
				</el-button>
				<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="refresh2">刷新
				</el-button>
				<el-button style='margin-left:15px;'
					:disabled="checkBoxData.length <= 0 || !isAuth('orderAdmin:cancel')" size="mini" type="primary"
					icon="document" @click="volume()">批量核销</el-button>
				<el-button style='margin-left:15px;' size="mini" type="success" icon="document" @click="exportBtnH">导出
				</el-button>
			</div>
			<div style="color: orange;"> * 导出订单提示：导出订单前请进行时间或者状态等筛选，否则导出订单量过多易出现卡顿或系统崩溃</div>
			<el-table @selection-change="changeFun" v-loading="tableDataLoading" :data="tableData2.content">
				<el-table-column type="selection" fixed>
				</el-table-column>
				<el-table-column fixed prop="img" label="商品图片">
					<template slot-scope="scope">
						<img :src="scope.row.img" alt="" width="60" height="60">
					</template>
				</el-table-column>
				<el-table-column prop="title" label="商品标题" width="200">
				</el-table-column>
				<el-table-column prop="detailJson" label="商品规格">
					<template slot-scope="scope">
						<span>{{scope.row.detailJson ? scope.row.detailJson : '无'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="number" label="商品个数">
				</el-table-column>
				<el-table-column prop="descrition" label="订单备注">
					<template slot-scope="scope">
						<span>{{scope.row.descrition ? scope.row.descrition : '未填写'}}</span>
					</template>
				</el-table-column>
				<el-table-column label="订单类型">
					<template slot-scope="scope">
						<span v-if="scope.row.orderType == 1">普通订单</span>
					</template>
				</el-table-column>
				<el-table-column prop="orderNum" label="订单号" width="200">
					<template slot-scope="scope">
						<span>{{scope.row.orderNum}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="consignee" label="收货人姓名" width="120">
				</el-table-column>
				<el-table-column prop="mobile" label="收货人手机号" width="120">
				</el-table-column>
				<el-table-column prop="detail" label="收货人地址" width="180">
					<template slot-scope="scope">
						<span>{{scope.row.provinces}}{{scope.row.city}}{{scope.row.district}}{{scope.row.detail}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="price" label="商品价格">
					<template slot-scope="scope">
						<span style="color: #f56c6c;">{{scope.row.price | numFilter}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="payMoney" label="支付金额" width="120">
					<template slot-scope="scope">
						<span style="color: #f56c6c;cursor:pointer;">{{scope.row.payMoney | numFilter}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="refund" label="退款原因" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.refund ? scope.row.refund : '未退款'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="refusedRefund" label="驳回原因" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.refusedRefund ? scope.row.refusedRefund : '未拒绝'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="payWay" label="支付方式" width="120">
					<template slot-scope="scope">
						<span style="color: #FE580D;" v-if="scope.row.payWay === 1 ">微信</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 2 ">微信公众号</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 3 ">微信小程序</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 4 ">app支付宝</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 5 ">H5支付宝</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 6 ">零钱</span>						<span style="color: #FE580D;" v-if="scope.row.payWay === null ">未支付</span>
					</template>
				</el-table-column>
				<el-table-column fixed="right" prop="status" label="订单状态">
					<template slot-scope="scope">
						<span style="color: #FE580D;" v-if="scope.row.status === 3 ">待核销</span>
						<span v-if="scope.row.status === 4 ">已核销</span>
					</template>
				</el-table-column>
				<el-table-column prop="createAt" label="创建时间" width="160">
				</el-table-column>
				<el-table-column prop="payTime" label="付款时间" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.payTime ? scope.row.payTime : '未付款'}}</span>
					</template>
				</el-table-column>
				<el-table-column fixed="right" label="操作" width="120">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('orderAdmin:cancel')"
							@click="volumeOne(scope.row)">核销
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div style="color: #B94A48;font-size: 20px;margin-top: 10px;display: inline-block;">
				本页累计交易统计：{{totalMoney.toFixed(2)}}元</div>
			<div style="text-align: center;margin-top: 10px;">
				<el-pagination @size-change="handleSizeChange2" @current-change="handleCurrentChange2"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData2.totalElements">
				</el-pagination>
			</div>
		</el-tab-pane>
		<el-tab-pane label="已核销订单" name="yetcancel">
			<div style="margin:2% 0;display: inline-block;">
				<span>订单号：</span>
				<el-input style="width: 150px;" @keydown.enter.native="select2" clearable placeholder="请输入订单号"
					v-model="orderNum"></el-input>&nbsp;&nbsp;&nbsp;&nbsp;
				<span>手机号：</span>
				<el-input style="width: 150px;" @keydown.enter.native="select2" clearable placeholder="请输入手机号"
					v-model="mobile">
				</el-input>&nbsp;&nbsp;&nbsp;&nbsp;
				<span>订单类型：</span>
				<el-select v-model="orderType" placeholder="请选择订单状态" style="width:150px;" @change="select2()">
					<el-option v-for="item in orderTypes" :key="item.value" :label="item.label" :value="item.value">
					</el-option>
				</el-select>
			</div>
			<div style="margin:5px;display: inline-block;">
				<span>开始时间：</span>
				<el-date-picker style="width: 160px;margin-left: 10px;" v-model="startTime" align="right"
					type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
				</el-date-picker>&nbsp;&nbsp;&nbsp;
			</div>
			<div style="margin:5px;display: inline-block;">
				<span>截止时间：</span>
				<el-date-picker style="width: 160px;margin-left: 10px;" v-model="endTime" align="right" type="datetime"
					format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间">
				</el-date-picker>
			</div>
			<div style="display: inline-block;">
				<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select2">查询
				</el-button>
				<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans2">重置
				</el-button>
				<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="refresh2">刷新
				</el-button>
				<el-button style='margin-left:15px;' size="mini" type="success" icon="document" @click="exportBtnH">导出
				</el-button>
			</div>
			<div style="color: orange;"> * 导出订单提示：导出订单前请进行时间或者状态等筛选，否则导出订单量过多易出现卡顿或系统崩溃</div>
			<el-table v-loading="tableDataLoading" :data="tableData2.content">
				<el-table-column fixed prop="img" label="商品图片">
					<template slot-scope="scope">
						<img :src="scope.row.img" alt="" width="60" height="60">
					</template>
				</el-table-column>
				<el-table-column prop="title" label="商品标题" width="200">
				</el-table-column>
				<el-table-column prop="detailJson" label="商品规格">
					<template slot-scope="scope">
						<span>{{scope.row.detailJson ? scope.row.detailJson : '无'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="number" label="商品个数">
				</el-table-column>
				<el-table-column prop="descrition" label="订单备注">
					<template slot-scope="scope">
						<span>{{scope.row.descrition ? scope.row.descrition : '未填写'}}</span>
					</template>
				</el-table-column>
				<el-table-column label="订单类型">
					<template slot-scope="scope">
						<span v-if="scope.row.orderType == 1">普通订单</span>
					</template>
				</el-table-column>
				<el-table-column prop="orderNum" label="订单号" width="200">
					<template slot-scope="scope">
						<span>{{scope.row.orderNum}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="consignee" label="收货人姓名" width="120">
				</el-table-column>
				<el-table-column prop="mobile" label="收货人手机号" width="120">
				</el-table-column>
				<el-table-column prop="detail" label="收货人地址" width="180">
					<template slot-scope="scope">
						<span>{{scope.row.provinces}}{{scope.row.city}}{{scope.row.district}}{{scope.row.detail}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="price" label="商品价格">
					<template slot-scope="scope">
						<span style="color: #f56c6c;">{{scope.row.price | numFilter}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="payMoney" label="支付金额" width="120">
					<template slot-scope="scope">
						<span style="color: #f56c6c;cursor:pointer;">{{scope.row.payMoney | numFilter}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="refund" label="退款原因" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.refund ? scope.row.refund : '未退款'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="refusedRefund" label="驳回原因" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.refusedRefund ? scope.row.refusedRefund : '未拒绝'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="payWay" label="支付方式" width="120">
					<template slot-scope="scope">
						<span style="color: #FE580D;" v-if="scope.row.payWay === 1 ">微信</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 2 ">微信公众号</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 3 ">微信小程序</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 4 ">app支付宝</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 5 ">H5支付宝</span>
						<span style="color: #FE580D;" v-if="scope.row.payWay === 6 ">零钱</span>						<span style="color: #FE580D;" v-if="scope.row.payWay === null ">未支付</span>
					</template>
				</el-table-column>
				<el-table-column fixed="right" prop="status" label="订单状态">
					<template slot-scope="scope">
						<span style="color: #FE580D;" v-if="scope.row.status === 3 ">待核销</span>
						<span v-if="scope.row.status === 4 ">已核销</span>
					</template>
				</el-table-column>
				<el-table-column prop="createAt" label="创建时间" width="160">
				</el-table-column>
				<el-table-column prop="payTime" label="付款时间" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.payTime ? scope.row.payTime : '未付款'}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="finishTime" label="核销时间" width="160">
					<template slot-scope="scope">
						<span>{{scope.row.finishTime ? scope.row.finishTime : '未收货'}}</span>
					</template>
				</el-table-column>
			</el-table>
			<div style="color: #B94A48;font-size: 20px;margin-top: 10px;display: inline-block;">
				本页累计交易统计：{{totalMoney.toFixed(2)}}元</div>
			<div style="text-align: center;margin-top: 10px;">
				<el-pagination @size-change="handleSizeChange2" @current-change="handleCurrentChange2"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData2.totalElements">
				</el-pagination>
			</div>
		</el-tab-pane> -->
		<!-- 呼叫跑腿 -->
		<el-dialog title="呼叫跑腿" :visible.sync="dialogFormVisible2" center>

			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">订单编号：</span>
				<span>{{orderId}}</span>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">收货人姓名：</span>
				<span>{{receivingName}}</span>
				<span style="width: 120px;display: inline-block;text-align: right;">收货人电话：</span>
				<span>{{receivingPhone}}</span>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">收货地址：</span>
				<span>{{receivingAddress}}</span>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">商家名称：</span>
				<span>{{shopName}}</span>
				<span style="width: 120px;display: inline-block;text-align: right;">商家电话：</span>
				<span>{{shopPhone}}</span>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">商家地址：</span>
				<span>{{shopDizhi}}</span>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">重量(单位:kg)：</span>

				<el-input style="width:50%;" v-model="weight" placeholder="请输入重量(单位:kg)">
				</el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">一级类目：</span>
				<el-select v-model="firstClass" placeholder="请选择一级类目" style="width:50%;" @change="firstBtn">
					<el-option v-for="item in firstClassList" :key="item.classId" :label="item.className"
						:value="item.className+','+item.classId">
					</el-option>
				</el-select>

			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">二级类目：</span>

				<el-select v-model="secondClass" placeholder="请选择二级类目" style="width:50%;" :disabled="firstClass==''">
					<el-option v-for="item in secondClassList" :key="item.classId" :label="item.className"
						:value="item.className">
					</el-option>
				</el-select>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">平台选择：</span>
				<el-radio-group v-model="deliveryId" @change="zongNoticeTo()">
					<el-radio v-for="(item,index) in companyList" :key="index" :label="item.delivery_id">
						{{item.delivery_name}}
					</el-radio>
					<!-- <el-radio :label="2">饿了么</el-radio> -->
				</el-radio-group>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">配送金额：</span>
				<span style="color: red;">{{zonge}}</span>
				<el-button type="primary" @click="zongNoticeTo()" :loading="loading" size="mini"
					style="margin-left: 30px;">计算价格</el-button>
				<div v-if="resultmsg!=''" style="color: red;margin-left: 200px;"> * {{resultmsg}}</div>

			</div>

			<div slot="footer" class="dialog-footer">
				<el-button>取 消</el-button>
				<el-button type="primary" @click="souNoticeTo()">创建订单</el-button>
			</div>

		</el-dialog>
		<!-- 配送信息 -->
		<el-dialog title="配送信息" :visible.sync="dialogFormVisible3" center>
			<div class="block">
				配送平台：{{wuliuDate.delivery_name}}
			</div>
			<div class="block">
				配送单号：{{wuliuDate.waybill_id}}
			</div>
			<!-- <div class="block" v-if="wuliuDate.agent_info">
				 <el-steps direction="vertical" :active="1" :reverse="reverse">
				    <el-step v-for="(activity, index) in wuliuDate.agent_info" :key="index" :title="activity.time" :description="activity.status"></el-step>
				    
				  </el-steps>
			</div> -->
			<div class="block">
				配送状态：{{wuliuDate.orderStatusDescribe}}
			</div>
			<div>
				<div id="container1" style="width:95%;height:80vh;margin-left: 2.5%;"></div>
			</div>
		</el-dialog>
		<!-- 异常收货 -->
		<el-dialog title="异常收货" :visible.sync="dialogFormVisible4" center>
			<div style="margin-bottom: 10px;">
				<span
					style="width: 200px;display: inline-block;text-align: right;position: relative;top: -65px;">异常原因：</span>
				<el-input style="width:50%;" type="textarea" rows="4" v-model="remark" placeholder="请输入异常原因">
				</el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible4 = false">取 消</el-button>
				<el-button type="primary" @click="yichangClick()">确 定</el-button>
			</div>
		</el-dialog>
		<!-- 取消订单 -->
		<el-dialog title="取消订单" :visible.sync="dialogFormVisible5" center>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">取消原因：</span>
				<el-select v-model="cancelReasonId" placeholder="请选择一级类目" style="width:50%;" @change="firstBtn">
					<el-option v-for="item in cancelReasonList" :key="item.value" :label="item.label"
						:value="item.value">
					</el-option>
				</el-select>
			</div>
			<div style="margin-bottom: 10px;" v-if="cancelReasonId==6">
				<span
					style="width: 200px;display: inline-block;text-align: right;position: relative;top: -65px;">其他原因：</span>
				<el-input style="width:50%;" type="textarea" rows="4" v-model="remark" placeholder="请输入其他原因">
				</el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible5 = false">取 消</el-button>
				<el-button type="primary" @click="quxiaoClick()">确 定</el-button>
			</div>
		</el-dialog>
		<!-- 修改收货信息 -->
		<el-dialog :title="titlesX" :visible.sync="dialogFormVisible6" center>

			<div style="margin-bottom: 10px;" v-if="descritionType==1">
				<span
					style="width: 200px;display: inline-block;text-align: right;position: relative;top: -65px;">备注信息：</span>
				<el-input style="width:50%;" type="textarea" rows="4" v-model="remark" placeholder="请输入备注信息">
				</el-input>
			</div>
			<div style="margin-bottom: 10px;" v-if="descritionType==2">
				<span style="width: 200px;display: inline-block;text-align: right;">收货人姓名：</span>
				<el-input style="width:50%;" v-model="consignee" placeholder="请输入收货人姓名">
				</el-input>
			</div>
			<div style="margin-bottom: 10px;" v-if="descritionType==2">
				<span style="width: 200px;display: inline-block;text-align: right;">收货人电话：</span>
				<el-input style="width:50%;" v-model="mobileS" placeholder="请输入收货人电话">
				</el-input>
			</div>
			<div style="margin-bottom: 10px;" v-if="descritionType==2">
				<span style="width: 200px;display: inline-block;text-align: right;">城市：</span>
				<el-cascader style="width:50%" size="large" :options="options" ref="cascaderAddr" v-model="storeAddress"
					:placeholder="storeAddre" @change="handleChange55" :value="storeAddre">
				</el-cascader>
			</div>
			<!-- <div style="margin-bottom: 10px;" v-if="descritionType==2">
				<span
					style="width: 200px;display: inline-block;text-align: right;position: relative;top: -65px;">收货人地址(省/市/区/街道办)：</span>
				<el-input style="width:50%;" type="textarea" rows="4" v-model="provinces" placeholder="请输入收货人地址(省/市/区/街道办)">
				</el-input>
			</div> -->
			<div style="margin-bottom: 10px;" v-if="descritionType==2">
				<span style="width: 200px;display: inline-block;text-align: right;">详细地址：</span>
				<el-input style="width:50%;" v-model="detailD" placeholder="请输入详细地址">
				</el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible6 = false">取 消</el-button>
				<el-button type="primary" @click="xgbeizhuClick()">确 定</el-button>
			</div>
		</el-dialog>
		<!-- 买家信息 -->
		<el-dialog title="买家信息" :visible.sync="dialogFormVisibleXx" center>
			<el-row>
				<el-col :span="12" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">收货人姓名</div>
							<div class="text_color">{{shouhuoren.consignee}}</div>
						</div>
					</div>
				</el-col>
				<el-col :span="12" class="cards">
					<div class="box">
						<div class="box_num">
							<div class="box_color">收货人电话</div>
							<div class="text_color">{{shouhuoren.mobile}}</div>
						</div>
					</div>
				</el-col>
				<el-col :span="24" class="cards">
					<div class="box">
					 <div class="box_num">
							<div class="box_color">收货人地址</div>
							<div class="text_color">{{shouhuoren.provinces}}{{shouhuoren.city}}{{shouhuoren.district}}{{shouhuoren.detail}}</div>
						</div>
					</div>
				</el-col>
			</el-row>
		</el-dialog>
		</el-tabs>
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
				size: 10,
				page: 1,
				id: '',
				orderNum: '',
				title: '',
				mobile: '',
				isExpress: '',
				status: 0,
				orderType: 0,
				orderTypes: [{
						value: 0,
						label: '全部'
					},
					{
						value: 1,
						label: '普通订单'
					}
				],
				sumincome: '',
				income: '',
				wxincome: '',
				zfbincome: '',
				yueicome: '',
				ordersum0: '',
				ordersum1: '',
				ordersum2: '',
				expressName: '',
				expressNumber: '',
				refusedRefund: '',
				tableData2: [],
				info: {
					stockDate: this.getNowTime(), //日期
				},
				way: 3,
				ways: [{
					value: 3,
					label: '按天查询'
				}, {
					value: 2,
					label: '按月查询'
				}, {
					value: 1,
					label: '按年查询'
				}],
				statusmain: [{
						value: 0,
						label: '全部'
					},
					{
						value: 1,
						label: '待付款'
					},
					{
						value: 2,
						label: '待发货'
					},
					{
						value: 3,
						label: '已发货'
					},
					{
						value: 4,
						label: '已收货'
					},
					{
						value: 5,
						label: '已取消'
					},
					{
						value: 6,
						label: '退款中'
					},
					{
						value: 7,
						label: '已退款'
					},
					{
						value: 8,
						label: '已驳回'
					},
					{
						value: 10,
						label: '已评价'
					},
					{
						value: 11,
						label: '已同意退款待上传退款单号'
					},
					{
						value: 12,
						label: '用户已上传单号待商家确认'
					}
				],
				checkBoxData: [], //多选框选择的值
				userId: '',
				userHead: '',
				userName: '',
				storeId: 0,
				storeHead: '',
				storeName: '省钱兄自营',
				formLabelWidth: '200px',
				activeName: 'first',
				tableDataLoading: false,
				dialogFormVisible: false,
				dialogFormVisible1: false,
				dialogFormVisible2: false,
				dialogFormVisible3: false,
				dialogFormVisible4: false,
				dialogFormVisible5: false,
				dialogFormVisible6: false,
				tableData: [],
				userData: {},
				totalMoney: 0,
				info: {
					stockDate: this.getNowTime(), //日期
				},
				info2: {
					stockDate2: this.getNowTime2(), //日期
				},
				startTime: '',
				endTime: '',
				sendWay: '',
				sendWaymain: [{
					value: '',
					label: '全部'
				}, {
					value: 1,
					label: '到店自提'
				}, {
					value: 2,
					label: '快递配送'
				}],
				companyList: [],
				deliveryId: '',
				orderId: '',
				receivingName: '',
				receivingPhone: '',
				receivingAddress: '',
				firstClass: '',
				secondClass: '',
				firstClassList: [],
				secondClassList: [],
				weight: '',
				zonge: 0,
				loading: false,
				className: '',
				resultmsg: '',
				deliveryToken: '',
				wuliuDate: {},
				reverse: true,
				shopName: '',
				shopPhone: '',
				shopDizhi: '',
				shop_lng: '',
				shop_lat: '',
				remark: '',
				cancelReasonList: [{
						value: 1,
						label: '暂时不需要邮寄'
					}, {
						value: 2,
						label: '价格不合适'
					}, {
						value: 3,
						label: '订单信息有误，重新下单'
					},
					{
						value: 4,
						label: '骑手取货不及时'
					}, {
						value: 5,
						label: '骑手配送不及时'
					}, {
						value: 6,
						label: '其他原因'
					}
				],
				cancelReasonId: '',
				// 地图相关
				longitude: '', //经度
				latitude: '', //维度
				loadingMap: true,
				BMap: '',
				map: '',
				geoc: '',
				keyword: '',
				showMap: false,
				pointLngLat: '',
				center: {
					lng: 108.948024,
					lat: 34.263161
				},
				lng: 108.948024,
				lat: 34.263161,

				province: '',
				city: '', //市
				district: '', //区
				options: regionData,
				storeAddress: [],
				storeAddre: '请选择城市',
				shopCover: '',
				shopTypenum: [],
				typeDatas2: [],
				shopType: '',
				geometries: [],
				lists: [],
				index1: 0,
				value1: '',
				detail: '',
				classDatas: [],
				loading: false,
				list: [],
				descritionType: 1,
				consignee: '',
				mobileS: '',
				provinces: '',
				detailD: '',
				titlesX: '修改备注信息',
				dialogFormVisibleXx:false,
				shouhuoren:{},
				chatNumDhh:0,
				chatNumDtk:0,

			}
		},
		filters: {
			numFilter(value) {
				let realVal = ''
				if (!isNaN(value) && value !== '') {
					// 截取当前数据到小数点后两位
					realVal = parseFloat(value).toFixed(2)
				} else {
					realVal = '--'
				}
				return realVal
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
			// 多选
			changeFun(val) {
				this.checkBoxData = val;
			},
			// 刷新
			refresh() {
				this.dataSelect()
			},
			// 订单评价跳转
			discuss(index, rows) {
				this.$router.push({
					path: '/orderDiscuss',
					query: {
						orderId: rows.id
					}
				});
			},
			// 详情跳转
			updates(userId) {
				if (userId) {
					this.$router.push({
						path: '/userDetail',
						query: {
							userId: userId
						}
					})
				}

			},
			// 发货
			colonelClick(rows) {
				if (rows.isExpress == 2) {
					this.id = rows.id
					this.$http({
						url: this.$http.adornUrl2('/orders/expressVirtual'),
						method: 'get',
						params: this.$http.adornParams({
							'id': rows.id
						})
					}).then(({
						data
					}) => {
						if (data.status == 0) {
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'error',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						}
					})
				} else {
					this.dialogFormVisible = true
					this.id = rows.id
				}
			},
			// 发货弹框
			deliverNoticeToF(row) {
				this.ordersId = row.id
				if (row.provinces && row.provinces != '') {
					this.expressName = ''
					this.expressNumber = ''
					this.dialogFormVisible = true
				} else {
					this.$message({
						message: '暂无收货地址，请先添加收货地址！',
						type: 'error',
						duration: 1500,
						onClose: () => {}
					})
				}

			},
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
				this.$http({
					url: this.$http.adornUrl2('/orders/express'),
					method: 'get',
					params: this.$http.adornParams({
						'id': this.ordersId,
						'expressName': this.expressName,
						'expressNumber': this.expressNumber
					})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.dialogFormVisible = false
						let returnData = data.data;
						this.orderName = returnData.expressName
						this.orderNumber = returnData.expressNumber
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.expressName = ''
								this.expressNumber = ''
								this.dataSelect()
							}
						})
					}else{
						this.$message({
							message: data.msg,
							type: 'error',
							duration: 1500,
							onClose: () => {
							}
						})
					}
				})
			},
			// 退款
			refundClick(row) {
				var datas = {}
				if (row.status != 6 && row.status != 12) {
					datas.isAdmin = 1
					datas.ordersId = row.id
				} else {
					datas.ordersId = row.id
				}
				this.$confirm(`确定退款?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2('/orders/refundMoney'),
						method: 'get',
						params: this.$http.adornParams(datas)
					}).then(({
						data
					}) => {
						if (data.status == 0) {
							this.$message({
								message: '退款成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						}
						if (data.status == -1) {
							this.$message({
								message: data.msg,
								type: 'error',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						}
					})
				}).catch(() => {})
			},
			// 联系买家
			contact(row) {
				this.shouhuoren = row
				this.dialogFormVisibleXx = true
				
				return
				this.userId = row.userId;
				this.$http({
					url: this.$http.adornUrl2(`/user/${row.userId}`),
					method: "get",
					params: this.$http.adornParams({}),
				}).then(({
					data
				}) => {
					let returnData = data.data;
					if (returnData == null) {
						this.$message({
							message: "用户信息不正确",
							type: "error",
							duration: 1500,
						});
					} else {
						this.userHead = returnData.image_url;
						this.userName = returnData.nickName;
						this.contactSelect();
					}
				});
			},
			contactSelect() {
				this.$http({
					url: this.$http.adornUrl2("/chat/save"),
					method: "post",
					data: this.$http.adornData({
						userId: this.userId,
						userHead: this.userHead,
						userName: this.userName,
						storeId: this.storeId,
						storeHead: this.storeHead,
						storeName: this.storeName,
					}),
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						console.log("data :>> ", data.userName);
						this.$confirm(`联系买家${data.data.userName}?`, "提示", {
							confirmButtonText: "确定",
							cancelButtonText: "取消",
							type: "warning",
						}).then(() => {
							this.$router.push({
								path: "/vueMchat",
								query: {
									userId: data.data.userId,
									userName: data.data.userName
								}
							});
						});
					}
				});
			},
			// 拒绝退款
			refuseClick(row) {
				this.ordersId = row.id
				this.dialogFormVisible1 = true
			},
			refuseNoticeTo() {
				if (this.refusedRefund == '') {
					this.$message({
						message: '请输入拒绝退款理由',
						type: 'error',
						duration: 1500,
						onClose: () => {
							this.refusedRefund = ''
							this.dataSelect()
						}
					})
				} else {
					this.$http({
						url: this.$http.adornUrl2('/orders/refusedRefund'),
						method: 'get',
						params: this.$http.adornParams({
							'ordersId': this.ordersId,
							'refusedRefund': this.refusedRefund,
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
								this.refusedRefund = ''
								this.dataSelect()
							}
						})
					})
				}

			},
			// 同意退货退款
			refundClickTh(row) {
				this.$confirm(`确定要同意退货?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2('/orders/refundMoney'),
						method: 'get',
						params: this.$http.adornParams({
							'ordersId': row.id
						})
					}).then(({
						data
					}) => {
						if (data.status == 0) {
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'error',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						}
					})
				}).catch(() => {})
			},
			// 取消订单
			quxiaoOrder(row){
				this.$confirm(`确定要取消订单吗?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2('/orders/cancel'),
						method: 'get',
						params: this.$http.adornParams({
							'id': row.id
						})
					}).then(({
						data
					}) => {
						if (data.status == 0) {
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'error',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						}
					})
				}).catch(() => {})
			},
			// 详情
			orderDetails(id) {
				this.$router.push({
					path: '/orderDetails',
					query: {
						id: id
					}
				})
			},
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
			// 日期选择
			animeDat(value) {
				let vanumber = value
				if (vanumber === 3) {
					this.moneySelect()
					this.orderSelect()
				}
				if (vanumber === 2) {
					this.info.stockDate = this.info.stockDate.substring(0, 7)
					this.moneySelect()
					this.info.stockDate = this.getNowTime()
				}
				if (vanumber === 1) {
					this.info.stockDate = this.info.stockDate.substring(0, 4)
					this.moneySelect()
					this.info.stockDate = this.getNowTime()
				}
			},
			timeDate() {
				this.moneySelect()
				this.orderSelect()
			},
			handleSizeChange(val) {
				this.size = val;
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val;
				this.dataSelect()
			},
			handleSizeChange2(val) {
				this.size = val;
				this.dataSelect2()
			},
			handleCurrentChange2(val) {
				this.page = val;
				this.dataSelect2()
			},
			handleClick(tab, event) {
				console.log(tab)
				if (tab._props.label == '全部订单') {
					this.status = 0
					this.orderType = 0
					this.size = 10
					this.page = 1
					this.dataSelect()
				}
				if (tab._props.label == '待发货订单') {
					this.size = 10
					this.page = 1
					this.status = 2
					this.orderType = 0
					this.dataSelect()
					this.xianshi()
				}
				if (tab._props.label == '待退款订单') {
					this.size = 10
					this.page = 1
					this.status = 6
					this.orderType = 0
					this.dataSelect()
				}
				if (tab._props.label == '待核销订单') {
					this.orderNum = ''
					this.mobile = ''
					this.size = 10
					this.page = 1
					this.status = 3
					this.isExpress = 3
					this.orderType = 0
					this.dataSelect2()
				}
				if (tab._props.label == '已核销订单') {
					this.orderNum = ''
					this.mobile = ''
					this.size = 10
					this.page = 1
					this.status = 4
					this.isExpress = 3
					this.orderType = 0
					this.dataSelect2()
				}
			},
			//搜索
			select() {
				this.page = 1
				this.size = 10
				this.dataSelect()
			},
			cleans() {
				this.orderNum = ''
				this.status = 0
				this.orderType = 0
				this.startTime = ''
				this.detail = ''
				this.mobile = ''
				this.endTime = ''
				this.sendWay = ''
				this.expressNumber = ''
				this.dataSelect()
			},
			select2() {
				this.page = 1
				this.size = 10
				this.dataSelect2()
			},
			cleans2() {
				this.orderNum = ''
				this.mobile = ''
				this.orderType = 0
				this.startTime = ''
				this.detail = ''
				this.endTime = ''
				this.dataSelect2()
			},
			refresh2() {
				this.dataSelect2()
			},
			// 获取订单数据
			dataSelect() {
				let page = this.page - 1
				this.tableDataLoading = true
				this.totalMoney = 0
				var endTime = this.endTime
				if (this.endTime != '') {
					endTime = this.endTime + " 23:59:59"
				}
				this.$http({
					url: this.$http.adornUrl2('/orders/list'),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'size': this.size,
						'orderNum': this.orderNum,
						'status': this.status,
						'orderType': this.orderType,
						'startTime': this.startTime,
						'endTime': endTime,
						'sendWay': this.sendWay,
						'mobile': this.mobile,
						'details': this.detail,
						'expressNumber':this.expressNumber
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					for (var i in data.data.content) {
						if (data.data.content[i].payMoney) {
							this.totalMoney = this.totalMoney + data.data.content[i].payMoney
						}
					}
					let returnData = data.data;
					this.tableData = returnData
				})
			},
			// 获取待核销订单数据
			dataSelect2() {
				let page = this.page - 1
				this.totalMoney = 0
				this.tableDataLoading = true
				var endTime = this.endTime
				if (this.endTime != '') {
					endTime = this.endTime + " 23:59:59"
				}
				this.$http({
					url: this.$http.adornUrl2('/orders/list'),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'size': this.size,
						'orderNum': this.orderNum,
						'status': this.status,
						'title': this.title,
						'mobile': this.mobile,
						'isExpress': this.isExpress,
						'orderType': this.orderType,
						'startTime': this.startTime,
						'endTime': endTime
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					for (var i in data.data.content) {
						if (data.data.content[i].payMoney) {
							this.totalMoney = this.totalMoney + data.data.content[i].payMoney
						}
					}
					let returnData = data.data;
					this.tableData2 = returnData
				})
			},
			// 批量核销
			volume(id) {
				var ids = id ? [id] : this.checkBoxData.map(item => {
					return item.id
				})
				for (var i in ids) {
					this.$http({
						url: this.$http.adornUrl2('/orders/isExpress'),
						method: 'get',
						params: this.$http.adornParams({
							'ids': ids[i]
						})
					}).then(({
						data
					}) => {
						this.$message({
							message: '批量核销成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect2()
							}
						})
					})
				}
			},
			// 核销
			volumeOne(row) {
				this.$confirm(`确定核销此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2('/orders/isExpress'),
						method: 'get',
						params: this.$http.adornParams({
							'ids': row.id
						})
					}).then(({
						data
					}) => {
						this.$message({
							message: '核销成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect2()
							}
						})
					})
				}).catch(() => {})
			},
			// 导出
			exportBtn() {
				// if (this.endTime == '') {
				// 	this.endTime = this.info.stockDate
				// }
				// if (this.startTime == '') {
				// 	this.startTime = this.info2.stockDate2
				// }
				var endTime = this.endTime
				if (this.endTime != '') {
					endTime = this.endTime + " 23:59:59"
				}
				this.$http({
					url: this.$http.adornUrl2('/orders/listExcel'),
					method: 'get',
					responseType: 'blob',
					params: this.$http.adornParams({
						'orderNum': this.orderNum,
						'status': this.status,
						'orderType': this.orderType,
						'startTime': this.startTime,
						'endTime': endTime,
						'details': this.detail

					})
				}).then(({
					data
				}) => {
					let blob = new Blob([data], {
						type: 'application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
					})
					if (window.navigator.msSaveOrOpenBlob) {
						navigator.msSaveBlob(blob)
					} else {
						let url = window.URL.createObjectURL(blob)
						let elink = document.createElement('a')
						elink.download = '订单列表.xlsx'
						elink.style.display = 'none'
						elink.href = url
						document.body.appendChild(elink)
						elink.click()
						document.body.removeChild(elink)
					}
				})
			},
			exportBtnH() {
				var endTime = this.endTime
				if (this.endTime != '') {
					endTime = this.endTime + " 23:59:59"
				}
				this.$http({
					url: this.$http.adornUrl2('/orders/listExcel'),
					method: 'get',
					responseType: 'blob',
					params: this.$http.adornParams({
						// 'page': page,
						// 'size': this.size,
						'orderNum': this.orderNum,
						'status': this.status,
						'title': this.title,
						'mobile': this.mobile,
						'isExpress': this.isExpress,
						'orderType': this.orderType,
						'startTime': this.startTime,
						'endTime': endTime,


					})
				}).then(({
					data
				}) => {
					let blob = new Blob([data], {
						type: 'application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
					})
					if (window.navigator.msSaveOrOpenBlob) {
						navigator.msSaveBlob(blob)
					} else {
						let url = window.URL.createObjectURL(blob)
						let elink = document.createElement('a')
						elink.download = '订单列表.xlsx'
						elink.style.display = 'none'
						elink.href = url
						document.body.appendChild(elink)
						elink.click()
						document.body.removeChild(elink)
					}
				})
			},
			// 确认收货
			shouClick(row) {
				this.$confirm(`此操作仅限不需要发货商品订单可用！点击确认收货后，订单状态将变为已收货，若用户进行投诉，该商户将会被封号，同时也无法进行提现，请谨慎操作，是否继续确认收货?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2('/orders/confirm'),
						method: 'get',
						params: this.$http.adornParams({
							'id': row.id
						})
					}).then(({
						data
					}) => {
						if (data.status == 0) {
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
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
				}).catch(() => {})
			},
			// 打印订单
			dayinClick(row) {
				// this.$confirm(`确定已收货?`, '提示', {
				// 	confirmButtonText: '确定',
				// 	cancelButtonText: '取消',
				// 	type: 'warning'
				// }).then(() => {
				this.$http({
					url: this.$http.adornUrl2('/orders/printOrders'),
					method: 'get',
					params: this.$http.adornParams({
						'id': row.id
					})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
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
				// }).catch(() => {})
			},
			// 呼叫跑腿
			hujiaoClick(row) {
				this.deliveryId = ''
				this.weight = ''
				this.firstClass = ''
				this.secondClass = ''
				this.deliveryToken = ''

				this.orderId = row.id
				this.receivingName = row.consignee
				this.receivingPhone = row.mobile
				this.receivingAddress = row.provinces + row.detail
				this.gongsiNoticeTo()
				this.firstClassNoticeTo()
				this.dialogFormVisible2 = true
			},
			// 获取第三方公司
			gongsiNoticeTo() {
				this.$http({
					url: this.$http.adornUrl2('/admin/InstantDelivery/getBusinessShop'),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.companyList = data.data
					}

				})
			},
			// :[],
			// 一级类目
			firstClassNoticeTo() {
				this.$http({
					url: this.$http.adornUrl2('/cargoClass/selectCargoClassList'),
					method: 'get',
					params: this.$http.adornParams({
						'parentId': 0,
					})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.firstClassList = data.data
					}

				})
			},
			firstBtn(e) {
				console.log(e, this.firstClass)
				var arr = []
				arr = e.split(',')
				this.className = arr[1]
				this.firstClass = arr[0]
				this.secondClass = ''
				this.secondClassNoticeTo()
			},
			classNamebtn(classId) {
				console.log(classId)
				this.className = classId
			},
			// 二级类目
			secondClassNoticeTo() {
				this.$http({
					url: this.$http.adornUrl2('/cargoClass/selectCargoClassList'),
					method: 'get',
					params: this.$http.adornParams({
						'parentId': this.className,
					})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.secondClassList = data.data
					}

				})
			},
			// 计算价格
			zongNoticeTo() {
				if (this.weight == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入重量',
						type: 'warning'
					});
					return
				}
				if (this.firstClass == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择一级类目',
						type: 'warning'
					});
					return
				}
				if (this.secondClass == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择二级类目',
						type: 'warning'
					});
					return
				}
				if (this.deliveryId == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择平台',
						type: 'warning'
					});
					return
				}
				this.loading = true
				this.$http({
					url: this.$http.adornUrl2('/admin/InstantDelivery/insertThirdPreOrder'),
					method: 'post',
					params: this.$http.adornParams({
						'deliveryId': this.deliveryId,
						'orderId': this.orderId,
						'weight': this.weight,
						'firstClass': this.firstClass,
						'secondClass': this.secondClass,
					})
				}).then(({
					data
				}) => {
					this.loading = false
					if (data.status == 0) {
						this.zonge = data.data.fee
						this.deliveryToken = data.data.delivery_token
						if (data.data.resultcode != 0) {

							this.resultmsg = data.data.resultmsg
						} else {
							this.resultmsg = ''
						}

						// this.secondClassList = data.data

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
			// 生成订单
			souNoticeTo() {
				this.$http({
					url: this.$http.adornUrl2('/admin/InstantDelivery/insertThirdOrder'),
					method: 'post',
					params: this.$http.adornParams({
						'deliveryId': this.deliveryId,
						'orderId': this.orderId,
						'weight': this.weight,
						'firstClass': this.firstClass,
						'secondClass': this.secondClass,
						'deliveryToken': this.deliveryToken
					})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.$message({
							message: '创建成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.deliveryId = ''
								this.orderId = ''
								this.weight = ''
								this.firstClass = ''
								this.secondClass = ''
								this.deliveryToken = ''
								this.dialogFormVisible2 = false
								this.dataSelect()
							}
						})

						// this.secondClassList = data.data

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
			// 获取店铺经纬度
			shopDel() {
				// 地址
				this.$http({
					url: this.$http.adornUrl2('/common/type/330'),
					method: 'get',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.shopDizhi = data.data.value

					}
				})
				// 经纬度
				this.$http({
					url: this.$http.adornUrl2('/common/type/331'),
					method: 'get',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						var shoplnglat = data.data.value.split(',')
						this.shop_lng = shoplnglat[0]
						this.shop_lat = shoplnglat[1]
						console.log(this.shop_lng, this.shop_lat)
					}
				})
				// 店铺电话
				this.$http({
					url: this.$http.adornUrl2('/common/type/332'),
					method: 'get',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.shopPhone = data.data.value
					}
				})
				// 店铺名
				this.$http({
					url: this.$http.adornUrl2('/common/type/334'),
					method: 'get',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.shopName = data.data.value
					}
				})
			},
			// 配送信息
			peisongClick(row) {
				this.$http({
					url: this.$http.adornUrl2('/admin/InstantDelivery/getOrderInfo'),
					method: 'get',
					params: this.$http.adornParams({
						'orderId': row.id,
					})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.wuliuDate = data.data
						this.longitude = data.data.rider_lng
						this.latitude = data.data.rider_lat
						var arr1 = []
						var obj = {}
						var obj1 = {}
						var obj2 = {}
						obj['position'] = new qq.maps.LatLng(data.data.rider_lat, data.data.rider_lng)
						obj1['position'] = new qq.maps.LatLng(this.shop_lat, this.shop_lng)
						obj2['position'] = new qq.maps.LatLng(row.latitude, row.longitude)

						arr1.push(obj)
						arr1.push(obj1)
						arr1.push(obj2)
						this.lists = arr1
						console.log('this.lists', this.lists)
						this.setMap()
						this.dialogFormVisible3 = true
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
			//定位获得当前位置信息
			getMyLocation() {
				var geolocation = new qq.maps.Geolocation("ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75", "来点小收入");
				geolocation.getIpLocation(this.showPosition, this.showErr);
			},
			showPosition(position) {
				this.setMap();
			},
			showErr(e) {
				this.getMyLocation(); //定位失败再请求定位，测试使用
			},
			//位置信息在地图上展示
			setMap() {
				var center = new qq.maps.LatLng(this.latitude, this.longitude);
				var map = new qq.maps.Map(document.getElementById("container1"), {
					center: center,
					zoom: 20
				});
				var infoWin = new qq.maps.InfoWindow({
					map: map
				});
				// var latlngs = [
				//     new qq.maps.LatLng(39.91374, 116.37333),
				//     new qq.maps.LatLng(39.91347, 116.39336),
				//     new qq.maps.LatLng(39.90184, 116.41306)
				// ];
				var latlngs = this.lists

				//根据图片大小调整 界点
				var anchor = new qq.maps.Point(0, 39),
					size = new qq.maps.Size(42, 68),
					origin = new qq.maps.Point(0, 0),
					markerIcon = new qq.maps.MarkerImage(
						"https://pt2.0.xianmxkj.com/file/uploadPath/2022/01/25/5fa97fc6845cff012b9f2ae755445b7c.png",
						// size,
						// origin,
						// anchor
					);
				var anchor1 = new qq.maps.Point(0, 39),
					size1 = new qq.maps.Size(42, 68),
					origin1 = new qq.maps.Point(0, 0),
					markerIcon1 = new qq.maps.MarkerImage(
						"https://dangao.canmoujiang.com/file/uploadPath/2022/08/30/6de1f8fd8106a544f00ade025bf7bc46.png",
						size1,
						origin1,
						anchor1
					);
				var anchor2 = new qq.maps.Point(0, 39),
					size2 = new qq.maps.Size(42, 68),
					origin2 = new qq.maps.Point(0, 0),
					markerIcon2 = new qq.maps.MarkerImage(
						"https://dangao.canmoujiang.com/file/uploadPath/2022/08/30/d7791a7411bc44f8da5f42793118118f.png",
						size2,
						origin2,
						anchor2
					);

				for (var i = 0; i < latlngs.length; i++) {
					(function(n) {
						//实例标注
						var marker = new qq.maps.Marker({
							position: latlngs[n].position,
							map: map
						});
						//设置每个标注的样式
						if (i == 0) {
							marker.setIcon(markerIcon);
						}
						if (i == 1) {
							marker.setIcon(markerIcon1);
						}
						if (i == 2) {
							marker.setIcon(markerIcon2);
						}

						//标注点击事件
						qq.maps.event.addListener(marker, 'click', function() {
							console.log('nnnnnnnn', latlngs[n].styleId)
							var that = this
							// window.location.href = "/userDetail?userId=" + latlngs[n].styleId;
							// hash变化时触发
							window.onhashchange = function() {
								//  console.log('current hash:', window.location.hash);
							}

						});
					})(i);
				}

			},
			yichangBtn(row) {
				this.orderId = row.id
				this.remark = ''
				this.dialogFormVisible4 = true
			},
			// 异常收货
			yichangClick() {
				// this.$confirm(`确定该订单为异常收货?`, '提示', {
				// 	confirmButtonText: '确定',
				// 	cancelButtonText: '取消',
				// 	type: 'warning'
				// }).then(() => {
				this.$http({
					url: this.$http.adornUrl2('/admin/InstantDelivery/abnormalConfirm'),
					method: 'post',
					params: this.$http.adornParams({
						'orderId': this.orderId,
						'remark': this.remark
					})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisible4 = false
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
				// }).catch(() => {})
			},
			// 取消订单
			quxiaoBtn(row) {
				this.orderId = row.id
				this.remark = ''
				this.cancelReasonId = ''
				this.dialogFormVisible5 = true
			},
			// 异常收货
			quxiaoClick() {

				// 
				var moneys = 0
				this.$http({
					url: this.$http.adornUrl2('/admin/InstantDelivery/preCancelOrder'),
					method: 'post',
					params: this.$http.adornParams({
						'orderId': this.orderId,
						'cancelReason': this.remark,
						'cancelReasonId': this.cancelReasonId
					})
				}).then(({
					data
				}) => {

					if (data.status == 0) {
						if (data.data.deduct_fee && data.data.deduct_fee != '') {
							moneys = data.data.deduct_fee
						}

						this.quxiao(moneys)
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
			quxiao(money) {
				var text = '取消当前订单，将扣除' + money + '元手续费，是否继续取消？'
				// 确认提醒
				this.$confirm(text, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2('/admin/InstantDelivery/cancelOrder'),
						method: 'post',
						params: this.$http.adornParams({
							'orderId': this.orderId,
							'cancelReason': this.remark,
							'cancelReasonId': this.cancelReasonId
						})
					}).then(({
						data
					}) => {
						if (data.status == 0) {
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dialogFormVisible5 = false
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
				}).catch(() => {})
			},
			// 备注弹框
			beizhuClick(row, index) {
				this.descritionType = index
				this.orderId = row.id
				this.remark = row.descrition
				this.value1 = row.startTime
				this.consignee = row.consignee
				this.mobileS = row.mobile
				this.provinces = row.provinces
				this.city = row.city
				this.district = row.district
				this.detailD = row.detail
				this.storeAddress = []
				this.storeAddre = row.provinces + '/' + row.city + '/' + row.district
				if (this.descritionType == 1) {
					this.titlesX = '修改备注信息'
				} else {
					this.titlesX = '修改收货信息'
				}

				this.dialogFormVisible6 = true
			},
			xgbeizhuClick() {
				var datas = {}
				datas.id = this.orderId
				if (this.descritionType == 1) {
					var url = '/orders/updateOrdersBody'
					datas.descrition = this.remark
				}
				if (this.descritionType == 2) {
					var url = '/orders/updateOrdersAddress'
					datas.consignee = this.consignee
					datas.mobile = this.mobileS
					datas.provinces = this.provinces
					datas.city = this.city
					datas.district = this.district
					datas.detail = this.detailD
				}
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
								this.value1 = ''
								this.remark = ''
								this.orderId = ''
								this.consignee = ''
								this.mobileS = ''
								this.provinces = ''
								this.city = ''
								this.district = ''
								this.detailD = ''
								this.dialogFormVisible6 = false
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
			// 快递信息
			xianshi() {
				this.$http({
					url: this.$http.adornUrl2('/common/type/367'),
					method: 'get',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						var datas = data.data.value.split(',')
						this.classDatas = datas
						this.list = this.classDatas
					}
				})
			},
			remoteMethod(query) {
				if (query !== '') {
					this.loading = true;
					setTimeout(() => {
						this.loading = false;
						this.classDatas = this.list.filter(item => {
							return item.toLowerCase()
								.indexOf(query.toLowerCase()) > -1;
						});
					}, 200);
				} else {
					this.classDatas = this.list
				}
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
		},
		mounted() {
			this.shopDel()
			this.dataSelect()
			this.xianshi()
			setInterval(() => {
				if(this.$cookie.get('numberDhh')){
					this.chatNumDhh = this.$cookie.get('numberDhh')
				}
				if(this.$cookie.get('numberDtk')){
					this.chatNumDtk = this.$cookie.get('numberDtk')
				}
			}, 1000)
		}
	};
</script>
<style scoped="scoped">
.order-page {
	padding: 0;
}

.order-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.order-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.order-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.order-tabs {
	margin-bottom: 0;
}

.order-tabs >>> .el-tabs__header {
	margin-bottom: 12px;
}

.order-tabs >>> .el-tabs__item.is-active {
	color: #FE580D;
}

.order-tabs >>> .el-tabs__active-bar {
	background-color: #FE580D;
}

.order-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.order-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: flex-end;
	gap: 12px;
}

.order-filter__fields {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	flex: 1;
	min-width: 0;
}

.order-filter__item {
	display: flex;
	align-items: center;
	gap: 8px;
}

.order-filter__label {
	flex-shrink: 0;
	font-size: 13px;
	color: #606266;
	white-space: nowrap;
}

.order-filter__input {
	width: 150px;
}

.order-filter__select {
	width: 150px;
}

.order-filter__date {
	width: 160px;
}

.order-filter__actions {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
	flex-shrink: 0;
}

.order-filter__tip {
	margin: 12px 0 0;
	font-size: 12px;
	color: #e6a23c;
	line-height: 1.5;
}

.order-table-card {
	margin-bottom: 0;
}

.order-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.order-table >>> .el-table__body td {
	background: #ffffff;
}

.order-table__stat {
	margin-top: 12px;
	font-size: 14px;
	font-weight: 600;
	color: #b94a48;
}

.order-pagination {
	text-align: center;
	margin-top: 12px;
}

.box {
	height: 110px;
	padding: 24px;
	border: 1px solid #eee;
	margin: 15px 10px;
}

.box_num {
	font-size: 14px;
	color: #FE580D;
}

.box_num .box_color {
	color: #333;
	font-size: 14px;
	margin-bottom: 15px;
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

.order-table-card .el-button+.el-button {
	margin-left: 0;
	margin-top: 5px;
}
</style>
