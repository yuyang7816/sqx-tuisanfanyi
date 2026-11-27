<template>
	<view class="myTask">
		<u-sticky>
			<view class="order-tabs-wrap" v-if="className != 'tuikuan'">
				<u-tabs :list="tabList" :current="currentTabIndex" :is-scroll="true" lineColor="#FE6A22"
					lineWidth="64rpx" lineHeight="6rpx" :itemStyle="tabItemStyle" :activeStyle="tabActiveStyle"
					:inactiveStyle="tabInactiveStyle" @click="handleTabChange"></u-tabs>
			</view>
		</u-sticky>

		<!-- #ifdef MP-WEIXIN -->
		<view :style="className != 'tuikuan' ? 'padding-top: 12rpx;' : 'margin-top: 20rpx;'">
		<!-- #endif -->
			<!-- #ifndef MP-WEIXIN -->
			<view :style="className != 'tuikuan' ? 'padding-top: 12rpx;' : 'margin-top: 20rpx;'">
			<!-- #endif -->
				<view class="order-list-card" v-for="(item,index) in newsList" :key='index'>
					<view class="order-list-card__head">
						<view class="order-list-card__time">{{item.createAt}}</view>
						<view class="order-list-card__status">{{item.status}}</view>
					</view>
					<view class="order-list-card__body" @tap='goOrderDetail(item.id)'>
						<image :src="item.img" class="order-list-card__image"></image>
						<view class="order-list-card__content">
							<view class="order-list-card__title">{{item.title}}</view>
							<view class="order-list-card__desc" v-if="item.detailJson">
								{{item.detailJson}}×{{item.number}}
							</view>
							<view class="order-list-card__desc" v-else>×{{item.number}}</view>
							<view class="order-list-card__pay">
								<text class="order-list-card__pay-label">实付:</text>
								<text class="order-list-card__pay-unit">¥</text>
								<text class="order-list-card__pay-value">{{item.payMoney}}</text>
							</view>
						</view>
					</view>
					<view class="order-list-card__foot">
						<view class="order-list-card__actions">
							<view v-if="item.status == '待收货' && item.isExpress === 1"
								class='view_button1 view_button_primary' @tap='goconfirm(item)'>确认收货</view>
							<view v-if="item.status == '已退款' || item.status == '已评价' || item.status == '已取消'"
								class='view_button1' @tap='deleteOder(item.id)'>删除订单</view>
							<view v-if="item.detail == null || !item.detail" class='view_button1'
								@tap='upaddress(item)'>修改地址</view>
							<view v-if="item.status == '待发货'" class='view_button1' @tap='goRemind(item)'>提醒发货</view>

							<view
								v-if="item.status != '待处理' && item.status != '待付款' && item.status != '退款中' && item.status != '已退款' && item.status != '已取消' && item.status != '已同意退款待上传退款单号'&& item.status != '用户已上传单号待商家确认'"
								class='view_button1' @tap='goshouhou(item.id)'>售后</view>
							<view v-if="item.status == '已同意退款待上传退款单号'" class='view_button1' @tap='shangchuan(item.id)'>
								上传单号</view>
							<view v-if="item.status == '退款中' " class='view_button1' @tap='closeTuiKuan(item.id)'>取消退款
							</view>
							<view class='view_button3' v-if="item.status == '待评价'" @tap='gopinglun(item)'>
								评价领优惠
							</view>
							<view v-if="item.status == '待付款'" class='view_button1' @tap='goPinkCancle(item)'>取消订单</view>
							<view v-if="item.status == '待付款'" class='view_button1 view_button_primary'
								@tap='goPay(item)'>去支付</view>
							<view v-if="item.status == '待使用' && item.isExpress === 3"
								class='view_button1 view_button_primary' @tap='goconfirm(item)'>确认使用</view>
						</view>
					</view>
				</view>
				<!-- 悬浮上拉 -->
				<view class="scroll_top" @tap="topScrollTap" v-bind:class="[scrollTop ? 'active' : '', '']"
					style="bottom: 56px;"><text class="iconfont icon-shangla"></text></view>

				<!-- 加载更多提示 -->
				<view class="s-col is-col-24" v-if="newsList.length > 0">
					<load-more :loadingType="loadingType" :contentText="contentText"></load-more>
				</view>
				<!-- 加载更多提示 -->
				<!-- #ifdef H5 -->
				<empty :style="className != 'tuikuan' ? 'margin-top: 155rpx;' : 'margin-top: 80rpx;'"
					v-if="newsList.length === 0" des="暂无订单数据" show="false"></empty>
				<!-- #endif -->
				<!-- #ifdef MP-WEIXIN -->
				<empty class="empty-content1"
					:style="className != 'tuikuan' ? 'margin-top: 148rpx;' : 'margin-top: -20rpx;'"
					v-if="newsList.length === 0" des="暂无订单数据" show="false"></empty>
				<!-- #endif -->
				<!-- #ifdef APP-PLUS -->
				<empty :style="className != 'tuikuan' ? 'margin-top: 50rpx;' : 'margin-top: 0rpx;'"
					v-if="newsList.length === 0" des="暂无订单数据" show="false"></empty>
				<!-- #endif -->
			</view>



			<uni-popup ref="popupss" type="bottom">
				<view class="flex justify-center" style="width: 100%;height: 300rpx;background-color: #FFFFFF;">
					<view class="" style="width: 686rpx;height: 100%;padding-top: 50rpx;">
						<input type="text" v-model="refundOrderNum" placeholder="请输入单号"
							style="border: 1rpx solid #b08d37;height: 80rpx;border-radius: 16rpx;padding-left: 20rpx;" />
						<button @click="gototuihuo" type="default"
							style="height: 80rpx;line-height: 80rpx;font-size: 24rpx;margin-top: 60rpx;background-image: linear-gradient(to right,#b08d37,#edd4ae);color: #FFFFFF;">确认</button>
					</view>
				</view>
			</uni-popup>
		</view>
</template>

<script>
	export default {
		data() {
			return {
				refundOrderNum: '', //退货快递单号
				//0全部 1待支付 2已支付 3已完成 4已取消
				tabIndex: '0',
				tabBars: [{
						name: '全部',
						count: 0,
						id: '0'
					},
					{
						name: '待付款',
						count: 0,
						id: '1'
					},
					{
						name: '待发货',
						count: 0,
						id: '2'
					},
					{
						name: '待收货',
						count: 0,
						id: '3'
					},
					{
						name: '待评价',
						count: 0,
						id: '4'
					}
				],
				itemName: '',
				state: 0,
				isExpress: 0,
				newsList: [],
				className: '',
				type: 1,
				page: 0,
				size: 10,
				loadingType: 0,
				scrollTop: false,
				contentText: {
					contentdown: '上拉显示更多',
					contentrefresh: '正在加载...',
					contentnomore: '没有更多数据了'
				},
				ordersId: '',
			}
		},
		computed: {
			tabList() {
				return this.tabBars.map(item => ({
					...item,
					name: item.count ? item.name + '(' + item.count + ')' : item.name
				}));
			},
			currentTabIndex() {
				const current = Number(this.tabIndex);
				return Number.isNaN(current) ? 0 : current;
			},
			tabItemStyle() {
				return 'height: 80rpx; padding: 0 28rpx;';
			},
			tabActiveStyle() {
				return {
					color: '#333333',
					fontSize: '28rpx',
				};
			},
			tabInactiveStyle() {
				return {
					color: '#999999',
					fontSize: '28rpx',
				};
			}
		},
		onShow() {
			this.page = 0;
			let userId = this.$queue.getData('userId');
			if (userId) {
				this.getUserInfo(userId);
				this.getSelectOrderList('', this.tabIndex);
			}
		},
		onLoad(d) {
			if (d.id) {
				this.getListById(d.id);
			}

			if (d.itemName) {
				this.className = d.itemName;
				if (d.itemName == 'daifukuan') {
					this.tabIndex = 1;
				} else if (d.itemName == 'daifahuo') {
					this.tabIndex = 2;
				} else if (d.itemName == 'daishouhuo') {
					this.tabIndex = 3;
				} else if (d.itemName == 'yishouhuo') {
					this.tabIndex = 4;
				} else if (d.itemName == 'tuikuan') {
					uni.setNavigationBarTitle({
						title: '退款/售后'
					})
				}
			}

		},
		methods: {
			//上传单号
			gototuihuo() {
				if (this.refundOrderNum == '') {
					uni.showToast({
						title: '请上传单号后操作',
						icon: 'none'
					})
					return
				}
				let data = {
					ordersId: this.ordersId,
					refundOrderNum: this.refundOrderNum
				}
				this.$Request.postT('/orders/addRefundOrderNum', data).then(res => {
					if (res.status === 0) {
						uni.showToast({
							title: '上传成功'
						})
						this.ordersId = '';
						this.refundOrderNum = '';
						this.$refs.popupss.close()
						this.getSelectOrderList('', this.tabIndex);
					} else {
						this.$queue.showToast(res.msg);
					}
				});
			},
			//退货退款上传单号
			shangchuan(id) {
				this.ordersId = id
				this.$refs.popupss.open('top')
			},
			//取消退款
			closeTuiKuan(id) {
				uni.showModal({
					title: '温馨提示',
					content: '确定要取消当前退款操作吗？',
					showCancel: true,
					cancelText: '取消',
					confirmText: '确认',
					success: res => {
						if (res.confirm) {
							this.$Request.getT('/orders/refusedRefund?user=1&ordersId=' + id).then(res => {
								if (res.status === 0) {
									uni.showToast({
										title: '取消退款成功'
									})
									this.getSelectOrderList('', this.tabIndex);
								} else {
									this.$queue.showToast(res.msg);
								}
							});
						}
					}
				});
			},
			//修改地址
			upaddress(item) {
				uni.navigateTo({
					url: '/zysc/my/myaddress?type=1&box=' + JSON.stringify(item)
				})
			},
			goshouhou(id) {
				uni.navigateTo({
					url: '/pagesA/member/shouhou?id=' + id
				})
			},
			//获取用户信息
			getUserInfo(userId) {
				this.$Request.getT('/user/' + userId).then(res => {
					if (res.status === 0) {
						this.$queue.setData('image_url', res.data.image_url);
						this.$queue.setData('relation_id', res.data.relationId);
						this.$queue.setData('nickName', res.data.nickName);
						this.$queue.setData('isInvitation', res.data.isInvitation);
					}
				});
			},
			getDingDanCount() {
				let userId = this.$queue.getData('userId');
				this.$Request.getT('/orders/count?userId=' + userId).then(res => {
					if (res.status === 0) {
						this.tabBars[1].count = res.data.count1;
						this.tabBars[2].count = res.data.count2;
						this.tabBars[3].count = res.data.count3;
						this.tabBars[4].count = res.data.count4;
					}
				});
			},
			getSelectOrderList(type, status) {
				this.getDingDanCount();
				this.loadingType = 1;
				uni.showLoading({
					title: '加载中...'
				});
				let userId = this.$queue.getData('userId');
				if (this.className === 'tuikuan') {
					this.$Request.getT('/orders/findMyRefundList?page=' + this.page + '&size=' + this.size + '&userId=' +
						userId).then(
						res => {
							if (res.status === 0) {
								if (this.page === 0 || res.status) {
									this.newsList = [];
								}
								res.data.content.forEach(d => {
									if (d.status === 1) {
										d.status = '待付款'
									} else if (d.status === 2) {
										d.status = '待发货'
									} else if (d.status === 3) {
										if (d.isExpress != 3) {
											d.status = '待收货'
										} else {
											d.status = '待使用'
										}
									} else if (d.status === 4) {
										d.status = '待评价'
									} else if (d.status === 5) {
										d.status = '已取消'
									} else if (d.status === 6) {
										d.status = '退款中'
									} else if (d.status === 7) {
										d.status = '已退款'
									} else if (d.status === 8) {
										d.status = '拒绝退款'
									} else if (d.status === 9) {
										d.status = '待处理'
									} else if (d.status === 10) {
										d.status = '已评价'
									} else if (d.status === 11) {
										d.status = '已同意退款待上传退款单号'
									} else if (d.status === 12) {
										d.status = '用户已上传单号待商家确认'
									}
									this.newsList.push(d);
								});

								if (res.data.content.length === this.size) {
									this.loadingType = 0;
								} else {
									this.loadingType = 3;
								}
							} else {
								this.loadingType = 2;
							}
							uni.hideLoading();
							if (type === 'Refresh') {
								uni.stopPullDownRefresh(); // 停止刷新
							}
						});
				} else {
					this.$Request.getT('/orders/findMyList?page=' + this.page + '&size=' + this.size + '&userId=' +
						userId +
						'&status=' +
						status).then(res => {
						if (res.status === 0) {
							if (this.page === 0 || res.status) {
								this.newsList = [];
							}
							res.data.content.forEach(d => {
								if (d.status === 1) {
									d.status = '待付款'
								} else if (d.status === 2) {
									d.status = '待发货'
								} else if (d.status === 3) {
									if (d.isExpress != 3) {
										d.status = '待收货'
									} else {
										d.status = '待使用'
									}
								} else if (d.status === 4) {
									d.status = '待评价'
								} else if (d.status === 5) {
									d.status = '已取消'
								} else if (d.status === 6) {
									d.status = '退款中'
								} else if (d.status === 7) {
									d.status = '已退款'
								} else if (d.status === 8) {
									d.status = '拒绝退款'
								} else if (d.status === 9) {
									d.status = '待处理'
								} else if (d.status === 10) {
									d.status = '已评价'
								} else if (d.status === 11) {
									d.status = '已同意退款待上传退款单号'
								} else if (d.status === 12) {
									d.status = '用户已上传单号待商家确认'
								}
								this.newsList.push(d);
							});
							if (res.data.content.length === this.size) {
								this.loadingType = 0;
							} else {
								this.loadingType = 3;
							}
						} else {
							this.loadingType = 2;
						}
						uni.hideLoading();
						if (type === 'Refresh') {
							uni.stopPullDownRefresh(); // 停止刷新
						}
					});
				}

			},
			gopinglun(item) {
				uni.navigateTo({
					url: './pinglun?ordersId=' + item.id
				});
			},
			goPinkCancle(item) {
				console.log(';llll', item)
				uni.showModal({
					title: '温馨提示',
					content: '确定要取消此订单吗？',
					showCancel: true,
					cancelText: '取消',
					confirmText: '确认',
					success: res => {
						if (res.confirm) {
							this.$Request.getT('/orders/cancel?id=' + item.id).then(res => {
								if (res.status === 0) {
									// this.getListById(this.id);
									uni.showToast({
										title: '取消成功',
										icon: 'none'
									})
									this.getSelectOrderList('', this.tabIndex);
								} else {
									this.$queue.showToast(res.msg);
								}
							});
						}
					}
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
									this.getSelectOrderList('', this.tabIndex);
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
									this.getSelectOrderList('', this.tabIndex);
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
			goOrderDetail(id) {
				uni.navigateTo({
					url: '../member/orderdetail?id=' + id
				});
			},
			deleteOder(id) {
				uni.showModal({
					title: '温馨提示',
					content: '确定要删除此订单吗？',
					showCancel: true,
					cancelText: '取消',
					confirmText: '确认',
					success: res => {
						if (res.confirm) {
							this.$Request.getT('/orders/delete?id=' + id).then(res => {
								if (res.status === 0) {
									this.page = 0;
									this.getSelectOrderList('', this.tabIndex);
								} else {
									this.$queue.showToast(res.msg);
								}
							});
						}
					}
				});
			},
			handleTabChange(item) {
				this.switchTab(item.index);
			},
			tabSlect(item) {
				this.switchTab(item.id);
			},
			switchTab(index) {
				this.page = 0;
				this.tabIndex = index;
				this.newsList = [];
				this.getSelectOrderList('switch', this.tabIndex);
			},
			topScrollTap: function() {
				uni.pageScrollTo({
					scrollTop: 0,
					duration: 300
				});
			}
		},
		//统一登录跳转
		goLoginInfo() {
			uni.navigateTo({
				url: '/member/register'
			});
		},
		getListById(id) {
			uni.showLoading({
				title: '加载中...'
			});
			this.$Request.getT('/orders/find?id=' + id).then(res => {
				if (res.status === 0) {
					// this.state = res.data.status;
					console.log('res', res)
					// 			if (res.data.status === 1) {
					// 				res.data.status = '待付款'
					// 			} else if (res.data.status === 2) {
					// 				res.data.status = '待发货'
					// 			} else if (res.data.status === 3) {
					// 				if (res.data.isExpress != 3) {
					// 					res.data.status = '待收货'
					// 				} else {
					// 					res.data.status = '待使用'
					// 				}
					// 			} else if (res.data.status === 4) {
					// 				res.data.status = '待评价'
					// 			} else if (res.data.status === 5) {
					// 				res.data.status = '已取消'
					// 			} else if (res.data.status === 6) {
					// 				res.data.status = '退款中'
					// 			} else if (res.data.status === 7) {
					// 				res.data.status = '已退款'
					// 			} else if (res.data.status === 8) {
					// 				res.data.status = '拒绝退款'
					// 			} else if (res.data.status === 9) {
					// 				res.data.status = '待处理';
					// 				this.getpinkUserList(res.data.groupPinkId);
					// 			} else if (res.data.status === 10) {
					// 				res.data.status = '已评价'
					// 			}
					// 			this.list = res.data;
					// 			this.isRefund = res.data.isRefund;
					// 			this.isExpress = res.data.isExpress;
					// 			if (res.data.refund) {
					// 				this.refund = res.data.refund;
					// 				this.refusedRefund = res.data.refusedRefund;
					// 			}

					// 			if (res.data.payWay === 1 || res.data.payWay === 2 || res.data.payWay === 3) {
					// 				this.payWay = '微信';
					// 			} else if (res.data.payWay === 4 || res.data.payWay === 5) {
					// 				this.payWay = '支付宝';
					// 			} else if (res.data.payWay === 6) {
					// 				this.payWay = '零钱';
					// 			} else {
					// 				this.payWay = '待支付';
					// 			}

				}
				uni.hideLoading();
			});
		},
		onPageScroll: function(e) {
			this.scrollTop = e.scrollTop > 200;
		},
		onReachBottom: function() {
			this.page = this.page + 1;
			this.getSelectOrderList('', this.tabIndex);
		},
		onPullDownRefresh: function() {
			this.page = 0;
			this.getSelectOrderList('Refresh', this.tabIndex);
		}
	}
</script>

<style lang="less" scoped>
	@import '../../static/less/index.less';
	@import '../../static/css/index.css';

	page {
		background: #F6F6F6;
	}

	.myTask {
		width: 100%;
		min-height: 100vh;
		background: #F6F6F6;
	}

	.order-tabs-wrap {
		position: relative;
		background: #FFFFFF;
		padding: 0 12rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.03);
	}

	.order-list-card {
		margin: 20rpx auto 0;
		width: 92%;
		background: #FFFFFF;
		border-radius: 24rpx;
		overflow: hidden;
	}

	.order-list-card__head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 28rpx 28rpx 22rpx;
		border-bottom: 1rpx solid #F0F0F0;
	}

	.order-list-card__time {
		font-size: 24rpx;
		line-height: 34rpx;
		color: #A0A0A0;
	}

	.order-list-card__status {
		min-width: 120rpx;
		height: 46rpx;
		padding: 0 22rpx;
		line-height: 46rpx;
		text-align: center;
		font-size: 24rpx;
		color: #FF5E2C;
		border: 1rpx solid #FF7A52;
		border-radius: 12rpx;
		box-sizing: border-box;
	}

	.order-list-card__body {
		display: flex;
		padding: 26rpx 28rpx;
	}

	.order-list-card__image {
		width: 140rpx;
		height: 140rpx;
		border-radius: 12rpx;
		flex-shrink: 0;
		background: #F3F3F3;
	}

	.order-list-card__content {
		flex: 1;
		min-width: 0;
		margin-left: 20rpx;
	}

	.order-list-card__title {
		font-size: 34rpx;
		line-height: 48rpx;
		font-weight: 700;
		color: #2B2B2B;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 1;
	}

	.order-list-card__desc {
		margin-top: 10rpx;
		font-size: 24rpx;
		line-height: 34rpx;
		color: #A0A0A0;
		word-break: break-all;
	}

	.order-list-card__pay {
		margin-top: 22rpx;
		font-size: 0;
		color: #2B2B2B;
	}

	.order-list-card__pay-label {
		font-size: 22rpx;
		line-height: 32rpx;
		color: #A0A0A0;
		margin-right: 8rpx;
	}

	.order-list-card__pay-unit {
		font-size: 24rpx;
		line-height: 34rpx;
		font-weight: 600;
	}

	.order-list-card__pay-value {
		font-size: 38rpx;
		line-height: 44rpx;
		font-weight: 700;
	}

	.order-list-card__commission {
		padding: 0 28rpx 10rpx 188rpx;
		font-size: 24rpx;
		line-height: 34rpx;
		color: #909399;
	}

	.order-list-card__commission--extra {
		padding-bottom: 18rpx;
	}

	.order-list-card__foot {
		padding: 20rpx 28rpx 22rpx;
		border-top: 1rpx solid #F0F0F0;
	}

	.order-list-card__actions {
		display: flex;
		justify-content: flex-end;
		align-items: center;
		flex-wrap: wrap;
		gap: 16rpx;
	}

	.empty-content {
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;

		position: fixed;
		left: 0;
		top: 0;
		/* #ifdef MP-WEIXIN */
		top: 80rpx;
		/* #endif */
		right: 0;
		bottom: 0;
		background: #FFFFFF;
		padding-bottom: 120rpx;

		&-image {
			width: 200rpx;
			height: 200rpx;
		}
	}

	.empty-content1 {
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;

		position: fixed;
		left: 0;
		top: 0;
		right: 0;
		bottom: 0;
		background: #FFFFFF;
		padding-bottom: 120rpx;

		&-image {
			width: 200rpx;
			height: 200rpx;
		}
	}

	.view_button {
		min-width: 180rpx;
		text-align: center;
		background: #FE580D;
		color: #FFFFFF;
		padding: 15rpx 0rpx;
		margin-left: 20rpx;
		border-radius: 50rpx;
	}

	.view_button1 {
		min-width: 154rpx;
		height: 64rpx;
		line-height: 60rpx;
		padding: 0 26rpx;
		margin-left: 0;
		font-size: 24rpx;
		color: #A0A0A0;
		border: 2rpx solid #E6E6E6;
		background: #F6F6F6;
		border-radius: 32rpx;
		text-align: center;
		box-sizing: border-box;
	}

	.view_button3 {
		min-width: 176rpx;
		height: 64rpx;
		padding: 0 22rpx;
		text-align: center;
		background: #FE580D;
		color: #FFFFFF;
		margin-left: 0;
		border-radius: 32rpx;
		font-size: 24rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		box-sizing: border-box;
	}

	.view_button_primary {
		color: #FFFFFF;
		border-color: #FE6A22;
		background: linear-gradient(90deg, #FF9A17 0%, #FF6A1D 100%);
	}

	.tui-line-h {
		/* #ifdef APP-PLUS */
		height: 1rpx;
		background-color: #cccccc;
		/* #endif */
		position: relative;
	}

	/* #ifndef APP-PLUS*/
	.tui-line-h::after {
		content: '';
		position: absolute;
		border-bottom: 1rpx solid #cccccc;
		-webkit-transform: scaleY(0.5);
		transform: scaleY(0.5);
		bottom: 0;
		right: 0;
		left: 0;
	}

	/* #endif */

	.tui-tab-item {
		/* #ifndef APP-PLUS */
		display: flex;
		/* #endif */
	}

	.tui-tab-item-title {
		color: #999999;
		font-size: 30rpx;
		height: 80rpx;
		line-height: 80rpx;
		flex-wrap: nowrap;
		white-space: nowrap;
	}

	.tui-tab-item-title-active {
		color: #333333;
		font-size: 32rpx;
		font-weight: bold;
		border-bottom-width: 7rpx;
		text-align: center;
	}

	.order_box {
		display: flex;
		align-items: center;
		justify-content: space-between;
		height: 80rpx;
		width: 90%;
		margin: 0 auto;

		font-size: 28rpx;
		font-family: PingFang SC;
		font-weight: 500;
	}
</style>
