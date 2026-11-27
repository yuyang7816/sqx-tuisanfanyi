<template>
	<view class="tsfy-page">
		<view class="tsfy-summary">
			<view class="tsfy-summary__label">累计总收益（元）</view>
			<view class="tsfy-summary__amount">{{ summary.totalIncome }}</view>
			<view class="tsfy-summary__grid">
				<view class="tsfy-summary__item">
					<view class="tsfy-summary__item-label">本月预估收益</view>
					<view class="tsfy-summary__item-value">￥{{ summary.monthIncome }}</view>
				</view>
				<view class="tsfy-summary__item tsfy-summary__item--right">
					<view class="tsfy-summary__item-label">邀请人数</view>
					<view class="tsfy-summary__item-value">{{ summary.inviteCount }}人</view>
				</view>
			</view>
		</view>

		<view class="tsfy-list" v-if="cards.length">
			<view class="record-card" v-for="(card, index) in cards" :key="card.campaignId || index">
				<view class="record-card__product">
					<image class="record-card__product-image" :src="card.productImage" mode="aspectFill"></image>
					<view class="record-card__product-main">
						<view class="record-card__product-title">{{ card.productTitle }}</view>
						<view class="record-card__product-price">￥{{ card.productPrice }}</view>
						<view class="record-card__progress">邀请进度 {{ card.progressCount || 0 }}/{{ card.needCount || 3 }} · {{ card.rewardStatusText || progressText(card) }}</view>
					</view>
				</view>

				<view class="record-card__divider"></view>

				<view class="record-card__section-title">推广好友记录</view>

				<view
					class="record-card__friend"
					v-for="(record, recordIndex) in getVisibleRecords(card)"
					:key="recordIndex"
				>
					<image class="record-card__avatar" :src="record.avatar || '/static/logo2.png'" mode="aspectFill"></image>
					<view class="record-card__friend-main">
						<view class="record-card__friend-name">{{ record.name }}</view>
						<view class="record-card__friend-time">{{ record.time }}</view>
					</view>
					<view class="record-card__status-wrap">
						<view class="record-card__status" :class="statusClass(record.status)">{{ record.status }}</view>
						<view v-if="record.subStatus" class="record-card__sub-status">{{ record.subStatus }}</view>
					</view>
				</view>

				<view v-if="!card.records || card.records.length === 0" class="record-card__empty">暂无好友记录，去订单详情扫码邀请吧</view>

				<view v-if="card.records && card.records.length > 5" class="record-card__footer" @tap="toggleCard(index)">
					<text>{{ card.expanded ? '收起' : '查看全部' }}</text>
					<u-icon :name="card.expanded ? 'arrow-up-fill' : 'arrow-down-fill'" color="#b9b9b9" size="12"></u-icon>
				</view>
			</view>
		</view>
		<view v-else class="tsfy-empty">暂无推三返一活动，确认收货后可在订单详情发起推广</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				summary: {
					totalIncome: '0.00',
					monthIncome: '0.00',
					inviteCount: 0,
				},
				cards: [],
			};
		},
		onShow() {
			this.loadData();
		},
		onPullDownRefresh() {
			this.loadData().finally(() => {
				uni.stopPullDownRefresh();
			});
		},
		methods: {
			loadData() {
				const userId = this.$queue.getData('userId');
				if (!userId) {
					this.$queue.showToast('请先登录');
					return Promise.resolve();
				}
				const p1 = this.$Request.getT('/tsfy/summary?userId=' + userId).then(res => {
					if (res.status === 0 && res.data) {
						this.summary = {
							totalIncome: res.data.totalIncome || '0.00',
							monthIncome: res.data.monthIncome || '0.00',
							inviteCount: res.data.inviteCount || 0,
						};
					}
				});
				const p2 = this.$Request.getT('/tsfy/campaign/list?userId=' + userId).then(res => {
					if (res.status === 0 && Array.isArray(res.data)) {
						this.cards = res.data.map(item => Object.assign({ expanded: false }, item));
					} else {
						this.cards = [];
					}
				});
				return Promise.all([p1, p2]);
			},
			toggleCard(index) {
				this.cards[index].expanded = !this.cards[index].expanded;
			},
			getVisibleRecords(card) {
				const records = card.records || [];
				if (card.expanded || records.length <= 5) return records;
				return records.slice(0, 5);
			},
			statusClass(status) {
				if (status === '已收货') return 'is-success';
				if (status === '已退款') return 'is-muted';
				return 'is-wait';
			},
			progressText(card) {
				if ((card.completedRounds || 0) >= 1) return '已返现（仅一次）';
				if (card.rewardPendingAt) return '已达标，待发放';
				return '达标后返商品价（仅一次）';
			},
		},
	};
</script>

<style scoped lang="scss">
	.tsfy-page {
		min-height: 100vh;
		padding: 24rpx 24rpx 40rpx;
		background: #f5f5f5;
		box-sizing: border-box;
	}

	.tsfy-summary {
		padding: 36rpx 32rpx 28rpx;
		border-radius: 24rpx;
		background: linear-gradient(135deg, #ff7a1a 0%, #ff5310 100%);
		color: #fff;
	}

	.tsfy-summary__label {
		font-size: 26rpx;
		opacity: 0.9;
	}

	.tsfy-summary__amount {
		margin-top: 12rpx;
		font-size: 64rpx;
		font-weight: 700;
		line-height: 1.2;
	}

	.tsfy-summary__grid {
		display: flex;
		margin-top: 28rpx;
		padding-top: 24rpx;
		border-top: 1rpx solid rgba(255, 255, 255, 0.25);
	}

	.tsfy-summary__item {
		flex: 1;
	}

	.tsfy-summary__item--right {
		text-align: right;
	}

	.tsfy-summary__item-label {
		font-size: 24rpx;
		opacity: 0.85;
	}

	.tsfy-summary__item-value {
		margin-top: 8rpx;
		font-size: 32rpx;
		font-weight: 600;
	}

	.tsfy-list {
		margin-top: 24rpx;
	}

	.record-card {
		margin-bottom: 20rpx;
		padding: 28rpx 24rpx;
		border-radius: 20rpx;
		background: #fff;
	}

	.record-card__product {
		display: flex;
	}

	.record-card__product-image {
		width: 120rpx;
		height: 120rpx;
		border-radius: 12rpx;
		background: #f2f2f2;
		flex-shrink: 0;
	}

	.record-card__product-main {
		flex: 1;
		margin-left: 20rpx;
		min-width: 0;
	}

	.record-card__product-title {
		font-size: 28rpx;
		color: #222;
		font-weight: 600;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.record-card__product-price {
		margin-top: 10rpx;
		font-size: 30rpx;
		color: #ff5310;
		font-weight: 600;
	}

	.record-card__progress {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: #999;
	}

	.record-card__divider {
		height: 1rpx;
		margin: 24rpx 0;
		background: #f0f0f0;
	}

	.record-card__section-title {
		font-size: 26rpx;
		color: #333;
		font-weight: 600;
		margin-bottom: 16rpx;
	}

	.record-card__friend {
		display: flex;
		align-items: center;
		padding: 16rpx 0;
	}

	.record-card__avatar {
		width: 72rpx;
		height: 72rpx;
		border-radius: 36rpx;
		background: #eee;
		flex-shrink: 0;
	}

	.record-card__friend-main {
		flex: 1;
		margin: 0 16rpx;
		min-width: 0;
	}

	.record-card__friend-name {
		font-size: 26rpx;
		color: #333;
	}

	.record-card__friend-time {
		margin-top: 6rpx;
		font-size: 22rpx;
		color: #999;
	}

	.record-card__status-wrap {
		text-align: right;
	}

	.record-card__status {
		font-size: 24rpx;
		font-weight: 600;
	}

	.record-card__status.is-success {
		color: #52c41a;
	}

	.record-card__status.is-wait {
		color: #ff7a1a;
	}

	.record-card__status.is-muted {
		color: #999;
	}

	.record-card__sub-status {
		margin-top: 4rpx;
		font-size: 20rpx;
		color: #999;
	}

	.record-card__footer {
		display: flex;
		align-items: center;
		justify-content: center;
		padding-top: 12rpx;
		font-size: 24rpx;
		color: #b9b9b9;
	}

	.record-card__empty,
	.tsfy-empty {
		padding: 48rpx 24rpx;
		text-align: center;
		font-size: 26rpx;
		color: #999;
	}
</style>
