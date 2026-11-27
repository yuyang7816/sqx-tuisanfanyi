<template>
	<view>
		<view style="height: max-content;background-color: #FFFFFF;margin-top: 10rpx;padding: 30rpx 30rpx 10rpx 40rpx;border-bottom-left-radius: 20rpx;border-bottom-right-radius: 20rpx;"
		 v-for="(item,index) in list" :key='index' @tap='goBackByAddress(item)'>
			<view class="flex align-center" >
				<view style="font-size: 30rpx;color: #333333;">{{item.consignee}}</view>
				<view style="font-size: 30rpx;color: #333333;margin-left: 20rpx;">{{item.mobile}}</view>
			</view>
			<view style="display: flex;margin-top: 30rpx;height: 70rpx;">
				<view style="font-size: 30rpx;color: #333333;width: 90%;white-space: nowrap;overflow: hidden;text-overflow: ellipsis;">{{item.provinces}}{{item.city}}{{item.district}}{{item.detail}}</view>
			</view>
			<view style="margin-top: 10rpx;height: 1rpx;background-color: #E3E4E5;"></view>
			<view style="display: flex;padding: 20rpx 5rpx 20rpx 0rpx;font-size: 30rpx;">
				<radio-group name="openWay" style="text-align: left;width: 70%;">
					<label class="tui-radio" v-if="item.isDefault === 1">
						<radio :checked="item.isDefault === 1 ? true : false" color="#1a1a1a" disabled='true' style="transform:scale(0.8);" />
						<text style="font-size: 30rpx;color: #1a1a1a;margin-left: 10rpx;">默认地址</text>
					</label>
				</radio-group>
				<view style="display: flex;margin-left: 80rpx;margin-top: 5rpx;width: 40%;text-align: right;">
					<view style="font-size: 30rpx;color: #999999;width: 50%;" @tap.stop='deleteAddressList(item.id)'>删除</view>
					<view style="font-size: 30rpx;color: #999999;width: 50%;" @tap.stop='goAddress(item.id)'>编辑</view>
				</view>
			</view>
		</view>
		<button style="background:#FE580D;color: #FFFFFF;margin: 30rpx;position: fixed;bottom: 0rpx;width: 90%;z-index: 9999;border-radius: 48rpx;" @tap="goAddress('')">添加地址</button>
		<!-- 悬浮上拉 -->
		<view class="scroll_top" @tap="topScrollTap" v-bind:class="[scrollTop ? 'active' : '', '']" style="bottom: 56px;"><text
			 class="iconfont icon-shangla"></text></view>
			 <empty v-if="list.length === 0" des="暂无收货地址信息" show="false"></empty>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				openWay: 0,
				list: [],
				loadingType: 0,
				type: 1,
				scrollTop: false,
				type:'',
				box:{},
			}
		},
		onShow() {
			let userId = this.$queue.getData('userId');
			if (userId) {
				this.getAddressList('');
			}
			
		},
		onLoad(option) {
			let userId = this.$queue.getData('userId');
			if (userId) {
				this.getAddressList('');
			}
			if(option.type && option.box){
				this.type = option.type
				this.box = JSON.parse(option.box)
				console.log(this.box,'box')
			}
		},
		methods: {
			updataaddress(item){
				let data = {
					id:this.box.id,
					consignee:item.consignee,
					mobile:item.mobile,
					provinces:item.provinces,
					detail:item.detail
				}
				this.$Request.postT('/orders/updateOrdersAddress',data).then(res => {
					if (res.status === 0) {
						uni.showToast({
							title:'修改成功'
						})
						setTimeout(()=>{
							uni.navigateBack();
						},1000)
					} else {
						this.$queue.showToast(res.msg);
					}
				});
			},
			goBackByAddress(item) {
				if(this.type==1){
					// let datas = {
					// 	userId:this.$queue.getData('userId'),
					// 	provinces:item.provinces,
					// 	city:item.city,
					// 	district:item.district,
					// 	detail:item.detail
					// }
					// if(uni.getStorageSync('yq')==1){
					// 	this.$Request.getT('/address/selectAddressEpidemic',datas).then(res => {
					// 		if (res.status === 0) {
					// 			if(res.data.judgeEpidemicAreas[0].epidemic==0){
					// 				this.updataaddress(item)
					// 			}else{
					// 				uni.showToast({
					// 					title:'该地区受当前疫情政策原因暂无法发货，请选择其他地址',
					// 					icon:'none'
					// 				})
					// 			}
					// 		} else {
					// 			this.$queue.showToast(res.msg);
					// 		}
					// 	});
					// }else{
					// 	this.updataaddress(item)
					// }
					this.updataaddress(item)
					
				}else{
					// let datas = {
					// 	userId:this.$queue.getData('userId'),
					// 	provinces:item.provinces,
					// 	city:item.city,
					// 	district:item.district,
					// 	detail:item.detail
					// }
					// if(uni.getStorageSync('yq')==1){
					// 	this.$Request.getT('/address/selectAddressEpidemic',datas).then(res => {
					// 		if (res.status === 0) {
					// 			if(res.data.judgeEpidemicAreas[0].epidemic==0){
					// 				this.$queue.setData('EditAddress', item);
					// 				uni.navigateBack();
					// 			}else{
					// 				uni.showToast({
					// 					title:'该地区受当前疫情政策原因暂无法发货，请选择其他地址',
					// 					icon:'none'
					// 				})
					// 			}
					// 		} else {
					// 			this.$queue.showToast(res.msg);
					// 		}
					// 	});
					// }else{
					// 	this.$queue.setData('EditAddress', item);
					// 	uni.navigateBack();
					// }
					this.$queue.setData('EditAddress', item);
					uni.navigateBack();
				}
			},
			deleteAddressList(id) {
				uni.showModal({
					title: '温馨提示',
					content: '您确定要删除此地址信息吗?',
					showCancel: true,
					cancelText: '取消',
					confirmText: '确认',
					success: res => {
						if (res.confirm) {
							this.$Request.getT('/address/delete?id=' + id).then(res => {
								if (res.status === 0) {
									this.$queue.showToast("删除成功！");
									this.getAddressList('');
								} else {
									this.$queue.showToast(res.msg);
								}
							});
						}
					}
				});
			},
			getAddressList(type) {
				this.loadingType = 1;
				uni.showLoading({
					title: '加载中...'
				});
				let userId = this.$queue.getData('userId');
				this.$Request.getT('/address/findByUserId?userId=' + userId).then(res => {
					if (res.status === 0) {
						this.list = [];
						res.data.forEach(d => {
							this.list.push(d);
						});
						this.loadingType = 0;
					} else {
						this.loadingType = 2;
					}
					uni.hideLoading();
					if (type === 'Refresh') {
						uni.stopPullDownRefresh(); // 停止刷新
					}
				});
			},
			goAddress(id) {
				uni.navigateTo({
					url: './EditAddress?id=' + id
				});
			},
			tabSlect(item) {
				this.tabIndex = item.id;
			},
			selectWay(id) {
				this.openWay = id;
			},
			topScrollTap: function() {
				uni.pageScrollTo({
					scrollTop: 0,
					duration: 300
				});
			}
		}
	}
</script>

<style lang="less" scoped>
	@import '../../static/less/index.less';
	@import '../../static/css/index.css';

	page {
		background: #F2F2F2;
	}

	.tui-line-cell {
		width: 100%;
		box-sizing: border-box;
		display: flex;
		align-items: center;
		justify-content: space-between;
		border-bottom: 2rpx solid #f2f2f2;
		padding: 0 0 16rpx 0;
	}

	.tui-title {
		line-height: 32rpx;
		min-width: 120rpx;
		flex-shrink: 0;
	}

	.tui-input {
		font-size: 32rpx;
		color: #333;
		padding-left: 20rpx;
		flex: 1;
	}
</style>
