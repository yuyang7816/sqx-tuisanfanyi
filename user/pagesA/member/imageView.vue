<template>
	<view>
		<view class="margin-top-sm" style="width: 100%;" v-if="gmxzImage">

			<image :src="gmxzImage" @tap='viewImg(gmxzImage)' mode="widthFix" style="width: 750rpx;">
			</image>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				gmxzImage: ''
			};
		},
		onLoad(d) {
			if (d.name) {
				uni.setNavigationBarTitle({
					title: d.name
				})
			}
			if (d.id) {
				this.$Request.getT('/common/type/' + d.id).then(res => { //完成
					if (res.status == 0) {
						if (res.data && res.data.value) {
							this.gmxzImage = res.data.value;
						}
					}
				})
			}
		},
		methods: {
			viewImg(item) {
				let imgsArray = [];
				imgsArray[0] = item;
				uni.previewImage({
					current: 0,
					urls: imgsArray
				});
			}
		}
	}
</script>

<style>
	@import '../../static/css/index.css';

	page {
		background: #FFFFFF;
	}
</style>
