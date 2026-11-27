<template>
	<view>
		<!-- <view
			style="width: 696rpx;height: 130rpx;background: #FFFFFF;margin: 30rpx; padding: 10rpx;border-radius: 20rpx;"
			@tap='goEditAddress'>
			<view style="display: flex;margin: 10rpx 0 0 20rpx;">
				<image src="../../static/img/remote/api/276b48a6ab854b64bcfbd5377b5f5901.png"
					style="width: 70rpx; height: 70rpx;margin-top: 10rpx;"></image>
				<view style="margin-left: 20rpx;width: 80%;" v-if="checkAddress">
					<view style="display: flex;">
						<view style="font-size: 32rpx;color: #333333;width: 60%;">{{consignee}}</view>
						<view style="font-size: 28rpx;color: #999999;margin-left: 10rpx;">{{mobile}}</view>
					</view>
					<view v-if="consignee"
						style="margin-top: 10rpx;font-size: 30rpx;color: #333333;width: 90%; white-space: nowrap;overflow: hidden;text-overflow: ellipsis;">
						{{provinces}}{{detail}}</view>
				</view>
				<view v-if="checkAddress == false" style="margin-left: 20rpx;width: 80%;margin-top: 25rpx;">
					暂无地址信息，请添加地址信息</view>
				<image src="../../static/img/remote/api/e0eb6f49777b4b3293d402cb2f991eb5.png"
					style="width: 17rpx;height: 28rpx;margin-top: 35rpx;"></image>
			</view>
		</view> -->

		<view>
			<view style="background: #FFFFFF;margin: 30rpx; border-radius: 20rpx;" @tap='goEditAddress'>
				<view style="display: flex;padding: 30rpx 0rpx 20rpx;align-items: center;">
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
					<image v-if="checkAddress == false"
						src="../../static/img/remote/api/e0eb6f49777b4b3293d402cb2f991eb5.png"
						style="width: 17rpx;height: 28rpx;margin-left: 65rpx;"></image>
					<image v-else
						src="../../static/img/remote/api/e0eb6f49777b4b3293d402cb2f991eb5.png"
						style="width: 17rpx;height: 28rpx;"></image>
				</view>
				<image src="/static/img/detail/addressline.png" style="width: 100%;height: 6rpx;"></image>
			</view>

		</view>

		<!-- <view class=""
			style="height: max-content;background: #FFFFFF;margin: 30rpx; padding: 30rpx;border-radius: 20rpx;"
			v-if="distance&&sendName!='到店自提'">
			<view class="text-lg text-bold">配送说明</view>
			<view class="margin-top-xs">{{distance.km}}公里免费配送，(超出配送距离每公里<text
					style="color: red;">{{distance.kmMoney}}元</text>)</view>

			<view style="display: flex;margin-top: 32rpx;" v-if="distance.exceedDistance>0">

				<view style="font-size: 30rpx;color: #000000;text-align: right;">当前超出配送距离<text
						style="color: red;">{{distance.exceedDistance}}公里</text>跑腿费<text
						style="color: red;">{{distance.distanceMoney}}元</text></view>
			</view>
		</view> -->

		<view style="padding-bottom: 180rpx;">
			<view v-for="(item,index) in shopCartOrderList" :key='index'
				style="width: 696rpx;height: max-content;background: #FFFFFF;margin: 30rpx; padding: 10rpx;border-radius: 20rpx;"
				v-if="shopCartOrderList.length > 0" @tap="CheckSel(index)">
				<view style="display: flex;padding: 20rpx;">
					<image :src="item.goods.coverImg" style="width: 200rpx; height: 200rpx;"></image>
					<view style="width: 65%;margin-left: 20rpx;">
						<view
							style="font-size: 28rpx;color: #333333;overflow: hidden;text-overflow: ellipsis;display: -webkit-box;-webkit-box-orient: vertical;-webkit-line-clamp: 1;max-height: 40rpx;line-height: 40rpx;">
							{{item.goods.title}}
						</view>
						<view style="display: flex;width: 98%;" v-if="item.sku && item.sku.detailJson">
							<view style="font-size: 24rpx;color: #333333;margin-top: 25rpx;">商品规格:</view>
							<view style="font-size: 24rpx;color: #333333;margin-top: 25rpx;margin-left: 15rpx;">
								{{item.sku.detailJson}}
							</view>
						</view>
						<view
							:style="item.sku ? 'display: flex;width: 70%;margin-top: 30rpx;' : 'display: flex;width: 70%;margin-top: 30rpx;'">
							<view style="font-size: 30rpx;color: #333333;margin-top: 25rpx;">¥ {{item.goods.price}}
							</view>
							<view style="font-size: 20rpx;color: #666666;margin-top: 30rpx;margin-left: 15rpx;">
								x{{item.number}}</view>
						</view>
					</view>
				</view>
				<!-- 	<view style="display: flex;padding: 20rpx;">
					<view style="font-size: 30rpx;color: #333333;width: 30%;">快递</view>
					<view style="font-size: 30rpx;color: #000000;margin-left: 10rpx;width: 70%;text-align: right;">
						{{item.goods.postagePrice == 0 ? '包邮' : item.goods.postagePrice + '元'}}
					</view>
				</view> -->
				<view style="display: flex;padding: 20rpx;" @tap='getCouponIssueList(item.goodsId,index)'>
					<view style="font-size: 30rpx;color: #333333;width: 30%;">优惠券</view>
					<view style="font-size: 30rpx;color: #1a1a1a;margin-left: 10rpx;width: 70%;text-align: right;">
						{{item.goods.brand}}
					</view>
				</view>

				<!-- <view style="display: flex;padding: 20rpx;justify-content: space-between;">
					<view style="font-size: 30rpx;color: #333333;width: 30%;">配送方式</view>
					<view style="font-size: 30rpx;color: #000000;width: 70%;text-align: right;">
						<picker mode="selector" :range="item.goods.WayList" @change="WaySel">
							<view v-if="item.goods.sendName === '请选择配送方式'" style="color: #999999;">
								{{item.goods.sendName}}
							</view>
							<view v-else>{{item.goods.sendName}}</view>
						</picker>
					</view>
				</view>
				<view style="display: flex;padding: 20rpx;justify-content: space-between;">
					<view style="font-size: 30rpx;color: #333333;width: 30%;">预约时间</view>
					<view style="font-size: 30rpx;color: #000000;width: 70%;text-align: right;">
						<biaofun-datetime-picker placeholder="请选择预约时间" :defaultValue="item.goods.defaultValue"
							:start="startValue" fields="minute" @change="changeDatetimePicker">
						</biaofun-datetime-picker>
					</view>
				</view> -->
				<view style="display: flex;padding: 20rpx;">
					<view style="font-size: 30rpx;color: #333333;width: 30%;">备注</view>
					<input type="text"
						style="width: 70%;font-size: 30rpx;color: #999999;margin-left: 10rpx;text-align: right;"
						@input="onInput" v-model="item.goods.type" placeholder="请填写备注(选填)" />
				</view>
			</view>
		</view>
		<view style="display: flex;background-color: #FFFFFF;width: 100%;height: 100rpx;position: fixed;bottom: 0rpx;">
			<view style="display: flex;font-size: 28rpx;color: #101010;padding: 25rpx 0 10rpx 20rpx;width: 65%;">
				<view style="font-size: 24rpx;color: #101010;padding: 7rpx 0 10rpx 10rpx;">
					共{{shopCartOrderList.length}}件</view>
				<view style="font-size: 28rpx;color: #101010;padding: 5rpx 0 10rpx 20rpx;">合计：¥</view>
				<view style="font-size: 40rpx;color: #101010;padding: 0rpx 0 10rpx 10rpx;">{{MaxMoney | formatPrice}}
				</view>
			</view>
			<button
				style="background: #FE580D;width: 200rpx;height: 70rpx;font-size: 28rpx;color: #FFFFFF;text-align: center;margin-top: 10rpx;border-radius: 50rpx;"
				@tap='openPopus'>提交订单</button>
		</view>
		<uni-popup ref="popusLingJuan" type="bottom">
			<view
				style="width: 100%;height: 1000rpx;background: #FFFFFF;border-top-left-radius: 20rpx;border-top-right-radius: 20rpx;padding: 40rpx;">
				<view style="width: 100%;text-align: center;font-size: 32rpx;color: #DD514C;">优惠明细</view>
				<scroll-view scroll-y="true" style="height: 900rpx;">
					<view style="width: 100%;text-align: center;" v-for='(item,index) in CouponIssueList' :key='index'>
						<view
							style="background: #fcf3e8;width: 100%;height: 130rpx;border-radius: 10rpx;margin-top: 20rpx;">
							<view style="display: flex;color: #e23922;">
								<view
									style="line-height: 130rpx;margin-left: 0rpx;font-size: 40rpx;color: #e23922;font-weight: 600;width: 150rpx;">
									<text style="font-size: 20rpx;">￥</text>{{item.lessMoney}}
								</view>
								<view style="margin-left: 20rpx;">
									<view style="margin-top: 25rpx;text-align: left;">
										满{{item.minMoney}}减{{item.lessMoney}}</view>
									<view style="margin-top: 10rpx;font-size: 26rpx;">截止：{{item.failureTime}}</view>
								</view>
								<view
									style="height: 105rpx;width: 2rpx;background: #e23922;margin-left: 20rpx;margin-top: 15rpx;">
								</view>
								<view
									style="color: #e23922;line-height: 130rpx;height: 130rpx;width: 145rpx;font-weight: 600;"
									@tap='lingJuan(item)'>立即使用</view>
							</view>
						</view>
					</view>
				</scroll-view>
			</view>
		</uni-popup>
		<uni-popup ref="popus" type="bottom">
			<view style="background: #FFFFFF;height: max-content; padding: 20rpx;" v-if="payList.length > 0">
				<view
					style="display: flex;height: max-content;margin: 10rpx 0 0 30rpx;align-items: center;padding-bottom: 20rpx;"
					v-for="(item,index) in payList" :key='index'>
					<view style="display: flex;width: 100%;" v-if="lingqian != 0 && item.name == '钱包零钱'">
						<image :src="item.image" style="width: 50rpx;height: 50rpx;border-radius: 50rpx;"></image>
						<view style="font-size: 28rpx;color: #333333;margin-left: 20rpx;width: 70%;">
							{{item.name}}({{lingqian}})
						</view>
						<radio-group name="openWay" style="margin-left: 40rpx;" @tap='selectWay(item.id)'>
							<label class="tui-radio">
								<radio color="#101010" :checked="openWay === item.id ? true : false" />
							</label>
						</radio-group>
					</view>
					<view style="display: flex;width: 100%;" v-if="item.name != '钱包零钱'">
						<image :src="item.image" style="width: 50rpx;height: 50rpx;border-radius: 50rpx;"></image>
						<view style="font-size: 28rpx;color: #333333;margin-left: 20rpx;width: 70%;">{{item.name}}
						</view>
						<radio-group name="openWay" style="margin-left: 40rpx;" @tap='selectWay(item.id)'>
							<label class="tui-radio">
								<radio color="#101010" :checked="openWay === item.id ? true : false" />
							</label>
						</radio-group>
					</view>
				</view>
				<button v-if="payList.length > 0"
					style="background-color: #FE580D;width: 680rpx;height: 80rpx;font-size: 28rpx;color: #FFFFFF;text-align: center;margin: 30rpx;border-radius: 50rpx;padding-top: 5rpx;"
					@tap='goPay'>确定支付</button>
			</view>


		</uni-popup>

	</view>
</template>

<script>
	import uniPopup from '@/components/uni-popup/uni-popup.vue';
	import biaofunDatetimePicker from '../../components/biaofun-datetime-picker/biaofun-datetime-picker.vue';
	import getDateTime from '@/common/getdateTime.js';
	export default {
		/**
		 * 页面用到的组件
		 */
		components: {
			biaofunDatetimePicker,
			uniPopup
		},
		data() {
			return {
				latitude: '',
				longitude: '',
				selIndex: 0,
				startValue: getDateTime.dateTimeStr('y-m-d h:i:s', 1), // 默认值
				defaultValue: '', // 默认值
				WayList: ["同城配送", "到店自提"],
				sendName: '请选择配送方式',
				sendWay: 0,

				descrition: '',
				number: 1,
				money: 0,
				consignee: ' ',
				provinces: '',
				commissionPrice: 0,
				sales: '',
				id: 0,
				price: 0,
				postagePrice: '',
				MaxMoney: 0,
				title: '',
				attrValuecoverImg: '',
				checkString: '',
				shopCartOrderList: [],
				CouponIssueList: [],
				JuanIndex: 0,
				ids: '',
				detail: '',
				skuId: 0,
				mobile: '',
				list: {},
				editAddress: {},
				checkAddress: false,
				providerList: [],
				openWay: 0,
				JianMoney: 0,
				youfei: 0,
				lingqian: 0.00,
				lingqianImage: '../../static/img/remote/api/lingqian.png',
				zhifubaoImage: '../../static/img/remote/api/1137f42c4cf84c6f94f2662c8dabea8a.png',
				payList: [],
				sendName: '',
				distance: '',
				distanceMoney: 0,
				district: '',
				citys: '',
			}
		},
		filters: {
			formatPrice(data) {
				console.log(data, '=======')
				if (typeof(data) === "number") {
					return parseFloat(data).toFixed(2);
				}
				return 0.00;
			}
		},
		onShow() {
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
				// this.getgps()
			} else {
				this.getAddressList();
			}
		},
		onLoad(d) {
			this.shopCartOrderList = this.$queue.getData('shopCartOrderList');
			// for (var i = 0; i < this.shopCartOrderList.length; i++) {
			// 	this.shopCartOrderList[i].goods.sendName = '同城配送'
			// }
			this.youfei = d.youfei;
			this.MaxMoney = parseFloat(d.money) + parseFloat(d.youfei);

			this.JianMoney = parseFloat(d.money) + parseFloat(d.youfei);
			this.ids = d.ids;
			this.getlingqian();
			// #ifdef H5
			let target = navigator.userAgent.toLowerCase();
			let isWeixin = (/micromessenger/.test(target)) ? true : false;
			this.payList = [];
			if (isWeixin) {
				this.openWay = 0;
				let data = [{
					id: 0,
					image: '../../static/img/remote/api/af3e4ad488fc429f1d78254b7ec09e39.png',
					name: '微信'
				}, {
					id: 2,
					image: this.lingqianImage,
					name: '钱包零钱'
				}]
				this.payList = data;
			} else {
				this.openWay = 0;
				let data = [{
					id: 0,
					image: '../../static/img/remote/api/af3e4ad488fc429f1d78254b7ec09e39.png',
					name: '微信'
				}, {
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
					image: '../../static/img/remote/api/af3e4ad488fc429f1d78254b7ec09e39.png',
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
			let data = [{
					id: 0,
					image: '../../static/img/remote/api/af3e4ad488fc429f1d78254b7ec09e39.png',
					name: '微信'
				},
				{
					id: 2,
					image: this.lingqianImage,
					name: '钱包零钱'
				}
			]
			this.payList = data;
			// #endif
			uni.getProvider({
				service: 'payment',
				success: e => {
					let providerList = [];
					e.provider.map(value => {
						switch (value) {
							case 'wxpay':
								providerList.push({
									name: '微信',
									id: value,
									loading: false
								});
								break;
							default:
								break;
						}
					});
					this.providerList = providerList;
				},
				fail: e => {
					console.log('获取支付通道失败：', e);
				}
			});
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
						if (this.sendName != '到店自提') {
							let price = this.MaxMoney
							this.MaxMoney = Number(price) + Number(this.distanceMoney)
						} else {
							let price = this.MaxMoney
							this.MaxMoney = Number(price) - Number(this.distanceMoney)
						}

					}
				});
			},
			CheckSel(index) {
				this.selIndex = index;
				console.log(this.selIndex)
			},
			WaySel(e) {
				this.shopCartOrderList[this.selIndex].goods.sendName = this.WayList[e.detail.value];
				this.shopCartOrderList[this.selIndex].goods.sendWay = parseInt(e.detail.value) + 1;
				this.sendName = this.shopCartOrderList[this.selIndex].goods.sendName
				// this.getgps()
			},
			changeDatetimePicker(date) {
				var nowdate = new Date();
				var hour = nowdate.getHours(); //时 getHours()：(0 ~ 23)
				// console.log('选择的日期时间数据：', date.h>=hour+2);
				if (date.f3 < hour + 2) {
					uni.showToast({
						title: '预约时间必须大于当前两小时',
						icon: 'none'
					})
					return
				}
				this.shopCartOrderList[this.selIndex].goods.defaultValue = date.f3;
			},
			lingJuan(item) {
				var minMoney = item.minMoney;
				var myMoney = this.shopCartOrderList[this.JuanIndex].goods.buyReason; //这个是获取每个商品的价格总的，不含邮费
				console.log("myMoney___:" + myMoney)
				console.log("minMoney___:" + minMoney)
				if (parseFloat(myMoney) >= parseFloat(minMoney)) {
					if (this.shopCartOrderList[this.JuanIndex].goods.brand != '请选择优惠券信息') {
						let youMoney = parseInt(this.shopCartOrderList[this.JuanIndex].goods.descrition);
						let money = this.numFilter(parseFloat(this.MaxMoney) + youMoney);
						this.MaxMoney = this.numFilter(money - item.lessMoney);
						this.shopCartOrderList[this.JuanIndex].goods.descrition = item.lessMoney;
					} else {
						this.shopCartOrderList[this.JuanIndex].goods.descrition = item.lessMoney;
						this.MaxMoney = this.numFilter(parseFloat(this.MaxMoney) - item.lessMoney);
					}
					this.MaxMoney = parseFloat(this.MaxMoney)
					this.shopCartOrderList[this.JuanIndex].goods.brand = '-￥' + item.lessMoney;
					this.shopCartOrderList[this.JuanIndex].goods.brandId = item.couponUserId;
					this.shopCartOrderList[this.JuanIndex].goods.memberPrice = this.numFilter(myMoney - item.lessMoney);
					this.$refs.popusLingJuan.close();
				} else {
					this.$queue.showToast('您不满足使用此劵的资格');
				}
			},
			numFilter(value) {
				// 截取当前数据到小数点后三位
				let tempVal = parseFloat(value).toFixed(2)
				let realVal = tempVal.substring(0, tempVal.length - 1)
				return realVal
			},
			getCouponIssueList(goodsId, index) {
				let userId = this.$queue.getData('userId');
				this.CouponIssueList = [];
				this.$Request.getT('/selfCouponUser/useList?goodsId=' + goodsId + '&userId=' + userId).then(res => {
					if (res.status === 0) {
						res.data.forEach(d => {
							for (var i = 0; i < this.shopCartOrderList.length; i++) {
								if (this.shopCartOrderList[this.JuanIndex].goods.brandId != d
									.couponUserId) {
									this.CouponIssueList.push(d);
									return;
								}
							}
						});
						if (this.CouponIssueList.length > 0) {
							this.JuanIndex = index;
							this.$refs.popusLingJuan.open();
						} else {
							this.$queue.showToast('你没有可使用的优惠券！');
						}
					}
				});
			},
			goPayment(ids, payNum) {
				let userId = this.$queue.getData('userId');
				this.$queue.remove('shopCartOrderList');
				uni.showLoading({
					title: '支付中'
				});
				if (this.openWay === 0) {
					let that = this;
					// #ifdef MP-WEIXIN
					this.$Request.postJson('/pay/wxPay?payNum=' + payNum + '&userId=' + userId + '&payMoney=' + this
						.MaxMoney).then(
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
									setTimeout(d => {
										uni.redirectTo({
											url: '../my/myList'
										});
									}, 1000)
								},
								fail: function(err) {
									uni.hideLoading();
									that.$queue.showToast('支付失败');
									setTimeout(d => {
										uni.redirectTo({
											url: '../my/myList'
										});
									}, 1000)
								}
							});
						});
					// #endif
					// #ifdef H5
					let target = navigator.userAgent.toLowerCase();
					let isWeixin = (/micromessenger/.test(target)) ? true : false;
					if (isWeixin) {
						this.$Request.postJson('/pay/wxPayWeb?payNum=' + payNum + '&userId=' + userId + '&payMoney=' + this
							.MaxMoney).then(
							res => {
								that.callPay(res);
							});
					} else {
						this.$Request.postJson('/pay/wxH5Pay?payNum=' + payNum + '&userId=' + userId + '&payMoney=' +
								this.MaxMoney)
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
					this.$Request.postJson('/pay/wxPayApp?payNum=' + payNum + '&userId=' + userId + '&payMoney=' + this
						.MaxMoney).then(
						res => {
							console.log(JSON.stringify(res))
							that.setPayment('wxpay', JSON.stringify(res));
						});
					// #endif
				} else if (this.openWay === 1) { //支付宝支付
					// #ifdef H5
					this.$Request.getT('/aliPay/payH5?payNum=' + payNum + '&userId=' + userId + '&payMoney=' + this
						.MaxMoney).then(res => {
						const div = document.createElement('div')
						div.innerHTML = res.data //此处form就是后台返回接收到的数据
						document.body.appendChild(div)
						document.forms[0].submit()
					});
					// #endif
					// #ifdef APP-PLUS
					this.$Request.getT('/aliPay/payApp?payNum=' + payNum + '&userId=' + userId + '&payMoney=' + this
						.MaxMoney).then(
						res => {
							this.setPayment('alipay', res.data);
						});
					// #endif
				} else if (this.openWay === 2) {
					this.$Request.getT('/orders/changePay?ordersId=' + ids).then(res => {
						if (res.status === 0) {
							uni.hideLoading();
							this.$queue.showToast('支付成功');
							setTimeout(d => {
								uni.redirectTo({
									url: '../my/myList'
								});
							}, 1000)
						} else {
							uni.hideLoading();
							this.$queue.showToast(res.msg);
							setTimeout(d => {
								uni.redirectTo({
									url: '../my/myList'
								});
							}, 1000)
						}
					});
				}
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
						setTimeout(() => {
							uni.hideLoading();
							uni.redirectTo({
								url: '../my/myList'
							});
						}, 1000);
					},
					fail: function(err) {
						uni.hideLoading();
						console.log(err)
					}
				});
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
			openPopus() {
				let token = this.$queue.getData('token');
				let userId = this.$queue.getData('userId');
				if (token) {
					// if()
					for (var i = 0; i < this.shopCartOrderList.length; i++) {

						// if (!this.shopCartOrderList[i].goods.defaultValue) {
						// 	this.$queue.showToast('请选择预约时间！');
						// 	return;
						// }
						this.$refs.popus.open();
						console.log('this.shopCartOrderList[i]', this.shopCartOrderList[i].goods.defaultValue)
					}

				} else {
					this.loginS();
				}
			},
			loginS() {
				this.$queue.setData('href', '/pages/cart/index');
				uni.navigateTo({
					url: '/member/register'
				});
			},
			hindPopus() {
				this.$refs.popus.close();
			},
			onInput(d) {
				console.log(d);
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
							// this.getgps()
						} else {
							this.checkAddress = false;
						}
					} else {
						this.checkAddress = false;
					}
				});
			},
			payss(){
				if (this.openWay === 2 && this.lingqian < this.MaxMoney) {
					this.$queue.showToast('零钱余额不足，请更换支付方式！');
					return;
				}
				let checkTrue = true;
				let userId = this.$queue.getData('userId');
				let datas = [];
				for (var i = 0; i < this.shopCartOrderList.length; i++) {
					// if (!this.shopCartOrderList[i].goods.defaultValue) {
					// 	this.$queue.showToast('请选择预约时间！');
					// 	checkTrue = false;
					// 	return;
					// }
				
					// if (this.shopCartOrderList[i].goods.sendName == '') {
					// 	this.$queue.showToast('请选择配送方式！');
					// 	checkTrue = false;
					// 	return;
					// }
					let data = {
						city: this.citys,
						district: this.district,
						userId: userId,
						status: '1',
						orderType: '1',
						consignee: this.consignee,
						mobile: this.mobile,
						provinces: this.provinces,
						detail: this.detail,
						latitude: this.latitude,
						longitude: this.longitude,
						//上面的都是地址信息
						finishTime: this.shopCartOrderList[i].goods.sendName, //配送方式
						startTime: this.shopCartOrderList[i].goods.defaultValue, //预约时间
						couponMoney: this.shopCartOrderList[i].goods.descrition, //这个是优惠券金额，替换了descrition的值描述
						userCouponsId: this.shopCartOrderList[i].goods.brandId, //这个是优惠券id，替换了brandID的值（品牌ID）
						type: this.shopCartOrderList[i].goods.typeId,
						title: this.shopCartOrderList[i].goods.title,
						goodsId: this.shopCartOrderList[i].goodsId,
						img: this.shopCartOrderList[i].goods.coverImg,
						isExpress: '1',
						descrition: this.shopCartOrderList[i].goods.type, //备注信息，稍后需要另改
						skuId: this.shopCartOrderList[i].skuId,
						price: this.shopCartOrderList[i].goods.price,
						number: this.shopCartOrderList[i].number,
						postagePrice: this.shopCartOrderList[i].goods.postagePrice,
						payMoney: ((parseFloat(this.shopCartOrderList[i].goods.memberPrice) + parseFloat(this
							.shopCartOrderList[i].goods.postagePrice))).toFixed(2),
						relationId: '',
						tsfyCampaignId: this.$queue.getData('tsfyCampaignId') || null,
						detailJson: this.shopCartOrderList[i].sku ? this.shopCartOrderList[i].sku.detailJson : '',
						commissionPrice: this.shopCartOrderList[i].goods.memberPrice * this.shopCartOrderList[i].goods
							.commissionPrice,
						distance: this.distance.distance,
				
					}
					datas.push(data);
				}
				if (checkTrue) {
					this.$Request.postJson('/orders/saveAll', datas).then(res => {
						if (res.status === 0) {
							var orderIds = '';
							for (var i = 0; i < res.data.length; i++) {
								if (orderIds == '') {
									orderIds = res.data[i].id;
								} else {
									orderIds = orderIds + ',' + res.data[i].id;
								}
							}
							this.goDelete(this.ids);
							this.goPayment(orderIds, res.data[0].payNum);
						} else if (res.status === -1) {
							this.$queue.showToast(res.msg)
						}
					});
				}
			},
			goPay() {
				// if (this.sendName != '到店自提') {
				// 	if (!this.checkAddress) {
				// 		this.$queue.showToast('请设置收货地址信息');
				// 		return;
				// 	}
				// }
				if (!this.checkAddress) {
					uni.showToast({
						title: '请选择收货地址',
						icon: 'none'
					})
					return
				}
				// let datas = {
				// 	userId: this.$queue.getData('userId'),
				// 	provinces: this.provinces,
				// 	city: this.citys,
				// 	district: this.district,
				// 	detail: this.detail
				// }
				// if(uni.getStorageSync('yq')==1){
				// 	this.$Request.getT('/address/selectAddressEpidemic', datas).then(res => {
				// 		if (res.status === 0) {
				// 			if (res.data.judgeEpidemicAreas[0].epidemic == 0) {
				// 				this.payss()
				// 			} else {
				// 				uni.showToast({
				// 					title: '该地区受当前疫情政策原因暂无法发货，请选择其他地址',
				// 					icon: 'none'
				// 				})
				// 			}
				// 		} else {
				// 			this.$queue.showToast(res.msg);
				// 		}
				// 	});
				// }else{
				// 	this.payss()
				// }
				this.payss()
				
			},
			goDelete(ids) {
				this.$Request.getT('/selfCart/deleteAll?ids=' + ids).then(res => {
					if (res.status === 0) {}
				});
			},
			goEditAddress() {
				uni.navigateTo({
					url: '../my/myaddress'
				});
			},
			selectWay: function(id) {
				this.openWay = id;
			}
		}
	}
</script>

<style scoped>
	page {
		background: #F2F2F2;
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
</style>
