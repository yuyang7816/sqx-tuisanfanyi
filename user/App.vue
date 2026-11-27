<script>
	import Vue from 'vue';
	export default {
		methods: {
			async getClipboardData() {
				let that = this;
				uni.getClipboardData({
					success: function(res) {
						if (res.data && res.data.length == 10) {
							that.$queue.setData('relation', res.data);
						}
						let ordersId = '';
						let invitation = '';
						let tsfyCampaignId = '';
						if (res.data.indexOf('?ordersId=') != -1) {
							ordersId = res.data.split('?ordersId=')[1].split('&')[0];
						}
						if (res.data.indexOf('&ordersId=') != -1) {
							ordersId = res.data.split('&ordersId=')[1].split('&')[0];
						}
						if (res.data.indexOf('?userByinvitationId=') != -1) {
							invitation = res.data.split('?userByinvitationId=')[1].split('#')[0].split(
								'&')[0];
							that.$queue.setData('userByinvitationId', invitation);
						}
						if (res.data.indexOf('&userByinvitationId=') != -1) {
							invitation = res.data.split('&userByinvitationId=')[1].split('&')[0];
							that.$queue.setData('userByinvitationId', invitation);
						}
						if (res.data.indexOf('?tsfyCampaignId=') != -1) {
							tsfyCampaignId = res.data.split('?tsfyCampaignId=')[1].split('&')[0].split(
								'#')[0];
							that.$queue.setData('tsfyCampaignId', tsfyCampaignId);
						}
						if (res.data.indexOf('&tsfyCampaignId=') != -1) {
							tsfyCampaignId = res.data.split('&tsfyCampaignId=')[1].split('&')[0].split(
								'#')[0];
							that.$queue.setData('tsfyCampaignId', tsfyCampaignId);
						}
						if (ordersId) {
							console.log(invitation)
							let url = '/zysc/index/commoditydetail?ordersId=' + ordersId;
							if (tsfyCampaignId) {
								url += '&tsfyCampaignId=' + tsfyCampaignId;
							}
							if (invitation) {
								url += '&userByinvitationId=' + invitation;
							}
							uni.navigateTo({
								url: url
							});
							uni.setClipboardData({
								data: '',
								success: r => {
									uni.showToast({
										icon: 'loading',
										title: '正在搜索...',
										duration: 1000
									});
								}
							});
						}
					},
					fail: function(res) {}
				});
			}
		},
		onLaunch: function() {
			let that = this;
			that.$queue.setData('isEnable', '是');
			that.$queue.setData('xcxSelect', '是');
			//小程序上线开关 398
			that.$Request.getT('/common/type/398').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						// #ifdef MP-WEIXIN
						that.$queue.setData('xcxSelect', res.data.value)
						// #endif
						// #ifndef MP-WEIXIN
						that.$queue.setData('xcxSelect', '是')
						// #endif
					}
				}
			});
			//获取全局邀请码
			that.$Request.getT('/common/type/4').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('publicRelation', res.data.value);
					}
				}
			});
			// 微信公众号 APPID（与 /wx/openId 换码一致）
			that.$Request.getT('/common/type/5').then(res => {
				if (res.status == 0 && res.data && res.data.value) {
					this.$queue.setData('wxGzhAppid', res.data.value);
				}
			});
			//提现金额限制
			that.$Request.getT('/common/type/85').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('cashMoney', res.data.value);
					}
				}
			});
			//获取APP下载地址
			that.$Request.getT('/common/type/25').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('appurl', res.data.value);
					}
				}
			});
			//关键字过滤
			that.$Request.getT('/common/type/67').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('searchKeys', res.data.value);
					}
				}
			});
			//邀请赚钱推广内容
			that.$Request.getT('/common/type/101').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('yqTuiGuang', res.data.value);
					}
				}
			});
			//邀请赚钱微信分享内容
			that.$Request.getT('/common/type/103').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('yqWXTuiGuang', res.data.value);
					}
				}
			});
			//关于我们
			that.$Request.getT('/common/type/104').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('GYWN', res.data.value);
					}
				}
			});
			//评论关键字
			that.$Request.getT('/common/type/289').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('pinlunGJZ', res.data.value);
					}
				}
			});
			//330 商家地址  331商家经纬度   332 商家电话
			that.$Request.getT('/common/type/330').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('shopAddress', res.data.value);
					}
				}
			});
			that.$Request.getT('/common/type/331').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('shopLat', res.data.value);
					}
				}
			});
			that.$Request.getT('/common/type/332').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('shopPhone', res.data.value);
					}
				}
			});
			//微信公众号OAuth开关 97
			that.$Request.getT('/common/type/97').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('wxOauthEnable', res.data.value);
					}
				}
			});
			//微信公众号自动登录开关 98
			that.$Request.getT('/common/type/98').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('wxAutoLoginEnable', res.data.value);
					}
				}
			});
			//企业微信AppId 400
			that.$Request.getT('/common/type/400').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('qywxAppId', res.data.value);
					}
				}
			});
			//企业微信链接 401
			that.$Request.getT('/common/type/401').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('qywxAppLink', res.data.value);
					}
				}
			});
			//海报 1公众号 2小程序 402
			that.$Request.getT('/common/type/402').then(res => {
				if (res.status == 0) {
					if (res.data && res.data.value) {
						this.$queue.setData('checkhb', res.data.value);
					}
				}
			});
			//#ifdef H5
			let width = window.screen.width;
			let relation = this.$queue.getInvitation();
			if (window.location.href.indexOf('?userByinvitationId=') !== -1 || window.location.href.indexOf(
					'&userByinvitationId=') !== -1) {
				if (window.location.href.indexOf('?userByinvitationId=') !== -1) {
					this.$queue.setData('userByinvitationId', window.location.href.split('?userByinvitationId=')[1]
						.split('#')[0].split('&')[0]);
					relation = window.location.href.split('?userByinvitationId=')[1].split('#')[0].split('&')[0];
				} else {
					this.$queue.setData('userByinvitationId', window.location.href.split('&userByinvitationId=')[1]
						.split('&')[0]);
					relation = window.location.href.split('&userByinvitationId=')[1].split('&')[0];
				}
			}
			if (window.location.href.indexOf('tsfyCampaignId=') !== -1) {
				let tsfyCampaignId = '';
				if (window.location.href.indexOf('?tsfyCampaignId=') !== -1) {
					tsfyCampaignId = window.location.href.split('?tsfyCampaignId=')[1].split('&')[0].split('#')[0];
				} else {
					tsfyCampaignId = window.location.href.split('&tsfyCampaignId=')[1].split('&')[0].split('#')[0];
				}
				if (tsfyCampaignId) {
					this.$queue.setData('tsfyCampaignId', tsfyCampaignId);
				}
			}
			let ua = navigator.userAgent.toLowerCase();
			if (ua.indexOf('micromessenger') !== -1) {
				let openid = this.$queue.getData('openid');
				let userId = this.$queue.getData('userId');
				let that = this;
				const inviteRelation = relation || that.$queue.getInvitation() || '-';
				const doWxLogin = (wxOpenId, unionid) => {
					const uid = (!unionid || unionid === 'undefined' || unionid === 'null') ? '-' : unionid;
					const wxAutoLogin = that.$queue.getData('wxAutoLoginEnable');
					if (wxAutoLogin == '是') {
							that.$Request.getT('/user/openid/' + wxOpenId + '/' + inviteRelation + '/' +
								uid).then(res => {
								if (res.status === 0) {
									that.$queue.setData('token', res.data.uuid);
									that.$queue.setData('userId', res.data.userId);
									that.$queue.setData('mobile', res.data.phone);
									that.$Request.getT('/user/' + res.data.userId).then(uRes => {
										if (uRes.status === 0) {
											that.$queue.setData('openid', uRes.data
											.openId);
											that.$queue.setData("image_url", uRes.data
												.image_url ? uRes.data.image_url :
												'/static/img/common/logo.jpg');
											that.$queue.setData("relation_id", uRes.data
												.relationId);
											that.$queue.setData("relation", uRes.data
												.invitation);
											that.$queue.setData("grade", uRes.data.grade);
											that.$queue.setData('pddpid', uRes.data.pdd);
											that.$queue.setData('jdpid', uRes.data.jd);
											that.$queue.setData("isInvitation", uRes.data
												.isInvitation);
											that.$queue.setData("nickName", uRes.data
												.nickName ? uRes.data.nickName : uRes
												.data.phone);
											that.$queue.setData("gender", parseInt(uRes
												.data.gender));
										}
									});
								}
							});
					}
				};
				if (!openid) {
					if (window.location.href.indexOf('?code=') !== -1 || window.location.href.indexOf('&code=') !== -
						1) {
						let code;
						if (window.location.href.indexOf('?code=') !== -1) {
							code = window.location.href.split('?code=')[1].split('&')[0];
						} else {
							code = window.location.href.split('&code=')[1].split('&')[0];
						}
						that.$Request.getT('/wx/openId/' + code + '/0').then(resd => {
							if (resd && resd.data) {
								that.$queue.setData('openid', resd.data);
								doWxLogin(resd.data, resd.msg);
							}
						});
					} else {
						const wxOauth = that.$queue.getData('wxOauthEnable');
						if (wxOauth == '是') {
							const redirect = encodeURIComponent(window.location.href.split('#')[0]);
							window.location.href =
								'https://open.weixin.qq.com/connect/oauth2/authorize?appid=' +
								that.$queue.getWxAppid() +
								'&redirect_uri=' + redirect +
								'&response_type=code&scope=snsapi_userinfo&state=tsfy#wechat_redirect';
						}
					}
				} else {
					doWxLogin(openid, that.$queue.getData('unionid') || '-');
				}
			}


			//#endif
			//#ifdef APP-PLUS
			// APP检测更新 具体可以参考：https://ask.dcloud.net.cn/article/35667
			plus.screen.lockOrientation('portrait-primary'); //竖屏正方向锁定

			const updated = uni.getStorageSync('updated'); // 尝试读取storage

			if (updated.completed === true) {
				// 如果上次刚更新过
				// 删除安装包及安装记录
				console.log('安装记录被删除，更新成功');
				uni.removeSavedFile({
					filePath: updated.packgePath,
					success: res => {
						uni.removeStorageSync('updated');
					}
				});
			} else if (updated.completed === false) {
				uni.removeStorageSync('updated');
				plus.runtime.install(updated.packgePath, {
					force: true
				});
				uni.setStorage({
					key: 'updated',
					data: {
						completed: true,
						packgePath: updated.packgePath
					},
					success: res => {
						console.log('成功安装上次的更新，应用需要重启才能继续完成');
					}
				});
				uni.showModal({
					title: '提示',
					content: '应用将重启以完成更新',
					showCancel: false,
					complete: () => {
						plus.runtime.restart();
					}
				});
			} else {
				plus.runtime.getProperty(plus.runtime.appid, widgetInfo => {
					this.$Request.getT('/appinfo/').then(res => {
						res = res.data[0];
						if (res.wgtUrl && widgetInfo.version < res.version) {
							let downloadLink = '';
							let androidLink = res.androidWgtUrl;
							let iosLink = res.iosWgtUrl;
							let ready = false;
							if (res.wgtUrl.match(RegExp(/.wgt/))) {
								// 判断系统类型
								if (plus.os.name.toLowerCase() === 'android') {
									console.log('安卓系统');
									if (androidLink && androidLink !== '#') {
										// 我这里默认#也是没有地址，请根据业务自行修改
										console.log('发现下载地址');
										// 安卓：创建下载任务
										if (androidLink.match(RegExp(/.wgt/))) {
											console.log('确认wgt热更新包');
											downloadLink = androidLink;
											ready = true;
										} else {
											console.log('安卓推荐.wgt强制更新，.apk的强制更新请您自行修改程序');
										}
									} else {
										console.log('下载地址是空的，无法继续');
									}
								} else {
									console.log('苹果系统');
									if (iosLink && iosLink !== '#') {
										// 我这里默认#也是没有地址，请根据业务自行修改
										console.log('发现下载地址');
										// 苹果(A)：进行热更新（如果iosLink是wgt更新包的下载地址）判断文件名中是否含有.wgt
										if (iosLink.match(RegExp(/.wgt/))) {
											console.log('确认wgt热更新包');
											downloadLink = iosLink;
											ready = true;
										} else {
											console.log('苹果只支持.wgt强制更新');
										}
									} else {
										console.log('下载地址是空的，无法继续');
									}
								}
								if (ready) {
									console.log('任务开始');
									let downloadTask = uni.downloadFile({
										url: downloadLink,
										success: res => {
											if (res.statusCode === 200) {
												// 保存下载的安装包
												console.log('保存安装包');
												uni.saveFile({
													tempFilePath: res.tempFilePath,
													success: res => {
														const packgePath = res
															.savedFilePath;
														// 保存更新记录到stroage，下次启动app时安装更新
														uni.setStorage({
															key: 'updated',
															data: {
																completed: false,
																packgePath: packgePath
															},
															success: () => {
																console
																	.log(
																		'成功保存记录'
																	);
															}
														});
														// 任务完成，关闭下载任务
														console.log(
															'任务完成，关闭下载任务，下一次启动应用时将安装更新'
														);
														downloadTask.abort();
														downloadTask = null;
													}
												});
											}
										}
									});
								} else {
									console.log('下载地址未准备，无法开启下载任务');
								}
							} else {
								if (res.method == 'true') {
									uni.showModal({
										showCancel: false,
										confirmText: '立即更新',
										title: '发现新版本',
										content: res.des,
										success: res => {
											if (res.confirm) {
												this.$queue.showLoading('下载中...');
												if (uni.getSystemInfoSync().platform ==
													'android') {
													uni.downloadFile({
														url: androidLink,
														success: downloadResult => {
															if (downloadResult
																.statusCode ===
																200) {
																plus.runtime
																	.install(
																		downloadResult
																		.tempFilePath, {
																			force: false
																		},
																		d => {
																			console
																				.log(
																					'install success...'
																				);
																			plus.runtime
																				.restart();
																		},
																		e => {
																			console
																				.error(
																					'install fail...'
																				);
																		}
																	);
															}
														}
													});
												}
												if (uni.getSystemInfoSync().platform ==
													'ios') {
													plus.runtime.openURL(iosLink, function(
														res) {});
												}
											} else if (res.cancel) {
												console.log('取消');
											}
										}
									});
								} else {
									uni.showModal({
										title: '发现新版本',
										confirmText: '立即更新',
										cancelText: '下次更新',
										content: res.des,
										success: res => {
											if (res.confirm) {
												this.$queue.showLoading('下载中...');
												if (uni.getSystemInfoSync().platform ==
													'android') {
													uni.downloadFile({
														url: androidLink,
														success: downloadResult => {
															if (downloadResult
																.statusCode ===
																200) {
																plus.runtime
																	.install(
																		downloadResult
																		.tempFilePath, {
																			force: false
																		},
																		d => {
																			console
																				.log(
																					'install success...'
																				);
																			plus.runtime
																				.restart();
																		},
																		e => {
																			console
																				.error(
																					'install fail...'
																				);
																		}
																	);
															}
														}
													});
												}
												if (uni.getSystemInfoSync().platform ==
													'ios') {
													plus.runtime.openURL(iosLink, function(
														res) {});
												}
											} else if (res.cancel) {
												console.log('取消');
											}
										}
									});
								}
							}
						}
					});
				});
			}
			//#endif

			//#ifdef H5
			let url = encodeURIComponent(window.location.href.split('#')[0]);
			that.$Request.get('/tao/wx/js/sign?url=' + url).then(res => {
				that.$wx.config({
					debug: false, // 开启调试模式,调用的所有api的返回值会在客户端alert出来，若要查看传入的参数，可以在pc端打开，参数信息会通过log打出，仅在pc端时才会打印。
					appId: res['appid'], // 必填，公众号的唯一标识
					timestamp: res['timestamp'], // 必填，生成签名的时间戳
					nonceStr: res['noncestr'], // 必填，生成签名的随机串
					signature: res['signature'], // 必填，签名
					jsApiList: ['onMenuShareAppMessage', 'onMenuShareTimeline'] // 必填，需要使用的JS接口列表
				});
				that.$wx.ready(function() {
					//分享到朋友
					that.$wx.onMenuShareAppMessage({
						title: '你还在花原价网购吗？', // 分享标题
						desc: '原价网购你就OUT啦,戳我体验半价网购的快感!快戳我！', // 分享描述
						link: window.location.href.split('#')[0], // 分享链接
						imgUrl: this.$queue.publicYuMing() + '/logo.png', // 分享图标
						type: 'link', // 分享类型,music、video或link，不填默认为link
						success: function() {
							//alert("分享成功");
						},
						cancel: function() {
							//alert("未分享!");
						}
					});
					that.$wx.onMenuShareTimeline({
						title: '如果你还在花原价网购那你就OUT啦！戳我体验半价网购的快感', // 分享标题
						link: window.location.href.split('#')[0], // 分享链接
						imgUrl: this.$queue.publicYuMing() + '/logo.png', // 分享图标
						trigger: function(res) {},
						success: function(res) {},
						cancel: function(res) {},
						fail: function(res) {}
					});
				});
			});
			//#endif
			setInterval(d => { //定时器，定时去调取聊天未读消息
				let userId = this.$queue.getData('userId');
				if (userId) {
					this.$Request.getT('/chat/userList?userId=' + userId).then(
						res => {
							if (res.status === 0 && res.data.length > 0) {
								this.$queue.setData('kefuNumber', res.data[0].userCount);
								if (res.data[0].userCount > 0) {
									uni.setTabBarBadge({
										index: 3,
										text: '' + res.data[0].userCount
									})
								} else {
									uni.removeTabBarBadge({
										index: 3
									})
								}
							}
						});
				}
			}, 5000);

		},

		onShow: function() {
			// #ifdef APP-PLUS
			this.getClipboardData();
			if (uni.getSystemInfoSync().platform == 'android') {
				let clientid = plus.push.getClientInfo().clientid;
				console.error(clientid);
				let userId = this.$queue.getData('userId');
				if (userId) {
					this.$Request.postT('/user/updateClientId?clientId=' + clientid + '&userId=' + userId).then(
						res => {});
				}
			}

			//#endif
		},
		onHide: function() {}
	};
</script>

<style lang="scss">
	/* 注意要写在第一行，同时给style标签加入lang="scss"属性 */
	@import "@/uni_modules/uview-ui/index.scss";
	/*每个页面公共css */
	@import 'colorui/main.css';
	@import 'colorui/icon.css';
	@import './static/css/common.css';
	@import './static/css/simplepro.css';

	/*
            全局公共样式和字体图标
        */
	@font-face {
		font-family: yticon;
		font-weight: normal;
		font-style: normal;
		src: url('https://at.alicdn.com/t/font_1078604_w4kpxh0rafi.ttf') format('truetype');
	}

	/* #ifdef MP-WEIXIN */
	/* radio 选中后的样式 */
	wx-radio .wx-radio-input.wx-radio-input-checked {
		background-color: #FF3126 !important;
		border-color: #FF3126 !important;
	}

	/* radio 选中后的图标样式*/
	wx-radio .wx-radio-input.wx-radio-input-checked::before {
		display: none !important;
	}

	/* #endif */

	.yticon {
		font-family: 'yticon' !important;
		font-size: 16px;
		font-style: normal;
		-webkit-font-smoothing: antialiased;
		-moz-osx-font-smoothing: grayscale;
	}

	.nav-li text {
		position: absolute;
		right: 30 rpx;
		top: 30 rpx;
		font-size: 52 rpx;
		width: 60 rpx;
		height: 60 rpx;
		text-align: center;
		line-height: 60 rpx;
	}

	uni-tabbar .uni-tabbar__icon {
		width: 20px;
		height: 20px;
	}

	@keyframes show {
		0% {
			transform: translateY(-50px);
		}

		60% {
			transform: translateY(40 rpx);
		}

		100% {
			transform: translateY(0px);
		}
	}

	@-webkit-keyframes show {
		0% {
			transform: translateY(-50px);
		}

		60% {
			transform: translateY(40 rpx);
		}

		100% {
			transform: translateY(0px);
		}
	}

	.icon-yiguoqi1:before {
		content: '\e700';
	}

	.icon-iconfontshanchu1:before {
		content: '\e619';
	}

	.icon-iconfontweixin:before {
		content: '\e611';
	}

	.icon-alipay:before {
		content: '\e636';
	}

	.icon-shang:before {
		content: '\e624';
	}

	.icon-shanchu4:before {
		content: '\e622';
	}

	.icon-xiaoxi:before {
		content: '\e618';
	}

	.icon-jiantour-copy:before {
		content: '\e600';
	}

	.icon-fenxiang2:before {
		content: '\e61e';
	}

	.icon-pingjia:before {
		content: '\e67b';
	}

	.icon-daifukuan:before {
		content: '\e68f';
	}

	.icon-pinglun-copy:before {
		content: '\e612';
	}

	.icon-dianhua-copy:before {
		content: '\e621';
	}

	/*.icon-shoucang:before {*/
	/*    content: "\e645";*/
	/*}*/

	.icon-xuanzhong2:before {
		content: '\e62f';
	}

	.icon-gouwuche_:before {
		content: '\e630';
	}

	.icon-icon-test:before {
		content: '\e60c';
	}

	.icon-icon-test1:before {
		content: '\e632';
	}

	.icon-bianji:before {
		content: '\e646';
	}

	.icon-jiazailoading-A:before {
		content: '\e8fc';
	}

	.icon-zuoshang:before {
		content: '\e613';
	}

	.icon-jia2:before {
		content: '\e60a';
	}

	.icon-huifu:before {
		content: '\e68b';
	}

	.icon-arrow-fine-up:before {
		content: '\e601';
	}

	.icon-hot:before {
		content: '\e60e';
	}

	.icon-lishijilu:before {
		content: '\e6b9';
	}

	.icon-zhengxinchaxun-zhifubaoceping-:before {
		content: '\e616';
	}

	.icon-naozhong:before {
		content: '\e64a';
	}

	.icon-xiatubiao--copy:before {
		content: '\e608';
	}

	.icon-shoucang_xuanzhongzhuangtai:before {
		content: '\e6a9';
	}

	.icon-jia1:before {
		content: '\e61c';
	}

	.icon-bangzhu1:before {
		content: '\e63d';
	}

	.icon-arrow-left-bottom:before {
		content: '\e602';
	}

	.icon-arrow-right-bottom:before {
		content: '\e603';
	}

	.icon-arrow-left-top:before {
		content: '\e604';
	}

	.icon-icon--:before {
		content: '\e744';
	}

	.icon-zuojiantou-up:before {
		content: '\e605';
	}

	.icon-xia:before {
		content: '\e62d';
	}

	.icon--jianhao:before {
		content: '\e60b';
	}

	.icon-weixinzhifu:before {
		content: '\e61a';
	}

	.icon-comment:before {
		content: '\e64f';
	}

	.icon-weixin:before {
		content: '\e61f';
	}

	.icon-fenlei1:before {
		content: '\e620';
	}

	.icon-erjiye-yucunkuan:before {
		content: '\e623';
	}

	.icon-Group-:before {
		content: '\e688';
	}

	.icon-you:before {
		content: '\e606';
	}

	.icon-forward:before {
		content: '\e607';
	}

	.icon-tuijian:before {
		content: '\e610';
	}

	.icon-bangzhu:before {
		content: '\e679';
	}

	.icon-share:before {
		content: '\e656';
	}

	.icon-yiguoqi:before {
		content: '\e997';
	}

	.icon-shezhi1:before {
		content: '\e61d';
	}

	.icon-fork:before {
		content: '\e61b';
	}

	.icon-kafei:before {
		content: '\e66a';
	}

	.icon-iLinkapp-:before {
		content: '\e654';
	}

	.icon-saomiao:before {
		content: '\e60d';
	}

	.icon-shezhi:before {
		content: '\e60f';
	}

	.icon-shouhoutuikuan:before {
		content: '\e631';
	}

	.icon-gouwuche:before {
		content: '\e609';
	}

	.icon-dizhi:before {
		content: '\e614';
	}

	.icon-fenlei:before {
		content: '\e706';
	}

	.icon-xingxing:before {
		content: '\e70b';
	}

	.icon-tuandui:before {
		content: '\e633';
	}

	.icon-zuanshi:before {
		content: '\e615';
	}

	.icon-zuo:before {
		content: '\e63c';
	}

	.icon-shoucang2:before {
		content: '\e62e';
	}

	.icon-shouhuodizhi:before {
		content: '\e712';
	}

	.icon-yishouhuo:before {
		content: '\e71a';
	}

	.icon-dianzan-ash:before {
		content: '\e617';
	}
</style>