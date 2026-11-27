<template>
	<view style="padding-bottom: 80px;">
		<view style="background: #FFFFFF;margin: 30rpx; border-radius: 20rpx;" @tap='goEditAddress'
			v-if="isExpress === 1">
			<view style="display: flex;padding: 30rpx 0rpx 20rpx;align-items: center;justify-content: space-between;">
				<view style="margin-left: 30rpx;width: 90%;" v-if="checkAddress">
					<view
						style="display: flex;color: #333333;align-items: center;font-family: PingFang SC;font-weight: bold;color: #000000;font-size: 30rpx;">
						<view style="margin-right: 50rpx;">{{consignee}}</view>
						<view style="margin-left: 10rpx;">{{mobile}}</view>
					</view>
					<view v-if="consignee" class="orderadd">
						{{provinces}}{{citys}}{{district}}{{detail}}
					</view>
				</view>
				<view v-if="checkAddress == false" style="margin-left: 20rpx;width: 80%;">
					暂无地址信息，请添加地址信息</view>
				<u-icon style="margin-right: 30rpx;flex-shrink: 0;" name="arrow-right" color="#333333" size="18"></u-icon>
			</view>
		</view>
		<view style="height: max-content;background: #FFFFFF;margin: 30rpx; padding: 10rpx;border-radius: 20rpx;">
			<view style="display: flex;padding: 20rpx;">
				<image :src="attrValuecoverImg" style="width: 200rpx; height: 200rpx;border-radius: 4px;"
					mode="aspectFill"></image>
				<view style="width: 65%;margin-left: 20rpx;">
					<view
						style="font-size: 28rpx;color: #333333;overflow: hidden;text-overflow: ellipsis;display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 1;max-height: 40rpx;line-height: 40rpx;">
						{{title}}
					</view>
					<view style="display: flex;width: 90%;" v-if="checkString != ''">
						<!-- <view style="font-size: 24rpx;color: #333333;margin-top: 25rpx;">商品规格:</view> -->
						<view class="ordertype">
							{{checkString}}
						</view>
					</view>
					<view style="display: flex;margin-top: 7rpx;">
						<view :style="checkString != '' ? 'display: flex;width: 90%;margin-top: 10rpx;justify-content: stretch;align-items: center;'
						: 'display: flex;width: 90%;margin-top: 30rpx;justify-content: stretch;align-items: center;'">
							<view style="font-size: 38rpx;color: #FF6027;margin-top: 13px;font-weight: 600;"><text
									class="doll">¥</text>
								{{money}}
							</view>
							<view style="font-size: 20rpx;color: #666666;margin-top: 30rpx;margin-left: 15rpx;">
								x{{number}}</view>
						</view>
					</view>
				</view>
			</view>
			<view style="display: flex;padding: 15rpx 0rpx 15rpx 30rpx;">
				<view style="font-size: 30rpx;color: #333333;width: 25%;">备注</view>
				<input type="text"
					style="width: 70%;font-size: 30rpx;color: #999999;margin-left: 10rpx;text-align: right;"
					v-model="descrition" placeholder="请填写备注(选填)" placeholder-style="color:#CCCCCC" />
			</view>
		</view>
		<view class="order_box">
			<view style="display: flex;padding: 20rpx;justify-content: space-between;" v-if="CouponIssueList.length> 0"
				@tap='showLingJuan()'>
				<view style="font-size: 30rpx;color: #333333;">优惠券</view>
				<view class="youhui_you">
					{{couponName||'无可用'}}
					<image
						src="../../static/img/remote/api/9a7ea5f18fae76c2f9c9d5b3e8323f4e.png"
						class="youhui_img"></image>
				</view>
			</view>
		</view>

		<view style="background: #FFFFFF;margin: 30rpx; border-radius: 20rpx;" v-if="payList.length > 0">
			<view style="display: flex;align-items: center;" v-for="(item,index) in payList" :key='index'>
				<view style="display: flex;width: 100%;padding: 20rpx;height: 90rpx;align-items: center;"
					v-if="item.name != '钱包零钱'">
					<image :src="item.image" style="width: 50rpx;height: 50rpx;border-radius: 50rpx;"></image>
					<view style="font-size: 28rpx;color: #333333;margin-left: 20rpx;width: 70%;">{{item.name}}</view>
					<radio-group name="openWay" style="margin-left: 50rpx;" @tap='selectWay(item.id)'>
						<label class="tui-radio">
							<radio color="#FF332F" :checked="openWay === item.id ? true : false" />
						</label>
					</radio-group>
				</view>
				<view style="display: flex;width: 100%;padding: 20rpx;height: 90rpx;align-items: center;"
					v-if="lingqian != 0 && item.name == '钱包零钱'">
					<image :src="item.image" style="width: 50rpx;height: 50rpx;border-radius: 50rpx;"></image>
					<view style="font-size: 28rpx;color: #333333;margin-left: 20rpx;width: 70%;">
						{{item.name}}({{lingqian}})
					</view>
					<radio-group name="openWay" style="margin-left: 50rpx;" @tap='selectWay(item.id)'>
						<label class="tui-radio">
							<radio color="#FF332F" :checked="openWay === item.id ? true : false" />
						</label>
					</radio-group>
				</view>
			</view>
		</view>

		<uni-popup ref="popusLingJuan" type="bottom">
			<view class="coupon-popup">
				<view class="coupon-popup__header">
					<view class="coupon-popup__title">优惠券</view>
					<view class="coupon-popup__close" @tap="$refs.popusLingJuan.close()">×</view>
				</view>
				<view class="coupon-popup__toolbar">
					<view class="coupon-popup__tip">选择一张当前订单可用的优惠券</view>
					<view class="coupon-popup__skip" @tap="clearCoupon">不使用优惠券</view>
				</view>
				<scroll-view scroll-y="true" class="coupon-popup__scroll">
					<view class="coupon-card" v-for='(item,index) in CouponIssueList' :key='index'>
						<view class="coupon-card__left">
							<view class="coupon-card__amount"><text class="coupon-card__unit">￥</text>{{item.lessMoney}}
							</view>
							<view class="coupon-card__condition">满{{item.minMoney}}可用</view>
						</view>
						<view class="coupon-card__divider"></view>
						<view class="coupon-card__main">
							<view class="coupon-card__name">满{{item.minMoney}}减{{item.lessMoney}}</view>
							<view class="coupon-card__time">有效期至 {{item.failureTime}}</view>
						</view>
						<view class="coupon-card__action" @tap='lingJuan(item)'>立即使用</view>
					</view>
				</scroll-view>
			</view>
		</uni-popup>
		<view style="display: flex;background-color: #FFFFFF;width: 100%;height: 100rpx;position: fixed;bottom: 0rpx;">
			<view
				style="display: flex;font-size: 28rpx;color: #333333;padding: 25rpx 0 10rpx 20rpx;width: 75%;align-items: center;">
				<view style="font-size: 28rpx;color: #333333;padding: 5rpx 0 10rpx 10rpx;">合计：</view>
				<view
					style="font-family: PingFang SC;font-size: 40rpx;color: #FF6027;padding: 0rpx 0 10rpx 10rpx;font-weight: bold;">
					<text style="font-size: 28rpx;">¥</text>
					<text>{{price+ postagePrice}}</text>
				</view>
			</view>
			<view class="flex align-center justify-center"
				style="background: linear-gradient(90deg, #FD8D08 0%, #FE570D 100%);width: 35%;color: #FFFFFF;text-align: center;"
				@tap='goPay'>确认支付</view>
		</view>

	</view>
</template>

<script>
	export default {
		data() {
			return {
				latitude: '',
				longitude: '',
				payid: '',
				descrition: '',
				number: 1,
				money: 0,
				consignee: '',
				provinces: '',
				commissionPrice: 0,
				id: 0,
				price: 0,
				couponName: '点击选择优惠券',
				couponUserId: '',
				postagePrice: 0,
				title: '',
				CouponIssueList: [],
				attrValuecoverImg: '',
				isExpress: 0,
				checkString: '',
				detail: '',
				isAgency: 0,
				skuId: 0,
				lessMoney: 0,
				maxNumber: 0,
				mobile: '',
				list: {},
				editAddress: {},
				userByinvitationId: '',
				tsfyCampaignId: '',
				checkAddress: false,
				openWay: 0,
				payMoney: 0,
				lingqian: 0.00,
				payNum: '',
				lingqianImage: '../../static/img/remote/api/lingqian.png',
				zhifubaoImage: '../../static/img/remote/api/1137f42c4cf84c6f94f2662c8dabea8a.png',
				weixinimg: '../../static/img/remote/api/4c05193242c1fb374402de032dd6fb28.png',
				payList: [],
				relation: false,
				distance: '',
				distanceMoney: 0,
				district: '',
				citys: '',
			}
		},
		onShow() {
			const relationId = this.$queue.getData('relation_id');
			let memer = this.$queue.getData('memer');
			if (relationId && relationId !== 'undefined') {
				if (memer && memer > 0) {
					this.relation = true;
				} else {
					this.relation = false;
				}
			} else {
				this.relation = false;
			}

			this.isAgency = this.$queue.getData('isAgency');
			this.editAddress = this.$queue.getData('EditAddress');
			if (this.editAddress) {
				this.checkAddress = true;
				this.latitude = this.editAddress.latitude;
				this.longitude = this.editAddress.longitude;
				this.detail = this.editAddress.detail;
				this.consignee = this.editAddress.consignee;
				this.mobile = this.editAddress.mobile;
				this.provinces = this.editAddress.provinces;
				this.citys = this.editAddress.city;
				this.district = this.editAddress.district;
				this.getgps()
			} else {
				this.getAddressList();
			}
		},
		onLoad(d) {
			if (d.id) {
				if (d.maxNumber) {
					this.maxNumber = parseFloat(d.maxNumber);
				}
				this.id = d.id;
				if (d.tsfyCampaignId) {
					this.tsfyCampaignId = d.tsfyCampaignId;
					this.$queue.setData('tsfyCampaignId', d.tsfyCampaignId);
				} else {
					this.tsfyCampaignId = this.$queue.getData('tsfyCampaignId') || '';
				}
				if (d.userByinvitationId) {
					this.userByinvitationId = d.userByinvitationId;
				}
				if (d.checkString) {
					this.money = d.numberMoney;
					this.checkString = d.checkString;
					this.number = d.number;
					this.price = parseFloat(d.money);
					this.skuId = d.skuId;
					this.attrValuecoverImg = d.attrValuecoverImg;
				} else {
					this.number = 1;
					this.price = parseFloat(d.money);
					this.money = d.numberMoney;
				}
				this.getCouponIssueList(d.id);
			}
			this.getlingqian();
			// #ifdef H5
			let target = navigator.userAgent.toLowerCase();
			let isWeixin = (/micromessenger/.test(target)) ? true : false;
			this.payList = [];
			if (isWeixin) {
				this.openWay = 0;
				let data = [{
						id: 0,
						image: this.weixinimg,
						name: '微信'
					},
					{
						id: 2,
						image: this.lingqianImage,
						name: '钱包零钱'
					}
				]
				this.payList = data;
			} else {
				this.openWay = 1;
				let data = [{
					id: 1,
					image: this.zhifubaoImage,
					name: '支付宝'
				}, {
					id: 2,
					image: this.lingqianImage,
					name: '钱包零钱'
				}]
				this.payList = data;
			}
			// #endif
			// #ifdef APP-PLUS
			this.openWay = 0;
			let data = [{
					id: 0,
					image: this.weixinimg,
					name: '微信'
				}, {
					id: 1,
					image: this.zhifubaoImage,
					name: '支付宝'
				},
				{
					id: 2,
					image: this.lingqianImage,
					name: '钱包零钱'
				}
			]
			this.payList = data;
			// #endif
			// #ifdef MP-WEIXIN
			this.openWay = 0;
			let wxData = [{
					id: 0,
					image: this.weixinimg,
					name: '微信'
				},
				{
					id: 2,
					image: this.lingqianImage,
					name: '钱包零钱'
				}
			]
			this.payList = wxData;
			// #endif
			if (d) {
				this.id = d.id;
				this.getCommondityList(d.id);
			}
		},
		methods: {
			getgps() { //获取距离
				let data = {
					latitude: this.latitude,
					longitude: this.longitude
				}
				this.$Request.postT('/orders/distance', data).then(res => {
					if (res.status === 0) {
						this.distanceMoney = res.data.distanceMoney
						this.distance = res.data
						this.distance.distance = Number(res.data.distance / 1000).toFixed(2)
					}
				});
			},
			lingJuan(item) {
				var money = item.minMoney;
				if (parseFloat(this.price) >= parseFloat(money)) {
					this.couponName = '-￥' + item.lessMoney;
					this.couponUserId = item.couponUserId;
					if (this.lessMoney === 0) {
						this.lessMoney = item.lessMoney;
						this.price = parseFloat(this.numFilter(parseFloat(this.price) - parseFloat(item.lessMoney)));
					} else {
						this.price = parseFloat(this.price) + parseFloat(this.lessMoney)
						this.lessMoney = item.lessMoney;
						this.price = parseFloat(this.numFilter(parseFloat(this.price) - parseFloat(item.lessMoney)));
					}

					this.$refs.popusLingJuan.close();
				} else {
					this.$queue.showToast('您不满足使用此劵的资格');
				}
			},
			clearCoupon() {
				if (parseFloat(this.lessMoney) > 0) {
					this.price = parseFloat(this.numFilter(parseFloat(this.price) + parseFloat(this.lessMoney)));
				}
				this.lessMoney = 0;
				this.couponUserId = '';
				this.couponName = '点击选择优惠券';
				this.$refs.popusLingJuan.close();
			},
			numFilter(value) {
				// 截取当前数据到小数点后三位
				let tempVal = parseFloat(value).toFixed(3)
				let realVal = tempVal.substring(0, tempVal.length - 1)
				return realVal
			},
			getCouponIssueList(goodsId) {
				let userId = this.$queue.getData('userId');
				this.$Request.getT('/selfCouponUser/useList?goodsId=' + goodsId + '&userId=' + userId).then(res => {
					if (res.status === 0) {
						res.data.forEach(d => {
							this.CouponIssueList.push(d);
						});
					}
				});
			},
			showLingJuan() {
				this.$refs.popusLingJuan.open();
			},
			getCommondityList(id) {
				uni.showLoading({
					title: '加载中...'
				});
				this.$Request.getT('/goods/find?id=' + id).then(res => {
					if (res.status === 0) {
						this.list = res.data;
						this.attrValuecoverImg = res.data.coverImg;
						if (this.checkString == '') {
							if (this.isAgency == 1) {
								this.price = parseFloat(this.list.sku[0].agencyPrice);
								this.money = parseFloat(this.list.sku[0].agencyPrice);
							} else if (this.relation) {
								this.price = parseFloat(this.list.sku[0].memberPrice);
								this.money = parseFloat(this.list.sku[0].memberPrice);
							} else {
								this.price = parseFloat(this.list.sku[0].skuPrice);
								this.money = parseFloat(this.list.sku[0].skuPrice);
							}
						}
						this.isExpress = res.data.isExpress;
						this.title = this.list.title;
						if (this.list.postagePrice) {
							this.postagePrice = parseFloat(this.list.postagePrice);
						} else {
							this.postagePrice = 0;
						}
						this.commissionPrice = parseFloat(this.list.commissionPrice);
					}
					uni.hideLoading();
				});
			},
			getAddressList() {
				let userId = this.$queue.getData('userId');
				this.$Request.getT('/address/findDefaultByUserId?userId=' + userId).then(res => {
					if (res.status === 0) {
						if (res.data) {
							this.checkAddress = true;
							this.detail = res.data.detail;
							this.consignee = res.data.consignee;
							this.mobile = res.data.mobile;
							this.provinces = res.data.provinces;
							this.citys = res.data.city;
							this.district = res.data.district;
							this.latitude = res.data.latitude;
							this.longitude = res.data.longitude;
							this.getgps()
						} else {
							this.checkAddress = false;
						}
					} else {
						this.checkAddress = false;
					}
				});
			},
			payss() {
				let userId = this.$queue.getData('userId');
				if (this.skuId === 0) {
					this.skuId = this.list.sku[0].id;
				}
				this.$queue.showLoading('提交中...')
				let data = {
					city: this.citys,
					district: this.district,
					userId: userId,
					status: '1',
					consignee: this.consignee,
					mobile: this.mobile,
					provinces: this.provinces,
					detail: this.detail,
					type: 14,
					orderType: '1',
					title: this.title,
					couponMoney: this.lessMoney,
					userCouponsId: this.couponUserId,
					goodsId: this.id,
					img: this.attrValuecoverImg,
					isExpress: this.list.isExpress,
					latitude: this.latitude,
					longitude: this.longitude,
					finishTime: '同城配送',
					startTime: '',
					descrition: this.descrition,
					skuId: this.skuId,
					// 后端按 单价*数量+邮费-优惠券 校验，这里必须传单价
					price: parseFloat(this.money),
					number: this.number,
					postagePrice: this.postagePrice,
					payMoney: parseFloat(this.numFilter(parseFloat(this.price) + parseFloat(this.postagePrice))),
					relationId: this.userByinvitationId,
					tsfyCampaignId: this.tsfyCampaignId || null,
					detailJson: this.checkString,
					commissionPrice: this.price * this.commissionPrice,
					payNum: Number(this.number),
					distance: this.distance.distance
				}
				this.$Request.postJson('/orders/save', data).then(res => {
					if (res.status === 0) {
						uni.hideLoading();
						this.payNum = res.data.payNum
						this.payid = res.data.id
						this.payMoney = res.data.payMoney;
						this.goPay1()
					} else {
						uni.hideLoading();
						uni.showToast({
							title: res.msg,
							icon: "none"
						})
					}
				});
			},
			goPay() {
				if (!this.checkAddress) {
					uni.showToast({
						title: '请选择收货地址',
						icon: 'none'
					})
					return
				}
				this.payss()

			},
			getlingqian() {
				let userId = this.$queue.getData('userId');
				this.$Request.getT("/cash/money/" + userId).then(res => {
					if (res.status === 0 && res.data) {
						this.lingqian = parseFloat(res.data).toFixed(2);
					} else if (res.status === -102) {
						this.$queue.showToast(res.msg);
						this.$queue.logout();
						uni.navigateTo({
							url: '/member/register'
						});
					} else {
						this.lingqian = '0.00';
					}
				});
			},
			selectWay: function(id) {
				this.openWay = id;
			},
			goPay1() {
				let userId = this.$queue.getData('userId');
				uni.showLoading({
					title: '支付中'
				});
				if (this.openWay === 0) { //微信支付
					let that = this;
					// #ifdef MP-WEIXIN
					this.$Request.postJson('/pay/wxPay?payNum=' + this.payNum + '&userId=' + userId + '&payMoney=' + this
						.payMoney).then(
						res => {
							uni.requestPayment({
								provider: 'wxpay',
								timeStamp: res.timeStamp,
								nonceStr: res.nonceStr,
								package: res.package,
								signType: res.signType,
								paySign: res.paySign,
								success: function(res) {
									uni.showLoading({
										title: '支付成功'
									});
									uni.hideLoading();
									setTimeout(() => {
										uni.redirectTo({
											url: '../my/myList'
										});
									}, 1000);
								},
								fail: function(err) {
									uni.hideLoading();
									that.$queue.showToast('支付失败');
								}
							});
						});
					// #endif


					// #ifdef H5
					let target = navigator.userAgent.toLowerCase();
					let isWeixin = (/micromessenger/.test(target)) ? true : false;
					if (isWeixin) {
						this.$Request.postJson('/pay/wxPayWeb?payNum=' + this.payNum + '&userId=' + userId + '&payMoney=' +
								this.payMoney)
							.then(
								res => {
									that.callPay(res);
								});
					} else {
						this.$Request.postJson('/pay/wxH5Pay?payNum=' + this.payNum + '&userId=' + userId + '&payMoney=' +
								this.payMoney)
							.then(
								res => {
									const urlArr = window.location.href;
									const hostUrl = urlArr.split("/");
									const callBack = hostUrl[0] + "//" + hostUrl[2] + "/";
							const url = '&redirect_url=' + callBack + 'zysc/my/myList';
									window.location = res.mweb_url + url
								});
					}
					// #endif
					// #ifdef APP-PLUS
					this.$Request.postJson('/pay/wxPayApp?payNum=' + this.payNum + '&userId=' + userId + '&payMoney=' +
							this.payMoney)
						.then(
							res => {
								this.setPayment('wxpay', JSON.stringify(res));
							});
					// #endif
				} else if (this.openWay === 1) { //支付宝支付
					// #ifdef H5
					this.$Request.getT('/aliPay/payH5?payNum=' + this.payNum + '&userId=' + userId + '&payMoney=' + this
						.payMoney).then(
						res => {
							const div = document.createElement('div')
							div.innerHTML = res.data //此处form就是后台返回接收到的数据
							document.body.appendChild(div)
							document.forms[0].submit()
						});
					// #endif
					// #ifdef APP-PLUS
					this.$Request.getT('/aliPay/payApp?payNum=' + this.payNum + '&userId=' + userId + '&payMoney=' + this
						.payMoney).then(
						res => {
							this.setPayment('alipay', res.data);
						});
					// #endif
				} else if (this.openWay === 2) { //零钱支付
					if (this.lingqian > 0) {
						this.$Request.getT('/orders/changePay?ordersId=' + this.payid).then(res => {
							if (res.status === 0) {
								uni.hideLoading();
								this.$queue.showToast('支付成功');
								setTimeout(function() {
									uni.hideLoading();
									uni.redirectTo({
										url: '../my/myList'
									});
								}, 1000);
							} else {
								uni.hideLoading();
								this.$queue.showToast(res.msg);
							}
						});
					} else {
						this.$queue.showToast('零钱余额为空，请前往微信打开进行支付');
					}
				}
			},
			callPay: function(response) {
				if (typeof WeixinJSBridge === "undefined") {
					if (document.addEventListener) {
						document.addEventListener('WeixinJSBridgeReady', this.onBridgeReady(response), false);
					} else if (document.attachEvent) {
						document.attachEvent('WeixinJSBridgeReady', this.onBridgeReady(response));
						document.attachEvent('onWeixinJSBridgeReady', this.onBridgeReady(response));
					}
				} else {
					this.onBridgeReady(response);
				}
			},
			onBridgeReady: function(response) {
				let that = this;
				if (!response.package) {
					return;
				}
				WeixinJSBridge.invoke(
					'getBrandWCPayRequest', {
						"appId": response.appid, //公众号名称，由商户传入
						"timeStamp": response.timestamp, //时间戳，自1970年以来的秒数
						"nonceStr": response.noncestr, //随机串
						"package": response.package,
						"signType": response.signType, //微信签名方式：
						"paySign": response.sign //微信签名
					},
					function(res) {
						if (res.err_msg === "get_brand_wcpay_request:ok") {
							// 使用以上方式判断前端返回,微信团队郑重提示：
							//res.err_msg将在用户支付成功后返回ok，但并不保证它绝对可靠。
							uni.showLoading({
								title: '支付成功'
							});
							setTimeout(function() {
								uni.hideLoading();
								uni.redirectTo({
									url: '../my/myList'
								});
							}, 1000);
						} else {
							uni.hideLoading();
						}
						WeixinJSBridge.log(response.err_msg);
					}
				);
			},
			setPayment(name, order) {
				let that = this;
				uni.requestPayment({
					provider: name,
					orderInfo: order, //微信、支付宝订单数据
					success: function(res) {
						uni.hideLoading();
						uni.showLoading({
							title: '支付成功'
						});
						setTimeout(function() {
							uni.hideLoading();
							uni.redirectTo({
								url: '../my/myList'
							});
						}, 1000);
					},
					fail: function(err) {
						uni.hideLoading();
					}
				});
			},
			goEditAddress() {
				uni.navigateTo({
					url: '../my/myaddress'
				});
			},
			jian() {
				if (this.number != 1) {
					let number = this.number - 1
					this.number = number
					this.price = parseFloat(this.numFilter(parseFloat(this.price) - parseFloat(this.money)));
				}
			},
			jia() {
				let number = this.number + 1
				if (this.maxNumber >= number) {
					this.number = number
					this.price = parseFloat(this.numFilter(parseFloat(this.price) + parseFloat(this.money)));
				} else {
					this.$queue.showToast('没库存啦，只能买这么多了！');
				}
			}
		}
	}
</script>

<style>
	page {
		background: #F2F6FC;
	}

	.topic_cont_text {
		padding: 30rpx;
		colof: #999;
		background: #E1FFFF;
		max-height: 130rpx;
		overflow: hidden;
		word-break: break-all;
		/* break-all(允许在单词内换行。) */
		text-overflow: ellipsis;
		white-space: nowrap;
		/* 超出部分省略号 */
		display: -webkit-box;
		/** 对象作为伸缩盒子模型显示 **/
		-webkit-box-orient: vertical;
		/** 设置或检索伸缩盒对象的子元素的排列方式 **/
		-webkit-line-clamp: 1;
		/** 显示的行数 **/
	}

	.orderadd {
		margin-top: 10rpx;
		font-size: 28rpx;
		width: 96%;
		font-family: PingFang SC;
		font-weight: 500;
		color: #999999;

	}

	.orderadd text {
		background: #ff3333;
		color: #FFFFFF;
		padding: 5rpx 0rpx;
		display: inline-block;
		text-align: center;
		border-radius: 35rpx;
		font-size: 26rpx;
		letter-spacing: 1rpx;
		width: 90rpx;
		margin-right: 20rpx;
	}

	.ordertype {
		font-size: 22rpx;
		margin-top: 13px;
		background: #f2f2f2;
		color: #999999;
		padding: 12rpx 20rpx;
		letter-spacing: 3rpx;
	}

	.doll {
		font-size: 24rpx;
		font-weight: 600;
	}

	.order_jian {
		border: 6rpx solid #CCCCCC;
		width: 50rpx;
		color: #999999;
		text-align: center;
		margin-top: 8px;
		border-radius: 50rpx;
		height: 53rpx;
	}

	.order_jia {
		background: #CCCCCC;
		width: 50rpx;
		color: #FFFFFF;
		text-align: center;
		margin-top: 15rpx;
		border-radius: 32rpx;
		height: 50rpx;
		line-height: 50rpx;
	}

	.order_box {
		height: max-content;
		background: #FFFFFF;
		margin: 16px;
		border-radius: 10px;
	}

	.youhui_you {
		font-size: 16px;
		color: #1a1a1a;
		margin-right: 10px;
		display: flex;
		align-items: center;
		justify-content: center;
		height: 45rpx;
	}

	.youhui_img {
		width: 15rpx;
		height: 25rpx;
		margin-top: 5rpx;
		margin-left: 10rpx;
	}

	.coupon-popup {
		height: 980rpx;
		background: #f7f8fa;
		border-top-left-radius: 32rpx;
		border-top-right-radius: 32rpx;
		padding: 28rpx 24rpx 24rpx;
	}

	.coupon-popup__header {
		display: flex;
		align-items: center;
		justify-content: center;
		position: relative;
		height: 72rpx;
	}

	.coupon-popup__title {
		font-size: 34rpx;
		font-weight: 600;
		color: #1f2329;
	}

	.coupon-popup__close {
		position: absolute;
		right: 0;
		top: 50%;
		transform: translateY(-50%);
		width: 52rpx;
		height: 52rpx;
		line-height: 48rpx;
		text-align: center;
		font-size: 38rpx;
		color: #8f959e;
		background: #ffffff;
		border-radius: 50%;
	}

	.coupon-popup__toolbar {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin: 8rpx 0 24rpx;
	}

	.coupon-popup__tip {
		flex: 1;
		font-size: 24rpx;
		color: #8f959e;
		min-width: 0;
	}

	.coupon-popup__skip {
		flex-shrink: 0;
		margin-left: 20rpx;
		padding: 8rpx 20rpx;
		font-size: 24rpx;
		color: #ff5a1f;
		background: #ffffff;
		border: 1rpx solid rgba(255, 90, 31, 0.35);
		border-radius: 999rpx;
	}

	.coupon-popup__scroll {
		height: 832rpx;
	}

	.coupon-card {
		display: flex;
		align-items: center;
		background: linear-gradient(135deg, #fff4e9 0%, #ffffff 100%);
		border-radius: 24rpx;
		padding: 28rpx 24rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 10rpx 30rpx rgba(255, 110, 41, 0.08);
	}

	.coupon-card__left {
		width: 168rpx;
		flex-shrink: 0;
	}

	.coupon-card__amount {
		font-size: 52rpx;
		line-height: 1;
		font-weight: 700;
		color: #ff5a1f;
	}

	.coupon-card__unit {
		font-size: 24rpx;
		margin-right: 4rpx;
	}

	.coupon-card__condition {
		font-size: 22rpx;
		color: #8f5b47;
		margin-top: 14rpx;
	}

	.coupon-card__divider {
		width: 2rpx;
		height: 112rpx;
		margin: 0 24rpx 0 8rpx;
		background: linear-gradient(to bottom, rgba(255, 122, 61, 0), rgba(255, 122, 61, 0.5), rgba(255, 122, 61, 0));
	}

	.coupon-card__main {
		flex: 1;
		min-width: 0;
	}

	.coupon-card__name {
		font-size: 30rpx;
		font-weight: 600;
		color: #1f2329;
		line-height: 1.4;
	}

	.coupon-card__time {
		font-size: 24rpx;
		color: #8f959e;
		margin-top: 12rpx;
	}

	.coupon-card__action {
		flex-shrink: 0;
		height: 64rpx;
		line-height: 64rpx;
		padding: 0 28rpx;
		margin-left: 20rpx;
		background: linear-gradient(90deg, #fd8d08 0%, #fe570d 100%);
		border-radius: 999rpx;
		font-size: 24rpx;
		font-weight: 600;
		color: #ffffff;
		text-align: center;
	}
</style>
