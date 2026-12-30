import { apiRequest } from './api'
import type { Product } from '../types/product'

export async function getProducts(
    authorization: string,
): Promise<Product[]> {
    return apiRequest<Product[]>(
        '/products',
        { method: 'GET' },
        authorization,
    )
}

export async function getProduct(
    productId: number,
    authorization: string,
): Promise<Product> {
    return apiRequest<Product>(
        `/products/${productId}`,
        { method: 'GET' },
        authorization,
    )
}