<template>
	<view style="">
		<!-- 背景图 -->
		<!-- <view class="wh-w750" style=" position: relative;">
			<image :src="nImg" mode="aspectFill"
				style="width: 750rpx;"></image>
		</view> -->
		<!-- 转盘 -->
		<view class="luck-list"
			style="position: absolute;top: 274rpx;right: 0;left: 72rpx; width: 600rpx;">
			<view v-for="(item,index) in AwardList" :key="index">
				<view class="cell-item" :class="index===sel?'y-b':(index==4?'w-b':'')">
					<!-- @tap="begin(index)"> -->
					<view class="cell-content" v-if="index!=4">
						<view class="flex justify-center" style="background: linear-gradient(0deg, #FDC679 0%, #FFDB99 50%, #FFCE80 100%);opacity: 0.73;;width: 80%;margin-top: 10rpx;height: 84rpx;">
							<image :src="item.image" mode="scaleToFill" style="width: 84rpx; height: 84rpx;border-radius: 50%;margin-top: -5rpx;" v-if="item.image"></image>
						</view>
						
						<view>
							<text style="font-size: 21rpx;color: #FF5315;font-size: 24rpx;font-weight: bold;">{{item.name}}</text>
						</view>
						<view style="" v-if="item.price">
							<text style="color: #FF5315;font-size: 20rpx;">价值¥{{item.price}}</text>
						</view>
					</view>
					<view class="choujiang" v-else>
						<view class="choujiang-title">
							{{item.name}}
						</view>
						<view class="choujiang-price">
							{{item.price}}元
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		props: {
			// 背景图
			nImg: String,
			// 列表
			AwardList:{
				type:Array,
				default:[]
			},
			// 中奖索引
			sjNum:{
				type:Number,
				default:0
			},
			//开启抽奖
			isstart:{
				type:Boolean,
				default:false
			}
		},
		watch:{
			isstart(newNum,oldNum){
				this.begin(4)
				
				console.log(newNum,'newNum')
				// this.sjNum = newNum
				// this.$forceUpdate()
				// console.log(newNum,'newNum')
				// console.log(oldNum,'oldNum')
			}
		},
		data() {
			return {
				sel: '',
				FastNums: 0,
				SlowNums: 0,
				time: 1000,
				LoopStatus: true,
				noClick: true
			}
		},
		onLoad() {
			
		},
		methods: {
			// 中奖后的逻辑
			updateMoney(money){
				this.$emit('updateMoney',money)
			},
			// 开始抽奖
			begin(index) {
				if (index == 4) {
					if (!this.noClick) {
						uni.showToast({
							title: '请勿频繁点击',
							icon: "none",
							position: 'bottom'
						});
						return
					};
					this.noClick = false;
					this.FastNums = 0
					this.SlowNums = 0
					this.time = 200
					this.LoopStatus = true
					this.loop()
				}
			},
			// 抽奖过程 控制
			loop() {
				let sjNum = this.sjNum
				if (!this.sel || this.sel < 9) {
					if (this.sel == 3) {
						this.sel = 0
					} else if (this.sel === '') {
						this.sel = 0
					} else if (this.sel == 2) {
						this.sel = 5
					} else if (this.sel == 5) {
						this.sel = 8
					} else if (this.sel == 8) {
						this.sel = 7
					} else if (this.sel == 7) {
						this.sel = 6
					} else if (this.sel == 6) {
						this.sel = 3
					} else {
						this.sel++
					}
					this.FastNums++
					if (this.FastNums == 4) {
						this.FastNums = 0
						this.time = 50
						this.SlowNums++
					}
					if (this.SlowNums == 8) {
						this.SlowNums = 0
						this.time = 500
						this.FastNums = 5
					}
					if (this.FastNums > 5) {
						if (this.sel == sjNum) {
							this.noClick = true;
							this.LoopStatus = false
							// 成功的逻辑
							this.updateMoney(sjNum)
						}
					}
					if (this.LoopStatus) {
						setTimeout(() => {
							this.loop()
						}, this.time);
					}
				}
			}
		}
	
	}
	
</script>

<style scoped>
    /* 抽奖 */
	.luck-list{
		display: flex;
		align-items: center;
		justify-content: center;
		flex-wrap: wrap;
	}
    .cell-item {
    	width: 150rpx;
    	height: 158rpx;
    	border-radius: 14rpx;
    	margin: 5rpx;
		background-color: #FED7BB;
		display: flex;
		justify-content: center;
		align-items: center;
    }
    
    .cell-content {
    	width: 150rpx;
    	/* height: 138rpx; */
    	border-radius: 30rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
    }
    .choujiang{
		/* display: flex;
		align-items: center;
		justify-content: center; */
		
	}
	.choujiang-title{
		width: 100rpx;
		font-size: 38rpx;
		color: #ffffff;
		font-weight: bold;
		padding-left: 10rpx;
		padding-right: 10rpx;
		text-align: center;
		/* margin-top: -20rpx; */
		
	}
	.choujiang-price{
		color: #ffffff;
		font-size: 30rpx;
		text-align: center;
		margin-top: 6rpx;
	}
 /* .w {
    	
		background-color: #FFE8BF;
    } */
    
    .w-b {
    	background-color: #FE7441;
    }
   /* .y {
		border: 2rpx solid #EFCD22;
    } */

    .y-b {
		background-color: yellow;
    }
</style>
