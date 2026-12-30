export interface Product {
    productId: number
    sku: string
    productName: string
    description: string | null
    price: number
    quantity: number
    productStatus: string
    vendorId: number
}