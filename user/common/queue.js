/**
 * 
 * @author maxd
 * @date 2019.8.1
 */
module.exports = {
	//微信的appId（优先用后台 common type=5 配置，避免与换码接口 appid 不一致）
	getWxAppid() {
		return uni.getStorageSync('wxGzhAppid') || 'wxb98da0b4ea7fb0dd'
	},
	//全局邀请码
	getInvitation() {
		return uni.getStorageSync("publicRelation")
	},
	//获取APP下载地址
	getAppDownUrl() {
		return uni.getStorageSync("appurl")
	},
	//全局域名 部分html中需要单独替换 需要修改config中的网络请求域名
	publicYuMing() {
		return 'https://tsfy.xianmaxiong.com'
	},
	getPingDuoDuoPid() {
		return uni.getStorageSync("pinduoduopid")
	},
	cashMoney() {
		return uni.getStorageSync("cashMoney") ? uni.getStorageSync("cashMoney") : '10'
	},
	Changekefu() {
		// #ifdef MP-WEIXIN
		wx.openCustomerServiceChat({
			extInfo: {
				url: uni.getStorageSync('qywxAppLink')
			},
			corpId: uni.getStorageSync('qywxAppId'),
			success(res) {}
		})
		// #endif
		// #ifdef H5
		window.location.href = uni.getStorageSync('qywxAppLink');
		// #endif
		// #ifdef APP-PLUS
		let kefu = uni.getStorageSync('qywxAppLink')
		console.log(kefu)
		plus.runtime.openURL(kefu, function(res) {});
		// #endif
	},
	logout() {
		this.remove("token");
		this.remove("userId");
		this.remove("mobile");
		this.remove("openid");
		this.remove("nickName");
		this.remove("relation");
		this.remove("image_url");
		this.remove("relation_id");
	},
	loginClear() {
		this.remove("token");
		this.remove("userId");
		this.remove("mobile");
		this.remove("nickName");
		this.remove("image_url");
		this.remove("relation_id");
	},
	showLoading(title) {
		uni.showLoading({
			title: title
		});
	},
	showToast(title) {
		uni.showToast({
			title: title,
			mask: false,
			duration: 2000,
			icon: "none"
		});
	},
	getSearchKeys: function(key) {

		let list = uni.getStorageSync("searchKeys");
		let keys = key.replace(/\s*/g, "")
		return list.indexOf(keys);
	},
	getPinLunKeys: function(key) {
		let list = uni.getStorageSync("pinlunGJZ");
		let keys = key.replace(/\s*/g, "")
		return list.indexOf(keys);
	},
	setJson: function(key, value) {
		let jsonString = JSON.stringify(value);
		try {
			uni.setStorageSync(key, jsonString);
		} catch (e) {
			// error
		}
	},
	setData: function(key, value) {
		try {
			uni.setStorageSync(key, value);
		} catch (e) {
			// error
		}
	},
	getData: function(key) {
		try {
			const value = uni.getStorageSync(key);
			if (value) {
				return value;
			}
		} catch (e) {
			// error
		}

	},
	getJson: function(key) {
		try {
			const value = uni.getStorageSync(key);
			if (value) {
				return JSON.parse(value);
			}
		} catch (e) {
			// error
		}

	},
	clear: function() {
		uni.clearStorage();
	},
	get: function(key) { //获取队列里面全部的数据
		let data = this.getJson(key);
		if (data instanceof Array) {
			return data;
		}
		return [];
	},
	insert: function(param) { //队列插入数据
		param.capacityNum = param.capacityNum || 100; //队列容量 默认队列中超过100条数据，自动删除尾部
		let data = this.getJson(param.key);
		if (data instanceof Array) {
			if (data.length > param.capacityNum) {
				let total = data.length - param.capacityNum;
				for (let i = 0; i < total; i++) {
					data.pop();
				}
			}
			data.unshift(param.value);
		} else {
			data = [];
			data.push(param.value);
		}
		this.setJson(param.key, data);
	},
	removeItem: function(key, itemIds) { //提供itemIds数组 批量删除队列中的某项数据
		let data = this.getJson(key);
		if (data instanceof Array) {
			for (let i = 0; i < itemIds.length; i++) {
				for (let p = 0; p < data.length; p++) {
					if (itemIds[i] === data[p].itemid) {
						data.splice(p, 1);
						break;
					}
				}
			}
			this.setJson(key, data);
		}
	},
	remove: function(key) { //删除某条队列
		try {
			uni.removeStorageSync(key);
			//localStorage.removeItem(key)
		} catch (e) {
			// error
		}
	}
};