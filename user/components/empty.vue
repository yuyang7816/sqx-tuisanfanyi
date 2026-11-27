<template>
	<view class="empty-content">
		<image class="empty-content-image" :src="empty" mode="aspectFit"></image>
		<view style="color: #999999;font-size: 13px">{{des}}</view>
	</view>
</template>

<script>
	export default {
		props: {
			des:{
				type:String,
				default:'暂无数据'
			},
			empty:{
				type:String,
				default:'https://manghe.xianmaxiong.com/file/uploadPath/2023/01/30/1f5768d3224b91c3d2462c9883bd4a29.png'
			},
		},
		data() {
			return {

			}
		},
		methods:{
		}
	}
</script>

<style lang="scss">
	.empty-content {
		display: flex;
		align-items: center;
		justify-content: center;
		flex-direction: column;

		position: fixed;
		left: 0;
		top: 0;
		/* #ifdef MP-WEIXIN */
		top: 0rpx;
		/* #endif */
		right: 0;
		bottom: 0;
		background: #FFFFFF;

		&-image {
			width: 400rpx;
			height: 400rpx;
		}
	}
</style>
