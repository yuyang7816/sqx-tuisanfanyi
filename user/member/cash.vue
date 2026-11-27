<template>
	<view class="content">
		<view class="view1">
			<view class="flex align-center justify-between" style="padding: 80rpx 56rpx;">
				<view class="">
					<view class="view_name">总资产(元)</view>
					<view style="font-size: 29px;">{{ money }}</view>
				</view>
			</view>
		</view>
		<view class="bg margin-top">
			<view class="flex align-center margin-bottom-xs padding-lr">
				<view style="background: #FE580D;width: 6rpx;height: 32rpx;"></view>
				<view class="text-30 margin-left-xs">钱包明细</view>
			</view>
			<view class="margin-top" style="width: 100%;height: 1rpx;background: #E6E6E6;"></view>
			<view v-for="(item,index) in list" :key="index" class="padding-lr" v-if="list.length > 0">
				<view class="flex align-center justify-between">
					<view>
						<view class="margin-tb-sm">{{item.content}}</view>
						<view style="color: #999999;">{{item.createTime}}</view>
					</view>
					<view class="flex align-center" style="font-size: 38rpx;font-weight: bold;">
						<view v-if="item.type==1">+</view>
						<view v-if="item.type==2">-</view>
						<view>{{item.money}}</view>
					</view>
				</view>
				<view v-if="list.length - 1 != index" class="margin-tb"
					style="width: 100%;height: 1rpx;background: #E6E6E6;"></view>
			</view>
		</view>
		<view v-if="list.length == 0"
			style="width: 100%;display: flex;justify-content: center;flex-wrap: wrap;margin-top: 100rpx;">
			<image class="empty-content-image"
				src="https://manghe.xianmaxiong.com/file/uploadPath/2023/01/30/1a8dd36213106a02e0b0c1239e651aae.png"
				style="width: 200rpx;height: 200rpx;" mode="aspectFit"></image>
			<view style="color: #999999;font-size: 13px;width: 100%;text-align: center;">暂无数据</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				money: '0.00',
				page: 0,
				limit: 10,
				list: []
			}
		},
		onShow: function(e) {
			this.getMoney();
			this.getMoneylist();

		},
		methods: {
			getMoneylist() {
				let that = this;
				let token = this.$queue.getData("token");
				let userId = this.$queue.getData("userId");
				if (token) {
					//可以提现金额查询预估收入查询
					let data = {
						page: this.page,
						userId: userId,
						size: this.limit
					}
					this.$Request.getT("/user/selectUserDetails", data).then(res => {
						if (res.status === 0) {
							if (this.page === 0 || res.status) {
								this.list = [];
							}
							res.data.content.forEach(d => {
								this.list.push(d);
							})
						}
						uni.hideLoading();
					});
				}

			},
			getMoney() {
				let that = this;
				let token = this.$queue.getData("token");
				let userId = this.$queue.getData("userId");
				if (token) {
					//this.$queue.showLoading("加载中...");
					//可以提现金额查询预估收入查询
					this.$Request.getT("/cash/money/" + userId).then(res => {
						if (res.status === 0 && res.data) {
							that.money = parseFloat(res.data).toFixed(2);
						} else if (res.status === -102) {
							this.$queue.showToast(res.msg);
							this.$queue.logout();
							uni.navigateTo({
								url: '/member/register'
							});
						} else {
							that.money = '0.00';
							//this.$queue.showToast(res.msg);
						}
					});
				}

			},
			getOut() {
				uni.navigateTo({
					url: './cashDetail'
				});
			},
		},
		onReachBottom: function() {
			this.page = this.page + 1;
			this.getMoneylist();
		},
		onPullDownRefresh: function() {
			this.page = 0;
			this.getMoneylist();
		}
	}
</script>

<style lang='less'>
	@import "../static/css/index.css";

	page {
		background: #FFFFFF;
	}

	.xiaobox {
		padding: 40rpx 30rpx;
		background: linear-gradient(-90deg, #000000 0%, #161616 100%);
		border-radius: 0rpx 0rpx 24rpx 24rpx;
	}

	.bgImg {
		height: 240rpx;
		padding-top: 30rpx;
	}

	.view_name {
		font-size: 28rpx;
		letter-spacing: 2rpx;
		font-family: serif;
		margin-bottom: 10rpx;
	}

	.view1 {
		/* width: 90%; */
		/* height: 320rpx; */
		color: #FFFFFF;
		/* background: linear-gradient(90deg, #5238F5 0%, #9285FF 100%); */
		background: linear-gradient(90deg, #FD8C08 0%, #FE580D 100%);

	}

	.view2 {
		/* margin-top: 30rpx; */

	}

	.name {
		font-size: 28rpx;
	}

	.money {
		margin-top: 12rpx;
		font-size: 48rpx;
	}

	.btn {
		background: #FFFFFF;
		color: #FE580D;
		text-align: center;
		width: 24%;
		padding: 16rpx 0rpx;
		border-radius: 56rpx;
	}

	.view2-view {
		display: flex;
		width: 100%;
		height: 110rpx;
		align-items: center;
	}

	.view2-views {
		display: flex;
		width: 90%;
		margin: 0 auto;
		/* height: 140rpx; */
		align-items: center;
		justify-content: space-between;
		margin-top: 30rpx;
	}

	.view2-view1 {
		display: flex;
		flex-direction: row;
		width: 90%;
		align-items: center;
	}

	.view2-view-image {
		margin-left: 40rpx;
		width: 90rpx;
		height: 90rpx;
	}

	.view2-view-text {
		font-size: 14px;
		color: #000000;
		margin-left: 40rpx;
		width: 80%;
	}

	.view2-view-image-right {
		width: 19rpx;
		height: 31rpx;
		margin-left: 30rpx;
	}
</style>
