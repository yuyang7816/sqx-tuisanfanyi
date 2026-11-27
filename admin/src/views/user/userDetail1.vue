<template>
	<div class="nf-page userdetail-page">
		<div class="nf-page-hero userdetail-hero">
			<span class="userdetail-hero__badge">用户管理</span>
			<h2 class="userdetail-hero__title">用户详情</h2>
			<p class="userdetail-hero__desc">查看与管理用户基本信息、消息记录、订单与财务明细</p>
		</div>

		<el-tabs v-model="activeName" @tab-click="handleClick" class="userdetail-tabs">
			<el-tab-pane label="用户详情" name="first">
				<div class="nf-kpi-grid userdetail-kpi">
					<div class="nf-kpi-card">
						<div class="nf-kpi-card__icon"><i class="el-icon-s-order"></i></div>
						<div class="nf-kpi-card__body">
							<div class="nf-kpi-card__label">今日付款数量</div>
							<div class="nf-kpi-card__value"><span>{{nowDayOrderNumber.count1 ? nowDayOrderNumber.count1 : 0}}</span>笔</div>
						</div>
					</div>
					<div class="nf-kpi-card">
						<div class="nf-kpi-card__icon"><i class="el-icon-s-data"></i></div>
						<div class="nf-kpi-card__body">
							<div class="nf-kpi-card__label">本月付款数量</div>
							<div class="nf-kpi-card__value"><span>{{nowDayOrderNumber.count2 ? nowDayOrderNumber.count2 : 0}}</span>笔</div>
						</div>
					</div>
					<div class="nf-kpi-card">
						<div class="nf-kpi-card__icon"><i class="el-icon-money"></i></div>
						<div class="nf-kpi-card__body">
							<div class="nf-kpi-card__label">本月付款金额</div>
							<div class="nf-kpi-card__value"><span>{{nowDayOrderNumber.count3 ? nowDayOrderNumber.count3 : 0}}</span>元</div>
						</div>
					</div>
					<div class="nf-kpi-card">
						<div class="nf-kpi-card__icon"><i class="el-icon-s-finance"></i></div>
						<div class="nf-kpi-card__body">
							<div class="nf-kpi-card__label">上月付款金额</div>
							<div class="nf-kpi-card__value"><span>{{nowDayOrderNumber.count4 ? nowDayOrderNumber.count4 : 0}}</span>元</div>
						</div>
					</div>
				</div>
				<div class="nf-table-card userdetail-detail-card">
				<div class="detailtabel">
					<div class="table_main">
						<table>
							<tbody>
								<tr>
									<th>可提现金额</th>
									<td style="color: rgb(245, 108, 108)">{{tablejifen ? `${tablejifen}元` : '0元'}} <span
											style="color: #FE580D;cursor:pointer;"
											@click="withdraw(tableData.id,tableData.jifen)">提现提醒</span>
										<el-button size="mini" :disabled="!isAuth('userList:updatejf')"
											style="color: #FE580D;background: #fff;border: none;"
											@click="rechargenone(tableData.userId)">修改金额
										</el-button>
									</td>
									<th></th>
									<td class="border-rt"></td>
									<!-- -->
								</tr>
								<tr>
									<th>已邀请人数</th>
									<td>{{totalnum}}人</td>
									<th>编号</th>
									<td class="border-rt">{{tableData.id}}</td>
								</tr>
								<tr>
									<th>微信名称</th>
									<td>{{tableData.nickName}}
										<el-button size="mini" :disabled="!isAuth('userList:update')"
											style="color: #FE580D;background: #fff;border: none;"
											@click="userChange(tableData,1)">修改</el-button>
									</td>
									<th>邀请人</th>
									<td>
										{{tableData.invitation}} <span style="color: #FE580D;cursor:pointer;"
											@click="colonelClick(tableData.invitation)">查看用户详情</span>
									</td>
									<th>小程序mpid</th>
									<td class="border-rt">{{tableData.mpId ? tableData.mpId : '未绑定'}}
									</td>
								</tr>
								<tr>
									<th>支付宝姓名</th>
									<td>{{tableData.zhifubaoName ? tableData.zhifubaoName : '未绑定'}}</td>
									<th>手机号</th>
									<td>{{tableData.phone ? tableData.phone : '未绑定'}}
										<el-button size="mini" :disabled="!isAuth('userList:update')"
											style="color: #FE580D;background: #fff;border: none;"
											@click="userChange(tableData,4)">修改</el-button>
									</td>
									<th>图像</th>
									<td class="border-rt"><img
											:src="tableData.image_url ? tableData.image_url : 'https://www.gomyorder.cn/logo.png'"
											width="80" height="80" />
										<el-button size="mini" :disabled="!isAuth('userList:update')"
											style="color: #FE580D;background: #fff;border: none;"
											@click="userChange(tableData,2)">修改</el-button>
									</td>
								</tr>
								<tr>
									<th>支付宝账号</th>
									<td>{{tableData.zhifubao ? tableData.zhifubao : '未绑定'}}</td>
									<th>性别</th>
									<td>{{tableData.gender == 2 ? '女' : (tableData.gender == 1 ?'男' : '未知') }}</td>
									<th>openId</th>
									<td class="border-rt">{{tableData.openId ? tableData.openId : '未绑定'}}</td>
								</tr>
								<tr>
									<th>备注</th>
									<td>{{tableData.name}}</td>
									<th>所在地址</th>
									<td>
										{{tableData.address ? tableData.address : '未绑定'}}
										<el-button size="mini" :disabled="!isAuth('userList:update')"
											style="color: #FE580D;background: #fff;border: none;"
											@click="userChange(tableData,12)">修改</el-button>
									</td>
								</tr>
								<!-- <tr>
									<th></th>
									<td></td>
									<th></th>
									<td></td>
									<th></th>
									<td class="border-rt"></td>
								</tr> -->
								<tr>
									<th class="border-bt">创建时间</th>
									<td class="border-bt">{{tableData.createAt}}</td>
									<th class="border-bt">用户状态</th>
									<td class="border-bt"><span v-if="tableData.state == 'true'">正常</span>
										<span v-if="tableData.state == 'false'" style="color: #f56c6c;">禁用</span>
										<el-button size="mini" :disabled="!isAuth('userList:updateStatus')"
											style="color: #FE580D;background: #fff;border: none;"
											@click="stateChange(tableData.userId)">更改状态</el-button>
									</td>
									<th class="border-bt"></th>
									<td class="border-bt border-rt"></td>
								</tr>

							</tbody>
						</table>
					</div>
				</div>
				</div>
			</el-tab-pane>
						<el-tab-pane label="用户消息" name="third">
				<div class="nf-table-card userdetail-table-card">
				<el-table v-loading="tableDataLoading" class="userdetail-table" :data="userData.content">
					<el-table-column fixed prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="用户名称">
					</el-table-column>
					<el-table-column prop="title" label="消息标题">
					</el-table-column>
					<el-table-column prop="content" label="消息内容" width="280">
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间">
					</el-table-column>
				</el-table>
				<div class="userdetail-pagination">
					<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="userData.totalElements">
					</el-pagination>
				</div>
				</div>
			</el-tab-pane>
			<el-tab-pane label="订单消息" name="fourth">
				<div class="nf-table-card userdetail-table-card">
				<el-table v-loading="tableDataLoading" class="userdetail-table" :data="userData.content">
					<el-table-column fixed prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="用户名称">
					</el-table-column>
					<el-table-column prop="title" label="消息标题">
					</el-table-column>
					<el-table-column prop="content" label="消息内容" width="280">
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间">
					</el-table-column>
				</el-table>
				<div class="userdetail-pagination">
					<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="userData.totalElements">
					</el-pagination>
				</div>
				</div>
			</el-tab-pane>
						<el-tab-pane label="提现记录" name="sixth">
				<div class="nf-table-card userdetail-table-card">
				<el-table v-loading="tableDataLoading" class="userdetail-table" :data="withdrawData">
					<el-table-column fixed prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="zhifubao" label="支付宝账号">
					</el-table-column>
					<el-table-column prop="zhifubaoName" label="支付宝名称">
					</el-table-column>
					<el-table-column prop="money" label="提现金额">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.money}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="state" label="状态" width="100">
						<template slot-scope="scope">
							<span style="color: #FE580D;cursor: pointer;" v-if="scope.row.state == 0">待转账</span>
							<span v-if="scope.row.state == 1">已转账</span>
							<span v-if="scope.row.state == -1">已退款</span>
						</template>
					</el-table-column>
					<el-table-column prop="orderNumber" label="付款编号">
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间">
					</el-table-column>
					<el-table-column prop="outAt" label="结束时间">
					</el-table-column>
				</el-table>
				</div>
			</el-tab-pane>
									<el-tab-pane label="钱包明细" name="eighth">
				<div class="nf-table-card userdetail-table-card">
				<el-table v-loading="tableDataLoading" class="userdetail-table" :data="walletData.content">
					<el-table-column prop="id" label="编号" width="50">
					</el-table-column>
					<el-table-column prop="title" label="标题" width="120">
					</el-table-column>
					<el-table-column prop="content" label="内容">
					</el-table-column>
					<el-table-column prop="money" label="金额" width="100">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.money}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="180">
					</el-table-column>
				</el-table>
				<div class="userdetail-pagination">
					<el-pagination @size-change="handleSizeChange2" @current-change="handleCurrentChange2"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="walletData.totalElements">
					</el-pagination>
				</div>
				</div>
			</el-tab-pane>
			<el-tab-pane label="充值明细" name="ninth">
				<div class="nf-filter-card userdetail-filter">
					<div class="userdetail-filter__head">筛选条件</div>
					<div class="userdetail-filter__body">
						<div class="userdetail-filter__fields">
							<div class="userdetail-filter__item">
								<span class="userdetail-filter__label">开始时间</span>
								<el-date-picker class="userdetail-filter__date" v-model="startTime" align="right"
									type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
								</el-date-picker>
							</div>
							<div class="userdetail-filter__item">
								<span class="userdetail-filter__label">截止时间</span>
								<el-date-picker class="userdetail-filter__date" v-model="endTime" align="right"
									type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间">
								</el-date-picker>
							</div>
						</div>
						<div class="userdetail-filter__actions">
							<el-button size="small" type="primary" icon="document" @click="timeDate2">查询</el-button>
						</div>
					</div>
				</div>
				<div class="nf-table-card userdetail-table-card">
				<el-table v-loading="tableDataLoading" class="userdetail-table" :data="rechargeData">
					<el-table-column fixed prop="id" label="编号" width="50">
					</el-table-column>
					<el-table-column prop="orderId" label="充值订单号" width="200">
					</el-table-column>
					<el-table-column prop="money" label="充值金额">
					</el-table-column>
					<el-table-column prop="userId" label="用户ID">
					</el-table-column>
					<el-table-column label="分类">
						<template slot-scope="scope">
							<span style="color: #FE580D;cursor: pointer;" v-if="scope.row.classify == 1">微信</span>
							<span style="color: #FE580D;cursor: pointer;" v-if="scope.row.classify == 2">支付宝</span>
						</template>
					</el-table-column>
					<el-table-column label="状态">
						<template slot-scope="scope">
							<span style="color: #FE580D;cursor: pointer;" v-if="scope.row.state == 0">待支付</span>
							<span style="color: #FE580D;cursor: pointer;" v-if="scope.row.state == 1">支付成功</span>
							<span style="color: #FE580D;cursor: pointer;" v-if="scope.row.state == 2">支付失败</span>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="170">
					</el-table-column>
					<el-table-column prop="payTime" label="支付时间" width="170">
					</el-table-column>
				</el-table>
				<div class="userdetail-pagination">
					<el-pagination @size-change="handleSizeChange3" @current-change="handleCurrentChange3"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="totalnum2">
					</el-pagination>
				</div>
				</div>
			</el-tab-pane>
			<el-tab-pane label="消息推送" name="tenth">
				<div class="nf-filter-card userdetail-filter userdetail-filter--actions">
					<div class="userdetail-filter__actions userdetail-filter__actions--right">
						<el-button size="small" type="primary" icon="document" @click="magNotice">消息推送</el-button>
					</div>
				</div>
				<div class="nf-table-card userdetail-table-card">
				<el-table v-loading="tableDataLoading" class="userdetail-table" :data="userData.content">
					<el-table-column fixed prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="用户名称">
					</el-table-column>
					<el-table-column prop="title" label="消息标题">
					</el-table-column>
					<el-table-column prop="content" label="消息内容" width="280">
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间">
					</el-table-column>
				</el-table>
				<div class="userdetail-pagination">
					<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="userData.totalElements">
					</el-pagination>
				</div>
				</div>
				<!-- 消息推送 -->
				<el-dialog title="消息推送" :visible.sync="dialogFormVisible" center>
					<div style="margin-bottom: 10px;">
						<span style="width: 200px;display: inline-block;text-align: right;">消息标题：</span>
						<el-input style="width: 50%;" v-model="title" placeholder="请输入消息标题"></el-input>
					</div>
					<div style="margin-bottom: 10px;">
						<span
							style="width: 200px;display: inline-block;text-align: right;position: relative;top: -65px;">消息内容：</span>
						<el-input style="width: 50%;" type="textarea" rows="4" v-model="content" placeholder="请输入消息内容">
						</el-input>
					</div>
					<div slot="footer" class="dialog-footer">
						<el-button @click="dialogFormVisible = false">取 消</el-button>
						<el-button type="primary" @click="magNoticeTo()">确 定</el-button>
					</div>
				</el-dialog>
			</el-tab-pane>
			<el-tab-pane label="用户评价" name="discuss">
				<div class="nf-table-card userdetail-table-card">
				<el-table v-loading="tableDataLoading" class="userdetail-table" :data="DiscussData.content">
					<el-table-column prop="commentId" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="userName" label="用户昵称">
					</el-table-column>
					<el-table-column prop="userHeader" label="头像">
						<template slot-scope="scope">
							<img :src="scope.row.userHeader" alt="" width="60" height="60">
						</template>
					</el-table-column>
					<el-table-column prop="content" label="评论内容">
					</el-table-column>
					<el-table-column prop="sku" label="商品规格名称" width="180">
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="180">
					</el-table-column>
					<!-- <el-table-column label="操作" width="150">
						<template slot-scope="scope">
							<el-button size="mini" type="danger" 
								@click="deletes(scope.row)">
								删除
							</el-button>
						</template>
					</el-table-column> -->
				</el-table>
				<div class="userdetail-pagination">
					<el-pagination @size-change="handleSizeChange5" @current-change="handleCurrentChange5"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="DiscussData.totalElements">
					</el-pagination>
				</div>
				</div>
			</el-tab-pane>
			<el-tab-pane label="用户浏览" name="browse">
				<div class="nf-table-card userdetail-table-card">
				<el-table v-loading="tableDataLoading" class="userdetail-table" :data="browseData.content">
					<el-table-column prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="coverImg" label="商品图片" width="100">
						<template slot-scope="scope">
							<img :src="scope.row.coverImg" alt="" width="60" height="60">
						</template>
					</el-table-column>
					<el-table-column prop="title" label="商品标题">
					</el-table-column>
					<el-table-column prop="price" label="商品价格" width="180">
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="180">
					</el-table-column>
				</el-table>
				<div class="userdetail-pagination">
					<el-pagination @size-change="handleSizeChange6" @current-change="handleCurrentChange6"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="browseData.totalElements">
					</el-pagination>
				</div>
				</div>
			</el-tab-pane>
			<el-tab-pane label="我的订单" name="collect">
				<div class="nf-table-card userdetail-table-card">
				<el-table v-loading="tableDataLoading" class="userdetail-table" :data="collectData.content">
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
							<span>{{scope.row.provinces}}{{scope.row.detail}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="price" label="商品价格">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.price | numFilter}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="postagePrice" label="配送费">
						<template slot-scope="scope">
							<span style="color: #f56c6c;">{{scope.row.postagePrice | numFilter}}</span>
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
					<el-table-column prop="refund" label="退款原因" width="160">
						<template slot-scope="scope">
							<span>{{scope.row.refund ? scope.row.refund : '未退款'}}</span>
						</template>
					</el-table-column>
					<el-table-column label="退款方式">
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
					<el-table-column prop="refundGoodsStatus" label="退款货物状态">
						<template slot-scope="scope">
							<span v-if="scope.row.refundGoodsStatus == 1">收到货</span>
							<span v-if="scope.row.refundGoodsStatus == 2">未收到货</span>
						</template>
					</el-table-column>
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
							<span style="color: #FE580D;" v-if="scope.row.payWay === 6 ">零钱</span>							<span style="color: #FE580D;" v-if="scope.row.payWay === null ">未支付</span>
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
							<span style="color: #999999;" v-if="scope.row.status === 9 ">拼团中</span>
							<span style="color: #999999;" v-if="scope.row.status === 10 ">已评价</span>
					
						</template>
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间" width="160">
					</el-table-column>
					<el-table-column prop="payTime" label="付款时间" width="160">
						<template slot-scope="scope">
							<span>{{scope.row.payTime ? scope.row.payTime : '未付款'}}</span>
						</template>
					</el-table-column>
				</el-table>
				<div class="userdetail-pagination">
					<el-pagination @size-change="handleSizeChange7" @current-change="handleCurrentChange7"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="collectData.totalElements">
					</el-pagination>
				</div>
				</div>
			</el-tab-pane>
									<el-tab-pane label="我的地址" name="dizhi">
				<!-- <div style="display: inline-block;">
					<el-button style="margin-left:15px;" size="mini" type="primary" icon="document"
						@click="adddates(0)">添加
					</el-button>
				</div> -->
				<div class="nf-table-card userdetail-table-card">
				<el-table v-loading="tableDataLoading" class="userdetail-table" :data="dizhiData">
					<el-table-column prop="id" label="编号" width="80">
					</el-table-column>
					<el-table-column prop="consignee" label="用户姓名" width="100">
					</el-table-column>
					<el-table-column prop="mobile" label="用户电话" width="120">
					</el-table-column>
					<el-table-column prop="money" label="详细地址">
						<template slot-scope="scope">
							<span>{{scope.row.provinces}}{{scope.row.city}}{{scope.row.district}}{{scope.row.detail}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="isDefault" label="是否默认" width="80">
						<template slot-scope="scope">
							<span v-if="scope.row.isDefault==0">否</span>
							<span v-else-if="scope.row.isDefault==1" style="color: red;">是</span>
						</template>
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间" width="150">
					</el-table-column>
					<!-- <el-table-column label="操作" width="220">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" @click="adddates(scope.row)">
								编辑
							</el-button>
							<el-button size="mini" type="danger" @click="deleteStair(scope.row)">删除
							</el-button>
						</template>
					</el-table-column> -->
				</el-table>
				</div>
				
			</el-tab-pane>
			<el-tab-pane label="我的优惠券" name="coupon">
				<div class="nf-table-card userdetail-table-card">
				<el-table v-loading="tableDataLoading" class="userdetail-table" :data="couponData.content">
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
							<span style="color: #FE580D;" v-if="scope.row.status == 1">未使用</span>
							<span v-if="scope.row.status == 2">已使用</span>
							<span v-if="scope.row.status == 3">已过期</span>
						</template>
					</el-table-column>
					<el-table-column prop="createTime" label="创建时间" width="150">
					</el-table-column>
				</el-table>
				<div class="userdetail-pagination">
					<el-pagination @size-change="handleSizeChangeYhq" @current-change="handleCurrentChangeYhq"
						:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
						layout="total,sizes, prev, pager, next" :total="couponData.totalElements">
					</el-pagination>
				</div>
				</div>
			</el-tab-pane>
			<!-- 不可提现添加金额 -->
			<el-dialog title="修改金额" :visible.sync="dialogFormVisible1" center>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">修改类型：</span>
					<el-radio-group v-model="type">
						<el-radio :label="1">添加</el-radio>
						<el-radio :label="2">减少</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">金额：</span>
					<el-input style="width:50%;" v-model="money" type="number" :min="0" :max="100" :controls="false"
						placeholder="请输入金额"></el-input>
				</div>
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible1 = false">取 消</el-button>
					<el-button type="primary" @click="StairNoticeTo1()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 修改信息 -->
			<el-dialog title="修改信息" :visible.sync="dialogFormVisible3" center>
				<div style="margin-bottom: 10px;" v-if="userType==4">
					<span style="width: 200px;display: inline-block;text-align: right;">手机号：</span>
					<el-input style="width: 50%;" v-model="phoneU" placeholder="请输入手机号"></el-input>
				</div>
				<div style="margin-bottom: 10px;" v-if="userType==1">
					<span style="width: 200px;display: inline-block;text-align: right;">昵称：</span>
					<el-input style="width: 50%;" v-model="nameUser" placeholder="请输入昵称"></el-input>
				</div>
				<div style="margin-bottom: 10px;" v-if="userType==2">
					<span style="width: 200px;display: inline-block;text-align: right;">头像：</span>
					<div
						style=" width:148px;height:148px;background-color: #fbfdff; border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;display: inline-block;">
						<el-upload class="avatar-uploader" v-model="imageUser"
							:action="$http.adornUrl2('/alioss/upload')" :show-file-list="false"
							:on-success="handleAvatarSuccess1">
							<img v-if="imageUser" :src="imageUser" class="avatar" style="width: 148px;height: 148px;" />
							<i v-else class="el-icon-plus avatar-uploader-icon"
								style="font-size: 28px;color: #8c939d"></i>
						</el-upload>
					</div>
				</div>
				<div style="margin-bottom: 10px;" v-if="userType==10">
					<span style="width: 200px;display: inline-block;text-align: right;">邀请码：</span>
					<el-input style="width: 50%;" v-model="relationIdU" type="number" placeholder="请输入邀请码"></el-input>
				</div>
				<div style="margin-bottom: 10px;" v-if="userType==11">
					<span style="width: 200px;display: inline-block;text-align: right;">邀请人邀请码：</span>
					<el-input style="width: 50%;" v-model="invitationU" placeholder="请输入邀请人邀请码"></el-input>
				</div>
				<div style="margin-bottom: 10px;" v-if="userType==3">
					<span style="width: 200px;display: inline-block;text-align: right;">性别：</span>
					<el-radio-group v-model="genderU">
						<el-radio :label="1">男</el-radio>
						<el-radio :label="2">女</el-radio>
					</el-radio-group>
				</div>
				<div style="margin-bottom: 10px;" v-if="userType==5">
					<span style="width: 200px;display: inline-block;text-align: right;">年龄：</span>
					<el-input style="width: 50%;" v-model="ageU" placeholder="请输入年龄"></el-input>
				</div>
				<div style="margin-bottom: 10px;" v-if="userType==6">
					<span style="width: 200px;display: inline-block;text-align: right;">微信号：</span>
					<el-input style="width: 50%;" v-model="wxCodeU" placeholder="请输入微信号"></el-input>
				</div>
				<div style="margin-bottom: 10px;" v-if="userType==12">
					<span style="width: 200px;display: inline-block;text-align: right;">地址：</span>
					<el-input style="width: 50%;" v-model="address" placeholder="请输入地址"></el-input>
				</div>

				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible3 = false">取 消</el-button>
					<el-button type="primary" @click="userNoticeTo()">确 定</el-button>
				</div>
			</el-dialog>
			<!-- 添加修改地址 -->
			<el-dialog :title="titles" :visible.sync="dialogFormVisible2" center>
			
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">用户姓名：</span>
					<el-input v-model="userName" style="width:45%;" placeholder="请输入用户姓名">
					</el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">用户电话：</span>
					<el-input v-model="userPhone" style="width:45%;" placeholder="请输入用户电话"></el-input>
				</div>
				<!-- <div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">所在地区：</span>
					<el-cascader style="width:45%" size="large" :options="options" ref="cascaderAddr"
						v-model="storeAddress" :placeholder="storeAddre" @change="handleChange55" :value="storeAddre">
					</el-cascader>
				</div> -->
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">详细地址：</span>
					<el-input v-model="addressDetail" style="width:45%;" placeholder="请输入详细地址"></el-input>
				</div>
				<!-- <div style="margin-bottom: 10px;"> @keydown.enter.native="phoneSelect"
					<span style="width: 200px;display: inline-block;text-align: right;">维度：</span>
					<el-input v-model="latitude" style="width:45%;" placeholder="请输入维度"></el-input>
				</div>
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">经度：</span>
					<el-input v-model="longitude" style="width:45%;" placeholder="请输入经度"></el-input>
				</div> -->
				<div style="margin-bottom: 10px;">
					<span style="width: 200px;display: inline-block;text-align: right;">是否默认：</span>
					<el-radio-group v-model="addressDefault">
						<el-radio :label="1">默认</el-radio>
						<el-radio :label="0">不默认</el-radio>
					</el-radio-group>
				</div>
				<!-- <div>
					<div id="container" style="width:80%;height:500px;margin-left: 10%;"></div>
				</div> -->
				<div slot="footer" class="dialog-footer">
					<el-button @click="dialogFormVisible2 = false">取 消</el-button>
					<el-button type="primary" @click="addmissionNoticeTo()">确 定</el-button>
				</div>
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
				openValue: 'true',
				closeValue: 'false',
				state: 'false',
				size: 10,
				limit: 10,
				page: 1,
				userId: '',
				userclass: 0,
				phone: '',
				totalnum: 0,
				totalnum2: 0,
				startTime: '',
				endTime: '',
				flag: 1,
				content: '',
				title: '',
				status: 0,
				info: {
					stockDate: this.getNowTime(), //日期
				},
				info2: {
					stockDate2: this.getNowTime2(), //日期
				},
				tablejifen: '',
				tableData: {},
				userData: [],
				tableDatamin: [],
				withdrawData: [],
				walletData: [],
				rechargeData: [],
				DiscussData: [],
				browseData: [],
				collectData: [],
				couponData:{},
				activeName: 'first',
				tableDataLoading: true,
				dialogFormVisible: false,
				dialogFormVisible1: false,
				relation_id: '',
				relationId: '',
				balance: '',
				tkstatus: '',
				invitation: '',
				nowDayOrderNumber: {},
				type: '',
				money: '',
				dialogFormVisible3: false,
				conters: '',
				nameUser: '',
				imageUser: '',
				relationIdU: '',
				invitationU: '',
				phoneU: '',
				genderU: '',
				ageU: '',
				wxCodeU: '',
				address: '',
				userType: 1,
				// 我的地址
				dizhiData: [],
				titles: '添加地址',
				addressId: '',
				userName: '',
				userPhone: '',
				addressDetail: '',
				address: '',
				addressDefault: '',
				longitude: '', //维度
				latitude: '', //经度
				dialogFormVisible2: false,
				province: '',
				city: '', //市
				district: '', //区
				options: regionData,
				storeAddress: [],
				storeAddre: '请选择城市',
				form: {
					province: '',
					city: '', //市
					district: '', //区
				},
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
							this.teamSelect()
						}
					})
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
						}
					})
				}).catch(() => {})
			},
			// 团长跳转详情页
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
					this.dataSelect()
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
				this.dataSelect()
			},
			// tabs切换
			handleClick(tab, event) {
				this.limit = 10
				this.page = 1
				if (tab._props.label == '用户详情') {
					this.dataSelect()
					this.teamSelect()
					this.nowDaySelect()
				}
				if (tab._props.label == '用户消息') {
					this.userclass = 5
					this.userSelect()
				}
				if (tab._props.label == '订单消息') {
					this.userclass = 4
					this.userSelect()
				}
				if (tab._props.label == '消息推送') {
					this.userclass = 8
					this.userSelect()
				}
				if (tab._props.label == '提现记录') {
					this.withdrawSelect()
				}
				if (tab._props.label == '钱包明细') {
					this.walletSelect()
				}
				if (tab._props.label == '充值明细') {
					this.rechargeSelect()
				}
				if (tab._props.label == '用户评价') {
					this.userDiscuss()
				}
				if (tab._props.label == '用户浏览') {
					this.userBrowse()
				}
				if (tab._props.label == '我的订单') {
					this.userCollect()
				}
				if (tab._props.label == '我的地址') {
					
					this.dizhiSelect()
				}
				if (tab._props.label == '我的优惠券') {
					
					this.couponSelect()
				}
				
			},
			handleSizeChange(val) {
				this.size = val;
				this.teamSelect()
			},
			handleCurrentChange(val) {
				this.page = val;
				this.teamSelect()
			},
			handleSizeChange1(val) {
				this.size = val
				this.userSelect()
			},
			handleCurrentChange1(val) {
				this.page = val
				this.userSelect()
			},
			handleSizeChange2(val) {
				this.size = val
				this.walletSelect()
			},
			handleCurrentChange2(val) {
				this.page = val
				this.walletSelect()
			},
			handleSizeChange3(val) {
				this.size = val
				this.rechargeSelect()
			},
			handleCurrentChange3(val) {
				this.page = val
				this.rechargeSelect()
			},
			handleSizeChange5(val) {
				this.size = val
				this.userDiscuss()
			},
			handleCurrentChange5(val) {
				this.page = val
				this.userDiscuss()
			},
			handleSizeChange6(val) {
				this.size = val
				this.userBrowse()
			},
			handleCurrentChange6(val) {
				this.page = val
				this.userBrowse()
			},
			handleSizeChange7(val) {
				this.size = val
				this.userCollect()
			},
			handleCurrentChange7(val) {
				this.page = val
				this.userCollect()
			},
			handleSizeChangeYhq(val) {
				this.size = val
				this.couponSelect()
			},
			handleCurrentChangeYhq(val) {
				this.page = val
				this.couponSelect()
			},
			timeDate2() {
				this.rechargeSelect()
			},
			// 可提现金额
			withdraw(id, val) {
				if (val == 0) {
					this.$message({
						message: '可提现金额为0元',
						type: 'error',
						duration: 1500,
						onClose: () => {
							this.dataSelect()
						}
					})
				} else {
					this.$confirm(`确定要推送提现消息吗?`, '提示', {
						confirmButtonText: '确定',
						cancelButtonText: '取消',
						type: 'warning'
					}).then(() => {
						this.$http({
							url: this.$http.adornUrl2(`user/notification/${id}`),
							method: 'post',
							data: this.$http.adornData({})
						}).then(({
							data
						}) => {
							this.$message({
								message: '推送成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
						})
					}).catch(() => {})
				}

			},
			//授权
			accredit(id) {
				this.$confirm(`确定要授权会员权限吗?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2(`user/updateInvitation/${id}`),
						method: 'post',
						params: this.$http.adornData({})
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
			// 更改状态
			stateChange(id) {
				this.$confirm(`确定要更改用户状态吗?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2(`user/updateState/${id}`),
						method: 'post',
						params: this.$http.adornData({})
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
			// 消息推送
			magNotice() {
				this.dialogFormVisible = true
			},
			// 消息推送
			magNoticeTo() {
				if (this.title == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入标题',
						type: 'warning'
					});
					return
				}
				if (this.content == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入内容',
						type: 'warning'
					});
					return
				}
				this.$http({
					url: this.$http.adornUrl2('/cash/sendMsg'),
					method: 'get',
					params: this.$http.adornParams({
						'title': this.title,
						'content': this.content,
						'phone': this.phone,
						'flag': this.flag
					})
				}).then(({
					data
				}) => {
					this.dialogFormVisible = false
					if (data.status == -100) {
						this.$message({
							message: data.msg,
							type: 'error',
							duration: 1500,
							onClose: () => {
								this.title = ''
								this.content = ''
								this.userSelect()
							}
						})
					}
					if (data.status == 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.title = ''
								this.content = ''
								this.userSelect()
							}
						})
					}
				})
			},
			// 获取数据列表
			dataSelect() {
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl2(`/user/${userId}`),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					if (data.status === 0) {
						let returnData = data.data;
						this.tableData = returnData;
						this.phone = returnData.phone
						this.tablejifen = Math.floor(returnData.jifen)
					}
				})
			},
			// 获取用户付款统计
			nowDaySelect() {
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl2('/orders/payCount'),
					method: 'get',
					params: this.$http.adornParams({
						'userId': userId
					})
				}).then(({
					data
				}) => {
					if (data.status === 0) {
						let returnData = data.data;
						this.nowDayOrderNumber = returnData;
					}
				})
			},
			// 获取团队成员
			teamSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl2(`/user/${userId}`),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					if (data.status === 0) {
						let returnData = data.data;
						this.invitation = returnData.relationId
						this.$http({
							url: this.$http.adornUrl2(
								`/user/getInvitations/${this.invitation}/${this.page-1}/${this.size}`),
							method: 'get',
							params: this.$http.adornParams({})
						}).then(({
							data
						}) => {
							this.tableDataLoading = false
							let returnData = data.data;
							this.tableDatamin = returnData.content;
							this.totalnum = returnData.totalElements
							this.balance = returnData.content.length
						})
					}
				})
			},
			// 获取用户/订单消息
			userSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl2(
						`/message/findType/${userId}/${this.userclass}/${this.page-1}/${this.size}`),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.userData = returnData;
				})
			},
			// 获取用户提现记录
			withdrawSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl2(`/user/${userId}`),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					if (data.status === 0) {
						let returnData = data.data;
						this.relationId = returnData.relationId
						this.$http({
							url: this.$http.adornUrl2(`/cash/list/${this.relationId}`),
							method: 'get',
							params: this.$http.adornParams({})
						}).then(({
							data
						}) => {
							this.tableDataLoading = false
							let returnData = data.data;
							this.withdrawData = returnData;
						})
					}
				})
			},
			// 获取钱包明细
			walletSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				let page = this.page - 1
				this.$http({
					url: this.$http.adornUrl2(`/user/selectUserDetails`),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'size': this.size,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.walletData = returnData;
				})
			},
			// 获取充值明细
			rechargeSelect() {
				if (this.endTime == '') {
					this.endTime = this.info.stockDate
				}
				if (this.startTime == '') {
					this.startTime = this.info2.stockDate2
				}
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl2(`/user/${userId}`),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					if (data.status === 0) {
						let returnData = data.data;
						this.phone = returnData.phone
						this.$http({
							url: this.$http.adornUrl2(
								`/cash/selectPayDetails?page=${this.page - 1}&size=${this.size}&phone=${this.phone}&startTime=${this.startTime}&endTime=${this.endTime}`
							),
							method: 'post',
							data: this.$http.adornData({})
						}).then(({
							data
						}) => {
							this.tableDataLoading = false
							let returnData = data.data
							this.rechargeData = returnData.content
							this.totalnum2 = returnData.totalElements
						})
					}
				})
				this.tableDataLoading = true

			},
			// 获取用户评价
			userDiscuss() {
				let userId = this.$route.query.userId
				let page = this.page - 1
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/selfGoodsComment/userList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'size': this.size,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.DiscussData = returnData
				})
			},
			// 获取用户浏览
			userBrowse() {
				let userId = this.$route.query.userId
				let page = this.page - 1
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/selfUserBrowse/list'),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'size': this.size,
						'userId': userId,
						'createTime': this.createTime
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.browseData = returnData
				})
			},
			// 获取用户订单数据
			userCollect() {
				let userId = this.$route.query.userId
				let page = this.page - 1
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/orders/findMyList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'size': this.size,
						'userId': userId,
						'status':'',
						'orderType':''
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.collectData = returnData
				})
			},
			// 我的优惠券 
			couponSelect() {
				let userId = this.$route.query.userId
				let page = this.page - 1
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/selfCouponUser/userList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': page,
						'size': this.size,
						'userId': userId,
						'type':0
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.couponData = returnData
				})
			},
			// 不可提现金额充值
			rechargenone() {
				this.dialogFormVisible1 = true
			},
			StairNoticeTo1() {
				let userId = this.$route.query.userId
				if (this.type == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择修改类型',
						type: 'warning'
					})
					return
				}
				if (this.money == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入金额',
						type: 'warning'
					})
					return
				}
				this.$http({
					url: this.$http.adornUrl2('/user/updateUserMoneys'),
					method: 'post',
					// data: this.$http.adornData({
					params: this.$http.adornParams({
						'userId': userId,
						'type': this.type,
						'money': this.money
					})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.type = ''
								this.money = ''
								this.dataSelect()
							}
						})
						this.dialogFormVisible1 = false
					} else {
						this.$message.error(data.msg)
					}

				})
			},
			handleAvatarSuccess1(file, fileList) {
				this.imageUser = file.data
			},
			userChange(row, index) {
				this.userType = index
				this.imageUser = row.image_url
				this.nameUser = row.nickName
				this.invitationU = row.invitation
				this.relationIdU = row.relationId
				this.phoneU = row.phone
				this.genderU = row.gender
				this.ageU = row.age
				this.address = row.address
				this.wxCodeU = row.wxCode
				this.userId = row.id
				this.dialogFormVisible3 = true
			},
			userNoticeTo(row) {
				var datas = {}
				datas.userId = this.$route.query.userId
				if (this.userType == 1) {


					datas.nickName = this.nameUser
				}
				if (this.userType == 2) {
					datas.image_url = this.imageUser
				}
				if (this.userType == 3) {
					datas.gender = this.genderU
				}
				if (this.userType == 4) {
					datas.phone = this.phoneU
				}
				if (this.userType == 5) {
					datas.age = this.ageU
				}
				if (this.userType == 6) {
					datas.wxCode = this.wxCodeU
				}


				if (this.userType == 10) {
					datas.relationId = this.relationIdU
					if (this.relationIdU == '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请输入邀请码',
							type: 'warning'
						});
						return
					}
					if (this.relationIdU.length > 8) {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '邀请码最多为8位数',
							type: 'warning'
						});
						return
					}
				}
				if (this.userType == 11) {
					datas.invitation = row.relationId
				}
				if (this.userType == 12) {
					datas.address = this.address
				}

				this.$http({
					url: this.$http.adornUrl2('/user/updateUser'),
					method: 'post',
					params: this.$http.adornParams(datas)
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.$message({
							message: '修改成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.type = ''
								this.money = ''
								this.dialogFormVisibleUser = false
								this.dataSelect()
							}
						})
						this.dialogFormVisible3 = false
					} else {
						this.$message.error(data.msg)
					}

				})
			},
			// 我的地址
			dizhiSelect() {
				this.tableDataLoading = true
				let userId = this.$route.query.userId
				this.$http({
					url: this.$http.adornUrl2('/address/findByUserId'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'userId': userId
					})
				}).then(({
					data
				}) => {
					console.log(data)
					this.tableDataLoading = false
					let returnData = data.data
					this.dizhiData = returnData
				})
			},
			// 添加地址
			adddates(row) {
				this.dialogFormVisible2 = true
				this.userId = this.$route.query.userId
				this.titles = '添加地址'
				if (row != 0) {
					this.missions = row
					this.titles = '修改地址'
					this.address = row.address
					// this.latitude = row.lat
					// this.longitude = row.lng
					this.addressId = row.addressId
					this.addressDetail = row.addressDetail
					this.userName = row.userName
					this.userPhone = row.userPhone
					this.addressDefault = Number(row.addressDefault)
					this.province = row.province
					this.city = row.city
					this.district = row.district
					this.storeAddre = this.province + '/' + this.city + '/' + this.district
				} else {
					this.address = ''
					// this.latitude = ''
					// this.longitude = ''
					this.addressId = ''
					this.addressDetail = ''
					this.userName = ''
					this.userPhone = ''
					this.isDefault = 0
					this.province = ''
					this.city = ''
					this.district = ''
					this.storeAddress = []
					this.storeAddre = '请选择城市'
				}
				console.log(this.userId)
			
				// this.getMyLocation();
				return
				// this.$router.push({
				//   path: '/addressAdd',
				//   query: {
				//     missions: row,
				//     userid: userId
				//   }
				// })
			},
			// 删除地址
			deleteStair(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2(
							`/address/delete?id=${row.addressId}`),
						method: 'post',
						params: this.$http.adornData({})
					}).then(({
						data
					}) => {
						this.$message({
							message: '删除成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dizhiSelect()
							}
						})
					})
				})
			},
			// 确定添加
			addmissionNoticeTo() {
				// this.select()
				if (this.userName == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '用户姓名不能为空',
						type: 'warning'
					});
					return
				}
				if (this.userPhone == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '用户电话不能为空',
						type: 'warning'
					});
					return
				}
				if (this.district == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择所在地区',
						type: 'warning'
					});
					return
				}
				if (this.addressDetail == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '详细不能为空',
						type: 'warning'
					});
					return
				}
				if (this.addressDefault === '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择地址是否默认',
						type: 'warning'
					});
					return
				}
				// toString()
				let urls = ''
				if (this.titles == '添加地址') {
					urls = '/address/save'
				} else {
					urls = '/address/update'
				}
				let that = this
				setTimeout(function() {
					that.$http({
						url: that.$http.adornUrl2(urls),
						method: 'post',
						data: that.$http.adornData({
							'address': that.address,
							'addressDetail': that.addressDetail,
							'lat': that.latitude,
							'lng': that.longitude,
							'addressId': that.addressId,
							'addressDefault': that.addressDefault,
							'userId': that.userId,
							'userName': that.userName,
							'userPhone': that.userPhone,
							'province': that.province,
							'city': that.city,
							'district': that.district,
						})
					}).then(({
						data
					}) => {
						console.log('提交结果', data)
						that.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								that.dialogFormVisible2 = false
								that.address = ''
								that.isDefault = 0
								that.storeAddre = '请选择城市'
								that.dizhiSelect()
							}
						})
			
					})
				}, 1000)
			
			},
			phoneSelect() {
				this.select1()
			},
			//定位获得当前位置信息
			getMyLocation() {
			
				var geolocation = new qq.maps.Geolocation("ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75", "来点小收入");
				geolocation.getIpLocation(this.showPosition, this.showErr);
				//geolocation.getLocation(this.showPosition, this.showErr);//或者用getLocation精确度比较高
			},
			showPosition(position) {
				console.log(position);
				// this.latitude = position.lat;
				// this.longitude = position.lng;
				// this.city = position.city;
			
				this.setMap();
			
				// this.setMap1();
			
			},
			showErr(e) {
				console.log("定位失败", e);
				this.getMyLocation(); //定位失败再请求定位，测试使用
			},
			//位置信息在地图上展示
			setMap() {
				//步骤：定义map变量 调用 qq.maps.Map() 构造函数   获取地图显示容器
				//设置地图中心点
				var myLatlng = new qq.maps.LatLng(this.latitude, this.longitude);
				//定义工厂模式函数
				var myOptions = {
					zoom: 13, //设置地图缩放级别
					center: myLatlng, //设置中心点样式
					mapTypeId: qq.maps.MapTypeId.ROADMAP //设置地图样式详情参见MapType
				}
				// //获取dom元素添加地图信息
				var map = new qq.maps.Map(document.getElementById("container"), myOptions);
				//给地图添加点击事件
			
				//给定位的位置添加图片标注
				var marker = new qq.maps.Marker({
					position: myLatlng,
					map: map
				});
				// `````````````
				var that = this;
				if (that.longitude == '') {
					var center = new qq.maps.LatLng(34.34281541842994, 108.93970884382725);
				} else {
					var center = new qq.maps.LatLng(that.latitude, that.longitude);
				}
				var map = new qq.maps.Map(document.getElementById("container"), {
					center: center,
					zoom: 13
				});
				var marker = new qq.maps.Marker({
					position: center,
					map: map
				});
				var latlngBounds = new qq.maps.LatLngBounds();
				qq.maps.event.addListener(map, "click", function(event) {
					console.log(event, qq.maps);
					that.longitude = event.latLng.getLng(); // 经度
					that.latitude = event.latLng.getLat(); // 纬度
					jsonp('https://apis.map.qq.com/ws/geocoder/v1/?location=' + event.latLng.getLat() + ',' + event
						.latLng
						.getLng() + '&key=ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75&get_poi=1&output=jsonp', {
							myCustomUrlParam: 'veryNice'
						}).then(response => {
						console.log('response', response)
						that.address = response.result.address
						that.addressDetail = response.result.formatted_addresses.recommend
			
					}).catch(error => {
						// handle error
					}).then(() => {
						// always executed
					});
					if (markersArray) {
						for (let i in markersArray) {
							markersArray[i].setMap(null);
						}
					}
					var marker = new qq.maps.Marker({
						map: map,
						position: event.latLng
					});
					markersArray.push(marker);
			
				});
				geocoder = new qq.maps.Geocoder({
					complete: function(result) {
						console.log(result);
						that.longitude = result.detail.location.lng;
						that.latitude = result.detail.location.lat;
						map.setCenter(result.detail.location);
						var marker = new qq.maps.Marker({
							map: map,
							position: result.detail.location
						});
						markersArray.push(marker);
					}
				});
			
			},
			//位置信息在地图上展示
			setMap1() {
				//步骤：定义map变量 调用 qq.maps.Map() 构造函数   获取地图显示容器
				//设置地图中心点
				var myLatlng = new qq.maps.LatLng(this.latitude, this.longitude);
				//定义工厂模式函数
				var myOptions = {
					zoom: 13, //设置地图缩放级别
					center: myLatlng, //设置中心点样式
					mapTypeId: qq.maps.MapTypeId.ROADMAP //设置地图样式详情参见MapType
				}
				// //获取dom元素添加地图信息
				var maps = new qq.maps.Map(document.getElementById("aaa"), myOptions);
				//给地图添加点击事件
			
				//给定位的位置添加图片标注
				var marker3 = new qq.maps.Marker({
					position: myLatlng,
					map: maps
				});
				// `````````````
				var that = this;
				if (that.longitude == '') {
					var center1 = new qq.maps.LatLng(34.34281541842994, 108.93970884382725);
				} else {
					var center1 = new qq.maps.LatLng(that.latitude, that.longitude);
				}
			
				var maps = new qq.maps.Map(document.getElementById("aaa"), {
					center: center1,
					zoom: 13
				});
				var marker4 = new qq.maps.Marker({
					position: center1,
					map: maps
				});
				var latlngBounds = new qq.maps.LatLngBounds();
				qq.maps.event.addListener(maps, "click", function(event) {
					console.log(event, qq.maps);
					that.longitude = event.latLng.getLng(); // 经度
					that.latitude = event.latLng.getLat(); // 纬度
					jsonp('https://apis.map.qq.com/ws/geocoder/v1/?location=' + event.latLng.getLat() + ',' + event
						.latLng
						.getLng() + '&key=ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75&get_poi=1&output=jsonp', {
							myCustomUrlParam: 'veryNice'
						}).then(response => {
						console.log('response', response)
						that.address = response.result.formatted_addresses.recommend
			
					}).catch(error => {
						// handle error
					}).then(() => {
						// always executed
					});
					if (markersArray) {
						for (let i in markersArray) {
							markersArray[i].setMap(null);
						}
					}
					var marker1 = new qq.maps.Marker({
						map: maps,
						position: event.latLng
					});
					markersArray.push(marker1);
			
				});
				geocoder = new qq.maps.Geocoder({
					complete: function(result) {
						console.log(result);
						that.longitude = result.detail.location.lng;
						that.latitude = result.detail.location.lat;
						map.setCenter(result.detail.location);
						var marker2 = new qq.maps.Marker({
							map: maps,
							position: result.detail.location
						});
						markersArray.push(marker2);
					}
				});
			
			},
			// 地图定位
			select1() {
				console.log(this.address)
				var addr = this.province + this.city + this.district + this.addressDetail
				let that = this
				jsonp('https://apis.map.qq.com/ws/geocoder/v1/?address==' + addr +
					'&key=ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75&get_poi=1&output=jsonp', {
						myCustomUrlParam: 'veryNice'
					}).then(response => {
					// handle success
					console.log('response`````', response)
					that.longitude = response.result.location.lng; // 经度
					that.latitude = response.result.location.lat; // 纬度
					that.addressDetail = response.result.title
					that.setMap()
					that.setMap1()
				}).catch(error => {
					// handle error
				}).then(() => {
					// always executed
				});
			},
		},
		activated() {
			this.dataSelect()
			this.teamSelect()
			this.nowDaySelect()
		}
	}
</script>

<style scoped="scoped">
.userdetail-page {
	padding: 0;
	overflow-x: hidden;
}

.userdetail-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.userdetail-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.userdetail-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.userdetail-tabs {
	margin-bottom: 0;
}

.userdetail-tabs >>> .el-tabs__header {
	margin-bottom: 12px;
}

.userdetail-tabs >>> .el-tabs__item.is-active {
	color: #FE580D;
}

.userdetail-tabs >>> .el-tabs__active-bar {
	background-color: #FE580D;
}

/* KPI 四列 */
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

/* 筛选白卡 */
.userdetail-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.userdetail-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: flex-end;
	gap: 12px;
}

.userdetail-filter__fields {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	flex: 1;
	min-width: 0;
}

.userdetail-filter__item {
	display: flex;
	align-items: center;
	gap: 8px;
}

.userdetail-filter__label {
	flex-shrink: 0;
	font-size: 13px;
	color: #606266;
	white-space: nowrap;
}

.userdetail-filter__date {
	width: 180px;
}

.userdetail-filter__actions {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
	flex-shrink: 0;
}

.userdetail-filter__actions--right {
	width: 100%;
	justify-content: flex-end;
}

.userdetail-filter--actions {
	padding-top: 12px;
	padding-bottom: 12px;
}

/* 双列明细格 */
.userdetail-detail-card {
	padding: 0;
	overflow: hidden;
}

.detailtabel h2 {
	margin-top: 0;
}

.detailtabel .table_main table {
	width: 100%;
	border-collapse: collapse;
}

.detailtabel .table_main {
	border: none;
}

.detailtabel table tr {
	border-bottom: 1px solid #e8eaed;
}

.detailtabel table tr th {
	background-color: #f7f8fa;
	padding: 12px 16px;
	border-right: 1px solid #e8eaed;
	border-bottom: 1px solid #e8eaed;
	width: 12%;
}

.detailtabel table tr td {
	padding: 12px 16px;
	border-right: 1px solid #e8eaed;
	border-bottom: 1px solid #e8eaed;
	background: #ffffff;
}

.detailtabel table th {
	color: #606266;
	font-weight: 600;
	font-size: 13px;
	line-height: 1.5;
}

.border-rt {
	border-right: none !important;
}

.border-bt {
	border-bottom: none !important;
}

.table_main tr td.border-rt {
	width: 20%;
}

/* 表格白卡 */
.userdetail-table-card {
	margin-bottom: 0;
}

.userdetail-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.userdetail-table >>> .el-table__body td {
	background: #ffffff;
}

.userdetail-pagination {
	text-align: center;
	margin-top: 12px;
}

.userdetail-table-card .el-button+.el-button {
	margin-left: 0;
	margin-top: 5px;
}

@media (max-width: 1200px) {
	.nf-kpi-grid {
		grid-template-columns: repeat(2, 1fr);
	}
}

@media (max-width: 768px) {
	.nf-kpi-grid {
		grid-template-columns: 1fr;
	}

	.userdetail-filter__body {
		flex-direction: column;
		align-items: stretch;
	}

	.userdetail-filter__fields {
		flex-direction: column;
	}

	.userdetail-filter__item {
		flex-direction: column;
		align-items: flex-start;
	}

	.userdetail-filter__date {
		width: 100%;
	}

	.detailtabel table tr th,
	.detailtabel table tr td {
		padding: 10px 12px;
		font-size: 12px;
	}
}
</style>
