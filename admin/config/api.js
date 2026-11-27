'use strict'

/**
 * 管理端 API 域名配置（唯一维护入口）
 *
 * 线上：https://tsfyadmin.xianmaxiong.com/sqx_fast + 接口路径
 * 本地：http://192.168.0.114:8416/sqx_fast + 接口路径
 *
 * 本地开发时 webpack devServer 会将 /sqx_fast 代理到 devBaseUrl。
 * 生产构建后直接使用 prodBaseUrl（见 static/config/index-prod.js）。
 */
module.exports = {
  prodBaseUrl: 'https://tsfyadmin.xianmaxiong.com/sqx_fast',
  prodWxApiUrl: 'https://tsfyadmin.xianmaxiong.com/wxapi',

  devBaseUrl: 'http://192.168.0.109:8316/sqx_fast',
  devWxApiUrl: 'http://192.168.0.109:8316/wxapi'
}
