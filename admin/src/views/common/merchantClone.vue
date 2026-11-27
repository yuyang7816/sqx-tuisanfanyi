<template>
  <div class="merchantclone-page">
    <div class="merchantclone-container">
      <!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
      <div class="nf-page-hero merchantclone-hero">
        <span class="merchantclone-hero__badge">商家入驻</span>
        <h2 class="merchantclone-hero__title">店铺入驻申请</h2>
        <p class="merchantclone-hero__desc">填写店铺、主体与经营者信息，提交后 1-3 个工作日内完成审核，结果将以短信通知</p>
      </div>

      <!-- 表单白卡 -->
      <div class="nf-table-card merchantclone-form-card">
        <el-form
          @keyup.enter.native="dataFormSubmit()"
          status-icon
          class="merchantclone-form"
        >
          <div class="merchantclone-section-head">店铺信息</div>

          <div class="merchantclone-form-row">
            <span class="merchantclone-form-label">店铺名称:</span>
            <div class="merchantclone-form-control">
              <el-form-item prop="storeName">
                <el-input v-model="storeName" placeholder="请输入店铺名称"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="merchantclone-form-row">
            <span class="merchantclone-form-label">店铺类型:</span>
            <div class="merchantclone-form-control">
              <el-form-item>
                <el-select
                  v-model="storeType"
                  placeholder="请选择店铺类型"
                  class="merchantclone-select"
                  @change="selectTrigger(storeType)"
                >
                  <el-option
                    v-for="item in storeTypes"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  ></el-option>
                </el-select>
              </el-form-item>
            </div>
          </div>

          <div class="merchantclone-form-row">
            <span class="merchantclone-form-label">客服电话:</span>
            <div class="merchantclone-form-control">
              <el-form-item prop="serverPhone">
                <el-input v-model="serverPhone" type="serverPhone" placeholder="请输入客服电话"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="merchantclone-form-row">
            <span class="merchantclone-form-label">店铺负责人:</span>
            <div class="merchantclone-form-control">
              <el-form-item prop="legal">
                <el-input v-model="legal" type="legal" placeholder="请输入店铺负责人姓名"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="merchantclone-form-row">
            <span class="merchantclone-form-label">负责人电话:</span>
            <div class="merchantclone-form-control">
              <el-form-item prop="legalPhone">
                <el-input v-model="legalPhone" type="legalPhone" placeholder="请输入店铺负责人电话"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="merchantclone-form-row">
            <span class="merchantclone-form-label">店铺地址:</span>
            <div class="merchantclone-form-control">
              <el-form-item>
                <el-cascader
                  class="merchantclone-cascader"
                  size="large"
                  ref="cascaderAddr"
                  :options="options"
                  v-model="storeAddress"
                  placeholder="请选择省份和城市"
                  @change="handleChange"
                ></el-cascader>
              </el-form-item>
            </div>
          </div>

          <div class="merchantclone-form-row">
            <span class="merchantclone-form-label"></span>
            <div class="merchantclone-form-control">
              <el-form-item prop="storeAddressDetail">
                <el-input v-model="storeAddressDetail" placeholder="请输入店铺详细地址"></el-input>
              </el-form-item>
            </div>
          </div>

          <template v-if="storeType > 1">
            <div class="merchantclone-section-head">主体信息</div>

            <div class="merchantclone-form-row" v-if="storeType == 2">
              <span class="merchantclone-form-label">商户名称:</span>
              <div class="merchantclone-form-control">
                <el-form-item prop="companyName">
                  <el-input v-model="companyName" placeholder="请输入商户名称"></el-input>
                </el-form-item>
              </div>
            </div>

            <div class="merchantclone-form-row" v-if="storeType == 3">
              <span class="merchantclone-form-label">公司名称:</span>
              <div class="merchantclone-form-control">
                <el-form-item prop="companyName">
                  <el-input v-model="companyName" placeholder="请输入公司名称"></el-input>
                </el-form-item>
              </div>
            </div>

            <div class="merchantclone-form-row" v-if="storeType == 4">
              <span class="merchantclone-form-label">组织名称:</span>
              <div class="merchantclone-form-control">
                <el-form-item prop="companyName">
                  <el-input v-model="companyName" placeholder="请输入组织名称"></el-input>
                </el-form-item>
              </div>
            </div>

            <div class="merchantclone-form-row">
              <span class="merchantclone-form-label">营业执照编号:</span>
              <div class="merchantclone-form-control">
                <el-form-item prop="companyCode">
                  <el-input v-model="companyCode" placeholder="请输入营业执照编号"></el-input>
                </el-form-item>
              </div>
            </div>

            <div class="merchantclone-form-row">
              <span class="merchantclone-form-label">公司注册地址省:</span>
              <div class="merchantclone-form-control">
                <el-form-item>
                  <el-cascader
                    class="merchantclone-cascader"
                    size="large"
                    :options="options1"
                    ref="cascaderAddr"
                    v-model="companyAddress"
                    placeholder="请选择省市区"
                    @change="handleChange1"
                  ></el-cascader>
                </el-form-item>
              </div>
            </div>

            <div class="merchantclone-form-row">
              <span class="merchantclone-form-label"></span>
              <div class="merchantclone-form-control">
                <el-form-item prop="companyAddressDetail">
                  <el-input v-model="companyAddressDetail" placeholder="请输入公司详细地址"></el-input>
                </el-form-item>
              </div>
            </div>

            <div class="merchantclone-form-row">
              <span class="merchantclone-form-label">营业期限:</span>
              <div class="merchantclone-form-control">
                <el-form-item>
                  <el-date-picker
                    class="merchantclone-date-range"
                    v-model="companyTerm"
                    type="daterange"
                    range-separator="至"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                  ></el-date-picker>
                </el-form-item>
              </div>
            </div>

            <div class="merchantclone-form-row merchantclone-form-row--upload">
              <span class="merchantclone-form-label">营业执照照片:</span>
              <div class="merchantclone-form-control">
                <el-form-item>
                  <div class="merchantclone-upload-box">
                    <el-upload
                      class="avatar-uploader merchantclone-avatar-uploader"
                      v-model="companyLicenseImg"
                      :action="$http.adornUrl2('/alioss/upload')"
                      :show-file-list="false"
                      :on-success="handleAvatarSuccess1"
                    >
                      <img v-if="companyLicenseImg" :src="companyLicenseImg" class="merchantclone-upload-img" />
                      <i v-else class="el-icon-plus merchantclone-upload-icon"></i>
                    </el-upload>
                  </div>
                </el-form-item>
              </div>
            </div>
          </template>

          <div class="merchantclone-section-head">经营者信息</div>

          <div class="merchantclone-form-row">
            <span class="merchantclone-form-label">经营者姓名:</span>
            <div class="merchantclone-form-control">
              <el-form-item prop="storeHead">
                <el-input v-model="storeHead" placeholder="请输入经营者姓名"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="merchantclone-form-row">
            <span class="merchantclone-form-label">证件类型:</span>
            <div class="merchantclone-form-control">
              <el-form-item>
                <el-select
                  v-model="idCardType"
                  placeholder="请选择证件类型"
                  class="merchantclone-select"
                  @change="selectTrigger(storeType)"
                >
                  <el-option
                    v-for="item in idCardTypes"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  ></el-option>
                </el-select>
              </el-form-item>
            </div>
          </div>

          <div class="merchantclone-form-row">
            <span class="merchantclone-form-label">身份证号码:</span>
            <div class="merchantclone-form-control">
              <el-form-item prop="idCardNumber">
                <el-input v-model="idCardNumber" placeholder="请输入身份证号码"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="merchantclone-form-row">
            <span class="merchantclone-form-label">身份证有效期限:</span>
            <div class="merchantclone-form-control merchantclone-form-control--dates">
              <el-form-item>
                <el-date-picker
                  class="merchantclone-date"
                  v-model="idCardValidTimeStart"
                  value-format="yyyy-MM-dd"
                  type="date"
                  placeholder="身份证有效期限起始时间"
                ></el-date-picker>
                <el-date-picker
                  class="merchantclone-date merchantclone-date--end"
                  v-model="idCardValidTimeEnd"
                  value-format="yyyy-MM-dd"
                  type="date"
                  placeholder="身份证有效期限截止时间"
                ></el-date-picker>
              </el-form-item>
            </div>
          </div>

          <div class="merchantclone-form-row merchantclone-form-row--upload">
            <span class="merchantclone-form-label">证件照片:</span>
            <div class="merchantclone-form-control">
              <el-form-item>
                <div class="merchantclone-upload-group">
                  <div class="merchantclone-upload-item">
                    <div class="merchantclone-upload-box">
                      <el-upload
                        class="avatar-uploader merchantclone-avatar-uploader"
                        v-model="idCardImg1"
                        :action="$http.adornUrl2('/alioss/upload')"
                        :show-file-list="false"
                        :on-success="handleAvatarSuccess2"
                      >
                        <img v-if="idCardImg1" :src="idCardImg1" class="merchantclone-upload-img" />
                        <i v-else class="el-icon-plus merchantclone-upload-icon"></i>
                      </el-upload>
                    </div>
                    <span class="merchantclone-upload-caption">正面</span>
                  </div>
                  <div class="merchantclone-upload-item">
                    <div class="merchantclone-upload-box">
                      <el-upload
                        class="avatar-uploader merchantclone-avatar-uploader"
                        v-model="idCardImg2"
                        :action="$http.adornUrl2('/alioss/upload')"
                        :show-file-list="false"
                        :on-success="handleAvatarSuccess3"
                      >
                        <img v-if="idCardImg2" :src="idCardImg2" class="merchantclone-upload-img" />
                        <i v-else class="el-icon-plus merchantclone-upload-icon"></i>
                      </el-upload>
                    </div>
                    <span class="merchantclone-upload-caption">国徽面</span>
                  </div>
                </div>
              </el-form-item>
            </div>
          </div>

          <div class="merchantclone-form-row merchantclone-form-row--upload">
            <span class="merchantclone-form-label">手持证件照:</span>
            <div class="merchantclone-form-control">
              <el-form-item prop="companyTerm">
                <div class="merchantclone-upload-item">
                  <div class="merchantclone-upload-box">
                    <el-upload
                      class="avatar-uploader merchantclone-avatar-uploader"
                      v-model="idCardImg3"
                      :action="$http.adornUrl2('/alioss/upload')"
                      :show-file-list="false"
                      :on-success="handleAvatarSuccess4"
                    >
                      <img v-if="idCardImg3" :src="idCardImg3" class="merchantclone-upload-img" />
                      <i v-else class="el-icon-plus merchantclone-upload-icon"></i>
                    </el-upload>
                  </div>
                  <span class="merchantclone-upload-caption">请务必上传高清图片</span>
                </div>
              </el-form-item>
            </div>
          </div>

          <div class="merchantclone-actions">
            <el-button class="merchantclone-submit-btn" type="primary" @click="dataFormSubmit()">提交</el-button>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
  import { getUUID } from '@/utils'
  import { provinceAndCityData, regionData, provinceAndCityDataPlus, regionDataPlus, CodeToText, TextToCode } from 'element-china-area-data'
  export default {
    data () {
      return {
        storeName: '',
        serverPhone: '',
        legal: '',
        legalPhone:'',
        storeAddressDetail:'',
        companyName:'',
        companyCode:'',
        companyAddressDetail:'',
        storeHead:'',
        idCardNumber:'',
        options: provinceAndCityData,
        options1: regionData,
        storeAddress:[],
        storeAddressmain:'',
        storeAddressCity:'',
        storeAddressDistrict:'',
        companyAddress:[],
        companyAddressProvince:'',
        companyAddressCity:'',
        companyAddressDistrict:'',
        companyTerm:'',
        companyLicenseImg:'',
        idCardValidTimeStart:'',
        idCardValidTimeEnd:'',
        idCardImg1:'',
        idCardImg2:'',
        idCardImg3:'',
        storeType:'',
        storeTypes: [
             {
               value: 1,
               label: '个人'
             }, {
               value: 2,
               label: '个体工商户'
             }, {
               value: 3,
               label: '企业'
             }, {
               value: 4,
               label: '其他组织'
             },
          ],
          idCardType:'',
          idCardTypes: [
               {
                 value: 1,
                 label: '中国大陆居民身份证'
               }, {
                 value: 2,
                 label: '中国香港居民来往内地通行证'
               }, {
                 value: 3,
                 label: '中国澳门居民来往内地通行证'
               }, {
                 value: 4,
                 label: '中国台湾居民来往内地通行证'
               },{
                 value: 5,
                 label: '其他国家或地区居民护照'
               }
            ]
      }
    },
    created () {
    },
    methods: {
      handleChange (value) {
        console.log(value)
         value = this.$refs['cascaderAddr'].currentLabels
         this.storeAddressCity = value[0]
         this.storeAddressDistrict = value[1]
      },
      handleChange1 (value) {
         value = this.$refs['cascaderAddr'].currentLabels
         this.companyAddressProvince = value[0]
         this.companyAddressCity = value[1]
         this.companyAddressDistrict = value[2]
      },
      // 图片上传
      handleAvatarSuccess1(file,fileList) {
      	this.companyLicenseImg = file.data
      },
      handleAvatarSuccess2(file,fileList) {
      	this.idCardImg1 = file.data
      },
      handleAvatarSuccess3(file,fileList) {
      	this.idCardImg2 = file.data
      },
      handleAvatarSuccess4(file,fileList) {
      	this.idCardImg3 = file.data
      },
      selectTrigger(val){
        this.storeType = val
      },
      // 提交表单
      dataFormSubmit () {
        this.$refs['dataForm'].validate((valid) => {
          if (valid) {
            this.$http({
              url: this.$http.adornUrl2('/self/merchantApply/save'),
              method: 'post',
              data: this.$http.adornData({
                'storeName': this.storeName,
                'serverPhone':this.serverPhone,
                'legal': this.legal,
                'legalPhone': this.legalPhone,
                'storeAddressCity':this.storeAddressCity,
                'storeAddressDistrict': this.storeAddressDistrict,
                'storeAddressDetail': this.storeAddressDetail,
                'companyName': this.companyName,
                'companyCode': this.companyCode,
                'storeHead': this.storeHead,
                'idCardNumber': this.idCardNumber,
                'companyAddressProvince': this.companyAddressProvince,
                'companyAddressCity':this.companyAddressCity,
                'companyAddressDistrict':this.companyAddressDistrict,
                'companyAddressDetail': this.companyAddressDetail,
                'companyTerm': this.companyTerm,
                'companyLicenseImg': this.companyLicenseImg,
                'idCardValidTimeStart': this.idCardValidTimeStart,
                'idCardValidTimeEnd': this.idCardValidTimeEnd,
                'idCardImg1': this.idCardImg1,
                'idCardImg2': this.idCardImg2,
                'idCardImg3': this.idCardImg3,
                'storeType': this.storeType,
                'idCardType': this.idCardType,
              })
            }).then(({data}) => {
                if(data.status == 0){
                    this.$message({
                    message: '提交成功,我们已收到您的入驻申请，将会在1-3个工作日内审核完毕，审核结果将以短信形式发送至您的手机号',
                    type: 'success',
                    duration: 1500,
                    onClose: () => {
                     this.$router.replace({ name: 'login'})
                    }
                  })
                }
            })
          }
        })
      },
      // 获取数据列表
      dataSelect () {
        let id = this.$route.query.id
        this.$http({
          url: this.$http.adornUrl2('/self/merchantApply/find'),
          method: 'get',
          params: this.$http.adornParams({
            'id':id,
          })
        }).then(({data}) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.storeName = returnData.storeName
          this.storeType = returnData.storeType
          this.serverPhone = returnData.serverPhone
          this.legal = returnData.legal
          this.legalPhone = returnData.legalPhone
          // this.storeAddress = returnData.storeAddress
          console.log(this.storeAddress)
          this.storeAddressDetail = returnData.storeAddressDetail
          this.companyName = returnData.companyName
          this.companyCode = returnData.companyCode
          // this.companyAddress = returnData.companyAddress
          this.companyAddressDetail = returnData.companyAddressDetail
          this.companyTerm = returnData.companyTerm
          this.companyLicenseImg = returnData.companyLicenseImg
          this.storeHead = returnData.storeHead
          this.idCardType = returnData.idCardType
          this.idCardNumber = returnData.idCardNumber
          this.idCardValidTimeStart = returnData.idCardValidTimeStart
          this.idCardValidTimeEnd = returnData.idCardValidTimeEnd
          this.idCardImg1 = returnData.idCardImg1
          this.idCardImg2 = returnData.idCardImg2
          this.idCardImg3 = returnData.idCardImg3
          this.storeType = returnData.storeType
        })
      }
    },
    mounted () {
      this.dataSelect()
    }
  }
</script>

<style scoped>
.merchantclone-page {
  min-height: 100vh;
  background-color: #f4f6fa;
  overflow-x: hidden;
}

.merchantclone-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 16px;
}

.merchantclone-hero__badge {
  display: inline-block;
  padding: 2px 10px;
  font-size: 12px;
  color: #FE580D;
  background: #FFF1E8;
  border-radius: 4px;
  margin-bottom: 8px;
}

.merchantclone-hero__title {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 600;
  color: #1a2433;
  line-height: 1.3;
}

.merchantclone-hero__desc {
  margin: 0;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

.merchantclone-form-card {
  margin-bottom: 16px;
}

.merchantclone-section-head {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e8eaed;
  position: relative;
  padding-left: 12px;
}

.merchantclone-section-head::before {
  content: '';
  display: block;
  position: absolute;
  top: 0;
  left: 0;
  width: 3px;
  height: 16px;
  background-color: #FE580D;
  border-radius: 2px;
}

.merchantclone-section-head:not(:first-child) {
  margin-top: 16px;
}

.merchantclone-form-row {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 4px;
}

.merchantclone-form-label {
  flex-shrink: 0;
  width: 120px;
  font-size: 13px;
  color: #606266;
  text-align: right;
  line-height: 32px;
}

.merchantclone-form-control {
  flex: 1;
  min-width: 0;
}

.merchantclone-form-control >>> .el-form-item {
  margin-bottom: 12px;
}

.merchantclone-form-control >>> .el-input,
.merchantclone-form-control >>> .el-cascader,
.merchantclone-form-control >>> .el-select {
  width: 100%;
  max-width: 520px;
}

.merchantclone-select {
  width: 100%;
  max-width: 520px;
}

.merchantclone-cascader {
  width: 100%;
  max-width: 520px;
}

.merchantclone-date-range {
  width: 100%;
  max-width: 520px;
}

.merchantclone-form-control--dates >>> .el-form-item__content {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.merchantclone-date {
  width: 215px;
  max-width: 100%;
}

.merchantclone-form-row--upload .merchantclone-form-control {
  line-height: normal;
}

.merchantclone-form-row--upload .merchantclone-form-label {
  line-height: 148px;
}

.merchantclone-upload-group {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
}

.merchantclone-upload-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.merchantclone-upload-box {
  width: 148px;
  height: 148px;
  background-color: #fbfdff;
  border: 1px dashed #c0ccda;
  border-radius: 6px;
  text-align: center;
  line-height: 148px;
  overflow: hidden;
}

.merchantclone-upload-img {
  width: 148px;
  height: 148px;
  object-fit: cover;
  vertical-align: middle;
}

.merchantclone-upload-icon {
  font-size: 28px;
  color: #8c939d;
}

.merchantclone-upload-caption {
  font-size: 12px;
  color: #909399;
  text-align: center;
  width: 148px;
}

.merchantclone-avatar-uploader >>> .el-upload {
  width: 148px;
  height: 148px;
  line-height: 148px;
  border: none;
  background: transparent;
}

.merchantclone-form-control >>> .el-form-item__error {
  position: relative;
  left: 0 !important;
  padding-top: 2px;
}

.merchantclone-actions {
  display: flex;
  justify-content: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #e8eaed;
}

.merchantclone-submit-btn {
  width: 250px;
  height: 40px;
  background-color: #FE580D !important;
  border-color: #FE580D !important;
  color: #fff !important;
}

.merchantclone-submit-btn:hover,
.merchantclone-submit-btn:focus {
  background-color: #D94A0A !important;
  border-color: #D94A0A !important;
  color: #fff !important;
}
</style>
