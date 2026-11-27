<template>
	<view style="padding-bottom: 80rpx;">
		<view class="bg margin-tb-sm padding">
			<view class="flex align-center justify-between">
				<view>申请类型</view>
				<view class="flex align-center">
					<view class="margin-right-sm">我要退货退款</view>
					<u-icon name="arrow-right" color="#333333" size="24"></u-icon>
				</view>
			</view>
			<view class="margin-tb" style="width: 100%;height: 1rpx;background: #f5f5f5;"></view>
			<view class="flex align-center justify-between">
				<view>申请原因</view>
				<view class="flex align-center">
					<view class="margin-right-sm text-right">
						<picker @change="bindPickerChange1" :value="index1" :range="refundReason">
							<view class="uni-input">{{refundReason[index1]?refundReason[index1]:'点击选择申请原因'}}</view>
						</picker>
					</view>
					<u-icon name="arrow-right" color="#333333" size="24"></u-icon>
				</view>
			</view>
		</view>

		<view class="bg margin-tb-sm padding">
			<view>退款金额</view>
			<view class="margin-top-sm" style="font-size: 38rpx;font-weight: bold;color: #333333;">￥{{refundMoney}}
			</view>
		</view>
		<view class="bg margin-tb-sm padding">
			<view>申请说明</view>
			<view class="margin-top-sm" style="height: 230rpx;">
				<!-- <input type="text" placeholder="必填，请您详细填写申请说明" v-model="refund"> -->
				<textarea placeholder="必填，请您详细填写申请说明" v-model="refund"
					style="color: #333333;font-size: 26rpx;width: 100%;" />
			</view>
			<view class="flex" style="overflow: hidden;flex-direction: initial;flex-wrap: wrap;">
				<view v-if="Imgo.length">
					<view class="margin-top flex margin-right-sm flex-wrap">
						<view class="flex" style="width: 200rpx;height: 200rpx;margin-right: 5rpx;position: relative;"
							v-for="(image,index) in Imgo" :key="index">
							<image :src="image" style="width: 100%;height: 100%;"></image>
							<view style="z-index: 9;position: absolute;top: -15rpx;right: -15rpx;"
								@click="removeImg(index)">
								<u-icon name="close-circle-fill" color="#2979ff" size="50rpx"></u-icon>
							</view>

						</view>
					</view>
				</view>
				<view class="margin-top" @click="addImages(2)" v-if="Imgo.length<=5">
					<view style="width: 200rpx;height: 200rpx;background: #f4f5f6;"
						class="flex justify-center align-center">
						<view>
							<view class="text-center flex align-center justify-center">
								<u-icon name="camera" color="#333333" size="32"></u-icon>
							</view>
							<view class="text-center" style="color: #999999;">添加图片</view>
						</view>
					</view>
				</view>

			</view>

			<view class="margin-tb" style="width: 100%;height: 1rpx;background: #f5f5f5;"></view>
			<view class="flex align-center justify-between">
				<view>联系电话</view>
				<view style="color: #999999;text-align: right;">
					<input type="text" placeholder="请填写联系电话" v-model="refundPhone">

					<!-- 18292841990 -->
				</view>
			</view>
		</view>

		<view class="btn" @click="submit()">发布</view>


	</view>
</template>

<script>
	import configdata from '@/common/config.js';
	export default {
		data() {
			return {
				ExNum: '',
				status: 0,
				refundPhone: '',
				refund: '',
				Imgo: [],
				list: [],
				index: -1,
				refundGoodsStatus: 1,
				index1: -1,
				refundReason: [],
				refundMoney: 0,
				refundImg: ''
			}
		},
		onLoad(d) {
			if (d.id) {
				this.id = d.id
				this.getListById(d.id)
			}
			// 收货状态 364
			// this.$Request.getT('/common/type/364').then(res => {
			// 	if (res.status == 0) {
			// 		this.refundGoodsStatus = res.data.value.split(',')
			// 	}
			// });
			//申请原因 365
			this.$Request.getT('/common/type/365').then(res => {
				if (res.status == 0) {
					this.refundReason = res.data.value.split(',')
				}
			});
		},
		onShow() {

		},
		methods: {
			getListById(id) {
				this.$Request.getT('/orders/find?id=' + id).then(res => {
					if (res.status === 0) {
						this.list = res.data;
						this.status = res.data.status;
						//status 2，待发货   3，待收货
						this.refundMoney = this.list.payMoney
					}
				});
			},

			bindPickerChange: function(e) {
				console.log('picker发送选择改变，携带值为', e.detail.value)
				this.index = e.detail.value
			},
			bindPickerChange1: function(e) {
				console.log('picker发送选择改变，携带值为', e.detail.value)
				this.index1 = e.detail.value
			},
			submit() {
				uni.showLoading({
					title: '提交中',
				})
				this.refundImg = this.Imgo
				this.refundImg = this.refundImg.toString()
				// if (!this.refundGoodsStatus[this.index]) {
				// 	uni.showToast({
				// 		title: '请选择收货状态',
				// 		icon: 'none'
				// 	})
				// 	return
				// }
				if (!this.refundReason[this.index1]) {
					uni.showToast({
						title: '请选择申请原因',
						icon: 'none'
					})
					return
				}
				if (!this.refund) {
					uni.showToast({
						title: '请填写申请原因',
						icon: 'none'
					})
					return
				}
				if (!this.refundPhone) {
					uni.showToast({
						title: '请填写联系方式',
						icon: 'none'
					})
					return
				}
				// let refundGoodsStatus
				// if (this.refundGoodsStatus[this.index] == '收到货') {
				// 	refundGoodsStatus = 1
				// } else if (this.refundGoodsStatus[this.index] == '未收到货') {
				// 	refundGoodsStatus = 2
				// }
				let data = {
					ordersId: this.id, //  订单号
					refund: this.refund, //  退款原因
					refundType: 1, // 退款方式 1退货退款 2仅退款
					refundMoney: this.refundMoney, //退款金额
					refundImg: this.refundImg, //    退款图片
					refundPhone: this.refundPhone, //   退款联系方式
					// refundOrderNum:,//  退货退款单号
					refundGoodsStatus: this.refundGoodsStatus, //   仅退款货物状态 1收到货 2未收到货
					refundReason: this.refundReason[this.index1], //   仅退款申请原因
				}

				this.$Request.getT('/orders/refund', data).then(res => {
					if (res.status === 0) {
						uni.hideLoading();
						uni.showToast({
							title: '提交成功',
							icon: 'none'
						})
						setTimeout(() => {
							uni.redirectTo({
								url: '/zysc/my/myList'
							});
						}, 1000);

					}

				});
			},
			// 图片上传
			addImages(e) {
				let that = this
				uni.chooseImage({
					count: 6,
					sourceType: ['album', 'camera'],
					success: res => {
						for (let i = 0; i < res.tempFilePaths.length; i++) {
							that.$queue.showLoading("上传中...");
							uni.uploadFile({ // 上传接口
								url: that.config("APIHOST1") + '/alioss/upload', //真实的接口地址
								// url: 'https://jiazheng.xianmxkj.com/sqx_fast/alioss/upload',
								filePath: res.tempFilePaths[i],
								name: 'file',
								success: (uploadFileRes) => {
									if (e == 2) {
										console.log(JSON.parse(uploadFileRes.data).data)
										that.Imgo.push(JSON.parse(uploadFileRes.data).data)
									}
									uni.hideLoading();
								}
							});
						}
					}
				})
			},

			config: function(name) {
				var info = null;
				if (name) {
					var name2 = name.split("."); //字符分割
					if (name2.length > 1) {
						info = configdata[name2[0]][name2[1]] || null;
					} else {
						info = configdata[name] || null;
					}
					if (info == null) {
						let web_config = cache.get("web_config");
						if (web_config) {
							if (name2.length > 1) {
								info = web_config[name2[0]][name2[1]] || null;
							} else {
								info = web_config[name] || null;
							}
						}
					}
				}
				return info;
			},
		}
	}
</script>

<style>
	page {
		background: #F5F5F5;
	}

	.bg {
		background: #ffffff;
	}

	.btn {
		/* background: linear-gradient(to right, #5238F5, #9285FF); */
		background: #FE580D;
		color: #fff;
		padding: 25rpx 0;
		margin: 30rpx;
		border-radius: 55rpx;
		text-align: center;
	}
</style>
