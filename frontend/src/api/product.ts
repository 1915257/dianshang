/**
 * 商品API接口模块
 */

import { get, post } from '../utils/request'

// 商品类型定义
export interface ProductItem {
  id: number
  name: string
  description?: string
  price: number
  stock: number
  category?: string
  imageUrl?: string
  emoji?: string
  createdAt?: string
  updatedAt?: string
}

// 商品列表查询参数
export interface ProductQueryParams {
  pageNum?: number
  pageSize?: number
  category?: string
  keyword?: string
}

// 分页响应数据
export interface PageInfo {
  pageNum: number
  pageSize: number
  total: number
  pages: number
}

// 商品列表响应
export interface ProductListResponse {
  list: ProductItem[]
  pageInfo: PageInfo
}

/**
 * 获取商品列表（分页）
 */
export function getProductList(params: ProductQueryParams) {
  console.log(`📡 [API] 获取商品列表，请求参数:`, params)
  return get<ProductItem[]>('/products/query', params)
}

/**
 * 搜索商品
 */
export function searchProducts(keyword: string, pageNum = 1, pageSize = 10) {
  console.log(`📡 [API] 搜索商品，关键词: ${keyword}，页码: ${pageNum}`)
  return get<ProductItem[]>('/products/query/search', { keyword, pageNum, pageSize })
}

/**
 * 按分类查询商品
 */
export function getProductsByCategory(category: string, pageNum = 1, pageSize = 10) {
  console.log(`📡 [API] 按分类查询，分类: ${category}，页码: ${pageNum}`)
  return get<ProductItem[]>('/products/query/category', { category, pageNum, pageSize })
}

/**
 * 获取商品详情
 */
export function getProductDetail(id: number) {
  console.log(`📡 [API] 获取商品详情，ID: ${id}`)
  return get<ProductItem>(`/products/query/${id}`)
}

/**
 * 添加商品
 */
export function addProduct(data: Partial<ProductItem>) {
  console.log(`📡 [API] 添加商品:`, data)
  return post<ProductItem>('/products/add', data)
}
