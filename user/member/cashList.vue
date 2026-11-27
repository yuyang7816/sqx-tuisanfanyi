<template>
	<view class="content">
		<view v-if="list.length > 0" class="list-wrap">
			<view v-for="(item, index) in list" :key="index" class="list-item">
				<view class="item-main">
					<view class="item-title">{{ item.content || '提现申请' }}</view>
					<view class="item-time">{{ item.createTime || item.createAt || '' }}</view>
				</view>
				<view class="item-side">
					<view class="item-money">{{ formatMoney(item.money) }}</view>
					<view class="item-status" v-if="item.statusName || item.status || item.stateName">
						{{ item.statusName || item.stateName || item.status }}
					</view>
				</view>
			</view>
		</view>
		<view v-else class="empty-wrap">
			<image class="empty-image"
				src="https://manghe.xianmaxiong.com/file/uploadPath/2023/01/30/1a8dd36213106a02e0b0c1239e651aae.png"
				mode="aspectFit"></image>
			<view class="empty-text">暂无提现明细</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				list: []
			}
		},
		onLoad() {
			this.$queue.showLoading('加载中...');
			this.getMoney();
		},
		methods: {
			getMoney() {
				let that = this;
				let token = this.$queue.getData('token');
				let relationId = this.$queue.getData('relation_id');
				if (token) {
					this.$Request.getT('/cash/list/' + relationId).then(res => {
						if (res.status === 0 && res.data) {
							that.list = res.data;
						}
						uni.hideLoading();
					});
				} else {
					uni.hideLoading();
					uni.navigateTo({
						url: '/member/register'
					});
				}
			},
			formatMoney(money) {
				if (money === undefined || money === null || money === '') {
					return '¥0.00';
				}
				return '¥' + money;
			}
		}
	}
</script>

<style lang="less">
	@import '../static/css/index.css';

	page {
		background: #f7f7f7;
	}

	.content {
		min-height: 100vh;
		padding: 24rpx;
		box-sizing: border-box;
	}

	.list-wrap {
		background: #ffffff;
		border-radius: 24rpx;
		padding: 0 24rpx;
	}

	.list-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 28rpx 0;
		border-bottom: 1rpx solid #e6e6e6;
	}

	.list-item:last-child {
		border-bottom: 0;
	}

	.item-main {
		flex: 1;
		padding-right: 24rpx;
	}

	.item-title {
		font-size: 30rpx;
		color: #1f1f1f;
		line-height: 1.4;
	}

	.item-time {
		margin-top: 10rpx;
		font-size: 24rpx;
		color: #999999;
	}

	.item-side {
		text-align: right;
	}

	.item-money {
		font-size: 32rpx;
		font-weight: bold;
		color: #fe580d;
	}

	.item-status {
		margin-top: 10rpx;
		font-size: 24rpx;
		color: #666666;
	}

	.empty-wrap {
		width: 100%;
		display: flex;
		justify-content: center;
		align-items: center;
		flex-direction: column;
		padding-top: 180rpx;
	}

	.empty-image {
		width: 200rpx;
		height: 200rpx;
	}

	.empty-text {
		margin-top: 16rpx;
		font-size: 26rpx;
		color: #999999;
	}
</style>
