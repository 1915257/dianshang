/**
 * 异步请求工具封装
 * 基于 axios 封装统一的请求处理
 */

import axios, { AxiosRequestConfig, AxiosResponse, AxiosError } from 'axios'

// 配置接口
interface RequestConfig extends AxiosRequestConfig {
  // 是否显示loading
  showLoading?: boolean
  // 是否自动携带token
  withToken?: boolean
}

// 响应数据接口
interface ResponseData<T = any> {
  code: number
  message: string
  data: T
  pageInfo?: {
    pageNum: number
    pageSize: number
    total: number
    pages: number
  }
}

// 创建axios实例
const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
  (config: any) => {
    // 从localStorage获取token
    const token = localStorage.getItem('token')
    
    // 如果配置了需要token，则自动添加
    if (token && config.withToken !== false) {
      config.headers.Authorization = `Bearer ${token}`
    }
    
    console.log(`🚀 [Request] ${config.method?.toUpperCase()} ${config.url}`, {
      params: config.params,
      data: config.data
    })
    
    return config
  },
  (error: AxiosError) => {
    console.error('❌ [Request Error]', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response: AxiosResponse<ResponseData>) => {
    console.log(`✅ [Response] ${response.config.url}`, response.data)
    
    // 根据code判断业务是否成功
    if (response.data.code !== 200) {
      return Promise.reject({
        code: response.data.code,
        message: response.data.message,
        data: response.data.data
      })
    }
    
    return response.data
  },
  (error: AxiosError<ResponseData>) => {
    console.error('❌ [Response Error]', error.response?.data || error.message)
    
    if (error.response) {
      const { status, data } = error.response
      
      // 401未授权
      if (status === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        window.location.href = '/login'
      }
      
      return Promise.reject({
        code: data?.code || status,
        message: data?.message || '请求失败',
        data: data?.data
      })
    }
    
    // 网络错误
    if (error.code === 'ECONNABORTED') {
      return Promise.reject({
        code: -1,
        message: '请求超时，请稍后重试'
      })
    }
    
    return Promise.reject({
      code: -1,
      message: error.message || '网络错误'
    })
  }
)

/**
 * GET请求
 */
export function get<T = any>(
  url: string,
  params?: any,
  config?: RequestConfig
): Promise<ResponseData<T>> {
  return request.get(url, { params, ...config })
}

/**
 * POST请求
 */
export function post<T = any>(
  url: string,
  data?: any,
  config?: RequestConfig
): Promise<ResponseData<T>> {
  return request.post(url, data, config)
}

/**
 * PUT请求
 */
export function put<T = any>(
  url: string,
  data?: any,
  config?: RequestConfig
): Promise<ResponseData<T>> {
  return request.put(url, data, config)
}

/**
 * DELETE请求
 */
export function del<T = any>(
  url: string,
  params?: any,
  config?: RequestConfig
): Promise<ResponseData<T>> {
  return request.delete(url, { params, ...config })
}

export default request
