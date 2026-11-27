<template>
	<view class="cart-page">
		<view class="cart-content" v-if="cartList.length">
			<u-checkbox-group v-model="selectedIds" placement="column">
				<u-swipe-action>
					<u-swipe-action-item v-for="(item, index) in cartList" :key="item.id || index"
						:options="swipeOptions" @click="handleDelete(item)">
						<view class="cart-card" @tap="goOrderDetail(item.goodsId)">
							<view class="cart-select" @tap.stop>
								<u-checkbox :name="item.id" shape="square" activeColor="#FF6A00" inactiveColor="#D7DBE2"
									:label-disabled="true" :icon-size="16" size="22" label=""></u-checkbox>
							</view>
							<image class="cart-image" :src="item.goods.coverImg" mode="aspectFill"></image>
							<view class="cart-main">
								<view class="cart-info">
									<view class="cart-title u-line-2">{{ item.goods.title }}</view>
									<view class="cart-subtitle" v-if="getSkuText(item)">{{ getSkuText(item) }}</view>
								</view>
								<view class="cart-footer" @tap.stop>
									<view class="cart-price-row">
										<view class="cart-price">
											<text class="cart-price-symbol">¥</text>{{ formatPrice(getLinePrice(item)) }}
										</view>
										<text class="cart-price-tip">预估到手</text>
									</view>
									<view class="cart-stepper">
										<view class="stepper-btn stepper-btn--minus"
											:class="{ 'stepper-btn--disabled': item.number <= 1 }"
											@tap.stop="changeQuantity(item, item.number - 1)">
											<u-icon name="minus" size="16"
												:color="item.number <= 1 ? '#C9CDD4' : '#8B919A'"></u-icon>
										</view>
										<view class="stepper-value">{{ item.number }}</view>
										<view class="stepper-btn stepper-btn--plus"
											@tap.stop="changeQuantity(item, item.number + 1)">
											<u-icon name="plus" size="16" color="#FFFFFF"></u-icon>
										</view>
									</view>
								</view>
							</view>
						</view>
					</u-swipe-action-item>
				</u-swipe-action>
			</u-checkbox-group>
		</view>

		<view class="empty-wrap" v-else>
			<u-empty mode="car" text="购物车空空如也" iconColor="#D6D9E0" textColor="#9AA1AE" :icon-size="90"></u-empty>
			<view class="empty-btn" @tap="goHome">去逛逛</view>
		</view>

		<view class="cart-bottom">
			<view class="bottom-check" @tap="toggleSelectAll">
				<view class="bottom-check-icon"
					:class="{ 'bottom-check-icon--active': allSelected && cartList.length }">
					<u-icon v-if="allSelected && cartList.length" name="checkmark" size="14" color="#FFFFFF"></u-icon>
				</view>
				<text class="bottom-check-text">全选</text>
			</view>
			<view class="bottom-summary">
				<text class="bottom-summary-label">合计:</text>
				<text class="bottom-summary-price">¥{{ formatPrice(totalAmount) }}</text>
			</view>
			<view class="bottom-submit" :class="{ 'bottom-submit--disabled': !selectedCount }" @tap="goCheckMoney">去结算
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				WayList: ['到店自提', '外卖配送'],
				cartList: [],
				selectedIds: [],
				relation: false,
				isAgency: 0,
				swipeOptions: [{
					text: '删除',
					style: {
						backgroundColor: '#FF6A00',
						color: '#FFFFFF',
						fontSize: '28rpx',
						borderRadius: '32rpx',
						margin: '32rpx 24rpx 32rpx 0',
						width: '120rpx'
					}
				}]
			}
		},
		computed: {
			selectedList() {
				return this.cartList.filter(item => this.selectedIds.some(id => String(id) === String(item.id)));
			},
			selectedCount() {
				return this.selectedList.length;
			},
			totalAmount() {
				return this.selectedList.reduce((total, item) => total + this.getLinePrice(item), 0);
			},
			allSelected() {
				return this.cartList.length > 0 && this.selectedIds.length === this.cartList.length;
			}
		},
		onShow() {
			this.initPage();
		},
		onPullDownRefresh() {
			this.getSelectOrderList('Refresh');
		},
		methods: {
			initPage() {
				this.isAgency = this.$queue.getData('isAgency') || 0;
				this.selectedIds = [];
				let relation_id = this.$queue.getData('relation_id');
				if (relation_id) {
					let memer = this.$queue.getData('memer');
					this.relation = !!(memer && memer > 0);
				} else {
					this.relation = false;
				}
				let userId = this.$queue.getData('userId');
				if (userId) {
					this.getSelectOrderList();
				} else {
					this.cartList = [];
					uni.removeTabBarBadge({
						index: 2
					});
				}
			},
			formatPrice(value) {
				const amount = Number(value || 0);
				return amount.toFixed(2);
			},
			getSkuText(item) {
				const raw = item && item.sku && item.sku.detailJson;
				if (!raw) {
					return '';
				}
				return String(raw)
					.split(',')
					.map(part => String(part || '').trim())
					.filter(part => part && part !== '是' && part !== '否' && part !== 'true' && part !== 'false')
					.join(' / ') || String(raw).trim();
			},
			numFilter(value) {
				return Number(Number(value || 0).toFixed(2));
			},
			getUnitPrice(item) {
				if (!item || !item.goods) {
					return 0;
				}
				if (item.sku) {
					if (this.isAgency == 1) {
						return Number(item.sku.agencyPrice || 0);
					}
					if (this.relation) {
						return Number(item.sku.memberPrice || 0);
					}
					return Number(item.sku.skuPrice || 0);
				}
				if (this.isAgency == 1) {
					return Number(item.goods.agencyPrice || 0);
				}
				if (this.relation) {
					return Number(item.goods.memberPrice || 0);
				}
				return Number(item.goods.price || 0);
			},
			getLinePrice(item) {
				return this.numFilter(Number(item.unitPrice || 0) * Number(item.number || 0));
			},
			getStock(item) {
				if (item && item.sku && item.sku.stock !== undefined && item.sku.stock !== null) {
					return Number(item.sku.stock);
				}
				if (item && item.goods && item.goods.stock !== undefined && item.goods.stock !== null) {
					return Number(item.goods.stock);
				}
				return Number.MAX_SAFE_INTEGER;
			},
			normalizeCartItem(item) {
				const unitPrice = this.getUnitPrice(item);
				const number = Number(item.number || 1);
				const goods = item.goods ? {
					...item.goods
				} : {};
				goods.price = this.numFilter(unitPrice);
				goods.memberPrice = this.numFilter(unitPrice * number);
				goods.postagePrice = goods.postagePrice ? Number(goods.postagePrice) : 0;
				return {
					...item,
					number,
					unitPrice: this.numFilter(unitPrice),
					goods
				};
			},
			syncCartItemPrice(item) {
				item.goods.price = this.numFilter(item.unitPrice);
				item.goods.memberPrice = this.getLinePrice(item);
			},
			updateTabBarBadge(total) {
				if (total > 0) {
					uni.setTabBarBadge({
						index: 2,
						text: String(total)
					});
				} else {
					uni.removeTabBarBadge({
						index: 2
					});
				}
			},
			getSelectOrderList(type) {
				let userId = this.$queue.getData('userId');
				this.$Request.getT('/selfCart/list?page=0&size=200&userId=' + userId).then(res => {
					if (res.status === 0) {
						const list = [];
						this.updateTabBarBadge(res.data.totalElements || 0);
						if (res.data.content && res.data.content.length) {
							res.data.content.forEach(d => {
								if (!d.goods) {
									return;
								}
								if (d.goods.status == 1) {
									list.push(this.normalizeCartItem(d));
								} else {
									this.$Request.getT('/selfCart/deleteAll?ids=' + d.id).then(() => {});
								}
							});
						}
						this.cartList = list;
						this.selectedIds = this.selectedIds.filter(id => list.some(item => String(item.id) ===
							String(id)));
					}
					if (type === 'Refresh') {
						uni.stopPullDownRefresh();
					}
				});
			},
			toggleSelectAll() {
				if (!this.cartList.length) {
					return;
				}
				if (this.allSelected) {
					this.selectedIds = [];
				} else {
					this.selectedIds = this.cartList.map(item => item.id);
				}
			},
			changeQuantity(item, nextNumber) {
				if (nextNumber < 1) {
					uni.showModal({
						title: '温馨提示',
						content: '确认删除这个商品吗？',
						success: res => {
							if (res.confirm) {
								this.goDelete(item.id);
							}
						}
					});
					return;
				}
				if (nextNumber > this.getStock(item)) {
					this.$queue.showToast('商品只能买这么多了');
					return;
				}
				item.number = nextNumber;
				this.syncCartItemPrice(item);
			},
			handleDelete(item) {
				uni.showModal({
					title: '温馨提示',
					content: '确认删除这个商品吗？',
					success: res => {
						if (res.confirm) {
							this.goDelete(item.id);
						}
					}
				});
			},
			goDelete(ids) {
				this.$Request.getT('/selfCart/deleteAll?ids=' + ids).then(res => {
					if (res.status === 0) {
						this.$queue.showToast('删除成功');
						const idList = String(ids).split(',');
						this.cartList = this.cartList.filter(item => idList.indexOf(String(item.id)) === -1);
						this.selectedIds = this.selectedIds.filter(id => idList.indexOf(String(id)) === -1);
						this.updateTabBarBadge(this.cartList.length);
					}
				});
			},
			buildCheckoutGoods(item) {
				const data = JSON.parse(JSON.stringify(item));
				data.goods.WayList = [];
				if (Array.isArray(data.goods.brand)) {
					data.goods.brand.forEach(d => {
						if (d && d.brandName) {
							data.goods.WayList.push(d.brandName);
						}
					});
				}
				if (!data.goods.WayList.length) {
					data.goods.WayList = this.WayList.slice();
				}
				data.goods.brand = '请选择优惠券信息';
				data.goods.brandId = '';
				data.goods.descrition = '';
				data.goods.postagePrice = data.goods.postagePrice ? Number(data.goods.postagePrice) : 0;
				data.goods.buyReason = this.getLinePrice(item);
				data.goods.sendName = '请选择配送方式';
				data.goods.sendWay = 0;
				data.goods.defaultValue = '';
				data.goods.price = this.numFilter(item.unitPrice);
				data.goods.memberPrice = this.getLinePrice(item);
				data.number = item.number;
				return data;
			},
			goCheckMoney() {
				if (!this.selectedList.length) {
					this.$queue.showToast('请选择商品');
					return;
				}
				const datas = this.selectedList.map(item => this.buildCheckoutGoods(item));
				const ids = this.selectedList.map(item => item.id).join(',');
				const youfei = this.selectedList.reduce((total, item) => total + Number(item.goods.postagePrice || 0), 0);
				this.$queue.setData('shopCartOrderList', datas);
				uni.navigateTo({
					url: '/zysc/member/shopCartOrder?money=' + this.totalAmount + '&ids=' + ids + '&youfei=' + youfei
				});
			},
			goOrderDetail(id) {
				uni.navigateTo({
					url: '/zysc/index/commoditydetail?ordersId=' + id
				});
			},
			goHome() {
				uni.switchTab({
					url: '/pages/index/index'
				});
			}
		}
	}
</script>

<style lang="scss">
	page {
		background: #f6f6f6;
	}

	.cart-page {
		min-height: 100vh;
		position: relative;
		padding: 24rpx 24rpx calc(160rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;

		/* #ifdef H5 */
		// padding-bottom: calc(260rpx + env(safe-area-inset-bottom));
		/* #endif */
	}

	.cart-content {
		position: relative;
		z-index: 1;
		// padding-bottom: 260rpx;

		/* #ifdef H5 */
		// padding-bottom: 320rpx;
		/* #endif */
	}

	.cart-card {
		display: flex;
		align-items: center;
		padding: 24rpx 24rpx;
		margin-bottom: 20rpx;
		background: #ffffff;
		border-radius: 24rpx;
	}

	.cart-select {
		flex-shrink: 0;
		width: 44rpx;
		margin-right: 16rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.cart-image {
		width: 160rpx;
		height: 160rpx;
		border-radius: 16rpx;
		flex-shrink: 0;
		background: #f3f4f6;
	}

	.cart-main {
		flex: 1;
		min-width: 0;
		min-height: 160rpx;
		margin-left: 20rpx;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}

	.cart-info {
		min-width: 0;
	}

	.cart-title {
		font-size: 28rpx;
		line-height: 1.4;
		font-weight: 600;
		color: #1f2329;
	}

	.cart-subtitle {
		display: inline-block;
		margin-top: 10rpx;
		max-width: 100%;
		padding: 4rpx 12rpx;
		border-radius: 8rpx;
		background: #f5f6f8;
		font-size: 22rpx;
		line-height: 1.4;
		color: #8b919a;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		box-sizing: border-box;
	}

	.cart-footer {
		margin-top: 16rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
	}

	.cart-price-row {
		flex: 1;
		min-width: 0;
		display: flex;
		align-items: baseline;
		gap: 8rpx;
	}

	.cart-price {
		flex-shrink: 0;
		display: flex;
		align-items: baseline;
		font-size: 34rpx;
		line-height: 1;
		font-weight: 600;
		color: #ff5a1f;
		white-space: nowrap;
	}

	.cart-price-symbol {
		font-size: 22rpx;
		margin-right: 2rpx;
		font-weight: 500;
	}

	.cart-price-tip {
		font-size: 20rpx;
		font-weight: 400;
		line-height: 1;
		color: #9aa1ae;
		white-space: nowrap;
	}

	.cart-stepper {
		flex-shrink: 0;
		display: flex;
		align-items: center;
		gap: 12rpx;
	}

	.stepper-btn {
		width: 48rpx;
		height: 48rpx;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.stepper-btn--minus {
		background: #ffffff;
		border: 2rpx solid #d8dbe2;
	}

	.stepper-btn--minus.stepper-btn--disabled {
		border-color: #e7e9ee;
	}

	.stepper-btn--plus {
		background: #ff7a00;
	}

	.stepper-value {
		min-width: 32rpx;
		text-align: center;
		font-size: 28rpx;
		line-height: 1;
		color: #1f2329;
	}

	.empty-wrap {
		min-height: calc(100vh - 320rpx);
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
	}

	.empty-btn {
		margin-top: 36rpx;
		padding: 20rpx 56rpx;
		border-radius: 999rpx;
		background: linear-gradient(90deg, #ff9a1f 0%, #ff6a00 100%);
		font-size: 28rpx;
		color: #ffffff;
	}

	.cart-bottom {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 999999;
		display: flex;
		align-items: center;
		padding: 20rpx 24rpx calc(20rpx + env(safe-area-inset-bottom));
		background: #ffffff;
		box-shadow: 0 -8rpx 32rpx rgba(31, 35, 41, 0.06);
		box-sizing: border-box;

		/* #ifdef H5 */
		bottom: 100rpx;
		transform: translateZ(0);
		/* #endif */
	}

	.bottom-check {
		flex-shrink: 0;
		display: flex;
		align-items: center;
		width: 140rpx;
	}

	.bottom-check-icon {
		width: 40rpx;
		height: 40rpx;
		border-radius: 10rpx;
		border: 2rpx solid #d6dae2;
		display: flex;
		align-items: center;
		justify-content: center;
		background: #ffffff;
	}

	.bottom-check-icon--active {
		background: #ff7a00;
		border-color: #ff7a00;
	}

	.bottom-check-text {
		margin-left: 12rpx;
		font-size: 32rpx;
		color: #1f2329;
	}

	.bottom-summary {
		flex: 1;
		text-align: right;
		padding-right: 24rpx;
	}

	.bottom-summary-label {
		font-size: 24rpx;
		color: #ff6a00;
	}

	.bottom-summary-price {
		margin-left: 8rpx;
		font-size: 36rpx;
		line-height: 1;
		font-weight: 500;
		color: #ff6a00;
	}

	.bottom-submit {
		flex-shrink: 0;
		width: 164rpx;
		height: 84rpx;
		border-radius: 42rpx;
		background: linear-gradient(90deg, #ff9a1f 0%, #ff6a00 100%);
		font-size: 28rpx;
		font-weight: 400;
		color: #ffffff;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.bottom-submit--disabled {
		opacity: 0.45;
	}

	::v-deep .u-checkbox {
		margin-right: 0 !important;
	}

	::v-deep .u-checkbox__icon-wrap {
		border-radius: 10rpx !important;
	}

	::v-deep .u-swipe-action-item__content {
		background: transparent;
		z-index: 1;
	}

	::v-deep .u-swipe-action-item__right {
		z-index: 1;
	}
</style>
