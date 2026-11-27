/**
 * 开发环境
 * 本地 npm run dev 时走 webpack 代理（/sqx_fast -> config/api.js 中的 devBaseUrl）
 * 关闭代理时可直连下方 baseUrl
 */
;(function () {
  window.SITE_CONFIG = {};

  // api接口请求地址（与 config/api.js 中 devBaseUrl 保持一致）
  window.SITE_CONFIG['baseUrl'] = 'http://192.168.0.114:8416/sqx_fast';
  window.SITE_CONFIG['wxApiUrl'] = 'http://192.168.0.114:8416/wxapi';

  // cdn地址 = 域名 + 版本号
  window.SITE_CONFIG['domain']  = './'; // 域名
  window.SITE_CONFIG['version'] = '';   // 版本号(年月日时分)
  window.SITE_CONFIG['cdnUrl']  = window.SITE_CONFIG.domain + window.SITE_CONFIG.version;
})();
