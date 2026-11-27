<template>
	<view class="comment-page">
		<view class="comment-summary-panel">
			<view class="comment-summary">
				<text class="comment-summary__label">商品好评率</text>
				<text class="comment-summary__value">{{ count1 > 0 ? count1.toFixed ? count1.toFixed(1) : count1 : '无' }}</text>
				<uni-rate :size="16" :value="count1" readonly color="#E7E8EE" active-color="#FF5A1F" />
			</view>

			<view class="comment-tabs" v-if="CountTypeList.length > 0">
				<view v-for="(tab, index) in scoreTypeList" :key="tab.index" v-if="CountTypeList[index] && CountTypeList[index].count != 0"
					class="comment-tabs__item" :class="{ 'comment-tabs__item--active': tabIndex == index }"
					@tap="tabSlect(tab)">
					{{ tab.name }}({{ CountTypeList[index].count }})
				</view>
			</view>
		</view>

		<view class="comment-list-panel">
			<view class="comment-list" v-if="pinglunList.length > 0">
				<view class="comment-card" v-for="(ping,index) in pinglunList" :key="index">
					<view class="comment-card__header">
						<view class="comment-card__user">
							<image :src="ping.userHeader" class="comment-card__avatar"></image>
							<view class="comment-card__user-info">
								<view class="comment-card__name">{{ ping.userName }}</view>
								<view class="comment-card__time" v-if="ping.createTime">{{ ping.createTime }}</view>
							</view>
						</view>
						<uni-rate :size="14" :value="ping.score" readonly color="#E7E8EE" active-color="#FF5A1F" />
					</view>
					<view class="comment-card__content">{{ ping.content }}</view>
					<view class="comment-card__images" v-if="ping.img && ping.img.length > 0">
						<image v-for="(item,ind) in ping.img" :key="ind" :src="item" class="comment-card__image"
							@tap="selectPhoto(ind,ping.img)"></image>
					</view>
					<view class="comment-card__reply" v-if="ping.reply">
						<text class="comment-card__reply-label">商家回复：</text>{{ ping.reply }}
					</view>
				</view>
			</view>

			<view class="comment-empty" v-else>暂无评论</view>

			<view class="comment-load-more" v-if="pinglunList.length > 0">
				<load-more :loadingType="loadingType" :contentText="contentText"></load-more>
			</view>
		</view>

		<view class="scroll_top" @tap="topScrollTap" v-bind:class="[scrollTop ? 'active' : '', '']" style="bottom: 56px;">
			<text class="iconfont icon-shangla"></text>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				page: 0,
				size: 10,
				loadingType: 0,
				scrollTop: false,
				tabIndex: 0,
				count1: 0,
				CountTypeList: [],
				scoreTypeList: [{
						index: '0',
						name: '全部'
					},
					{
						index: '1',
						name: '好评'
					},
					{
						index: '2',
						name: '中评'
					},
					{
						index: '3',
						name: '差评'
					}
				],
				contentText: {
					contentdown: '上拉显示更多',
					contentrefresh: '正在加载...',
					contentnomore: '没有更多数据了'
				},
				pinglunList: []
			};
		},
		onLoad(d) {
			if (d.id) {
				this.ordersId = d.id;
				this.getPingLunList('');
				this.getCount(d.id);
			}
		},
		methods: {
			tabSlect(item) {
				this.tabIndex = item.index;
				this.page = 0;
				this.getPingLunList('');
			},
			selectPhoto(index,list) {
				console.log(index)
				console.log(list)
				uni.previewImage({
					current: index,
					urls: list
				});
			},
			getCount(id) {
				this.$Request.getT('/selfGoodsComment/count?goodsId=' + id).then(res => {
					if (res.status === 0) {
						this.CountTypeList = [];
						this.count1 = res.data.count1;
						let data = {};
						data.count = res.data.count;
						this.CountTypeList.push(data);
						let data1 = {};
						data1.count = res.data.count2;
						this.CountTypeList.push(data1);
						let data2 = {};
						data2.count = res.data.count3;
						this.CountTypeList.push(data2);
						let data3 = {};
						data3.count = res.data.count4;
						this.CountTypeList.push(data3);
					}
				});
			},
			getPingLunList(type) {
				this.loadingType = 1;
				uni.showLoading({
					title: '加载中...'
				});
				this.$Request.getT('/selfGoodsComment/list?scoreType=' + this.tabIndex + '&page=' + this.page + '&size=' +
						this.size +
						'&goodsId=' +
						this.ordersId)
					.then(res => {
						if (res.status === 0) {
							if (this.page === 0 || res.status) {
								this.pinglunList = [];
							}
							res.data.content.forEach(d => {
								if (d.img) {
									let img = d.img.split(',');
									d.img = img;
								} else {
									d.img = [];
								}
								this.pinglunList = res.data.content;
							});
							if (res.data.content.length === this.size) {
								this.loadingType = 0;
							} else {
								this.loadingType = 3;
							}
						} else {
							this.loadingType = 2;
						}
						uni.hideLoading();
						if (type === 'Refresh') {
							uni.stopPullDownRefresh(); // 停止刷新
						}
					});
			},
			topScrollTap: function() {
				uni.pageScrollTo({
					scrollTop: 0,
					duration: 300
				});
			}
		},
		onPageScroll: function(e) {
			this.scrollTop = e.scrollTop > 200;
		},
		onReachBottom: function() {
			this.page = this.page + 1;
			this.getPingLunList('');
		},
		onPullDownRefresh: function() {
			this.page = 0;
			this.getPingLunList('Refresh');
		}
	};
</script>

<style>
	@import '../../static/css/index.css';

	page {
		background: #F5F7FB;
	}

	.comment-page {
		min-height: 100vh;
		padding: 20rpx 16rpx 40rpx;
		box-sizing: border-box;
	}

	.comment-summary-panel,
	.comment-list-panel {
		background: #FFFFFF;
		border-radius: 20rpx;
		padding: 24rpx;
	}

	.comment-list-panel {
		margin-top: 20rpx;
	}

	.comment-summary {
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		gap: 12rpx;
	}

	.comment-summary__label {
		font-size: 24rpx;
		color: #666666;
	}

	.comment-summary__value {
		font-size: 24rpx;
		font-weight: 600;
		color: #555555;
	}

	.comment-tabs {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
		margin-top: 24rpx;
	}

	.comment-tabs__item {
		padding: 0 28rpx;
		height: 56rpx;
		line-height: 56rpx;
		border-radius: 28rpx;
		font-size: 28rpx;
		font-weight: 500;
		color: #444444;
		background: #F2F2F2;
		text-align: center;
	}

	.comment-tabs__item--active {
		color: #FFFFFF;
		background: #FF5A1F;
	}

	.comment-list {
		margin-top: 0;
	}

	.comment-card {
		padding: 28rpx 0;
		border-radius: 0;
		background: transparent;
		box-shadow: none;
	}

	.comment-card + .comment-card {
		margin-top: 0;
		border-top: 1rpx solid #F0F1F5;
	}

	.comment-card__header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
	}

	.comment-card__user {
		min-width: 0;
		flex: 1;
		display: flex;
		align-items: center;
	}

	.comment-card__avatar {
		width: 72rpx;
		height: 72rpx;
		border-radius: 50%;
		background: #EEF1F6;
		flex-shrink: 0;
	}

	.comment-card__user-info {
		min-width: 0;
		margin-left: 18rpx;
	}

	.comment-card__name {
		font-size: 30rpx;
		font-weight: 700;
		color: #1F2329;
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}

	.comment-card__time {
		margin-top: 6rpx;
		font-size: 22rpx;
		color: #A2A8B4;
	}

	.comment-card__content {
		margin-top: 20rpx;
		font-size: 30rpx;
		line-height: 44rpx;
		font-weight: 500;
		color: #8B919C;
		word-break: break-all;
	}

	.comment-card__images {
		display: flex;
		flex-wrap: wrap;
		gap: 12rpx;
		margin-top: 18rpx;
	}

	.comment-card__image {
		width: 164rpx;
		height: 164rpx;
		border-radius: 12rpx;
		background: #F3F5F8;
	}

	.comment-card__reply {
		margin-top: 18rpx;
		padding: 18rpx 20rpx;
		border-radius: 14rpx;
		font-size: 26rpx;
		line-height: 40rpx;
		color: #6D7480;
		background: #F7F8FB;
	}

	.comment-card__reply-label {
		font-weight: 600;
		color: #4D5562;
	}

	.comment-empty {
		padding: 100rpx 0 80rpx;
		text-align: center;
		font-size: 30rpx;
		color: #A2A8B4;
	}

	.comment-load-more {
		margin-top: 24rpx;
	}
</style>
