	<template>
		<view class="index-content">
			<view class="header_box">
				<view class="status-bar-fill" :style="{ height: statusBarHeight + 'px' }"></view>
				<view class="header-title-row">
					<view class="header-title">首页</view>
				</view>
				<view class="content-div">
					<view class="icon_header" @tap='goSearch'>
						<u-icon name="search" color="#333333" size="28"></u-icon>
						<input type="text" placeholder="输入关键字搜索商品" disabled class="icon-headerI"
							placeholder-style="color:#999999" />
					</view>
					<view class="header-action-wrap">
						<!-- #ifdef APP-PLUS -->
						<view class="" @tap="goSyS">
							<u-icon name="scan" color="#ffffff" size="32"></u-icon>
						</view>
						<!-- #endif -->

						<!-- #ifndef APP-PLUS -->
						<view class="" @tap="goMag">
							<u-icon name="chat" color="#ffffff" size="32"></u-icon>
						</view>
						<!-- #endif -->
					</view>
				</view>
			</view>
			<view style="">
				<image src="/static/img/index/bgImg.png"
					style="width: 750rpx;height: 300rpx;background-size: 100%;position: absolute;z-index: 0;"></image>
				<!-- <swiper class="swiper_container margin-lr " vertical="true" autoplay="true" circular="true" interval="5000"
					v-if="msgList.length>0&&xcxSelect!='否'">
					<block v-for="(item,index) in msgList" :key='index'>
						<swiper-item>
							<view class="flex align-center">
								<view class="margin-right-sm" style="width: 48rpx;height: 48rpx;">
									<image src="../../static/logo2.png"
										style="border-radius: 40rpx;width: 48rpx;height: 48rpx;">
									</image>
								</view>
								<view class="swiper_item ">
									{{item.userInfo && item.userInfo.nickName?item.userInfo.nickName:'XXX用户'}}刚刚购买了{{item.title?item.title:''}}
								</view>
							</view>
						</swiper-item>
					</block>
				</swiper> -->

				<view class="index_banner">
					<swiper class="swiper-container" :autoplay="true" :interval="4000" :circular="true"
						:indicator-dots="false" indicator-active-color="#e10a07" indicator-color="#cccccc">
						<swiper-item class="swiper-wrapper" style="" v-for="(item, index3) in bannerList" :key="index3"
							@tap='toNavList(item.linkUrl)'>
							<image v-if="item.imgUrl" lazy-load='true' fade-show='true' :src="item.imgUrl"
								class="banner_image" mode="scaleToFill"></image>
						</swiper-item>
					</swiper>
				</view>
				<!-- #ifndef MP-WEIXIN -->
				<!-- 	<view v-if="zbstatus!='未直播'" class="margin-lr padding-bottom" style="position: relative;" @click="gotoZB">
				<image :src="zbimg?zbimg:''" mode="aspectFill" style="height: 350rpx;width: 100%;border-radius: 24rpx;">
				</image>
				<view class="zhibo">
					<image src="../../static/img/tuoyuan.png" style="width: 28rpx;height: 28rpx;">
					</image>
					{{zbstatus}}
				</view>
			</view> -->
				<!-- #endif -->
			</view>
			<!--首页菜单开始-->
			<view class="message_top padding-lr-sm " v-if="isEnable != '否'">
				<view class="category" v-if="navlist.length>0&&xcxSelect!='否'">
					<view class="box">
						<swiper class="swiper" duration="300" :style="{ height: categoryHeight }" @change="categoryChange">
							<swiper-item v-for="(nav, index5) in navlist" :key="index5">
								<view class="category-list">
									<view class="icon" v-for="(item,ind) in nav" :key="ind" @tap='toNavList(item.url)'>
										<image mode="widthFix" :src="item.image_url" style="height: 88rpx;width: 88rpx;">
										</image>
										<view style="margin-top: 12rpx;color: #1A1A1A;">{{ item.title?item.title:'' }}
										</view>
									</view>
								</view>
							</swiper-item>
						</swiper>
					</view>
				</view>
			</view>

			<!--首页公告开始-->
			<view class="bg padding-lr margin-top-sm " v-if="messageList.length > 0">
				<view class="flex align-center padding-lr" style="background:#FAFAFA ;border-radius: 44rpx;">
					<view style="font-weight: bold;color: #FE580D;">最新公告</view>
					<view class="margin-lr-sm" style="width: 1rpx;height: 32rpx;background: #A0A0A0;"></view>
					<swiper :autoplay="true" :vertical="true" :interval="4000" :circular="true" :indicator-dots="false"
						class="index_gonggao">
						<block v-for="(item1, index10) in messageList" :key="index10">
							<swiper-item style="height: 60rpx;" @tap='toNavList(item1.url,2)'>
								<view class="content">
									<text>{{ item1.title?item1.title:'' }}</text>
								</view>
							</swiper-item>
						</block>
					</swiper>
				</view>
			</view>
			<view class="titleGoods flex align-center justify-center">
				<view class="titleGoods-box">
					热卖款式推荐
				</view>
			</view>
			<view style="background: #F5F5F5;">
				<view class="">
					<!-- <view class="flex margin-top">
						<view class=" text-lg text-bold margin-lr align-center"
							style="font-family: Source Han Sans CN;color: #1A1A1A;letter-spacing: 2rpx;width: 84%;">
							热卖推荐</view>
					</view> -->
					<view class="index_bottom_list">
						<view class="index_bottom_list_view" @tap='goDetail(item.id)' v-for="(item,index) in homegoodsList"
							:key='index' v-if="homegoodsList.length > 0">
							<image lazy-load="true" class="index_bottom_list_viewImage"
								:src="item.coverImg?item.coverImg:''">
							</image>
							<view class="text-left">
								<view style="padding: 16rpx 2rpx 0 16rpx;">
									<text class="limapboxqing2">{{ item.title?item.title:'' }}</text>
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
										<view class="goods-cart-btn" @tap.stop="goShopCart(item)">
											<image src="/static/img/index/add.png" class="goods-cart-icon"></image>
										</view>
									</view>
								</view>
							</view>
						</view>
					</view>


					<view style="width: 98%;margin: 0 auto;padding-bottom: 30rpx;">
						<view v-for="(dd,index) in cateList" :key='index' v-if="cateList.length > 0">
							<view class="category-section-header" v-if="dd.goodsList.length>0">
								<view class="title">{{dd.name}}</view>
								<view class="more-link"
									@tap="toNavList('/categray/search?cid='+dd.id+'&name='+ encodeURIComponent(dd.name))">
									<text>查看更多</text>
									<u-icon class="more-link-icon" name="arrow-right" color="#b3b3b3" size="14"></u-icon>
								</view>
							</view>
							<view style="display: flex;flex-wrap: wrap;">
								<view class="index_bottom_list_view" @tap='goDetail(item.id)'
									v-for="(item,ind) in dd.goodsList" :key='ind'>
									<image lazy-load="true" class="index_bottom_list_viewImage"
										:src="item.coverImg?item.coverImg:''"></image>
									<view class="text-left">
										<view style="padding: 16rpx 2rpx 16rpx 16rpx;">
											<text class="limapboxqing2">{{ item.title?item.title:'' }}</text>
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
												<view class="goods-cart-btn" @tap.stop="goShopCart(item)">
													<image src="/static/img/index/add.png" class="goods-cart-icon"></image>
												</view>
											</view>
										</view>
									</view>
								</view>
							</view>
						</view>
					</view>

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
						<image :src="attrValuecoverImg?attrValuecoverImg:''"
							style="width: 180rpx;height: 180rpx;border-radius:8rpx"></image>
						<view style="margin-left: 20rpx;width: 70%;">
							<view class="pop_name">{{shangpin.title?shangpin.title:''}}</view>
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

								<view v-if="shows" style="margin-left: 20rpx;font-size: 24rpx;color: #333333;">
									库存：{{stocks}}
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
							style=" width: 320rpx; text-align: center;height:75rpx;line-height: 75rpx;border: 1rpx solid #FE580D;border-radius: 4px;">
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

			<!-- <view class="margin-top-sm" v-if="bottomImage">
			<image :src="bottomImage" @tap='viewImg(bottomImage)' mode="widthFix" style="width:750rpx;height:auto;">
			</image>
		</view> -->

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

			<!-- 新人红包 -->
			<uni-popup ref="popushongbao" type="center">
				<view>
					<image @tap="GetQuan"
						src="https://dangao.xianmaxiong.com/file/uploadPath/2022/08/26/5921dfad9a0003f819afe03332925f18.png"
						style="width: 564rpx;height:618rpx "></image>
				</view>
			</uni-popup>
		</view>
	</template>

	<script>
		import uniPopup from '@/components/uni-popup/uni-popup.vue';
		export default {
			components: {
				uniPopup
			},
			data() {
				return {
					statusBarHeight: 0,
					cateList: [],
					isAgency: 0,
					attrValuecoverImg: '',
					CheckattrValue: false,
					className: '',
					childrenId: 0,
					ordersList: {},
					ShopCartOrMoney: '立即购买',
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
					shipin: '',
					currentPageindex: 0,
					categoryHeight: '340rpx',
					TabCur: 0,
					day: 1,
					hour: 2,
					page: 0,
					size: 12,
					minute: 30,
					money: 0,
					scrollLeft: 0,
					relation: false,
					imageUrl: '../../static/logo2.png',
					isEnable: '否',
					jximg1: '',
					rmimg1: '',
					newsimg1: '',
					homegoodsList: [],
					messageList: [],
					bannerList: [],
					gongnengList: [],
					mrscList: [],
					navlist: [],
					navlists: [],
					jingXuan: [],
					guanggao: [],
					bj1: '../../static/img/remote/api/cbc3370ae18042ceae462663b9345223.png',
					reMai: [],
					ShareAppimage: '',
					meiRi: [],
					ShareApptitle: '',
					arr: [],
					showModal: true,
					loadingType: 0,
					scrollTop: false,
					contentText: {
						contentdown: "上拉显示更多",
						contentrefresh: "正在加载...",
						contentnomore: "没有更多数据了"
					},
					msgList: [],
					scrollTop: 0,
					old: {
						scrollTop: 0
					},
					xcxSelect: '否'
				}
			},
			onLoad(e) {
				const systemInfo = uni.getSystemInfoSync();
				this.statusBarHeight = systemInfo.statusBarHeight || 0;

				this.xcxSelect = this.$queue.getData('xcxSelect', );
				if (e.userByinvitationId) {
					this.$queue.setData('userByinvitationId', e.userByinvitationId);
				}
				this.getBannerList();
				this.loadMenuList();
				this.loadMessage();
				// #ifdef MP-WEIXIN
				if (e.scene) {
					const scene = decodeURIComponent(e.scene);
					this.$queue.setData('userByinvitationId', scene.split(',')[0]);
				}
				// #endif

				this.$Request.getT('/common/type/293').then(res => { //接单成功
					if (res.status == 0) {
						if (res.data && res.data.value) {
							this.arr.push(res.data.value)
						}
					}
				})
				this.$Request.getT('/common/type/294').then(res => { //开始派单
					if (res.status == 0) {
						if (res.data && res.data.value) {
							this.arr.push(res.data.value)
						}
					}
				})
				this.$Request.getT('/common/type/295').then(res => { //完成
					if (res.status == 0) {
						if (res.data && res.data.value) {
							this.arr.push(res.data.value)
						}
					}
				})

			},
			onShareTimeline(res) {
				let relation_id = this.$queue.getData('relation_id');
				var image = '';
				var title = '';
				return {
					// path: 'pages/index/index?userByinvitationId=' + relation_id, //这是为了传参   onload(data){let id=data.id;} 
					query: 'userByinvitationId=' + relation_id,
					title: this.ShareApptitle,
					imageUrl: this.ShareAppimage
				}
			},
			onShareAppMessage(res) {
				let relation_id = this.$queue.getData('relation_id');
				var image = '';
				var title = '';
				return {
					path: 'pages/index/index?userByinvitationId=' +
						relation_id, //这是为了传参   onload(data){let id=data.id;} 
					title: this.ShareApptitle,
					imageUrl: this.ShareAppimage
				}
			},
			onShow() {

				this.isEnable = this.$queue.getData('isEnable');
				let relation_id = this.$queue.getData('relation_id');
				let memer = this.$queue.getData('memer');
				if (relation_id && relation_id !== 'undefined') {
					if (memer && memer > 0) {
						this.relation = true;
					} else {
						this.relation = false;
					}
				} else {
					this.relation = false;
				}
				let image_url = this.$queue.getData('image_url');
				if (image_url && image_url !== 'undefined') {
					this.imageUrl = image_url;
				} else {
					this.imageUrl = '/static/img/common/logo.jpg';
				}
				let userId = this.$queue.getData('userId');
				if (userId) {
					this.getUserInfo(userId);
					this.checkNewUser(userId);
				}
				this.getCateList();
				if (this.page == 0) {
					this.page = 0;
					this.getHomeGoods();
				}
				this.getmsgList()
				this.getSelectOrderList();
				// #ifdef MP-WEIXIN
				let token = this.$queue.getData('token');
				//订阅
				if (token && !uni.getStorageSync('sendindexMsg')) {
					this.openMsg();
				}
				// #endif
			},
			methods: {
				goSyS: function() {
					let token = this.$queue.getData('token');
					if (token) {
						mpaasScanModule.mpaasScan({
								// 扫码识别类型，参数可多选，qrCode、barCode，不设置，默认识别所有
								'scanType': ['qrCode', 'barCode'],
								// 是否隐藏相册，默认false不隐藏
								'hideAlbum': false
							},
							(ret) => {
								if (ret.resp_code == 1000) {
								if (ret.resp_result.indexOf('/pages/') !== -1 || ret.resp_result.indexOf('/pagesA/') !== -1 || ret.resp_result.indexOf('/package/') !== -1 || ret.resp_result.indexOf('/zysc/') !== -1 || ret.resp_result.indexOf('/member/') !== -1 || ret.resp_result.indexOf('/public/') !== -1 || ret.resp_result.indexOf('/categray/') !== -1) {
										uni.navigateTo({
											url: this.normalizeAppUrl(ret.resp_result)
										});
									} else {
										this.$queue.showToast('当前二维码不正确，请重新扫码')
									}
								} else {
									this.$queue.showToast('当前二维码不正确，请重新扫码')
								}
							})
					} else {
						this.goLoginInfo();
					}
				},
				goMaiJia() {
					this.$queue.Changekefu();
				},
				goMag() {
					uni.navigateTo({
						url: '/pagesA/member/message'
					})
				},
				getCateList() {
					this.$Request.getT('/goods/selectGoodsListGroupType').then(res => {
						if (res.status == 0) {
							this.cateList = res.data;
						}
					});
				},
				getmsgList() {
					this.$Request.getT('/orders/selectOrdersAnnouncement').then(res => {
						if (res.status === 0) {
							this.msgList = res.data
						}
					});
				},
				scroll: function(e) {
					// console.log(e)
					this.old.scrollTop = e.detail.scrollTop
				},
				goTop: function(e) {
					// 解决view层不同步的问题
					this.scrollTop = this.old.scrollTop
					this.$nextTick(function() {
						this.scrollTop = 0
					});
					uni.showToast({
						icon: "none",
						title: "纵向滚动 scrollTop 值已被修改为 0"
					})
				},
				//获取用户信息
				getUserInfo(userId) {
					this.$Request.getT('/user/' + userId).then(res => {
						if (res.status === 0) {
							if (!res.data) return;
							this.$queue.setData("isAgency", res.data.isAgency);
							this.isAgency = res.data.isAgency ? res.data.isAgency : 0;
							this.$queue.setData('image_url', res.data.image_url);
							this.$queue.setData('relation_id', res.data.relationId);
							this.$queue.setData('nickName', res.data.nickName);
							this.$queue.setData('isInvitation', res.data.isInvitation);
							var memer = res.data.member;
							if (memer && memer > 0) {
								this.relation = true;
							} else {
								this.relation = false;
							}
							this.$queue.setData('memer', res.data.member);
							this.$queue.setData('relation', res.data.invitation);
							this.$queue.setData('gender', parseInt(res.data.gender));
						} else {
							this.$queue.logout();
							uni.showModal({
								title: '用户信息提示',
								content: '本地用户信息失效需要重新授权登录',
								showCancel: false,
								success: e => {
									uni.navigateTo({
									url: '/member/register'
									});
								}
							});
						}
					});
				},
				GetQuan() {
					let userId = this.$queue.getData('userId');
					this.$Request.postT('/user/giveNewUserCoupons?userId=' + userId).then(res => {
						if (res.status === 0) {
							this.$refs.popushongbao.close();
							this.$queue.showToast('领取成功！')
							setTimeout(d => {
								uni.navigateTo({
									url: '/member/youhuijuan'
								});
							}, 1000);
						} else {
							this.$queue.showToast(res.msg)
						}
					});
				},
				checkNewUser(userId) {
					this.$Request.getT('/user/' + userId).then(res => {
						if (res.status === 0) {
							if (!res.data.isNewUser) {
								this.$refs.popushongbao.open();
							}
						}
					});
				},
				normalizeCartGoods(row) {
					const attrs = Array.isArray(row && row.attr) ? row.attr : [];
					const sku = Array.isArray(row && row.sku) ? row.sku : [];
					return {
						...row,
						attr: attrs,
						sku
					};
				},
				loadCartGoodsDetail(id) {
					return this.$Request.getT('/goods/find?id=' + id).then(res => {
						if (res.status === 0 && res.data) {
							return this.normalizeCartGoods(res.data);
						}
						return null;
					});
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
					const openCart = goods => {
						const attrs = Array.isArray(goods && goods.attr) ? goods.attr : [];
						const sku = Array.isArray(goods && goods.sku) ? goods.sku : [];
						this.ordersList = goods
						this.shangpin = goods
						console.log(goods)
						if (!sku.length) {
							this.$queue.showToast('商品规格数据异常');
							return;
						}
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

						if (goods.attr[0] && Array.isArray(goods.attr[0].attrValue)) {
							this.attrValue = goods.attr[0].attrValue
							this.attrValuecoverImg = goods.coverImg;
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
							if (attrs.length == 0) {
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
							this.goLoginInfo()
						}
					};

					const currentGoods = this.normalizeCartGoods(row);
					if (!currentGoods.sku.length && row && row.id) {
						this.loadCartGoodsDetail(row.id).then(goods => {
							if (goods) {
								openCart(goods);
							} else {
								this.$queue.showToast('商品信息加载失败');
							}
						});
						return;
					}

					openCart(currentGoods);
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

					for (var i in this.ordersList.sku) {
						// 判断选中的规格
						if (this.attrValue1.toString() == this.ordersList.sku[i].detailJson) {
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
						const attrs = Array.isArray(this.ordersList && this.ordersList.attr) ? this.ordersList.attr : [];
						const sku = Array.isArray(this.ordersList && this.ordersList.sku) ? this.ordersList.sku : [];
						if (!sku.length) {
							this.$queue.showToast('商品规格数据异常');
							return;
						}



						if (attrs.length > 0) {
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
							if (sku[0].stock < 1) {
								this.$queue.showToast('库存不足，请稍后在来购买吧！');
								return;
							}

							if (type == 2) {
								var money = '';
								if (this.relation) {
									money = sku[0].memberPrice;
								} else {
									money = sku[0].skuPrice;
								}
								uni.navigateTo({
								url: '/zysc/member/order?id=' + sku[0].id + '&money=' +
										money + '&maxNumber=' + this.number

								});
							} else {
								let _this = this;
								let data = {
									userId: userId,
									skuId: sku[0].id,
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
						this.goLoginInfo();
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
				//复制
				copyClick(copy) {
					uni.setClipboardData({
						data: copy,
						success: function(res) {
							uni.getClipboardData({
								success: function(res) {
									uni.showToast({
										title: "复制成功",
										icon: 'none',
									});
								},
							});
						},
					});
				},
				openMsg() {
					var that = this
					wx.getSetting({
						withSubscriptions: true, //是否获取用户订阅消息的订阅状态，默认false不返回
						success(ret) {
							if (ret.subscriptionsSetting.itemSettings) {
								uni.setStorageSync('sendindexMsg', true)
								uni.openSetting({ // 打开设置页 
									success(rea) {
										console.log(rea.authSetting)
									}
								});
							} else { // 用户没有点击“总是保持以上，不再询问”则每次都会调起订阅消息
								uni.setStorageSync('sendindexMsg', false)
								uni.showModal({
									title: '提示',
									content: '为了更好的体验,请绑定消息推送',
									confirmText: '确定',
									cancelText: '取消',
									success: function(res) {
										if (res.confirm) {
											uni.requestSubscribeMessage({
												tmplIds: that.arr,
												success(re) {
													// console.log(re,'**********')
													var datas = JSON.stringify(re);
													if (datas.indexOf("accept") != -1) {
														console.log(re)
													}
												},
												fail: (res) => {
													console.log(res)
												}
											})
											that.showModal = false
										} else if (res.cancel) {
											that.showModal = true
										}
									}
								})
							}
						}
					})
				},
				getSelectOrderList(type) {
					let userId = this.$queue.getData('userId');
					this.$Request.getT('/selfCart/list?page=' + this.page + '&size=' + this.size + '&userId=' + userId).then(
						res => {
							if (res.status === 0) {
								if (res.data.totalElements > 0) {
									uni.setTabBarBadge({
										index: 2,
										text: '' + res.data.totalElements
									})
								}
							}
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
						// #ifdef MP-WEIXIN
						if (uni.getStorageSync('sendindexMsg')) {
							uni.requestSubscribeMessage({
								tmplIds: this.arr,
								success(re) {
									// console.log(re,'**********')
									var datas = JSON.stringify(re);
									if (datas.indexOf("accept") != -1) {
										console.log(re)
									}
								},
								fail: (res) => {
									console.log(res)
								}
							})
						}
						// #endif
						uni.navigateTo({
							url
						});
					} else {
						this.goLoginInfo();
					}
				},
				/**
				 * 加载公告
				 */
				loadMessage() {
					this.$Request.getT('/message/page/1/0/5').then(res => {
						if (res.status === 0) {
							this.messageList = res.data.content;
						}
					});
				},
				topScrollTap: function() {
					uni.pageScrollTo({
						scrollTop: 0,
						duration: 300
					});
				},
				getHomeGoods(type) {
					this.loadingType = 1;
					this.$Request.getT('/goods/homeGoods?page=' + this.page + '&size=' + this.size).then(res => {
						if (res.status === 0) {
							if (this.page === 0 || res.status) {
								this.homegoodsList = [];
							}
							res.data.content.forEach(d => {
								d.sales = d.sales > 10000 ? (d.sales / 10000).toFixed(1) + '万' : d.sales;
								this.homegoodsList.push(d);
							});
							if (res.data.content.length === this.size) {
								this.loadingType = 0;
							} else {
								this.loadingType = 3;
							}
						} else {
							this.loadingType = 2;
						}
						if (type === "Refresh") {
							uni.stopPullDownRefresh(); // 停止刷新
						}
					});
				},
				goSearch() {
					// #ifdef MP-WEIXIN
					if (uni.getStorageSync('sendindexMsg')) {
						uni.requestSubscribeMessage({
							tmplIds: this.arr,
							success(re) {
								// console.log(re,'**********')
								var datas = JSON.stringify(re);
								if (datas.indexOf("accept") != -1) {
									console.log(re)
								}
							},
							fail: (res) => {
								console.log(res)
							}
						})
					}
					// #endif
					uni.navigateTo({
						url: '/pagesA/homeSearch/index'
					});
				},
				viewImg(item) {
					let imgsArray = [];
					imgsArray[0] = item;
					uni.previewImage({
						current: 0,
						urls: imgsArray
					});
				},
				goCommondityList(name) {
					// #ifdef MP-WEIXIN
					if (uni.getStorageSync('sendindexMsg')) {
						uni.requestSubscribeMessage({
							tmplIds: this.arr,
							success(re) {
								// console.log(re,'**********')
								var datas = JSON.stringify(re);
								if (datas.indexOf("accept") != -1) {
									console.log(re)
								}
							},
							fail: (res) => {
								console.log(res)
							}
						})
					}
					// #endif
					uni.navigateTo({
						url: './commodityList?name=' + name
					});
				},
				//更新分类指示器
				categoryChange(event) {
					this.currentPageindex = event.detail.current;
				},
				// 传进数组和指定个数，进行拆分
				chunk: function(array, size) {
					//获取数组的长度，如果你传入的不是数组，那么获取到的就是undefined
					const length = array.length
					//判断不是数组，或者size没有设置，size小于1，就返回空数组
					if (!length || !size || size < 1) {
						return []
					}
					//核心部分
					let index = 0 //用来表示切割元素的范围start
					let resIndex = 0 //用来递增表示输出数组的下标

					//根据length和size算出输出数组的长度，并且创建它。
					let result = new Array(Math.ceil(length / size))
					//进行循环
					while (index < length) {
						//循环过程中设置result[0]和result[1]的值。该值根据array.slice切割得到。
						result[resIndex++] = array.slice(index, (index += size))
					}
					//输出新数组
					return result
				},
				loadMenuList: function() {
					this.$Request.getT('/selfActivity/list').then(res => {
						if (res.status === 0) {
							if (res.data.length > 0) {
								this.navlist = [];
								this.jingXuan = [];
								this.reMai = [];
								this.meiRi = [];
								let list = [];
								res.data.forEach(d => {
									if (d.state == '1') {
										list.push(d);
										// this.navlist.push(d);
									} else if (d.state == '2') {
										this.jingXuan.push(d);
									} else if (d.state == '3') {
										this.reMai.push(d);
									} else if (d.state == '4') {
										this.meiRi.push(d);
									}
								});
								if (list.length > 0) {
									var datanew = this.chunk(list, 10)
									this.navlist = datanew;
									console.log('navlist的数据', datanew)
									if (list.length > 5) {
										this.categoryHeight = "300rpx"
									} else {
										this.categoryHeight = "190rpx"
									}
								} else {
									var datanew = this.chunk(list, 10)
									this.navlist = datanew;
								}
							}
						}
					});
				},
				goDetail(id) {
					console.log(id, '+++++++++++++++++++++++++++')
					// #ifdef MP-WEIXIN
					if (uni.getStorageSync('sendindexMsg')) {
						uni.requestSubscribeMessage({
							tmplIds: this.arr,
							success(re) {
								// console.log(re,'**********')
								var datas = JSON.stringify(re);
								if (datas.indexOf("accept") != -1) {
									console.log(re)
								}
							},
							fail: (res) => {
								console.log(res)
							}
						})
					}
					// #endif
					uni.navigateTo({
					url: '/zysc/index/commoditydetail?ordersId=' + id
					});
				},
				/**
				 * @param {Object} url
				 */
				goumai: function(url, title) {
					let token = this.$queue.getData('token');
					if (token) {
						// #ifdef MP-WEIXIN
						if (uni.getStorageSync('sendindexMsg')) {
							uni.requestSubscribeMessage({
								tmplIds: this.arr,
								success(re) {
									// console.log(re,'**********')
									var datas = JSON.stringify(re);
									if (datas.indexOf("accept") != -1) {
										console.log(re)
									}
								},
								fail: (res) => {
									console.log(res)
								}
							})
						}
						// #endif
						uni.navigateTo({
							url
						});
					} else {
						this.goLoginInfo();
					}
				},
				/**
				 * 兼容分包重组后的路由：后台仍可能存 /pages/categray/... 等旧路径
				 */
				normalizeAppUrl(url) {
					let u = (url || '').trim();
					if (!u) return u;
					const rewrites = [
						[/^\/?pages\/categray\//, '/categray/'],
						[/^\/?pages\/zysc\//, '/zysc/'],
						[/^\/?pages\/member\//, '/member/'],
						[/^\/?pages\/pagesA\//, '/pagesA/'],
						[/^\/?pages\/package\//, '/package/'],
						[/^\/?pages\/public\//, '/public/']
					];
					for (let i = 0; i < rewrites.length; i++) {
						const [re, to] = rewrites[i];
						if (re.test(u)) {
							u = u.replace(re, to);
							break;
						}
					}
					if (u.charAt(0) !== '/' && !/^https?:\/\//i.test(u)) {
						u = '/' + u;
					}
					return u;
				},
				/**
				 * @param {Object} url
				 */
				toNavList: function(url) {
					const targetUrl = this.normalizeAppUrl(url);
					const isInternalPath = /^\/(pages|pagesA|package|zysc|member|public|categray)\//.test(targetUrl);
					let token = this.$queue.getData('token');
					if (token) {
						// #ifdef MP-WEIXIN
						if (uni.getStorageSync('sendindexMsg')) {
							uni.requestSubscribeMessage({
								tmplIds: this.arr,
								success(re) {
									// console.log(re,'**********')
									var datas = JSON.stringify(re);
									if (datas.indexOf("accept") != -1) {
										console.log(re)
									}
								},
								fail: (res) => {
									console.log(res)
								}
							})
						}
						// #endif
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
					this.$Request.getT('/advert/list?type=1').then(res => {
						if (res.status === 0) {
							this.bannerList = [];
							res.data.forEach(d => {
								this.bannerList.push(d)
							});
						}
					});

					this.$Request.getT('/advert/list?type=10').then(res => {
						if (res.status === 0) {
							this.shipin = '';
							if (res.data && res.data.length > 0) {
								this.shipin = res.data[0].imgUrl;
							}
						}
					});
				},
				goMyList() {
					let token = this.$queue.getData('token');
					if (token) {
						// #ifdef MP-WEIXIN
						if (uni.getStorageSync('sendindexMsg')) {
							uni.requestSubscribeMessage({
								tmplIds: this.arr,
								success(re) {
									// console.log(re,'**********')
									var datas = JSON.stringify(re);
									if (datas.indexOf("accept") != -1) {
										console.log(re)
									}
								},
								fail: (res) => {
									console.log(res)
								}
							})
						}
						// #endif
						uni.navigateTo({
						url: '/zysc/my/myList'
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
				tabSlect(item, index) {
					this.TabCur = index;
				}
			},
			onPageScroll: function(e) {
				this.scrollTop = e.scrollTop > 200;
			},
			onReachBottom: function() {
				// this.page = this.page + 1;
				// this.getHomeGoods('');
			},
			onPullDownRefresh: function() {
				this.page = 0;
				this.getBannerList();
				this.loadMenuList();
				this.loadMessage();
				setTimeout(d => {
					uni.stopPullDownRefresh();
				}, 1000)
				// this.getHomeGoods("Refresh");
			}
		}
	</script>

	<style lang="scss">
	@import '../../static/css/index.css';


		page {
			// background: #F5F5F5;
			background: #ffffff;
		}

		button::after {
			border: none;
		}

		.pp_zhuliview {
			position: absolute;
			z-index: 999;
			top: 50rpx;
			width: 100%;
			text-align: center;

			.zhuliview_title {
				font-size: 50rpx;
				font-family: YouSheBiaoTiHei;
				font-weight: 400;
				color: #EB512F;
			}

			.zhuliview_name {
				font-size: 36rpx;
				font-family: YouSheBiaoTiHei;
				font-weight: 400;
				color: #EB512F;
				margin-top: 20rpx;
			}

			.zhuliview_itemview {
				width: 400rpx;
				height: 140rpx;
				background: #FFFFFF;
				border-radius: 20rpx;
				margin: 20rpx 50rpx;
				padding: 20rpx;
				display: flex;

				.itemview_shopname {
					width: 100%;
					font-size: 23rpx;
					font-family: YouSheBiaoTiHei;
					font-weight: 400;
					color: #1B1B1B;
					text-overflow: ellipsis;
					overflow: hidden;
					white-space: nowrap;
					text-align: left;
				}

				.itemview_bottomview {
					width: 98%;
					height: 41rpx;
					border: 2rpx solid #F23836;
					border-radius: 20rpx 20rpx 20rpx 20rpx;
					margin-top: 20rpx;
					display: flex;

					.bottomview_yaoqing {
						width: 50%;
						height: 40rpx;
						line-height: 40rpx;
						text-align: center;
						font-size: 20rpx;
						font-family: PingFang SC;
						font-weight: 500;
						color: #FF253F;
					}

					.bottomview_mflq {
						width: 50%;
						height: 40rpx;
						line-height: 40rpx;
						text-align: center;
						border: 2rpx solid #F23836;
						background: linear-gradient(90deg, #FC5F3E 0%, #FE4038 100%);
						border-radius: 20rpx 20rpx 20rpx 20rpx;
						font-size: 20rpx;
						font-family: PingFang SC;
						font-weight: 500;
						color: #FFFFFF;
					}
				}

				image {
					width: 99rpx;
					height: 99rpx;
					border-radius: 10rpx;
				}
			}
		}

		.bg1 {
			background: #ffffff;
			// height: 840rpx;
		}

		.bg {
			background: #ffffff;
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

		.goods-cart-btn {
			flex-shrink: 0;
			margin-left: 8rpx;
			display: flex;
			align-items: center;
		}

		.goods-cart-icon {
			width: 50rpx;
			height: 50rpx;
		}

		.category {
			width: 99%;

			.box {
				border-radius: 15rpx;

				.dots {
					display: flex;
					justify-content: center;
					height: 15rpx;
					width: 100%;

					view {
						width: 30rpx;
						height: 5rpx;
						background-color: rgba(0, 0, 0, 0.2);

						&.active {
							background-color: #101010;
						}
					}
				}

				.swiper {
					width: 100%;
					// padding: 10rpx 0;

					.uni-swiper-dot {
						width: 20rpx;
					}

					.category-list {
						width: 100%;
						height: auto;
						display: flex;
						justify-content: flex-start;
						padding: 10rpx 0;
						flex-flow: wrap;

						.icon {
							width: 20%;
							display: flex;
							flex-flow: wrap;
							justify-content: center;
							font-size: 24rpx;
							color: #666;
							margin-bottom: 20rpx;
							position: relative;

							image {
								width: 70%;
								height: 13.3vw;
							}

							view {
								width: 100%;
								display: flex;
								justify-content: center;
							}

							.remen,
							.lijian {
								width: 60rpx;
								height: 30rpx;
								position: absolute;
								top: 0;
								right: 0;
							}
						}
					}
				}
			}
		}

		.header {
			background: linear-gradient(90deg, #FCEDE8 0%, #FCE4E8 100%);
			height: 120rpx;
			position: relative;
			line-height: 150rpx;
			width: 100%;
			text-align: center;
			color: #0A0E10;
			font-size: 32rpx;
			position: fixed;
			top: 0rpx;
			left: 0;
			right: 0;
			z-index: 99;
		}

		.index-views {
			width: 94%;
			display: flex;
			margin: 0 auto;
		}

		.index-views-image {
			width: 50%;
			height: 300rpx;
			position: relative;
			border-bottom-right-radius: 15rpx;
		}

		.index-views-view1 {
			width: 74%;
			background: #ffffff;
			border-radius: 28rpx;
			// padding: 5rpx 0rpx 0 5rpx;
			margin-right: 15rpx;
		}

		.index-views-view1-top {

			color: #333333;
			font-size: 32rpx;
			font-weight: 700;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;
		}

		.index-views-view1-top1 {
			color: #999999;
			font-size: 25rpx;

		}

		.index-view-go {
			background: #FF3333;
			color: #ffffff;
			border-radius: 20rpx;
			flex: 2;
			height: 38rpx;
			line-height: 38rpx;
			text-align: center;
			margin-top: 15rpx;
		}

		.index-views-view1-top2 {
			height: 370rpx;
			text-align: left;
			width: 100%;
			padding-top: 10rpx;
			display: flex;
			justify-content: center;
			align-items: center;
		}



		.index-views-view2-top2 {
			width: 48%;
			background: #FFFFFF;
			border-radius: 4rpx;
			text-align: left;
			position: relative;
		}

		.index-views-view2-top {
			display: flex;
			// align-items: center;
			position: relative;
			width: 333rpx;
			height: 153rpx;
		}

		.index-views-view2-top11 {
			display: flex;
			align-items: center;
			position: relative;
			width: 333rpx;
			height: 153rpx;
		}

		.index-views-view3-top {
			position: absolute;
			bottom: -5rpx;
			right: 0;
			z-index: 0;
		}

		.index-views-view2-top1 {
			width: 173rpx;
			height: 135rpx;
			background: #EFFBF1;
			border-radius: 16rpx;
		}

		.index-views-view3-top1 {
			position: absolute;
			bottom: 0;
			left: 80rpx;
		}

		.index-views-view3-top2 {
			position: absolute;
			bottom: 0;
			right: 0;
		}

		.index-views1 {
			width: 100%;
			display: flex;
			justify-content: space-between;
			// position: relative;
			padding: 30rpx;
			background: #ffffff;
		}

		.banner_image {
			width: 100%;
			height: 325rpx;
			overflow: hidden;
			border-radius: 4rpx;
		}

		.message_top {
			display: flex;
			flex-direction: row;
			flex-wrap: wrap;
			background-color: #FFFFFF;

		}

		.message_top_view {
			display: flex;
			flex-direction: row;
			padding: 10rpx;
			padding-left: 19rpx;
		}

		.message_top_view1 {
			width: 115rpx;
			height: 120rpx;
			text-align: center;
			margin-top: 20rpx;
		}

		.index-conts {
			width: 200rpx;
			margin-top: 10rpx;
			overflow: hidden;
			-o-text-overflow: ellipsis;
			text-overflow: ellipsis;
			white-space: nowrap;
			display: block;
		}



		.index-conts2 {
			font-size: 30rpx;
			position: absolute;
			float: left;
			color: #FD3B2C;
			width: 80%;
			text-align: left;
		}

		.limapboxqing2 {
			width: 315rpx;
			height: 62rpx;
			font-size: 32rpx;
			font-family: PingFang SC;
			font-weight: bold;
			color: #1A1A1A;
			display: -webkit-box;
			-webkit-box-orient: vertical;
			-webkit-line-clamp: 2;
			overflow: hidden;
			white-space: nowrap;
			text-overflow: ellipsis;
			-o-text-overflow: ellipsis;
		}

		.icon_header {
			flex: 1;
			display: flex;
			height: 68rpx;
			align-items: center;
			justify-content: center;
			padding: 0rpx 10rpx;
			background: #FFFFFF;
			// border: 3rpx solid #1A1A1A;
			border-radius: 40rpx;
			margin-top: 0;
			margin-left: 0;
		}

		.swiper-container {
			height: 325rpx;
			border-radius: 4rpx;
			transform: translateY(0);
			overflow: hidden;
			overflow: hidden !important;
			/* 兼容IOS，否则在swiper组件内的布局都不受border-radius和overflow的约束 */
			transform: translateY(0) !important;
		}

		.header_box {
			width: 100%;
			// background: linear-gradient(90deg, #B08C37 0%, #ECD5AE 100%);
			// background: #7C6DFE;
			background: linear-gradient(90deg, #FD8C08 0%, #FE580D 100%);
			position: relative;
			top: 0rpx;
			padding: 0 24rpx 24rpx;
			box-sizing: border-box;
		}

		.status-bar-fill {
			height: 0;
		}

		.header-title-row {
			height: 72rpx;
			display: flex;
			align-items: center;
			justify-content: center;
		}

		.header-title {
			font-size: 28rpx;
			line-height: 1;
			color: #FFFFFF;
		}

		.content-div {
			display: flex;
			align-items: center;
			justify-content: space-between;
			gap: 20rpx;
			padding-top: 8rpx;
			padding-bottom: 10rpx;
		}

		.header-action-wrap {
			width: 72rpx;
			height: 72rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			flex-shrink: 0;
		}


		.active_on {
			background: #F6F6F6;
			text-align: center;
			border-radius: 8rpx;
			line-height: 70rpx;
			margin: 20rpx 0rpx 0rpx 10rpx;
			border: 1rpx solid #FE580D;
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

		.icon-headerI {
			font-size: 28rpx;
			color: #999999;
			width: 100%;
			letter-spacing: 1rpx;
			pointer-events: none;
		}

		.news_title {
			font-weight: bold;
			color: #FF0000;
			margin-right: 32rpx;
			margin-left: 32rpx;
			width: 12rpx;
		}

		.header-wus {
			background-color: #FFFFFF;
			margin: 20rpx 20rpx 0rpx 20rpx;
			border-radius: 10rpx;
			padding: 28rpx 28rpx 50rpx;
		}

		.header-wus2 {
			color: #333333;
			font-size: 32rpx;
			margin-bottom: 10rpx;
			font-weight: bold;
		}

		.box-float {
			width: 235rpx;
			position: relative;
			border-radius: 10rpx;
			padding: 6rpx 0;
		}

		.user_image {
			width: 60rpx;
			height: 60rpx;
			margin: 20rpx 15rpx 0rpx 20rpx;
			border-radius: 50rpx;
		}

		.user_message {
			width: 58rpx;
			height: 44rpx;
			margin: 35rpx 20rpx 0rpx 20rpx;
		}

		.index_banner {
			// background: #FFFFFF;
			background-size: 100% 80%;
			background-repeat: no-repeat;
			// margin: 30rpx;
			margin: 0rpx 30rpx 30rpx 30rpx;
			// padding-top: 30rpx;
		}

		.index_gonggao {
			width: 74%;
			height: 80rpx;
			line-height: 79rpx;
			// background: #F2F2F2;
			// border-radius: 44rpx;
			display: flex;
			align-items: center;
			// // background: linear-gradient(90deg, #FCEDE8 0%, #FCE4E8 100%);
			// border-radius: 10rpx;
			// width: 95%;
			// padding: 5rpx 0 0 20rpx;
			// margin: 0 auto;
			// margin-top: 20rpx;
		}

		.content {
			width: 98%;
			margin: 0 auto;
			height: 80rpx;
			display: flex;
			justify-content: left;
			align-items: center;
		}

		.index_gonggao text {
			margin-left: 10rpx;
			font-size: 26rpx;
			color: #101010;
			letter-spacing: 1rpx;
		}

		.titleGoods {
			width: 100%;
			height: auto;
			background-color: #ffffff;

			.titleGoods-box {
				width: 686rpx;
				height: 100%;
				font-weight: bold;
				font-size: 32rpx;
				color: #1A1A1A;
				padding: 20rpx 0;
			}
		}

		.index_bottom_list {
			width: 98%;
			margin: 0 auto;
			// background: #F5F5F5;
			/* #ifdef H5 */
			display: flex;
			flex-wrap: wrap;
			padding-bottom: 30rpx;
			/* #endif */


			/* #ifndef H5 */
			display: flex;
			flex-wrap: wrap;
			padding-bottom: 30rpx;
			/* #endif */
		}

		.index_bottom_list_view {
			// width: 47%;
			// padding: 0rpx 10rpx;
			// height: 510rpx;
			background-color: #FFFFFF;
			width: 348rpx;
			// background-image: url('https://xianhua.xianmaxiong.com/file/uploadPath/2022/10/24/9ec0929e615a5f9ec15dd03c1f973dc6.png');
			// background-size: 100% 100%;
			margin-left: 15rpx;
			margin-top: 20rpx;
			z-index: 91;
			text-align: center;
			padding-bottom: 10rpx;
			// border: 1rpx solid #E5E5E5;
			// box-shadow: rgba(183, 183, 183, 0.3) 1px 1px 10px 1px;
		}

		.index_bottom_list_viewImage {
			// width: 310rpx;
			width: 96%;
			height: 331rpx;
			// border-radius: 18rpx 18rpx 0 0;
			// margin-top: 8rpx;
			// border-top-left-radius: 20rpx;
			// border-top-right-radius: 20rpx;
		}

		// 推荐商品
		.uni-margin-wrap {
			width: 100%;
		}

		.swiper {
			width: 100%;
			height: 417rpx;
		}

		.swiper-item {
			width: 100%;
			height: 417rpx;
		}

		.swiper-item image {
			height: 100%;
			width: 100%;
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

		.swiper_container {
			background-color: #ffffff;
			height: 68rpx;
			line-height: 68rpx;
			// width: 80vw;
			padding: 0rpx 15rpx;
			border-radius: 68rpx;
			// margin-top: 20rpx;
			position: relative;
			z-index: 99;
		}

		.swiper_item {
			font-size: 24rpx;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;
			color: #333333;

		}

		.zhibo {
			width: 140rpx;
			height: 42rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			background: #FF2B1F;
			border-radius: 24rpx;
			color: #fff;
			text-align: center;
			position: absolute;
			top: 20rpx;
			left: 20rpx;
			z-index: 9;
		}

		.miaob {
			width: 42rpx;
			height: 42rpx;
			background: #FF484C;
			border-radius: 6rpx;
			color: #FFFFFF;
			font-size: 26rpx;
			text-align: center;
			line-height: 42rpx;
			margin: 0rpx 5rpx;
		}

		.scroll-view_H {
			white-space: nowrap;
			width: 100%;
		}

		.scroll-view-item_H {
			display: inline-block;
			width: 202rpx;
			height: 319rpx;
			background: #fff;
			padding: 20rpx;
		}

		.scroll-view-item {
			color: #333333;

		}

		.miaot {
			// width: 72rpx;
			// height: 30rpx;
			// background: #5634FD;
			background: linear-gradient(0deg, #F52651 0%, #F74D3B 100%);
			border-radius: 5rpx;
			color: #fff;
			text-align: center;
			padding: 3rpx 5rpx;
			display: inline-block;
			font-size: 22rpx;
		}

		.category-section-header {
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding: 20rpx 24rpx;
		}

		.title {
			color: #1A1A1A;
			font-size: 32rpx;
			font-weight: bold;
		}

		.more-link {
			display: flex;
			align-items: center;
			color: #a6a6a6;
			font-size: 22rpx;
			line-height: 32rpx;

			.more-link-icon {
				margin-left: 4rpx;
			}
		}
	</style>
