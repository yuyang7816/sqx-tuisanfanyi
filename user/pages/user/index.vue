<template>
	<view class="container padding-bottom">
		<view>
			<!-- 小程序显示 -->
			<view class="user-info-box">
				<!-- #ifdef APP-PLUS -->
				<view style="display: flex;flex-direction: row;padding-top: 70rpx;">
				<!-- #endif -->
					<!-- #ifndef APP-PLUS -->
					<view style="display: flex;flex-direction: row;padding-top: 30rpx;">
					<!-- #endif -->
						<view style="margin-left: 14rpx;" class="portrait-box">
							<block v-if="userId">
								<!-- #ifdef MP-WEIXIN -->
								<button open-type="chooseAvatar" @chooseavatar="onChooseAvatar"
									style="width: 110rpx;height: 110rpx;border-radius: 50%;margin-left: 20rpx;">
									<image style="width: 110rpx;height: 110rpx;margin-left: 0;border-radius: 50%;"
										:src="image_url"></image>
								</button>
								<!-- #endif -->
							</block>
							<!-- #ifndef MP-WEIXIN -->
							<image v-if="userId" class="portrait" :src="image_url" @click.stop="goLogin"></image>
							<!-- #endif -->
							<image v-if="!userId" class="portrait" src="/static/logo2.png" @click.stop="goLogin">
							</image>
						</view>
						<view class="user-meta-wrap">
							<view v-if="isLogin" class="user-meta-content">
								<view class="info-box flex align-center" @click.stop="goupname">
									<text class="username">{{ mobile ? mobile : '游客' }}</text>
								</view>
								<view class="info-box1 flex align-center">
									<text>ID:{{relationId?relationId:''}}</text>
								</view>
							</view>
							<view v-else class="text-xl text-bold margin-top text-black margin-left"
								@click.stop="goLogin">
								登录
							</view>
						</view>
					</view>
					<view class="flex align-center padding" v-if="xcxSelect!='否'"
						style="background: #FFFFFF;width: 686rpx;margin: 24rpx 36rpx 20rpx;border-radius: 24rpx;">
						<view style="width: 45%;" @click="navToLogins('/member/moneyShouyi')">
							<view class="text-lg text-bold margin-bottom-xs">我的收益</view>
							<view class="text-cut" style="color: #212640;font-size: 26rpx;">可用余额：¥{{moneys}}</view>
						</view>
						<view style="width: 1rpx;height:64rpx;background: #E5E5E5;"></view>
						<view style="width: 45%;margin-left: 40rpx" @click="navToLogins('/member/cashDetail')">
							<view class="text-lg text-bold margin-bottom-xs">钱包提现</view>
							<view style="color: #212640;font-size: 26rpx;">可提现：¥{{moneys}}</view>
						</view>
					</view>
				</view>
			</view>

			<view style="background: #FFFFFF;width: 686rpx;margin: 20rpx 36rpx;margin-top: 20rpx;border-radius: 24rpx;"
				@click="navToLogins('/zysc/my/myList?itemName=quanbu')">
				<view class="tui-box tui-tool-box" style="margin:0 auto;">
					<view class="tui-cell-header">
						<view class="text-lg"
							style="font-size: 32rpx;font-family: PingFang SC;font-weight: 800;color: #1A1A1A;">
							我的订单</view>
						<view class="tui-tits">
							<u-icon name="arrow-right" color="#1A1A1A" size="20"></u-icon>
						</view>
					</view>
					<view style="width: 100%;height: 1rpx;border: 2rpx solid #efefef;"></view>
					<view class="tui-order-list tui-flex-wrap1 ">
						<view class="tui-tool-item1"
							@click.stop="navToLogins('/zysc/my/myList?itemName=daifukuan')">
							<min-badge :count='dingdanCountList.count1'>
								<view class="tui-icon-box">
									<image src="/static/img/my/dfk.png" class="tui-tool-icon1">
									</image>
								</view>
							</min-badge>
							<view class="tui-tool-text1">待付款</view>
						</view>
						<view class="tui-tool-item1"
							@click.stop="navToLogins('/zysc/my/myList?itemName=daifahuo')">
							<min-badge :count='dingdanCountList.count2'>
								<view class="tui-icon-box">
									<image src="/static/img/my/dfh.png" class="tui-tool-icon1">
									</image>
								</view>
							</min-badge>
							<view class="tui-tool-text1">待发货</view>
						</view>
						<view class="tui-tool-item1"
							@click.stop="navToLogins('/zysc/my/myList?itemName=daishouhuo')">
							<min-badge :count='dingdanCountList.count3'>
								<view class="tui-icon-box">
									<image src="/static/img/my/dsh.png" class="tui-tool-icon1"></image>
								</view>
							</min-badge>
							<view class="tui-tool-text1">待收货</view>
						</view>
						<view class="tui-tool-item1"
							@click.stop="navToLogins('/zysc/my/myList?itemName=yishouhuo')">
							<min-badge :count='dingdanCountList.count4'>
								<view class="tui-icon-box">
									<image src="/static/img/my/dpj.png" class="tui-tool-icon1"></image>
								</view>
							</min-badge>
							<view class="tui-tool-text1">待评价</view>
						</view>
						<view class="tui-tool-item1"
							@click.stop="navToLogins('/zysc/my/myList?itemName=tuikuan')">
							<min-badge :count='dingdanCountList.count5'>
								<view class="tui-icon-box">
									<image src="/static/img/my/thsh.png" class="tui-tool-icon1">
									</image>
								</view>
							</min-badge>
							<view class="tui-tool-text1">退款/售后</view>
						</view>
					</view>
				</view>
			</view>
			<view style="background: #FFFFFF;width: 686rpx;border-radius: 24rpx;margin: 20rpx auto;">
				<view class="tui-box tui-tool-box" style="margin:0 auto;padding-bottom: 10rpx;">
					<view class="tui-cell-header">
						<view class="tui-cell-title">推荐工具</view>
					</view>
					<view class="tui-order-list tui-flex-wrap padding-lr-xs">
						<view v-if="isEnable != '否'" class="tui-tool-item"
							@click="navToLogin('/zysc/my/myaddress')">
							<view class="tui-icon-box">
								<image src="/static/img/my/address.png" class="tui-tool-icon"></image>
							</view>
							<view class="tui-tool-text">地址管理</view>
						</view>
						<view class="tui-tool-item" @click="navToYaoqingLogins('/member/yao')">
							<view class="tui-icon-box">
								<image src="/static/img/my/share.png" class="tui-tool-icon"></image>
							</view>
							<view class="tui-tool-text ">分享好友</view>
						</view>
						<view class="tui-tool-item" @click="navToYaoqingLogins('/package/pages/tsfy/index')">
							<view class="tui-icon-box">
								<image src="/static/img/my/tsfy.png" class="tui-tool-icon"></image>
							</view>
							<view class="tui-tool-text ">推三反一</view>
						</view>
						<view class="tui-tool-item" @click="navToLogin('/member/youhuijuan')">
							<view class="tui-icon-box">
								<image src="/static/img/my/yhq.png" class="tui-tool-icon"></image>
							</view>
							<view class="tui-tool-text ">优惠券</view>
						</view>
						<!-- #ifdef MP-WEIXIN -->
						<view class="tui-tool-item">
							<view class="tui-icon-box">
								<button open-type="contact"
									style="background: none;border: none;font-size: 28rpx;line-height: 40rpx;text-align: center;width: 100%;">
									<image src="/static/img/my/lxkf.png" class="tui-tool-icon"
										style="margin-left: 22rpx;"></image>
									<view class="tui-tool-text">联系客服</view>
								</button>
							</view>
						</view>
						<!-- #endif -->
						<!-- #ifndef MP-WEIXIN -->
						<view class="tui-tool-item" @click="goMaiJia">
							<view class="tui-icon-box">
								<image src="/static/img/my/lxkf.png" class="tui-tool-icon"></image>
							</view>
							<view class="tui-tool-text">联系客服</view>
						</view>
						<!-- #endif -->
						<view class="tui-tool-item" @click="navTo('/pagesA/member/feedback')">
							<view class="tui-icon-box">
								<image src="/static/img/my/fk.png" class="tui-tool-icon"></image>
							</view>
							<view class="tui-tool-text">意见反馈</view>
						</view>
						<view class="tui-tool-item" @click="navTo('/pagesA/member/message')">
							<view class="tui-icon-box">
								<image src="/static/img/my/msg.png" class="tui-tool-icon"></image>
							</view>
							<view class="tui-tool-text">我的消息</view>
						</view>
						<view class="tui-tool-item" @click="navTo('/pagesA/member/set')">
							<view class="tui-icon-box">
								<image src="/static/img/my/setting.png" class="tui-tool-icon"></image>
							</view>
							<view class="tui-tool-text">设置中心</view>
						</view>
					</view>
				</view>
			</view>
			<uni-popup ref="isPhonePopup" type="center" :mask-click="false">
				<view class="" style="width: 500rpx;height: 300rpx;background-color: #FFFFFF;border-radius: 24rpx;">
					<view class=""
						style="width: 100%;text-align: center;font-size: 32rpx;padding-top: 20rpx;font-weight: bold;">
						请授权手机号
					</view>
					<view class="" style="width: 100%;margin-top: 40rpx;text-align: center;">
						绑定手机号才可以使用全部功能
					</view>
					<view class="flex justify-center"
						style="width: 100%;margin-top: 60rpx;padding-bottom: 20rpx;height: 80rpx;">
						<button @click="qvxiaophone"
							style="width: 40%;font-size: 24rpx;color: #FE580D;border: 1rpx solid #FE580D;background-color: #FFFFFF;box-sizing: border-box;"
							class="bottom flex justify-center align-center">
							取消
						</button>
						<button style="background-color: #FE580D;color: #FFFFFF;width: 40%;font-size: 24rpx;"
							class="bottom flex justify-center align-center" open-type="getPhoneNumber"
							@getphonenumber="getPhoneNumber">
							授权手机号
						</button>
					</view>

				</view>
			</uni-popup>
		</view>
</template>
<script>
	import minBadge from '@/components/min-badge/min-badge'
	import configdata from '../../common/config.js';
	import uniCountdown from '@/components/uni-countdown/uni-countdown.vue';
	export default {
		components: {
			uniCountdown,
			minBadge
		},
		data() {
			return {
				isAgency: 0,

				memer: 0,
				isLogin: false,
				mobile: '',
				image_url: '/static/logo2.png',
				gender: '',
				JuanCount: 0,
				moneys: '0',
				dingdanCountList: {},
				phone: '',
				isEnable: '否',
				userId: '',
				xcxSelect: '否',
				relationId: '',
			};
		},

		onLoad() {
			this.xcxSelect = this.$queue.getData('xcxSelect');
			// this.$refs.isPhonePopup.open();
			let a = this.$queue.getData("isEnable")
			if (a) {
				this.isEnable = a;
			}

			let userId = this.$queue.getData('userId');

			if (userId) {
				this.getUserInfo(userId);
				this.userId = userId
			} else {
				this.userId = ''
				this.relationId = ''
			}
			//#ifdef H5
			if (window.location.href.indexOf('?invitation=') !== -1 || window.location.href.indexOf('&invitation=') !== -
				1) {
				if (window.location.href.indexOf('?invitation=') !== -1) {
					this.$queue.setData('relation', window.location.href.split('?invitation=')[1].split('&')[0]);
				} else {
					this.invitation = window.location.href.split('&invitation=')[1].split('&')[0];
					this.$queue.setData('relation', window.location.href.split('&invitation=')[1].split('&')[0]);
				}
			}
			//#endif

			// setInterval(d => {
			// 	this.jiaobiaoNumber = this.$queue.getData('kefuNumber');
			// }, 1000);
		},
		onShow() {
			let a = this.$queue.getData("isEnable")
			if (a) {
				this.isEnable = a;
			}
			let mobile = this.$queue.getData('nickName');
			this.phone = this.$queue.getData('mobile');
			let image_url = this.$queue.getData('image_url');
			let gender = this.$queue.getData('gender');

			if (mobile && mobile !== 'undefined') {
				this.mobile = mobile;
			} else {
				this.mobile = '';
			}
			if (image_url && image_url !== 'undefined') {
				if (image_url !=
					'https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132'
				) {
					this.image_url = image_url;
				} else {
					this.image_url = '../../static/logo2.png';
				}
			} else {
				this.image_url = '../../static/logo2.png';
			}
			if (gender) {
				this.gender = gender;
			}
			let userId = this.$queue.getData('userId');
			if (userId) {
				this.userId = userId
				this.isLogin = true;
				this.getDingDanCount();
				this.getUserInfo(userId);
				this.$Request.getT('/cash/money/' + userId).then(res => {
					if (res.status === 0 && res.data) {
						this.moneys = parseFloat(res.data).toFixed(2);
					} else {
						this.moneys = '0';
					}
				});
			} else {
				this.memer = 0;
				this.dingdanCountList = {};
				this.isLogin = false;
				this.moneys = '0';
				this.userId = ''
			}
			this.getYouHuiJuanCount();
		},
		methods: {
			goMaiJia() {
				this.$queue.Changekefu();
			},
			//取消授权手机号
			qvxiaophone() {
				this.$refs.isPhonePopup.close();
			},
			//更新手机号
			upPhone(phone) {
				this.$Request.postT("/user/updateUser", {
					userId: this.$queue.getData("userId"),
					phone: phone,
				}).then(res => {
					if (res.status === 0) {
						uni.showToast({
							title: '更新成功'
						})
						this.$refs.isPhonePopup.close();
						this.getUserInfo(this.$queue.getData('userId'));
					} else {
						uni.hideLoading();
						uni.showModal({
							showCancel: false,
							title: '更新失败',
							content: res.msg,
						});
					}
				});
			},
			//授权成功后换取手机号
			setPhoneByInsert(decryptData, iv, session_key) {
				this.$queue.showLoading('更新中...');
				let data = {
					decryptData: decryptData,
					key: session_key,
					iv: iv
				};
				this.$Request.postJson('/wx/selectPhone', data).then(res => {
					if (res.status === 0) {
						uni.hideLoading();
						this.upPhone(res.data.phoneNumber)
					} else {
						uni.hideLoading();
						this.$queue.showToast(res.msg);
					}
				});
			},
			//手机号授权
			getPhoneNumber: function(e) {
				let _this = this
				console.log(e);
				if (e.detail.errMsg == 'getPhoneNumber:fail user deny') {
					console.log('用户拒绝提供手机号');
				} else {
					console.log('用户同意提供手机号');
					uni.login({
						provider: 'weixin',
						success: function(loginRes) {
							let code = loginRes.code;
							let data = {
								code: code
							};
							_this.$Request.postJson("/wx/mp/login", data).then(res => {
								if (res.status === 0) {
									_this.setPhoneByInsert(e.detail.encryptedData, e.detail.iv, res
										.data.session_key);
								}
							});
						},
					});

				}
			},
			//微信填写能力获取头像
			onChooseAvatar(e) {
				console.log(e.detail.avatarUrl)
				let that = this;
				let userId = this.$queue.getData('userId');
				let token = uni.getStorageSync('token');
				uni.showLoading({
					title: '上传中...'
				});
				uni.uploadFile({
					// url: config.APIHOST1 + '/alioss/upload', //仅为示例，非真实的接口地址
					url: that.config("APIHOST1") + '/alioss/upload', //仅为示例，非真实的接口地址
					filePath: e.detail.avatarUrl,
					header: {
						token: token
					},
					name: 'file',
					success: uploadFileRes => {
						let url = JSON.parse(uploadFileRes.data).data;

						that.$Request.postJson(
							'/user/updateImgUrl?userId=' +
							userId + '&imgUrl=' + url).then(
							res => {
								uni.hideLoading();
								if (res.status === 0) {
									that.$queue.showToast(
										"更新成功");
									that.getUserInfo(userId);
								}
							});
					}
				});

			},
			getDingDanCount() {
				let userId = this.$queue.getData('userId');
				let count = 0;
				this.$Request.getT('/orders/count?userId=' + userId).then(res => {
					if (res.status === 0) {
						count = res.data.count1 + res.data.count2 + res.data.count3 + res.data.count4 + res.data
							.count5;
						this.dingdanCountList = res.data;
					}
				});

			},
			getYouHuiJuanCount() {
				let userId = this.$queue.getData('userId');
				this.$Request.getT('/selfCouponUser/userList?page=0&size=100&userId=' + userId + '&goodsId=&type=0').then(
					res => {
						if (res.status === 0) {
							this.JuanCount = res.data.totalElements;
						} else {
							this.JuanCount = 0
						}
					});
			},
			//获取用户信息
			getUserInfo(userId) {
				this.$Request.getT('/user/' + userId).then(res => {
					if (res.status === 0) {
						if (!res.data) return;

						if (res.data.isAgency) {
							this.isAgency = res.data.isAgency;
						}
						this.relationId = res.data.relationId
						this.$queue.setData("isAgency", res.data.isAgency);
						this.$queue.setData('image_url', res.data.image_url);
						this.$queue.setData('relation_id', res.data.relationId);
						this.$queue.setData('nickName', res.data.nickName);
						this.$queue.setData('phone', res.data.phone);
						this.phone = res.data.phone;
						this.memer = res.data.member;
						this.$queue.setData('memer', res.data.member);
						this.$queue.setData('relation', res.data.invitation);
						this.$queue.setData('gender', parseInt(res.data.gender));
						this.gender = parseInt(res.data.gender);
						if (res.data.image_url) {
							if (res.data.image_url !=
								'https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132'
							) {
								this.image_url = res.data.image_url;
							} else {
								this.image_url = '../../static/logo2.png';
							}
						} else {
							this.image_url = '../../static/logo2.png';
						}
						if (res.data.nickName) {
							this.mobile = res.data.nickName;
							this.$queue.setData('nickName', this.mobile);
						} else {
							this.mobile = res.data.phone;
							this.$queue.setData('nickName', this.mobile);
						}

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
			/**
			 * 统一跳转接口,拦截未登录路由
			 * navigator标签现在默认没有转场动画，所以用view
			 */
			navTo(url) {
				if (url === '/member/help') {
					//#ifdef H5
					window.location.href = this.$queue.publicYuMing() + '/help/custom.html';
					//#endif
					//#ifdef APP-PLUS
					uni.navigateTo({
						url: '/member/webview?url=' + this.$queue.publicYuMing() + '/help/custom.html'
					});
					//#endif
				} else {
					uni.navigateTo({
						url
					});
				}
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
					//#ifdef MP-WEIXIN
					if (!this.phone) {
						this.$refs.isPhonePopup.open();
						return
					}
					//#endif
					uni.navigateTo({
						url
					});
				} else {
					this.goLoginInfo();
				}
			},
			//统一登录跳转
			goLoginInfo() {
				this.$queue.setData('href', '/pages/user/index');
				uni.navigateTo({
					url: '/member/register'
				});
			},
			navToLogins(url) {
				this.$queue.setData('href', '/pages/user/index');
				let token = this.$queue.getData('token');
				if (token) {
					//#ifdef MP-WEIXIN
					if (!this.phone) {
						this.$refs.isPhonePopup.open();
						return
					}
					//#endif
					uni.navigateTo({
						url
					});
				} else {
					this.goLoginInfo();
				}
			},
			navToYaoqingLogins(url) {
				let token = this.$queue.getData('token');
				let relationId = this.$queue.getData('relation_id');
				if (token) {
					if (relationId) {
						uni.navigateTo({
							url
						});
					} else {
						uni.navigateTo({
							url: '/public/mobile'
						});
					}
				} else {
					this.goLoginInfo();
				}
			},
			goupname() {
				let token = this.$queue.getData('token');
				if (!token) {
					this.goLoginInfo();
				} else {
					uni.navigateTo({
						url: '/pagesA/member/updateNickName'
					})
				}
			},
			goLogin() {
				let token = this.$queue.getData('token');
				if (!token) {
					this.goLoginInfo();
				} else {
					let that = this;
					var url = null;
					let userId = this.$queue.getData('userId');
					uni.showActionSheet({
						// itemList按钮的文字接受的是数组
						itemList: ["查看头像", "从相册选择图片"],
						success(e) {
							var index = e.tapIndex
							if (index === 0) {
								// 用户点击了预览当前图片
								// 可以自己实现当前头像链接的读取
								let url = that.image_url;
								let arr = []
								arr.push(url)
								uni.previewImage({
									// 预览功能图片也必须是数组的
									urls: arr
								})
							} else if (index === 1) {
								uni.chooseImage({
									count: 1, //默认9
									sizeType: ['original', 'compressed'], //可以指定是原图还是压缩图，默认二者都有
									sourceType: ['album'], //从相册选择
									success: function(res) {
										uni.showLoading({
											title: '上传中...'
										});
										let token = uni.getStorageSync('token');
										uni.uploadFile({
											url: that.config("APIHOST1") +
												'/alioss/upload', //仅为示例，非真实的接口地址
											filePath: res.tempFilePaths[0],
											header: {
												token: token
											},
											name: 'file',
											success: uploadFileRes => {
												url = JSON.parse(uploadFileRes.data).data;
												// console.log(JSON.parse(uploadFileRes.data).data)
												that.$Request.postJson(
													'/user/updateImgUrl?userId=' +
													userId + '&imgUrl=' + url).then(
													res => {
														uni.hideLoading();
														if (res.status === 0) {
															that.$queue.showToast(
																"更新成功");
															that.getUserInfo(userId);
														}
													});
											}
										});
									}
								});
							}
						}
					})
				}
			},
			config: function(name) {
				var info = null;
				if (name) {
					var name2 = name.split("."); //字符分割
					if (name2.length > 1) {
						info = configdata[name2[0]][name2[1]] || null;
					} else {
						info = configdata[name] || null;
					}
					if (info == null) {
						let web_config = cache.get("web_config");
						if (web_config) {
							if (name2.length > 1) {
								info = web_config[name2[0]][name2[1]] || null;
							} else {
								info = web_config[name] || null;
							}
						}
					}
				}
				return info;
			}
		}
	};
</script>
<style lang="scss">
	page {
		background: #F5F5F5;
		// background: #333333;
	}

	button {
		padding: 0 !important;
	}

	button::after {
		border: none;
	}

	.phb_item1 {
		width: 100%;
		text-align: center;
		height: 240rpx;

		.phb_title1 {
			font-size: 24rpx;
			font-family: PingFang SC;
			font-weight: 500;
			color: #1A1A1A;
			margin-top: 20rpx;
			width: 240rpx;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;
		}

		.phb_content1 {
			font-size: 38rpx;
			font-family: PingFang SC;
			font-weight: 800;
			color: #FF7617;
			margin-top: 20rpx;
			width: 240rpx;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;

			text {
				font-size: 24rpx;
			}
		}

		image {
			width: 120rpx;
			height: 120rpx;
			border-radius: 50%;
			border: 6rpx solid #FF7617
		}

		.phb_ranknum1 {
			position: absolute;
			z-index: 99;
			width: 47rpx;
			height: 42rpx;
			margin-left: -126rpx;
			margin-top: -20rpx;
			border: none;
		}
	}

	.phb_viewtitle {
		font-size: 32rpx;
		font-family: PingFang SC;
		font-weight: 800;
		color: #1A1A1A;
	}

	.phb_item {
		width: 100%;
		text-align: center;
		height: 240rpx;
		padding-top: 20rpx;

		.phb_ranknum {
			position: absolute;
			z-index: 99;
			width: 47rpx;
			height: 42rpx;
			margin-left: -100rpx;
			margin-top: -20rpx;
		}

		.phb_content {
			font-size: 38rpx;
			font-family: PingFang SC;
			font-weight: 800;
			color: #1A1A1A;
			margin-top: 20rpx;
			width: 200rpx;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;

			text {
				font-size: 24rpx;
			}
		}

		.phb_title {
			font-size: 24rpx;
			font-family: PingFang SC;
			font-weight: 500;
			color: #1A1A1A;
			margin-top: 30rpx;
			width: 200rpx;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;
		}

		image {
			width: 90rpx;
			height: 90rpx;
			border-radius: 50%;
		}
	}

	.leftTop {
		position: fixed;
		right: 0rpx;
		bottom: 20rpx;
		z-index: 1;
	}

	.my_hditemtitle {
		width: 453rpx;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		overflow: hidden;
		height: 78rpx;
		font-size: 34rpx;
	}

	.jfdh_view {
		width: 686rpx;
		height: 200rpx;
		margin-left: 36rpx;
		// margin: 20rpx 36rpx;
	}

	.vip_view {
		background: #333333;
		border-top-left-radius: 30rpx;
		border-top-right-radius: 30rpx;
		width: 686rpx;
		height: 110rpx;
		display: flex;
		margin-left: 36rpx;
		align-items: center;
		margin-top: 35rpx;
		background: #2D374F;
	}

	.tui-order-text,
	.tui-tool-text {
		font-size: 26rpx;
		font-weight: 400;
		color: #666;
		padding-top: 4rpx;
	}

	.tui-tool-text {
		font-size: 24rpx;
	}

	.tui-tool-text1 {
		font-size: 24rpx;
		margin-top: 15rpx;
		color: #1A1A1A;
	}

	.tui-order-list {
		width: 100%;
		// height: 134rpx;
		box-sizing: border-box;
		display: flex;
		align-items: center;
		// justify-content: space-between;
	}

	.djs_view {
		display: flex;
		font-size: 28rpx;
		font-family: PingFang SC;
		font-weight: 500;
		color: #333333;
		align-items: center;
	}

	.tui-box {
		width: 100%;
		background: #fff;
		// box-shadow: 0 3rpx 20rpx rgba(183, 183, 183, 0.3);
		border-radius: 24rpx;
		// overflow: hidden;
	}

	.tui-cell-header {
		width: 100%;
		height: 94rpx;
		padding: 0 26rpx;
		margin-top: 10rpx;
		box-sizing: border-box;
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.tui-tits {
		color: #999999;
		font-size: 25rpx;
		letter-spacing: 1rpx;
		margin-right: 10rpx;
	}

	.tui-tits image {
		width: 16rpx;
		height: 28rpx;
	}

	.tui-cell-title {
		font-size: 32rpx;
		font-family: PingFang SC;
		font-weight: bold;
		color: #333333;
		margin-top: 20rpx;
	}

	.tui-tool-box {
		margin-top: 20rpx;
	}

	// 收藏夹
	.addTo {
		display: flex;
		flex-direction: column;
		color: #1A1A1A;
		text-align: center;
		font-size: 38rpx;
	}

	.user-wen {
		font-size: 24rpx;
		margin-left: 10rpx;
		margin-top: 10rpx;
		color: #1A1A1A;
	}

	.tui-flex-wrap {
		flex-wrap: wrap;
		// height: 180rpx;
		padding-bottom: 30rpx;
	}

	.tui-flex-wrap1 {
		flex-wrap: wrap;
		height: 150rpx;
		margin-top: 10rpx;
		padding-bottom: 30rpx;
	}

	.tui-tool-item1 {
		width: 20%;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;
		padding-top: 20rpx;
	}

	.tui-tool-item {
		width: 25%;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;
		padding-top: 24rpx;
	}

	.tui-tool-icon {
		width: 54rpx;
		height: 54rpx;
		display: block;
		padding: 4rpx;
	}

	.tui-tool-icon1 {
		width: 54rpx;
		height: 54rpx;
		display: block;
	}


	.user-info-box {
		width: 100%;
		height: fit-content;
		align-items: center;
		background: linear-gradient(180deg, rgba(255, 247, 242, 0) 62%, #F5F5F5 100%), linear-gradient(90deg, #FFFAF8 0%, #FFD8C5 100%);
		// position: absolute;
		// z-index: 99;
		// padding-bottom: 28rpx;

		.user-meta-wrap {
			// text-align: left;
			margin-left: 12rpx;
			// width: 90%;
		}

		.user-meta-content {
			margin-top: 10rpx;
			display: flex;
			flex-direction: column;
			align-items: flex-start;
		}

		.portrait {
			width: 110rpx;
			height: 110rpx;
			border-radius: 50%;
			margin-left: 20rpx;
		}

		.username {
			font-size: 38rpx;
			font-family: PingFang SC;
			font-weight: 800;
			color: #1E262E;
			letter-spacing: 1rpx;
		}

	}

	.bgImg {
		// height: 170rpx;
		/* #ifdef APP-PLUS */
		margin-top: 40rpx;
		/* #endif */
		/* #ifndef APP-PLUS */
		margin-top: 40rpx;
		/* #endif */
	}

	.info-box1 {
		// background: #38322C;
		// color: #FBD79C;
		// font-size: 22rpx;
		// display: inline-block;
		// padding: 5rpx 15rpx;
		// border-radius: 55rpx;
		// margin-left: 10rpx;
		font-size: 22rpx;
		color: #727272;
		margin-top: 8rpx;
	}

	.yao {
		width: 160rpx;
		height: 66rpx;
		// background: linear-gradient(90deg, #E8CEA3 0%, #B08D39 100%);
		background-color: #FE580D;
		border-radius: 33rpx;
		color: #fff;
		text-align: center;
		line-height: 66rpx;
		font-size: 30rpx;
	}
</style>
