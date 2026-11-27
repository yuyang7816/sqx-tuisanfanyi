<template>
	<view class="s-page-wrapper">
		<view class="search-pop">
			<view class="main-title">
				<view class="search-tab search_wrap">
					<view class="close-src" @tap="navigateBack"><text class="iconfont icon-zuojiantou"></text></view>
					<view class="search_wraps">
						<u-icon name="search" color="#333333" size="28"></u-icon>
						<input type="text" maxlength="-1" :value="keywords" @confirm="submitSearch"
							:placeholder="placeholder" class="search_area" style="color: #555555;"
							@input="searchInput" />
					</view>
					<!-- <view class="search_txt" @tap="submitSearch">搜索</view> -->
				</view>
			</view>
		</view>

		<view class="search-cat">
			<!-- 流程 -->
			<view v-if="recentKeyword.length > 0">
				<view class="search-cat-tit">
					<view class="up-menu align-center justify-between" style="font-size: 32rpx;">
						<view style="margin-right: 70%;color: #333333;font-size: 28rpx;font-family: PingFang SC;font-weight: bold;">搜索历史</view>
						<view @tap="deleteKeyword" class="del_img"></view>
					</view>
				</view>
				<view class="src-content">
					<view class="main-src">
						<scroll-view scroll-y="true" style="height: fit-content;max-height: 300rpx;">
							<block v-for="(key, index) in recentKeyword">
								<view v-if="key&&key.keyword&&key.keyword.length > 15" class="src-item " style="white-space: nowrap;text-overflow: ellipsis;overflow: hidden;width: 100%"
								 @click="addKeyword(key.keyword)">
									{{ key.keyword }}
								</view>
								<view v-else class="src-item " style="white-space: nowrap;text-overflow: ellipsis;overflow: hidden" @click="addKeyword(key.keyword)">
									{{ key.keyword }}
								</view>
							</block>
						</scroll-view>
					</view>
				</view>
			</view>
			<swiper class="swiper" @change="swiperChange" :current="current">
				<swiper-item>
					<view>
						<view class="search-cat-tit" v-if="keywordlist.length > 0"><text class="up-menu"
								style="color: #333333;font-size: 28rpx;font-family: PingFang SC;font-weight: bold;">热门搜索</text></view>
						<view class="src-content">
							<view class="main-src">
								<view class="src-item " v-for="(key, index) in keywordlist" :key="index"
									@click="addKeywords(key)">{{ key }}</view>
							</view>
						</view>
					</view>
				</swiper-item>
			</swiper>
		</view>
	</view>
</template>

<script>
	import simpleModal from '@/components/simple-pro/customModal.vue';

	export default {
		components: {
			simpleModal
		},
		onShareAppMessage(res) {
			return {
				title: '购物先领券，一年省一半',
				path: '/pages/index/index'
			};
		},
		data() {
			return {
				placeholder: '输入关键字或粘贴宝贝标题',
				keywords: '',
				keywordlist: [],
				recentKeyword: [],
				copyTklStatus: '',
				localKeyword: 'orange-tyh-keyword',
				current: 0
			};
		},
		onShow() {
			this.recentKeyword = this.$queue.get(this.localKeyword);
			this.selectrecentKeyword();
		},
		onLoad() {},
		methods: {
			selectrecentKeyword() {
				this.$Request.getT('/common/type/290').then(res => {
					if (res.status == 0) {
						if (res.data && res.data.value) {
							this.keywordlist = res.data.value.split(',')
						}
					}
				});
			},
			clearInput() {
				this.keywords = '';
			},
			navigateBack: function() {
				uni.navigateBack();
			},
			searchInput: function(e) {
				this.keywords = e.detail.value;
			},
			deleteKeyword() {
				//清空最近搜索的关键词
				this.recentKeyword = [];
				this.$queue.remove(this.localKeyword);
			},

			submitSearch: function() {
				if (this.$queue.getSearchKeys(this.keywords) != -1) {
					uni.showToast({
						title: "输入内容带有非法关键字请重新输入",
						mask: false,
						duration: 1500,
						icon: "none"
					});
					this.keywords = '';
				} else {
					this.$queue.showLoading('搜索中...');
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
					uni.navigateTo({
						url: '/zysc/index/search?keyword=' + this.keywords
					});
					this.keywords = '';
				}

			},
			swiperChange: function(e) {
				this.current = e.detail.current;
			},
			switchTab: function(current) {
				this.current = current;
			},
			addKeywords(keywords) {
				this.keywords = keywords;
				uni.navigateTo({
					url: '/zysc/index/search?keyword=' + this.keywords
				});
				this.keywords = '';
			},
			addKeyword(keywords) {
				this.keywords = keywords;
				uni.navigateTo({
					url: '/zysc/index/search?keyword=' + this.keywords
				});
				this.keywords = '';
			}
		}
	};
</script>

<style>
	@import '../../package/static/css/index.css';
	
	.swiper {
		height: 100%;
	}

	.help-tips {
		font-size: 13px;
		color: #999;
		line-height: 26px;
		padding: 0 0 0 30px;
		margin: 0;
		width: 80%;
		text-align: left;
	}

	.help-tips.color999 {
		color: #999999;
	}

	.search-default {
		text-align: center;
		height: 150px;
		margin: auto;
	}

	.search-default image {
		display: block;
		margin: auto;
		width: 80%;
	}

	.search-cat {
		position: fixed;
		top: 0;
		bottom: 0;
		/*  */
		padding-top: 132rpx;
		/* padding-top: var(--status-bar-height); */

		width: 100%;
		height: 100%;
		padding-bottom: 11px;
		background-color: #fff;
	}

	.search-cat .search-cat-tit {
		position: relative;
		height: 10px;
		margin: 13px 3% 20px;
	}

	.search-cat .search-cat-tit .up-menu {
		display: flex;
		height: 20px;
		line-height: 20px;
		font-size: 0.9em;
		color: #999;
	}

	.src-content {
		margin: 20px 0 30px;
		width: 97%;
	}

	.main-src .src-item {
		float: left;
		border-radius: 8rpx;
		padding: 0rpx 20rpx;
		height: 60rpx;
		line-height: 60rpx;
		background-color: #F5F5F5;
		margin: 10px;
		position: relative;
		font-size: 13px;
		color: #333;
	}

	.main-title {
		/* height: 150px; */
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
	}

	.clear {
		width: 70rpx;
		background: white;
		color: crimson;
		position: absolute;
		z-index: 999;
		font-size: 18px;

		/* height: 60rpx; */
		margin-left: 98rpx;
		margin-top: -40px;
	}

	.clears {
		float: right;
		color: crimson;
		margin-left: 8px;
		z-index: 100;
	}

	.uni-input-input,
	.uni-input-placeholder {
		/* width: 93%; */
	}

	.search-pop {
		height: 132rpx;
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

	.system {
		height: 132rpx;
	}

	.search-pop .search-tab .my-sub-src {
		/* margin: 0 auto 0 20px; */
		display: inline-block;
		color: #fff;
		line-height: 30px;
		margin-bottom: 10px !important;
	}

	.search-pop .search-tab .my-sub-src:nth-child(1) {
		margin-left: 0px !important;
	}

	.main-title .search-tab .cur {
		opacity: 1;
		border-bottom: 1px solid #fff;
	}

	.main-title .search-tab .close-src {
		/* position: absolute; */
		/* left: 32rpx; */
		display: block;
		/* float: left; */
		color: #555151;
	}

	.main-title .search-tab .close-src .iconfont {
		font-size: 20px;
	}

	.main-title .search {
		background-color: #fff;
		border-radius: 20px;
		width: 78%;
		margin-left: 12%;
		position: relative;
		padding: 0 9px;
		height: 40px;
		line-height: 40px;
		font-size: 14px;
		margin-top: 10px;
		margin-bottom: 20rpx;
	}

	.uni-input-wrapper {
		width: 87% !important;
	}

	.search_submit {
		width: 25%;
		height: 40px;
		background: #ffb925;
		color: #fff;
		float: right;
		margin-top: -40px;
		position: relative;
		border-radius: 20px;
		margin-right: -20px;
		z-index: 30;
	}

	.main-title .search input {
		border: none;
		outline: 0;
		height: 40px;
		font-size: 14px;
		line-height: 40px;
		background: #fff;
		color: #666;
		border-radius: 5px;
		padding: 0 0 0 5px;
		text-align: left !important;
	}

	.main-title .search input.search_area {
		background-color: transparent;
		position: relative;
		z-index: 99;
		color: #333;
		font-size: 20rpx !important;
		text-align: left!important;
	}

	.search_wrap {
		display: flex;
		justify-content: space-around;
		align-items: center;
	}

	.search_wraps {
		width: 640rpx;
		height: 70rpx;
		border-radius: 10rpx;
		padding: 0rpx 30rpx;
		background:#F5F5F5;
		display: flex;
		justify-content: flex-start;
		align-items: center;
		text-align: left!important;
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

	.line {
		padding: 0 30rpx;
		display: flex;
		justify-content: space-between;
		align-items: center;
		font-size: 24rpx;
		font-family: PingFang SC;
		font-weight: 500;
		color: #333333;
		line-height: 36rpx;
	}

	.line>image {
		width: 50rpx;
		height: 50rpx;
	}

	.del_img {
		width: 36rpx;
		height: 36rpx;
		display: inline-block;
		background: url(../../static/img/search/del.png);
		background-size: cover;
	}
	
	.header-imgsuo {
		width: 36rpx;
		height: 34rpx;
		margin-right: 10rpx;
		align-items: center;
		display: block;
	}
</style>
