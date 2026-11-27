<template>
	<view class="container">
		<view style="margin-top: 1px" class="list-cell b-b" @click="navTo1('/pagesA/member/xieyi')" hover-class="cell-hover"
		 :hover-stay-time="50">
			<text class="cell-tit">用户协议</text>
			<text class="cell-more yticon icon-you" style="color: #000;font-weight: bold;"></text>
		</view>
		<view style="margin-top: 1px" class="list-cell b-b" @click="navTo1('/pagesA/member/mimi')" hover-class="cell-hover"
		 :hover-stay-time="50">
			<text class="cell-tit">隐私政策</text>
			<text class="cell-more yticon icon-you" style="color: #000;font-weight: bold;"></text>
		</view>
		<view style="margin-top: 1px" class="list-cell b-b" @click="about('关于')" hover-class="cell-hover" :hover-stay-time="50">
			<text class="cell-tit">关于我们</text>
			<text class="cell-more yticon icon-you" style="color: #000;font-weight: bold;"></text>
		</view>
		<view style="margin-top: 1px" class="list-cell b-b" @click="toLogout" hover-class="cell-hover" :hover-stay-time="50"  v-if="isShow">
			<text class="cell-tit">退出登录</text>
			<text class="cell-more yticon icon-you" style="color: #000;font-weight: bold;"></text>
		</view>
		<!-- <button v-if="isShow || isWXShow" class="confirm-btn" @click="toLogout">退出登录</button> -->
	</view>
</template>

<script>
	import {
		mapMutations
	} from 'vuex';
	export default {
		data() {
			return {
				tbShow: false,
				wxShow: false,
				isShow: false,
				isWXShow: false,
				relation_id: '',
				guanyu:''
			};
		},
		onShow() {
			let token = this.$queue.getData('token');
			if (token) {
				this.isShow = true;
			}
		},
		onLoad() {
			this.guanyu = this.$queue.getData('GYWN');
			// #ifdef H5
			let target = navigator.userAgent.toLowerCase();
			let isWeixin = (/micromessenger/.test(target)) ? true : false;
			this.payList = [];
			if (isWeixin) {
				this.isWXShow = false;
			} else {
				this.isWXShow = true;
			}
			// #endif
			// #ifdef APP-PLUS
			this.isWXShow = true;
			// #endif
			let userId = this.$queue.getData('userId');
			if (userId) {
				this.$Request.getT('/user/' + userId).then(res => {
					if (res.data.tb_openid) {
						this.tbShow = true;
					}
				});
			}
		},
		methods: {
			...mapMutations(['logout']),

			navTo(url) {
				let token = this.$queue.getData('token');
				if (token) {
					uni.navigateTo({
						url: url
					});
				} else {
					uni.navigateTo({
					url: '/member/register'
					});
				}
			},
			navTo1(url) {
				uni.navigateTo({
					url: url
				});
			},
			about(url) {
				uni.showModal({
					showCancel: false,
					title: '关于我们',
					content: this.guanyu,
					success: e => {
						if (e.confirm) {}
					}
				});
			},
			//退出登录
			toLogout() {
				let that = this;
				uni.showModal({
					title: '退出提醒',
					content: '确定要退出登录么',
					success: e => {
						if (e.confirm) {
							that.$queue.remove('token');
							that.$queue.remove('userId');
							that.$queue.remove('mobile');
							that.$queue.remove('openid');
							that.$queue.remove('grade');
							that.$queue.remove('nickName');
							that.$queue.remove('isInvitation');
							that.$queue.remove('image_url');
							that.$queue.remove('relation_id');
							that.$queue.remove('relation');
							that.isShow = false;
							setTimeout(() => {
								uni.switchTab({
									url: '/pages/user/index'
								});
							}, 200);
						}
					}
				});
			}
		}
	};
</script>

<style lang="scss">
	page {
		background: $page-color-base;
	}

	.confirm-btn {
		width: 300px;
		height: 42px;
		line-height: 42px;
		border-radius: 30px;
		margin-top: 60rpx;
		background: #1a1a1a;
		color: #fff;
		font-size: $font-lg;

		&:after {
			border-radius: 60px;
		}
	}

	.list-cell {
		display: flex;
		align-items: baseline;
		padding: 10px $page-row-spacing;
		line-height: 30px;
		position: relative;
		background: #fff;
		justify-content: center;

		&.log-out-btn {
			margin-top: 20px;

			.cell-tit {
				color: $uni-color-primary;
				text-align: center;
				margin-right: 0;
			}
		}

		&.cell-hover {
			background: #fafafa;
		}

		&.b-b:after {
			left: 16px;
		}

		&.m-t {
			margin-top: 9px;
		}

		.cell-more {
			align-self: baseline;
			font-size: $font-lg;
			color: $font-color-light;
			margin-left: 6px;
		}

		.cell-tit {
			flex: 1;
			font-size: $font-base + 2rpx;
			color: $font-color-dark;
			margin-right: 6px;
		}

		.cell-tip {
			font-size: $font-base;
			color: $font-color-light;
		}

		switch {
			transform: translateX(8px) scale(0.84);
		}
	}
</style>
