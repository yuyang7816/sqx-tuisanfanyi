<template>
	<view class="search-page">
		<view class="search-pop">
			<view class="main-title">
				<view class="search-tab search_wrap">
					<view class="search_wraps">
						<!-- <icon type="search" size="18" color="#000"/> -->
						<!-- <u-icon name="search" color="#333333" size="28"></u-icon> -->
						<u-icon name="search" color="#333333" size="28"></u-icon>
						<input type="text" maxlength="-1" :value="keywords" @confirm="submitSearch"
							:placeholder="placeholder" class="search_area" style="color: #1F1F1F;margin-left: 10rpx;"
							@input="searchInput" />
					</view>
				</view>
				<view class="tui-tabs">
					<scroll-view id="tab-bar" scroll-with-animation class="tui-scroll-h" :scroll-x="true"
						:show-scrollbar="false">
						<view style="display: flex;justify-content: space-between;">
							<view v-for="(tab, index) in tabBars" :id="tab.id" :data-current="index"
								@tap='tabSlect(tab)'>
								<view style="text-align: center;height: 80rpx;line-height: 60rpx;margin-left:30rpx;">
									<view
										:style="tab.id==tabIndex?'color: #FE580D;font-weight: bold;':'color: #000000;'">
										{{ tab.name }}
									</view>
									<image v-if="tab.id==tabIndex" src="/static/img/bottomLine.png"
										style="width: 32rpx;height: 12rpx;top: -30rpx;"></image>
								</view>
							</view>
						</view>
					</scroll-view>
				</view>

			</view>
		</view>

		<uni-popup ref="popus" type="top">
			<view
				style="width: 100%;height: max-content;background: #FFFFFF;padding: 20rpx 20rpx 100rpx 20rpx;margin-top: 120rpx;">
				<view class="">品牌</view>
				<view style="display: flex;flex-wrap: wrap;flex-wrap: wrap;">
					<view style="display: flex;flex-wrap: wrap;margin-left: 10rpx;" v-for="(item,ind) in brandList"
						@tap='checkState(item)'>
						<view
							:style="item.brandId == brandIndex?
						'width: 150rpx; height: 50rpx;background: #F2F2F2;text-align: center;border-radius: 50rpx;line-height: 50rpx;margin: 20rpx 0rpx 0rpx 10rpx;border: 1rpx solid #e10a07;'
						: 'width: 150rpx; height: 50rpx;background: #F2F2F2;text-align: center;border-radius: 50rpx;line-height: 50rpx;margin: 20rpx 0rpx 0rpx 10rpx;'">
							{{item.brandName}}
						</view>
					</view>
				</view>
			</view>
		</uni-popup>

		<view class="goods-list-wrap">

			<view class="view-item" @tap='goDetail(item.id)' v-for="(item,index) in list" :key='index'
				v-if="list.length > 0">
				<view class="view-item-card">
					<image :src="item.coverImg"
						style="width: 100%;height: 340rpx;border-top-left-radius:20rpx;border-top-right-radius:20rpx;">
					</image>
					<view class="text-left">
						<view style="padding: 16rpx 2rpx 16rpx 16rpx;">
							<text class="limapboxqing2">{{ item.title }}</text>
						</view>
						<view class="padding-lr-sm">
							<view class="goods-price-row">
								<view class="goods-price-main" v-if="isAgency == 1">
									<text class="goods-price-symbol">¥</text>
									{{item.agencyPrice ? item.agencyPrice : 0}}
								</view>
								<view class="goods-price-main" v-else-if="relation && isAgency == 0">
									<text class="goods-price-symbol">¥</text>
									{{item.memberPrice}}
								</view>
								<view class="goods-price-main" v-else>
									<text class="goods-price-symbol">¥</text>
									{{item.price}}
								</view>
								<view class="goods-sales">已售{{item.sales || 0}}</view>
							</view>
						</view>
					</view>
				</view>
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
		<empty v-if="list.length === 0" des="暂无商品数据"></empty>
	</view>

	</view>
</template>

<script>
	import empty from '@/components/empty.vue'
	export default {
		components: {
			empty
		},
		onShareAppMessage(res) {
			return {};
		},
		data() {
			return {
				isAgency: 0,

				placeholder: '输入关键字或粘贴宝贝标题',
				keywords: '',
				keywordlist: [],
				recentKeyword: [],
				copyTklStatus: '',
				visible: false,
				localKeyword: 'orange-tyh-keyword',
				current: 0,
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
					// {
					// 	name: '佣金',
					// 	id: '2',
					// 	status: 'commissionPrice'
					// },
					{
						name: '超低价',
						id: '2',
						status: 'price'
					}
				],
				page: 0,
				brandId: '',
				brandIndex: 0,
				brandList: [],
				size: 10,
				loadingType: 0,
				type: '',
				title: '',
				scrollTop: false,
				contentText: {
					contentdown: '上拉显示更多',
					contentrefresh: '正在加载...',
					contentnomore: '没有更多数据了'
				}
			};
		},
		onShow() {
			this.isAgency = this.$queue.getData("isAgency");
		},
		onLoad(e) {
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
			if (e.keyword) {
				this.keywords = e.keyword;
			}
			this.getList('', this.tabStatus);
			this.getBrandList();
		},
		methods: {



			checkState(item) {
				if (item.brandId === this.brandIndex) {
					this.brandIndex = 0;
					this.brandId = '';
				} else {
					this.brandIndex = item.brandId;
					this.brandId = item.brandId;
				}
				this.page = 0;
				this.getList('', this.tabStatus);
				this.$refs.popus.close();
			},
			getBrandList() {
				this.$Request.getT('/goods/brandList?title=' + this.keywords).then(res => {
					if (res.status === 0) {
						res.data.forEach(d => {
							this.brandList.push(d);
						});
					}
				});
			},
			openPopus() {
				this.filter = true;
				this.$refs.popus.open();
			},
			hindPopus() {
				this.$refs.popus.close();
			},
			goDetail(id) {
				uni.navigateTo({
					url: '/zysc/index/commoditydetail?ordersId=' + id
				});
			},
			getList(type, sort) {
				this.loadingType = 1;
				uni.showLoading({
					title: '加载中...',
				});
				this.$Request.getT('/goods/userList?page=' + this.page + '&size=' + this.size + '&type=' + this.type +
					'&title=' +
					this.keywords + '&sort=' + sort + '&brandId=' + this.brandId).then(res => {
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
			searchInput: function(e) {
				this.keywords = e.detail.value;
			},
			submitSearch: function() {
				this.page = 0;
				let keywords = this.$queue.get(this.localKeyword);
				if (JSON.stringify(keywords).indexOf(this.keywords) === -1) {
					this.$queue.insert({
						key: this.localKeyword,
						value: {
							keyword: this.keywords
						},
						capacityNum: 20 //队列容量
					});
				}
				this.getList('', this.tabStatus)
			},
			clearInput() {
				this.page = 0;
				this.keywords = '';
				this.getList('', this.tabStatus);
			},
			navigateBack() {
				uni.navigateBack();
			},
			tabSlect(item) {
				this.switchTab(item.id);
			},
			switchTab(index) {
				this.page = 0;
				this.tabIndex = index;
				this.tabStatus = this.tabBars[index].status;
				this.list = [];
				this.getList('', this.tabStatus);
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
			this.getList('', this.tabStatus);
		},
		onPullDownRefresh: function() {
			this.page = 0;
			this.getList('Refresh', this.tabStatus);
		}
	};
</script>

<style lang="less" scoped>
	@import '../../static/less/index.less';
	@import '../../static/css/index.css';

	page {
		background: #F5F5F5;
	}

	.search-page {
		min-height: 100vh;
		background: #F5F5F5;
	}

	.goods-list-wrap {
		width: 100%;
		display: flex;
		align-items: center;
		flex-flow: wrap;
		margin-top: 204rpx;
		padding-bottom: 20rpx;
	}

	.view-item {
		width: 345rpx;
		background-color: #FFFFFF;
		border-radius: 20rpx;
		margin-left: 20rpx;
		margin-top: 20rpx;
		overflow: hidden;
	}

	.limapboxqing2 {

		font-size: 32rpx;
		font-weight: 600;
		color: #1A1A1A;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 1;
	}

	.indexr {
		color: #FFFFFF;
		font-size: 22rpx;
		padding-left: 12rpx;
		display: inline-block;
		padding-right: 13rpx;
		border-radius: 8rpx;
		margin-right: 8rpx;
		padding-top: 4rpx;
		line-height: 38rpx;
		background: linear-gradient(to left, #FB2C1A 0, #FF2A46 100%);
	}


	.search-pop .search-tab {
		/* #ifdef APP-PLUS */
		margin: 50rpx 0 20rpx;
		/* #endif */
		/* #ifndef APP-PLUS */
		margin: 10rpx 0 20rpx;
		/* #endif */
		color: #fff;
		font-size: 32rpx;
		text-align: center;
	}

	.search-pop .search-tab .my-sub-src {
		margin: 0 auto 0 40rpx;
		display: inline-block;
		color: #fff;
		line-height: 60rpx;
		margin-bottom: 20rpx !important;
	}

	.search-pop .search-tab .my-sub-src:nth-child(1) {
		margin-left: 0px !important;
	}

	// .main-title .search-tab .cur {
	// 	opacity: 1;
	// 	border-bottom: 2rpx solid #fff;
	// }

	// .main-title .search-tab .close-src {
	// 	position: absolute;
	// 	left: 20rpx;
	// 	display: block;
	// 	float: left;
	// 	color: #ffffff;
	// 	margin-top: 10rpx;
	// }

	// .main-title .search-tab .image-src {
	// 	position: fixed;
	// 	left: 680rpx;
	// 	display: block;
	// 	float: right;
	// 	color: #ffffff;
	// }

	// .main-title .search-tab .close-src .iconfont {
	// 	font-size: 40rpx;
	// }

	// .main-title .search {
	// 	background-color: #F5F5F5;
	// 	border-radius: 40rpx;
	// 	width: 80%;
	// 	position: relative;
	// 	padding: 0 18rpx;
	// 	height: 64rpx;
	// 	line-height: 64rpx;
	// 	font-size: 26rpx;
	// 	margin-top: 20rpx;
	// 	/* #ifdef APP-PLUS */
	// 	margin-top: 50rpx;
	// 	/* #endif */
	// }

	// .search_submit {
	// 	width: 25%;
	// 	height: 64rpx;
	// 	background: #ffb925;
	// 	color: #fff;
	// 	float: right;
	// 	margin-top: -64rpx;
	// 	position: relative;
	// 	border-radius: 32rpx;
	// 	margin-right: -32rpx;
	// 	z-index: 30;
	// }

	// .clear {
	// 	width: 70rpx;
	// 	background: white;
	// 	color: crimson;
	// 	position: absolute;
	// 	z-index: 999;
	// 	font-size: 32rpx;
	// 	/* height: 56rpx; */
	// 	margin-left: 120rpx;
	// 	margin-top: -64rpx;
	// }

	// .main-title .search input {
	// 	border: none;
	// 	outline: 0;
	// 	height: 64rpx;
	// 	font-size: 26rpx;
	// 	line-height: 60rpx;
	// 	background: #fff;
	// 	color: #666;
	// 	border-radius: 10rpx;
	// 	padding: 0 0 0 10rpx;
	// 	text-align: left;
	// }

	// .main-title .search input.search_area {
	// 	background-color: transparent;
	// 	position: relative;
	// 	z-index: 99;
	// 	width: 80%;
	// 	color: #333;
	// 	font-size: 28rpx;
	// }

	.tui-tabs {
		flex: 1;
		flex-direction: column;
		overflow: hidden;
		background-color: #ffffff;
		/* #ifdef MP-ALIPAY || MP-BAIDU */
		height: 100vh;
		/* #endif */
		padding-top: 80rpx;
		/* #ifdef APP-PLUS */
		padding-top: 160rpx;
		/* #endif */
	}

	.tui-scroll-h {
		// width: 750rpx;
		width: 95%;
		height: 80rpx;
		background-color: #ffffff;
		flex-direction: row;
		/* #ifndef APP-PLUS */
		white-space: nowrap;
		/* #endif */
		/* #ifdef APP-PLUS */
		position: fixed;
		top: 44px;
		left: 0;
		margin-top: 60rpx;
		z-index: 999;
		/* #endif */
		/* #ifdef H5 */
		position: fixed;
		top: 44px;
		left: 0;
		margin-top: 40rpx;
		z-index: 999;
		/* #endif */
		/* #ifdef MP-WEIXIN */
		position: fixed;
		top: 120rpx;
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
	}

	.tui-tab-item-title {
		color: #555;
		font-size: 30rpx;
		height: 80rpx;
		line-height: 80rpx;
		flex-wrap: nowrap;
		/* #ifndef APP-PLUS */
		white-space: nowrap;
		/* #endif */
	}

	.tui-tab-item-title-active {
		color: #101010;
		font-size: 32rpx;
		font-weight: bold;
		border-bottom-width: 6rpx;
		text-align: center;
	}

	.main-title {
		border-bottom-color: transparent;
		/* border-bottom-color: 1px solid lightblue;  */
		padding: 8px 10px;
		position: fixed;
		top: 0;
		left: 0;
		width: 100%;
		z-index: 120;
		display: block;
		box-sizing: border-box;
		background: #ffffff;
	}

	.search-pop .search-tab {
		margin: 5px 0 10px;
		color: #fff;
		font-size: 15px;
		text-align: center;
		/* #ifdef APP-PLUS */
		padding-top: var(--status-bar-height);
		/* #endif */
	}

	.search_wrap {
		display: flex;
		justify-content: space-around;
		align-items: center;
	}

	.search_wraps {
		width: 686rpx;
		height: 70rpx;
		border-radius: 10rpx;
		padding: 0rpx 10rpx;
		background: #F5F5F5;
		display: flex;
		justify-content: flex-start;
		align-items: center;
		text-align: left !important;
	}

	.search_wraps>icon {
		margin-left: 30rpx;
		margin-right: 10rpx;
	}

	.search_wraps>input {
		width: 432rpx;
		color: #CCCCCC;
		overflow: hidden;
		text-overflow: ellipsis;
	}

	.search_txt {

		font-size: 28rpx;
		font-family: PingFang SC;
		font-weight: bold;
		color: #1F1E24;
	}

	.header-imgsuo {
		width: 36rpx;
		height: 34rpx;
		margin-right: 10rpx;
		align-items: center;
		display: block;
	}

	.goods-price-row {
		width: 100%;
		display: flex;
		align-items: baseline;
		padding: 4rpx 0 12rpx;
	}

	.goods-price-main {
		font-size: 38rpx;
		color: #000;
		font-weight: 600;
		line-height: 1.1;
		flex-shrink: 0;
	}

	.goods-price-symbol {
		font-size: 24rpx;
		margin-right: 2rpx;
	}

	.goods-sales {
		flex: 1;
		margin-left: 12rpx;
		font-size: 22rpx;
		color: #999999;
		line-height: 1.2;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}
</style>
