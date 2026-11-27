<template>
	<el-submenu v-if="menu.list && menu.list.length >= 1" :index="menu.menuId + ''"
		:popper-class="'site-sidebar--' + sidebarLayoutSkin + '-popper'">
		<template slot="title">
			<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
			<span>{{ menu.name }}</span>
		</template>
		<sub-menu v-for="item in menu.list" :key="item.menuId" :menu="item" :dynamicMenuRoutes="dynamicMenuRoutes">
		</sub-menu>
	</el-submenu>
	<el-menu-item v-else :index="menu.menuId + ''" @click="gotoRouteHandle(menu)">
		<el-badge is-dot class="item" v-if="menu.menuId==44&&num!=0">
			<icon-svg :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
		</el-badge>
		<icon-svg v-else :name="menu.icon || ''" class="site-sidebar__menu-icon"></icon-svg>
		<span>{{ menu.name }}</span>
	</el-menu-item>
</template>

<script>
	import SubMenu from './main-sidebar-sub-menu'
	export default {
		name: 'sub-menu',
		data(){
			return {
				chatNumDhh:0,
				chatNumDtk:0,
				num:0,
			}
		},
		props: {
			menu: {
				type: Object,
				required: true
			},
			dynamicMenuRoutes: {
				type: Array,
				required: true
			}
		},
		components: {
			SubMenu
		},
		computed: {
			sidebarLayoutSkin: {
				get() {
					return this.$store.state.common.sidebarLayoutSkin
				}
			}
		},
		methods: {
			// 通过menuId与动态(菜单)路由进行匹配跳转至指定路由
			gotoRouteHandle(menu) {
				// 先同步高亮，避免需点两次才高亮
				this.$store.commit('common/updateMenuActiveName', menu.menuId + '')
				var route = this.dynamicMenuRoutes.filter(item => item.meta.menuId === menu.menuId)
				if (route.length >= 1) {
					this.$router.push({
						name: route[0].name
					})
				} else {
					const url = (menu.url || '').replace(/^\//, '')
					if (url === 'home' || url === 'common/home' || !url) {
						this.$router.push({ name: 'home' })
					}
				}
			}
		},
		mounted() {
			setInterval(() => {
				if(this.$cookie.get('numberDhh')){
					this.chatNumDhh = this.$cookie.get('numberDhh')
				}
				if(this.$cookie.get('numberDtk')){
					this.chatNumDtk = this.$cookie.get('numberDtk')
				}
				if(this.chatNumDtk>0||this.chatNumDhh>0){
					this.num = 1
				}else{
					this.num = 0
				}
			}, 1000)
		},
	}
</script>
<style>
	.item {
		/* margin-top: 10px;
		margin-right: 40px; */

	}

	.el-badge__content.is-fixed.is-dot {
		right: -5px;
		top: 20px;
	}
	.el-badge__content.is-fixed{
		right: 0px;
		top: 20px;
	}
</style>

