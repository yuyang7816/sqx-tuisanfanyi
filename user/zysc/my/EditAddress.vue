<template>
	<view>
		<view style="background-color: #FFFFFF;height: max-content;padding: 20rpx 20rpx 20rpx 35rpx;">
			<view class="flex align-center">
				<view class="text-lg text-bold " style="margin-right: 90rpx;">收货人</view>
				<input type="text" placeholder="收货人" style="height: 80rpx;color: #000000;font-size: 30rpx;"
					v-model="consignee" />
			</view>
			<view class="margin-tb-sm" style="width: 100%;height: 1rpx;background: #f5f5f5;"></view>
			<view class="flex align-center">
				<view class="text-lg text-bold margin-right-xl">手机号码</view>
				<input type="number" placeholder="手机号码" maxlength="11"
					style="height: 80rpx;color: #000000;font-size: 30rpx;" v-model="mobile" />
			</view>
			<view class="margin-tb-sm" style="width: 100%;height: 1rpx;background: #f5f5f5;"></view>
			<view class="flex align-center">
				<view class="text-lg text-bold margin-right-xl">选择地区</view>
				<view class="address-picker-field" @tap="dingwei">
					<text v-if="provinces" class="address-picker-field__value">{{provinces}}</text>
					<text v-else class="address-picker-field__placeholder">请选择地址信息</text>
				</view>
			</view>
			<view class="margin-tb-sm" style="width: 100%;height: 1rpx;background: #f5f5f5;"></view>
			<!-- <pickerAddress style="padding-bottom: 20rpx;color: #000000;font-size: 30rpx;height: 30rpx;" @change="change">{{provinces}}</pickerAddress> -->
			<view class="flex align-center">
				<view class="text-lg text-bold margin-right-xl">详细地址</view>
				<input type="text" v-model="detail" placeholder="详情地址:如道路，门牌号，小区，楼栋号，单元室等"
					style="height: 80rpx;color: #000000;font-size: 30rpx;width: 70%;" />
			</view>
		</view>
		<view style="height: 100rpx;background:#FFFFFF;display: flex;margin-top: 30rpx;">
			<view style="font-size: 32rpx;color: #333333;text-align: left;padding: 30rpx;width: 70%;font-weight: bold;">
				设为默认地址</view>
			<switch type="switch" :checked='isDefault === 1 ? true : false' @change="switch1Change"
				style="padding: 20rpx;transform:scale(0.9)" />
		</view>

		<button
			style="width: 85%;height: 90rpx;background:#FE580D;font-size: 32rpx;color: #FFFFFF;margin-top: 40rpx;border-radius: 50rpx;line-height: 100rpx;"
			@tap='setEditAddress'>确定</button>
	</view>
</template>

<script>
	import pickerAddress from '@/components/wangding-pickerAddress/wangding-pickerAddress.vue'
	export default {
		components: {
			pickerAddress
		},
		data() {
			return {
				userLongitude: '',
				userLatitude: '',
				provinces: '',
				consignee: '',
				mobile: '',
				detail: '',
				createAt: '',
				isDefault: 0,
				id: 0,
				province: '', //省
				city: '', //市,
				country: '', //区
				type: '', //add 如果是从推三返一直接跳转过来则要进行疫情地区验证
			}
		},
		onLoad(d) {
			this.type = d.type
			let id = d.id;
			if (id) {
				uni.setNavigationBarTitle({
					title: '编辑地址'
				});
				this.getAddressList(id);
			} else {
				uni.setNavigationBarTitle({
					title: '添加地址'
				});
			}
		},
		methods: {
			dingwei() {
				const that = this;
				uni.chooseLocation({
					success: function(res) {
						console.log(res)
						console.log('位置名称：' + res.name);
						console.log('详细地址：' + res.address);
						console.log('纬度：' + res.latitude);
						console.log('经度：' + res.longitude);
						if (res.name && res.address) {
							// that.initLocation(res.latitude, res.longitude);
							that.userLatitude = res.latitude;
							that.userLongitude = res.longitude;
							var reg = /.+?(省|市|自治区|自治州|县|区)/g;
							let listArr = res.address.match(reg)
							that.province = listArr[0] //省
							that.city = listArr[1] //市,
							that.country = listArr[2] //区

							that.provinces = listArr[0] + '' + listArr[1] + '' + listArr[2];
							that.detail = res.name;

							// that.weizhi.names = res.name;
							// that.weizhi.dizhi = res.address
						} else {
							that.$queue.showToast('请选择正确地址信息！');
						}
					}
				});
			},
			change(data) {
				this.provinces = data.data.join('')
			},
			getAddressList(id) {
				uni.showLoading({
					title: '加载中...'
				});
				this.$Request.getT('/address/find?id=' + id).then(res => {
					if (res.status === 0) {
						this.userLatitude = res.data.latitude ? res.data.latitude : '';
						this.userLongitude = res.data.longitude ? res.data.longitude : '';
						this.consignee = res.data.consignee;
						this.mobile = res.data.mobile;
						this.detail = res.data.detail;
						this.isDefault = res.data.isDefault;
						this.id = res.data.id;
						this.createAt = res.data.createAt;
						this.province = res.data.provinces;
						this.city = res.data.city;
						this.country = res.data.district;
						this.provinces = res.data.provinces + '' + res.data.city + '' + res.data.district;
					}
					uni.hideLoading();
				});
			},
			setEditAddress() {
				let userId = this.$queue.getData('userId');
				let data = {
					consignee: this.consignee,
					detail: this.detail,
					id: this.id,
					isDefault: this.isDefault,
					mobile: this.mobile,
					createAt: this.createAt,
					userId: userId,
					latitude: this.userLatitude,
					longitude: this.userLongitude,
					// provinces: this.provinces,
					provinces: this.province,
					city: this.city,
					district: this.country
				}
				if (this.consignee != undefined && this.consignee != '') {} else {
					uni.showToast({
						icon: 'none',
						title: '收货人不能为空'
					});
					return;
				}
				if (this.mobile.length < 11) {
					uni.showToast({
						icon: 'none',
						title: '请输入正确的电话信息'
					});
					return;
				}
				if (this.provinces != undefined && this.provinces != '') {} else {
					uni.showToast({
						icon: 'none',
						title: '请选择地址信息'
					});
					return;
				}
				if (this.detail != undefined && this.detail != '') {} else {
					uni.showToast({
						icon: 'none',
						title: '地址信息不能为空'
					});
					return;
				}
				// let datas = {
				// 	userId:this.$queue.getData('userId'),
				// 	provinces:this.province,
				// 	city:this.city,
				// 	district:this.country,
				// 	detail:this.detail
				// }
				// if(this.type=='add'){
				// 	if(uni.getStorageSync('yq')==1){
				// 		this.$Request.getT('/address/selectAddressEpidemic',datas).then(res => {
				// 			if (res.status === 0) {
				// 				if(res.data.judgeEpidemicAreas[0].epidemic==0){
				// 					this.setAddress(data)

				// 				}else{
				// 					uni.showToast({
				// 						title:'该地区受当前疫情政策原因暂无法发货，请选择其他地址',
				// 						icon:'none'
				// 					})
				// 				}
				// 			} else {
				// 				this.$queue.showToast(res.msg);
				// 			}
				// 		});
				// 	}else{
				// 		this.setAddress(data)
				// 	}
				// }else{
				// 	this.setAddress(data)
				// }
				this.setAddress(data)
			},
			setAddress(data) {
				this.$Request.postJson('/address/save', data).then(res => {
					if (res.status === 0) {
						this.$queue.showToast("修改成功!");
						uni.navigateBack();
					} else {
						this.$queue.showToast(res.msg);
					}
				});
			},
			//校验手机格式
			checkMobile(mobile) {
				return RegExp(/^1[34578]\d{9}$/).test(mobile);
			},
			switch1Change(e) {
				this.isDefault = e.detail.value == true ? 1 : 0;
			}
		}
	}
</script>

<style scoped>
	page {
		background: #F2F2F2;
	}

	.address-picker-field {
		width: 70%;
		height: 80rpx;
		display: flex;
		align-items: center;
		font-size: 30rpx;
		color: #000000;
	}

	.address-picker-field__value {
		color: #000000;
	}

	.address-picker-field__placeholder {
		color: #999999;
	}
</style>