<template>
	<view v-if="show" class="promotion-qrcode-mask" @tap="close">
		<view class="promotion-qrcode-dialog" @tap.stop>
			<view class="promotion-qrcode-card">
				<view class="promotion-qrcode-title">让好友打开微信扫一扫</view>
				<view class="promotion-qrcode-desc">加油！你要返现了</view>
				<view class="promotion-qrcode-shell">
					<!-- 优先小程序码：微信扫一扫可直达小程序商详（含 tsfyCampaignId scene） -->
					<image v-if="mpQrcodeUrl" :src="mpQrcodeUrl" class="promotion-qrcode-image" mode="aspectFit"
						@error="onMpQrError"></image>
					<!-- #ifndef MP-WEIXIN -->
					<image v-else-if="qrTempPath" :src="qrTempPath" class="promotion-qrcode-image" mode="aspectFit">
					</image>
					<view v-else class="promotion-qrcode-loading">二维码生成中</view>
					<view class="promotion-qrcode-maker">
						<tki-qrcode ref="promotionQrcode" cid="order-promotion-qrcode" :val="qrContent" :size="420"
							unit="rpx" background="#ffffff" foreground="#000000" pdground="#000000" :onval="true"
							:loadMake="true" :show="false" @result="handleQrResult"></tki-qrcode>
					</view>
					<!-- #endif -->
					<!-- #ifdef MP-WEIXIN -->
					<view v-else class="promotion-qrcode-loading">二维码生成中</view>
					<!-- #endif -->
				</view>
				<view class="promotion-qrcode-tip">扫码后可直达当前商品详情</view>
			</view>
			<view class="promotion-qrcode-close" @tap="close">
				<u-icon name="close" color="#ffffff" size="22"></u-icon>
			</view>
		</view>
	</view>
</template>

<script>
	import tkiQrcode from '@/components/tki-qrcode/tki-qrcode.vue';

	export default {
		name: 'OrderPromotionQrcode',
		components: {
			tkiQrcode
		},
		props: {
			show: {
				type: Boolean,
				default: false
			},
			goodsId: {
				type: [String, Number],
				default: ''
			},
			relationId: {
				type: [String, Number],
				default: ''
			},
			campaignId: {
				type: [String, Number],
				default: ''
			}
		},
		data() {
			return {
				mpQrcodeUrl: '',
				qrContent: '',
				qrTempPath: ''
			}
		},
		watch: {
			show(val) {
				if (val) {
					this.generateQrcode();
				}
			},
			goodsId() {
				if (this.show) {
					this.generateQrcode();
				}
			},
			relationId() {
				if (this.show) {
					this.generateQrcode();
				}
			},
			campaignId() {
				if (this.show) {
					this.generateQrcode();
				}
			}
		},
		methods: {
			close() {
				this.$emit('close');
			},
			handleQrResult(path) {
				this.qrTempPath = path;
			},
			onMpQrError() {
				// 小程序码拉取失败时回退到 H5 链接二维码（App/H5）
				this.mpQrcodeUrl = '';
			},
			generateQrcode() {
				if (!this.goodsId) {
					this.mpQrcodeUrl = '';
					this.qrContent = '';
					this.qrTempPath = '';
					return;
				}
				const campaignId = this.campaignId ? String(this.campaignId) : '';
				let scene, sharePath;
				if (campaignId) {
					scene = 't,' + campaignId + ',' + this.goodsId;
					sharePath = '/zysc/index/commoditydetail?ordersId=' + this.goodsId + '&tsfyCampaignId=' + campaignId;
				} else {
					const relationId = this.relationId ? String(this.relationId) : '';
					scene = relationId ? this.goodsId + ',' + relationId : String(this.goodsId);
					sharePath = '/zysc/index/commoditydetail?ordersId=' + this.goodsId + (relationId ?
						'&userByinvitationId=' + relationId : '');
				}
				// 小程序码 page 必须与 pages.json 分包路径一致：zysc/index/commoditydetail
				// 接口走后台 APIHOST1，避免 publicYuMing+/tao 在本地/APP 环境失效
				let apiHost = '';
				try {
					const cfg = require('@/common/config.js');
					apiHost = (cfg && cfg.APIHOST1) ? cfg.APIHOST1 : '';
				} catch (e) {}
				if (!apiHost) {
					apiHost = this.$queue.publicYuMing() + '/tao';
				}
				this.mpQrcodeUrl = apiHost + '/user/getImg?page=zysc/index/commoditydetail&scene=' + encodeURIComponent(
					scene) + '&width=280';
				this.qrContent = this.$queue.publicYuMing() + sharePath;
				this.qrTempPath = '';
			}
		}
	}
</script>

<style scoped>
	.promotion-qrcode-mask {
		position: fixed;
		left: 0;
		top: 0;
		right: 0;
		bottom: 0;
		z-index: 999;
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 40rpx;
		background: rgba(0, 0, 0, 0.62);
	}

	.promotion-qrcode-dialog {
		position: relative;
		width: 100%;
		max-width: 620rpx;
	}

	.promotion-qrcode-close {
		width: 56rpx;
		height: 56rpx;
		margin: 26rpx auto 0;
		display: flex;
		align-items: center;
		justify-content: center;
		border: 2rpx solid rgba(255, 255, 255, 0.9);
		border-radius: 28rpx;
		box-sizing: border-box;
	}

	.promotion-qrcode-card {
		padding: 54rpx 44rpx 48rpx;
		border-radius: 36rpx;
		background: linear-gradient(180deg, #ff7b12 0%, #ff5a12 100%);
	}

	.promotion-qrcode-title {
		font-size: 30rpx;
		line-height: 42rpx;
		font-weight: 700;
		color: #ffffff;
		text-align: center;
	}

	.promotion-qrcode-desc {
		margin-top: 18rpx;
		font-size: 22rpx;
		line-height: 32rpx;
		font-weight: 500;
		color: #ffffff;
		text-align: center;
	}

	.promotion-qrcode-shell {
		position: relative;
		width: 420rpx;
		height: 420rpx;
		margin: 38rpx auto 0;
		padding: 18rpx;
		border-radius: 34rpx;
		background: #ffe8c8;
		box-sizing: border-box;
	}

	.promotion-qrcode-image,
	.promotion-qrcode-loading {
		width: 100%;
		height: 100%;
		border-radius: 24rpx;
		background: #ffffff;
	}

	.promotion-qrcode-loading {
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 24rpx;
		color: #999999;
	}

	.promotion-qrcode-maker {
		position: absolute;
		left: -9999px;
		top: 0;
		width: 0;
		height: 0;
		overflow: hidden;
		opacity: 0;
		pointer-events: none;
	}

	.promotion-qrcode-tip {
		margin-top: 24rpx;
		font-size: 22rpx;
		line-height: 32rpx;
		color: rgba(255, 255, 255, 0.9);
		text-align: center;
	}
</style>