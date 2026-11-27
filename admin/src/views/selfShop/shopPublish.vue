<template>
  <div class="nf-page shoppublish-page">
    <!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
    <div class="nf-page-hero shoppublish-hero">
      <div class="shoppublish-hero__top">
        <a href="#" class="shoppublish-hero__back" @click.prevent="prev">
          <icon-svg name="jiantou" class="shoppublish-hero__back-icon"></icon-svg>
          返回
        </a>
        <span class="shoppublish-hero__badge">商品管理</span>
      </div>
      <h2 class="shoppublish-hero__title">商品发布</h2>
      <p class="shoppublish-hero__desc">填写商品基本信息、图片、规格属性与详情内容，完成后发布上架</p>
    </div>

    <!-- 表单白卡 -->
    <div class="nf-table-card shoppublish-form-card">
      <div class="shoppublish-section-head">基本信息</div>

      <div class="shoppublish-form-grid">
        <div class="shoppublish-form-grid__item">
          <span class="shoppublish-form-grid__label">商品标题：</span>
          <el-input class="shoppublish-input" placeholder="请输入商品标题" v-model="title" autosize></el-input>
        </div>
        <div class="shoppublish-form-grid__item">
          <span class="shoppublish-form-grid__label">商品分类：</span>
          <el-select v-model="typeId" filterable class="shoppublish-input shoppublish-input--select"
            placeholder="请选择商品类型">
            <el-option v-for="(item,index) in typeDatas" :key="index" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="shoppublish-form-grid__item">
          <span class="shoppublish-form-grid__label">商品价格：</span>
          <el-input class="shoppublish-input" placeholder="请输入商品价格" type="number" :min="0" :controls="false"
            v-model="price" autosize @blur="priceBtn()"></el-input>
        </div>
        <div class="shoppublish-form-grid__item">
          <span class="shoppublish-form-grid__label">商品销量：</span>
          <el-input class="shoppublish-input" placeholder="请输入商品销量" type="number" :min="0" :controls="false"
            v-model="sales" autosize></el-input>
        </div>
        <div class="shoppublish-form-grid__item">
          <span class="shoppublish-form-grid__label">商品状态：</span>
          <el-select v-model="status" class="shoppublish-input shoppublish-input--select" placeholder="请选择商品状态">
            <el-option v-for="(item,index) in statusmain2" :key="index" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="shoppublish-form-grid__item">
          <span class="shoppublish-form-grid__label">是否发货：</span>
          <el-select v-model="isExpress" class="shoppublish-input shoppublish-input--select" placeholder="请选择商品是否发货">
            <el-option v-for="(item,index) in isExpressmain" :key="index" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="shoppublish-form-grid__item">
          <span class="shoppublish-form-grid__label">商品简介：</span>
          <el-input class="shoppublish-input" placeholder="请输入商品简介" v-model="buyReason" autosize></el-input>
        </div>
        <div class="shoppublish-form-grid__item">
          <span class="shoppublish-form-grid__label">首页商品：</span>
          <el-radio-group v-model="homeGoods">
            <el-radio :label="1">是</el-radio>
            <el-radio :label="0">否</el-radio>
          </el-radio-group>
        </div>
        <div class="shoppublish-form-grid__item">
          <span class="shoppublish-form-grid__label">推三返一：</span>
          <el-radio-group v-model="isTsfy">
            <el-radio :label="1">参与</el-radio>
            <el-radio :label="0">不参与</el-radio>
          </el-radio-group>
        </div>
      </div>

      <div class="shoppublish-section-head">商品图片</div>

      <div class="shoppublish-form-row">
        <span class="shoppublish-form-label">商品封面图：</span>
        <div class="shoppublish-form-control">
          <div class="shoppublish-upload-box">

            <!-- https://tsfyadmin.xianmaxiong.com/sqx_fast/alioss/upload -->
            <el-upload class="avatar-uploader shoppublish-avatar-uploader" v-model="coverImg"
              :action="$http.adornUrl2('/alioss/upload')" :show-file-list="false" :on-success="handleAvatarSuccess1">
              <img v-if="coverImg" :src="coverImg" class="shoppublish-upload-img" />
              <i v-else class="el-icon-plus shoppublish-upload-icon"></i>
            </el-upload>
          </div>
          <div class="shoppublish-upload-hint">* 建议封面图大小为：333 * 333</div>
        </div>
      </div>

      <div class="shoppublish-form-row shoppublish-form-row--gallery">
        <span class="shoppublish-form-label">商品轮播图：</span>
        <div class="shoppublish-form-control shoppublish-gallery">
          <!-- https://tsfyadmin.xianmaxiong.com/sqx_fast/alioss/upload -->
          <el-upload :action="$http.adornUrl2('/alioss/upload')" list-type="picture-card"
            :on-success="handleUploadSuccess" :on-change="handleChange" :on-remove="handleRemove">
            <i class="el-icon-plus"></i>
          </el-upload>
        </div>
      </div>

      <div class="shoppublish-section-head">商品规格</div>

      <div class="shoppublish-form-row">
        <span class="shoppublish-form-label">商品规格：</span>
        <div class="shoppublish-form-control shoppublish-spec-wrap">
          <el-radio-group v-model="guige" @change="guigeChange">
            <el-radio :label="0">单规格</el-radio>
            <el-radio :label="1">多规格</el-radio>
          </el-radio-group>
          <div v-if="guigeshow" class="shoppublish-spec-select">
            <el-select v-model="ruleId" placeholder="请选择商品规格" class="shoppublish-input shoppublish-input--select"
              @change="selectTrigger(ruleId)">
              <el-option v-for="(item,index) in specifdata" :key="item.index" :label="item.ruleName" :value="item.id">
              </el-option>
            </el-select>
          </div>
        </div>
      </div>

      <div v-if="ruleValue" class="shoppublish-rule-block">
        <div class="shoppublish-rule-item" v-for="(item,index) in ruleValue" :key="index">
          <div class="shoppublish-rule-item__head">
            {{item.value}}
            <span @click="deleterule(index)">
              <icon-svg name="schu" class="shoppublish-rule-icon"></icon-svg>
            </span>
          </div>
          <div class="shoppublish-rule-item__tags">
            <el-tag :key="j" v-for="(tag,j) in item.detail.split(',')" closable :disable-transitions="false"
              @close="handleClose(tag,j,item)">
              {{tag}}
            </el-tag>
            <el-input class="shoppublish-tag-input" v-model="inputValues[index]" ref="saveTagInput" size="small"
              placeholder="请输入属性名" @keyup.enter.native="handleInputConfirm(index,item)">
            </el-input>
            <el-button class="shoppublish-tag-btn" size="small" @click="handleInputConfirm(index,item)">添加
            </el-button>
          </div>
        </div>
        <div v-if="ruleshow" class="shoppublish-rule-actions">
          <div v-if="isshow" class="shoppublish-rule-actions__btns">
            <el-button type="primary" size="small" @click="btnToclick()">添加新规格</el-button>
            <el-button type="success" size="small" @click="create()">立即生成</el-button>
          </div>
        </div>
        <div v-if="!isshow" class="shoppublish-rule-inline">
          <div class="shoppublish-rule-inline__field">
            <span class="shoppublish-rule-inline__label">规格：</span>
            <el-input class="shoppublish-input shoppublish-input--inline" v-model="releobject.value"
              placeholder="例:颜色"></el-input>
          </div>
          <div class="shoppublish-rule-inline__field">
            <span class="shoppublish-rule-inline__label">规格值：</span>
            <el-input class="shoppublish-input shoppublish-input--inline" v-model="releobject.detail"
              placeholder="例:黑色"></el-input>
          </div>
          <div class="shoppublish-rule-inline__field shoppublish-rule-inline__field--actions">
            <el-button type="primary" size="small" @click="speciTo()">确 定</el-button>
            <el-button size="small" @click="speciTotwo()">取 消</el-button>
          </div>
        </div>
      </div>

      <div v-if="propshow" class="shoppublish-filter-bar">
        <span v-for="(item,index) in ruleValue" :key="index">
          <el-input v-if="index==0" class="shoppublish-filter-input" :placeholder="'请输入'+item.value" v-model="value0"
            autosize>
          </el-input>
          <el-input v-if="index==1" class="shoppublish-filter-input" :placeholder="'请输入'+item.value" v-model="value1"
            autosize>
          </el-input>
          <el-input v-if="index==2" class="shoppublish-filter-input" :placeholder="'请输入'+item.value" v-model="value2"
            autosize>
          </el-input>
          <el-input v-if="index==3" class="shoppublish-filter-input" :placeholder="'请输入'+item.value" v-model="value3"
            autosize>
          </el-input>
          <el-input v-if="index==4" class="shoppublish-filter-input" :placeholder="'请输入'+item.value" v-model="value4"
            autosize>
          </el-input>
          <el-input v-if="index==5" class="shoppublish-filter-input" :placeholder="'请输入'+item.value" v-model="value5"
            autosize>
          </el-input>
          <el-input v-if="index==6" class="shoppublish-filter-input" :placeholder="'请输入'+item.value" v-model="value6"
            autosize>
          </el-input>
        </span>
        <el-button size="small" type="primary" @click="shaixuan()">查询</el-button>
        <el-button size="small" type="primary" icon="document" @click="transferClcik()"
          :disabled="checkBoxData.length <= 0">
          批量修改
        </el-button>
      </div>

      <div v-if="propshow" class="shoppublish-section-head">商品属性</div>

      <div class="shoppublish-form-row shoppublish-form-row--property" v-if="propshow">
        <span class="shoppublish-form-label">商品属性：</span>
        <div class="shoppublish-form-control shoppublish-property" v-loading="tableDataLoading">
          <el-table :data="valueData" border @selection-change="changeFun" class="shoppublish-property-table" style="width: auto;">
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
                <div class="shoppublish-sku-upload">
                  <el-upload class="avatar-uploader shoppublish-sku-uploader" v-model="scope.row.skuImg"
                    :action="$http.adornUrl2('/alioss/upload')" :show-file-list="false"
                    :on-success="handleAvatarSuccess">
                    <img v-if="scope.row.skuImg" :src="scope.row.skuImg" class="shoppublish-sku-img"
                      @click="curRowIndex=scope.$index" />
                    <i v-else class="el-icon-plus shoppublish-sku-icon" @click="curRowIndex=scope.$index"></i>
                  </el-upload>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="售价" prop="skuPrice" width="110" align="center">
              <template slot-scope="scope">
                <el-input type="text" v-model="scope.row.skuPrice" class="shoppublish-sku-input"></el-input>
              </template>
            </el-table-column>
            <el-table-column label="库存" prop="stock" width="110" align="center">
              <template slot-scope="scope">
                <el-input type="text" v-model="scope.row.stock" class="shoppublish-sku-input"></el-input>
              </template>
            </el-table-column>
            <el-table-column label="销量" prop="sales" width="110" align="center">
              <template slot-scope="scope">
                <el-input type="text" v-model="scope.row.sales" class="shoppublish-sku-input"></el-input>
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

      <div v-if="propshow1" class="shoppublish-section-head">商品属性</div>

      <div class="shoppublish-form-row shoppublish-form-row--property" v-if="propshow1">
        <span class="shoppublish-form-label">商品属性：</span>
        <div class="shoppublish-form-control shoppublish-property">
          <el-table :data="valueData2" border class="shoppublish-property-table" style="width: auto;">
            <el-table-column label="图片" width="90" align="center">
              <template slot-scope="scope">
                <div class="shoppublish-sku-upload">
                  <el-upload class="avatar-uploader shoppublish-sku-uploader" v-model="scope.row.skuImg"
                    :action="$http.adornUrl2('/alioss/upload')" :show-file-list="false"
                    :on-success="handleAvatarSuccess3">
                    <img v-if="scope.row.skuImg" :src="scope.row.skuImg" class="shoppublish-sku-img"
                      @click="curRowIndex=scope.$index" />
                    <i v-else class="el-icon-plus shoppublish-sku-icon" @click="curRowIndex=scope.$index"></i>
                  </el-upload>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="售价" prop="skuPrice" width="110" align="center">
              <template slot-scope="scope">
                <el-input type="text" v-model="scope.row.skuPrice" class="shoppublish-sku-input"></el-input>
              </template>
            </el-table-column>
            <el-table-column label="库存" prop="stock" width="110" align="center">
              <template slot-scope="scope">
                <el-input type="text" v-model="scope.row.stock" class="shoppublish-sku-input"></el-input>
              </template>
            </el-table-column>
            <el-table-column label="销量" prop="sales" width="110" align="center">
              <template slot-scope="scope">
                <el-input type="text" v-model="scope.row.sales" class="shoppublish-sku-input"></el-input>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <div class="shoppublish-section-head">商品详情</div>

      <div class="shoppublish-form-row shoppublish-form-row--editor">
        <span class="shoppublish-form-label">商品详情：</span>
        <div class="shoppublish-form-control shoppublish-editor-wrap">
          <quill-editor ref="myTextEditor" v-model="descrition" :options="quillOption" class="shoppublish-editor">
          </quill-editor>
        </div>
      </div>

      <div class="shoppublish-actions">
        <el-button size="small" type="primary" icon="document" @click="prev">返回上一页</el-button>
        <el-button size="small" type="primary" icon="document" @click="artiReleass">发布商品</el-button>
      </div>
    </div>

    <!-- 修改规格商品价格 -->
    <el-dialog title="修改规格商品价格" :visible.sync="dialogFormVisible" center class="shoppublish-dialog">
      <div class="shoppublish-dialog-row">
        <span class="shoppublish-dialog-label">规格商品价格：</span>
        <el-input v-model="moneys" class="shoppublish-dialog-input" type="number" min="0"
          placeholder="请输入规格商品价格"></el-input>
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
        specif: '',
        typeId: '',
        title: '',
        merchants: '',
        originalPrice: '',
        price: '',
        memberPrice: '',
        agencyPrice: '0',
        positage: 0,
        guige: 1,
        skuImg: '',
        ruleId: '',
        postagePrice: '',
        priceshow: false,
        isshow: true,
        buyReason: '',
        ruleshow: false,
        propshow: false,
        guigeshow: true,
        propshow1: false,
        ruleValue: [],
        attr: [],
        attrs: [],
        headerData: [],
        valueData: [],
        detailJson: [],
        inputValues: {
          inputValue0: '',
          inputValue1: '',
          inputValue2: '',
          inputValue3: '',
          inputValue4: '',
          inputValue5: ''
        },
        sku: [],
        img: '',
        sales: 0,
        status: 1,
        photos: '',
        typeDatas: [],
        value: [],
        isSelect: 1,
        homeGoods: 1,
        isRecommend: 1,
        isExpress: 1,
        isTsfy: 1,
        coverImg: '',
        valueData2: [],
        headerData2: [],
        statusmain2: [{
            value: 1,
            label: '上架'
          },
          {
            value: 2,
            label: '下架'
          }
        ],
        isExpressmain: [{
          value: 1,
          label: '普通商品需要发货'
        }, ],
        attrName: '',
        ruleName: '',
        attrValue: [],
        releobject: {
          value: '',
          detail: ''
        },
        brandId: '',
        checkList: [],
        brandIds: [],
        specifdata: [],
        dialogVisible: false,
        isShow: false,
        hideUpload: false,
        limit: 1,
        id: '',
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
        quillOption: quillConfig,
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
        numP: 0,
        tableDataLoading: false,
      }
    },
    computed: {
      /** 规格属性列名（去掉图片/售价等固定列） */
      skuAttrLabels() {
        const fixed = ['图片', '售价', '库存', '销量', '操作', '会员价', '加盟价', '原价']
        const headers = this.headerData || []
        const labels = headers.filter(h => h && fixed.indexOf(h) === -1)
        if (labels.length) return labels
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
        this.valueData2[0].skuImg = this.skuImg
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
        if (val == 1) {
          this.ruleId = ''
          this.guigeshow = true
          this.propshow1 = false
        } else {
          this.ruleId = 0
          this.guigeshow = false
          this.propshow1 = true
          this.propshow = false
          this.ruleshow = false
          this.attr = []
          this.ruleValue = []
          this.guigeclect()
        }
      },
      normalizePrice(val, fallback = '0') {
        if (val === '' || val === undefined || val === null || val === 'undefined') {
          return fallback
        }
        return val
      },
      normalizeSkuPrices(list) {
        ;
        (list || []).forEach(item => {
          item.agencyPrice = this.normalizePrice(item.agencyPrice, 0)
          item.memberPrice = this.normalizePrice(item.memberPrice, 0)
          item.skuPrice = this.normalizePrice(item.skuPrice, 0)
        })
        return list
      },
      guigeclect() {
        this.agencyPrice = this.normalizePrice(this.agencyPrice)
        if (this.price == '') {
          this.price = '0'
        }
        this.memberPrice = this.normalizePrice(this.memberPrice)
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
          this.headerData2 = this.filterSkuHeader(returnData.header)
          this.valueData2 = returnData.value
          this.propshow = false
          this.propshow1 = true
          this.sku = this.normalizeSkuPrices(returnData.value)
        })
      },
      handleChange1(value) {
        this.value.forEach(element => {
          this.typeId = element;
        });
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
        this.photos += file.data + ','
      },
      prev() {
        this.$router.back()
      },
      artiReleass() {
        let photost = this.photos;
        photost = photost.substr(0, photost.length - 1)
        if (this.title == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入商品标题',
            type: 'warning'
          });
          return
        }
        if (this.typeId == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请选择商品类型',
            type: 'warning'
          });
          return
        }
        if (this.price == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入商品价格',
            type: 'warning'
          });
          return
        }
        if (this.price < 1) {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '商品价格不能小于1元',
            type: 'warning'
          });
          return
        }
        this.memberPrice = this.normalizePrice(this.memberPrice)
        this.agencyPrice = this.normalizePrice(this.agencyPrice)
        this.normalizeSkuPrices(this.sku)

        if (this.status == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请选择商品状态',
            type: 'warning'
          });
          return
        }
        if (this.buyReason == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入商品简介',
            type: 'warning'
          });
          return
        }
        if (this.coverImg == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请选择商品封面图',
            type: 'warning'
          });
          return
        }
        if (this.descrition == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入商品详情',
            type: 'warning'
          });
          return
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
        console.log(this.postagePrice)
        if (this.positage == 1) {
          if (this.postagePrice === '') {
            this.$notify({
              title: '提示',
              duration: 1800,
              message: '请输入邮费',
              type: 'warning'
            });
            return
          }
        }

        this.$http({
          url: this.$http.adornUrl2('/goods/save'),
          method: 'post',
          data: this.$http.adornData({
            'img': photost,
            'title': this.title,
            'typeId': this.typeId,
            'merchants': this.merchants,
            'originalPrice': this.price,
            'price': this.price,
            'memberPrice': this.memberPrice,
            'agencyPrice': this.agencyPrice,
            'sales': this.sales,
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
            'brandId': this.checkList.toString()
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
                this.title = ''
                this.type = ''
                this.merchants = ''
                this.price = ''
                this.memberPrice = ''
                this.originalPrice = ''
                this.sales = ''
                this.descrition = ''
                this.postagePrice = ''
                this.status = ''
                this.buyReason = ''
                this.brandId = ''
                this.agencyPrice = ''
                this.checkList = []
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
      create() {
        this.tableDataLoading = true
        this.value0 = ''
        this.value1 = ''
        this.value2 = ''
        this.value3 = ''
        this.value4 = ''
        this.value5 = ''
        this.value6 = ''
        this.attr = []
        this.headerData = []
        this.detailJson = []
        this.attr.push({
          attrName: this.attrName,
          attrValue: this.ruleValue,
          ruleId: this.ruleId
        })
        this.agencyPrice = this.normalizePrice(this.agencyPrice)
        if (this.price == '') {
          this.price = '0'
        }
        this.memberPrice = this.normalizePrice(this.memberPrice)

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
          this.valueData = this.normalizeSkuPrices(returnData.value)
          for (var i in this.valueData) {
            this.valueData[i].ids = i
          }
          this.propshow = true
          this.propshow1 = false

          this.sku = this.valueData
          this.detailJson = returnData.value[0].detailJson.split(',')
          this.tableDataLoading = false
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
    },
    mounted() {
      this.dataSelect()
      this.specifSelect()
      this.brandSelect()
      this.xianshi()
    },

  }
</script>

<style scoped="scoped">
  .shoppublish-page {
    padding: 0;
    overflow-x: hidden;
  }

  .shoppublish-hero {
    position: relative;
  }

  .shoppublish-hero__top {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 10px;
  }

  .shoppublish-hero__back {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    line-height: 1;
    color: #606266;
    text-decoration: none;
    transition: color 0.2s;
  }

  .shoppublish-hero__back:hover {
    color: #FE580D;
  }

  .shoppublish-hero__back-icon {
    width: 1.2em;
    height: 1.2em;
    display: block;
  }

  .shoppublish-hero__badge {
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

  .shoppublish-hero__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .shoppublish-hero__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .shoppublish-form-card {
    margin-bottom: 0;
  }

  .shoppublish-section-head {
    font-size: 13px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid #e8eaed;
  }

  .shoppublish-section-head:not(:first-child) {
    margin-top: 16px;
  }

  .shoppublish-form-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px 16px;
    margin-bottom: 4px;
  }

  .shoppublish-form-grid__item {
    display: flex;
    align-items: center;
    gap: 8px;
    min-width: 0;
  }

  .shoppublish-form-grid__label {
    flex-shrink: 0;
    width: 90px;
    font-size: 13px;
    color: #606266;
    text-align: right;
    white-space: nowrap;
  }

  .shoppublish-input {
    flex: 1;
    min-width: 0;
    max-width: 280px;
  }

  .shoppublish-input--select {
    width: 100%;
  }

  .shoppublish-input--inline {
    max-width: 200px;
  }

  .shoppublish-form-row {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    margin-bottom: 12px;
  }

  .shoppublish-form-label {
    flex-shrink: 0;
    width: 120px;
    font-size: 13px;
    color: #606266;
    text-align: right;
    line-height: 32px;
  }

  .shoppublish-form-control {
    flex: 1;
    min-width: 0;
    line-height: 32px;
  }

  .shoppublish-form-row--gallery .shoppublish-form-control,
  .shoppublish-form-row--editor .shoppublish-form-control,
  .shoppublish-form-row--property .shoppublish-form-control {
    line-height: normal;
  }

  .shoppublish-upload-box {
    width: 148px;
    height: 148px;
    background-color: #fbfdff;
    border: 1px dashed #c0ccda;
    border-radius: 6px;
    text-align: center;
    line-height: 148px;
    overflow: hidden;
  }

  .shoppublish-upload-img {
    width: 140px;
    height: 140px;
    object-fit: cover;
    border-radius: 4px;
    vertical-align: middle;
  }

  .shoppublish-upload-icon {
    font-size: 28px;
    color: #8c939d;
  }

  .shoppublish-upload-hint {
    margin-top: 6px;
    font-size: 12px;
    color: #909399;
    line-height: 1.4;
  }

  .shoppublish-avatar-uploader>>>.el-upload {
    width: 100%;
    height: 148px;
    line-height: 148px;
    border: none;
    background: transparent;
  }

  .shoppublish-gallery {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    padding-top: 4px;
  }

  .shoppublish-gallery>>>.el-upload--picture-card {
    width: 148px;
    height: 148px;
    line-height: 148px;
  }

  .shoppublish-spec-wrap {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 12px;
    line-height: 32px;
  }

  .shoppublish-spec-select {
    flex-shrink: 0;
  }

  .shoppublish-rule-block {
    margin-left: 132px;
    margin-bottom: 12px;
  }

  .shoppublish-rule-item {
    padding-left: 10px;
    margin-top: 12px;
  }

  .shoppublish-rule-item__head {
    font-size: 13px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
  }

  .shoppublish-rule-icon {
    position: relative;
    top: 3px;
    left: 2px;
    width: 1.2em;
    height: 1.2em;
    cursor: pointer;
  }

  .shoppublish-rule-item__tags {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 8px;
  }

  .shoppublish-tag-input {
    width: 120px;
  }

  .shoppublish-tag-btn {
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

  .shoppublish-rule-actions {
    margin-top: 16px;
  }

  .shoppublish-rule-actions__btns {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }

  .shoppublish-rule-inline {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 12px;
    margin-top: 16px;
  }

  .shoppublish-rule-inline__field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .shoppublish-rule-inline__label {
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .shoppublish-rule-inline__field--actions {
    gap: 8px;
  }

  .shoppublish-filter-bar {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 8px;
    margin: 12px 0 12px 132px;
  }

  .shoppublish-filter-input {
    width: 150px;
  }

  .shoppublish-property {
    overflow-x: auto;
    width: 100%;
  }

  .shoppublish-property-table {
    width: auto !important;
  }

  .shoppublish-property-table >>> .el-table__body,
  .shoppublish-property-table >>> .el-table__header {
    width: auto !important;
  }

  .shoppublish-property-table>>>.el-table__header th {
    background: #f7f8fa;
    color: #606266;
    font-weight: 600;
  }

  .shoppublish-property-table>>>.el-table__body td {
    background: #ffffff;
  }

  .shoppublish-property-table>>>.cell {
    text-align: center !important;
  }

  .shoppublish-sku-input {
    width: 80px;
  }

  .shoppublish-sku-input >>> .el-input__inner {
    text-align: center;
    font-size: 14px;
    padding: 0 8px;
  }

  .shoppublish-sku-upload {
    width: 60px;
    height: 60px;
    margin: 0 auto;
    background-color: #fbfdff;
    border: 1px dashed #c0ccda;
    border-radius: 6px;
    text-align: center;
    line-height: 60px;
  }

  .shoppublish-sku-uploader>>>.el-upload {
    width: 60px;
    height: 60px;
    line-height: 60px;
    border: none;
    background: transparent;
  }

  .shoppublish-sku-img {
    border-radius: 6px;
    width: 50px;
    height: 50px;
    object-fit: cover;
  }

  .shoppublish-sku-icon {
    font-size: 18px;
    color: #8c939d;
  }

  .shoppublish-form-row--editor {
    align-items: flex-start;
    margin-bottom: 8px;
  }

  .shoppublish-editor-wrap {
    max-width: 100%;
    overflow: visible;
    padding-bottom: 8px;
  }

  .shoppublish-editor {
    width: 100%;
    max-width: 720px;
    height: auto !important;
    margin-bottom: 0;
  }

  .shoppublish-editor>>>.ql-toolbar.ql-snow {
    border-radius: 4px 4px 0 0;
  }

  .shoppublish-editor>>>.ql-container.ql-snow {
    height: 280px;
    min-height: 280px;
    border-radius: 0 0 4px 4px;
  }

  .shoppublish-editor>>>.ql-editor {
    min-height: 240px;
  }

  .shoppublish-actions {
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

  .shoppublish-dialog-row {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 10px;
  }

  .shoppublish-dialog-label {
    flex-shrink: 0;
    width: 120px;
    font-size: 13px;
    color: #606266;
    text-align: right;
  }

  .shoppublish-dialog-input {
    flex: 1;
    max-width: 400px;
  }

  @media (max-width: 992px) {
    .shoppublish-form-grid {
      grid-template-columns: 1fr;
    }

    .shoppublish-form-grid__label {
      width: 80px;
    }

    .shoppublish-rule-block,
    .shoppublish-filter-bar {
      margin-left: 0;
    }
  }

  @media (max-width: 768px) {
    .shoppublish-form-row {
      flex-direction: column;
      align-items: stretch;
    }

    .shoppublish-form-label {
      width: auto;
      text-align: left;
      line-height: 1.4;
    }

    .shoppublish-input {
      max-width: 100%;
    }

    .shoppublish-dialog-row {
      flex-direction: column;
      align-items: stretch;
    }

    .shoppublish-dialog-label {
      width: auto;
      text-align: left;
    }

    .shoppublish-dialog-input {
      max-width: 100%;
    }
  }
</style>
