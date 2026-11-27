<template>
	<view class="cash">
		<view class="margin-lr margin-tb-sm "
			style="background-color: #FFFFFF;border-radius: 24rpx;padding: 40rpx 30rpx;">
			<view class="text-lg text-bold">当前余额</view>
			<view class="flex align-end justify-between">
				<view class="text-30 margin-top"><text style="font-size: 68rpx;">{{mayMoney}}</text>元</view>
			</view>
		</view>

		<view class="margin-lr margin-tb-sm "
			style="background-color: #FFFFFF;border-radius: 24rpx;padding: 40rpx 30rpx;">

			<view class="flex align-end justify-between">
				<view class="text-lg text-bold">提现金额</view>
				<view class="header-actions">
					<view class="header-link" @click="goDetails">提现明细</view>
					<view class="header-link flex align-center" @click="goZhifuBao">
						<view class="margin-left-xs">绑定账号</view>
					</view>
				</view>
			</view>
			<view class="flex align-end" style="flex-direction: row;padding: 20rpx;border-bottom: 1rpx solid #E6E6E6;">
				<view style="font-size: 38rpx;color: #333333;">¥</view>
				<input type="number" v-model="money" placeholder="请输入金额"
					style="font-size: 38rpx;color: #333333;text-align: left;margin-left: 10rpx;width: 100%;" />
			</view>
			<view class="margin-top-sm" @tap="SaveQbTX()">
				可提现金额{{mayMoney}}元<text style="color: #FF1D48;" v-if="mayMoney > 0">，全部提现</text>
			</view>
			<view class="margin-top-sm" style="color: #FF1D48;">
				注*提现金额必须大于或等于{{cashMoney}}元才可提现
			</view>
			<view class="margin-top-sm" style="color: #FF1D48;" v-if="contentms">
				注*{{contentms}}
			</view>
		</view>
		<view @click="getOut" class="text-center text-lg text-bold"
			style="margin: 32rpx;background: #FE580D;color: white;border-radius:16rpx;height:98rpx;line-height: 98rpx">
			立即提现
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				cashMoney: 0,
				money: '',
				zhifubao: '',
				mayMoney: '0',
				zhifubaoName: '',
				contentms: '',
			};
		},
		onLoad() {
			this.$Request.getT('/common/type/398').then(res => { //提现说明配置
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.contentms = res.data.value
					}
				}
			})
		},
		onShow: function(e) {
			this.getMoney();
			this.cashMoney = this.$queue.getData("cashMoney");
		},
		methods: {
			SaveQbTX() {
				this.money = this.mayMoney;
			},
			goDetails() {
				uni.navigateTo({
					url: '/member/cashList'
				});
			},
			goZhifuBao() {
				uni.navigateTo({
					url: '/pagesA/member/zhifubao'
				});
			},
			getMoney() {
				let that = this;
				let token = this.$queue.getData('token');
				let userId = this.$queue.getData('userId');
				if (token) {
					//this.$queue.showLoading("加载中...");
					//可以提现金额查询预估收入查询
					this.$Request.getT("/cash/money/" + userId).then(res => {
						if (res.status === 0 && res.data) {
							that.mayMoney = parseFloat(res.data).toFixed(2);
						} else if (res.status === -102) {
							this.$queue.showToast(res.msg);
							this.$queue.logout();
							uni.navigateTo({
								url: '/member/register'
							});
						} else {
							that.mayMoney = '0.00';
							//this.$queue.showToast(res.msg);
						}
					});
					this.$Request.getT("/cash/userinfo/" + userId).then(res => {
						if (res.status === 0 && res.data) {
							that.zhifubao = res.data.zhifubao;
							that.zhifubaoName = res.data.zhifubaoName;
						}
						uni.hideLoading();
					});
				}
			},
			getOut() {
				let that = this;
				let token = this.$queue.getData("token");
				let userId = this.$queue.getData("userId");
				let cashMoney = this.$queue.getData("cashMoney");
				if (token) {
					if (that.zhifubao && that.zhifubaoName) {
						if (!/^\d+$/.test(this.money)) {
							uni.showToast({
								icon: 'none',
								title: '请输入正确金额，不能包含中文，英文，特殊字符和小数'
							});
							return;
						}
						if (parseFloat(this.mayMoney).toFixed(1) >= parseFloat(this.money)) {
							if (parseFloat(this.money).toFixed(1) >= parseFloat(cashMoney)) {
								uni.showModal({
									title: "提现申请提示",
									content: '请仔细确认收款人信息\n\n姓名:' + that.zhifubaoName + '\n\n收款账号：' + that
										.zhifubao + '\r\n注：' + that.contentms,
									success: (e) => {
										if (e.confirm) {
											this.$queue.showLoading("提现中...");
											this.$Request.getT('/cash/out/' + userId + '/' + this.money).then(
												res => {
													if (res.status === 0 && res.data) {
														that.$queue.showToast("提现申请成功");
														setTimeout(d => {
															that.getMoney();
														}, 1000)
													}
													uni.hideLoading();
												});
										}
									}
								});
							} else {
								this.$queue.showToast("提现金额必须大于或等于" + cashMoney + "元才可提现");
							}
						} else {
							this.$queue.showToast("您的余额不足");
						}
					} else {
						uni.navigateTo({
							url: "/pagesA/member/zhifubao"
						})
					}
				} else {
					uni.navigateTo({
						url: '/member/register'
					});
				}
			}
		}
	};
</script>

<style lang="less">
	@import '../static/css/index.css';

	.view2-view-text {
		font-size: 14px;
		color: #000000;
		margin-left: 20rpx;
		width: 80%;
	}

	.view2-view-image-right {
		width: 18rpx;
		height: 30rpx;
		margin-left: 50rpx;
	}

	.cash {
		// text-align: center;
		// background: white;
		// height: 100%;
		// position: absolute;
		// width: 100%;

		.cash-top {
			padding: 32rpx 32rpx 50rpx 32rpx;
			/* border-bottom: 1px solid gainsboro; */
			background: #e10a07;
		}

		.leiji {
			font-size: 14px;
			color: #ffffff;
			margin-bottom: 10px;
		}
	}

	.header-actions {
		display: flex;
		align-items: center;
	}

	.header-link {
		font-size: 26rpx;
		color: #666666;
		margin-left: 24rpx;
	}
</style>
