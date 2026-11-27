<template>
	<view>
		<view class="tui-tabs">
			<scroll-view id="tab-bar" scroll-with-animation class="tui-scroll-h" :scroll-x="true"
				:show-scrollbar="false" style="border-bottom: 2rpx solid #F8F8F8;">
				<view style="display: flex;">
					<view v-for="(tab, index) in tabBars" :id="tab.id" :data-current="index" @tap='tabSlect(tab)'>
						<!-- <view class="tui-tab-item-title" style="margin-left: 100rpx;" :class="{ 'tui-tab-item-title-active': tabIndex == tab.id }">{{ tab.name }}</view> -->
						<view>
							<view class="tui-tab-item-title1" style="background: #FFFFFF;"
								:class="{ 'tui-tab-item-title-active1': tabIndex == tab.id }">
								{{ tab.name }}
								<view style="display: flex;justify-content: center;">
									<image v-if="tabIndex == tab.id" src="/static/img/remote/ncp/1441dbc5fb7f4b73853ea09111fc7e2c.png"
										style="width: 32rpx;height: 12rpx;">
									</image>
								</view>
							</view>
						</view>
					</view>
				</view>
			</scroll-view>
		</view>
		<view style="display: flex;flex-wrap: wrap;margin-top: 80rpx;">

			<view
				style="width: 345rpx;height: 510rpx;background-color: #FFFFFF; border-radius: 20rpx;margin-left: 20rpx; margin-top: 20rpx;box-shadow: rgba(183, 183, 183, 0.3) 1px 1px 10px 1px;"
				@tap='goDetail(item.id)' v-for="(item,index) in list" :key='index' v-if="list.length > 0">
				<image :src="item.coverImg"
					style="width: 345rpx;height: 340rpx;border-top-left-radius:20rpx;border-top-right-radius:20rpx;">
				</image>

				<view style="padding: 16rpx 2rpx 16rpx 16rpx;">
					<view style="width: 100%;height:  60rpx;">
						<text class="limapboxqing2">{{ item.title }}</text>
					</view>
				</view>
				<view style="padding: 0rpx 15rpx;display: flex;margin:20rpx 0 5rpx 0">
					<!-- <view
						style="width: 40%;font-size: 38rpx;color: #101010;font-weight: 700;overflow: hidden;white-space: nowrap;text-overflow: ellipsis;">
						<text style="font-size: 26rpx;">¥</text>{{item.memberPrice}}
					</view> -->
					<view v-if="relation" style="width: 40%;font-size: 38rpx;color: #101010;font-weight: 700;overflow: hidden;white-space: nowrap;text-overflow: ellipsis;"><text
						 style="font-size: 26rpx;">¥</text>{{item.memberPrice}}</view>
					<view v-if='!relation' style="width: 40%;font-size: 38rpx;color: #101010;font-weight: 700;overflow: hidden;white-space: nowrap;text-overflow: ellipsis;"><text
						 style="font-size: 26rpx;">¥</text>{{item.price}}</view>
					<view
						style="width: 60%;font-size: 24rpx;color: #999999;margin-top: 10rpx;overflow: hidden;white-space: nowrap;text-overflow: ellipsis;text-align: right;">
						{{item.sales}}人已购买</view>
				</view>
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
			<empty v-if="list.length === 0" des="暂无数据" show="false"></empty>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				tabIndex: '0',
				tabStatus: 'createAt',
				list: [],
				relation: false,
				//综合createAt 销量sales 佣金比例commissionPrice 超低价price
				tabBars: [{
						name: '综合',
						id: '0',
						status: 'createAt'
					},
					{
						name: '销量',
						id: '1',
						status: 'sales'
					},
					{
						name: '低价',
						id: '2',
						status: 'price'
					}
				],
				activityId: '',
				barTitleName: '',
				type: 1,
				page: 0,
				size: 10,
				loadingType: 0,
				scrollTop: false,
				contentText: {
					contentdown: '上拉显示更多',
					contentrefresh: '正在加载...',
					contentnomore: '没有更多数据了'
				}
			}
		},
		onLoad(d) {
			let relation_id = this.$queue.getData('relation_id');
			if (relation_id && relation_id !== 'undefined') {
				let memer = this.$queue.getData('memer');
				if (memer && memer > 0) {
					this.relation = true;
				} else {
					this.relation = false;
				}
			} else {
				this.relation = false;
			}
			if (d.activityId) {
				this.activityId = d.activityId;
			}
			if (d.name) {
				this.barTitleName = d.name;
				uni.setNavigationBarTitle({
					title: d.name
				})
				this.getList();
				// if (d.name === '聚划算') {
				// 	this.getSelectGoods('', this.tabStatus);
				// } else if (d.name === '进口完税') {
				// 	this.getSellingList('', this.tabStatus);
				// } else if (d.name === '每日必抢') {
				// 	this.getNews('', this.tabStatus);
				// } else if (d.name === '推荐商品') {
				// 	this.getmrsc('', this.tabStatus);
				// } else if (d.name === '全球购') {
				// 	this.getpintuan('', this.tabStatus);
				// } else {
				// 	this.getList();
				// }
			} else {
				this.getList();
			}
		},
		methods: {
			getmrsc(type, sort) {
				this.loadingType = 1;
				uni.showLoading({
					title: '加载中...'
				});
				this.$Request.getT('/goods/recommend?page=' + this.page + '&size=' + this.size + '&sort=' + sort).then(
					res => {
						if (res.status === 0) {
							if (this.page === 0 || res.status) {
								this.list = [];
							}
							res.data.content.forEach(d => {
								d.sales = d.sales > 10000 ? (d.sales / 10000).toFixed(1) + '万' : d.sales;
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
			getNews(type, sort) {
				this.loadingType = 1;
				uni.showLoading({
					title: '加载中...'
				});
				this.$Request.getT('/goods/news?page=' + this.page + '&size=' + this.size + '&sort=' + sort).then(res => {
					if (res.status === 0) {
						if (this.page === 0 || res.status) {
							this.list = [];
						}
						res.data.content.forEach(d => {
								d.sales = d.sales > 10000 ? (d.sales / 10000).toFixed(1) + '万' : d.sales;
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
			getSelectGoods(type, sort) {
				this.loadingType = 1;
				uni.showLoading({
					title: '加载中...'
				});
				this.$Request.getT('/goods/selectGoods?page=' + this.page + '&size=' + this.size + '&sort=' + sort).then(
					res => {
						if (res.status === 0) {
							if (this.page === 0 || res.status) {
								this.list = [];
							}
							res.data.content.forEach(d => {
								d.sales = d.sales > 10000 ? (d.sales / 10000).toFixed(1) + '万' : d.sales;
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
			getSellingList(type, sort) {
				this.loadingType = 1;
				uni.showLoading({
					title: '加载中...'
				});
				this.$Request.getT('/goods/selling?page=' + this.page + '&size=' + this.size + '&sort=' + sort).then(
					res => {
						if (res.status === 0) {
							if (this.page === 0 || res.status) {
								this.list = [];
							}
							res.data.content.forEach(d => {
								d.sales = d.sales > 10000 ? (d.sales / 10000).toFixed(1) + '万' : d.sales;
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
			getList(type, sort) {
				this.loadingType = 1;
				uni.showLoading({
					title: '加载中...'
				});
				this.$Request.getT('/goods/list?page=' + this.page + '&size=' + this.size + '&activityId=' + this
					.activityId + '&status=' + 1).then(res => {
					if (res.status === 0) {
						if (this.page === 0 || res.status) {
							this.list = [];
						}
						res.data.content.forEach(d => {
								d.sales = d.sales > 10000 ? (d.sales / 10000).toFixed(1) + '万' : d.sales;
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
			goDetail(id) {
				uni.navigateTo({
					url: '/zysc/index/commoditydetail?ordersId=' + id
				});
			},
			//统一登录跳转
			goLoginInfo() {
				uni.navigateTo({
					url: '/member/register'
				});
			},
			tabSlect(item) {
				this.switchTab(item.id);
			},
			switchTab(index) {
				this.page = 0;
				this.tabIndex = index;
				this.tabStatus = this.tabBars[index].status;
				this.list = [];
				this.getList1('switch', this.tabStatus);
			},
			topScrollTap: function() {
				uni.pageScrollTo({
					scrollTop: 0,
					duration: 300
				});
			},
			getList1(type, sort) {
				this.getList(type, sort);
			}
		},
		onPageScroll: function(e) {
			this.scrollTop = e.scrollTop > 200;
		},
		onReachBottom: function() {
			this.page = this.page + 1;
			this.getList1('', this.tabStatus);
		},
		onPullDownRefresh: function() {
			this.page = 0;
			this.getList1('Refresh', this.tabStatus);
		}
	}
</script>

<style lang="less" scoped>
	@import '../../static/less/index.less';
	@import '../../static/css/index.css';

	page {
		background: #F8F8F8;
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
		/* #ifndef H5 */
		position: fixed;
		top: 0;
		left: 0;
		z-index: 999;
		/* #endif */
		/* #ifndef APP-PLUS */
		white-space: nowrap;
		/* #endif */
		/* #ifdef H5 */
		position: fixed;
		top: 44px;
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

	.tui-tab-item-title1 {
		display: flex;
		flex-direction: column;
		color: #555;
		width: 190rpx;
		font-size: 30rpx;
		height: 80rpx;
		line-height: 55rpx;
		flex-wrap: nowrap;
		text-align: center;
		/* #ifndef APP-PLUS */
		white-space: nowrap;
		/* #endif */
	}

	.tui-tab-item-title-active1 {
		color: #101010;
		font-size: 32rpx;
		font-weight: bold;
		// border-bottom-width: 6rpx;
		text-align: center;
	}

	.limapboxqing2 {

		font-size: 28rpx;
		color: #333333;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-line-clamp: 2;
		-webkit-box-orient: vertical;
	}
</style>
