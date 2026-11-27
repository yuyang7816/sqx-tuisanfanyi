<template>
	<view>

		<view class="view1" v-bind:style="{backgroundImage: 'url('+backImage+')'}">
			<!-- <view style="display: flex; flex-direction: row; padding-top: 880rpx;" @longpress="logoTime(userImageUrl)">
				<image :src="userImageUrl"
					style="border-radius: 100rpx;width: 100rpx;height: 100rpx;margin-left: 30rpx;"></image>
				<view class="login-view-text1" style="margin-left: 30rpx;width: 59%;">
					<view style="color: #FFFFFF;font-size: 16px;">{{ nickName }}</view>
					<view style="color: #FFFFFF; font-size: 12px;margin-top: 20rpx;">邀请码:{{invitationCode}}</view>
				</view>
				<canvas canvas-id="qrcode" style="width: 140rpx;height: 130rpx;" />
			</view> -->
		</view>
		<view style="display: flex;margin: 40rpx 30rpx;">
			<!-- #ifdef MP-WEIXIN -->
			<!-- <button @click="showPopu()"
				style="text-align: center;width: 95%;background: #FFFFFF;border: 2rpx solid #A87028;border-radius: 10rpx;font-size: 32rpx;color: #A87028;height: 80rpx;line-height: 80rpx;margin-left: 20rpx;">
				分享给好友
			</button> -->
			<button class="fx_view" open-type='share'>
				<image
					src="https://manghe.xianmaxiong.com/file/uploadPath/2023/01/30/36da605b19e81a9f576cbd1dfee790b3.png">
				</image>
				<view class="fx_text">分享好友</view>
			</button>

			<button class="fx_view" @tap='goShare(1)'>
				<image
					src="https://manghe.xianmaxiong.com/file/uploadPath/2023/01/30/25bd232b0f8976a6a7cb79b1fc65d538.png">
				</image>
				<view class="fx_text">分享海报</view>
			</button>
			<!-- #endif -->

			<!-- #ifdef H5 -->
			<view @click="showModal()"
				style="margin-right: 32rpx;text-align: center;width: 50%;background: #FFFFFF;border: 2rpx solid #FE580D;font-size: 32rpx;color: #FE580D;border-radius: 10rpx;height: 80rpx;line-height: 80rpx">
				生成邀请海报
			</view>
			<view @click="shareYQ()"
				style="text-align: center;width: 50%;background: #FFFFFF;border: 2rpx solid #FE580D;font-size: 32rpx;color: #FE580D;border-radius: 10rpx;height: 80rpx;line-height: 80rpx;margin-left: 20rpx;">
				分享邀请链接
			</view>
			<!-- #endif -->
			<!-- #ifdef APP-PLUS -->
			<view @click="showModal()"
				style="margin-right: 32rpx;text-align: center;width: 50%;background: #FFFFFF;border: 2rpx solid #FE580D;font-size: 32rpx;color: #FE580D;border-radius: 10rpx;height: 80rpx;line-height: 80rpx">
				生成邀请海报
			</view>
			<view @click="shareWeiXin()"
				style="text-align: center;width: 50%;background: #FFFFFF;border: 2rpx solid #FE580D;font-size: 32rpx;color: #FE580D;border-radius: 10rpx;height: 80rpx;line-height: 80rpx;margin-left: 20rpx;">
				分享邀请链接
			</view>
			<!-- #endif -->
		</view>
		<tki-qrcode ref="qrcode" :val="url" :size="200" background="#fff" foreground="#000" pdground="#000"
			:onval="true" :loadMake="true" @result="qrR" :show="false"></tki-qrcode>
		<view class="cu-modal" :class="modalName == 'Image' ? 'show' : ''" @tap="hideModal">
			<view class="cu-dialog" v-if="backImage && XCXErweima && haibaoShow" @tap="hideModal">
				<view class="bg-img">
					<!-- #ifdef MP-WEIXIN -->
					<wm-poster @success="posterSuccess" :imgSrc="backImage" :Referrer="'我的邀请码:'+relationId"
						:QrSrc="XCXErweima" :Title="title" :LineType="false"></wm-poster>
					<!-- #endif -->
					<!-- #ifndef MP-WEIXIN -->
					<wm-poster @success="posterSuccess" :imgSrc="backImage" :Referrer="'我的邀请码:'+relationId"
						:QrSrc="erweimapath" :Title="title" :LineType="false"></wm-poster>
					<!-- #endif -->
				</view>
			</view>
		</view>
		<uni-popup ref="popusshare" type="bottom">
			<view
				style="width: 100%;height: max-content;background: #FFFFFF;border-top-left-radius: 20rpx;border-top-right-radius: 20rpx;padding: 40rpx;">
				<view style="display: flex;">
					<view style="width: 50%;text-align: center;" v-for='(item,index) in bottomData' :key='index'
						@tap='goShare(index)'>
						<button v-if="index === 0" style="text-align:center;background: #FFFFFF;" open-type='share'>
							<image :src="item.icon" style="width: 80rpx;height: 80rpx;"></image>
							<view style="color: #000000;font-size: 28rpx;">{{item.text}}</view>
						</button>
						<view v-if="index != 0">
							<image :src="item.icon" style="width: 80rpx;height: 80rpx;"></image>
							<view style="margin-top: 38rpx;color: #000000;font-size: 28rpx;">{{item.text}}</view>
						</view>
					</view>
				</view>
			</view>
		</uni-popup>
	</view>
</template>
<script>
	import uniPopup from '@/components/uni-popup/uni-popup.vue';
	import wmPoster from '@/components/wm-poster/wm-posterorders.vue';
	import tkiQrcode from '@/components/tki-qrcode/tki-qrcode.vue';
	import appShare from '@/utils/share.js';
	export default {
		components: {
			tkiQrcode,
			uniPopup,
			wmPoster
		},
		data() {
			return {
				erweimapath: '',
				poster: {},
				qrShow: false,
				haibaoImg: null,
				haibaoShow: false,
				backgroundImage: '',
				modalName: '',
				itemendprice: '识别二维码免费领取',
				tuiguang: '',
				backImage: '',
				title: '',
				itemtitle: '',
				relationId: '',
				itemprice: '',
				image: '',
				imageUrl: '../static/logo2.png',
				erweima: '',
				itempic: '',
				XCXErweima: '',
				WXtuiguang: '',
				url: '',
				bottomData: [{
						text: '分享好友',
						icon: '../static/img/remote/api/96f3efc1042b2e568645ea4f1757070b.png',
						name: 'wx'
					},
					{
						text: '生成海报',
						icon: '../static/img/remote/api/8906a92809e0f84c32c742f8b213662e.png',
						name: 'more'
					}
				]
			};
		},
		onShareAppMessage(res) {
			return {
				path: '/pages/index/index?userByinvitationId=' + this
					.relationId, //这是为了传参   onload(data){let id=data.id;} 
				title: this.title,
				imageUrl: this.backImage
			}
		},
		onLoad() {},
		onShow() {
			this.tuiguang = this.$queue.getData('yqTuiGuang');
			this.WXtuiguang = this.$queue.getData('yqWXTuiGuang');
			let relationId = this.$queue.getData('relation_id');
			if (relationId) {
				this.relationId = relationId;
				let checkhb = this.$queue.getData('checkhb');
				if (checkhb === '1') {
					this.getErWeiMa(relationId);
				} else {
					this.XCXErweima = this.$queue.publicYuMing() +
						'/tao/user/getImg?page=pages/index/index&scene=' +
						relationId + '&width=200'
				}
				// console.log(this.XCXErweima)
				// #ifdef H5
				this.url = this.$queue.publicYuMing() + '/?userByinvitationId=' + relationId;
				//#endif
			}
			// #ifdef APP-PLUS
			this.url = this.$queue.publicYuMing() + '/pagesA/member/download?userByinvitationId=' + relationId;
			// #endif
			this.getBackGroundImage();
		},
		methods: {
			getErWeiMa(relationId) {
				this.$Request.getT('/wx/createQr?relation=' + relationId).then(res => {
					if (res.status == 0 && res.data) {
						this.XCXErweima = 'https://mp.weixin.qq.com/cgi-bin/showqrcode?ticket=' + res.data.ticket;
					}
				});
			},
			posterSuccess(haibaoImg) {
				this.haibaoImg = haibaoImg;
				this.modalName = 'Image';
			},
			showModal() {
				// #ifdef MP-WEIXIN
				wx.getSetting({
					success(res) {
						if (!res.authSetting['scope.writePhotosAlbum']) {
							wx.authorize({
								scope: 'scope.writePhotosAlbum',
								success() {
									console.log('授权成功');
								}
							});
						}
					}
				});
				// #endif
				if (!this.haibaoImg) {
					this.haibaoShow = true;
					this.$queue.showLoading('海报生成中...');
				} else {
					this.modalName = 'Image';
				}
			},
			hideModal() {
				this.modalName = null;
			},
			qrR(path) {
				this.erweimapath = path;
			},
			showPopu() {
				this.$refs.popusshare.open();
			},
			goShare(index) {
				// this.$refs.popusshare.close();
				//0,分享好友	1，生成海报
				if (index === 1) {
					this.showModal();
				}
			},
			getBackGroundImage() {
				this.$Request.getT('/selfActivity/state?state=6').then(res => {
					if (res.status === 0) {
						this.backImage = res.data[0].image_url;
						this.title = res.data[0].title;
					}
				});
			},
			hideModal() {
				this.modalName = null;
			},
			shareWeiXin() {
				let shareData = {
					shareUrl: this.url,
					shareTitle: this.WXtuiguang,
					shareContent: '邀请码：' + this.relationId + '，点击进入，在推三返一中和我一起购物返利赚大钱吧！',
					shareImg: '../static/logo2.png',
					type: 0
				};
				appShare(shareData, res => {
					console.log('分享成功回调', res);
				});
			},
			shareYQ() {
				this.sharurl();
			},
			sharurl() {
				let that = this;
				uni.showModal({
					title: '链接推广',
					content: this.tuiguang + '\n' + this.url,
					showCancel: true,
					cancelText: '关闭',
					confirmText: '一键复制',
					success: res => {
						if (res.confirm) {
							uni.setClipboardData({
								data: this.tuiguang + this.url,
								success: function() {
									console.log('success');
									that.$queue.showToast('复制成功');
								}
							});
						}
					}
				});
			}
		}
	};
</script>

<style lang="scss">
	page {
		background: #EDF1F7;
	}

	.fx_view {
		text-align: center;
		background: #FFFFFF;
		display: flex;
		width: 345rpx;
		height: 84rpx;
		border: 2rpx solid #4E33F4;
		border-radius: 10rpx;
		line-height: 84rpx;
		align-items: center;
		justify-content: center;

		image {
			width: 38rpx;
			height: 38rpx;
		}

		.fx_text {
			color: #000000;
			font-size: 28rpx;
			margin-left: 20rpx;
		}
	}

	.view1 {
		background-size: 100% 100%;
		background-repeat: no-repeat;
		border-radius: 24rpx;
		width: 95%;
		height: 1000rpx;
		margin: 20rpx 20rpx 0 20rpx;
	}

	.bfImg {
		width: 100%;
		height: 100vh;
		background-image: url('https://toupiao.loverus.club/uploads/20220613/1d2a56a30e56b77d9ec853fbeca55043.png');
		background-size: 100% 120%;
		background-repeat: no-repeat;
	}

	.box {
		/* width: 100%; */
		height: 450rpx;
		background-image: url('https://toupiao.loverus.club/uploads/20220613/7289e99c0a94f48e14134879921b8340.png');
		background-size: 100%;
		background-repeat: no-repeat;
		margin: 0rpx 40rpx;
		padding: 30rpx;
	}

	.btn {
		width: 48%;
		height: 140rpx;
		color: #ffffff;
		display: flex;
		align-items: center;
		justify-content: center;
		background-image: url('https://toupiao.loverus.club/uploads/20220613/a8ee9f017e93ce21280d6abccf3e4be8.png');
		background-size: 100% 100%;
		background-repeat: no-repeat;
		font-size: 32rpx;
		border-radius: 100rpx;
		font-weight: bold;
	}

	.box1 {
		background: #C5C5FE;
		border: 1rpx solid #FBFBFF;
		border-radius: 24rpx;
		margin-top: 30rpx;
		padding: 30rpx;
	}

	button::after {
		border: none;
	}
</style>