<template>
	<view>
		<view class="box">
			<view class="" style="padding: 50rpx 50rpx;">
				<view class="flex align-center justify-between margin-top">
					<view>
						<view class="margin-bottom-sm">累计收益</view>
						<view style="font-size: 58rpx;">{{money}}</view>
					</view>
					<view class="btn" @click="goTx()">立即提现</view>
				</view>
			</view>
			<view class="boxbtn">
				<view class="flex-sub ">
					<view class="text-sm margin-bottom-xs">本年收益</view>
					<view style="font-size: 40rpx;">{{yearMoney?yearMoney:'0'}}</view>
				</view>
				<view style="width: 1rpx;height: 48rpx;background: #FFFFFF;margin-right: 60rpx;"></view>
				<view class="flex-sub ">
					<view class="text-sm margin-bottom-xs">本月收益</view>
					<view style="font-size: 40rpx;">{{monthMoney?monthMoney:'0'}}</view>
				</view>
				<view style="width: 1rpx;height: 48rpx;background: #FFFFFF;margin-right: 60rpx"></view>
				<view class="flex-sub ">
					<view class="text-sm margin-bottom-xs">今日收益</view>
					<view style="font-size: 40rpx;">{{dayMoney?dayMoney:'0'}}</view>
				</view>
			</view>
		</view>

		<view class="bg margin padding" style="border-radius: 24rpx;">
			<view class="flex align-center margin-bottom-xs">
				<view style="background: #FE580D;width: 6rpx;height: 32rpx;"></view>
				<view class="text-30 margin-left-xs">收益明细</view>
			</view>
			<!-- <view class="margin-tb" style="width: 100%;height: 1rpx;background: #E6E6E6;"></view> -->
			<view v-for="(item,index) in list" :key="index">
				<view class="flex align-center justify-between">
					<view>
						<view class="margin-tb-sm">{{item.title}}</view>
						<view style="color: #999999;">{{item.createTime}}</view>
					</view>
					<view class="flex align-center" style="font-size: 38rpx;font-weight: bold;">
						<view v-if="item.type==1">+</view>
						<view v-if="item.type==2">-</view>
						<view>{{item.money}}</view>
					</view>
				</view>
				<view v-if="list.length-1!=index" class="margin-tb"
					style="width: 100%;height: 1rpx;background: #E6E6E6;"></view>
			</view>
			
		</view>
		<view class="" v-if="list.length<=0" style="width: 100%;display: flex;justify-content: center;flex-wrap: wrap;margin-top: 100rpx;">
			<image class="empty-content-image" src="https://manghe.xianmaxiong.com/file/uploadPath/2023/01/30/1a8dd36213106a02e0b0c1239e651aae.png" style="width: 400rpx;height: 400rpx;" mode="aspectFit"></image>
			<view style="color: #999999;font-size: 13px;width: 100%;text-align: center;">暂无数据</view>
		</view>
	</view>
</template>

<script>
	import empty from '../components/empty.vue'
	export default {
		components: {
			empty
		},
		data() {
			return {
				money:"",
				dayMoney: '',
				monthMoney: '',
				yearMoney: '',
				page: 0,
				limit: 10,
				list: [],
				feiRate: '',
				province: '',
				city: '',
				district: ''
			};
		},
		onLoad() {
			// this.getUserInfo()
			this.getDetail()
			this.getAgentList()

		},
		onShow() {

		},
		methods: {
			goTx() {
				uni.navigateTo({
					url: '/member/cashDetail'
				})
			},
			getUserInfo() {
				this.$Request.get("/app/user/selectUserById").then(res => {
					if (res.code == 0) {

						this.province = res.data.province
						this.city = res.data.city
						this.district = res.data.district
						this.feiRate = parseFloat(res.data.feiRate * 100).toFixed(0) + '%' //代理商佣金比例
					}
				});
			},
			getDetail() {
				let userId = this.$queue.getData('userId');
				this.$Request.getT("/tsfy/summary?userId=" + userId).then(res => {
					if (res.status == 0 && res.data) {
						this.money = res.data.money != null ? res.data.money : (res.data.totalIncome || 0)
						this.dayMoney = res.data.dayMoney != null ? res.data.dayMoney : 0
						this.monthMoney = res.data.monthMoney != null ? res.data.monthMoney : 0
						this.yearMoney = res.data.yearMoney != null ? res.data.yearMoney : 0
					}
				})
			},
			getAgentList() {
				let userId = this.$queue.getData('userId');
				let data = {
					page: this.page,
					size: this.limit,
					userId: userId,
					classify: 5
				}
				this.$Request.getT("/user/selectUserDetails", data).then(res => {
					if (res.status == 0) {
						if (this.page == 0) this.list = []
						this.list = [...this.list, ...res.data.content]
					}
				})
			}
		},
		onReachBottom: function() {
			this.page = this.page + 1;
			this.getAgentList()
		},
		onPullDownRefresh: function() {
			this.page = 0;
			this.getAgentList()
		},
	}
</script>


<style lang="less">
	page {
		background: #F2F2F2;
	}

	.bg {
		background: #FFFFFF;
	}

	.box {
		margin: 30rpx;

		background: linear-gradient(90deg, #FD8C08 0%, #FE580D 100%);
		border-radius: 24rpx;
		color: #FFFFFF;
	}

	.btn {
		background: #FFFFFF;
		border-radius: 35rpx;
		padding: 16rpx 45rpx;
		color: #FE580D;
	}

	.boxbtn {
		padding: 30rpx 50rpx;
		background: linear-gradient(90deg, #FD8C08 0%, #FE580D 100%);
		border-radius: 0px 0px 24rpx 24rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;

	}
</style>
