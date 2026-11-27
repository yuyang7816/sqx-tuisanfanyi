<template>
	<view class="s-page-wrapper" style="padding-bottom: 100rpx;" v-if="showPage">
		<view class="index-goods">
			<view class="swiper">
				<swiper class="swiper-container" :autoplay="true" :interval="4000" :circular="true"
					:indicator-dots="false">
					<block v-for="(item, index) in imageView" :key="index">
						<swiper-item class="swiper-wrapper">
							<image :src="item" mode="widthFix" class="is-response" lazy-load="true"
								@tap="previewPhoto(index)"></image>
						</swiper-item>
					</block>
				</swiper>
			</view>
			<view class="topInfo flex align-center justify-center">
				<view class="topInfo-box">
					<view class="topInfo-box-price flex align-center justify-between">
						<view class="topInfo-box-price-l">
							<text>¥</text>
							{{ordersMoney?ordersMoney:0}}
						</view>
						<view class="topInfo-box-price-r">
							已售{{ordersList.sales || 0}}
						</view>
					</view>
					<view class="topInfo-box-txt">
						{{ordersList.title?ordersList.title:''}}
					</view>
					<view class="topInfo-box-tips">
						{{ordersList.buyReason?ordersList.buyReason:''}}
					</view>
				</view>
			</view>
			<!-- 推三返一说明卡片：位于商品详情上方 -->
			<view class="tsfy-guide-card" v-if="showTsfyGuide">
				<view class="tsfy-guide-card__head">
					<text class="tsfy-guide-card__title">推广好友返佣</text>
					<text class="tsfy-guide-card__desc">成功邀请三位好友下单签收，可返一件商品的钱（每个订单仅返一次）</text>
				</view>
				<view class="tsfy-guide-card__flow">
					<view class="tsfy-guide-card__step">
						<image class="tsfy-guide-card__icon" src="../static/imgs/1.png" mode="aspectFit"></image>
						<text class="tsfy-guide-card__label">下单购买</text>
					</view>
					<image class="tsfy-guide-card__arrow" src="../static/imgs/2.png" mode="aspectFit"></image>
					<view class="tsfy-guide-card__step">
						<image class="tsfy-guide-card__icon" src="../static/imgs/3.png" mode="aspectFit"></image>
						<text class="tsfy-guide-card__label">分享好友</text>
					</view>
					<image class="tsfy-guide-card__arrow" src="../static/imgs/2.png" mode="aspectFit"></image>
					<view class="tsfy-guide-card__step">
						<image class="tsfy-guide-card__icon" src="../static/imgs/4.png" mode="aspectFit"></image>
						<text class="tsfy-guide-card__label">好友下单签收</text>
					</view>
					<image class="tsfy-guide-card__arrow" src="../static/imgs/2.png" mode="aspectFit"></image>
					<view class="tsfy-guide-card__step">
						<image class="tsfy-guide-card__icon" src="../static/imgs/5.png" mode="aspectFit"></image>
						<text class="tsfy-guide-card__label">收益返佣</text>
					</view>
				</view>
			</view>
			<view v-if="pinglunList.length > 0">
				<view class="detail-comment-card">
					<view class="detail-comment-card__header">
						<view class="detail-comment-card__title">宝贝评论({{totalElements}})</view>
						<view class="detail-comment-card__more" @tap="goPingLunList()">
							<text>查看更多</text>
							<u-icon name="arrow-right" size="12" color="#999999"
								class="detail-comment-card__more-icon"></u-icon>
						</view>
					</view>

					<view class="detail-comment-item">
						<view class="detail-comment-item__meta">
							<view class="detail-comment-item__user">
								<image :src="pinglunList[0].userHeader" class="detail-comment-item__avatar"></image>
								<text class="detail-comment-item__name">{{pinglunList[0].userName}}</text>
							</view>
							<text class="detail-comment-item__time">{{pinglunList[0].createTime}}</text>
						</view>
						<view class="detail-comment-item__content">{{pinglunList[0].content}}</view>
						<view class="detail-comment-item__gallery" v-if="pinglunList[0].img.length > 0">
							<image v-for="(item,index) in pinglunList[0].img" :key="index" :src="item" lazy-load="true"
								class="detail-comment-item__image" @tap="selectPhoto(item)"></image>
						</view>
					</view>
				</view>
			</view>

			<view class="goods-detail-section" v-if="ordersList.descrition">
				<view class="goods-detail-card">
					<view class="goods-detail-card__title">商品详情</view>
					<view class="goods-detail-card__content">
						<u-parse :content="ordersList.descrition" @linkTap="navigate"></u-parse>
					</view>
				</view>
			</view>

			<!-- 购买按钮 -->
			<view class="goods_shop_cart">
				<view class="cent detail-buy-bar">
					<view class="detail-buy-bar__nav">
						<view class="detail-buy-bar__nav-item" @tap="goShouye">
							<image
								src="/static/img/remote/ncp/dc221f92dec3edb2e492401c526dd01d.png"
								class="detail-buy-bar__nav-image"></image>
							<text>首页</text>
						</view>
						<view class="detail-buy-bar__nav-item" @tap="goShopCar()">
							<image
								src="/static/img/remote/ncp/6f411237e9949349fcae5516fa5ca7c7.png"
								class="detail-buy-bar__nav-image"></image>
							<text>购物车</text>
						</view>
					</view>
					<view class="detail-buy-bar__actions">
						<view class="detail-buy-bar__action detail-buy-bar__action--cart" @tap="goShopCart(1)">加入购物车
						</view>
						<view class="detail-buy-bar__action detail-buy-bar__action--buy" @tap="openPopus()">立即购买</view>
					</view>
				</view>
			</view>

			<view class="leftTop">
				<!-- #ifdef MP-WEIXIN -->
				<view>
					<button open-type="contact"
						style="background: none;border: none;font-size: 28rpx;line-height: 40rpx;">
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

			<!-- 弹框 -->
			<uni-popup ref="popus" type="bottom">
				<view class="sku-popup">
					<view class="sku-popup__close" @click="closeGuige()">
						<u-icon name="close" color="#333333" size="22"></u-icon>
					</view>
					<view class="sku-popup__header">
						<image :src="attrValuecoverImg" class="sku-popup__image"></image>
						<view class="sku-popup__summary">
							<view class="sku-popup__title name">
								{{ ordersList.title }}
							</view>
							<view class="sku-popup__meta">
								<view class="sku-popup__price">¥ {{numberMoney}}</view>
								<view v-if="Maxnumber != -1" class="sku-popup__stock">库存：{{Maxnumber}}</view>
							</view>
							<view class="sku-popup__tip">请选择产品类型</view>
						</view>
					</view>
					<view v-for="(item,index) in attrValue" :key='index'>
						<view class="sku-popup__group-title">{{item.value}}</view>
						<view class="sku-popup__options">
							<view class="sku-popup__option-wrap" v-for="(de,ind) in item.detail"
								@tap='checkState(de,index,ind)'>
								<view
									:style="item.goodsId == index && item.attrId == ind && de.state != ''?
								'width: fit-content;height: 70rpx;background: #FFFFFF;text-align: center;border-radius: 22rpx;line-height: 70rpx;margin: 20rpx 0rpx 0rpx 10rpx;border: 1rpx solid #FE580D;padding: 0rpx 24rpx;color:#FE580D;'
								: 'width: fit-content;height: 70rpx;background: #F6F6F6;text-align: center;border-radius: 22rpx;line-height: 70rpx;margin: 20rpx 0rpx 0rpx 10rpx;padding: 0rpx 24rpx;color:#333333;'">
									{{de.name}}
								</view>
							</view>
						</view>
					</view>
					<view class="sku-popup__count-row" v-if='ordersList.isExpress == 1'>
						<view class="sku-popup__count-label">数量</view>
						<view class="sku-stepper">
							<view class="sku-stepper__btn" @click="jian">-</view>
							<view class="sku-stepper__value">{{number}}</view>
							<view class="sku-stepper__btn" @click="jia">+</view>
						</view>
					</view>

					<view v-if="!showGG" class="sku-popup__single-action" @tap="shopCartShare('quan')">
						{{ShopCartOrMoney}}
					</view>
					<view class="sku-popup__actions" v-if="showGG">
						<view class="sku-popup__action sku-popup__action--cart" @tap='closeGG(1)'>
							加入购物车</view>
						<view class="sku-popup__action sku-popup__action--buy" @tap="closeGG(2)">立即购买</view>
					</view>
				</view>
			</uni-popup>
		</view>
	</view>
</template>

<script>
	import uniPopup from '@/components/uni-popup/uni-popup.vue';
	import UviewUParse from '@/uni_modules/uview-ui/components/u-parse/u-parse.vue';
	export default {
		data() {
			return {
				guigeName: '请选择 蛋糕尺寸/数量/祝福语',
				showGG: false,
				checkStatus: 1,
				ordersId: 0,
				number: 1,
				Maxnumber: -1,
				ShopCartOrMoney: '立即购买',
				ordersMoney: 0,
				numberMoney: 0,
				attrValue: [],
				isAgency: 0,

				showPage: false,
				relation: false,
				numberMoney1: 0,
				scrollTop: false,
				checkStateList: [],
				attrValuecoverImg: '',
				CheckattrValue: false,
				skuId: 0,
				imageView: [],
				userByinvitationId: '',
				tsfyCampaignId: '',
				pinglunList: [],
				totalElements: '',
				ordersList: {},
				checkString: ''
			};
		},
		computed: {
			// 仅参与推三返一的商品展示说明卡片
			showTsfyGuide() {
				return Number(this.ordersList && this.ordersList.isTsfy) === 1;
			}
		},
		components: {
			uniPopup,
			'u-parse': UviewUParse
		},
		onShow: function() {
			this.isAgency = this.$queue.getData("isAgency");
			let userId = this.$queue.getData('userId');
			if (userId) {
				this.getUserInfo(userId);

				this.$Request.getT('/user/' + userId).then(res => {
					if (res.status === 0) {
						this.$queue.setData("isAgency", res.data.isAgency);
						this.isAgency = res.data.isAgency ? res.data.isAgency : 0;
						this.$queue.setData('relation', res.data.invitation);
						this.$queue.setData('pddpid', res.data.pdd);
						this.$queue.setData('jdpid', res.data.jd);
						this.$queue.setData('memer', res.data.member);
						if (res.data.image_url) {
							this.$queue.setData('image_url', res.data.image_url);
						}
						this.$queue.setData('mobile', res.data.phone);

						this.$queue.setData('nickName', res.data.nickName);
						this.$queue.setData('relation_id', res.data.relationId);
						this.$queue.setData('gender', parseInt(res.data.gender));
					}
				});
			}
			let memer = this.$queue.getData('memer');
			this.relation = !!(memer && memer > 0);
			if (this.ordersId) {
				this.getCommondityList(this.ordersId);
			}
		},
		onLoad: function(e) {
			// #ifdef MP-WEIXIN
			// 传值切记不要加参数名称，第一位商品id，第二位当前用户邀请码
			if (e.scene) {
				const scene = decodeURIComponent(e.scene);
				this.userByinvitationId = '';
				this.tsfyCampaignId = '';
				let ss = scene.split(',');
				if (ss[0] === 't' && ss.length >= 3) {
					this.tsfyCampaignId = ss[1];
					this.ordersId = ss[2];
					this.$queue.setData('tsfyCampaignId', ss[1]);
				} else {
					for (let i = 0; i < ss.length; i++) {
						if (i == 0) {
							this.ordersId = ss[i];
						} else if (i == 1) {
							this.userByinvitationId = ss[i];
							this.$queue.setData('userByinvitationId', ss[i]);
						}
					}
				}
				this.getCommondityList(this.ordersId);
			}
			// #endif
			this.$queue.showLoading("加载中...")

			if (e.ordersId) {
				let InvitationUser = this.$queue.getData('userByinvitationId');
				if (e.tsfyCampaignId) {
					this.tsfyCampaignId = e.tsfyCampaignId;
					this.$queue.setData('tsfyCampaignId', e.tsfyCampaignId);
				}
				if (e.userByinvitationId) {
					this.userByinvitationId = e.userByinvitationId;
					this.$queue.setData('userByinvitationId', e.userByinvitationId);
				} else if (InvitationUser) {
					this.userByinvitationId = InvitationUser;
				}

				this.ordersId = e.ordersId;
				this.getCommondityList(e.ordersId);
			}
			this.getPingLunList();
		},
		onPageScroll: function(e) {
			this.scrollTop = e.scrollTop > 200;
		},
		onShareAppMessage(res) {
			const campaignId = this.tsfyCampaignId || this.$queue.getData('tsfyCampaignId') || '';
			const inviteId = this.userByinvitationId || this.$queue.getData('userByinvitationId') || '';
			let path = '/zysc/index/commoditydetail?ordersId=' + this.ordersId;
			if (campaignId) {
				path += '&tsfyCampaignId=' + campaignId;
			}
			if (inviteId) {
				path += '&userByinvitationId=' + inviteId;
			}
			return {
				path: path,
				title: '在售价' + this.ordersMoney + '   ' + this.ordersList.title,
				imageUrl: this.imageView[0]
			}
		},
		methods: {
			closeGG(type) {
				if (this.checkStatus != 1) {
					this.$queue.showToast('当前商品已下架，请重新选择商品！');
					setTimeout(d => {
						uni.switchTab({
							url: '/pages/index/index'
						})
					}, 1500)
					return;
				}
				if (type == 1) {
					this.ShopCartOrMoney = '加入购物车';
				} else if (type == 2) {
					this.ShopCartOrMoney = '立即购买';
				}
				this.shopCartShare('quan');
			},
			closeGuige() {
				this.$refs.popus.close();
			},
			shareUser() {
				let userId = this.$queue.getData('userId');
				if (userId) {
					uni.navigateTo({
						url: '/member/yao'
					});
				} else {
					uni.navigateTo({
						url: '/member/register'
					});
				}
			},
			goShopCar() {
				let userId = this.$queue.getData('userId');
				if (userId) {
					uni.switchTab({
						url: '/pages/cart/index'
					})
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
			},
			goShouye() {
				uni.switchTab({
					url: '/pages/index/index'
				})
			},
			goMaijia() {
				let userId = this.$queue.getData('userId');
				if (userId) {
					if (this.checkStatus != 1) {
						this.$queue.showToast('当前商品已下架，请重新选择商品！');
						setTimeout(d => {
							uni.switchTab({
								url: '/pages/index/index'
							})
						}, 1500)
						return;
					}
					uni.navigateTo({
						url: '/package/pages/chat/chat?className=shop&title=' + this.ordersList.title +
							'&ordersId=' + this
							.ordersId + '&image=' + this.attrValuecoverImg +
							'&money=' + this.ordersMoney + '&sales=' + this.ordersList.sales
					});
				} else {
					this.loginS();
				}
			},
			goPingLunList() {
				if (this.checkStatus != 1) {
					this.$queue.showToast('当前商品已下架，请重新选择商品！');
					setTimeout(d => {
						uni.switchTab({
							url: '/pages/index/index'
						})
					}, 1500)
					return;
				}
				uni.navigateTo({
					url: './pinglunList?id=' + this.ordersId
				});
			},
			getPingLunList() {
				this.$Request.getT('/selfGoodsComment/list?page=0&size=1&scoreType=0&goodsId=' + this.ordersId).then(
					res => {
						if (res.status === 0) {
							const content = (res.data && res.data.content) ? res.data.content : [];
							content.forEach(d => {
								if (d.img && typeof d.img === 'string') {
									d.img = d.img.split(',');
								} else if (!Array.isArray(d.img)) {
									d.img = [];
								}
							});
							this.pinglunList = content;
							this.totalElements = res.data.totalElements;
						}
					});
			},
			//获取用户信息
			getUserInfo(userId) {
				this.$Request.getT('/user/' + userId).then(res => {
					if (res.status === 0) {
						this.$queue.setData('image_url', res.data.image_url);
						this.$queue.setData('relation_id', res.data.relationId);
						this.$queue.setData('nickName', res.data.nickName);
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
			goShopCart() {
				this.showGG = false;
				let token = this.$queue.getData('token');
				if (token) {
					if (this.checkStatus != 1) {
						this.$queue.showToast('当前商品已下架，请重新选择商品！');
						setTimeout(d => {
							uni.switchTab({
								url: '/pages/index/index'
							})
						}, 1500)
						return;
					}
					if (this.ordersList.attr.length === 0) {
						this.ShopCartOrMoney = '加入购物车';
						this.shopCartShare('quan');
					} else {
						this.ShopCartOrMoney = '加入购物车';
						this.$refs.popus.open();
					}

				} else {
					this.loginS();
				}
			},

			checkState(item, index, ind) {
				this.number = 1;
				this.attrValue[index].detail.forEach(d => {
					d.state = '';
				})

				this.checkStateList[index].name = item.name;
				this.attrValue[index].goodsId = index;
				this.attrValue[index].attrId = ind;
				this.attrValue[index].detail[ind].state = '123';
				this.checkString = '';
				this.checkStateList.forEach(d => {
					if (d.name) {
						if (this.checkString) {
							this.checkString = this.checkString + ',' + d.name;
						} else {
							this.checkString = d.name;
						}

					}
				});
				this.guigeName = this.checkString;
				console.log(this.ordersList.sku)
				for (var i = 0; i < this.ordersList.sku.length; i++) {
					let d = this.ordersList.sku[i];
					if (d.detailJson == this.checkString) {
						if (d.stock > 0) {
							if (this.isAgency == 1) {
								this.numberMoney = d.agencyPrice;
								this.numberMoney1 = d.agencyPrice;
							} else {
								if (this.relation) {
									this.numberMoney = d.memberPrice;
									this.numberMoney1 = d.memberPrice;
								} else {
									this.numberMoney = d.skuPrice;
									this.numberMoney1 = d.skuPrice;
								}
							}
							this.Maxnumber = d.stock;
							this.skuId = d.id;
							this.attrValuecoverImg = d.skuImg;
							this.CheckattrValue = true;
						} else {
							this.Maxnumber = 0;
							this.CheckattrValue = false;
							this.$queue.showToast('库存不足请选择其他的类型')
						}
						break
					} else {
						this.CheckattrValue = false;
					}
				}
			},
			jian() {
				if (this.CheckattrValue) {
					if (this.number != 1) {
						let number = this.number - 1
						this.number = number
						this.numberMoney = parseFloat(this.numberMoney - this.numberMoney1).toFixed(2);
					}
				} else {
					this.$queue.showToast('请先选择正确的商品规格');
				}
			},
			jia() {
				if (this.CheckattrValue) {
					let number = this.number + 1
					if (number <= this.Maxnumber) {
						this.number = number
						this.numberMoney = parseFloat(this.numberMoney1 * number).toFixed(2);
					} else {
						this.$queue.showToast('商品只能买这么多了');
					}
				} else {
					this.$queue.showToast('请先选择正确的商品规格');
				}
			},
			//购买商品
			payGoods() {
				let token = this.$queue.getData('token');
				this.showGG = false;
				if (token) {
					if (this.checkStatus != 1) {
						this.$queue.showToast('当前商品已下架，请重新选择商品！');
						setTimeout(d => {
							uni.switchTab({
								url: '/pages/index/index'
							})
						}, 1500)
						return;
					}
					this.ShopCartOrMoney = '立即购买';
					if (this.ordersList.attr.length === 0) {
						this.shopCartShare('quan');
					} else {
						this.$refs.popus.open();
					}
				} else {
					this.loginS();
				}
			},
			openPopus() {
				this.payGoods()
			},
			hindPopus() {
				this.$refs.popus.close();
			},
			navigate(attrs) {
				const href = attrs && attrs.href;
				if (!href) {
					return;
				}
				// #ifdef H5
				window.location.href = href;
				//#endif

				//#ifdef APP-PLUS
				setTimeout(function() {
					plus.runtime.openURL(href);
				}, 500);
				// #endif
			},
			getCommondityList(id) {
				uni.showLoading({
					title: '加载中...'
				});
				let isAgency = this.$queue.getData("isAgency");
				this.$Request.getT('/goods/find?id=' + id).then(res => {
					if (res.status === 0) {
						this.imageView = [];
						this.ordersList = {};
						this.attrValue = [];
						this.checkStateList = [];
						this.checkStatus = res.data.status;
						if (isAgency == 1) {
							this.ordersMoney = res.data.agencyPrice;
							this.numberMoney = res.data.agencyPrice;
						} else if (this.relation) {
							this.ordersMoney = res.data.memberPrice;
							this.numberMoney = res.data.memberPrice;
						} else {
							this.ordersMoney = res.data.price;
							this.numberMoney = res.data.price;
						}
						if (res.data.attr.length > 0) {
							res.data.attr[0].attrValue.forEach(d => {
								let data = {
									name: ''
								}
								this.checkStateList.push(data);
								let detail = [];
								d.detail.split(',').forEach(d => {
									let data = {
										name: '',
										state: ''
									}
									data.name = d;
									detail.push(data);
								});
								d.detail = detail;
								d.attrId = '';
								d.goodsId = '';
								this.attrValue.push(d);
							});
						}
						res.data.sales = res.data.sales > 10000 ? (res.data.sales / 10000).toFixed(1) + '万' : res
							.data.sales;
						this.ordersList = res.data;
						this.imageView = res.data.img.split(',');
						this.attrValuecoverImg = res.data.coverImg;
					}
					uni.hideLoading();
					this.showPage = true;
				});
			},
			selectPhoto(item) {
				let imgsArray = [];
				imgsArray[0] = item;
				uni.previewImage({
					current: 0,
					urls: imgsArray
				});
			},
			/* 预览照片 */
			previewPhoto(index) {
				uni.previewImage({
					current: this.imageView[index],
					urls: this.imageView,
					longPressActions: {
						itemList: ['保存图片'],
						success: function(res) {
							uni.getImageInfo({
								src: this.imageView[res.index],
								success: function(image) {
									uni.saveImageToPhotosAlbum({
										filePath: image.path,
										success: function() {
											uni.showToast({
												title: '图片保存成功',
												icon: 'none',
												duration: 3000
											});
										}
									});
								}
							});
						}
					}
				});
			},
			shopCartShare: function(type) {
				let token = this.$queue.getData('token');
				let userId = this.$queue.getData('userId');
				if (!token) {
					this.loginS();
					return;
				}
				if (this.checkStatus != 1) {
					this.$queue.showToast('当前商品已下架，请重新选择商品！');
					setTimeout(d => {
						uni.switchTab({
							url: '/pages/index/index'
						})
					}, 1500)
					return;
				}
				this.$queue.remove("userByinvitationId");
				if (this.ordersList.attr.length > 0) {
					if (this.checkString == '' || !this.CheckattrValue) {
						this.$queue.showToast('请选择正确的商品规格');
						return;
					}
					this.showGG = false;
					this.hindPopus();
					if (this.ShopCartOrMoney == '立即购买') {
						uni.navigateTo({
							url: '../member/order?id=' + this.ordersId + '&userByinvitationId=' +
								this.userByinvitationId + '&tsfyCampaignId=' + (this.tsfyCampaignId || this
									.$queue.getData('tsfyCampaignId') || '') + '&numberMoney=' + this
								.numberMoney1 +
								'&checkString=' +
								this.checkString + '&number=' + this.number + '&money=' + this.numberMoney +
								'&skuId=' + this.skuId + '&attrValuecoverImg=' + this.attrValuecoverImg +
								'&title=' + this.ordersList.title
						});
					} else {
						let data = {
							userId: userId,
							skuId: this.skuId,
							goodsId: this.ordersId,
							number: this.number
						}
						this.$Request.postJson('/selfCart/save', data).then(res => {
							if (res.status === 0) {
								this.$queue.showToast('加入成功');
							}
						});
					}
					return;
				}
				if (this.ordersList.sku[0].stock < 1) {
					this.$queue.showToast('库存不足，请稍后在来购买吧！');
					return;
				}
				this.showGG = false;
				if (this.ShopCartOrMoney == '立即购买') {
					const money = this.relation ? this.ordersList.sku[0].memberPrice : this.ordersList.sku[0].skuPrice;
					uni.navigateTo({
						url: '../member/order?id=' + this.ordersId + '&userByinvitationId=' +
							this.userByinvitationId + '&tsfyCampaignId=' + (this.tsfyCampaignId || this.$queue
								.getData('tsfyCampaignId') || '') + '&money=' + money + '&maxNumber=' + this
							.ordersList.sku[
								0].stock
					});
					return;
				}
				let data = {
					userId: userId,
					skuId: this.ordersList.sku[0].id,
					goodsId: this.ordersId,
					number: this.number
				}
				this.$Request.postJson('/selfCart/save', data).then(res => {
					if (res.status === 0) {
						this.$queue.showToast('加入成功');
					}
				});
			},
			loginS() {
				this.$queue.setData('href', '/zysc/index/commoditydetail?ordersId=' + this.ordersId);
				uni.navigateTo({
					url: '/member/register'
				});
			},
		}
	};
</script>

<style lang="scss" scoped>
	@import '../../static/css/index.css';

	page {
		background: #F2F6FC;
	}

	.topInfo {
		width: 100%;
		height: auto;
		margin-top: -40rpx;
		position: relative;
		z-index: 100;

		.topInfo-box {
			width: 686rpx;
			height: auto;
			background-color: #FFFFFF;
			border-radius: 24rpx;
			padding: 30rpx;

		}

		.topInfo-box-price {
			.topInfo-box-price-l {
				color: #FE5A0C;
				font-size: 48rpx;
				font-weight: bold;
				line-height: 1;

				text {
					font-size: 30rpx;
					margin-right: 4rpx;
				}
			}

			.topInfo-box-price-r {
				font-size: 24rpx;
				color: #999999;
			}
		}

		.topInfo-box-txt {
			font-weight: bold;
			font-size: 32rpx;
			color: #333333;
			margin-top: 20rpx;
		}

		.topInfo-box-tips {
			font-weight: 400;
			font-size: 26rpx;
			color: #666666;
			margin-top: 10rpx;
		}
	}

	.tsfy-guide-card {
		margin: 20rpx 32rpx 0;
		padding: 28rpx 20rpx 32rpx;
		background: #FFFFFF;
		border-radius: 24rpx;
	}

	.tsfy-guide-card__head {
		display: flex;
		align-items: baseline;
		flex-wrap: wrap;
		gap: 12rpx 16rpx;
		margin-bottom: 28rpx;
	}

	.tsfy-guide-card__title {
		font-size: 30rpx;
		font-weight: 700;
		color: #222222;
		line-height: 1.3;
	}

	.tsfy-guide-card__desc {
		font-size: 24rpx;
		color: #FE580D;
		line-height: 1.4;
	}

	.tsfy-guide-card__flow {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
	}

	.tsfy-guide-card__step {
		flex: 1;
		display: flex;
		flex-direction: column;
		align-items: center;
		min-width: 0;
	}

	.tsfy-guide-card__icon {
		width: 64rpx;
		height: 64rpx;
	}

	.tsfy-guide-card__arrow {
		width: 36rpx;
		height: 24rpx;
		margin-top: 20rpx;
		flex-shrink: 0;
	}

	.tsfy-guide-card__label {
		margin-top: 12rpx;
		font-size: 22rpx;
		color: #FE580D;
		line-height: 1.3;
		text-align: center;
	}

	.detail-comment-card {
		margin: 20rpx 32rpx 0;
		padding: 28rpx 24rpx 30rpx;
		background: #FFFFFF;
		border-radius: 24rpx;
	}

	.detail-comment-card__header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 20rpx;
	}

	.detail-comment-card__title {
		font-size: 32rpx;
		line-height: 44rpx;
		font-weight: 700;
		color: #222222;
	}

	.detail-comment-card__more {
		display: flex;
		align-items: center;
		flex-shrink: 0;
		font-size: 26rpx;
		color: #999999;
	}

	.detail-comment-card__more-icon {
		margin-left: 10rpx;
	}

	.detail-comment-item {
		margin-top: 26rpx;
	}

	.detail-comment-item__meta {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
	}

	.detail-comment-item__user {
		min-width: 0;
		flex: 1;
		display: flex;
		align-items: center;
	}

	.detail-comment-item__avatar {
		width: 72rpx;
		height: 72rpx;
		border-radius: 50%;
		flex-shrink: 0;
		background: #f4f4f4;
	}

	.detail-comment-item__name {
		min-width: 0;
		margin-left: 16rpx;
		font-size: 28rpx;
		font-weight: 600;
		color: #333333;
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}

	.detail-comment-item__time {
		flex-shrink: 0;
		font-size: 24rpx;
		color: #999999;
		line-height: 34rpx;
	}

	.detail-comment-item__content {
		margin-top: 18rpx;
		font-size: 28rpx;
		line-height: 42rpx;
		color: #666666;
		word-break: break-all;
	}

	.detail-comment-item__gallery {
		display: flex;
		flex-wrap: wrap;
		gap: 12rpx;
		margin-top: 18rpx;
	}

	.detail-comment-item__image {
		width: 198rpx;
		height: 198rpx;
		border-radius: 12rpx;
		background: #f6f6f6;
	}

	.view_item {
		width: 100%;
		// height: 60rpx;
		// line-height: 60rpx;
	}

	.item_view {
		// float: right;
		width: 100%;
		display: flex;

		image {
			height: 24rpx;
			width: 24rpx;
			// margin-top: 13px;
			margin-right: 10rpx;
		}
	}

	.item_view_name2 {
		color: #333333;
		font-size: 28rpx;
		letter-spacing: 54rpx;
		font-family: PingFang SC;
		font-weight: bold;
	}

	.item_view_name {
		color: #333333;
		font-size: 28rpx;
		font-family: PingFang SC;
		font-weight: bold;
	}

	.item_view_name1 {
		font-size: 28rpx;
		font-family: PingFang SC;
		font-weight: 500;
		color: #666666;
	}


	.goods-detail-section {
		width: 100%;
		padding: 20rpx 32rpx 30rpx;
		box-sizing: border-box;
		margin-bottom: 120rpx;
	}

	.goods-detail-card {
		width: 100%;
		background: #FFFFFF;
		border-radius: 28rpx;
		overflow: hidden;
	}

	.goods-detail-card__title {
		height: 98rpx;
		line-height: 98rpx;
		text-align: center;
		font-size: 42rpx;
		font-weight: 700;
		color: #222222;
		border-bottom: 1rpx solid #f1f1f1;
	}

	.goods-detail-card__content {
		width: 100%;
		background: #FFFFFF;
		overflow: hidden;
		padding: 0 24rpx 24rpx;
		box-sizing: border-box;
	}

	.goods-detail-card__content :deep(*) {
		max-width: 100% !important;
		box-sizing: content-box;
	}

	.goods-detail-card__content :deep(img) {
		display: block;
		width: 100% !important;
		height: auto !important;
	}

	.goods-detail-card__content :deep(image) {
		display: block;
		width: 100% !important;
		height: auto !important;
	}

	.detail-buy-bar {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 12rpx 18rpx calc(12rpx + env(safe-area-inset-bottom));
		gap: 18rpx;
	}

	.detail-buy-bar__nav {
		display: flex;
		align-items: center;
		gap: 26rpx;
		flex-shrink: 0;
	}

	.detail-buy-bar__nav-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		font-size: 22rpx;
		line-height: 30rpx;
		color: #b8b8b8;
	}

	.detail-buy-bar__nav-image {
		width: 42rpx;
		height: 42rpx;
	}

	.detail-buy-bar__nav-item text {
		margin-top: 4rpx;
	}

	.detail-buy-bar__actions {
		flex: 1;
		display: flex;
		align-items: stretch;
		height: 76rpx;
		border-radius: 38rpx;
		overflow: hidden;
		background: #fff1e8;
	}

	.detail-buy-bar__action {
		flex: 1;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 28rpx;
		font-weight: 500;
	}

	.detail-buy-bar__action--cart {
		color: #ff6f1f;
		background: #fff1e8;
	}

	.detail-buy-bar__action--buy {
		color: #ffffff;
		background: linear-gradient(90deg, #ff9a17 0%, #ff6a17 100%);
	}

	.sku-popup {
		width: 100%;
		background: #ffffff;
		border-top-left-radius: 28rpx;
		border-top-right-radius: 28rpx;
		padding: 32rpx 28rpx calc(48rpx + env(safe-area-inset-bottom));
		position: relative;
	}

	.sku-popup__close {
		position: absolute;
		top: 22rpx;
		right: 22rpx;
		width: 56rpx;
		height: 56rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		border-radius: 50%;
		background: #f6f6f6;
		z-index: 2;
	}

	.sku-popup__header {
		display: flex;
		align-items: flex-start;
		padding-right: 72rpx;
	}

	.sku-popup__image {
		width: 180rpx;
		height: 180rpx;
		border-radius: 16rpx;
		flex-shrink: 0;
		background: #f6f6f6;
	}

	.sku-popup__summary {
		margin-left: 20rpx;
		margin-top: 12rpx;
		min-width: 0;
		flex: 1;
	}

	.sku-popup__title {
		line-height: 42rpx;
	}

	.sku-popup__meta {
		display: flex;
		align-items: center;
		margin-top: 14rpx;
	}

	.sku-popup__price {
		font-size: 30rpx;
		font-weight: 600;
		color: #ff4733;
	}

	.sku-popup__stock {
		margin-left: 20rpx;
		font-size: 24rpx;
		color: #666666;
	}

	.sku-popup__tip {
		margin-top: 12rpx;
		font-size: 26rpx;
		color: #666666;
	}

	.sku-popup__group-title {
		margin-top: 44rpx;
		font-size: 30rpx;
		font-weight: 600;
		color: #111111;
	}

	.sku-popup__options {
		display: flex;
		flex-wrap: wrap;
		margin-left: -10rpx;
	}

	.sku-popup__option-wrap {
		display: flex;
		flex-wrap: wrap;
	}

	.sku-popup__count-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-top: 44rpx;
	}

	.sku-popup__count-label {
		font-size: 30rpx;
		font-weight: 600;
		color: #111111;
	}

	.sku-stepper {
		display: flex;
		align-items: center;
		gap: 18rpx;
	}

	.sku-stepper__btn {
		width: 56rpx;
		height: 56rpx;
		border-radius: 50%;
		background: #f3f3f3;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 36rpx;
		line-height: 1;
		color: #666666;
	}

	.sku-stepper__value {
		min-width: 52rpx;
		text-align: center;
		font-size: 28rpx;
		font-weight: 500;
		color: #333333;
	}

	.sku-popup__single-action {
		margin-top: 44rpx;
		height: 76rpx;
		line-height: 76rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		border-radius: 38rpx;
		background: linear-gradient(90deg, #ff9a17 0%, #ff6a17 100%);
		color: #ffffff;
		font-size: 28rpx;
		font-weight: 500;
	}

	.sku-popup__actions {
		display: flex;
		align-items: stretch;
		margin-top: 44rpx;
		height: 76rpx;
		border-radius: 38rpx;
		overflow: hidden;
		background: #fff1e8;
	}

	.sku-popup__action {
		flex: 1;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 28rpx;
		font-weight: 500;
	}

	.sku-popup__action--cart {
		color: #ff6f1f;
		background: #fff1e8;
	}

	.sku-popup__action--buy {
		color: #ffffff;
		background: linear-gradient(90deg, #ff9a17 0%, #ff6a17 100%);
	}

	.cantuan_btn {
		width: 150rpx;
		height: 50rpx;
		font-size: 24rpx;
		color: #FFFFFF;
		background: #FF0000;
		line-height: 50rpx;
		margin-left: 20rpx;
		margin-top: 7rpx;
	}

	.bimailiyou_view {
		margin: 20rpx 0rpx;
		// border-radius: 24rpx;
		background-color: #FFFFFF;
		padding: 30rpx 30rpx;
		// position: relative;



		.item_name {
			display: flex;
			justify-content: space-between;
		}
	}

	.goods_desc {
		font-size: 24rpx;
		line-height: 48rpx;
		padding: 10rpx 20rpx;
		color: #888888;
		padding-bottom: 16rpx;
		padding-top: 20rpx;
	}

	.goods_reco1 {
		background: #FFFFFF;
		display: flex;
		background-color: #F2F2F2;
		width: 100%;
		// position: relative;
		border-radius: 8rpx;
		margin-top: 20rpx;
	}

	.goods_reco1_image {
		width: 14rpx;
		height: 12rpx;
		display: block;
		position: absolute;
		top: -12rpx;
		left: 34rpx
	}


	.goods-info-title {
		width: 686rpx;
		text-align: center;
		height: 80rpx;
		line-height: 80rpx;
		color: #333333;
		font-size: 32rpx;
		font-weight: bold !important;

	}

	.fenxiang_view {
		width: 120rpx;
		height: 48rpx;
		text-align: center;
		line-height: 48rpx;
		margin-left: 20rpx;
		margin-top: -10rpx;
	}

	.juan_item {
		font-size: 26rpx;
		color: #FB2C1C;
		margin: 6rpx 10rpx;
		border: 2rpx solid #FB2C1C;
		border-radius: 7rpx;
		width: max-content;
		text-align: center;
		padding: 1rpx 10rpx 1rpx 10rpx;
	}

	.price1 {
		font-size: 24rpx;
		color: grey;
		text-decoration: line-through;
		margin-left: 16rpx;
	}

	.huiyuan_view1 {
		background: #333333;
		padding: 16rpx;
		display: flex;
		font-size: 28rpx;

		image {
			width: 40rpx;
			height: 35rpx;
			display: block;
			margin-top: 10rpx;
			margin-right: 17rpx;
		}
	}

	.vip-card-box {
		width: 93%;
		margin: 0 auto;
		height: 80rpx;
		overflow: hidden;
		background: #F7F7F7;
		border-radius: 15rpx;
		// position: relative;
		// top: -160rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;

		text {
			font-size: 22rpx;
			font-family: PingFang SC;
			font-weight: 500;
			color: #666666;
		}

		.card-bg {
			width: 440rpx;
			height: 320rpx;
		}

		.b-btn {
			width: 160rpx;
			height: 55rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 26rpx;
			font-family: PingFang SC;
			font-weight: bold;
			color: #333333;
			z-index: 1;
			// margin-right: 20rpx;
		}

		.b-btn image {
			width: 30rpx;
			height: 30rpx;
			margin-top: 5rpx;
		}

		.tit {
			font-size: 14px;
			color: #666666;
			margin-left: 20rpx;
			display: flex;
			align-items: center;

			image {
				width: 40rpx;
				height: 40rpx;
			}
		}

	}

	.yticon {
		font-size: 33rpx;
		font-weight: bold;
		margin-right: 10rpx;
	}

	.detail_head {
		border-radius: 15rpx;
		background-color: #FFFFFF;
		// width: 96%;
		// margin: 0 auto;
		// box-shadow: 0rpx 5rpx 10rpx 2rpx #e5e5e5;
		// margin-bottom: 20rpx;
		// position: relative;
		// top: -145rpx;
	}

	.huiyuan_view {
		background: #333333;
		padding: 8px;
		display: flex;
		font-size: 14px;
		font-weight: bold
	}

	.vipicon {
		width: 57rpx;
		height: 28rpx;
		display: block;
		margin-top: 16rpx;
		margin-right: 17rpx;
	}

	.vipName {
		color: #FCDFB8;
		width: 74%;
		line-height: 60rpx
	}

	.vip_itemview {
		// position: relative;
		margin-top: 4rpx;
	}

	.vip_itemview_icon {
		width: 130rpx;
		height: 50rpx;
	}

	/* .xinrenhongbao image {
		animation: myfirst 1s infinite;
	}

	@keyframes myfirst {
		0% {
			transform: translate(0px, 0px);
		}

		50% {
			transform: translate(0px, -15px);
		}

		100% {
			transform: translate(0px, 0px);
		}
	} */

	/* 星星 */
	@font-face {
		font-family: uniicons;
		font-weight: normal;
		font-style: normal;
		src: url('https://img-cdn-qiniu.dcloud.net.cn/fonts/uni.ttf') format('truetype');
	}

	.ping-view2 {
		font-size: 24rpx;
		color: #999999;
		margin-top: 20rpx;
	}

	.feedback-star {
		font-family: uniicons;
		margin-left: 18rpx;
		color: #999999;
	}

	.feedback-star-view {
		margin-left: 0rpx;
		margin-top: -2rpx;
	}

	.feedback-star:after {
		content: '\e408';
	}

	.feedback-star.active {
		color: #FF440C;
	}

	.feedback-star.active:after {
		content: '\e438';
	}

	/* 星星 */

	.view_button {
		margin-bottom: 10rpx;
		padding-left: 24rpx;
		float: right;
		line-height: 45rpx;
		font-size: 24rpx;
		width: 140rpx;
		height: 45rpx;
		// box-shadow: rgba(183, 183, 183, 0.3) 1px 1px 10px 1px;
		border-radius: 100rpx;
		color: #101010;
		background: #FFE2E2;
		margin-top: 15rpx;
	}

	.swiper-container {
		min-height: 48vh;
	}

	button {
		font-size: 14px;
	}

	button::after {
		border: none;
	}


	.is-response {
		height: 100% !important;
	}

	.shouc image {
		width: 34rpx;
		height: 34rpx;
	}

	.box1 {
		// display: inline-block;
		// padding: 5rpx 20rpx;
		// background: #F2F2F2;
		// border-radius: 50rpx;
		border: 1rpx solid #e10a07;
		// margin-top: 20rpx;
	}

	.box2 {
		display: inline-block;
		padding: 5rpx 20rpx;
		margin-top: 20rpx;
		background: #F2F2F2;
		border-radius: 50rpx;
		margin-top: 20rpx;
		margin-right: 20rpx;
	}

	.leftTop {
		position: fixed;
		right: 1rpx;
		bottom: 150rpx;
		z-index: 99;
		/* #ifdef MP-WEIXIN */
		right: 1rpx;
		/* #endif */
		/* #ifndef MP-WEIXIN */
		right: 20rpx;
		/* #endif */
	}
</style>
