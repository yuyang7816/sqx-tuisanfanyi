<template>
  <div class="merchant-page">
    <div class="merchant-container">
      <!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
      <div class="nf-page-hero merchant-hero">
        <span class="merchant-hero__badge">商家入驻</span>
        <h2 class="merchant-hero__title">店铺入驻申请</h2>
        <p class="merchant-hero__desc">填写店铺、主体与经营者信息，提交后 1-3 个工作日内完成审核，结果将以短信通知</p>
      </div>

      <!-- 表单白卡 -->
      <div class="nf-table-card merchant-form-card">
        <el-form
          :model="dataForm"
          :rules="dataRule"
          ref="dataForm"
          @keyup.enter.native="dataFormSubmit()"
          status-icon
          class="merchant-form"
        >
          <div class="merchant-section-head">店铺信息</div>

          <div class="merchant-form-row">
            <span class="merchant-form-label">店铺名称:</span>
            <div class="merchant-form-control">
              <el-form-item prop="storeName">
                <el-input v-model="dataForm.storeName" placeholder="请输入店铺名称"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="merchant-form-row">
            <span class="merchant-form-label">店铺类型:</span>
            <div class="merchant-form-control">
              <el-form-item>
                <el-select
                  v-model="storeType"
                  placeholder="请选择店铺类型"
                  class="merchant-select"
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

          <div class="merchant-form-row">
            <span class="merchant-form-label">客服电话:</span>
            <div class="merchant-form-control">
              <el-form-item prop="serverPhone">
                <el-input v-model="dataForm.serverPhone" type="serverPhone" placeholder="请输入客服电话"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="merchant-form-row">
            <span class="merchant-form-label">店铺负责人:</span>
            <div class="merchant-form-control">
              <el-form-item prop="legal">
                <el-input v-model="dataForm.legal" type="legal" placeholder="请输入店铺负责人姓名"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="merchant-form-row">
            <span class="merchant-form-label">负责人电话:</span>
            <div class="merchant-form-control">
              <el-form-item prop="legalPhone">
                <el-input v-model="dataForm.legalPhone" type="legalPhone" placeholder="请输入店铺负责人电话"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="merchant-form-row">
            <span class="merchant-form-label">店铺地址:</span>
            <div class="merchant-form-control">
              <el-form-item>
                <el-cascader
                  class="merchant-cascader"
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

          <div class="merchant-form-row">
            <span class="merchant-form-label"></span>
            <div class="merchant-form-control">
              <el-form-item prop="storeAddressDetail">
                <el-input v-model="dataForm.storeAddressDetail" placeholder="请输入店铺详细地址"></el-input>
              </el-form-item>
            </div>
          </div>

          <template v-if="storeType > 1">
            <div class="merchant-section-head">主体信息</div>

            <div class="merchant-form-row" v-if="storeType == 2">
              <span class="merchant-form-label">商户名称:</span>
              <div class="merchant-form-control">
                <el-form-item prop="companyName">
                  <el-input v-model="dataForm.companyName" placeholder="请输入商户名称"></el-input>
                </el-form-item>
              </div>
            </div>

            <div class="merchant-form-row" v-if="storeType == 3">
              <span class="merchant-form-label">公司名称:</span>
              <div class="merchant-form-control">
                <el-form-item prop="companyName">
                  <el-input v-model="dataForm.companyName" placeholder="请输入公司名称"></el-input>
                </el-form-item>
              </div>
            </div>

            <div class="merchant-form-row" v-if="storeType == 4">
              <span class="merchant-form-label">组织名称:</span>
              <div class="merchant-form-control">
                <el-form-item prop="companyName">
                  <el-input v-model="dataForm.companyName" placeholder="请输入组织名称"></el-input>
                </el-form-item>
              </div>
            </div>

            <div class="merchant-form-row">
              <span class="merchant-form-label">营业执照编号:</span>
              <div class="merchant-form-control">
                <el-form-item prop="companyCode">
                  <el-input v-model="dataForm.companyCode" placeholder="请输入营业执照编号"></el-input>
                </el-form-item>
              </div>
            </div>

            <div class="merchant-form-row">
              <span class="merchant-form-label">公司注册地址省:</span>
              <div class="merchant-form-control">
                <el-form-item>
                  <el-cascader
                    class="merchant-cascader"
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

            <div class="merchant-form-row">
              <span class="merchant-form-label"></span>
              <div class="merchant-form-control">
                <el-form-item prop="companyAddressDetail">
                  <el-input v-model="dataForm.companyAddressDetail" placeholder="请输入公司详细地址"></el-input>
                </el-form-item>
              </div>
            </div>

            <div class="merchant-form-row">
              <span class="merchant-form-label">营业期限:</span>
              <div class="merchant-form-control">
                <el-form-item>
                  <el-date-picker
                    class="merchant-date-range"
                    v-model="companyTerm"
                    type="daterange"
                    range-separator="至"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                  ></el-date-picker>
                </el-form-item>
              </div>
            </div>

            <div class="merchant-form-row merchant-form-row--upload">
              <span class="merchant-form-label">营业执照照片:</span>
              <div class="merchant-form-control">
                <el-form-item>
                  <div class="merchant-upload-box">
                    <el-upload
                      class="avatar-uploader merchant-avatar-uploader"
                      v-model="companyLicenseImg"
                      :action="$http.adornUrl2('/alioss/upload')"
                      :show-file-list="false"
                      :on-success="handleAvatarSuccess1"
                    >
                      <img v-if="companyLicenseImg" :src="companyLicenseImg" class="merchant-upload-img" />
                      <i v-else class="el-icon-plus merchant-upload-icon"></i>
                    </el-upload>
                  </div>
                </el-form-item>
              </div>
            </div>
          </template>

          <div class="merchant-section-head">经营者信息</div>

          <div class="merchant-form-row">
            <span class="merchant-form-label">经营者姓名:</span>
            <div class="merchant-form-control">
              <el-form-item prop="storeHead">
                <el-input v-model="dataForm.storeHead" placeholder="请输入经营者姓名"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="merchant-form-row">
            <span class="merchant-form-label">证件类型:</span>
            <div class="merchant-form-control">
              <el-form-item>
                <el-select
                  v-model="idCardType"
                  placeholder="请选择证件类型"
                  class="merchant-select"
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

          <div class="merchant-form-row">
            <span class="merchant-form-label">身份证号码:</span>
            <div class="merchant-form-control">
              <el-form-item prop="idCardNumber">
                <el-input v-model="dataForm.idCardNumber" placeholder="请输入身份证号码"></el-input>
              </el-form-item>
            </div>
          </div>

          <div class="merchant-form-row">
            <span class="merchant-form-label">身份证有效期限:</span>
            <div class="merchant-form-control merchant-form-control--dates">
              <el-form-item>
                <el-date-picker
                  class="merchant-date"
                  v-model="idCardValidTimeStart"
                  value-format="yyyy-MM-dd"
                  type="date"
                  placeholder="身份证有效期限起始时间"
                ></el-date-picker>
                <el-date-picker
                  class="merchant-date merchant-date--end"
                  v-model="idCardValidTimeEnd"
                  value-format="yyyy-MM-dd"
                  type="date"
                  placeholder="身份证有效期限截止时间"
                ></el-date-picker>
              </el-form-item>
            </div>
          </div>

          <div class="merchant-form-row merchant-form-row--upload">
            <span class="merchant-form-label">证件照片:</span>
            <div class="merchant-form-control">
              <el-form-item>
                <div class="merchant-upload-group">
                  <div class="merchant-upload-item">
                    <div class="merchant-upload-box">
                      <el-upload
                        class="avatar-uploader merchant-avatar-uploader"
                        v-model="idCardImg1"
                        :action="$http.adornUrl2('/alioss/upload')"
                        :show-file-list="false"
                        :on-success="handleAvatarSuccess2"
                      >
                        <img v-if="idCardImg1" :src="idCardImg1" class="merchant-upload-img" />
                        <i v-else class="el-icon-plus merchant-upload-icon"></i>
                      </el-upload>
                    </div>
                    <span class="merchant-upload-caption">正面</span>
                  </div>
                  <div class="merchant-upload-item">
                    <div class="merchant-upload-box">
                      <el-upload
                        class="avatar-uploader merchant-avatar-uploader"
                        v-model="idCardImg2"
                        :action="$http.adornUrl2('/alioss/upload')"
                        :show-file-list="false"
                        :on-success="handleAvatarSuccess3"
                      >
                        <img v-if="idCardImg2" :src="idCardImg2" class="merchant-upload-img" />
                        <i v-else class="el-icon-plus merchant-upload-icon"></i>
                      </el-upload>
                    </div>
                    <span class="merchant-upload-caption">国徽面</span>
                  </div>
                </div>
              </el-form-item>
            </div>
          </div>

          <div class="merchant-form-row merchant-form-row--upload">
            <span class="merchant-form-label">手持证件照:</span>
            <div class="merchant-form-control">
              <el-form-item prop="companyTerm">
                <div class="merchant-upload-item">
                  <div class="merchant-upload-box">
                    <el-upload
                      class="avatar-uploader merchant-avatar-uploader"
                      v-model="idCardImg3"
                      :action="$http.adornUrl2('/alioss/upload')"
                      :show-file-list="false"
                      :on-success="handleAvatarSuccess4"
                    >
                      <img v-if="idCardImg3" :src="idCardImg3" class="merchant-upload-img" />
                      <i v-else class="el-icon-plus merchant-upload-icon"></i>
                    </el-upload>
                  </div>
                  <span class="merchant-upload-caption">请务必上传高清图片</span>
                </div>
              </el-form-item>
            </div>
          </div>

          <div class="merchant-actions">
            <el-button class="merchant-submit-btn" type="primary" @click="dataFormSubmit()">提交</el-button>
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
        dataForm: {
          storeName: '',
          serverPhone: '',
          legal: '',
          legalPhone:'',
          storeAddressDetail:'',
          companyName:'',
          companyCode:'',
          companyAddressDetail:'',
          storeHead:'',
          idCardNumber:''
        },
        dataRule: {
          storeName: [
            { required: true, message: '请输入店铺名称', trigger: 'blur' }
          ],
          serverPhone: [
            { required: true, message: '请输入客服电话', trigger: 'blur' }
          ],
          legal: [
            { required: true, message: '请输入店铺负责人姓名', trigger: 'blur' }
          ],
          legalPhone: [
            { required: true, message: '请输入店铺负责人电话', trigger: 'blur' }
          ],
          storeAddressDetail: [
            { required: true, message: '请输入店铺详细地址', trigger: 'blur' }
          ],
          companyAddressDetail: [
            { required: true, message: '请输入公司详细地址', trigger: 'blur' }
          ],
          companyName: [
            { required: true, message: '请输入商户名称', trigger: 'blur' }
          ],
          companyCode: [
            { required: true, message: '请输入营业执照编号', trigger: 'blur' }
          ],
          storeHead: [
             { required: true, message: '请输入经营者姓名', trigger: 'blur' }
          ],
          idCardNumber: [
             { required: true, message: '请输入身份证号码', trigger: 'blur' }
          ]
        },
        options: provinceAndCityData,
        options1: regionData,
        storeAddress:[],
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
                'storeName': this.dataForm.storeName,
                'serverPhone':this.dataForm.serverPhone,
                'legal': this.dataForm.legal,
                'legalPhone': this.dataForm.legalPhone,
                'storeAddressCity':this.storeAddressCity,
                'storeAddressDistrict': this.storeAddressDistrict,
                'storeAddressDetail': this.dataForm.storeAddressDetail,
                'companyName': this.dataForm.companyName,
                'companyCode': this.dataForm.companyCode,
                'storeHead': this.dataForm.storeHead,
                'idCardNumber': this.dataForm.idCardNumber,
                'companyAddressProvince': this.companyAddressProvince,
                'companyAddressCity':this.companyAddressCity,
                'companyAddressDistrict':this.companyAddressDistrict,
                'companyAddressDetail': this.dataForm.companyAddressDetail,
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
                      this.dataForm.storeName = ''
                      this.dataForm.serverPhone= ''
                      this.dataForm.legal = ''
                      this.dataForm.legalPhone = ''
                      this.storeAddressCity = ''
                      this.storeAddressDistrict = ''
                      this.dataForm.storeAddressDetail = ''
                      this.dataForm.companyName = ''
                      this.dataForm.companyCode = ''
                      this.dataForm.storeHead = ''
                      this.dataForm.idCardNumber = ''
                      this.companyAddressProvince = ''
                      this.companyAddressCity = ''
                      this.companyAddressDistrict = ''
                      this.dataForm.companyAddressDetail = ''
                      this.companyTerm = ''
                      this.companyLicenseImg = ''
                      this.idCardValidTimeStart = ''
                      this.idCardValidTimeEnd = ''
                      this.idCardImg1 = ''
                      this.idCardImg2 = ''
                      this.idCardImg3 = ''
                      this.storeType = ''
                      this.idCardType = ''
                      this.$router.replace({ name: 'login'})
                    }
                  })
                }
            })
          }
        })
      }
    }
  }
</script>

<style scoped>
.merchant-page {
  min-height: 100vh;
  background-color: #f4f6fa;
  overflow-x: hidden;
}

.merchant-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 16px;
}

/* hero */
.merchant-hero__badge {
  display: inline-block;
  padding: 2px 10px;
  font-size: 12px;
  color: #FE580D;
  background: #FFF1E8;
  border-radius: 4px;
  margin-bottom: 8px;
}

.merchant-hero__title {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 600;
  color: #1a2433;
  line-height: 1.3;
}

.merchant-hero__desc {
  margin: 0;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

/* 表单白卡 */
.merchant-form-card {
  margin-bottom: 16px;
}

.merchant-section-head {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e8eaed;
  position: relative;
  padding-left: 12px;
}

.merchant-section-head::before {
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

.merchant-section-head:not(:first-child) {
  margin-top: 16px;
}

.merchant-form-row {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 4px;
}

.merchant-form-label {
  flex-shrink: 0;
  width: 120px;
  font-size: 13px;
  color: #606266;
  text-align: right;
  line-height: 32px;
}

.merchant-form-control {
  flex: 1;
  min-width: 0;
}

.merchant-form-control >>> .el-form-item {
  margin-bottom: 12px;
}

.merchant-form-control >>> .el-input,
.merchant-form-control >>> .el-cascader,
.merchant-form-control >>> .el-select {
  width: 100%;
  max-width: 520px;
}

.merchant-select {
  width: 100%;
  max-width: 520px;
}

.merchant-cascader {
  width: 100%;
  max-width: 520px;
}

.merchant-date-range {
  width: 100%;
  max-width: 520px;
}

.merchant-form-control--dates >>> .el-form-item__content {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.merchant-date {
  width: 215px;
  max-width: 100%;
}

.merchant-form-row--upload .merchant-form-control {
  line-height: normal;
}

.merchant-form-row--upload .merchant-form-label {
  line-height: 148px;
}

/* 上传区 */
.merchant-upload-group {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
}

.merchant-upload-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.merchant-upload-box {
  width: 148px;
  height: 148px;
  background-color: #fbfdff;
  border: 1px dashed #c0ccda;
  border-radius: 6px;
  text-align: center;
  line-height: 148px;
  overflow: hidden;
}

.merchant-upload-img {
  width: 148px;
  height: 148px;
  object-fit: cover;
  vertical-align: middle;
}

.merchant-upload-icon {
  font-size: 28px;
  color: #8c939d;
}

.merchant-upload-caption {
  font-size: 12px;
  color: #909399;
  text-align: center;
  width: 148px;
}

.merchant-avatar-uploader >>> .el-upload {
  width: 148px;
  height: 148px;
  line-height: 148px;
  border: none;
  background: transparent;
}

.merchant-form-control >>> .el-form-item__error {
  position: relative;
  left: 0 !important;
  padding-top: 2px;
}

/* 提交区：独立页实心 Brand */
.merchant-actions {
  display: flex;
  justify-content: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #e8eaed;
}

.merchant-submit-btn {
  width: 250px;
  height: 40px;
  background-color: #FE580D !important;
  border-color: #FE580D !important;
  color: #fff !important;
}

.merchant-submit-btn:hover,
.merchant-submit-btn:focus {
  background-color: #D94A0A !important;
  border-color: #D94A0A !important;
  color: #fff !important;
}
</style>
