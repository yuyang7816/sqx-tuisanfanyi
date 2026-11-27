<template>
  <div class="nf-page vuemchat-page">
    <!-- hero：badge + 标题 + 说明 + 底 Brand 细条 -->
    <div class="nf-page-hero vuemchat-hero">
      <span class="vuemchat-hero__badge">聊天室</span>
      <h2 class="vuemchat-hero__title">客服聊天</h2>
      <p class="vuemchat-hero__desc">查看与管理用户会话，支持文字、图片消息发送，可跳转用户详情与订单详情</p>
    </div>

    <!-- 筛选白卡 -->
    <div class="nf-filter-card vuemchat-filter">
      <div class="vuemchat-filter__head">筛选条件</div>
      <div class="vuemchat-filter__body">
        <div class="vuemchat-filter__fields">
          <div class="vuemchat-filter__item">
            <span class="vuemchat-filter__label">联系人</span>
            <el-input
              class="vuemchat-filter__input"
              placeholder="搜索联系人"
              suffix-icon="el-icon-search"
              v-model="userName"
              clearable
              @change="changeSearch"
              @input="searchChange"
            ></el-input>
          </div>
        </div>
      </div>
    </div>

    <!-- 聊天内容白卡 -->
    <div class="nf-table-card vuemchat-panel">
      <div class="whole-wrapper">
        <!-- 左边的聊天列表 -->
        <div class="left_whole_wrapper">
          <div class="left_wrapper" style="overflow-y: auto" v-if="chatList">
            <div
              class="left-item"
              style="position: relative; cursor: pointer"
              v-bind:class="{ active: index == current }"
              v-for="(item, index) in chatList"
              :key="index"
              @click="clickItem(item, index)"
            >
              <div class="left-item-left">
                <div
                  class="left-item-head"
                  v-if="item.userHead == null || item.userHead == ''"
                >
                  <img src="~@/assets/img/head.png" />
                </div>
                <div class="left-item-head" v-else><img :src="item.userHead" /></div>
                <div class="left-item-info">
                  <div class="left-item-info_title">{{ item.userName }}</div>
                  <div class="left-item-info_content">{{ item.content }}</div>
                </div>
              </div>
              <div class="left-item-time">
                <div class="left-item-time-time" v-if="item.contentTime == null"></div>
                <div class="left-item-time-time" v-else>
                  {{ item.contentTime.substring(11, 16) }}
                </div>
                <div
                  class="left-item-time-number"
                  style="position: absolute; left: 59px; top: 8px"
                  v-if="item.storeCount"
                >
                  {{ item.storeCount }}
                </div>
                <div
                  class=""
                  @click.stop="deletes(item)"
                  style="position: relative; top: 6px"
                  v-if="isAuth('vueMchat:delete')"
                >
                  <img src="~@/assets/img/delete.png" alt="" width="25" height="25" />
                </div>
              </div>
            </div>
          </div>
        </div>
        <!-- 中间的对话-->
        <div class="center_whole_wrapper">
          <div class="center_wrapper">
            <!-- 上面的表头 -->
            <div class="center_wrapper_top">
              <div class="center_wrapper_top_name">{{ name }}</div>
              <el-button
                v-if="name"
                size="mini"
                type="primary"
                class="vuemchat-detail-btn"
                @click="updates(userId)"
                >用户详情
              </el-button>
            </div>
            <!-- 中间的聊天框，尝试模拟数据 -->
            <div
              class="center_wrapper_center"
              id="ele"
              style="overflow-y: auto"
              ref="dialogue_box"
            >
              <div
                v-for="(item, index) in dialogueList"
                :key="index"
                :class="
                  item.sendType == '1'
                    ? center_wrapper_center_item
                    : center_wrapper_center_item_reserve
                "
              >
                <div class="left-item-head">
                  <img v-if="item.sendType == '1' && userHead !== null" :src="userHead" />
                  <img
                    v-else-if="item.sendType == '1' && userHead == null"
                    src="~@/assets/img/head.png"
                  />
                  <img v-else src="~@/assets/img/avatar.png" />
                </div>
                <!-- 文字 -->
                <div class="center-item-info_wrapper" v-if="item.type == 1">
                  <div class="center-item-tip">
                    <div class="center-item-info">
                      {{ item.content }}
                    </div>
                  </div>
                  <div class="center-item-time">{{ item.createTime }}</div>
                </div>
                <!-- 图片 -->
                <div class="center-item-info_wrapper" v-if="item.type == 2">
                  <div class="center-item-tip">
                    <div>
                      <el-popover placement="top-start" title="" trigger="hover">
                        <img
                          style="width: 100px; height: 100px"
                          :src="item.content"
                          alt=""
                          slot="reference"
                        />
                        <img
                          style="width: 300px; height: 300px"
                          :src="item.content"
                          alt=""
                        />
                      </el-popover>
                    </div>
                  </div>
                  <div class="center-item-time">{{ item.createTime }}</div>
                </div>
                <!-- 订单 -->
                <div class="center-item-info_wrapper" v-if="item.type == 3">
                  <div
                    class="center-item-tip"
                    style="
                      background-color: #fff;
                      cursor: pointer;
                      padding: 10px;
                      border-radius: 4px;
                    "
                  >
                    <div class="" @click="orderDetails(item.content.split(',')[2])">
                      <div style="display: flex">
                        <img
                          :src="item.content.split(',')[0]"
                          alt=""
                          width="40"
                          height="40"
                        />
                        <div
                          style="
                            width: 145px;
                            font-size: 13px;
                            line-height: 20px;
                            margin-left: 5px;
                            overflow: hidden;
                            text-overflow: ellipsis;
                            display: -webkit-box;
                            -webkit-line-clamp: 2;
                            -webkit-box-orient: vertical;
                          "
                        >
                          {{ item.content.split(",")[1] }}
                        </div>
                      </div>
                      <p class="hoverp" style="font-size: 13px; color: #999999">
                        订单编号: {{ item.content.split(",")[3] }}
                      </p>
                      <p style="font-size: 13px; color: #999999">
                        创建时间:{{ item.content.split(",")[4] }}
                      </p>
                    </div>
                  </div>
                  <div class="center-item-time">{{ item.createTime }}</div>
                </div>
                <!-- 商品 -->
                <div class="center-item-info_wrapper" v-if="item.type == 4">
                  <div
                    class="center-item-tip"
                    style="background-color: #fff; padding: 10px; border-radius: 4px"
                  >
                    <div class="">
                      <img
                        :src="item.content.split(',')[0]"
                        alt=""
                        width="160"
                        height="120"
                      />
                      <p style="width: 160px; line-height: 20px; margin-bottom: 0">
                        {{ item.content.split(",")[1] }}
                      </p>
                      <p style="color: #f56c6c; margin-bottom: 0">
                        ¥{{ item.content.split(",")[2] }}
                      </p>
                    </div>
                  </div>
                  <div class="center-item-time">{{ item.createTime }}</div>
                </div>
              </div>
            </div>
            <!-- 下面的输入框，发送 -->
            <div class="center_wrapper_right">
              <div class="icon-list">
                <div class="icon-item">
                  <el-upload
                    class="avatar-uploader"
                    v-model="coverImg"
                    :action="$http.adornUrl2('/alioss/upload')"
                    :show-file-list="false"
                    :on-success="handleAvatarSuccess"
                  >
                    <div class="icon-item" title="发送文件">
                      <img class="icon-item-img" src="~@/assets/img/wenjian.png" />
                    </div>
                  </el-upload>
                </div>
              </div>
              <el-input
                type="textarea"
                id="textarea"
                :rows="2"
                placeholder="请输入内容"
                v-model="content"
                @keyup.enter.native="sendTextarea(1)"
              ></el-input>
              <el-button
                type="primary"
                class="vuemchat-send-btn"
                v-if="content"
                @click="sendTextarea(1)"
                >发送</el-button
              >
              <el-button
                type="primary"
                class="vuemchat-send-btn"
                v-else
                disabled
                @click="sendTextarea(1)"
                >发送</el-button
              >
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      chatList: [],
      page: 1,
      size: 5,
      storeId: 0,
      targetId: "",
      userName: "",
      userId: "",
      chatId: "",
      type: "",
      current: 0,
      coverImg: "",
      sendType: "2",
      // 表情包列表
      faceList: [],
      // 发送文字
      content: "",
      // 模拟对话
      name: "",
      userHead: "",
      numlist: {},
      info: {
        stockDate: this.getNowTime(), //日期
      },
      emojiShow: false,
      dialogueInfo: {},
      dialogueList: [],
      loadText: "加载中...",
      pageNum: 1,
      loadText1: "加载中...",
      pageNum1: 1,
      center_wrapper_center_item: "center_wrapper_center_item",
      center_wrapper_center_item_reserve: "center_wrapper_center_item_reserve",
    };
  },
  created() {
    this.loadEmojis();
  },
  watch: {
    $route: function (to, from) {
      if (to.name == "vueMchat") {
        let ele = document.getElementById("ele");
        this.$nextTick(() => {
          ele.scrollTop = ele.scrollHeight;
        });
      }
    },
  },
  activated() {
    let { userId, userName } = this.$route.query;
    if (userId && userName) {
      this.userName = userName;
      this.current = 0;
    }else{
         this.userName = "";
    }

    this.dataSelect();
    this.initWebSocket();
  },
  methods: {
    initWebSocket() {
		
		const domain = window.location.hostname;
		this.websock = new WebSocket(
			"wss://"+domain+"/wss/websocket/0");
		
		
		
      // this.websock = new WebSocket("wss://hzpadmin.xianmaxiong.com/wss/websocket/0"); //这个连接ws://固定，后面的根据自己的IP和端口进行改变，我设置监听的就是8081
      this.websock.onmessage = this.websocketonmessage;
      this.websock.onerror = this.websocketonerror;
      this.websock.onopen = this.websocketonopen;
      this.websock.onclose = this.websocketclose;
    },
    websocketonopen() {
      // 连接建立之后执行send方法发送数据，这个和自己的后端沟通好需要传什么数据，我的是要进行token验证
      console.log("WebSocket连接成功");
    },
    websocketonerror() {
      //连接错误
      console.log("WebSocket连接失败");
    },
    websocketonmessage(e) {
      // 数据接收
      let msg = JSON.parse(e.data);
      this.dialogueList.push(msg);
      console.log(msg);

      let ele = document.getElementById("ele");
      this.dataSelect();
      this.$nextTick(() => {
        ele.scrollTop = ele.scrollHeight;
      });
    },
    websocketclose(e) {
      // 关闭连接
      console.log("已关闭连接", e);
    },
    //加载表情，存放到表情列表中
    loadEmojis() {
      const appData = require("@/assets/img/emojis.json");
      for (let i in appData) {
        this.faceList.push(appData[i].char);
      }
    },
    //处理默认选中当前日期
    getNowTime() {
      var now = new Date();
      var year = now.getFullYear(); //得到年份
      var month = now.getMonth(); //得到月份
      var date = now.getDate(); //得到日期
      var hour = now.getHours();
      var minute = now.getMinutes();
      var second = now.getSeconds();
      month = month + 1;
      month = month.toString().padStart(2, "0");
      date = date.toString().padStart(2, "0");
      var defaultDate = `${year}-${month}-${date} ${hour}:${minute}:${second}`;
      return defaultDate;
      this.$set(this.info, "stockDate", defaultDate);
    },
    // 详情跳转
    updates(userId) {
      this.$router.push({ path: "/userDetail", query: { userId: userId } });
    },
    // 订单详情跳转
    orderDetails(id) {
      this.$router.push({ path: "/orderDetails", query: { id: id } });
    },
    // 获取用户点击之后的标签 ，存放到输入框内
    getEmo(index) {
      var textArea = document.getElementById("textarea");
      function changeSelectedText(obj, str) {
        if (window.getSelection) {
          // 非IE浏览器
          textArea.setRangeText(str);
          // 在未选中文本的情况下，重新设置光标位置
          textArea.selectionStart += str.length;
          textArea.focus();
        } else if (document.selection) {
          // IE浏览器
          obj.focus();
          var sel = document.selection.createRange();
          sel.text = str;
        }
      }
      changeSelectedText(textArea, this.faceList[index]);
      this.description = textArea.value; // 要同步data中的数据
      // console.log(this.faceList[index]);
      this.emojiShow = false;
      return;
    },
    changeSearch(e){
        if(!e){
            this.userName = ""
            this.dataSelect();
        }
    },
    searchChange() {
      this.dataSelect();
    },
    // 点击聊天列表的某一项
    clickItem(item, index) {
      this.current = index;
      this.userId = item.userId;
      this.name = item.userName;
      this.userHead = item.userHead;
      this.chatId = item.chatId;
	  this.chatList[index].storeCount = 0
      this.clickItem2();
      this.initWebSocket();
    },
    clickItem2() {
      this.$http({
        url: this.$http.adornUrl2("/chatContent/storeList"),
        method: "get",
        params: this.$http.adornParams({
          chatId: this.chatId,
        }),
      }).then(({ data }) => {
        let returnData = data.data;
        this.dialogueList = returnData;
        let ele = document.getElementById("ele");
        this.$nextTick(() => {
          ele.scrollTop = ele.scrollHeight;
        });
      });
    },
    // 点击发送
    sendTextarea(type) {
      let data = {
        content: this.content,
        type: type,
        createTime: this.info.stockDate,
        sendType: this.sendType,
        userId: this.userId,
        storeId: this.storeId,
        chatId: this.chatId,
      };
      this.numlist = data;
      data = JSON.stringify(data);
      this.websock.send(data);
      this.content = "";
      this.dialogueList.push(this.numlist);
      let ele = document.getElementById("ele");
      this.$nextTick(() => {
        ele.scrollTop = ele.scrollHeight;
      });
      this.initWebSocket();
      // this.clickItem2()
    },
    //删除会话
    deletes(item) {
      this.$confirm(`确定删除聊天记录，删除后不能恢复?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          this.$http({
            url: this.$http.adornUrl2(`/chat/delete/?id=${item.chatId}`),
            method: "get",
            params: this.$http.adornParams({}),
          }).then(({ data }) => {
            this.$message({
              message: "删除成功",
              type: "success",
              duration: 1500,
              onClose: () => {
                this.dataSelect();
              },
            });
          });
        })
        .catch(() => {});
    },
    // 上传成功
    handleAvatarSuccess(file, fileList) {
      this.coverImg = file.data;
      this.content = this.coverImg;
      this.sendTextarea(2);
    },
    // 获取左边实时聊天用户列表
    dataSelect() {
      this.tableDataLoading = true;

      this.$http({
        url: this.$http.adornUrl2("/chat/list"),
        method: "get",
        params: this.$http.adornParams({
          userName: this.userName,
          storeId: this.storeId,
        }),
      }).then(({ data }) => {
        this.tableDataLoading = false;
        let returnData = data.data;
        this.chatList = returnData;

        this.clickItem(this.chatList[this.current], this.current);
      });
    },
  },
  mounted() {
    // this.timer = window.setInterval(() => {
    // 	setTimeout(() => {
    // 	},0)
    // },2000)
  },
  destroyed() {
    window.clearInterval(this.timer);
    if (this.websock) {
      this.websock.close(); // 页面销毁后断开websocket连接
    }
  },
};
</script>
<style scoped>
.vuemchat-page {
  padding: 0;
}

.vuemchat-hero__badge {
  display: inline-block;
  padding: 2px 10px;
  font-size: 12px;
  color: #FE580D;
  background: #FFF1E8;
  border-radius: 4px;
  margin-bottom: 8px;
}

.vuemchat-hero__title {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 600;
  color: #1a2433;
  line-height: 1.3;
}

.vuemchat-hero__desc {
  margin: 0;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

.vuemchat-filter__head {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.vuemchat-filter__body {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 12px;
}

.vuemchat-filter__fields {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.vuemchat-filter__item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.vuemchat-filter__label {
  flex-shrink: 0;
  font-size: 13px;
  color: #606266;
  white-space: nowrap;
}

.vuemchat-filter__input {
  width: 220px;
}

.vuemchat-panel {
  margin-bottom: 0;
  padding: 0;
  overflow: hidden;
}

.whole-wrapper {
  display: flex;
  background: #fff;
  min-height: 560px;
  height: calc(100vh - 320px);
  max-height: 720px;
  position: relative;
}

/* 左边部分 */
.left_whole_wrapper {
  display: flex;
  flex-direction: column;
  width: 280px;
  flex-shrink: 0;
  border-right: 1px solid #e8eaed;
}

.left_wrapper {
  flex: 1;
  background-color: #f7f8fa;
}

.left-item {
  display: flex;
  justify-content: space-between;
  padding: 14px 16px;
  background-color: #ffffff;
  border-bottom: 1px solid #e8eaed;
  transition: background 0.2s;
}

.left-item:hover {
  background-color: #f7f8fa;
}

.left-item.active {
  position: relative;
  background-color: #FFF1E8;
}

.left-item.active::before {
  content: "";
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: #FE580D;
}

.left-item-left {
  display: flex;
  min-width: 0;
}

.left-item-head > img {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  object-fit: cover;
}

.left-item-info {
  margin-left: 12px;
  max-width: 135px;
  display: flex;
  flex-direction: column;
  justify-content: space-around;
}

.left-item-info_title {
  font-size: 14px;
  font-weight: 500;
  text-align: left;
  color: #1a2433;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.left-item-info_content {
  font-size: 13px;
  text-align: left;
  color: #909399;
  margin-top: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.left-item-time {
  display: flex;
  flex-direction: column;
  text-align: right;
  align-items: flex-end;
  flex-shrink: 0;
}

.left-item-time-time {
  font-size: 12px;
  text-align: right;
  color: #909399;
}

.left-item-time-number {
  width: 20px;
  height: 20px;
  line-height: 20px;
  border-radius: 50%;
  background: #f56c6c;
  color: #ffffff;
  text-align: center;
  font-size: 12px;
  margin-top: 5px;
}

/* 中间部分 */
.center_whole_wrapper {
  flex: 1;
  background: #f4f6fa;
  min-width: 0;
}

.center_wrapper {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.center_wrapper_top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: #ffffff;
  border-bottom: 1px solid #e8eaed;
  flex-shrink: 0;
}

.center_wrapper_top_name {
  font-size: 16px;
  font-weight: 600;
  text-align: left;
  color: #1a2433;
}

.vuemchat-detail-btn {
  flex-shrink: 0;
}

.center_wrapper_center {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  background: #f4f6fa;
}

.center_wrapper_center_item {
  display: flex;
  margin-bottom: 24px;
}

.center_wrapper_right {
  flex-shrink: 0;
  background-color: #ffffff;
  padding: 12px 16px 56px;
  position: relative;
  border-top: 1px solid #e8eaed;
}

.center-item-info_wrapper {
  margin: 0px 12px;
}

.center-item-tip {
  display: flex;
  align-items: center;
}

.center_wrapper_center_item .center-item-info {
  background: #ffffff;
  border-radius: 6px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.center_wrapper_center_item_reserve .center-item-info {
  background: #FFF1E8;
  border-radius: 6px;
}

.center-item-info {
  max-width: 336px;
  font-size: 14px;
  text-align: left;
  color: #303133;
  line-height: 22px;
  padding: 12px 14px;
}

.center-item-time {
  font-size: 12px;
  text-align: left;
  color: #909399;
  line-height: 22px;
  margin-top: 8px;
}

/* 反向样式 */
.center_wrapper_center_item_reserve {
  display: flex;
  flex-direction: row-reverse;
  margin-bottom: 24px;
}

.center_wrapper_center_item_reserve .center-item-time {
  text-align: right;
}

.center_wrapper_center_item_reserve .center-item-tip {
  display: flex;
  flex-direction: row-reverse;
  align-items: center;
}

.center-item-info {
  word-wrap: break-word;
  word-break: break-all;
}

.icon-list {
  display: flex;
  margin-bottom: 8px;
}

.icon-list > div:not(:first-child) {
  margin-left: 15px;
}

.icon-item-img {
  width: 22px;
  cursor: pointer;
}

.vuemchat-send-btn {
  width: 88px;
  height: 36px;
  position: absolute;
  bottom: 12px;
  right: 16px;
  font-size: 13px;
}

.whole-wrapper ::v-deep .el-input__inner {
  border-radius: 6px;
  border-color: #e8eaed;
}

.whole-wrapper ::v-deep .el-textarea__inner {
  min-height: 72px;
  resize: none;
  border: none;
  background: #ffffff;
  padding: 4px 0;
}

.center_wrapper_center_item_reserve,
.center_wrapper_center_item {
  position: relative;
}

.center_wrapper_center_item_reserve .center-item-info::after {
  content: "";
  position: absolute;
  right: 55px;
  top: 12px;
  width: 0;
  height: 0;
  border: 5px solid #FFF1E8;
  border-top-color: transparent;
  border-right-color: transparent;
  border-bottom-color: transparent;
}

.center_wrapper_center_item .center-item-info::after {
  content: "";
  position: absolute;
  left: 55px;
  top: 12px;
  width: 0;
  height: 0;
  border: 5px solid #ffffff;
  border-top-color: transparent;
  border-left-color: transparent;
  border-bottom-color: transparent;
}

@media (max-width: 768px) {
  .whole-wrapper {
    flex-direction: column;
    height: auto;
    min-height: 480px;
  }

  .left_whole_wrapper {
    width: 100%;
    max-height: 240px;
    border-right: none;
    border-bottom: 1px solid #e8eaed;
  }

  .vuemchat-filter__item {
    flex-direction: column;
    align-items: flex-start;
  }

  .vuemchat-filter__input {
    width: 100%;
  }
}
</style>
<style lang="scss">
/* el-popover是和app同级的，所以scoped的局部属性设置了无效 */
/* 需要设置全局style */
.el-popover {
  height: 200px;
  width: 400px;
  overflow: scroll;
  overflow-x: auto;
  font-size: 20px;
}
</style>
