import Vue from 'vue'
import axios from 'axios'
import router from '@/router'
import qs from 'qs'
import merge from 'lodash/merge'
import {
  clearLoginInfo
} from '@/utils'
export const entryName = '推三返一商城';
const http = axios.create({
  timeout: 10000 * 30,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json; charset=utf-8'
  }
})

/**
 * 请求拦截
 */
http.interceptors.request.use(config => {
  config.headers['token'] = Vue.cookie.get('token') // 请求头带上token
  return config
}, error => {
  return Promise.reject(error)
})

/**
 * 响应拦截
 */
http.interceptors.response.use(response => {
  if (response.data && response.data.code === 401) { // 401, token失效
    clearLoginInfo()
    router.push({
      name: 'login'
    })
  }
  if (response.data && response.data.status === -102) { // 401, token失效
    clearLoginInfo()
    router.push({
      name: 'login'
    })
  }
  return response
}, error => {
  return Promise.reject(error)
})

function normalizePath (actionName) {
  if (!actionName) {
    return ''
  }
  return actionName.startsWith('/') ? actionName : '/' + actionName
}

/**
 * 拼接 API 地址
 * 开发环境 + 开启代理：/sqx_fast/xxx -> 代理到 config/api.js 中的 devBaseUrl
 * 生产环境：window.SITE_CONFIG.baseUrl + /xxx
 */
function resolveApiUrl (actionName, options = {}) {
  const {
    prefix = '/sqx_fast',
    configKey = 'baseUrl'
  } = options
  const path = normalizePath(actionName)
  if (process.env.NODE_ENV !== 'production' && process.env.OPEN_PROXY) {
    return prefix + path
  }
  const baseUrl = (window.SITE_CONFIG && window.SITE_CONFIG[configKey]) || prefix
  return baseUrl.replace(/\/$/, '') + path
}

/**
 * 主接口（sqx_fast）
 * @param {*} actionName 接口路径，如 /admin/login/xxx
 */
http.adornUrl = (actionName) => resolveApiUrl(actionName)
http.adornUrl2 = (actionName) => resolveApiUrl(actionName)
http.adornPtUrl = (actionName) => resolveApiUrl(actionName)

/**
 * 微信相关接口（wxapi）
 */
http.adornUrl3 = (actionName) => resolveApiUrl(actionName, {
  prefix: '/wxapi',
  configKey: 'wxApiUrl'
})

/**
 * get请求参数处理
 * @param {*} params 参数对象
 * @param {*} openDefultParams 是否开启默认参数?
 */
http.adornParams = (params = {}, openDefultParams = false) => {
  var defaults = {
    't': new Date().getTime()
  }
  return openDefultParams ? merge(defaults, params) : params
}

/**
 * post请求数据处理
 * @param {*} data 数据对象
 * @param {*} openDefultdata 是否开启默认数据?
 * @param {*} contentType 数据格式
 *  json: 'application/json; charset=utf-8'
 *  form: 'application/x-www-form-urlencoded; charset=utf-8'
 */
http.adornData = (data = {}, openDefultdata = false, contentType = 'json') => {
  var defaults = {
    't': new Date().getTime()
  }
  data = openDefultdata ? merge(defaults, data) : data
  return contentType === 'json' ? JSON.stringify(data) : qs.stringify(data)
}

export default http
