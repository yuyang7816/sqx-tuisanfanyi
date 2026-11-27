/**
 * 生产环境
 */
;(function () {
  window.SITE_CONFIG = {};

  // api接口请求地址（与 config/api.js 中 prodBaseUrl 保持一致）
  window.SITE_CONFIG['baseUrl'] = 'https://tsfyadmin.xianmaxiong.com/sqx_fast';
  window.SITE_CONFIG['wxApiUrl'] = 'https://tsfyadmin.xianmaxiong.com/wxapi';

  // cdn地址 = 域名 + 版本号
  window.SITE_CONFIG['domain']  = './'; // 域名
  window.SITE_CONFIG['version'] = '';   // 版本号(年月日时分)
  window.SITE_CONFIG['cdnUrl']  = window.SITE_CONFIG.domain + window.SITE_CONFIG.version;
})();
