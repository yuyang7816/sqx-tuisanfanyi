<template>
	<view class="container">
		<view v-if="selectOption.expName != ''">
			<view style="background-color: #FFFFFF;display: flex;padding: 20rpx;margin-top: 20rpx;">
				<view style="display: flex;width: 80%;align-items: center;margin-left: 20rpx;">
					<view style="font-size: 30rpx;color: #333333;font-weight: bold;">{{selectOption.expName}}</view>
					<view style="margin-left: 10rpx;font-size: 30rpx;color: #333333;font-weight: bold;">
						{{selectOption.courierPhone}}</view>
				</view>
				<view style="color: #999999;font-size: 24rpx;margin-left: 10rpx;font-weight: bold;" v-if="selectOption.courierPhone" @tap="copyOrder(selectOption.courierPhone)">
					复制</view>
			</view>
			<view style="background-color: #FFFFFF;display: flex;padding: 20rpx;">
				<view style="display: flex;width: 80%;align-items: center;margin-left: 10rpx;">
					<view style="margin-left: 10rpx;font-size: 30rpx;color: #333333;font-weight: bold;">
						{{selectOption.number}}</view>
				</view>
				<view style="color: #999999;font-size: 24rpx;margin-left: 10rpx;font-weight: bold;" v-if="selectOption.number" @tap="copyOrder(selectOption.number)">
					复制</view>
			</view>
			<view style="padding: 20rpx;align-items: center;margin-top: 20rpx;background-color: #FFFFFF;">
				<view v-for="(item,index) in selectOption.list">
					<view style="display: flex;">
						<view style="margin-top: 5rpx;">
							<view style="background: #DFDFDF;width: 30rpx;height: 30rpx;border-radius: 100rpx;"></view>
							<view style="height: 200rpx;background: #DFDFDF;width: 1rpx;margin-left: 15rpx;"></view>
						</view>
						<view style="margin-left: 20rpx;">
							<!-- <view style="color: #303030;font-size: 30rpx;font-weight: bold;">{{item.operator}}</view> -->
							<view style="color: #303030;font-size: 24rpx;margin-top: 10rpx;">{{item.status}}</view>
							<view style="color: #666666;font-size: 24rpx;margin-top: 10rpx;">{{item.time}}</view>
						</view>
					</view>
				</view>
			</view>
		</view>
		<empty v-if="selectOption.expName == ''" des="暂无数据" show="true"></empty>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				expName: '',
				selectOption: {
					expName: ''
				},
				searchValue: '',
				page: 1,
				limit: 10,
				campus: ''
			};
		},
		onLoad() {
			let selectOption = this.$queue.getData('selectOption');
			if(selectOption){
				this.selectOption = selectOption;
			}
		},
		methods: {
			copyOrder(msg){
				let that = this;
				uni.setClipboardData({
					data: msg,
					success: r => {
						that.$queue.showToast('复制成功！')
					}
				});
			}
		}
	};
</script>

<style lang="scss">
	page {
		background: #FFFFFF;
	}

	.container {
		padding: 0 20rpx;

		.header {
			margin: 30rpx 16rpx 20rpx;
			border: 1rpx solid #45AEFF;
			width: 686rpx;
			height: 90rpx;
			background: #FFFFFF;
			border-radius: 8rpx;

			.tui-search {
				display: flex;
				align-items: center;
				padding-left: 20rpx;

				// flex: 1;
				// height: 60rpx;
				.search-icon {
					width: 35rpx;
					height: 34rpx;
				}

				.text-search {
					line-height: 80rpx;
					padding: 0 20rpx;
					// background: #F2F2F2;
					height: 80rpx;
					border-radius: 32rpx;
					display: flex;
					color: #333;
					font-size: 28rpx;
				}
			}

		}

		.btn {
			color: #FFFFFF;
			background-color: #45AEFF;
			font-size: 30rpx;
			margin: 30rpx 16rpx 20rpx;
			width: 686rpx;
			height: 90rpx;
			line-height: 90rpx;
			text-align: center;
			border-radius: 8rpx;
		}

		.main {
			padding-top: 88rpx;

			.title {
				padding: 20rpx;
			}

			.item-text-title {
				color: #000000;
				font-size: 15px;
				font-weight: bold;
				margin-left: 20rpx;
				margin: 10rpx;
				color: #333;
			}

			.item {
				display: flex;
				flex-direction: row;
				flex-wrap: wrap;
			}

			.item-text {
				margin-left: 20rpx;
				border-radius: 50rpx;
				margin: 10rpx;
				border: 1px solid #dee0de;
				padding: 5rpx;
				padding-left: 20rpx;
				padding-right: 20rpx;
				font-size: 13px;
				color: #555555;
			}
		}
	}

	.empty-content {
		padding-top: 440rpx !important;
	}
</style>
