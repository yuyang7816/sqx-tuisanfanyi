<template>
	<div class="nf-page message-page">
		<!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
		<div class="nf-page-hero message-hero">
			<span class="message-hero__badge">消息管理</span>
			<h2 class="message-hero__title">消息中心</h2>
			<p class="message-hero__desc">管理公告、用户反馈、订单与用户消息，支持收益排行榜配置</p>
		</div>

		<!-- 快捷操作白卡 -->
		<div class="nf-filter-card message-filter">
			<div class="message-filter__head">快捷操作</div>
			<div class="message-filter__body">
				<div class="message-filter__actions">
					<el-button size="small" type="primary" icon="document" @click="refresh">刷新</el-button>
				</div>
			</div>
		</div>

		<!-- tabs 零外距 + 表格白卡 -->
		<el-tabs v-model="activeName" @tab-click="handleClick" class="message-tabs">
			<el-tab-pane label="公告中心" name="first">
				<div class="nf-table-card message-table-card">
					<div class="message-table-card__toolbar">
						<el-button size="small" type="primary" :disabled="!isAuth('message:add')" icon="document"
							@click="addNotice">添加公告</el-button>
					</div>
					<el-table v-loading="tableDataLoading" :data="tableData.content" class="message-table">
						<el-table-column prop="id" label="编号" width="80">
						</el-table-column>
						<el-table-column prop="title" label="标题">
						</el-table-column>
						<el-table-column prop="type" label="类型">
							<template slot-scope="scope">
								<span class="message-table__brand-text" v-if="scope.row.type === 'url'">链接</span>
								<span class="message-table__brand-text" v-if="scope.row.type === 'word'">文本</span>
							</template>
						</el-table-column>
						<el-table-column prop="url" label="链接">
						</el-table-column>
						<el-table-column prop="createAt" label="创建时间">
						</el-table-column>
						<el-table-column label="操作" width="150">
							<template slot-scope="scope">
								<el-button size="mini" type="primary" :disabled="!isAuth('message:update')"
									@click="updates(scope.$index, scope.row)">修改
								</el-button>
								<el-button size="mini" type="danger" :disabled="!isAuth('message:delete')"
									@click="deletes(scope.row)">删除
								</el-button>
							</template>
						</el-table-column>
					</el-table>
					<div class="message-pagination">
						<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
							:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
							layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
						</el-pagination>
					</div>
				</div>
			</el-tab-pane>
			<el-tab-pane label="用户反馈" name="second">
				<div class="nf-table-card message-table-card">
					<el-table v-loading="tableDataLoading" :data="tableData.content" class="message-table">
						<el-table-column fixed prop="id" label="编号" width="80">
						</el-table-column>
						<el-table-column prop="title" label="联系方式" width="200">
						</el-table-column>
						<el-table-column prop="contents" label="内容">
							<template slot-scope="scope">
								<div v-if="scope.row.contents">{{scope.row.contents.content}}</div>
							</template>
						</el-table-column>
						<el-table-column prop="createAt" label="创建时间" width="150">
						</el-table-column>
					</el-table>
					<div class="message-pagination">
						<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
							:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
							layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
						</el-pagination>
					</div>
				</div>
			</el-tab-pane>
			<el-tab-pane label="订单消息" name="third">
				<div class="nf-table-card message-table-card">
					<el-table v-loading="tableDataLoading" :data="tableData.content" class="message-table">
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
						<el-table-column label="操作" width="120">
							<template slot-scope="scope">
								<el-button size="mini" type="primary" @click="updataDetails(scope.row)">用户详情
								</el-button>
							</template>
						</el-table-column>
					</el-table>
					<div class="message-pagination">
						<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
							:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
							layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
						</el-pagination>
					</div>
				</div>
			</el-tab-pane>
			<el-tab-pane label="用户消息" name="fourth">
				<div class="nf-table-card message-table-card">
					<el-table v-loading="tableDataLoading" :data="tableData.content" class="message-table">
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
						<el-table-column label="操作" width="120">
							<template slot-scope="scope">
								<el-button size="mini" type="primary" @click="updataDetails(scope.row)">用户详情
								</el-button>
							</template>
						</el-table-column>
					</el-table>
					<div class="message-pagination">
						<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
							:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
							layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
						</el-pagination>
					</div>
				</div>
			</el-tab-pane>
						<el-tab-pane label="收益排行榜" name="shouyipaihang">
				<div class="nf-table-card message-table-card">
					<div class="message-table-card__toolbar">
						<el-button size="small" type="primary" :disabled="!isAuth('message:add')" icon="document"
							@click="addNotice">添加</el-button>
					</div>
					<el-table v-loading="tableDataLoading" :data="tableData.content" class="message-table">
						<el-table-column prop="id" label="编号" width="80">
						</el-table-column>
						<el-table-column prop="title" label="昵称">
						</el-table-column>
						<el-table-column prop="url" label="头像">
							<template slot-scope="scope">
								<img :src="scope.row.url" alt="" width="60" height="60" class="message-table__avatar">
							</template>
						</el-table-column>
						<el-table-column prop="content" label="收益">
						</el-table-column>
						<el-table-column prop="createAt" label="创建时间">
						</el-table-column>
						<el-table-column label="操作" width="150">
							<template slot-scope="scope">
								<el-button size="mini" type="primary" :disabled="!isAuth('message:update')"
									@click="updates(scope.$index, scope.row)">修改
								</el-button>
								<el-button size="mini" type="danger" :disabled="!isAuth('message:delete')"
									@click="deletes(scope.row)">删除
								</el-button>
							</template>
						</el-table-column>
					</el-table>
					<div class="message-pagination">
						<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
							:page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
							layout="total,sizes, prev, pager, next" :total="tableData.totalElements">
						</el-pagination>
					</div>
				</div>
			</el-tab-pane>
		</el-tabs>

		<!-- 添加公告、轮播消息弹框 -->
		<el-dialog title="添加" :visible.sync="dialogFormVisible" center>
			<div style="margin-bottom: 10px;" v-if="state == 1">
				<span style="width: 200px;display: inline-block;text-align: right;">标题：</span>
				<el-input style="width:50%;" v-model="title" placeholder="请输入公告标题"></el-input>
			</div>
			<div style="margin-bottom: 10px;" v-if="state == 1">
				<span style="width: 200px;display: inline-block;text-align: right;">链接：</span>
				<el-input style="width: 50%;" v-model="url" placeholder="请输入公告链接"></el-input>
			</div>
			<div style="margin-bottom: 10px;" v-if="state == 1">
				<span style="width: 200px;display: inline-block;text-align: right;">类型：</span>
				<el-select v-model="type" placeholder="请选择公告类型" style="width:50%;">
					<el-option v-for="item in types" :key="item.value" :label="item.label" :value="item.value">
					</el-option>
				</el-select>
			</div>
			<div style="margin-bottom: 10px;" v-if="state == 6">
				<span style="width: 200px;display: inline-block;text-align: right;">内容：</span>
				<el-input style="width:50%;" v-model="title" placeholder="请输入内容"></el-input>
			</div>
			<div style="margin-bottom: 10px;" v-if="state == 7">
				<span style="width: 200px;display: inline-block;text-align: right;">昵称：</span>
				<el-input style="width:50%;" v-model="title" placeholder="请输入内容"></el-input>
			</div>
			<div style="margin-bottom: 10px;" v-if="state == 7">
				<span style="width: 200px;display: inline-block;text-align: right;">头像：</span>
				<div
					style=" display: inline-block;width:148px;height:148px;background-color: #fbfdff; border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
					<el-upload class="avatar-uploader" v-model="url"
						:action="$http.adornUrl2('/alioss/upload')" :show-file-list="false"
						:on-success="handleAvatarSuccess1">
						<img v-if="url" :src="url" class="avatar" style="width: 148px;height: 148px;" />
						<i v-else class="el-icon-plus avatar-uploader-icon" style="font-size: 28px;color: #8c939d"></i>
					</el-upload>
				</div>
			</div>
			<div style="margin-bottom: 10px;" v-if="state == 7">
				<span style="width: 200px;display: inline-block;text-align: right;">收益：</span>
				<el-input style="width:50%;" v-model="content" type="number" placeholder="请输入收益"></el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="releasNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
		<!-- 修改公告、轮播消息弹框 -->
		<el-dialog title="修改" :visible.sync="dialogFormVisible1" center>
			<el-form :model="form">
				<el-form-item label="标题：" :label-width="formLabelWidth" v-if="state == 1">
					<el-input v-model="form.title" style="width:65%;"></el-input>
				</el-form-item>
				<el-form-item label="链接：" :label-width="formLabelWidth" v-if="state == 1">
					<el-input v-model="form.url" style="width:65%;"></el-input>
				</el-form-item>
				<el-form-item label="类型：" :label-width="formLabelWidth" v-if="state == 1">
					<el-select v-model="form.type" placeholder="请选择类型" style="width:65%;">
						<el-option v-for="item in types" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</el-form-item>
				<el-form-item label="内容：" :label-width="formLabelWidth" v-if="state == 6">
					<el-input v-model="form.title" style="width:65%;"></el-input>
				</el-form-item>
				<el-form-item label="昵称：" :label-width="formLabelWidth" v-if="state == 7">
					<el-input v-model="form.title" style="width:65%;"></el-input>
				</el-form-item>
				<el-form-item label="头像：" :label-width="formLabelWidth" v-if="state == 7">
					<div
						style=" display: inline-block;width:148px;height:148px;background-color: #fbfdff; border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
						<el-upload class="avatar-uploader" v-model="form.url"
							:action="$http.adornUrl2('/alioss/upload')" :show-file-list="false"
							:on-success="handleAvatarSuccess">
							<img v-if="form.url" :src="form.url" class="avatar" style="width: 148px;height: 148px;" />
							<i v-else class="el-icon-plus avatar-uploader-icon" style="font-size: 28px;color: #8c939d"></i>
						</el-upload>
					</div>
				</el-form-item>
				<el-form-item label="收益：" :label-width="formLabelWidth" v-if="state == 7">
					<el-input v-model="form.content" type="number" style="width:65%;"></el-input>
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
				state: 1,
				url: '',
				title: '',
				type: '',
				id: '',
				content: '',
				flag: '',
				phone: '',
				content: '',
				title: '',
				types: [{
						value: 'word',
						label: '文字'
					},
					{
						value: 'url',
						label: '链接'
					}
				],
				flags: [{
						value: 1,
						label: '单个用户'
					},
					{
						value: 2,
						label: '全部用户'
					}
				],
				form: {
					id: '',
					title: '',
					url: '',
					type: '',
					state: '',
					content:'',
					types: [{
							value: 'word',
							label: '文字'
						},
						{
							value: 'url',
							label: '链接'
						}
					],
				},
				formLabelWidth: '200px',
				activeName: 'first',
				tableDataLoading: false,
				dialogFormVisible1: false,
				dialogFormVisible2: false,
				dialogFormVisible3: false,
				dialogFormVisible: false,
				tableData: [],
			}
		},
		methods: {
			// 详情跳转
			updataDetails(row) {
				this.$router.push({
					path: '/userDetail',
					query: {
						userId: row.userId
					}
				});
			},
			handleSizeChange(val) {
				this.size = val;
				if(this.state == 7){
					this.dataSelectPhb()
				}else{
					this.dataSelect()
				}
			},
			handleCurrentChange(val) {
				this.page = val;
				if(this.state == 7){
					this.dataSelectPhb()
				}else{
					this.dataSelect()
				}
			},
			handleClick(tab, event) {
				if (tab._props.label == '公告中心') {
					this.page = 1
					this.size = 10
					this.state = 1
					this.dataSelect()
				}
				if (tab._props.label == '用户反馈') {
					this.page = 1
					this.size = 10
					this.state = 2
					this.dataSelect()
				}
				if (tab._props.label == '订单消息') {
					this.page = 1
					this.size = 10
					this.state = 4
					this.dataSelect()
				}
				if (tab._props.label == '用户消息') {
					this.page = 1
					this.size = 10
					this.state = 5
					this.dataSelect()
				}
				if (tab._props.label == '公众号消息') {
					this.page = 1
					this.size = 10
					this.state = 7
					this.dataSelect()
				}
				if (tab._props.label == '消息推送') {
					this.page = 1
					this.size = 10
					this.state = 8
					this.dataSelect()
				}

				if (tab._props.label == '收益排行榜') {
					this.page = 1
					this.size = 10
					this.state = 7
					this.dataSelectPhb()
				}
			},
			// 刷新
			refresh() {
				if (this.state == 7 && this.activeName === 'shouyipaihang') {
					this.dataSelectPhb()
				} else {
					this.dataSelect()
				}
			},
			selectflag(val) {
				console.log(val)
			},
			// 消息推送
			magNotice() {
				this.dialogFormVisible3 = true
			},
			// 消息推送
			magNoticeTo() {
				if (this.flag == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择类型',
						type: 'warning'
					});
					return
				}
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
				if (this.flag == 1) {
					if (this.phone == '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请输入用户手机号',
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
						this.dialogFormVisible3 = false
						if (data.status == -100) {
					  this.$message({
								message: data.msg,
								type: 'error',
								duration: 1500,
								onClose: () => {
									this.title = ''
									this.content = ''
									this.phone = ''
									this.flag = ''
									this.dataSelect()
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
									this.phone = ''
									this.flag = ''
									this.dataSelect()
								}
							})
						}
					})
				}
				if (this.flag == 2) {
					this.$http({
						url: this.$http.adornUrl2('/cash/sendMsg'),
						method: 'get',
						params: this.$http.adornParams({
							'title': this.title,
							'content': this.content,
							'flag': this.flag,
					 })
					}).then(({
						data
					}) => {
						this.dialogFormVisible3 = false
						if (data.status == 0) {
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.title = ''
									this.content = ''
									this.phone = ''
									this.flag = ''
									this.dataSelect()
								}
							})
						}
					})
				}
			},
			// 添加公告弹框
			addNotice() {
				this.title = ''
				this.type = ''
				this.url = ''
				this.content = ''
				this.dialogFormVisible = true
			},
			// 添加公告
			releasNoticeTo() {
				if(this.state==1){
					if (this.title == '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请输入公告标题',
							type: 'warning'
						});
						return
					}

					if (this.type == '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请选择公告类型',
							type: 'warning'
						});
						return
					}
					if (this.type == 'url') {
						if (this.url == '') {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: '请输入公告链接',
								type: 'warning'
							});
							return
						}
					}
				}
				if(this.state==6){
					if (this.title == '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请输入内容',
							type: 'warning'
						});
						return
					}
				}


				this.$http({
					url: this.$http.adornUrl2('/message/add'),
					method: 'post',
					data: this.$http.adornData({
						'state': this.state,
						'url': this.url,
						'title': this.title,
						'type': this.type,
						'content':this.content,
						'money':this.content
					})
				}).then(({
					data
				}) => {
					if(data.status==0){
						this.dialogFormVisible = false
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								if(this.state == 7){
									this.dataSelectPhb()
								}else{
									this.dataSelect()
								}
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
			},
			// 修改弹框
			updates(index, rows) {
				this.form.state = rows.state;
				this.dialogFormVisible1 = true;
				this.form.id = rows.id;
				this.form.title = rows.title;
				this.form.url = rows.url;
				this.form.type = rows.type;
				this.form.content = rows.content;
			},
			// 修改商品类别
			amendNoticeTo() {
				if(this.form.type==1){
					if (this.form.title == '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请选择公告标题',
							type: 'warning'
						});
						return
					}
					if (this.form.type == '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请选择公告类型',
							type: 'warning'
						});
						return
					}
					if(this.form.type=='url'){
						if (this.form.url == '') {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: '请选择公告链接',
								type: 'warning'
							});
							return
						}
					}
				}
				if(this.form.type==6){
					if (this.form.title == '') {
						this.$notify({
							title: '提示',
							duration: 1800,
							message: '请选择内容',
							type: 'warning'
						});
						return
					}
				}

				this.$http({
					url: this.$http.adornUrl2('/message/update'),
					method: 'post',
					data: this.$http.adornData({
						'id': this.form.id,
						'state': this.form.state,
						'title': this.form.title,
						'url': this.form.url,
						'type': this.form.type,
						'content':this.form.content,
						'money':this.form.content,
					})
				}).then(({
					data
				}) => {
					if(data.status==0){
						this.dialogFormVisible1 = false
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								if(this.state == 7){
									this.dataSelectPhb()
								}else{
									this.dataSelect()
								}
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
			},
			// 删除公告
			deletes(row) {
				let delid = row.id
				this.id = delid
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl2(`/message/delete/${this.id}`),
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
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2(`/message/page/${this.state}/${this.page-1}/${this.size}`),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					if(this.state == 2){
						for (var i in data.data.content) {
							if (data.data.content[i].content != '') {
								data.data.content[i].contents = JSON.parse(data.data.content[i].content)
							}

						}
					}
					let returnData = data.data;
					this.tableData = returnData
					console.log('this.tableData',this.tableData)

				})
			},
			// 排行榜数据
			dataSelectPhb() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2(`/message/moneyList/${this.state}/${this.page-1}/${this.size}`),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					if(this.state == 2){
						for (var i in data.data.content) {
							if (data.data.content[i].content != '') {
								data.data.content[i].contents = JSON.parse(data.data.content[i].content)
							}

						}
					}
					let returnData = data.data;
					this.tableData = returnData
					console.log('this.tableData',this.tableData)

				})
			},

			handleAvatarSuccess(file, fileList) {
				this.form.url = file.data
			},
			handleAvatarSuccess1(file, fileList) {
				this.url = file.data
			},
		},
		mounted() {
			this.dataSelect()
		}
	};
</script>

<style scoped="scoped">
.message-page {
	padding: 0;
}

.message-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.message-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.message-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.message-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.message-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: flex-end;
	gap: 12px;
}

.message-filter__actions {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
}

.message-tabs {
	margin-bottom: 0;
}

.message-tabs >>> .el-tabs__header {
	margin-bottom: 12px;
}

.message-tabs >>> .el-tabs__item.is-active {
	color: #FE580D;
}

.message-tabs >>> .el-tabs__active-bar {
	background-color: #FE580D;
}

.message-table-card {
	margin-bottom: 0;
}

.message-table-card__toolbar {
	display: flex;
	justify-content: flex-end;
	margin-bottom: 12px;
}

.message-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.message-table >>> .el-table__body td {
	background: #ffffff;
}

.message-table__brand-text {
	color: #FE580D;
	cursor: pointer;
}

.message-table__brand-text:hover {
	color: #D94A0A;
}

.message-table__avatar {
	border-radius: 50%;
	object-fit: cover;
}

.message-pagination {
	text-align: center;
	margin-top: 12px;
}
</style>
