<template>
	<div class="nf-page allocation-page">
		<!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
		<div class="nf-page-hero allocation-hero">
			<span class="allocation-hero__badge">系统配置</span>
			<h2 class="allocation-hero__title">配置列表</h2>
			<p class="allocation-hero__desc">管理全局系统、微信、支付、短信等各类业务配置项，支持分类查看与编辑</p>
		</div>

		<!-- 操作白卡 -->
		<div class="nf-filter-card allocation-filter">
			<div class="allocation-filter__head">快捷操作</div>
			<div class="allocation-filter__body">
				<div class="allocation-filter__actions">
					<el-button size="small" type="primary" icon="document" @click="dataSelect">刷新</el-button>
				</div>
			</div>
		</div>

		<!-- tabs 零外距 + 表格白卡 -->
		<el-tabs v-model="activeName" @tab-click="handleClick" class="allocation-tabs">
			<el-tab-pane label="全局系统配置" name="first">
				<div class="nf-table-card allocation-table-card">
				<el-table v-loading="tableDataLoading" :data="tableData" class="allocation-table">
					<el-table-column fixed prop="type" label="编号" align="center" width="80">
					</el-table-column>
					<el-table-column prop="min" label="类型">
					</el-table-column>
					<el-table-column prop="value" label="内容" width="500">
						<template slot-scope="scope">
							<video style="width: 146px;height: 100px;" v-if="scope.row.id==350" :src="scope.row.value"
								type="audio/wav" controls="controls"></video>

							<span v-else>{{scope.row.value}}</span>
						</template>
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间">
					</el-table-column>
					<el-table-column label="操作" prop="id" width="120">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" :disabled="!isAuth('allocationList:update')"
								@click="amend(scope.$index, scope.row)">编辑
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				</div>
			</el-tab-pane>
			<el-tab-pane label="微信配置" name="sixth">
				<div class="nf-table-card allocation-table-card">
				<el-table v-loading="tableDataLoading" :data="tableData" class="allocation-table">
					<el-table-column fixed prop="type" label="编号" align="center" width="80">
					</el-table-column>
					<el-table-column prop="min" label="类型">
					</el-table-column>
					<el-table-column prop="value" label="内容" width="500">
					</el-table-column>
					<el-table-column prop="createAt" label="更新时间">
					</el-table-column>
					<el-table-column label="操作" prop="id" width="120">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" :disabled="!isAuth('allocationList:update')"
								@click="amend(scope.$index, scope.row)">编辑
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				</div>
			</el-tab-pane>
			<!-- <el-tab-pane label="公众号模板配置" name="sixths">
        <el-table v-loading="tableDataLoading" :data="tableData">
          <el-table-column fixed prop="type" label="编号" align="center" width="80">
          </el-table-column>
          <el-table-column prop="min" label="类型">
          </el-table-column>
          <el-table-column prop="value" label="内容" width="500">
          </el-table-column>
          <el-table-column prop="createAt" label="更新时间">
          </el-table-column>
          <el-table-column label="操作" prop="id" width="120">
            <template slot-scope="scope">
              <el-button size="mini" type="primary" :disabled="!isAuth('allocationList:update')"
                @click="amend(scope.$index, scope.row)">编辑
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane> -->
			<el-tab-pane label="支付宝配置" name="seventh">
				<div class="nf-table-card allocation-table-card">
				<el-table v-loading="tableDataLoading" :data="tableData" class="allocation-table">
					<el-table-column fixed prop="type" label="编号" align="center" width="80">
					</el-table-column>
					<el-table-column prop="min" label="类型">
					</el-table-column>
					<el-table-column prop="value" label="内容" width="500">
					</el-table-column>
					<el-table-column prop="createAt" label="更新时间">
					</el-table-column>
					<el-table-column label="操作" prop="id" width="120">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" :disabled="!isAuth('allocationList:update')"
								@click="amend(scope.$index, scope.row)">编辑
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				</div>
			</el-tab-pane>
			<el-tab-pane label="短信配置" name="eighth">
				<div class="nf-table-card allocation-table-card">
				<el-table v-loading="tableDataLoading" :data="tableData" class="allocation-table">
					<el-table-column fixed prop="type" label="编号" align="center" width="80">
					</el-table-column>
					<el-table-column prop="min" label="类型">
					</el-table-column>
					<el-table-column prop="value" label="内容" width="500">
					</el-table-column>
					<el-table-column prop="createAt" label="更新时间">
					</el-table-column>
					<el-table-column label="操作" prop="id" width="120">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" :disabled="!isAuth('allocationList:update')"
								@click="amend(scope.$index, scope.row)">编辑
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				</div>
			</el-tab-pane>
			<!--   <el-tab-pane label="APP消息推送配置" name="tenth">
        <el-table v-loading="tableDataLoading" :data="tableData">
          <el-table-column fixed prop="type" label="编号" align="center" width="80">
          </el-table-column>
          <el-table-column prop="min" label="类型">
          </el-table-column>
          <el-table-column prop="value" label="内容" width="500">
          </el-table-column>
          <el-table-column prop="createAt" label="更新时间">
          </el-table-column>
          <el-table-column label="操作" prop="id" width="120">
            <template slot-scope="scope">
              <el-button size="mini" type="primary" :disabled="!isAuth('allocationList:update')"
                @click="amend(scope.$index, scope.row)">编辑
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane> -->
			<el-tab-pane label="文件上传配置" name="tenths">
				<div class="nf-table-card allocation-table-card">
				<el-table v-loading="tableDataLoading" :data="tableData" class="allocation-table">
					<el-table-column fixed prop="type" label="编号" align="center" width="80">
					</el-table-column>
					<el-table-column prop="min" label="类型">
					</el-table-column>
					<el-table-column prop="value" label="内容" width="500">
					</el-table-column>
					<el-table-column prop="createAt" label="更新时间">
					</el-table-column>
					<el-table-column label="操作" prop="id" width="120">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" :disabled="!isAuth('allocationList:update')"
								@click="amend(scope.$index, scope.row)">编辑
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				</div>
			</el-tab-pane>
			<el-tab-pane label="协议配置" name="xieyi">
				<div class="nf-table-card allocation-table-card">
				<el-table v-loading="tableDataLoading" :data="tableData" class="allocation-table">
					<el-table-column fixed prop="type" label="编号" align="center" width="80">
					</el-table-column>
					<el-table-column prop="min" label="类型">
					</el-table-column>
					<el-table-column prop="value" label="内容" width="500">
						<template slot-scope="scope">
							<div
								style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;">
								{{scope.row.value}}
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间">
					</el-table-column>
					<el-table-column label="操作" prop="id" width="120">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" :disabled="!isAuth('allocationList:update')"
								@click="amend(scope.$index, scope.row)">编辑
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				</div>
			</el-tab-pane>
			<el-tab-pane label="图片配置" name="image">
				<div class="nf-table-card allocation-table-card">
				<el-table v-loading="tableDataLoading" :data="tableData" class="allocation-table">
					<el-table-column fixed prop="type" label="编号" align="center" width="80">
					</el-table-column>
					<el-table-column prop="min" label="类型">
					</el-table-column>
					<el-table-column prop="value" label="内容" width="500">
						<template slot-scope="scope">
							<div
								style="display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 3;overflow: hidden;max-height:80px;">
								{{scope.row.value}}
							</div>
						</template>
					</el-table-column>
					<el-table-column prop="createAt" label="创建时间">
					</el-table-column>
					<el-table-column label="操作" prop="id" width="120">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" :disabled="!isAuth('allocationList:update')"
								@click="amend(scope.$index, scope.row)">编辑
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				</div>
			</el-tab-pane>
			<el-tab-pane label="开关配置" name="kaiguan">
				<div class="nf-table-card allocation-table-card">
				<el-table v-loading="tableDataLoading" :data="tableData" class="allocation-table">
					<el-table-column fixed prop="type" label="编号" align="center" width="80">
					</el-table-column>
					<el-table-column prop="min" label="类型">
					</el-table-column>
					<el-table-column prop="value" label="内容" width="500">
					</el-table-column>
					<el-table-column prop="createAt" label="更新时间">
					</el-table-column>
					<el-table-column label="操作" prop="id" width="120">
						<template slot-scope="scope">
							<el-button size="mini" type="primary" :disabled="!isAuth('allocationList:update')"
								@click="amend(scope.$index, scope.row)">编辑
							</el-button>
						</template>
					</el-table-column>
				</el-table>
				</div>
			</el-tab-pane>
		</el-tabs>
		<!-- 修改弹框 -->
		<el-dialog title="修改" :visible.sync="dialogFormVisible" center>
			<el-form :model="form">
				<el-form-item label="配置类型：" :label-width="formLabelWidth">
					<el-input v-model="form.min" style="width:65%;" readonly></el-input>
				</el-form-item>
				<el-form-item label="内容：" :label-width="formLabelWidth">
					<quill-editor v-if="form.conditionFrom=='xieyi' " ref="myTextEditor" v-model="form.value"
						:options="quillOption"
						style="padding-bottom: 50px;height: 300px;width: 72%;display: inline-table;margin-bottom: 60px;">
					</quill-editor>
					<div v-else-if="form.type=='302'||form.type=='333'||form.type=='372'">
						<div
							style="height: 150px;width: 72%;border: 1px solid #efefef;border-radius: 6px;padding: 10px;">
							<span v-for="(item,index) in form.selfCouponList"
								style="border: 1px;margin-right: 5px;">{{item.couponName}} <i
									class="el-icon-circle-close" @click="del(index,item)"></i> ;</span>

						</div>
						<el-button type="primary" @click="yhqbtn()" style="margin: 5px;">选择优惠券</el-button>
					</div>
					<div v-else-if="form.type=='330'">
						<el-input v-model="form.value" style="width:65%;"></el-input>
						<div>
							<div id="container1" style="width:80%;height:500px;margin-top: 10px;"></div>
						</div>
					</div>
					<div
						v-else-if="form.type=='367'||form.type=='365'||form.type=='368'||form.type=='366'||form.type=='290'||form.type=='289'||form.type=='364'">
						<div>
							<el-tag v-for="(tag,j) in form.value.split(',')" :key="tag" closable
								:disable-transitions="false" @close="handleClose(tag,j)">
								{{tag}}
							</el-tag>
							<el-input class="input-new-tag" v-model="kd" ref="saveTagInput" size="small"
								style="width:120px;" placeholder="请输入属性名" @keyup.enter.native="handleInputConfirm()">
							</el-input>
							<el-button class="button-new-tag" size="small" @click="handleInputConfirm()">添加
							</el-button>
						</div>
					</div>
					<div v-else-if="form.conditionFrom=='image'">
						<!-- <el-input v-model="form.value" style="width:65%;"></el-input> -->
						<div
							style=" width:148px;height:148px;background-color: #fbfdff; border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;display: inline-block;">
							<el-upload class="avatar-uploader" v-model="form.value"
								:action="$http.adornUrl2('/alioss/upload')" :show-file-list="false"
								:on-success="handleAvatarSuccess1">
								<img v-if="form.value" :src="form.value" class="avatar"
									style="width: 148px;height: 148px;" />
								<i v-else class="el-icon-plus avatar-uploader-icon"
									style="font-size: 28px;color: #8c939d"></i>
							</el-upload>
						</div>
					</div>
					<div v-else-if="form.conditionFrom=='kaiguan'">
						<div>
							<el-radio-group v-model="form.value">
								<el-radio label="是">是</el-radio>
								<el-radio label="否">否</el-radio>
							</el-radio-group>
						</div>
					</div>
					<el-input v-else v-model="form.value" style="width:65%;"></el-input>
					<!-- <el-input v-model="form.value" style="width:65%;"></el-input> -->
				</el-form-item>
			</el-form>
			<div slot="footer" class="dialog-footer">
				<el-button @click="prey">取 消</el-button>
				<el-button type="primary" @click="amendNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
		<el-dialog title="优惠券列表" :visible.sync="dialogFormVisibleYhq" center>
			<div style="display: inline-block;float: right;">
				<el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="refresh">刷新
				</el-button>
			</div>
			<el-table v-loading="tableDataLoadingY" :data="tableDataYhq.content">
				<el-table-column prop="couponName" label="优惠券名称" width="150" fixed="left">
				</el-table-column>
				<el-table-column prop="type" label="优惠券类型" width="100">
					<template slot-scope="scope">
						<span v-if="scope.row.type==1">通用券</span>
						<span style="color: #FE580D;" v-if="scope.row.type==2">商品券</span>
					</template>
				</el-table-column>
				<el-table-column prop="lessMoney" label="优惠券面值" width="100">
				</el-table-column>
				<el-table-column prop="minMoney" label="优惠券最低消费" width="150">
				</el-table-column>
				<el-table-column prop="validDay" label="优惠券有效期限(天)" width="150">
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="150">
				</el-table-column>
				<el-table-column label="操作" width="150" fixed="right">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" @click="discuss(scope.$index,scope.row)">确认选择
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div style="text-align: center;margin-top: 10px;">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="size1" :current-page="page1"
					layout="total,sizes, prev, pager, next" :total="tableDataYhq.totalElements">
				</el-pagination>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	import {
		quillEditor
	} from 'vue-quill-editor'
	import 'quill/dist/quill.core.css'
	import 'quill/dist/quill.snow.css'
	import 'quill/dist/quill.bubble.css'
	import quillConfig from '@/utils/quill-config.js'
	import axios from 'axios';
	import {
		jsonp
	} from 'vue-jsonp'
	var geocoder, map, markersArray = [];
	export default {
		name: 'news',
		components: {
			quillEditor
		},
		data() {
			return {
				size: 10,
				page: 0,
				size1: 10,
				page1: 1,
				min: '',
				value: '',
				id: '',
				deployname: 'xitong',
				activeName: 'first',
				dialogFormVisible: false,
				dialogFormVisibleYhq: false,
				tableDataLoading: true,
				tableDataLoadingY: false,
				formLabelWidth: '200px',
				form: {
					id: '',
					min: '',
					value: '',
					type: '',
					conditionFrom: '',
					selfCouponList: []
				},
				tableData: [],
				quillOption: quillConfig,
				checkBoxData: [], //多选框选择的值
				tableDataYhq: {},
				selfCouponList: [],
				values: [],
				latitude: '', //纬度
				longitude: '', //经度
				campusDetails: '',
				kd: '',
			}
		},
		methods: {
			handleSizeChange(val) {
				this.size1 = val;
				this.yhqSelect();
			},
			handleCurrentChange(val) {
				this.page1 = val;
				this.yhqSelect();
			},
			handleClick(tab, event) {
				if (tab._props.label == '全局系统配置') {
					this.deployname = 'xitong'
					this.dataSelect()
				}
							if (tab._props.label == '微信配置') {
					this.deployname = 'weixin'
					this.dataSelect()
				}
				if (tab._props.label == '公众号模板配置') {
					this.deployname = 'xiaoxi'
					this.dataSelect()
				}
				if (tab._props.label == '支付宝配置') {
					this.deployname = 'zhifubao'
					this.dataSelect()
				}
				if (tab._props.label == '短信配置') {
					this.deployname = 'duanxin'
					this.dataSelect()
				}
				if (tab._props.label == 'APP消息推送配置') {
					this.deployname = 'push'
					this.dataSelect()
				}
				if (tab._props.label == '文件上传配置') {
					this.deployname = 'oss'
					this.dataSelect()
				}
				if (tab._props.label == '协议配置') {
					this.deployname = 'xieyi'
					this.dataSelect()
				}
				if (tab._props.label == '图片配置') {
					this.deployname = 'image'
					this.dataSelect()
				}
				if (tab._props.label == '开关配置') {
					this.deployname = 'kaiguan'
					this.dataSelect()
				}



			},
			// 重置
			cleans() {
				this.min = '';
				this.dataSelect()
			},
			// 修改弹框
			amend(index, rows) {
				this.dialogFormVisible = true;

				this.form.id = rows.id;
				this.form.type = rows.type
				this.form.min = rows.min;
				if (rows.value) {
					this.form.value = rows.value;
				} else {
					this.form.value = ''
				}

				this.form.conditionFrom = rows.conditionFrom;
				if (rows.selfCouponList) {
					this.form.selfCouponList = rows.selfCouponList
				} else {
					this.form.selfCouponList = []
				}

				this.getMyLocation()

			},
			// 修改商品类别
			amendNoticeTo() {
				if (this.form.type == 302 || this.form.type == 333 || this.form.type == 372) {
					this.values = []
					for (var i in this.form.selfCouponList) {
						this.values.push(this.form.selfCouponList[i].couponId)
					}
					this.form.value = this.values.toString()
				}
				this.$http({
					url: this.$http.adornUrl2('/common/save'),
					method: 'post',
					data: this.$http.adornData({
						'id': this.form.id,
						'type': this.form.type,
						'value': this.form.value,
					})
				}).then(({
					data
				}) => {
					if (data && data.status === 0) {
						this.dialogFormVisible = false
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					} else {
						this.$message.error(data.msg)
					}
				})

				if (this.form.id == 330) {
					var values = this.longitude + ',' + this.latitude
					this.$http({
						url: this.$http.adornUrl2('/common/save'),
						method: 'post',
						data: this.$http.adornData({
							'id': 331,
							'type': 331,
							'value': values,
						})
					}).then(({
						data
					}) => {
						if (data && data.status === 0) {
							console.log(data.msg)
							// this.dialogFormVisible = false
							// this.$message({
							// 	message: '操作成功',
							// 	type: 'success',
							// 	duration: 1500,
							// 	onClose: () => {
							// 		this.dataSelect()
							// 	}
							// })
						} else {
							console.log('经纬度提交失败', data.msg)
							// this.$message.error(data.msg)
						}
					})
				}
			},
			// 获取数据列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2(`/common/type/condition/${this.deployname}`),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'size': this.size
					})
				}).then(({
					data
				}) => {
					if (data && data.status === 0) {
						this.tableDataLoading = false
						let returnData = data.data;
						this.tableData = returnData
					}
				})
			},
			// 点击获取优惠券
			yhqbtn() {
				console.log('this.selfCouponList', this.form.selfCouponList)

				this.page1 = 1
				this.yhqSelect()
				this.dialogFormVisibleYhq = true
			},
			// 优惠券列表数据
			yhqSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/selfCoupon/list'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page1 - 1,
						'size': this.size1
					})
				}).then(({
					data
				}) => {
					if (data && data.status === 0) {
						this.tableDataLoading = false
						let returnData = data.data;
						this.tableDataYhq = returnData
					}
				})
			},
			refresh() {
				this.page1 = 1
				this.yhqSelect()
			},
			// 确认选择
			discuss(index, row) {
				// this.values.push(row.couponId)
				this.form.selfCouponList.push(row)
				this.dialogFormVisibleYhq = false

			},
			del(index, row) {
				// this.values.splice(index,1)
				this.form.selfCouponList.splice(index, 1)
			},
			//定位获得当前位置信息
			getMyLocation() {
				var geolocation = new qq.maps.Geolocation("ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75", "邻里邻居");
				geolocation.getIpLocation(this.showPosition, this.showErr);
				// geolocation.getLocation(this.showPosition, this.showErr);//或者用getLocation精确度比较高
			},
			showPosition(position) {
				console.log(position);
				// this.latitude = position.lat;
				// this.longitude = position.lng;
				// this.city = position.city;
				this.setMap();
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
				var map = new qq.maps.Map(document.getElementById("container1"), myOptions);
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

				var map = new qq.maps.Map(document.getElementById("container1"), {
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
						.latLng.getLng() + '&key=ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75&get_poi=1&output=jsonp', {
							myCustomUrlParam: 'veryNice'
						}).then(response => {
						console.log('response', response)
						that.address = response.result.formatted_addresses.recommend
						that.campusDetails = response.result.address
						that.form.value = response.result.address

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
			// 地图定位
			select() {
				console.log(this.form.value, this.form.value.replace(/^\s+|\s+$/gm, ''))

				if (this.form.value == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入详细地址',
						type: 'warning'
					});
					return
				} else {
					var add = this.form.value
					let that = this
					jsonp('https://apis.map.qq.com/ws/geocoder/v1/?address==' + add +
						'&key=ZBABZ-ZWECU-UQTVV-4LYDR-COK3F-5SF75&get_poi=1&output=jsonp', {
							myCustomUrlParam: 'veryNice'
						}).then(response => {
						// handle success
						if (response.message == '查询无结果') {
							this.$notify({
								title: '提示',
								duration: 1800,
								message: '详细地址输入有误，请重新输入',
								type: 'warning'
							});
							return
						}
						console.log('response', response)
						that.longitude = response.result.location.lng; // 经度
						that.latitude = response.result.location.lat; // 纬度
						that.setMap()
					}).catch(error => {
						// handle error
					}).then(() => {
						// always executed
					});
				}



			},
			prey() {
				this.dataSelect()
				this.dialogFormVisible = false
			},
			handleAvatarSuccess1(file, fileList) {
				this.form.value = file.data
			},
			handleClose(tag, j) {
				var detailarr = this.form.value.split(',')
				detailarr.splice(j, 1);
				this.form.value = detailarr.toString()
			},
			handleInputConfirm() {
				var detailarr = this.form.value.split(',')
				detailarr.push(this.kd)
				this.form.value = detailarr.toString()
				this.kd = ''

			},
		},
		mounted() {
			this.dataSelect()
		}
	}
</script>

<style scoped="scoped">
.allocation-page {
	padding: 0;
}

.allocation-hero__badge {
	display: inline-block;
	padding: 2px 10px;
	font-size: 12px;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
	margin-bottom: 8px;
}

.allocation-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.allocation-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

.allocation-filter__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
}

.allocation-filter__body {
	display: flex;
	flex-wrap: wrap;
	align-items: flex-end;
	gap: 12px;
}

.allocation-filter__actions {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
}

.allocation-tabs {
	margin-bottom: 0;
}

.allocation-tabs >>> .el-tabs__header {
	margin-bottom: 12px;
}

.allocation-tabs >>> .el-tabs__item.is-active {
	color: #FE580D;
}

.allocation-tabs >>> .el-tabs__active-bar {
	background-color: #FE580D;
}

.allocation-table-card {
	margin-bottom: 0;
}

.allocation-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.allocation-table >>> .el-table__body td {
	background: #ffffff;
}

.eit {
	height: 120px;
}

.button-new-tag {
	height: 32px;
	line-height: 31px;
	padding-top: 0;
	padding-bottom: 0;
	border-radius: 4px;
	border-top-left-radius: 0;
	border-bottom-left-radius: 0;
	background-color: #f5f7fa;
	position: relative;
	left: -5px;
	border-color: #dcdfe6;
	border: 1px solid #dcdfe6;
}

.input-new-tag {
	width: 90px;
	margin-left: 10px;
	vertical-align: bottom;
}
</style>
