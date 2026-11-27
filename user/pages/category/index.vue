<template>
	<view>
		<view class="header_box">
			<view class="index_banner">
				<swiper class="swiper-container" :autoplay="true" :interval="4000" :circular="true"
					:indicator-dots="false" indicator-active-color="#e10a07" indicator-color="#cccccc">
					<swiper-item class="swiper-wrapper" style="" v-for="(item, index3) in bannerList" :key="index3"
						@tap='toNavList(item.linkUrl)'>
						<image v-if="item.imgUrl" lazy-load='true' fade-show='true' :src="item.imgUrl"
							class="banner_image" mode="aspectFill"></image>
					</swiper-item>
				</swiper>
			</view>
			<view class="content-div ">
				<view class="icon_header" @tap='goSearch'>
					<u-icon name="search" color="#333333" size="28"></u-icon>
					<view style="color:#CCCCCC ;font-size: 24rpx;">输入关键字搜索商品</view>
				</view>
			</view>
		</view>
		<view class="category-list">
			<!-- 左侧分类导航 -->
			<scroll-view scroll-y="true" class="left" :style="{height: ScrollHeight + 'px'}">
				<view class="row" v-for="(category, index) in categoryList" :key="index"
					:class="[index == showCategoryIndex ? 'on' : '']" @click="showCategory(index,category)">
					<view class="text">
						<view class="block"></view>
						{{ category.name }}
					</view>
				</view>
			</scroll-view>
			<!-- 右侧子导航 -->
			<scroll-view scroll-y="true" class="right" lower-threshold="30" @scrolltolower="scrollLower"
				:style="{height: ScrollHeight + 'px'}">
				<view class="category">
					<view class="list" style="padding-bottom: 300rpx;" v-if="categoryThree.length > 0">
						<view class="box" v-for="(item, i1) in categoryThree" :key="i1" @tap='goDetail(item.id)'>
							<view class="box_img">
								<image :src="item.coverImg" lazy-load="true" fade-show="true"></image>
							</view>
							<view class="text">
								<view class="cate_name">{{ item.title }}</view>
								<view class="cate_num">已售{{item.sales}}</view>
								<view class="cate_box">
									<view class="cate_price">
										<view style="font-size: 38rpx;color: #000;font-weight: 600;"
											v-if="isAgency == 1">
											<text style="font-size: 24rpx;margin-right: 4rpx;">¥</text>
											{{item.agencyPrice ? item.agencyPrice : 0}}
										</view>
										<view style="font-size: 38rpx;color: #000;font-weight: 600;"
											v-else-if="relation && isAgency == 0">
											<text style="font-size: 24rpx;margin-right: 4rpx;">¥</text>
											{{item.memberPrice}}
										</view>
										<view style="font-size: 38rpx;color: #000;font-weight: 600;" v-else>
											<text style="font-size: 24rpx;margin-right: 4rpx;">¥</text>
											{{item.price}}
										</view>
									</view>
									<!-- v-if="item.isExpress == 1" -->
									<view class="cate_img" v-if="item.isExpress == 1" @click.stop='goShopCart(item)'>
										<image class="cate_img" src="/static/img/index/add.png">
										</image>
									</view>
								</view>
							</view>
						</view>
					</view>
					<view v-else>
						<image :style="{marginTop: footViewHeight + 'px'}"
							src="https://manghe.xianmaxiong.com/file/uploadPath/2023/01/30/1a8dd36213106a02e0b0c1239e651aae.png"
							mode="aspectFit"></image>
						<view style="width: 100%;text-align: center;color: #999;"
							:style="{marginTop: footViewHeight + 'px'}">
							暂无数据
						</view>
					</view>
				</view>
			</scroll-view>
		</view>

		<view class="leftTop">
			<!-- #ifdef MP-WEIXIN -->
			<view>
				<button open-type="contact" style="background: none;border: none;font-size: 28rpx;line-height: 40rpx;">
					<image src="/static/img/index/kefu.png" style="width: 106rpx;height:106rpx;"></image>
				</button>
			</view>
			<!-- #endif -->
			<!-- #ifndef MP-WEIXIN -->
			<view class="text-center" @tap='goMaiJia()'>
				<image src="/static/img/index/kefu.png" style="width: 106rpx;height:106rpx;"></image>
			</view>
			<!-- #endif -->
			<view class="text-center margin-top" @tap='shareUser()'>
				<image src="/static/img/index/share.png" style="width: 106rpx;height:106rpx;"></image>
			</view>
		</view>

		<uni-popup ref="popus" type="bottom">
			<view
				style="width: 100%;height: max-content;background: #FFFFFF;border-top-left-radius: 20rpx;border-top-right-radius: 20rpx;padding: 40rpx;">
				<view class="text-right" @click="closeGuige()">
					<image
						src="https://dangao.xianmaxiong.com/file/uploadPath/2022/08/26/00fb59771380b12da851f21689338200.png"
						style="width: 35rpx;height:35rpx;"></image>
				</view>
				<view style="display: flex;">
					<image :src="attrValuecoverImg" style="width: 180rpx;height: 180rpx;border-radius:8rpx"></image>
					<view style="margin-left: 20rpx;width: 70%;">
						<view class="pop_name">{{shangpin.title}}</view>
						<view style="display: flex;">
							<template v-if="stocksprice === ''">
								<view style="font-size: 28rpx;color: #FF4733;" v-if="isAgency == 1">¥
									{{shangpin.agencyPrice ? shangpin.agencyPrice : 0}}
								</view>
								<view style="font-size: 28rpx;color: #FF4733;" v-else-if="relation">¥
									{{shangpin.memberPrice}}
								</view>
								<view style="font-size: 28rpx;color: #FF4733;" v-else>¥
									{{shangpin.price}}
								</view>
							</template>
							<view style="font-size: 28rpx;color: #FF4733;" v-else>¥ {{stocksprice}}</view>

							<view v-if="shows" style="margin-left: 20rpx;font-size: 24rpx;color: #333333;">库存：{{stocks}}
							</view>
						</view>
						<view v-if="skuName==''" style="font-size: 28rpx;color: #333333;margin-top: 10rpx;">请选择产品类型
						</view>
						<view v-else style="font-size: 28rpx;color: #333333;margin-top: 10rpx;">{{skuName}}</view>
					</view>
				</view>

				<scroll-view style="width: 750rpx;height: 400rpx;background-color: #ffffff;margin-top:30rpx"
					scroll-y="true">
					<view v-for="(item,index) in attrValue" :key='index'>
						<view style="margin-top: 50rpx;font-size: 32rpx;color: #000000;">{{item.value}}</view>
						<view style="display: flex;flex-wrap: wrap;flex-wrap: wrap;">
							<view style="display: flex;flex-wrap: wrap;" v-for="(name,ind) in item.detail" :key="ind"
								@tap='checkState(name,index,ind,item)'>
								<view class="active" :class="[name.isSelected? 'active_on' : '']">
									{{name.name}}
								</view>
							</view>
						</view>
					</view>
				</scroll-view>

				<view style="display: flex;" v-if='ordersList.isExpress == 1'>
					<view style="margin-top: 50rpx;font-size: 32rpx;color: #000000;width: 80%;">数量</view>
					<view
						style="width:200rpx;height: 60rpx;display: flex;margin-top: 30rpx;border-radius: 5rpx;border:1px solid #000000">
						<view
							style="border-right:1px solid #000000;width: 70rpx;color: #999999;text-align: center;padding-top: 15rpx;"
							@click="jian">-</view>
						<view
							style="width: 80rpx;text-align: center;font-size: 24rpx;color: #333333;padding-top: 15rpx;">
							{{number}}
						</view>
						<view
							style="border-left:1px solid #000000;width: 70rpx;color: #999999;text-align: center;padding-top: 15rpx"
							@click="jia">+</view>
					</view>
				</view>
				<view class="flex margin-top">
					<view class="margin-lr-sm" @tap='shopCartShare(1)'
						style=" width: 320rpx; text-align: center;height:75rpx;line-height: 75rpx;border: 1rpx solid #1A1A1A;border-radius: 4px;">
						加入购物车</view>
					<view class="getTbk"
						style=" width: 320rpx;background:#FE580D; text-align: center;height: 75rpx;line-height: 75rpx;color:#fff;border-radius: 4px;"
						@tap="shopCartShare(2)">立即购买</view>
				</view>
				<!-- <button style="background: #222222;color: #FFFFFF;margin-top: 50rpx;line-height: 100rpx;"
					@tap="shopCartShare('quan')">{{ShopCartOrMoney}}
				</button> -->
			</view>
		</uni-popup>
	</view>
</template>
<script>
	import uniPopup from '@/components/uni-popup/uni-popup.vue';
	export default {
		data() {
			return {
				isAgency: 0,
				footViewHeight: 0,
				ScrollHeight: 0,
				show: false,
				showCategoryIndex: 0,
				headerPosition: 'fixed',
				categoryList: [],
				showboxTwo: 0,
				categoryThree: [],
				show: false,
				attrValuecoverImg: '',
				CheckattrValue: false,
				className: '',
				childrenId: 0,
				ordersList: {},
				ShopCartOrMoney: '立即购买',
				numberMoney1: 0,
				buyDes: '口令购买',
				shengji: '',
				attrValue: [],
				attrValue1: [],
				ordersId: 0,
				number: 1,
				Maxnumber: -1,
				shangpin: {},
				checkString: '',
				attrtype: 0,
				checkStateList: [],
				groupPinkId: '',
				stocks: '',
				shows: false,
				stocksprice: '',
				price: '',
				page: 0,
				skuName: '',
				relation: false,
				bannerList: [],
			};
		},
		components: {
			uniPopup
		},
		onPageScroll(e) {
			//兼容iOS端下拉时顶部漂移
			if (e.scrollTop >= 0) {
				this.headerPosition = 'fixed';
			} else {
				this.headerPosition = 'absolute';
			}
		},
		onLoad() {
			uni.getSystemInfo({
				success: (res) => {
					let height = res.windowHeight - uni.upx2px(100) // 视口高度-顶部导航高度
					// console.log('height___:' + height)
					this.ScrollHeight = height - 20 // A容器的高度
				}
			});
			this.getBannerList()
			// const query = uni.createSelectorQuery().in(this)
			// query
			// 	.select('#category_box2')
			// 	.boundingClientRect(data => {
			// 		console.log(data.height)
			// 	})
			// 	.exec();

			// const that = this
			// let view = uni.createSelectorQuery().select(".category_box2")
			// view.boundingClientRect(function(data) {
			// 	//获取固定尾部的高度 = data.height
			// 	console.log("data.height________" + data.height)
			// 	that.footViewHeight = data.height + 5
			// }).exec();
			this.getCategoryList();

		},
		onShow() {
			this.isAgency = this.$queue.getData("isAgency");
			let relation_id = this.$queue.getData('relation_id');
			if (relation_id) {
				let memer = this.$queue.getData('memer');
				if (memer && memer > 0) {
					this.relation = true;
				} else {
					this.relation = false;
				}
			} else {
				this.relation = false;
			}
		},
		methods: {
			goMaiJia() {
				this.$queue.Changekefu();
			},
			/**
			 * @param {Object} url
			 */
			toNavList: function(url) {
				const rawUrl = (url || '').trim();
				const isInternalPath = /^(\/)?(pages|pagesA|package|zysc|member|public|categray)\//.test(rawUrl);
				const targetUrl = isInternalPath && rawUrl.charAt(0) !== '/' ? '/' + rawUrl : rawUrl;
				let token = this.$queue.getData('token');
				if (token) {
					if (isInternalPath) {
						uni.navigateTo({
							url: targetUrl
						});
					} else {
						//#ifndef H5
						uni.navigateTo({
							url: '/member/webview?url=' + targetUrl
						});
						//#endif
						//#ifdef H5
						if (targetUrl.indexOf('http://') !== -1 || targetUrl.indexOf('https://') !== -1) {
							window.location.href = targetUrl;
						} else {
							window.location.href = 'https://' + targetUrl;

						}
						//#endif
					}
				} else {
					this.goLoginInfo();
				}
			},
			getBannerList() {
				this.$Request.getT('/advert/list?type=2').then(res => {
					if (res.status === 0) {
						this.bannerList = [];
						res.data.forEach(d => {
							this.bannerList.push(d)
						});
					}
				});


			},
			getCategoryList() {
				this.$queue.showLoading('加载中...');
				this.$Request.getT('/goodsType/list').then(res => {
					if (res.status === 0) {
						this.categoryList = [];
						res.data.forEach(d => {
							this.categoryList.push(d);
						});
						this.childrenId = res.data[0].id;
						this.showboxTwo_();
						// if (res.data[0].children) {
						// 	this.childrenId = res.data[0].children[0].id;
						// 	this.showboxTwo_();
						// }
					}
					uni.hideLoading();
				});
			},
			goSearch() {
				uni.navigateTo({
					url: '/pagesA/homeSearch/index'
				});
			},
			goDetail(id) {
				uni.navigateTo({
					url: '/zysc/index/commoditydetail?ordersId=' + id
				});
			},
			checkSelect(index, id) {
				this.page = 0;
				this.showboxTwo = index;
				this.childrenId = id;
				this.showboxTwo_();
			},
			//分类切换显示
			showCategory(index, row) {
				this.showCategoryIndex = index;
				this.categoryThree = []
				this.page = 0;
				this.showboxTwo = 0;
				this.childrenId = row.id;
				this.showboxTwo_()
			},
			showboxTwo_(type) {
				if (this.page == 0) {
					this.footViewHeight = 0;
				}
				// setTimeout(d => {
				// 	const that = this
				// 	let view = uni.createSelectorQuery().select(".category_box2")
				// 	view.boundingClientRect(function(data) {
				// 		//获取固定尾部的高度 = data.height
				// 		console.log("data.height________" + data.height)
				// 		that.footViewHeight = data.height + 10
				// 	}).exec();
				// }, 200);
				this.$queue.showLoading('加载中...')
				this.$Request.getT('/goods/userList?page=' + this.page + '&size=10&type=' + this.childrenId +
					'&title=&sort=createAt').then(
					res => {
						if (res.status == 0) {
							if (this.page == 0 || res.status) {
								this.categoryThree = [];
							}
							res.data.content.forEach(d => {
								this.categoryThree.push(d);
							});
						}
						uni.hideLoading();
						if (type === 'Refresh') {
							uni.stopPullDownRefresh();
						}
					});
			},
			toCategory(id, name) {
				uni.navigateTo({
					url: '/categray/search?cid=' + id + '&name=' + name
				});
			},
			/**
			 * 统一跳转接口,拦截未登录路由
			 * navigator标签现在默认没有转场动画，所以用view
			 */
			navToLogin(url) {
				let token = this.$queue.getData('token');
				let mobile = this.$queue.getData('mobile');
				let userId = this.$queue.getData('userId');
				if (token) {
					this.$Request.getT('/user/' + userId).then(res => {
						if (res.status === 0 && res.data.phone) {
							uni.navigateTo({
								url
							});
						} else {
							uni.navigateTo({
							url: '/public/mobile'
							});
						}
					});
				} else {
					this.goLoginInfo();
				}
			},
			//统一登录跳转
			goLoginInfo() {
				uni.navigateTo({
					url: '/member/register'
				});
			},
			shareUser() {
				let userId = this.$queue.getData('userId');
				if (userId) {
					uni.navigateTo({
						url: '/member/yao'
					})
				} else {
					this.goLoginInfo();
				}

			},
			// 加入购物车
			goShopCart(row) {
				this.stocks = ''
				this.shows = false
				this.skuName = ''
				this.stocksprice = ''
				this.price = ''
				this.number = 1
				this.attrValue = []
				this.attrValue1 = []
				this.checkStateList = []
				this.ordersList = row
				this.shangpin = row
				console.log(row)
				let relation_id = this.$queue.getData('relation_id');
				if (relation_id) {
					let memer = this.$queue.getData('memer');
					if (memer && memer > 0) {
						this.relation = true;
					} else {
						this.relation = false;
					}
				} else {
					this.relation = false;
				}
				console.log(this.relation)

				if (this.shangpin.attr && this.shangpin.attr[0]) {
					this.attrValue = this.shangpin.attr[0].attrValue
					this.attrValuecoverImg = this.shangpin.coverImg;
					this.attrValue.forEach(res => {
						let data = {
							name: ''
						}
						this.checkStateList.push(data);
						var str = typeof res.detail;
						if (str == 'string') {
							let detail = [];
							res.detail.split(',').forEach(d => {
								detail.push({
									name: d,
									isSelected: false
								});
							});
							res.detail = detail;
						} else if (Array.isArray(res.detail)) {
							res.detail.forEach(d => {
								d.isSelected = false
							});
						}
					})
				}


				let token = this.$queue.getData('token');
				if (token) {
					// console.log('row.attr.length', row.attr)
					if (row.attr && row.attr.length == 0) {
						this.ShopCartOrMoney = '加入购物车';
						this.shopCartShare('quan');
					} else {
						this.ShopCartOrMoney = '加入购物车';
						this.$refs.popus.open();
					}

				} else {
					uni.showToast({
						title: '请先登录',
						icon: 'none'
					})
					this.loginS();
				}
			},

			// 点击选取规格
			checkState(name, index, ind, row) {

				this.attrValue[index].goodsId = index
				// console.log(this.attrValue[index].goodsId,'111',index)
				// this.attrValue[index].attrId = ind
				this.attrValue[index].detail.forEach(item => {
					item.isSelected = false
				})
				this.attrValue[index].detail[ind].isSelected = true
				// console.log(name.name, '````', index, ind, this.attrValue1)

				if (this.attrValue1.length == 0) {
					this.attrValue1.push(name.name)
				} else {
					if (this.attrValue1.length >= this.attrValue.length) {
						this.attrValue1.splice(index, 1, name.name)
					} else {
						this.attrValue1.splice(index, 0, name.name)
					}
					// 判断规格是否选完
					var attrValues = this.attrValue1.toString()


				}
				// console.log(this.attrValue1, 'this.arr', this.attrValue.length)
				// 
				// 循环规格
				console.log(1111122)
				for (var i in this.ordersList.sku) {
					console.log(this.attrValue1.toString(), 1111, name.name, '````', this.ordersList.sku[i].detailJson)
					// 判断选中的规格
					if (this.attrValue1.toString() == this.ordersList.sku[i].detailJson) {
						console.log(2222)
						// 判断库存
						// if (this.ordersList.sku[i].stock >= 0) {
						this.stocks = this.ordersList.sku[i].stock
						this.attrValuecoverImg = this.ordersList.sku[i].skuImg;
						var money = '';
						if (this.relation) {
							money = this.ordersList.sku[i].memberPrice;
						} else {
							money = this.ordersList.sku[i].skuPrice;
						}
						this.price = money
						this.stocksprice = money
						this.number = 1
						this.shows = true
						this.skuName = this.ordersList.sku[i].detailJson
						// }
					}
				}
			},
			closeGuige() {
				this.$refs.popus.close();
			},
			// 点击按钮加入购物车
			shopCartShare: function(type) {
				let token = this.$queue.getData('token');
				let userId = this.$queue.getData('userId');
				if (token) {
					if (this.ordersList.attr.length > 0) {
						if (this.attrValue1.length < this.attrValue.length) {
							this.$queue.showToast('请选择正确的商品规格');
							return;
						} else if (this.stocks == 0) {
							this.$queue.showToast('库存不足无法加入购物车');
							return;
						}

						this.hindPopus();
						var attrValues = this.attrValue1.toString()
						// console.log(this.attrValue1.toString())
						var skuIds = ''
						var money = '';
						if (this.relation) {
							money = this.price;
						} else {
							money = this.memberPrice;
						}
						for (var i in this.ordersList.sku) {
							if (this.attrValue1 == this.ordersList.sku[i].detailJson) {
								skuIds = this.ordersList.sku[i].id
								if (this.relation) {
									money = this.ordersList.sku[i].memberPrice
								} else {
									money = this.ordersList.sku[i].skuPrice
								}
							}
						}

						if (type == 2) {

							// url: '../member/order?id=' + this.ordersId + '&userByinvitationId=' +
							// 	this.userByinvitationId +
							// 	'&numberMoney=' + this.numberMoney1 + '&checkString=' + this
							// 	.checkString + '&number=' + this.number +
							// 	'&money=' + this.numberMoney + '&skuId=' + this.skuId +
							// 	'&attrValuecoverImg=' + this.attrValuecoverImg + '&title=' + this
							// 	.ordersList.title

							let stocksprice = money;
							if (this.number > 1) {
								stocksprice = this.stocksprice;
							}

							uni.navigateTo({
								url: '/zysc/member/order?id=' + this.ordersList.id +
									'&numberMoney=' + money +
									'&checkString=' + this
									.attrValue1 + '&number=' + this.number +
									'&money=' + stocksprice + '&skuId=' + skuIds
							});
						} else {
							let _this = this;
							let data = {
								userId: userId,
								skuId: skuIds,
								goodsId: _this.ordersList.id,

								number: _this.number
							}
							_this.$Request.postJson('/selfCart/save', data).then(
								res => {
									console.log('1111resres', res)
									if (res.status === 0) {
										_this.$queue.showToast('加入购物车成功');
									}
								});
						}
					} else {
						if (this.ordersList.sku[0].stock < 1) {
							this.$queue.showToast('库存不足，请稍后在来购买吧！');
							return;
						}

						if (type == 2) {
							var money = '';
							if (this.relation) {
								money = this.ordersList.sku[0].memberPrice;
							} else {
								money = this.ordersList.sku[0].skuPrice;
							}
							uni.navigateTo({
							url: '/zysc/member/order?id=' + this.ordersList.sku[0].id + '&money=' +
									money + '&maxNumber=' + this.number

							});
						} else {
							let _this = this;
							let data = {
								userId: userId,
								skuId: _this.ordersList.sku[0].id,
								// goodsId: _this.ordersId,
								goodsId: _this.ordersList.id,
								number: _this.number
							}
							// console.log(_this.ordersList.sku[0].id)
							_this.$Request.postJson('/selfCart/save', data).then(
								res => {
									if (res.status === 0) {
										_this.$queue.showToast('加入购物车成功');
									}
								});
						}
					}
				} else {
					this.loginS();
				}
			},
			jian() {
				// 判断库存数量是否大于1，数量大于1时 可以减
				if (this.stocks > 0) {
					if (this.number != 1) {
						let number = this.number - 1
						this.number = number
						this.stocksprice = parseFloat(this.stocksprice - this.price).toFixed(2);
						console.log(this.stocksprice)
					}
				} else {
					this.$queue.showToast('请先选择正确的商品规格');
				}
			},
			jia() {
				if (this.stocks > 0) {
					let number = this.number + 1
					if (number <= this.stocks) {
						this.number = number
						this.stocksprice = parseFloat(this.price * number).toFixed(2);
					} else {
						this.$queue.showToast('商品只能买这么多了');
					}
				} else {
					this.$queue.showToast('请先选择正确的商品规格');
				}
			},
			hindPopus() {
				this.$refs.popus.close();
				this.groupPinkId = '';
			},
			loginS() {
				this.$queue.setData('href', '/zysc/index/commoditydetail?ordersId=' + this.ordersId);
				uni.navigateTo({
					url: '/member/register'
				});
			},
			scrollLower() {
				this.page = this.page + 1;
				this.showboxTwo_()
			},
		},
		onReachBottom: function() {
			this.page = this.page + 1;
			this.showboxTwo_()
		},
		onPullDownRefresh: function() {
			this.page = 0;
			this.showboxTwo_('Refresh')
		},
	};
</script>


<style lang="scss">
	page {
		background: #FFFFFF;
	}

	.header_box {
		width: 100%;
		// height: 120rpx;

		background: #FFFFFF;
		position: fixed;
		top: 0;
		left: 0;
		right: 0;
		z-index: 999;
		// position: fixed;
		// top: 0;
		// left: 0;
		// right: 0;
		// z-index: 99;
	}

	.content-div {
		display: flex;
		justify-content: space-between;
		background: #FFFFFF;
		/* #ifdef APP-PLUS */
		height: 130rpx;
		margin-top: -20rpx;
		// padding-top: 70rpx;
		/* #endif  */
		width: 95%;
		margin: 0 auto;
		/* #ifdef MP-WEIXIN */
		padding-top: 0rpx;
		height: 120rpx;
		/* #endif  */
	}

	.icon-headerI {
		font-size: 28rpx;
		color: #999999;
		width: 100%;
		letter-spacing: 1rpx;
	}

	.icon_header {
		width: 85%;
		display: flex;
		height: 85rpx;
		align-items: center;
		line-height: 40rpx;
		padding: 10rpx 20rpx;
		background-color: #F7F7F7;
		border-radius: 10rpx;
		margin-top: 14rpx;
	}

	.icon_header {
		width: 98%;
		display: flex;
		height: 80rpx;
		align-items: center;
		justify-content: center;
		padding: 10rpx 20rpx;
		background: #F7F7F7;
		border: 3rpx solid #1A1A1A;
		border-radius: 40rpx;
		margin-top: 20rpx;
	}

	.user_message {
		width: 60rpx;
		height: 50rpx;
		margin: 30rpx 20rpx 0rpx 10rpx;
	}

	.status {
		width: 100%;
		height: 0;
		position: fixed;
		z-index: 10;
		background-color: #fff;
		top: 0;
		/*  #ifdef  APP-PLUS  */
		height: var(--status-bar-height); //覆盖样式
		/*  #endif  */
	}

	button::after {
		border: none;
	}

	.leftTop {
		position: fixed;
		/* #ifdef MP-WEIXIN */
		right: 0rpx;
		/* #endif */
		/* #ifndef MP-WEIXIN */
		right: 20rpx;
		/* #endif */
		/* #ifdef MP-WEIXIN */
		bottom: 20rpx;
		/* #endif */
		/* #ifndef MP-WEIXIN */
		bottom: 200rpx;
		/* #endif */
		z-index: 900;
	}

	.category-list {
		width: 100%;
		/* #ifdef H5 */
		margin-top: 280rpx;
		/* #endif */
		/* #ifndef H5 */
		margin-top: 355rpx;
		/* #endif */
		display: flex;

		.left,
		.right {
			height: 1000rpx;
			top: 188rpx;
			bottom: 0rpx;

		}

		.left {
			// position: fixed;
			width: 24%;
			/* #ifndef H5 */
			top: 120rpx;
			/* #endif */
			/* #ifdef H5 */
			top: 120rpx;
			/* #endif */
			/* #ifdef APP-PLUS */
			top: 130rpx;
			/* #endif  */
			left: 0rpx;
			background-color: #FFFFFF;
			border-top: 2rpx solid #F2F2F7;
			border-right: 2rpx solid #F2F2F7;

			.row {
				width: 100%;
				height: 90rpx;
				display: flex;
				align-items: center;

				.text {
					width: 100%;
					position: relative;
					font-size: 28rpx;
					display: flex;
					justify-content: center;
					text-overflow: ellipsis;
					overflow: hidden;
					white-space: nowrap;

					.block {
						position: absolute;
						width: 0rpx;
						left: 0;
					}
				}

				&.on {
					// height: 60rpx;
					background-color: #F7F7F7;
					color: #000;
					/* border-radius: 70rpx; */

					.text {
						font-size: 28rpx;

						.block {
							width: 8rpx;
							height: 100rpx;
							top: -72%;
						}
					}
				}
			}
		}

		.right {
			// padding-left: 20rpx;
			width: 72%;
			left: 24%;
			background-color: #FFFFFF;
			// border-radius: 30rpx;
			// border-right: 2rpx solid #F2F2F7;

			.category {
				width: 100%;

				.banner {
					width: 100%;
					height: 24.262vw;
					border-radius: 10rpx;
					overflow: hidden;
					box-shadow: 0rpx 5rpx 20rpx rgba(0, 0, 0, 0.3);

					image {
						width: 100%;
						height: 24.262vw;
					}
				}

				.list {
					width: 100%;
					display: flex;
					flex-wrap: wrap;

					.box {
						width: 100%;
						// margin-bottom: 30rpx;
						display: flex;
						// border: 2rpx solid #F2F2F7;
						border-bottom: 2rpx solid #F2F2F7;
						padding: 20rpx;

						image {
							width: 100%;
							height: 100%;
							border-radius: 4px;
						}

						.box_img {
							flex: 1;
						}

						.text {
							flex: 2;
							// width: 100%;
							text-align: inherit;
							text-overflow: ellipsis;
							overflow: hidden;
							// white-space: nowrap;
							// background: #F2F2F7;
							border-top-right-radius: 10rpx;
							border-bottom-right-radius: 10rpx;

							.cate_name {
								font-size: 27rpx;
								padding: 15rpx 0rpx 0rpx 20rpx;
								font-weight: 600;
								overflow: hidden;
								text-overflow: ellipsis;
								display: -webkit-box;
								-webkit-box-orient: vertical;
								-webkit-line-clamp: 1;
							}

							.cate_num {
								color: #CCCCCC;
								font-size: 24rpx;
								margin-left: 20rpx;
								margin-top: 25rpx;
							}

							.cate_box {
								width: 90%;
								display: flex;
								height: 60rpx;
								align-items: center;
								justify-content: space-between;
								margin: 0 auto;
								margin-top: 10rpx;
							}
						}
					}
				}
			}
		}
	}

	.pop_name {}



	.cate_price {
		font-size: 24rpx;
		font-weight: 700;
	}

	.cate_price text {
		font-size: 31rpx;
		font-weight: 600;
	}

	.cate_img {
		width: 50rpx;
		height: 50rpx;
		// background: #FF3333;
		// color: #ffffff;
		// border-radius: 43rpx;
		// padding: 0rpx 12rpx;
		// font-size: 35rpx;
	}

	.category_box2 text {
		color: #333333;
		background: #F0F1F5;
		padding: 10rpx 15rpx;
		border-radius: 5rpx;
		margin: 0rpx 15rpx 10rpx 15rpx;
		display: inline-block;
	}

	.category_box2 .act {
		background: #F7F7F7;
		color: #000;
	}

	.active_on {
		background: #F6F6F6;
		text-align: center;
		border-radius: 8rpx;
		line-height: 70rpx;
		margin: 20rpx 0rpx 0rpx 10rpx;
		border: 1rpx solid #0F0F0F;
		padding: 0rpx 20rpx;
	}

	.active {
		background: #F6F6F6;
		text-align: center;
		border-radius: 8rpx;
		line-height: 70rpx;
		margin: 20rpx 0rpx 0rpx 10rpx;
		padding: 0rpx 20rpx;
	}

	.index_banner {
		background: #FFFFFF;
		background-size: 100% 80%;
		background-repeat: no-repeat;

	}

	.swiper-container {
		height: 235rpx;
		border-radius: 4rpx;
		transform: translateY(0);
		overflow: hidden;
		overflow: hidden !important;
		/* 兼容IOS，否则在swiper组件内的布局都不受border-radius和overflow的约束 */
		transform: translateY(0) !important;
	}

	.banner_image {
		width: 100%;
		height: 235rpx;
		overflow: hidden;
		border-radius: 4rpx;
	}
</style>
