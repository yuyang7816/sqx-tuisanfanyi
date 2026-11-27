<template>
	<view>
		<view class="progress flex align-center" :class="Type">
			<view class="progress-text" v-if="Vice == true">{{ Width + '%' }}</view>
			<view class="progress-bar" :style="{width: Width+'%'}">
				<view class="progress-text" v-if="Main == true">
					{{ Width + '%' }}
				</view>
				
			</view>
			
			<view class="progress-dot">
				
			</view>
		</view>
	</view>
</template>

<script>
export default {
	props: {
		// 进度条百分比
		Width: {
			type: Number,
			default: 0
		},
		// 进度条样式
		/*
			aqua
			copper
			candy
			neon
			shine
			zigzag
			diamond
			hearts
			sparkle
		*/
		Type: {
			type: String,
			default: 'aqua',
		},
		// 主进度显示百分比
		Main: {
			type: Boolean,
			default: true,
		},
		// 副进度显示百分比
		Vice: {
			type: Boolean,
			default: true,
		},
		
	},
	data() {
		return {

		};
	},
	methods: {}
};
</script>

<style>
@import url('Progress-Bar.css');

.progress-dot {
	width: 22rpx;
	height: 22rpx;
	border-radius: 50%;
	background-image: linear-gradient(180deg, #FFF6E3 0%, #FFD08B 100%);
	border: 2rpx solid rgba(255, 255, 255, 0.7);
	box-shadow: 0 0 0 2rpx rgba(253, 140, 8, 0.18);
	z-index: 999;
	margin-left: -20rpx;
}
</style>
