<template>
	<div class="nf-page finance-page">
		<!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
		<div class="nf-page-hero finance-hero">
			<span class="finance-hero__badge">财务中心</span>
			<h2 class="finance-hero__title">财务中心</h2>
			<p class="finance-hero__desc">管理提现申请、转账与拒绝操作，查看提现/充值统计及充值记录</p>
		</div>

		<!-- tabs 零外距 -->
		<el-tabs v-model="activeName" @tab-click="handleClick" class="finance-tabs">
			<el-tab-pane label="提现管理" name="first">
				<!-- 筛选白卡 -->
				<div class="nf-filter-card finance-filter">
					<div class="finance-filter__head">筛选条件</div>
					<div class="finance-filter__body">
						<div class="finance-filter__fields">
							<div class="finance-filter__item">
								<span class="finance-filter__label">姓名</span>
								<el-input class="finance-filter__input" @keydown.enter.native="select" clearable
									placeholder="请输入姓名" v-model="zhifubaoName"></el-input>
							</div>
							<div class="finance-filter__item">
								<span class="finance-filter__label">会员编号</span>
								<el-input class="finance-filter__input" @keydown.enter.native="select" clearable
									placeholder="请输入会员编号查询" v-model="relationId"></el-input>
							</div>
							<div class="finance-filter__item">
								<span class="finance-filter__label">状态</span>
								<el-select v-model="status" placeholder="请选择状态" class="finance-filter__select"
									@change="select(status)">
									<el-option v-for="item in statusmain" :key="item.value" :label="item.label"
										:value="item.value">
									</el-option>
								</el-select>
							</div>
							<div class="finance-filter__item">
								<span class="finance-filter__label">开始时间</span>
								<el-date-picker class="finance-filter__date" v-model="startTime" align="right"
									type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
								</el-date-picker>
							</div>
							<div class="finance-filter__item">
								<span class="finance-filter__label">截止时间</span>
								<el-date-picker class="finance-filter__date" v-model="endTime" align="right"
									type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间">
								</el-date-picker>
							</div>
						</div>
						<div class="finance-filter__actions">
							<el-button size="small" type="primary" icon="document" @click="transferClcik()"
								:disabled="checkBoxData.length <= 0 || !isAuth('financeList:accounts')">
								批量转账
							</el-button>
							<el-button size="small" type="primary" icon="document" @click="refresh">查询</el-button>
							<el-button size="small" type="primary" icon="document" @click="cleans">重置</el-button>
							<el-button size="small" type="success" icon="document" @click="derive">导出Excel</el-button>
						</div>
					</div>
					<p class="finance-filter__tip">* 导出提示：导出前请进行时间或者状态等筛选，否则导出单量过多易出现卡顿或系统崩溃</p>
				</div>

				<!-- 表格白卡 -->
				<div class="nf-table-card finance-table-card">
					<el-table @selection-change="changeFun" v-loading="tableDataLoading" :data="tableData"
						class="finance-table">
						<el-table-column type="selection">
						</el-table-column>
						<el-table-column fixed prop="id" label="编号" width="80">
						</el-table-column>
						<el-table-column fixed prop="relationId" label="会员编号" width="120">
							<template slot-scope="scope">
								<span class="finance-table__link"
									@click="updates(scope.row)">{{scope.row.relationId}}</span>
							</template>
						</el-table-column>
						<el-table-column prop="zhifubao" label="支付宝账号" width="150">
						</el-table-column>
						<el-table-column prop="zhifubaoName" label="姓名" width="100">
						</el-table-column>
						<el-table-column prop="money" label="提现金额" width="100">
						</el-table-column>
						<el-table-column prop="state" label="状态" width="100">
							<template slot-scope="scope">
								<span class="finance-table__link" v-if="scope.row.state == 0">待转账</span>
								<span v-if="scope.row.state == 1">已转账</span>
								<span v-if="scope.row.state == -1">已拒绝</span>
							</template>
						</el-table-column>
						<el-table-column prop="refund" label="拒绝原因" width="220">
						</el-table-column>
						<el-table-column prop="createAt" label="申请时间" width="170">
						</el-table-column>
						<el-table-column prop="outAt" label="转账/拒绝时间" width="180">
						</el-table-column>
						<el-table-column prop="orderNumber" label="转账订单号" width="150">
						</el-table-column>
						<el-table-column fixed="right" label="操作" width="150">
							<template slot-scope="scope">
								<el-button size="mini" type="primary"
									:disabled="!isAuth('financeList:accounts')||scope.row.state != 0"
									@click="batch(scope.row)">
									转账
								</el-button>
								<el-button size="mini" type="primary"
									:disabled="!isAuth('financeList:refund')||scope.row.state != 0"
									@click="refund(scope.row)">
									拒绝
								</el-button>
							</template>
						</el-table-column>
					</el-table>
					<div class="finance-pagination">
						<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
							:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
							layout="total,sizes, prev, pager, next" :total="totalnum">
						</el-pagination>
					</div>
				</div>

				<!-- 拒绝弹框 -->
				<el-dialog title="拒绝" :visible.sync="dialogFormVisible" center>
					<el-form :model="form">
						<el-form-item label="拒绝原因：" :label-width="formLabelWidth">
							<el-input v-model="form.content" type="textarea" rows="4" placeholder="请输入拒绝原因"
								style="width:65%;"></el-input>
						</el-form-item>
					</el-form>
					<div slot="footer" class="dialog-footer">
						<el-button @click="dialogFormVisible = false">取 消</el-button>
						<el-button type="primary" @click="refundNoticeTo()">确 定</el-button>
					</div>
				</el-dialog>
			</el-tab-pane>

			<el-tab-pane label="提现统计" name="third">
				<div class="nf-filter-card finance-filter">
					<div class="finance-filter__head">查询条件</div>
					<div class="finance-filter__body">
						<div class="finance-filter__fields">
							<div class="finance-filter__item">
								<el-select v-model="way" class="finance-filter__select" @change="animeDat">
									<el-option v-for="item in ways" :key="item.value" :label="item.label"
										:value="item.value">
									</el-option>
								</el-select>
							</div>
							<div class="finance-filter__item">
								<el-date-picker class="finance-filter__date" v-model="info.stockDate" align="right"
									type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"
									@change="timeDate">
								</el-date-picker>
							</div>
						</div>
					</div>
				</div>

				<div class="finance-kpi-grid">
					<div class="finance-kpi-card">
						<div class="finance-kpi-card__icon"><i class="el-icon-money"></i></div>
						<div class="finance-kpi-card__body">
							<div class="finance-kpi-card__label">累计提现金额</div>
							<div class="finance-kpi-card__value">
								<span>{{ !isNaN(sumMoneyByTime) && sumMoneyByTime ? sumMoneyByTime : 0 }}</span>元
							</div>
						</div>
					</div>
					<div class="finance-kpi-card">
						<div class="finance-kpi-card__icon"><i class="el-icon-s-finance"></i></div>
						<div class="finance-kpi-card__body">
							<div class="finance-kpi-card__label">已转账金额</div>
							<div class="finance-kpi-card__value">
								<span>{{ withdrawData.sumMoney ? withdrawData.sumMoney : 0 }}</span>元
							</div>
						</div>
					</div>
					<div class="finance-kpi-card">
						<div class="finance-kpi-card__icon"><i class="el-icon-time"></i></div>
						<div class="finance-kpi-card__body">
							<div class="finance-kpi-card__label">待转账金额</div>
							<div class="finance-kpi-card__value">
								<span>{{ withdrawData.stayMoney ? withdrawData.stayMoney : 0 }}</span>元
							</div>
						</div>
					</div>
					<div class="finance-kpi-card">
						<div class="finance-kpi-card__icon"><i class="el-icon-s-order"></i></div>
						<div class="finance-kpi-card__body">
							<div class="finance-kpi-card__label">提现笔数</div>
							<div class="finance-kpi-card__value">
								<span>{{ withdrawData1.countNumberByTime ? withdrawData1.countNumberByTime : 0 }}</span>笔
							</div>
						</div>
					</div>
				</div>
				<div class="finance-kpi-grid finance-kpi-grid--single">
					<div class="finance-kpi-card">
						<div class="finance-kpi-card__icon"><i class="el-icon-user"></i></div>
						<div class="finance-kpi-card__body">
							<div class="finance-kpi-card__label">待转账人数</div>
							<div class="finance-kpi-card__value">
								<span>{{ withdrawData1.notOutMoneyByTime ? withdrawData1.notOutMoneyByTime : 0 }}</span>人
							</div>
						</div>
					</div>
				</div>
			</el-tab-pane>

			<el-tab-pane label="充值统计" name="four">
				<div class="nf-filter-card finance-filter">
					<div class="finance-filter__head">查询条件</div>
					<div class="finance-filter__body">
						<div class="finance-filter__fields">
							<div class="finance-filter__item">
								<el-select v-model="way" class="finance-filter__select" @change="animeDat">
									<el-option v-for="item in ways" :key="item.value" :label="item.label"
										:value="item.value">
									</el-option>
								</el-select>
							</div>
							<div class="finance-filter__item">
								<el-date-picker class="finance-filter__date" v-model="info.stockDate" align="right"
									type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"
									@change="timeDate">
								</el-date-picker>
							</div>
						</div>
					</div>
				</div>

				<div class="finance-kpi-grid finance-kpi-grid--three">
					<div class="finance-kpi-card">
						<div class="finance-kpi-card__icon"><i class="el-icon-money"></i></div>
						<div class="finance-kpi-card__body">
							<div class="finance-kpi-card__label">总充值金额</div>
							<div class="finance-kpi-card__value">
								<span>{{ chonzhiData.money ? chonzhiData.money : 0 }}</span>元
							</div>
						</div>
					</div>
					<div class="finance-kpi-card">
						<div class="finance-kpi-card__icon"><i class="el-icon-chat-dot-round"></i></div>
						<div class="finance-kpi-card__body">
							<div class="finance-kpi-card__label">微信充值金额</div>
							<div class="finance-kpi-card__value">
								<span>{{ chonzhiData.weiXinMoney ? chonzhiData.weiXinMoney : 0 }}</span>元
							</div>
						</div>
					</div>
					<div class="finance-kpi-card">
						<div class="finance-kpi-card__icon"><i class="el-icon-s-finance"></i></div>
						<div class="finance-kpi-card__body">
							<div class="finance-kpi-card__label">支付宝充值金额</div>
							<div class="finance-kpi-card__value">
								<span>{{ chonzhiData.zhiFuBaoMoney ? chonzhiData.zhiFuBaoMoney : 0 }}</span>元
							</div>
						</div>
					</div>
				</div>
			</el-tab-pane>

			<el-tab-pane label="充值记录" name="fourth">
				<div class="nf-filter-card finance-filter">
					<div class="finance-filter__head">筛选条件</div>
					<div class="finance-filter__body">
						<div class="finance-filter__fields">
							<div class="finance-filter__item">
								<span class="finance-filter__label">开始时间</span>
								<el-date-picker class="finance-filter__date" v-model="startTime" align="right"
									type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
								</el-date-picker>
							</div>
							<div class="finance-filter__item">
								<span class="finance-filter__label">截止时间</span>
								<el-date-picker class="finance-filter__date" v-model="endTime" align="right"
									type="datetime" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间">
								</el-date-picker>
							</div>
						</div>
						<div class="finance-filter__actions">
							<el-button size="small" type="primary" icon="document" @click="timeDate2">查询</el-button>
							<el-button size="small" type="primary" icon="document" @click="refresh1">刷新</el-button>
						</div>
					</div>
				</div>

				<div class="nf-table-card finance-table-card">
					<el-table v-loading="tableDataLoading" :data="rechargeData" class="finance-table">
						<el-table-column fixed prop="id" label="编号" width="80">
						</el-table-column>
						<el-table-column prop="nickName" label="用户名称">
							<template slot-scope="scope">
								<span class="finance-table__link"
									@click="updates(scope.row)">{{scope.row.nickName ? scope.row.nickName : 'null'}}</span>
							</template>
						</el-table-column>
						<el-table-column prop="orderId" label="充值订单号" width="250">
						</el-table-column>
						<el-table-column prop="money" label="充值金额" width="100">
						</el-table-column>
						<el-table-column prop="userId" label="会员编号" width="100">
						</el-table-column>
						<el-table-column label="分类" width="120">
							<template slot-scope="scope">
								<span class="finance-table__link" v-if="scope.row.classify == 1">微信</span>
								<span class="finance-table__link" v-if="scope.row.classify == 2">支付宝</span>
							</template>
						</el-table-column>
						<el-table-column label="状态" width="120">
							<template slot-scope="scope">
								<span class="finance-table__link" v-if="scope.row.state == 0">待支付</span>
								<span class="finance-table__link" v-if="scope.row.state == 1">支付成功</span>
								<span class="finance-table__link" v-if="scope.row.state == 2">支付失败</span>
							</template>
						</el-table-column>
						<el-table-column prop="createTime" label="创建时间" width="170">
						</el-table-column>
						<el-table-column prop="payTime" label="支付时间">
						</el-table-column>
					</el-table>
					<div class="finance-pagination">
						<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
							:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
							layout="total,sizes, prev, pager, next" :total="totalnum2">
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
				page: 1,
				size: 10,
				balance: -1,
				zhifubaoName: '',
				tkstatus: -1,
				platform: 'all',
				phone: '',
				content: '',
				startTime: '',
				endTime: '',
				cashId: '',
				type: -1,
				totalnum: 0,
				totalnum2: 0,
				sqxTotal: '',
				userTotal: '',
				taunTotal: '',
				relationId: '',
				sumMoneyByTime: '',
				activeName: 'first',
				formLabelWidth: '200px',
				dialogFormVisible: false,
				tableDataLoading: false,
				tableData: [],
				rechargeData: [],
				withdrawData: {},
				withdrawData1:{},
				chonzhiData: {},
				checkBoxData: [], //多选框选择的值
				way: 3,
				form: {
					cashId: '',
					content: '',
				},
				item: '',
				info: {
					stockDate: this.getNowTime(), //日期
				},
				info2: {
					stockDate2: this.getNowTime2(), //日期
				},
				platforms: [{
					value: 'all',
					label: '全部'
				}, {
					value: 'tb',
					label: '淘宝'
				}, {
					value: 'jd',
					label: '京东'
				}, {
					value: 'pdd',
					label: '拼多多'
				}],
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
						value: -2,
						label: '全部'
					},
					{
						value: 0,
						label: '待转账'
					},
					{
						value: 1,
						label: '已转账'
					},
					{
						value: -1,
						label: '已拒绝'
					}
				],
				status: -2
			}
		},
		methods: {
			// 会员详情跳转
			updates(row) {
				this.$router.push({
					path: '/userDetail',
					query: {
						userId: row.userId
					}
				})
			},
			// 批量转账
			transferClcik(id) {
				let _this = this
				var ids = id ? [id] : this.checkBoxData.map(item => {
					return item.id
				})
				for (var i in ids) {
					_this.$http({
						url: _this.$http.adornUrl2(`/cash/v1/alipay/${ids[i]}`),
						method: 'post',
						data: _this.$http.adornData({})
					}).then(({
						data
					}) => {
						if (data.status == 0) {
							_this.$notify({
								title: '提示',
								duration: 1800,
								message: data.data,
								type: 'warning'
							})
						} else {
							_this.$notify({
								title: '提示',
								duration: 1800,
								message: data.msg,
								type: 'error'
							})
						}

					})
				}
			},
			// 多选
			changeFun(val) {
				this.checkBoxData = val
			},
			cleans() {
				this.page = 1
				this.zhifubaoName = ''
				this.relationId = ''
				this.startTime = ''
				this.endTime = ''
				this.status = -2
				this.dataSelect()
			},
			// 结算
			close() {
				this.$http({
					url: this.$http.adornUrl2('/cash/userToTalMoney'),
					method: 'post',
					data: this.$http.adornData({})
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
					}
				})
			},
			//转账
			batch(row) {
				let cashId = row.id
				if (row.state == 1) {
					this.$message({
						message: '已转账，请勿重复操作！',
						type: 'error',
						duration: 2500
					})
					return
				}
				this.$confirm(`确定转账?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2(`/cash/v1/alipay/${cashId}`),
						method: 'post',
						data: this.$http.adornData(cashId, false)
					}).then(({
						data
					}) => {
						if (data.status == 0) {
							this.$message({
								message: data.data,
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.dataSelect()
								}
							})
							return
						}
						if (data.status == 9999) {
							this.$message({
								message: data.msg,
								type: 'error',
								duration: 2500
							})
							return
						}
					})
				})

			},
			// 拒绝
			refund(row) {
				if (row.state == -1) {
					this.$message({
						message: '已拒绝，请勿重复操作！',
						type: 'error',
						duration: 2500
					})
				} else {
					this.dialogFormVisible = true
					this.form.cashId = row.id
				}
			},
			// 拒绝操作
			refundNoticeTo() {
				if (this.form.content == '') {
					this.$message({
						message: '请输入拒绝原因！',
						type: 'error',
						duration: 1500
					})
					return
				}
				this.$http({
					url: this.$http.adornUrl2(`/cash/v1/refund/${this.form.cashId}/${this.form.content}`),
					method: 'post',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.status == 0) {
						this.dialogFormVisible = false
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.form.content = ''
								this.dataSelect()
							}
						})
						return
					}
					if (data.status == -100) {
						this.dialogFormVisible = false
						this.$message({
							message: data.msg,
							type: 'error',
							duration: 2500,
							onClose: () => {
								this.form.content = ''
							}
						})
						return
					}
				})
			},
			timeDate() {
				this.withdrawSelect()
				this.chonzhiSelect()
			},
			timeDate2() {
				this.rechargeSelect()
			},
			// 日期选择
			animeDat(value) {
				let vanumber = value
				if (vanumber === 3) {
					this.withdrawSelect()
					this.chonzhiSelect()
				}
				if (vanumber === 2) {
					this.item = this.info.stockDate
					this.info.stockDate = this.info.stockDate.substring(0, 7)
					this.withdrawSelect()
					this.chonzhiSelect()
					this.info.stockDate = this.item
				}
				if (vanumber === 1) {
					this.item = this.info.stockDate
					this.info.stockDate = this.info.stockDate.substring(0, 4)
					this.withdrawSelect()
					this.chonzhiSelect()
					this.info.stockDate = this.item
				}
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
			handleSizeChange(val) {
				this.size = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			handleSizeChange1(val) {
				this.size = val
				this.rechargeSelect()
			},
			handleCurrentChange1(val) {
				this.page = val
				this.rechargeSelect()
			},
			// 刷新
			refresh() {
				this.page = 1
				this.dataSelect()
			},
			// 刷新
			refresh1() {
				this.rechargeSelect()
			},
			handleClick(tab, event) {
				if (tab._props.label == '提现管理') {
					this.page = 1
					this.size = 10
					this.dataSelect()
					this.withdrawSelect()
				}
				if (tab._props.label == '提现统计') {
					this.way = 3
					this.withdrawSelect()
				}
				if (tab._props.label == '充值统计') {
					this.way = 3
					this.chonzhiSelect()
				}

				if (tab._props.label == '充值记录') {
					this.page = 1
					this.size = 10
					this.rechargeSelect()
				}
			},
			// 支付宝账号查询
			zfbselect() {
				if (this.zhifubaoName == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入支付宝名称',
						type: 'error'
					})
					return
				} else {
					this.tableDataLoading = true
					this.$http({
						url: this.$http.adornUrl2(`/cash/phone/${this.zhifubao}`),
						method: 'get',
						params: this.$http.adornParams({})
					}).then(({
						data
					}) => {
						this.tableDataLoading = false
						let returnData = data.data
						this.tableData = returnData
						this.totalnum = returnData.length
					})
				}
			},
			// 渠道账号查询
			qdselect() {
				if (this.relationId == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入渠道账号',
						type: 'error'
					})
					return
				} else {
					this.tableDataLoading = true
					this.$http({
						url: this.$http.adornUrl2(`/cash/list/${this.relationId}`),
						method: 'get',
						params: this.$http.adornParams({})
					}).then(({
						data
					}) => {
						this.tableDataLoading = false
						let returnData = data.data
						this.tableData = returnData
						this.totalnum = returnData.length
					})
				}
			},
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/cash/selectCashList'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page - 1,
						'size': this.size,
						'zhifubaoName': this.zhifubaoName,
						'relationId': this.relationId,
						'state': this.status,
						'startTime': this.startTime,
						'endTime': this.endTime,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.tableData = returnData.content
					this.totalnum = returnData.totalElements
				})
			},
			// 提现统计
			withdrawSelect() {
				this.$http({
					url: this.$http.adornUrl2('/cash/statisticsCashMoney'),
					method: 'get',
					params: this.$http.adornParams({
						'time': this.info.stockDate,
					})
				}).then(({
					data
				}) => {
					let returnData = data.data
					if(returnData.stayMoney){
						returnData.stayMoney = parseFloat(returnData.stayMoney).toFixed(2)
					}
					if(returnData.sumMoney){
						returnData.sumMoney = parseFloat(returnData.sumMoney).toFixed(2)
					}
					this.withdrawData = returnData
					
				})
				this.$http({
					url: this.$http.adornUrl2('/statistics/getSumMoneyByTime'),
					method: 'get',
					params: this.$http.adornParams({
						'time': this.info.stockDate,
					})
				}).then(({
					data
				}) => {
					let returnData = data.data
					this.withdrawData1 = returnData
					if(returnData.sumMoneyByTime){
						this.sumMoneyByTime = parseFloat(returnData.sumMoneyByTime).toFixed(2)
					}
					
				})
			},

			// 充值统计
			chonzhiSelect() {
				this.$http({
					url: this.$http.adornUrl2('/statistics/payStatistics'),
					method: 'get',
					params: this.$http.adornParams({
						'time': this.info.stockDate,
					})
				}).then(({
					data
				}) => {
					let returnData = data.data
					this.chonzhiData = returnData
				})
			},
			// 获取充值记录
			rechargeSelect() {
				if (this.endTime == '') {
					this.endTime = this.info.stockDate
				}
				if (this.startTime == '') {
					this.startTime = this.info2.stockDate2
				}
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2(
						`/cash/selectPayDetails?page=${this.page - 1}&size=${this.size}&startTime=${this.startTime}&endTime=${this.endTime}`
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
			},
			select(status) {
				this.page = 1
				this.dataSelect()
			},
			derive() {
				let invitation = -1
				let relationid = -1
				if (this.invitation) {
					invitation = this.invitation
				}
				if (this.relationid) {
					relationid = this.relationid
				}
				this.tableDataLoading = true
				this.paginationShow = false
				this.$http({
					url: this.$http.adornUrl2('/cash/cashListExcel'),
					method: 'get',
					responseType: 'blob',
					params: this.$http.adornParams({
						'zhifubaoName': this.zhifubaoName,
						'relationId': this.relationId,
						'state': this.status,
						'startTime': this.startTime,
						'endTime': this.endTime,
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let blob = new Blob([data], {
						type: 'application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
					})
					if (window.navigator.msSaveOrOpenBlob) {
						navigator.msSaveBlob(blob);
					} else {
						let url = window.URL.createObjectURL(blob)
						let elink = document.createElement('a');
						elink.download = "订单列表.xlsx";
						elink.style.display = 'none';
						elink.href = url
						document.body.appendChild(elink);
						elink.click();
						document.body.removeChild(elink);
					}
				})
			},
		},
		mounted() {
			this.dataSelect()
		}
	}
</script>

<style scoped="scoped">
.finance-page {
	padding: 0;
}

.finance-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.finance-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.finance-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.finance-tabs {
	margin-bottom: 0;
}

.finance-tabs >>> .el-tabs__header {
	margin-bottom: 12px;
}

.finance-tabs >>> .el-tabs__item.is-active {
	color: #FE580D;
}

.finance-tabs >>> .el-tabs__active-bar {
	background-color: #FE580D;
}

.finance-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.finance-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: flex-end;
	gap: 12px;
}

.finance-filter__fields {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	flex: 1;
	min-width: 0;
}

.finance-filter__item {
	display: flex;
	align-items: center;
	gap: 8px;
}

.finance-filter__label {
	flex-shrink: 0;
	font-size: 13px;
	color: #606266;
	white-space: nowrap;
}

.finance-filter__input {
	width: 160px;
}

.finance-filter__select {
	width: 150px;
}

.finance-filter__date {
	width: 160px;
}

.finance-filter__actions {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
	flex-shrink: 0;
}

.finance-filter__tip {
	margin: 12px 0 0;
	font-size: 12px;
	color: #e6a23c;
	line-height: 1.5;
}

.finance-table-card {
	margin-bottom: 0;
}

.finance-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.finance-table >>> .el-table__body td {
	background: #ffffff;
}

.finance-table__link {
	color: #FE580D;
	cursor: pointer;
}

.finance-pagination {
	text-align: center;
	margin-top: 12px;
}

/* KPI 四列 */
.finance-kpi-grid {
	display: grid;
	grid-template-columns: repeat(4, 1fr);
	gap: 12px;
	margin-bottom: 12px;
}

.finance-kpi-grid--three {
	grid-template-columns: repeat(3, 1fr);
}

.finance-kpi-grid--single {
	grid-template-columns: repeat(4, 1fr);
}

.finance-kpi-card {
	display: flex;
	align-items: flex-start;
	gap: 12px;
	padding: 16px;
	background: #ffffff;
	border: 1px solid #e8eaed;
	border-radius: 8px;
	box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.finance-kpi-card__icon {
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

.finance-kpi-card__body {
	flex: 1;
	min-width: 0;
}

.finance-kpi-card__label {
	font-size: 13px;
	color: #606266;
	margin-bottom: 6px;
	line-height: 1.4;
}

.finance-kpi-card__value {
	font-size: 14px;
	color: #303133;
	line-height: 1.4;
}

.finance-kpi-card__value span {
	font-size: 22px;
	font-weight: 600;
	color: #FE580D;
	margin-right: 4px;
}

@media (max-width: 1200px) {
	.finance-kpi-grid,
	.finance-kpi-grid--three,
	.finance-kpi-grid--single {
		grid-template-columns: repeat(2, 1fr);
	}
}

@media (max-width: 768px) {
	.finance-filter__body {
		flex-direction: column;
		align-items: stretch;
	}

	.finance-filter__fields {
		flex-direction: column;
	}

	.finance-filter__item {
		flex-direction: column;
		align-items: flex-start;
	}

	.finance-filter__input,
	.finance-filter__select,
	.finance-filter__date {
		width: 100%;
	}

	.finance-filter__actions {
		width: 100%;
	}

	.finance-kpi-grid,
	.finance-kpi-grid--three,
	.finance-kpi-grid--single {
		grid-template-columns: 1fr;
	}
}
</style>
