export interface Product {
  id: number
  name: string
  description: string
  price: number
  stock: number
  emoji?: string
  category?: string
  imageUrl?: string
}

export interface CartItem extends Product {
  quantity: number
}

// 分页信息
export interface PageInfo {
  pageNum: number
  pageSize: number
  total: number
  pages: number
}

// 商品查询参数
export interface ProductQuery {
  pageNum?: number
  pageSize?: number
  category?: string
  keyword?: string
}