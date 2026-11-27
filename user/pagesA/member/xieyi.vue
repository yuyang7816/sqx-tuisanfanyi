<template>
    <view style="line-height: 26px;padding: 32rpx;background: #FFFFFF;" class="home1">
		<view style="color: #333333;font-size: 28rpx;" v-html="content" ></view>
    </view>
</template>

<script>
	export default {
		data() {
			return {
				content:''
			}
		},
		onLoad() {
			this.getGuize();
		},
		methods: {
			getGuize(){
				this.$Request.getT('/common/type/245').then(res =>{
					if(res.status === 0){
						this.content = res.data.value;
					}
				});
			}
		}
	}
</script>

<style>
	page {
		background: #FFFFFF;
	}
</style>