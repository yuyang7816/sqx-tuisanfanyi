<template>
	<div class="nf-page shopamend-page">
		<!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
		<div class="nf-page-hero shopamend-hero">
			<div class="shopamend-hero__top">
				<a href="#" class="shopamend-hero__back" @click.prevent="prev">
					<icon-svg name="jiantou" class="shopamend-hero__back-icon"></icon-svg>
					返回
				</a>
				<span class="shopamend-hero__badge">商品管理</span>
			</div>
			<h2 class="shopamend-hero__title">商品修改</h2>
			<p class="shopamend-hero__desc">编辑商品基本信息、图片、规格属性与详情内容，修改后保存生效</p>
		</div>

		<!-- 表单白卡 -->
		<div class="nf-table-card shopamend-form-card">
			<div class="shopamend-section-head">基本信息</div>

			<div class="shopamend-form-grid">
				<div class="shopamend-form-grid__item">
					<span class="shopamend-form-grid__label">商品标题：</span>
					<el-input class="shopamend-input" placeholder="请输入商品标题" v-model="title" autosize></el-input>
				</div>
				<div class="shopamend-form-grid__item">
					<span class="shopamend-form-grid__label">商品分类：</span>
					<el-select v-model="typeId" filterable :remote-method="remoteMethod" :loading="loading"
						class="shopamend-input shopamend-input--select" placeholder="请选择商品类型">
						<el-option v-for="item in typeDatas" :key="item.value" :label="item.label" :value="item.value">
						</el-option>
					</el-select>
				</div>
				<div class="shopamend-form-grid__item">
					<span class="shopamend-form-grid__label">商品价格：</span>
					<el-input class="shopamend-input" placeholder="请输入商品价格" type="number" :min="0"
						:controls="false" v-model="price" autosize @blur="priceBtn()"></el-input>
				</div>
				<div class="shopamend-form-grid__item">
					<span class="shopamend-form-grid__label">商品销量：</span>
					<el-input class="shopamend-input" placeholder="请输入商品销量" type="number" :min="0"
						:controls="false" v-model="sales" autosize></el-input>
				</div>
				<div class="shopamend-form-grid__item">
					<span class="shopamend-form-grid__label">商品状态：</span>
					<el-select v-model="status" class="shopamend-input shopamend-input--select" placeholder="请选择商品状态">
						<el-option v-for="(item,index) in statusmain2" :key="item.index" :label="item.label"
							:value="item.value">
						</el-option>
					</el-select>
				</div>
				<div class="shopamend-form-grid__item">
					<span class="shopamend-form-grid__label">是否发货：</span>
					<el-select v-model="isExpress" class="shopamend-input shopamend-input--select" placeholder="请选择商品是否发货">
						<el-option v-for="(item,index) in isExpressmain" :key="item.index" :label="item.label"
							:value="item.value">
						</el-option>
					</el-select>
				</div>
				<div class="shopamend-form-grid__item">
					<span class="shopamend-form-grid__label">商品简介：</span>
					<el-input class="shopamend-input" placeholder="请输入商品简介" v-model="buyReason" autosize></el-input>
				</div>
				<div class="shopamend-form-grid__item">
					<span class="shopamend-form-grid__label">首页商品：</span>
					<el-radio-group v-model="homeGoods">
						<el-radio :label="1">是</el-radio>
						<el-radio :label="0">否</el-radio>
					</el-radio-group>
				</div>
				<div class="shopamend-form-grid__item">
					<span class="shopamend-form-grid__label">推三返一：</span>
					<el-radio-group v-model="isTsfy">
						<el-radio :label="1">参与</el-radio>
						<el-radio :label="0">不参与</el-radio>
					</el-radio-group>
				</div>
			</div>

			<div class="shopamend-section-head">商品图片</div>

			<div class="shopamend-form-row">
				<span class="shopamend-form-label">商品封面图：</span>
				<div class="shopamend-form-control">
					<div class="shopamend-upload-box">
						<el-upload class="avatar-uploader shopamend-avatar-uploader" v-model="coverImg"
							:action="$http.adornUrl2('/alioss/upload')" :show-file-list="false"
							:on-success="handleAvatarSuccess1">
							<img v-if="coverImg" :src="coverImg" class="shopamend-upload-img" />
							<i v-else class="el-icon-plus shopamend-upload-icon"></i>
						</el-upload>
					</div>
				</div>
			</div>

			<div class="shopamend-form-row shopamend-form-row--gallery">
				<span class="shopamend-form-label">商品轮播图：</span>
				<div class="shopamend-form-control shopamend-gallery">
					<div v-for="(item,index) of imgs" :key="index" class="shopamend-gallery-item">
						<img :src="item" class="shopamend-upload-img" />
						<div @click="clear(index)" class="shopamend-gallery-remove">
							<i class="el-icon-delete"></i>
						</div>
					</div>
					<div class="shopamend-gallery-upload">
						<el-upload :action="$http.adornUrl2('/alioss/upload')" list-type="picture-card"
							:on-success="handleUploadSuccess" :on-change="handleChange" :on-remove="handleRemove">
							<i class="el-icon-plus"></i>
						</el-upload>
					</div>
				</div>
			</div>

			<div class="shopamend-section-head">商品规格</div>

			<div class="shopamend-form-row">
				<span class="shopamend-form-label">商品规格：</span>
				<div class="shopamend-form-control shopamend-spec-wrap">
					<el-radio-group v-model="guige" @change="guigeChange">
						<el-radio :label="0">单规格</el-radio>
						<el-radio :label="1">多规格</el-radio>
					</el-radio-group>
					<div v-if="guigeshow" class="shopamend-spec-select">
						<el-select v-model="ruleId" placeholder="请选择商品规格" class="shopamend-input shopamend-input--select"
							@change="selectTrigger(ruleId)">
							<el-option v-for="(item,index) in specifdata" :key="item.index" :label="item.ruleName"
								:value="item.id">
							</el-option>
						</el-select>
					</div>
				</div>
			</div>

			<div v-if="ruleValue" class="shopamend-rule-block">
				<div class="shopamend-rule-item" v-for="(item,index) in ruleValue" :key="index">
					<div class="shopamend-rule-item__head">
						{{item.value}}
						<span @click="deleterule(index)">
							<icon-svg name="schu" class="shopamend-rule-icon"></icon-svg>
						</span>
					</div>
					<div class="shopamend-rule-item__tags">
						<el-tag :key="tag" v-for="(tag,j) in item.detail.split(',')" closable
							:disable-transitions="false" @close="handleClose(tag,j,item)">
							{{tag}}
						</el-tag>
						<el-input class="shopamend-tag-input" v-model="inputValues[index]" ref="saveTagInput" size="small"
							placeholder="请输入属性名" @keyup.enter.native="handleInputConfirm(index,item)">
						</el-input>
						<el-button class="shopamend-tag-btn" size="small" @click="handleInputConfirm(index,item)">添加
						</el-button>
					</div>
				</div>
				<div v-if="ruleshow" class="shopamend-rule-actions">
					<div v-if="isshow" class="shopamend-rule-actions__btns">
						<el-button type="primary" size="small" @click="btnToclick()">添加新规格</el-button>
						<el-button type="success" size="small" @click="create()">立即生成</el-button>
					</div>
				</div>
				<div v-if="!isshow" class="shopamend-rule-inline">
					<div class="shopamend-rule-inline__field">
						<span class="shopamend-rule-inline__label">规格：</span>
						<el-input class="shopamend-input shopamend-input--inline" v-model="releobject.value" placeholder="例:颜色"></el-input>
					</div>
					<div class="shopamend-rule-inline__field">
						<span class="shopamend-rule-inline__label">规格值：</span>
						<el-input class="shopamend-input shopamend-input--inline" v-model="releobject.detail" placeholder="例:黑色"></el-input>
					</div>
					<div class="shopamend-rule-inline__field shopamend-rule-inline__field--actions">
						<el-button type="primary" size="small" @click="speciTo()">确 定</el-button>
						<el-button size="small" @click="speciTotwo()">取 消</el-button>
					</div>
				</div>
			</div>

			<div v-if="valueshow" class="shopamend-filter-bar">
				<span v-for="(item,index) in ruleValue" :key="index">
					<el-input v-if="index==0" class="shopamend-filter-input" :placeholder="'请输入'+item.value"
						v-model="value0" autosize>
					</el-input>
					<el-input v-if="index==1" class="shopamend-filter-input" :placeholder="'请输入'+item.value"
						v-model="value1" autosize>
					</el-input>
					<el-input v-if="index==2" class="shopamend-filter-input" :placeholder="'请输入'+item.value"
						v-model="value2" autosize>
					</el-input>
					<el-input v-if="index==3" class="shopamend-filter-input" :placeholder="'请输入'+item.value"
						v-model="value3" autosize>
					</el-input>
					<el-input v-if="index==4" class="shopamend-filter-input" :placeholder="'请输入'+item.value"
						v-model="value4" autosize>
					</el-input>
					<el-input v-if="index==5" class="shopamend-filter-input" :placeholder="'请输入'+item.value"
						v-model="value5" autosize>
					</el-input>
					<el-input v-if="index==6" class="shopamend-filter-input" :placeholder="'请输入'+item.value"
						v-model="value6" autosize>
					</el-input>
				</span>
				<el-button size="small" type="primary" @click="shaixuan()">查询</el-button>
				<el-button size="small" type="primary" icon="document" @click="transferClcik()"
					:disabled="checkBoxData.length <= 0">
					批量修改
				</el-button>
			</div>

			<div v-if="valueshow" class="shopamend-section-head">商品属性</div>

			<div class="shopamend-form-row shopamend-form-row--property" v-if="valueshow">
				<span class="shopamend-form-label">商品属性：</span>
				<div class="shopamend-form-control shopamend-property" v-loading="tableDataLoading">
					<el-table :data="valueData" border @selection-change="changeFun" class="shopamend-property-table" style="width: auto;">
						<el-table-column type="selection" width="55" align="center"></el-table-column>
						<el-table-column
							v-for="(label, idx) in skuAttrLabels"
							:key="'attr-' + idx"
							:prop="'value' + idx"
							:label="label"
							width="120"
							align="center">
						</el-table-column>
						<el-table-column label="图片" width="90" align="center">
							<template slot-scope="scope">
								<div class="shopamend-sku-upload">
									<el-upload class="avatar-uploader shopamend-sku-uploader" v-model="scope.row.skuImg"
										:action="$http.adornUrl2('/alioss/upload')"
										:show-file-list="false" :on-success="handleAvatarSuccess">
										<img v-if="scope.row.skuImg" :src="scope.row.skuImg" class="shopamend-sku-img"
											@click="curRowIndex=scope.$index" />
										<i v-else class="el-icon-plus shopamend-sku-icon"
											@click="curRowIndex=scope.$index"></i>
									</el-upload>
								</div>
							</template>
						</el-table-column>
						<el-table-column label="售价" prop="skuPrice" width="110" align="center">
							<template slot-scope="scope">
								<el-input type="text" v-model="scope.row.skuPrice" class="shopamend-sku-input"></el-input>
							</template>
						</el-table-column>
						<el-table-column label="库存" prop="stock" width="110" align="center">
							<template slot-scope="scope">
								<el-input type="text" v-model="scope.row.stock" class="shopamend-sku-input"></el-input>
							</template>
						</el-table-column>
						<el-table-column label="销量" prop="sales" width="110" align="center">
							<template slot-scope="scope">
								<el-input type="text" v-model="scope.row.sales" class="shopamend-sku-input"></el-input>
							</template>
						</el-table-column>
						<el-table-column label="操作" width="100" align="center">
							<template slot-scope="scope">
								<el-button :disabled="!isAuth('userList:delete')" size="mini" type="danger"
									@click="deleter(scope.$index)">删除
								</el-button>
							</template>
						</el-table-column>
					</el-table>
				</div>
			</div>

			<div v-if="valueshow1" class="shopamend-section-head">商品属性</div>

			<div class="shopamend-form-row shopamend-form-row--property" v-if="valueshow1">
				<span class="shopamend-form-label">商品属性：</span>
				<div class="shopamend-form-control shopamend-property">
					<el-table :data="sku" border class="shopamend-property-table" style="width: auto;">
						<el-table-column label="图片" width="90" align="center">
							<template slot-scope="scope">
								<div class="shopamend-sku-upload">
									<el-upload class="avatar-uploader shopamend-sku-uploader" v-model="scope.row.skuImg"
										:action="$http.adornUrl2('/alioss/upload')"
										:show-file-list="false" :on-success="handleAvatarSuccess3">
										<img v-if="scope.row.skuImg" :src="scope.row.skuImg" class="shopamend-sku-img"
											@click="curRowIndex=scope.$index" />
										<i v-else class="el-icon-plus shopamend-sku-icon"
											@click="curRowIndex=scope.$index"></i>
									</el-upload>
								</div>
							</template>
						</el-table-column>
						<el-table-column label="售价" prop="skuPrice" width="110" align="center">
							<template slot-scope="scope">
								<el-input type="text" v-model="scope.row.skuPrice" class="shopamend-sku-input"></el-input>
							</template>
						</el-table-column>
						<el-table-column label="库存" prop="stock" width="110" align="center">
							<template slot-scope="scope">
								<el-input type="text" v-model="scope.row.stock" class="shopamend-sku-input"></el-input>
							</template>
						</el-table-column>
						<el-table-column label="销量" prop="sales" width="110" align="center">
							<template slot-scope="scope">
								<el-input type="text" v-model="scope.row.sales" class="shopamend-sku-input"></el-input>
							</template>
						</el-table-column>
					</el-table>
				</div>
			</div>

			<div class="shopamend-section-head">商品详情</div>

			<div class="shopamend-form-row shopamend-form-row--editor">
				<span class="shopamend-form-label">商品详情：</span>
				<div class="shopamend-form-control shopamend-editor-wrap">
					<quill-editor ref="myTextEditor" v-model="descrition" :options="quillOption"
						class="shopamend-editor">
					</quill-editor>
				</div>
			</div>

			<div class="shopamend-actions">
				<el-button size="small" type="primary" icon="document" @click="prev">返回上一页</el-button>
				<el-button size="small" type="primary" icon="document" @click="artiReleass">保存</el-button>
			</div>
		</div>

		<!-- 修改规格商品价格 -->
		<el-dialog title="修改规格商品价格" :visible.sync="dialogFormVisible" center class="shopamend-dialog">
			<div class="shopamend-dialog-row">
				<span class="shopamend-dialog-label">规格商品价格：</span>
				<el-input v-model="moneys" class="shopamend-dialog-input" type="number" min="0" placeholder="请输入规格商品价格"></el-input>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" @click="amendNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	import {
		quillEditor
	} from 'vue-quill-editor'
	import {
		Quill
	} from 'vue-quill-editor'
	import 'quill/dist/quill.core.css'
	import 'quill/dist/quill.snow.css'
	import 'quill/dist/quill.bubble.css'
	import quillConfig from '@/utils/quill-config.js'
	import Video from './video.js'
	Quill.register(Video, true)
	export default {
		name: 'Tinymce',
		components: {
			quillEditor
		},
		data() {
			return {
				type: '',
				typeId: '',
				title: '',
				merchants: '',
				originalPrice: '',
				price: '',
				memberPrice: '',
				agencyPrice: '0',
				coverImg: '',
				guige: '',
				postagePrice: 0,
				img: '',
				buyReason: '',
				sales: 0,
				status: 1,
				typeDatas: [],
				detailJson: [],
				imgs: [],
				value: [],
				potost: '',
				attr: [],
				brandId: '',
				brandIds: [],
				statusmain2: [{
						value: 1,
						label: '上架'
					},
					{
						value: 2,
						label: '下架'
					}
				],
				isExpress: 1,
				isTsfy: 0,
				isExpressmain: [{
						value: 1,
						label: '普通商品需要发货'
					},
				],
				positage: 0,
				valueshow: true,
				valueshow1: true,
				priceshow: false,
				specifdata: [],
				ruleValue: [],
				headerData: [],
				valueData: [],
				sku: [],
				releobject: {
					value: '',
					detail: ''
				},
				isshow: true,
				ruleshow: false,
				inputValues: {
					inputValue0: '',
					inputValue1: '',
					inputValue2: '',
					inputValue3: '',
					inputValue4: '',
					inputValue5: ''
				},
				ruleId: '',
				specif: '',
				propshow: false,
				guigeshow: true,
				attrName: '',
				headerData2: [],
				attrValue: [],
				skuImg: '',
				isSelect: '',
				homeGoods: '',
				isRecommend: '',
				isShow: false,
				hideUpload: false,
				limit: 1,
				hasChange: false,
				hasInit: false,
				tinymceId: 'tinymceId',
				height: 435,
				toolbar: [],
				menubar: 'file edit insert view format table',
				languageTypeList: {
					'en': 'en',
					'zh': 'zh_CN'
				},
				artiCletypes: [],
				descrition: '',
				curRowIndex: null,
				quillOption: quillConfig,
				checkList: [],
				value0: '',
				value1: '',
				value2: '',
				value3: '',
				value4: '',
				value5: '',
				value6: '',
				zhengData: [],
				checkBoxData: [],
				dialogFormVisible: false,
				moneys: '',
				brand: [],
				loading: false,
				list: [],
				numP:0,
				tableDataLoading:false,
			}
		},
		computed: {
			/** 规格属性列名（去掉图片/售价等固定列） */
			skuAttrLabels() {
				const fixed = ['图片', '售价', '库存', '销量', '操作', '会员价', '加盟价', '原价']
				const headers = this.headerData || []
				const labels = headers.filter(h => h && fixed.indexOf(h) === -1)
				if (labels.length) return labels
				// 兜底：按 detailJson 数量生成
				const n = (this.detailJson && this.detailJson.length) ? this.detailJson.length : 0
				const fallback = []
				for (let i = 0; i < n; i++) fallback.push('规格' + (i + 1))
				return fallback
			},
			options() {
				return {
					modules: {
						toolbar: {
							container: this.toolbarOptions,
							handlers: {
								image: value => {
									if (value) {
										this.$refs.uploadRef.handleClick();
									} else {
										this.quill.format("image", false);
									}
								},
								video: value => {
									if (value) {
										this.$refs.uploadRef.handleClick();
									} else {
										this.quill.format("video", false);
									}
								}
							}
						}
					},
					placeholder: '请输入···',
					theme: 'snow',
					...this.props
				}
			},
			quill() {
				const {
					quill
				} = this.$refs.quillEditor || {}
				return quill
			}
		},
		methods: {
			prev() {
				this.$router.back()
			},
			handleAvatarSuccess(file) {
				if (this.curRowIndex == 0) {
					this.skuImg = file.data;
					this.valueData[0].skuImg = this.skuImg
					return
				} else {
					this.skuImg = file.data;
					this.valueData[this.curRowIndex].skuImg = this.skuImg
				}
			},
			handleAvatarSuccess3(file) {
				this.skuImg = file.data;
				this.sku[0].skuImg = this.skuImg
			},
			agreeChange(val) {
				if (val == 1) {
					this.priceshow = true
					this.postagePrice = ''
				} else {
					this.priceshow = false
					this.postagePrice = 0
				}
			},
			guigeChange(val) {
				if (val == 0) {
					this.ruleId = 0
					this.valueshow1 = true
					this.valueshow = false
					this.guigeshow = false
					this.attr = []
					this.ruleshow = false
					this.ruleValue = []
					this.dansku()
				}
				if (val == 1) {
					this.ruleId = ''
					this.sku = []
					this.guigeshow = true
					this.valueshow1 = false
				}
			},
			dansku() {
				if (this.agencyPrice === '' || this.agencyPrice === undefined || this.agencyPrice === null || this.agencyPrice === 'undefined') {
					this.agencyPrice = '0'
				}
				if (this.price == '') {
					this.price = '0'
				}
				if (this.memberPrice === '' || this.memberPrice === undefined || this.memberPrice === null || this.memberPrice === 'undefined') {
					this.memberPrice = '0'
				}
				this.$http({
					url: this.$http.adornUrl2('/goods/onlyFormatAttr'),
					method: 'get',
					params: this.$http.adornParams({
						'price': this.price,
						'memberPrice': this.memberPrice,
						'agencyPrice': this.agencyPrice,
						'coverImg': this.coverImg,
					})
				}).then(({
					data
				}) => {
					let returnData = data.data;
					this.sku = returnData.value
					this.headerData2 = this.filterSkuHeader(returnData.header)
					this.valueshow = false
					this.propshow = true
					this.guigeshow = false
				})
			},
			echo(goodsId) {
				this.$http({
					url: this.$http.adornUrl2('/goods/formatAttr'),
					method: 'get',
					params: this.$http.adornParams({
						'goodsId': goodsId,
					})
				}).then(({
					data
				}) => {
					let returnData = data.data;
					this.sku = returnData.value
					this.headerData2 = this.filterSkuHeader(returnData.header)
					this.valueshow = false
					this.propshow = true
					this.guigeshow = false
				})
			},
			handleChange1(value) {
				this.value.forEach(element => {
					this.typeId = element;
				});
			},
			clear(index) {
				this.imgs.splice(index, 1);
			},
			handleChange(file, fileList) {
				this.hideUpload = fileList.length >= this.limit;
			},
			handleRemove(file, fileList) {
				this.hideUpload = fileList.length >= this.limit;
			},
			handleAvatarSuccess1(file, fileList) {
				this.coverImg = file.data
			},
			handleUploadSuccess(file, fileList) {
				this.potost += file.data + ','
			},
			init() {

				let id = this.$route.query.id
				this.$http({
					url: this.$http.adornUrl2('/goods/find'),
					method: 'get',
					params: this.$http.adornParams({
						'id': id
					})
				}).then(({
					data
				}) => {
					let returnData = data.data;
					let imgs = returnData.img.split(',')
					this.title = returnData.title
					this.id = returnData.id;
					this.imgs = imgs;
					this.buyReason = returnData.buyReason
					this.coverImg = returnData.coverImg
					this.title = returnData.title;
						this.originalPrice = returnData.price;
					this.typeId = Number(returnData.typeId);
					this.merchants = returnData.merchants;
					this.price = returnData.price;
					this.sales = returnData.sales;
					this.memberPrice = returnData.memberPrice;
					this.agencyPrice = returnData.agencyPrice;
					this.descrition = returnData.descrition;
					this.status = returnData.status;
					this.createAt = returnData.createAt;
					this.isSelect = returnData.isSelect;
					this.homeGoods = returnData.homeGoods;
					this.isRecommend = returnData.isRecommend;
					this.isExpress = returnData.isExpress;
					this.isTsfy = returnData.isTsfy != null ? returnData.isTsfy : 0;
					this.createAt = returnData.createAt;
					this.brandId = returnData.brandId;
					if (returnData.brandId) {
						this.checkList = returnData.brandId.split(',')
						console.log('this.checkList', this.checkList)
						for (var i in this.checkList) {
							this.checkList[i] = Number(this.checkList[i])
						}
					}

					let label = JSON.parse(returnData.type.parentId)
					let value = JSON.parse(returnData.type.id)
					this.value = [label, value]
					if (returnData.postagePrice) {
						if (returnData.postagePrice == '') {
							this.postagePrice = 0
						} else {
							this.postagePrice = returnData.postagePrice
						}

					} else {
						this.postagePrice = 0
					}


					if (this.postagePrice > 0) {
						this.positage = 1
						this.priceshow = true
					} else {
						this.positage = 0
						this.priceshow = false
					}

					this.attr = returnData.attr
					if (this.attr.length > 0) {
						this.guige = 1
						this.Triggerselect()
						this.create2()
						this.attrName = returnData.attr[0].attrName
						this.attrValue = returnData.attr[0].attrValue
						this.ruleId = returnData.attr[0].ruleId
						this.goodsId = returnData.attr[0].goodsId
						this.id = returnData.attr[0].id
					} else {
						this.guige = 0
						this.echo(this.id)
						this.ruleId = 0
						this.sku = returnData.sku
					}
				})
			},
			artiReleass() {
				let id = this.$route.query.id
				if (this.imgs == '') {
					this.img = this.potost
					this.img = this.img.substr(0, this.img.length - 1)
				} else {
					this.img = this.potost + this.imgs
				}
				if (this.sku.length == 0) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请选择商品规格',
						type: 'warning'
					});
					return
				}
				this.$http({
					url: this.$http.adornUrl2('/goods/update'),
					method: 'post',
					data: this.$http.adornData({
						'id': id,
						'img': this.img,
						'title': this.title,
						'typeId': this.typeId,
						'merchants': this.merchants,
						'originalPrice': this.originalPrice,
						'price': this.price,
						'memberPrice': this.memberPrice,
						'sales': this.sales,
						'brandId': this.checkList.toString(),
						'status': this.status,
						'coverImg': this.coverImg,
						'descrition': this.descrition,
						'isSelect': this.isSelect,
						'homeGoods': this.homeGoods,
						'buyReason': this.buyReason,
						'isRecommend': this.isRecommend,
						'isExpress': this.isExpress,
						'isTsfy': this.isTsfy,
						'postagePrice': this.postagePrice,
						'sku': this.sku,
						'attr': this.attr,
						'createAt': this.createAt,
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
								this.$router.push({
									path: '/shopAdmin'
								})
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

			specifSelect() {
				this.$http({
					url: this.$http.adornUrl2('/goods/info'),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					let returnData = data.data;
					this.specifdata = returnData;
				})
			},
			Triggerselect() {
				let id = this.$route.query.id
				this.$http({
					url: this.$http.adornUrl2('/goods/findAttrValue'),
					method: 'get',
					params: this.$http.adornParams({
						'goodsId': id
					})
				}).then(({
					data
				}) => {
					let returnData = data.data;
					this.ruleValue = returnData.attrValue
					this.attrName = returnData.attrName
					this.ruleshow = true
				})
			},
			deleter(index) {
				let length = this.sku.length
				if (length == 1) {
					this.$message({
						title: '提示',
						type: 'error',
						duration: 1800,
						message: '属性至少要有一个',
						type: 'warning'
					});
					return
				} else {
					this.sku.splice(index, 1);
				}
			},
			selectTrigger(val) {
				this.$http({
					url: this.$http.adornUrl2('/selfGoodsRule/find'),
					method: 'get',
					params: this.$http.adornParams({
						'id': val
					})
				}).then(({
					data
				}) => {
					let returnData = data.data;
					this.ruleValue = returnData.ruleValue
					this.attrName = returnData.ruleName
					this.ruleshow = true
					this.ruleId = returnData.id
					this.create()
				})
			},
			deleterule(index) {
				this.ruleValue.splice(index, 1);
			},
			btnToclick() {
				this.isshow = false
				this.releobject.value = ''
				this.releobject.detail = ''
			},
			speciTotwo() {
				this.isshow = true
				this.releobject.value = ''
				this.releobject.detail = ''
			},
			speciTo() {
				if (this.releobject.value == '') {
					this.$message({
						title: '提示',
						type: 'error',
						duration: 1800,
						message: '请输入规格',
						type: 'warning'
					});
					return
				}
				if (this.releobject.detail == '') {
					this.$message({
						title: '提示',
						duration: 1800,
						type: 'error',
						message: '请输入规格值',
						type: 'warning'
					});
					return
				}
				this.ruleValue.push({
					value: this.releobject.value,
					detail: this.releobject.detail
				});
				this.isshow = true
				this.releobject.value = ''
				this.releobject.detail = ''
			},
			handleClose(tag, j, item) {
				var detailarr = item.detail.split(',')
				detailarr.splice(detailarr.indexOf('tag'), 1);
				if (detailarr.length < 1) {
					this.$message({
						title: '提示',
						type: 'error',
						duration: 1800,
						message: '规格值至少要有一个',
						type: 'warning'
					});
					return
				} else {
					item.detail = String(detailarr)
				}
			},
			handleInputConfirm(index, item) {
				let inputValue = this.inputValues[index];
				if (inputValue) {
					var detailarr = item.detail.split(',')
					detailarr.push(inputValue)
					for (var i = 0; i < detailarr.length; i++) {
						for (var j = 0; j < detailarr.length; j++) {
							if (detailarr[i] == detailarr[j] && i != j) {
								detailarr.splice(j, 1);
							}
						}
					}
					item.detail = String(detailarr)
					this.inputValues[index] = '';
				}
				this.inputVisible = false;
			},
			create2() {
				let id = this.$route.query.id
				this.$http({
					url: this.$http.adornUrl2('/goods/formatAttr'),
					method: 'get',
					params: this.$http.adornParams({
						'goodsId': id
					})
				}).then(({
					data
				}) => {
					let returnData = data.data;
					this.zhengData = returnData.value
					this.headerData = this.filterSkuHeader(returnData.header)
					this.valueData = returnData.value
					for (var i in this.valueData) {
						this.valueData[i].ids = i
					}
					this.valueshow = true
					this.valueshow1 = false
					this.sku = returnData.value
					this.detailJson = returnData.value[0].detailJson.split(',')
				})
			},
			create() {
				this.tableDataLoading = true
				this.attr = []
				this.attr.push({
					attrName: this.attrName,
					attrValue: this.ruleValue,
					ruleId: this.ruleId
				})
				if (this.agencyPrice === '' || this.agencyPrice === undefined || this.agencyPrice === null || this.agencyPrice === 'undefined') {
					this.agencyPrice = '0'
				}
				if (this.price == '') {
					this.price = '0'
				}
				if (this.memberPrice === '' || this.memberPrice === undefined || this.memberPrice === null || this.memberPrice === 'undefined') {
					this.memberPrice = '0'
				}
				this.headerData = []
				this.detailJson = []
				this.$http({
					url: this.$http.adornUrl2(
						`/goods/isFormatAttr?coverImg=${this.coverImg}&price=${this.price}&memberPrice=${this.memberPrice}&agencyPrice=${this.agencyPrice}`
					),
					method: 'post',
					data: this.attr[0]
				}).then(({
					data
				}) => {
					let returnData = data.data;
					this.zhengData = returnData.value
					this.headerData = this.filterSkuHeader(returnData.header)
					this.valueData = returnData.value
					for (var i in this.valueData) {
						this.valueData[i].ids = i
					}
					this.valueshow = true
					this.valueshow1 = false
					this.sku = returnData.value
					this.detailJson = returnData.value[0].detailJson.split(',')
					this.tableDataLoading = false
				})
			},
			brandSelect() {
				let page = this.page - 1
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/selfGoodsBrand/result'),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.brandIds = returnData
				})
			},
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl2('/goodsType/result'),
					method: 'get',
					params: this.$http.adornParams({})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data;
					this.typeDatas = returnData
					this.list = this.typeDatas
				})
			},
			priceBtn() {
				if (this.price > 0) {
					this.memberPrice = (this.price * this.numP).toFixed(2)
				} else if (this.price == '') {

				} else {
					this.$message({
						title: '提示',
						type: 'error',
						duration: 1800,
						message: '商品价格有误',
						type: 'warning'
					});
				}

			},
			shaixuan() {
				var zhengData = this.zhengData
				var arr = []
				for (var i in zhengData) {
					if (this.value0 == zhengData[i].value0 && this.value1 == zhengData[i].value1 && this.value2 ==
						zhengData[i].value2) {
						arr.push(zhengData[i])
					}
					if (this.value0 == zhengData[i].value0 && this.value1 == zhengData[i].value1 && this.value2 == '') {
						arr.push(zhengData[i])
					}
					if (this.value0 == zhengData[i].value0 && this.value1 == '' && this.value2 == zhengData[i].value2) {
						arr.push(zhengData[i])
					}
					if (this.value0 == '' && this.value1 == zhengData[i].value1 && this.value2 == zhengData[i].value2) {
						arr.push(zhengData[i])
					}
					if (this.value0 == zhengData[i].value0 && this.value1 == '' && this.value2 == '') {
						arr.push(zhengData[i])
					}
					if (this.value0 == '' && this.value1 == zhengData[i].value1 && this.value2 == '') {
						arr.push(zhengData[i])
					}
					if (this.value0 == '' && this.value1 == '' && this.value2 == zhengData[i].value2) {
						arr.push(zhengData[i])
					}
					if (this.value0 == '' && this.value1 == '' && this.value2 == '') {
						arr.push(zhengData[i])
					}

				}
				this.valueData = arr
				console.log('this.valueData', this.valueData)
				console.log('arr', arr)

			},
			changeFun(val) {
				this.checkBoxData = val
			},
			/** 去掉会员价/加盟价表头，与表格列对齐 */
			filterSkuHeader(header) {
				if (!header || !header.length) return []
				return header.filter(item => item !== '会员价' && item !== '加盟价')
			},
			transferClcik() {
				this.moneys = ''
				this.dialogFormVisible = true
			},
			amendNoticeTo() {
				console.log('this.valueData```', this.valueData)
				console.log('this.checkBoxData', this.checkBoxData)
				for (var i in this.valueData) {
					for (var j in this.checkBoxData) {
						if (this.checkBoxData[j].ids == this.valueData[i].ids) {

							this.valueData[i].skuPrice = this.moneys
							this.checkBoxData[j].skuPrice = this.moneys
							this.valueData[i].memberPrice = (this.moneys * 0.9).toFixed(2)
							this.checkBoxData[j].memberPrice = (this.moneys * 0.9).toFixed(2)
						}
					}

				}
				this.dialogFormVisible = false
			},
			remoteMethod(query) {
				if (query !== '') {
					this.loading = true;
					setTimeout(() => {
						this.loading = false;
						this.typeDatas = this.list.filter(item => {
							return item.label.toLowerCase()
								.indexOf(query.toLowerCase()) > -1;
						});
					}, 200);
				} else {
					this.typeDatas = this.list
				}
			},
			xianshi() {
				this.$http({
					url: this.$http.adornUrl2('/common/type/247'),
					method: 'get',
					data: this.$http.adornData({})
			 }).then(({
					data
				}) => {
					if (data.status == 0) {
						this.numP = Number(data.data.value) 
					}
				})
			},
		},
		mounted() {
			this.init()
			this.dataSelect()
			this.specifSelect()
			this.brandSelect()
			this.xianshi()
		},

	}
</script>

<style scoped="scoped">
.shopamend-page {
	padding: 0;
	overflow-x: hidden;
}

/* hero */
.shopamend-hero {
	position: relative;
}

.shopamend-hero__top {
	display: flex;
	align-items: center;
	gap: 10px;
	margin-bottom: 10px;
}

.shopamend-hero__back {
	display: inline-flex;
	align-items: center;
	gap: 4px;
	font-size: 13px;
	line-height: 1;
	color: #606266;
	text-decoration: none;
	transition: color 0.2s;
}

.shopamend-hero__back:hover {
	color: #FE580D;
}

.shopamend-hero__back-icon {
	width: 1.2em;
	height: 1.2em;
	display: block;
}

.shopamend-hero__badge {
	display: inline-flex;
	align-items: center;
	height: 22px;
	padding: 0 10px;
	font-size: 12px;
	line-height: 1;
	color: #FE580D;
	background: #FFF1E8;
	border-radius: 4px;
}

.shopamend-hero__title {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 600;
	color: #1a2433;
	line-height: 1.3;
}

.shopamend-hero__desc {
	margin: 0;
	font-size: 13px;
	color: #909399;
	line-height: 1.5;
}

/* 表单白卡 */
.shopamend-form-card {
	margin-bottom: 0;
}

.shopamend-section-head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 12px;
	padding-bottom: 8px;
	border-bottom: 1px solid #e8eaed;
}

.shopamend-section-head:not(:first-child) {
	margin-top: 16px;
}

/* 基本信息网格 */
.shopamend-form-grid {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 12px 16px;
	margin-bottom: 4px;
}

.shopamend-form-grid__item {
	display: flex;
	align-items: center;
	gap: 8px;
	min-width: 0;
}

.shopamend-form-grid__label {
	flex-shrink: 0;
	width: 90px;
	font-size: 13px;
	color: #606266;
	text-align: right;
	white-space: nowrap;
}

.shopamend-input {
	flex: 1;
	min-width: 0;
	max-width: 280px;
}

.shopamend-input--select {
	width: 100%;
}

.shopamend-input--inline {
	max-width: 200px;
}

/* 表单行 */
.shopamend-form-row {
	display: flex;
	align-items: flex-start;
	gap: 12px;
	margin-bottom: 12px;
}

.shopamend-form-label {
	flex-shrink: 0;
	width: 120px;
	font-size: 13px;
	color: #606266;
	text-align: right;
	line-height: 32px;
}

.shopamend-form-control {
	flex: 1;
	min-width: 0;
	line-height: 32px;
}

.shopamend-form-row--gallery .shopamend-form-control,
.shopamend-form-row--editor .shopamend-form-control,
.shopamend-form-row--property .shopamend-form-control {
	line-height: normal;
}

/* 上传区 */
.shopamend-upload-box {
	width: 148px;
	height: 148px;
	background-color: #fbfdff;
	border: 1px dashed #c0ccda;
	border-radius: 6px;
	text-align: center;
	line-height: 148px;
	overflow: hidden;
}

.shopamend-upload-img {
	width: 140px;
	height: 140px;
	object-fit: cover;
	border-radius: 4px;
	vertical-align: middle;
}

.shopamend-upload-icon {
	font-size: 28px;
	color: #8c939d;
}

.shopamend-avatar-uploader >>> .el-upload {
	width: 100%;
	height: 148px;
	line-height: 148px;
	border: none;
	background: transparent;
}

/* 轮播图 */
.shopamend-gallery {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
	padding-top: 4px;
}

.shopamend-gallery-item {
	position: relative;
}

.shopamend-gallery-remove {
	position: absolute;
	width: 100%;
	height: 100%;
	left: 0;
	top: 0;
	opacity: 0;
	cursor: default;
	text-align: center;
	border-radius: 6px;
	background-color: rgba(0, 0, 0, .5);
	transition: opacity .3s;
	display: flex;
	align-items: center;
	justify-content: center;
}

.shopamend-gallery-remove i {
	margin: 0;
	font-size: 18px;
	color: #fff;
}

.shopamend-gallery-remove:hover {
	opacity: 0.8;
}

.shopamend-gallery-upload >>> .el-upload--picture-card {
	width: 148px;
	height: 148px;
	line-height: 148px;
}

/* 规格 */
.shopamend-spec-wrap {
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 12px;
	line-height: 32px;
}

.shopamend-spec-select {
	flex-shrink: 0;
}

.shopamend-rule-block {
	margin-left: 132px;
	margin-bottom: 12px;
}

.shopamend-rule-item {
	padding-left: 10px;
	margin-top: 12px;
}

.shopamend-rule-item__head {
	font-size: 13px;
	font-weight: 600;
	color: #303133;
	margin-bottom: 8px;
}

.shopamend-rule-icon {
	position: relative;
	top: 3px;
	left: 2px;
	width: 1.2em;
	height: 1.2em;
	cursor: pointer;
}

.shopamend-rule-item__tags {
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 8px;
}

.shopamend-tag-input {
	width: 120px;
}

.shopamend-tag-btn {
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
}

.shopamend-rule-actions {
	margin-top: 16px;
}

.shopamend-rule-actions__btns {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
}

.shopamend-rule-inline {
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 12px;
	margin-top: 16px;
}

.shopamend-rule-inline__field {
	display: flex;
	align-items: center;
	gap: 8px;
}

.shopamend-rule-inline__label {
	font-size: 13px;
	color: #606266;
	white-space: nowrap;
}

.shopamend-rule-inline__field--actions {
	gap: 8px;
}

/* 筛选栏 */
.shopamend-filter-bar {
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 8px;
	margin: 12px 0 12px 132px;
}

.shopamend-filter-input {
	width: 150px;
}

/* 商品属性表格 */
.shopamend-property {
	overflow-x: auto;
	width: 100%;
}

.shopamend-property-table {
	width: auto !important;
}

.shopamend-property-table >>> .el-table__body,
.shopamend-property-table >>> .el-table__header {
	width: auto !important;
}

.shopamend-property-table >>> .el-table__header th {
	background: #f7f8fa;
	color: #606266;
	font-weight: 600;
}

.shopamend-property-table >>> .el-table__body td {
	background: #ffffff;
}

.shopamend-property-table >>> .cell {
	text-align: center !important;
}

.shopamend-sku-input {
	width: 80px;
}

.shopamend-sku-input >>> .el-input__inner {
	text-align: center;
	font-size: 14px;
	padding: 0 8px;
}

.shopamend-sku-upload {
	width: 60px;
	height: 60px;
	margin: 0 auto;
	background-color: #fbfdff;
	border: 1px dashed #c0ccda;
	border-radius: 6px;
	text-align: center;
	line-height: 60px;
}

.shopamend-sku-uploader >>> .el-upload {
	width: 60px;
	height: 60px;
	line-height: 60px;
	border: none;
	background: transparent;
}

.shopamend-sku-img {
	border-radius: 6px;
	width: 50px;
	height: 50px;
	object-fit: cover;
}

.shopamend-sku-icon {
	font-size: 18px;
	color: #8c939d;
}

/* 富文本：高度只加在编辑区，避免工具栏+内容撑破后与底部按钮重叠 */
.shopamend-form-row--editor {
	align-items: flex-start;
	margin-bottom: 8px;
}

.shopamend-editor-wrap {
	max-width: 100%;
	overflow: visible;
	padding-bottom: 8px;
}

.shopamend-editor {
	width: 100%;
	max-width: 720px;
	height: auto !important;
	margin-bottom: 0;
}

.shopamend-editor >>> .ql-toolbar.ql-snow {
	border-radius: 4px 4px 0 0;
}

.shopamend-editor >>> .ql-container.ql-snow {
	height: 280px;
	min-height: 280px;
	border-radius: 0 0 4px 4px;
}

.shopamend-editor >>> .ql-editor {
	min-height: 240px;
}

/* 操作区 */
.shopamend-actions {
	display: flex;
	justify-content: center;
	flex-wrap: wrap;
	gap: 12px;
	position: relative;
	z-index: 2;
	clear: both;
	margin-top: 28px;
	padding: 20px 0 8px;
	border-top: 1px solid #e8eaed;
	background: #fff;
}

/* 弹框 */
.shopamend-dialog-row {
	display: flex;
	align-items: center;
	gap: 12px;
	margin-bottom: 10px;
}

.shopamend-dialog-label {
	flex-shrink: 0;
	width: 120px;
	font-size: 13px;
	color: #606266;
	text-align: right;
}

.shopamend-dialog-input {
	flex: 1;
	max-width: 400px;
}

@media (max-width: 992px) {
	.shopamend-form-grid {
		grid-template-columns: 1fr;
	}

	.shopamend-form-grid__label {
		width: 80px;
	}

	.shopamend-rule-block,
	.shopamend-filter-bar {
		margin-left: 0;
	}
}

@media (max-width: 768px) {
	.shopamend-form-row {
		flex-direction: column;
		align-items: stretch;
	}

	.shopamend-form-label {
		width: auto;
		text-align: left;
		line-height: 1.4;
	}

	.shopamend-input {
		max-width: 100%;
	}

	.shopamend-dialog-row {
		flex-direction: column;
		align-items: stretch;
	}

	.shopamend-dialog-label {
		width: auto;
		text-align: left;
	}

	.shopamend-dialog-input {
		max-width: 100%;
	}
}
</style>
