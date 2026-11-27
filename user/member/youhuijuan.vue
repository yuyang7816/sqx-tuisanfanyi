<template>
	<view>
		<view class="tui-tabs">
			<scroll-view id="tab-bar" scroll-with-animation class="tui-scroll-h" :scroll-x="true"
				:show-scrollbar="false">
				<view style="display: flex;">
					<view v-for="(tab, index) in tabBars" :id="tab.id" :data-current="index" @tap='tabSlect(tab)'>
						<view class="tui-tab-item-title" style="margin-left: 200rpx;"
							:class="{ 'tui-tab-item-title-active': tabIndex == tab.id }">{{ tab.name }}</view>
					</view>
				</view>
			</scroll-view>
		</view>

		<view
			style="width: 100%;background: #FFFFFF;position: fixed;z-index: 200;bottom: 0;height: 100rpx;align-items: center;line-height: 100rpx;display: flex;box-shadow: rgba(177, 177, 177, 0.3) 1px 1px 15rpx 3rpx;"
			@tap='zhongxin()'>
			<view style="margin-left: 35%;">抢购更多好劵</view>
			<u-icon name="arrow-right" color="#333333" size="14" style="margin-left: 15rpx;"></u-icon>
		</view>



		<view class="coupon-list-wrap">
			<view class="coupon-card" v-for='(item,index) in list' :key='index'>
				<view class="coupon-card__main">
					<view class="coupon-card__left">
						<view class="coupon-card__title">满{{item.minMoney}}可用</view>
						<view class="coupon-card__time">有效期至{{item.failureTime}}</view>
						<view class="coupon-card__divider"></view>
						<view class="coupon-card__bottom">
							<view class="coupon-card__store">现金券一张</view>
						</view>
					</view>
					<view class="coupon-card__action" @tap='shiyong(item)'>使用</view>
				</view>
				<view class="coupon-card__dot coupon-card__dot--top"></view>
				<view class="coupon-card__dot coupon-card__dot--bottom"></view>
			</view>
			<!-- <view style="display: flex;">
													<image :src="item.coupon.goodsImages" style="width: 140rpx;height:140rpx;margin: 25rpx 20rpx 20rpx 20rpx;"></image>
													<view style="margin-top: 25rpx;width: 48%;">
														<view style="font-size: 28rpx;color: #000000;overflow: hidden;white-space: nowrap;text-overflow: ellipsis;">{{item.coupon.couponName}}</view>
														<view style="font-size: 22rpx;color: #666666;border: 1rpx solid #909090;width: 80rpx;text-align: center;margin-top: 20rpx;line-height: 30rpx;">{{item.type === 2 ? '商品劵' : '通用劵'}}</view>
														<view style="font-size: 24rpx;color: #666666;margin-top: 15rpx;">有效期至{{item.failureTime}}</view>
													</view>
													<view style="text-align: center;width: 20%;margin-top: 60rpx;text-align: right;">
														<view style="color: #e23922;font-size: 44rpx;"><text style="font-size: 22rpx;">￥</text>{{item.lessMoney}}</view>
														<view style="font-size: 24rpx;margin-top: 15rpx;">满{{item.minMoney}}可用</view>
													</view>
												</view> -->
			<!-- <view style="display: flex;margin-left: 30rpx;margin-top: 3rpx;">
								<view style="width: 78%;font-size: 22rpx;">在线支付专享。</view>
								<view
									style="background: #F15B6C;color: #FFFFFF;font-size: 22rpx;padding: 5rpx;border-radius: 5rpx;width: 100rpx;text-align: center;"
									@tap='shiyong(item)'>立即使用</view>
							</view> -->
		</view>
		<!-- 悬浮上拉 -->
		<view class="scroll_top" @tap="topScrollTap" v-bind:class="[scrollTop ? 'active' : '','']"
			style="bottom: 56px;">
			<text class="iconfont icon-shangla"></text>
		</view>

		<!-- 加载更多提示 -->
		<view class="s-col is-col-24" v-if="list.length > 0">
			<load-more :loadingType="loadingType" :contentText="contentText"></load-more>
		</view>
		<!-- 加载更多提示 -->
		<!-- 加载更多提示 -->
		<!-- #ifdef APP-PLUS -->
		<empty v-if="list.length === 0" des="您当前没有优惠券哦~" style="margin-top: 80rpx;" show="false"></empty>
		<!-- #endif -->
		<!-- #ifndef APP-PLUS -->
		<empty v-if="list.length === 0" des="您当前没有优惠券哦~" show="false"></empty>
		<!-- #endif -->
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
				tabIndex: 1,
				bj1: '../static/img/remote/api/0d67c059b6064a9f9eb011e0d494b973.png',
				list: [],
				tabBars: [{
						name: '通用劵',
						id: '1',
					},
					{
						name: '商品劵',
						id: '2',
					}
				],
				contentText: {
					contentdown: '上拉显示更多',
					contentrefresh: '正在加载...',
					contentnomore: '没有更多劵了'
				}
			};
		},
		onShow() {
			this.getYouHuiJuanList('', this.tabIndex);
		},
		methods: {
			zhongxin() {
				uni.navigateTo({
					url: '/pagesA/member/lingjuanzhongxin'
				});
			},
			getCouponIssueList() {
				let userId = this.$queue.getData('userId');
				this.$Request.getT('/selfCouponIssue/useList?goodsId=&userId=' + userId).then(res => {
					if (res.status === 0) {
						res.data.forEach(d => {
							this.CouponIssueList.push(d);
						});
					}
				});
			},
			shiyong(item) {
				if (item.type === 2) {
					uni.navigateTo({
						url: '/zysc/index/commoditydetail?ordersId=' + item.goodsIds
					});
				} else {
					uni.switchTab({
						url: '/pages/index/index'
					})
				}
			},
			getYouHuiJuanList(type, status) {
				this.loadingType = 1;
				uni.showLoading({
					title: '加载中...'
				});
				let userId = this.$queue.getData('userId');
				this.$Request.getT('/selfCouponUser/userList?page=' + this.page + '&size=' + this.size + '&userId=' +
					userId +
					'&goodsId=&type=' + status).then(res => {
					if (res.status === 0) {
						if (this.page === 0 || res.status) {
							this.list = [];
						}
						res.data.content.forEach(d => {
							if (!d.coupon.goodsImages) {
								d.coupon.goodsImages =
									'../static/img/remote/api/ce41a2e45ba0415991d8ffd099f1b1c6.png';
							}
							this.list.push(d);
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
			tabSlect(item) {
				this.tabIndex = item.id;
				this.page = 0;
				this.getYouHuiJuanList('', this.tabIndex);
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
			this.getYouHuiJuanList('', this.tabIndex);
		},
		onPullDownRefresh: function() {
			this.page = 0;
			this.getYouHuiJuanList('Refresh', this.tabIndex);
		}
	};
</script>

<style>
	@import '../static/css/index.css';

	page {
		background: #F5F5F5;
	}

	.bg {
		background: #ffffff;
	}

	.coupon-list-wrap {
		padding: 100rpx 24rpx 140rpx;
	}

	.coupon-card {
		position: relative;
		margin-bottom: 24rpx;
		padding: 30rpx 28rpx 24rpx;
		background: #FFFFFF;
		border-radius: 28rpx;
		overflow: hidden;
	}

	.coupon-card__main {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
	}

	.coupon-card__left {
		flex: 1;
		min-width: 0;
		padding-right: 34rpx;
	}

	.coupon-card__title {
		font-size: 30rpx;
		line-height: 42rpx;
		font-weight: 700;
		color: #1F1F1F;
	}

	.coupon-card__time {
		margin-top: 14rpx;
		font-size: 22rpx;
		line-height: 32rpx;
		color: #9B9B9B;
	}

	.coupon-card__action {
		flex-shrink: 0;
		width: 144rpx;
		height: 64rpx;
		line-height: 64rpx;
		margin-top: 56rpx;
		text-align: center;
		font-size: 28rpx;
		font-weight: 600;
		color: #FFFFFF;
		background: linear-gradient(90deg, #FFA40F 0%, #FF6D16 100%);
		border-radius: 32rpx;
	}

	.coupon-card__divider {
		width: 100%;
		margin: 22rpx 0 18rpx;
		border-top: 2rpx dashed #E6E6E6;
	}

	.coupon-card__bottom {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.coupon-card__store {
		font-size: 22rpx;
		line-height: 32rpx;
		color: #7F7F7F;
		word-break: break-all;
	}

	.coupon-card__dot {
		position: absolute;
		width: 24rpx;
		height: 24rpx;
		background: #F5F5F5;
		border-radius: 12rpx;
		left: calc(100% - 184rpx);
		margin-left: -12rpx;
	}

	.coupon-card__dot--top {
		top: -12rpx;
	}

	.coupon-card__dot--bottom {
		bottom: -12rpx;
	}

	.tui-tabs {
		flex: 1;
		flex-direction: column;
		overflow: hidden;
		background-color: #fafafa;
		/* #ifdef MP-ALIPAY || MP-BAIDU */
		height: 100vh;
		/* #endif */
	}

	.tui-scroll-h {
		width: 750rpx;
		height: 80rpx;
		background-color: #ffffff;
		flex-direction: row;
		/* #ifndef APP-PLUS */
		white-space: nowrap;
		/* #endif */
		/* #ifdef H5 */
		position: fixed;
		top: 44px;
		left: 0;
		z-index: 999;
		/* #endif */
		/* #ifdef MP-WEIXIN */
		position: fixed;
		top: 0;
		left: 0;
		z-index: 999;
		/* #endif */
	}

	.tui-line-h {
		/* #ifdef APP-PLUS */
		height: 1rpx;
		background-color: #cccccc;
		/* #endif */
		position: relative;
	}

	/* #ifndef APP-PLUS*/
	.tui-line-h::after {
		content: '';
		position: absolute;
		border-bottom: 1rpx solid #cccccc;
		-webkit-transform: scaleY(0.5);
		transform: scaleY(0.5);
		bottom: 0;
		right: 0;
		left: 0;
	}

	/* #endif */
	.tui-tab-item {
		/* #ifndef APP-PLUS */
		display: flex;
		/* #endif */
		// flex-wrap: nowrap;
		// padding-left: 34rpx;
		// padding-right: 34rpx;
	}

	.tui-tab-item-title {
		color: #999999;
		font-size: 30rpx;
		height: 80rpx;
		line-height: 80rpx;
		flex-wrap: nowrap;
		/* #ifndef APP-PLUS */
		white-space: nowrap;
		/* #endif */
	}

	.tui-tab-item-title-active {
		color: #FE580D;
		font-size: 32rpx;
		font-weight: bold;
		/* border-bottom: 1rpx solid #101010; */
		border-bottom-width: 5rpx;
		text-align: center;
	}

	.limapboxqing2 {

		font-size: 28rpx;
		color: #333333;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		display: -webkit-box;
		-webkit-line-clamp: 1;
		-webkit-box-orient: vertical;
	}
</style>