<template>
  <aside class="site-sidebar site-sidebar--nf" :class="'site-sidebar--' + sidebarLayoutSkin">
    <div class="site-sidebar__inner">
      <div class="site-sidebar__head">
        <span class="site-sidebar__head-badge">导航</span>
      </div>
      <div class="site-sidebar__menu-wrap">
        <el-menu
          ref="siteMenu"
          :default-active="menuActiveName"
          :collapse="sidebarFold"
          :collapseTransition="false"
          class="site-sidebar__menu">
          <sub-menu
            v-for="menu in menuList"
            :key="menu.menuId"
            :menu="menu"
            :dynamicMenuRoutes="dynamicMenuRoutes">
          </sub-menu>
        </el-menu>
      </div>
      <div class="site-sidebar__foot">
        <span class="site-sidebar__foot-dot"></span>
        <span class="site-sidebar__foot-text">推三返一商城</span>
      </div>
    </div>
  </aside>
</template>

<script>
  import SubMenu from './main-sidebar-sub-menu'
  import { isURL } from '@/utils/validate'
  export default {
    data () {
      return {
        dynamicMenuRoutes: [],
		state:''
      }
    },
    components: {
      SubMenu
    },
    computed: {
      sidebarLayoutSkin: {
        get () { return this.$store.state.common.sidebarLayoutSkin }
      },
      sidebarFold: {
        get () { return this.$store.state.common.sidebarFold }
      },
      menuList: {
        get () { return this.$store.state.common.menuList },
        set (val) { this.$store.commit('common/updateMenuList', val) }
      },
      menuActiveName: {
        get () { return this.$store.state.common.menuActiveName },
        set (val) { this.$store.commit('common/updateMenuActiveName', val) }
      },
      mainTabs: {
        get () { return this.$store.state.common.mainTabs },
        set (val) { this.$store.commit('common/updateMainTabs', val) }
      },
      mainTabsActiveName: {
        get () { return this.$store.state.common.mainTabsActiveName },
        set (val) { this.$store.commit('common/updateMainTabsActiveName', val) }
      }
    },
    watch: {
      $route: 'routeHandle',
      menuActiveName (val) {
        this.syncMenuActive(val)
      }
    },
    created () {
      this.menuList = JSON.parse(sessionStorage.getItem('menuList') || '[]')
      this.dynamicMenuRoutes = JSON.parse(sessionStorage.getItem('dynamicMenuRoutes') || '[]')
      this.routeHandle(this.$route)
    },
    methods: {
      // 同步高亮，不重挂载菜单，避免下拉子菜单展开时闪屏
      syncMenuActive (val) {
        this.$nextTick(() => {
          const menu = this.$refs.siteMenu
          if (!menu || !val) return
          if (typeof menu.updateActiveIndex === 'function') {
            menu.updateActiveIndex(val)
          } else {
            menu.activeIndex = val
          }
        })
      },
      userSelect () {
        let userId = this.$cookie.get('userId')
        this.$http({
          url: this.$http.adornUrl2(`/admin/${userId}`),
          method: 'get',
          params: this.$http.adornParams({})
        }).then(({data}) => {
          let returnData = data.data
          this.state = returnData.state
          if (this.state == '4') {
            this.$router.replace({ name: 'financeList' })
          }
        })
      },
      // 取第一个可点击菜单（叶子节点）的 menuId，用于首页默认高亮
      getFirstMenuId (list = this.menuList) {
        for (let i = 0; i < (list || []).length; i++) {
          const menu = list[i]
          if (menu.list && menu.list.length >= 1) {
            const childId = this.getFirstMenuId(menu.list)
            if (childId) return childId
          } else if (menu.menuId != null) {
            return menu.menuId + ''
          }
        }
        return ''
      },
      // 根据当前路由解析侧边栏高亮用的 menuId（必须与 el-menu-item 的 index 一致）
      resolveMenuId (route) {
        if (route.meta && route.meta.menuId != null && route.meta.menuId !== '') {
          return route.meta.menuId + ''
        }
        const dynamic = this.dynamicMenuRoutes.find(item => item.name === route.name)
        if (dynamic && dynamic.meta && dynamic.meta.menuId != null) {
          return dynamic.meta.menuId + ''
        }
        const matched = this.dynamicMenuRoutes.find(item => {
          return item.path === route.path || item.path === route.path.replace(/^\//, '')
        })
        if (matched && matched.meta && matched.meta.menuId != null) {
          return matched.meta.menuId + ''
        }
        if (route.name === 'home') {
          return this.getFirstMenuId()
        }
        return ''
      },
      routeHandle (route) {
        if (route.meta.isTab) {
          var tab = this.mainTabs.filter(item => item.name === route.name)[0]
          if (!tab) {
            if (route.meta.isDynamic) {
              const dynamicRoute = this.dynamicMenuRoutes.filter(item => item.name === route.name)[0]
              if (!dynamicRoute) {
                return console.error('未能找到可用标签页!')
              }
              route = dynamicRoute
            }
            tab = {
              menuId: this.resolveMenuId(route) || route.name,
              name: route.name,
              title: route.meta.title,
              type: isURL(route.meta.iframeUrl) ? 'iframe' : 'module',
              iframeUrl: route.meta.iframeUrl || '',
              params: route.params,
              query: route.query
            }
            this.mainTabs = this.mainTabs.concat(tab)
          }
          this.menuActiveName = this.resolveMenuId(route) || (tab.menuId + '')
          this.mainTabsActiveName = tab.name
        } else if (route.name === 'home') {
          this.menuActiveName = this.getFirstMenuId()
        }
      }
    },
    mounted () {
      this.userSelect()
      this.syncMenuActive(this.menuActiveName)
    }
  }
</script>
