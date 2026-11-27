<template>
	<view>
		<view class="bg padding flex">
			<image :src="list.img?list.img:'../../static/logo2.png'"
				style="width: 180rpx;height: 180rpx;border-radius: 24rpx;"></image>
			<view class="margin-left-sm">
				<view class="text-cut" style="width: 500rpx;">{{list.title}}</view>

				<view
					style="display: flex;width: fit-content;padding:6rpx 20rpx;margin-top: 10rpx;color: #999999;background: #F2F2F2;border-radius: 20px;">
					<view style="font-size: 24rpx;"> <text v-if="list.detailJson">{{list.detailJson}}</text>
						x{{list.number}}</view>
				</view>
				<view class="margin-top-sm" style="font-weight: bold;">
					￥<text style="font-size: 38rpx;">{{list.payMoney}}</text>
				</view>
			</view>
		</view>

		<view class="bg padding margin flex align-center" style="border-radius: 16rpx;" @click="gotuishou"
			v-if="status != 2">
			<view style="width: 20%;text-align: center;">
				<image src="../../static/img/remote/jiuguan/2051fc7315ccebb16fdfbba944282797.png"
					style="width: 72rpx;height: 64rpx;"></image>
			</view>
			<view class="flex align-center justify-between margin-left" style="width: 80%;">
				<view>
					<view style="font-size: 36rpx;font-weight: bold;">我要退货退款</view>
					<view class="margin-top-xs" style="color: #999999;font-size: 26rpx;">已收到货，需要退还收到的货物</view>
				</view>
				<u-icon name="arrow-right" color="#333333" size="24"></u-icon>
			</view>
		</view>

		<view class="bg padding margin flex align-center" style="border-radius: 16rpx;" @click="gotui"
			v-if="status == 2 || status == 3">
			<view style="width: 20%;text-align: center;">
				<image src="../../static/img/remote/jiuguan/beab0961b093bba17f96d012121a7b1e.png"
					style="width: 70rpx;height: 70rpx;"></image>
			</view>
			<view class="flex align-center justify-between margin-left" style="width: 80%;">
				<view>
					<view style="font-size: 36rpx;font-weight: bold;">我要退款</view>
					<view class="margin-top-xs" style="color: #999999;font-size: 26rpx;">未收到货，或与商家协商之后申请</view>
				</view>
				<u-icon name="arrow-right" color="#333333" size="24"></u-icon>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				status: 0,
				id: '',
				list: []
			}
		},
		onLoad(d) {
			if (d.id) {
				this.id = d.id;
				this.getListById(d.id);
			}
		},
		onShow() {

		},
		methods: {
			gotuishou() {
				uni.navigateTo({
					url: '/pagesA/member/tuikuishou?id=' + this.id
				})
			},
			gotui() {
				uni.navigateTo({
					url: '/pagesA/member/tuik?id=' + this.id
				})
			},
			getListById(id) {
				uni.showLoading({
					title: '加载中...'
				});
				this.$Request.getT('/orders/find?id=' + id).then(res => {
					if (res.status === 0) {
						this.list = res.data;
						this.status = res.data.status;
					}
					uni.hideLoading();
				});
			}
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
</style>
