<template>
	<view class="order-detail-page">
		<u-navbar title="订单详情" :autoBack="true" :fixed="true" :placeholder="true" :border="false" bgColor="transparent"
			leftIconColor="#1f1f1f" leftIconSize="20" :titleStyle="navbarTitleStyle"></u-navbar>
		<view class="order-detail-body">
			<view class="status-panel">
				<view class="status-text" :class="statusClass">{{ list.status || '' }}</view>
			</view>

			<view class="card address-card" v-if="isExpress === 1">
				<view class="address-main" v-if="list.detail" @tap="upaddress(list)">
					<view class="address-head">
						<text class="address-name">{{ list.consignee }}</text>
						<text class="address-mobile">{{ list.mobile }}</text>
					</view>
					<view class="address-detail">{{ displayAddress }}</view>
					<u-icon class="address-arrow" name="arrow-right" color="#A8A8A8" size="14"></u-icon>
				</view>
				<view class="address-main address-empty" v-else @tap="upaddress(list)">
					<view>
						<view class="address-name">暂无地址，请添加地址</view>
					</view>
					<u-icon class="address-arrow" name="arrow-right" color="#A8A8A8" size="14"></u-icon>
				</view>
				<view class="address-line"></view>
			</view>

			<view class="card goods-card" v-if="list.title">
				<view class="card-title">订单商品</view>
				<view class="goods-row" @tap="goOrderDetail(list)">
					<image class="goods-image" :src="list.img"></image>
					<view class="goods-content">
						<view class="goods-title">{{ list.title }}</view>
						<view class="goods-spec" v-if="list.detailJson">{{ list.detailJson }}</view>
						<view class="goods-price-row">
							<view class="goods-price"><text class="price-unit">¥</text><text
									class="price-value">{{ list.price }}</text></view>
							<view class="goods-count">×{{ list.number }}</view>
						</view>
					</view>
				</view>
				<view class="goods-summary-row" v-if="hasCoupon">
					<view class="goods-summary-label">优惠券</view>
					<view class="goods-summary-value goods-summary-coupon"><text class="price-unit">-¥</text><text
							class="price-value">{{ list.couponMoney }}</text></view>
				</view>
				<view class="goods-summary-row">
					<view class="goods-summary-label">实际付款</view>
					<view class="goods-summary-value"><text class="price-unit">¥</text><text
							class="price-value">{{ list.payMoney }}</text></view>
				</view>
			</view>

			<view class="card info-card">
				<view class="info-row" @tap="copyNumber">
					<view class="info-label">订单编号</view>
					<view class="info-value info-copy">
						<text class="info-value-text">{{ list.orderNum }}</text>
						<u-icon class="info-arrow" name="order" color="#B7B7B7" size="14"></u-icon>
					</view>
				</view>
				<view class="info-row" v-if="list.postagePrice">
					<view class="info-label">配送费</view>
					<view class="info-value">{{ list.postagePrice }}元</view>
				</view>
				<view class="info-row">
					<view class="info-label">下单时间</view>
					<view class="info-value">{{ list.createAt }}</view>
				</view>
				<view class="info-row" v-if="state != 5 && list.descrition">
					<view class="info-label">备注</view>
					<view class="info-value multiline">{{ list.descrition }}</view>
				</view>
				<view class="info-row" v-if="state != 5">
					<view class="info-label">{{ state < 2 ? '支付状态' : '支付方式' }}</view>
					<view class="info-value">{{ payWay }}</view>
				</view>
				<view class="info-row refund-row" v-if="refund">
					<view class="info-label">退款原因</view>
					<input class="refund-input" type="text" v-model="refund"
						:placeholder="state === 6 || state === 7 ? refund : '请输入退款原因'"
						:disabled="state === 6 || state === 7 ? true : false" />
				</view>
				<view class="refund-image-box" v-if="refundImg.length > 0">
					<view class="info-label refund-image-label">退款图片</view>
					<view class="refund-image-list">
						<image v-for="(item, index) in refundImg" :key="index" :src="item" class="refund-image"></image>
					</view>
				</view>
				<view class="info-row refund-row" v-if="refusedRefund">
					<view class="info-label">拒绝退款原因</view>
					<input class="refund-input" type="text" v-model="refusedRefund" disabled="true" />
				</view>
			</view>

			<view class="card promotion-card" v-if="showPromotionSection">
				<view class="promotion-header">
					<view class="promotion-title">推三返一</view>
					<view class="promotion-detail" @tap="goPromotionDetail">
						<text>推广明细</text>
						<u-icon class="info-arrow" name="arrow-right" color="#B7B7B7" size="12"></u-icon>
					</view>
				</view>
				<view class="promotion-content">
					<view class="promotion-avatar-list">
						<view v-for="(item, index) in promotionFriends" :key="index" class="promotion-avatar-item">
							<image v-if="item.filled || item.checked" :src="item.avatar || '/static/logo2.png'" class="promotion-avatar" mode="aspectFill"></image>
							<view v-else class="promotion-avatar promotion-avatar-placeholder">+</view>
							<view class="promotion-checked" v-if="item.checked">
								<u-icon name="checkmark" color="#FFFFFF" size="10"></u-icon>
							</view>
						</view>
					</view>
					<view class="promotion-btn" @tap="invitePromotionFriend">推广邀请好友</view>
				</view>
			</view>
		</view>

		<view class="bottom-bar">
			<view class="service-entry">
				<!-- #ifdef MP-WEIXIN -->
				<button open-type="contact" class="service-button">
					<u-icon name="server-man" color="#666666" size="20"></u-icon>
					<text class="service-text">联系客服</text>
				</button>
				<!-- #endif -->
				<!-- #ifndef MP-WEIXIN -->
				<view class="service-button" @tap="goMaijia">
					<u-icon name="server-man" color="#666666" size="20"></u-icon>
					<text class="service-text">联系客服</text>
				</view>
				<!-- #endif -->
			</view>
			<view class="bottom-actions">
				<view v-if="list.detail == null || !list.detail" class="action-btn action-btn-ghost"
					@tap="upaddress(list)">修改地址</view>
				<view v-if="state === 3 && isExpress === 1" class="action-btn action-btn-primary"
					@tap="goconfirm(list)">确认收货</view>
				<view v-if="state === 3 && isExpress === 3" class="action-btn action-btn-primary"
					@tap="goconfirm(list)">确认使用</view>
				<view v-if="state === 3 && isExpress === 1" class="action-btn action-btn-ghost" @tap="getWuLiu(list)">
					查看物流</view>
				<view v-if="state === 2 && isExpress === 1" class="action-btn action-btn-ghost" @tap="goRemind(list)">
					提醒发货</view>
				<view v-if="state == 6" class="action-btn action-btn-ghost" @tap="closeTuiKuan(list)">取消退款</view>
				<view v-if="showAfterSale" class="action-btn action-btn-ghost" @tap="goshouhou()">售后</view>
				<view v-if="state === 4" class="action-btn action-btn-ghost" @tap="gopinglun(list)">去评价</view>
				<view v-if="state === 1" class="action-btn action-btn-ghost" @tap="gocancle(list)">取消订单</view>
				<view v-if="state === 1" class="action-btn action-btn-primary" @tap="goPay(list)">立即支付</view>
			</view>
		</view>
		<order-promotion-qrcode
			:show="promotionQrcodeVisible"
			:goodsId="list.goodsId"
			:relationId="relationId"
			:campaignId="campaignId"
			@close="promotionQrcodeVisible = false"
		></order-promotion-qrcode>
	</view>
</template>

<script>
	import OrderPromotionQrcode from '@/components/order-promotion-qrcode.vue';

	export default {
		components: {
			OrderPromotionQrcode
		},
		data() {
			return {
				state: 0,
				payWay: '',
				id: 0,
				relationId: '',
				campaignId: '',
				canPromote: false,
				needCount: 3,
				refusedRefund: '',
				refund: '',
				refundImg: [],
				isExpress: 0,
				promotionQrcodeVisible: false,
				list: {},
				promotionFriends: []
			}
		},
		computed: {
			navbarTitleStyle() {
				return 'font-size: 32rpx; font-weight: 600; color: #1f1f1f;';
			},
			displayAddress() {
				return (this.list.provinces || '') + (this.list.city || '') + (this.list.district || '') + (this.list
					.detail || '')
			},
			statusClass() {
				if (this.state === 5 || this.state === 7 || this.state === 8) {
					return 'status-muted';
				}
				return 'status-highlight';
			},
			showAfterSale() {
				return this.state != 1 && this.state != 7 && this.state != 6 && this.state != 5 && this.state != 11 && this
					.state != 12;
			},
			showPromotionSection() {
				return this.canPromote;
			},
			hasCoupon() {
				const money = this.list && this.list.couponMoney;
				return money !== null && money !== undefined && money !== '' && Number(money) > 0;
			}
		},
		onLoad(d) {
			this.relationId = this.$queue.getData('relation_id') || '';
			if (d.id) {
				this.id = d.id;
				this.getListById(d.id);
			}
		},
		onShow() {
			if (this.id) {
				this.getListById(this.id);
			}
		},
		methods: {
			upaddress(item) {
				uni.navigateTo({
					url: '/zysc/my/myaddress?type=1&box=' + JSON.stringify(item)
				})
			},
			goshouhou() {
				uni.navigateTo({
					url: '/pagesA/member/shouhou?id=' + this.id
				})
			},
			goMaijia() {
				this.$queue.Changekefu();
			},
			copyNumber() {
				uni.setClipboardData({
					data: this.list.orderNum,
					success: () => {
						this.$queue.showToast('复制成功')
					}
				});
			},
			gopinglun(item) {
				uni.redirectTo({
					url: '../my/pinglun?ordersId=' + item.id
				});
			},
			goRemind(item) {
				this.$Request.getT('/orders/remind?ordersId=' + item.id).then(res => {
					if (res.status === 0) {
						this.$queue.showToast('已提醒商家及时发货，请注意查收');
					} else {
						this.$queue.showToast(res.msg);
					}
				});
			},
			goOrderDetail(list) {
				uni.navigateTo({
					url: '../index/commoditydetail?ordersId=' + list.goodsId
				});
			},
			goPromotionDetail() {
				uni.navigateTo({
					url: '/package/pages/tsfy/index'
				});
			},
			invitePromotionFriend() {
				if (!this.list.goodsId) {
					this.$queue.showToast('当前订单缺少商品信息');
					return;
				}
				const openQr = () => {
					this.ensureRelationId().then(relationId => {
						this.relationId = relationId || '';
						this.promotionQrcodeVisible = true;
					});
				};
				if (this.campaignId) {
					openQr();
					return;
				}
				const userId = this.$queue.getData('userId');
				this.$Request.postT('/tsfy/campaign/create?orderId=' + this.id + '&userId=' + userId).then(res => {
					if (res.status === 0 && res.data) {
						this.campaignId = res.data.id;
						this.loadTsfyInfo();
						openQr();
					} else {
						this.$queue.showToast(res.msg || '暂不可推广');
					}
				});
			},
			loadTsfyInfo() {
				const userId = this.$queue.getData('userId') || '';
				this.$Request.getT('/tsfy/campaign/byOrder?orderId=' + this.id + '&userId=' + userId).then(res => {
					if (res.status !== 0 || !res.data) {
						this.canPromote = false;
						return;
					}
					const d = res.data;
					this.canPromote = !!d.canPromote;
					this.needCount = d.needCount || 3;
					this.campaignId = d.campaignId || '';
					const slots = d.slots || [];
					const friends = [];
					for (let i = 0; i < (this.needCount || 3); i++) {
						const slot = slots[i] || {};
						const filled = !!slot.filled;
						const received = !!slot.received;
						friends.push({
							avatar: slot.avatar || '',
							text: filled ? (slot.name ? String(slot.name).substring(0, 1) : '友') : '+',
							checked: received,
							filled: filled
						});
					}
					this.promotionFriends = friends;
					if (this.canPromote && !this.campaignId) {
						// 可推广但未建单：确认收货后服务端可能已自动创建，再拉一次
					}
				});
			},
			ensureRelationId() {
				const cacheRelationId = this.$queue.getData('relation_id');
				if (cacheRelationId && cacheRelationId !== 'undefined') {
					return Promise.resolve(cacheRelationId);
				}
				const userId = this.$queue.getData('userId');
				if (!userId) {
					return Promise.resolve('');
				}
				return this.$Request.getT('/user/' + userId).then(res => {
					if (res.status === 0 && res.data) {
						const relationId = res.data.relationId || '';
						if (relationId) {
							this.$queue.setData('relation_id', relationId);
						}
						return relationId;
					}
					return '';
				}).catch(() => '');
			},
			getWuLiu(list) {
				var expressNumber = list.expressNumber;
				if (list.expressNumber) {
					var exNum = list.expressNumber.slice(0, 2)
					var phNum = list.mobile.slice(6, 10)
					if (exNum == 'SF') {
						expressNumber = list.expressNumber + ':' + phNum
					} else {
						expressNumber = list.expressNumber
					}
				}
				this.$queue.showLoading('查询中...');
				this.$Request.getT('/orders/findExpress?expressNumber=' + expressNumber).then(res => {
					if (res.status === 0) {
						uni.hideLoading();
						this.$queue.setData('selectOption', res.data.result);
						uni.navigateTo({
							url: './search'
						});
					} else {
						uni.hideLoading();
						this.$queue.showToast(res.msg);
					}
				});
			},
			closeTuiKuan(list) {
				uni.showModal({
					title: '温馨提示',
					content: '确定要取消当前退款操作吗？',
					showCancel: true,
					cancelText: '取消',
					confirmText: '确认',
					success: res => {
						if (res.confirm) {
							this.$Request.getT('/orders/refusedRefund?user=1&ordersId=' + list.id).then(
								res => {
									if (res.status === 0) {
										this.getListById(this.id);
									} else {
										this.$queue.showToast(res.msg);
									}
								});
						}
					}
				});
			},
			gocancle(list) {
				uni.showModal({
					title: '温馨提示',
					content: '确定要取消此订单吗？',
					showCancel: true,
					cancelText: '取消',
					confirmText: '确认',
					success: res => {
						if (res.confirm) {
							this.$Request.getT('/orders/cancel?id=' + list.id).then(res => {
								if (res.status === 0) {
									this.getListById(this.id);
								} else {
									this.$queue.showToast(res.msg);
								}
							});
						}
					}
				});
			},
			goconfirm(list) {
				uni.showModal({
					title: '温馨提示',
					content: list.isExpress != 3 ? '确定收到货物了吗？' : '确定核销完成了吗？',
					showCancel: true,
					cancelText: '取消',
					confirmText: '确认',
					success: res => {
						if (res.confirm) {
							this.$Request.getT('/orders/confirm?id=' + list.id).then(res => {
								if (res.status === 0) {
									this.getListById(this.id);
								} else {
									this.$queue.showToast(res.msg);
								}
							});
						}
					}
				});
			},
			goPay(list) {
				uni.redirectTo({
					url: '../my/payment?money=' + list.payMoney + '&title=' + list.title + '&img=' + list.img +
						'&id=' + list.id
				});
			},
			getListById(id) {
				if (!id) {
					return;
				}
				uni.showLoading({
					title: '加载中...'
				});
				this.$Request.getT('/orders/find?id=' + id).then(res => {
					if (res.status === 0) {
						this.state = res.data.status;
						if (res.data.status === 1) {
							res.data.status = '待付款'
						} else if (res.data.status === 2) {
							res.data.status = '待发货'
						} else if (res.data.status === 3) {
							if (res.data.isExpress != 3) {
								res.data.status = '待收货'
							} else {
								res.data.status = '待使用'
							}
						} else if (res.data.status === 4) {
							res.data.status = '待评价'
						} else if (res.data.status === 5) {
							res.data.status = '已取消'
						} else if (res.data.status === 6) {
							res.data.status = '退款中'
						} else if (res.data.status === 7) {
							res.data.status = '已退款'
						} else if (res.data.status === 8) {
							res.data.status = '拒绝退款'
						} else if (res.data.status === 10) {
							res.data.status = '已评价'
						} else if (res.data.status === 11) {
							res.data.status = '已同意退款待上传退款单号'
						} else if (res.data.status === 12) {
							res.data.status = '用户已上传单号待商家确认'
						}
						this.list = res.data;
					this.loadTsfyInfo();
						this.isExpress = res.data.isExpress;
						this.refund = '';
						this.refusedRefund = '';
						this.refundImg = [];
						if (res.data.refund) {
							this.refund = res.data.refund;
							this.refusedRefund = res.data.refusedRefund;
							this.refundImg = res.data.refundImg ? res.data.refundImg.split(',') : [];
						}

						if (res.data.payWay === 1 || res.data.payWay === 2 || res.data.payWay === 3) {
							this.payWay = '微信';
						} else if (res.data.payWay === 4 || res.data.payWay === 5) {
							this.payWay = '支付宝';
						} else if (res.data.payWay === 6) {
							this.payWay = '零钱';
						} else {
							this.payWay = '待支付';
						}
					}
					uni.hideLoading();
				});
			}
		}
	}
</script>

<style scoped>
	page {
		background: #f6f6f6;
	}

	button::after {
		border: none;
	}

	.order-detail-page {
		min-height: 100vh;
		background: linear-gradient(180deg, #fbe2d4 0rpx, #f8e2d7 140rpx, #f6f6f6 360rpx);
	}

	.order-detail-body {
		padding: 12rpx 30rpx 188rpx;
	}

	.status-panel {
		padding: 20rpx 10rpx 24rpx;
	}

	.status-text {
		font-size: 54rpx;
		line-height: 76rpx;
		font-weight: 700;
	}

	.status-highlight {
		color: #ff5a1f;
	}

	.status-muted {
		color: #999999;
	}

	.card {
		background: #ffffff;
		border-radius: 28rpx;
		overflow: hidden;
		margin-bottom: 22rpx;
	}

	.address-card {
		padding-top: 6rpx;
	}

	.address-main {
		position: relative;
		display: flex;
		flex-direction: column;
		padding: 28rpx 68rpx 24rpx 28rpx;
	}

	.address-empty {
		justify-content: center;
		min-height: 140rpx;
	}

	.address-head {
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		margin-bottom: 12rpx;
	}

	.address-name {
		font-size: 28rpx;
		line-height: 40rpx;
		font-weight: 700;
		color: #1f1f1f;
	}

	.address-mobile {
		margin-left: 36rpx;
		font-size: 28rpx;
		line-height: 40rpx;
		color: #1f1f1f;
	}

	.address-detail {
		font-size: 24rpx;
		line-height: 34rpx;
		color: #999999;
	}

	.address-arrow,
	.info-arrow {
		flex-shrink: 0;
	}

	.address-arrow {
		position: absolute;
		right: 22rpx;
		top: 50%;
		transform: translateY(-50%);
	}

	.address-line {
		height: 8rpx;
		background-image: repeating-linear-gradient(90deg, #ffffff 0 18rpx, #ff5f62 18rpx 34rpx, #ffffff 34rpx 52rpx, #4c9fff 52rpx 68rpx);
	}

	.goods-card,
	.info-card,
	.promotion-card {
		padding: 28rpx;
	}

	.card-title {
		font-size: 28rpx;
		line-height: 40rpx;
		font-weight: 700;
		color: #1f1f1f;
		margin-bottom: 24rpx;
	}

	.goods-row {
		display: flex;
		align-items: flex-start;
	}

	.goods-image {
		width: 180rpx;
		height: 180rpx;
		border-radius: 20rpx;
		flex-shrink: 0;
		background: #f3f3f3;
	}

	.goods-content {
		flex: 1;
		min-width: 0;
		margin-left: 20rpx;
	}

	.goods-title {
		font-size: 28rpx;
		line-height: 40rpx;
		font-weight: 600;
		color: #2d2d2d;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
	}

	.goods-spec {
		display: inline-block;
		max-width: 100%;
		padding: 10rpx 18rpx;
		margin-top: 16rpx;
		background: #f6f6f6;
		border-radius: 26rpx;
		font-size: 24rpx;
		line-height: 32rpx;
		color: #b3b3b3;
		white-space: normal;
		word-break: break-all;
	}

	.goods-price-row {
		display: flex;
		align-items: flex-end;
		justify-content: space-between;
		margin-top: 20rpx;
	}

	.goods-price {
		line-height: 1;
		font-weight: 500;
		color: #ff3b30;
	}

	.price-unit {
		font-size: 24rpx;
	}

	.price-value {
		font-size: 38rpx;
	}

	.goods-count {
		font-size: 24rpx;
		line-height: 34rpx;
		color: #b3b3b3;
	}

	.goods-summary-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-top: 24rpx;
		padding-top: 8rpx;
	}

	.goods-summary-label {
		font-size: 24rpx;
		line-height: 34rpx;
		font-weight: 600;
		color: #2d2d2d;
	}

	.goods-summary-value {
		line-height: 1;
		font-weight: 500;
		color: #ff3b30;
	}

	.goods-summary-coupon {
		color: #ff6027;
	}

	.info-row {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
		padding: 12rpx 0;
		column-gap: 24rpx;
	}

	.info-label {
		flex-shrink: 0;
		font-size: 24rpx;
		line-height: 34rpx;
		font-weight: 500;
		color: #2d2d2d;
	}

	.info-value {
		flex: 1;
		min-width: 0;
		font-size: 24rpx;
		line-height: 34rpx;
		color: #4c4c4c;
		text-align: right;
		word-break: break-all;
	}

	.info-copy {
		display: flex;
		align-items: center;
		justify-content: flex-end;
	}

	.info-value-text {
		flex: 1;
		min-width: 0;
	}

	.multiline {
		white-space: normal;
	}

	.refund-row {
		align-items: center;
	}

	.refund-input {
		flex: 1;
		min-width: 0;
		height: 34rpx;
		font-size: 24rpx;
		line-height: 34rpx;
		color: #4c4c4c;
		text-align: right;
	}

	.refund-image-box {
		padding: 14rpx 0 4rpx;
	}

	.refund-image-label {
		margin-bottom: 18rpx;
	}

	.refund-image-list {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
	}

	.refund-image {
		width: 140rpx;
		height: 140rpx;
		border-radius: 16rpx;
		background: #f3f3f3;
	}

	.promotion-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding-bottom: 24rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.promotion-title {
		font-size: 28rpx;
		line-height: 40rpx;
		font-weight: 600;
		color: #2d2d2d;
	}

	.promotion-detail {
		display: flex;
		align-items: center;
		font-size: 24rpx;
		line-height: 34rpx;
		color: #999999;
	}

	.promotion-content {
		padding: 34rpx 0 10rpx;
	}

	.promotion-avatar-list {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 26rpx;
	}

	.promotion-avatar-item {
		position: relative;
	}

	.promotion-avatar {
		width: 92rpx;
		height: 92rpx;
		border-radius: 46rpx;
		background: #f3f3f3;
	}

	.promotion-avatar-filled {
		display: flex;
		align-items: center;
		justify-content: center;
		background: linear-gradient(180deg, #d9b18a 0%, #9a6c4b 100%);
		font-size: 34rpx;
		font-weight: 700;
		color: #ffffff;
	}

	.promotion-avatar-placeholder {
		display: flex;
		align-items: center;
		justify-content: center;
		border: 2rpx dashed #d0d0d0;
		font-size: 60rpx;
		line-height: 1;
		color: #c2c2c2;
	}

	.promotion-checked {
		position: absolute;
		right: -4rpx;
		bottom: -4rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		width: 34rpx;
		height: 34rpx;
		border-radius: 17rpx;
		background: #16c45b;
		color: #ffffff;
		border: 4rpx solid #ffffff;
	}

	.promotion-btn {
		height: 76rpx;
		margin-top: 38rpx;
		border-radius: 24rpx;
		background: linear-gradient(90deg, #ff9d12 0%, #ff5a16 100%);
		font-size: 28rpx;
		line-height: 76rpx;
		font-weight: 600;
		color: #ffffff;
		text-align: center;
	}

	.bottom-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		display: flex;
		align-items: center;
		padding: 12rpx 20rpx calc(12rpx + env(safe-area-inset-bottom));
		background: #ffffff;
		box-shadow: 0 -8rpx 24rpx rgba(0, 0, 0, 0.04);
	}

	.service-entry {
		width: 108rpx;
		flex-shrink: 0;
	}

	.service-button {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		height: 68rpx;
		background: transparent;
		border: none;
		padding: 0;
		color: #666666;
	}

	.service-text {
		margin-top: 4rpx;
		font-size: 20rpx;
		line-height: 28rpx;
		color: #666666;
	}

	.bottom-actions {
		flex: 1;
		display: flex;
		justify-content: flex-end;
		flex-wrap: wrap;
		gap: 12rpx;
	}

	.action-btn {
		min-width: 136rpx;
		height: 64rpx;
		padding: 0 20rpx;
		border-radius: 32rpx;
		font-size: 24rpx;
		line-height: 64rpx;
		text-align: center;
		box-sizing: border-box;
	}

	.action-btn-ghost {
		background: #ffffff;
		border: 2rpx solid #ff6b1e;
		color: #ff6b1e;
	}

	.action-btn-primary {
		background: linear-gradient(90deg, #ff9d12 0%, #ff5a16 100%);
		color: #ffffff;
	}
</style>
