<template>
  <div
    class="site-wrapper site-wrapper--nf"
    :class="{ 'site-sidebar--fold': sidebarFold }"
    v-loading.fullscreen.lock="loading"
    element-loading-text="拼命加载中">
    <template v-if="!loading">
      <main-navbar />
      <main-sidebar />
      <div
        class="site-content__wrapper site-wrapper--nf__content"
        :style="{ 'min-height': documentClientHeight + 'px' }">
        <main-content v-if="!$store.state.common.contentIsNeedRefresh" />
      </div>
    </template>
  </div>
</template>

<script>
  import MainNavbar from './main-navbar'
  import MainSidebar from './main-sidebar'
  import MainContent from './main-content'
  export default {
    provide () {
      return {
        // 刷新
        refresh () {
          this.$store.commit('common/updateContentIsNeedRefresh', true)
          this.$nextTick(() => {
            this.$store.commit('common/updateContentIsNeedRefresh', false)
          })
        }
      }
    },
    data () {
      return {
        loading: true
      }
    },
    components: {
      MainNavbar,
      MainSidebar,
      MainContent
    },
    computed: {
      documentClientHeight: {
        get () { return this.$store.state.common.documentClientHeight },
        set (val) { this.$store.commit('common/updateDocumentClientHeight', val) }
      },
      sidebarFold: {
        get () { return this.$store.state.common.sidebarFold }
      },
      userId: {
        get () { return this.$store.state.user.id },
        set (val) { this.$store.commit('user/updateId', val) }
      },
      userName: {
        get () { return this.$store.state.user.name },
        set (val) { this.$store.commit('user/updateName', val) }
      }
    },
    created () {
      this.getUserInfo()
    },
    mounted () {
      this.resetDocumentClientHeight()
    },
    methods: {
      // 重置窗口可视高度
      resetDocumentClientHeight () {
        this.documentClientHeight = document.documentElement['clientHeight']
        window.onresize = () => {
          this.documentClientHeight = document.documentElement['clientHeight']
        }
      },
      // 获取当前管理员信息
      getUserInfo () {
		  let userId = this.$cookie.get('userId')
        this.$http({
          url: this.$http.adornUrl2(`/admin/${userId}`),
          method: 'get',
          params: this.$http.adornParams()
        }).then(({data}) => {
          if (data && data.status === 0) {
            this.loading = false
						let returnData = data.data;
            this.userId = returnData.id
            this.userName = returnData.userName
          }else{
			this.$router.replace({ name: 'login' })  
		  }
		    
        })
      }
    }
  }
</script>

<style lang="scss">
@import '@/assets/scss/_nf-scaffold-tokens.scss';

/* 主布局 Shell · yanglao-admin-v1 · Brand #FE580D */
.site-wrapper--nf {
  min-height: 100vh;
  overflow-x: hidden;
  background: $nf-page-bg;

  .site-content__wrapper,
  &__content {
    position: relative;
    padding-top: 56px;
    margin-left: 230px;
    background: $nf-page-bg;
    transition: margin-left 0.3s ease;
    box-sizing: border-box;
  }

  &.site-sidebar--fold {
    .site-content__wrapper,
    .site-wrapper--nf__content {
      margin-left: 64px;
    }
  }

  .el-loading-mask {
    background-color: rgba(244, 246, 250, 0.85);
  }

  .el-loading-spinner .path {
    stroke: $nf-brand;
  }

  .el-loading-spinner .el-loading-text,
  .el-loading-text {
    color: $nf-brand;
    font-size: 14px;
    letter-spacing: 0.5px;
  }
}
</style>
