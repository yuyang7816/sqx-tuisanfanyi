<template>
	<!-- #ifndef MP-WEIXIN -->
	<view class="register">
		<!-- <view class="back-btn yticon icon-zuojiantou-up" @click="navBack"></view> -->
		<view style="padding-top: 172rpx;margin-left: 36rpx;">
			<view style="color: #333333;font-size: 44rpx;">手机快捷登录</view>
			<view style="color: #999999;font-size: 24rpx;margin-top: 20rpx;">未注册的手机号将自动创建账号</view>
		</view>
		<view style="margin-left: 26rpx;margin-top: 104rpx;">
			<wInput v-model="phoneData" type="number" maxlength="11" placeholder="请输入手机号"></wInput>
			<wInput v-model="verCode" type="number" maxlength="6" placeholder="请输入验证码" isShowCode ref="runCode"
				@setCode="sendMsg()"></wInput>
			<wInput v-show="show" v-model="invitation" isShowGet ref="setNumberCode" @setNumberCode="isShowGet()"
				placeholder="请填写邀请码"></wInput>
		</view>

		<view class="footer" style=" margin-right: 72px;">
			<image v-if="showAgree" @tap="isShowAgree"
				src="../static/img/remote/api/669aa8946cfb4ebdb459d57193c0ebca.png"
				style="width: 36rpx;height: 36rpx;"></image>
			<image v-else @tap="isShowAgree"
				src="../static/img/remote/api/1e9102fc891f4d86a13c7b2ba6921cba.png"
				style="width: 36rpx;height: 36rpx;"></image>
			<text style="margin-left: 10rpx;margin-right: 0;">同意</text>
			<navigator url="/pagesA/member/mimi" open-type="navigate">《隐私政策》</navigator>和
			<navigator url="/pagesA/member/xieyi" open-type="navigate">《用户服务协议》</navigator>
		</view>
		<wButton text="登 录" :rotate="isRotate" @click.native="startReg()"></wButton>
		<!-- #ifdef APP-PLUS -->
		<view
			style="width: 100%;text-align: center;margin-bottom: 150rpx;color: #ff0000;position: fixed;zoom: 1;bottom: 0;z-index: 500;"
			v-if="weixinLogin">
			<image
				src="../static/img/remote/api/af3e4ad488fc429f1d78254b7ec09e39.png"
				style="width: 90rpx;height: 90rpx;" @click="weixinLo">
			</image>
		</view>
		<!-- #endif -->
	</view>
	</view>
	<!-- #endif -->

	<!-- #ifdef MP-WEIXIN -->
	<view v-if="isCanUse">
		<view>
			<!-- <view class="back-btn yticon icon-zuojiantou-up" @click="navBack"></view> -->
			<view class='headers'>
				<image src='../static/logo2.png'></image>
			</view>
			<view class='content'>
				<view>申请获取以下权限</view>
				<text>获得你的公开信息(昵称，头像、地区等)</text>
			</view>

			<!-- <button style="background: #E10A07;background-color: #101010;color: #FFFFFF;" class='bottom'
				bindtap="getUserProfile" @tap="wxGetUserInfo">
				授权登录
			</button> -->

			<button v-show="weixinPhone" style="background-color: #FE580D;color: #FFFFFF;"
				class="bottom" open-type="getPhoneNumber" @getphonenumber="getPhoneNumber">
				授权手机号
			</button>
			<button v-show="!weixinPhone" style="background-color: #FE580D;color: #FFFFFF;"
				class='bottom' bindtap="getUserProfile" @tap="wxGetUserInfo">
				授权登录
			</button>

			<view class="footer" style="font-size: 32rpx;">
				<text @tap="isShowAgree" style="font-size: 32rpx;" class="cuIcon"
					:class="showAgree?'cuIcon-radiobox':'cuIcon-round'">同意
				</text>
				<!-- 协议地址 -->
				<navigator url="/pagesA/member/mimi" open-type="navigate" style="font-size: 32rpx;">《隐私政策》</navigator>和
				<navigator url="/pagesA/member/xieyi" open-type="navigate" style="font-size: 32rpx;">《用户服务协议》
				</navigator>


			</view>
		</view>
	</view>
	<!-- #endif -->
</template>

<script>
	var _this;
	import wInput from '../components/watch-login/watch-input.vue' //input
	import wButton from '../components/watch-login/watch-button.vue' //button

	export default {
		data() {
			return {
				nickName:'',
				avatarUrl:'',
				weixinPhone: false,
				flag: '1',
				sessionkey:'',
				platform: "app",
				phone:'',
				phoneData: '', // 用户/电话
				passData: '123456', //密码
				isCanUse: true, //默认为true
				verCode: "", //验证码
				weixinLogin: false,
				showAgree: false, //协议是否选择
				isRotate: false, //是否加载旋转
				invitation: '',
				invitations: '',
				isEnable: '否',
				show: false,
			}
		},
		components: {
			wInput,
			wButton,
		},
		onLoad(d) {
			let a = this.$queue.getData("isEnable")
			if (a) {
				this.isEnable = a;
			}
			// #ifdef H5
			let relation = this.$queue.getData("userByinvitationId");
			if (relation) {
				this.invitation = relation;
				this.show = false;
			}
			// #endif

			//微信登录开启
			this.$Request.getT('/common/type/53').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value && res.data.value == '是') {
						this.weixinLogin = true;
					}
				}
			});
		},
		mounted() {
			_this = this;
		},
		methods: {
			//小程序微信登录后获取手机号
			getPhoneNumber: function(e) {
				console.log(e);
				if (e.detail.errMsg == 'getPhoneNumber:fail user deny') {
					console.log('用户拒绝提供手机号');
				} else {
					console.log('用户同意提供手机号');
					this.setPhoneByInsert(e.detail.encryptedData, e.detail.iv);
				}
			},
			//小程序微信登录后获取手机号
			setPhoneByInsert(decryptData, iv) {
				this.$queue.showLoading('登录中...');

				let data = {
					decryptData: decryptData,
					key: this.sessionkey,
					iv: iv
				};
				this.$Request.postJson('/wx/selectPhone', data).then(res => {
					if (res.status === 0) {
						uni.hideLoading();
						this.phone = res.data.phoneNumber;
						this.getWeixinInfo(this.nickName, this.avatarUrl);
					} else {
						uni.hideLoading();
						this.$queue.showToast(res.msg);
					}
				});
			},
			//第一授权获取用户信息===》按钮触发
			wxGetUserInfo() {
				let _this = this;
				if (this.showAgree == false) {
					uni.showToast({
						icon: 'none',
						position: 'bottom',
						title: '请先同意《协议》'
					});
					return false;
				}
				wx.getUserProfile({
					desc: '业务需要',
					success: function(infoRes) {
						let nickName = infoRes.userInfo.nickName; //昵称
						_this.nickName = nickName;
						let avatarUrl = infoRes.userInfo.avatarUrl; //头像
						_this.avatarUrl = avatarUrl;
						try {
							uni.setStorageSync('isCanUse', false); //记录是否第一次授权  false:表示不是第一次授权
							_this.login(nickName, avatarUrl);

						} catch (e) {}
					},
					fail(res) {}
				});
			}, //登录
			weixinLo() {
				let that = this;
				uni.login({
					provider: 'weixin',
					success: function(loginRes) {
						that.$queue.showLoading('正在登录中...');
						console.error(loginRes.authResult);
						that.$queue.setData('weixinToken', loginRes.authResult.access_token);
						that.$queue.setData('unionid', loginRes.authResult.unionid);
						that.$queue.setData('weixinOpenid', loginRes.authResult.openid);
						that.$Request
							.postJson('/appLogin/loginApp', {
								token: loginRes.authResult.access_token,
								unionid: loginRes.authResult.unionid,
								openid: loginRes.authResult.openid
							})
							.then(res => {
								console.log(JSON.stringify(res))
								if (res.status === 0) {
									that.$queue.setData("token", res.data.uuid);
									that.$queue.setData("userId", res.data.userId);
									that.getUserInfo(res.data.userId, res.data.uuid);
								} else {
									uni.hideLoading();
									uni.navigateTo({
										url: '../public/wxmobile'
									});
								}
							});


					}
				});
			},
			getUserProfile: function(e) {
				wx.getUserProfile({
					desc: '业务需要',
					success: res => {
						//拿到信息处理业务
						console.log(JSON.stringify(res))
					}
				})
			},
			//第一授权获取用户信息===》按钮触发
			// wxGetUserInfo() {
			// 	let _this = this;
			// 	if (this.showAgree == false) {
			// 		uni.showToast({
			// 			icon: 'none',
			// 			position: 'bottom',
			// 			title: '请先同意《协议》'
			// 		});
			// 		return false;
			// 	}

			// 	wx.getUserProfile({
			// 		desc: '业务需要',
			// 		success: infoRes => {
			// 			console.log("infoRes.encryptedData__________:" + infoRes.encryptedData)
			// 			let nickName = infoRes.userInfo.nickName; //昵称
			// 			let avatarUrl = infoRes.userInfo.avatarUrl; //头像
			// 			try {
			// 				uni.setStorageSync('isCanUse', false); //记录是否第一次授权  false:表示不是第一次授权
			// 				if (_this.$queue.getData("openid")) {
			// 					_this.getWeixinInfo(nickName, avatarUrl);
			// 				} else {
			// 					_this.login(nickName, avatarUrl);
			// 				}

			// 			} catch (e) {}
			// 		}
			// 	})
			// },
			//登录
			getWeixinInfo(nickName, avatarUrl) {
				uni.showLoading({
					title: '登录中...'
				});
				var invitation = '';
				let that = this;
				let userByinvitationId = this.$queue.getData('userByinvitationId');
				console.log(userByinvitationId)
				if (userByinvitationId) {
					invitation = userByinvitationId;
					that.$Request.postJson("/user/mp/update", {
						invitation: invitation,
						unionid: that.$queue.getData("unionid"),
						imageUrl: avatarUrl,
						nickName: nickName,
						phone: that.phone,
						openid: that.$queue.getData("openid")
					}).then(res => {
						if (res.status === 0) {
							that.$queue.setData("token", res.data.uuid);
							that.$queue.setData("userId", res.data.userId);
							that.$queue.setData("mobile", _this.phoneData);
							that.getUserInfo(res.data.userId, res.data.uuid);
						} else {

							uni.hideLoading();
							uni.showModal({
								showCancel: false,
								title: '登录失败',
								content: res.msg,
							});
						}
					});
				} else {
					that.$Request.getT('/common/type/4').then(res => {
						if (res.status == 0) {
							if (res.data && res.data.value) {
								that.$queue.setData('publicRelation', res.data.value);
								invitation = res.data.value;
								that.$Request.postJson("/user/mp/update", {
									invitation: invitation,
									unionid: that.$queue.getData("unionid"),
									imageUrl: avatarUrl,
									phone: that.phone,
									nickName: nickName,
									openid: that.$queue.getData("openid")
								}).then(res => {
									if (res.status === 0) {
										that.$queue.setData("token", res.data.uuid);
										that.$queue.setData("userId", res.data.userId);
										that.$queue.setData("mobile", _this.phoneData);
										that.getUserInfo(res.data.userId, res.data.uuid);
									} else {

										uni.hideLoading();
										uni.showModal({
											showCancel: false,
											title: '登录失败',
											content: res.msg,
										});
									}
								});
							}
						}
					});
				}
			},
			login(nickName, avatarUrl) {
				let _this = this;
				uni.showLoading({
					title: '登录中...'
				});
				// 1.wx获取登录用户code
				uni.login({
					provider: 'weixin',
					success: function(loginRes) {
						let code = loginRes.code;
						let data = {
							code: code
						};
						_this.$Request.postJson("/wx/mp/login", data).then(res => {
							if (res.status === 0) {
								_this.$queue.setData("openid", res.data.open_id)
								_this.$queue.setData("unionid", res.data.unionid)
								_this.sessionkey = res.data.session_key;
								_this.flag = res.data.flag;
								uni.hideLoading()
								
								//登录
								_this.getWeixinInfo(nickName, avatarUrl);
								
								// if (_this.flag === '1') {
								// 	_this.weixinPhone = true;
								// } else {
								// 	_this.getWeixinInfo(nickName, avatarUrl);
								// }
							}
						});
					},
				});
			},
			navBack() {
				uni.navigateBack();
			},
			isShowGet() {
				this.show = true;
				this.invitation = this.$queue.getInvitation()
			},
			sendMsg() {
				const {
					phoneData
				} = this;
				if (!phoneData) {
					this.$queue.showToast("请输入手机号");
				} else if (phoneData.length !== 11) {
					this.$queue.showToast("请输入正确的手机号");
				} else {
					this.$queue.showLoading("正在发送验证码...");
					this.$Request.getT("/user/sendMsg/" + phoneData + "/login").then(res => {
						if (res.status === 0) {
							if (res.data === 'register') {
								this.show = true;
							}
							this.sending = true;
							this.$queue.showToast('验证码发送成功请注意查收');
							this.$refs.runCode.$emit('runCode');
							uni.hideLoading();
						} else {
							uni.hideLoading();
							uni.showModal({
								showCancel: false,
								title: '短信发送失败',
								content: res.msg ? res.msg : '请一分钟后再获取验证码',
							});
						}
					});
				}
			},
			isShowAgree() {
				//是否选择协议
				_this.showAgree = !_this.showAgree;
			},
			startReg() {
				//注册
				if (this.isRotate) {
					//判断是否加载中，避免重复点击请求
					return false;
				}
				if (this.showAgree == false) {
					uni.showToast({
						icon: 'none',
						position: 'bottom',
						title: '请先同意《协议》'
					});
					return false;
				}
				if (this.phoneData.length != 11) {
					uni.showToast({
						icon: 'none',
						position: 'bottom',
						title: '手机号不正确'
					});
					return false;
				}
				if (this.passData.length < 6) {
					uni.showToast({
						icon: 'none',
						position: 'bottom',
						title: '密码不能低于六位'
					});
					return false;
				}
				if (this.verCode.length != 6) {
					uni.showToast({
						icon: 'none',
						position: 'bottom',
						title: '验证码不正确'
					});
					return false;
				}
				if (this.show) {
					if (this.invitation.length == 0) {
						uni.showToast({
							icon: 'none',
							position: 'bottom',
							title: '请输入邀请码'
						});
						return false;
					}
				}
				_this.isRotate = true;
				this.$Request.postJson("/user/bindOpenid", {
					pwd: _this.passData,
					phone: _this.phoneData,
					msg: _this.verCode,
					platform: _this.platform,
					invitation: _this.invitation,
					openid: this.$queue.getData("openid")
				}).then(res => {
					if (res.status === 0) {
						this.$queue.setData("token", res.data.uuid);
						this.$queue.setData("userId", res.data.userId);
						this.$queue.setData("mobile", _this.phoneData);
						this.getUserInfo(res.data.userId, res.data.uuid);
					} else {
						_this.isRotate = false;
						uni.hideLoading();
						uni.showModal({
							showCancel: false,
							title: '登录失败',
							content: res.msg,
						});
					}
				});
			},
			getUserInfo(userId, token) {
				this.$Request.getT("/user/" + userId).then(res => {
					if (res.status === 0) {
						this.$queue.setData("image_url", res.data.image_url ? res.data.image_url :
							'/static/img/common/logo.jpg');
						this.$queue.setData("relation_id", res.data.relationId);
						this.$queue.setData("relation", res.data.invitation);
						this.$queue.setData("isAgency", res.data.isAgency);
						this.$queue.setData("grade", res.data.grade);
						this.$queue.setData('memer', res.data.member);
						this.$queue.setData('pddpid', res.data.pdd);
						this.$queue.setData('jdpid', res.data.jd);
						this.$queue.setData("isInvitation", res.data.isInvitation);
						this.$queue.setData("nickName", res.data.nickName ? res.data.nickName : res.data.phone);
						this.$queue.setData("gender", parseInt(res.data.gender));
						let href = this.$queue.getData("href");
						if (href) {
							uni.navigateBack();
							this.$queue.remove("href");
						} else {
							uni.switchTab({
							url: '/pages/index/index'
							});
						}
					} else {
						uni.showModal({
							showCancel: false,
							title: '登录失败',
							content: res.msg,
						});
						this.$queue.logout();
					}
					_this.isRotate = false
				});
			}
		}
	}
</script>

<style lang='scss'>
	@import url("../components/watch-login/css/icon.css");
	@import url("../components/watch-login/css/main.css");

	page {
		background-color: #fff;
	}

	.headers {

		margin: 90rpx 0 90rpx 50rpx;
		border-bottom: 1px solid #ccc;
		text-align: center;
		width: 650rpx;
		height: 300rpx;
		line-height: 450rpx;
	}

	.headers image {
		border-radius: 100rpx;
		width: 200rpx;
		height: 200rpx;
	}


	.back-btn {
		position: absolute;
		left: 20px;
		z-index: 9999;
		padding-top: var(--status-bar-height);
		top: 20px;
		font-size: 20px;
		opacity: 0.8;
		color: $font-color-dark;
	}

	.content {
		margin-left: 50rpx;
		margin-bottom: 90rpx;
	}

	.content text {
		display: block;
		color: #9d9d9d;
		margin-top: 40rpx;
	}

	.bottom {
		line-height: 80rpx;
		border-radius: 80rpx;
		margin: 70rpx 50rpx;
		height: 80rpx;
		font-size: 35rpx;
	}
</style>
