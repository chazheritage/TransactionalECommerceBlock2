import type { Product } from './product'

export interface CartItem {
    product: Product
    quantity: number
}

export type PaymentMethod = 'CREDIT_CARD' | 'BANK_TRANSFER'

export interface CheckoutResponse {
    orderId: number
    orderStatus: string
    subtotal: number
    gstAmount: number
    qstAmount: number
    tax: number
    total: number
    paymentStatus: string
    transactionReference: string
}

export interface CheckoutRequest {
    customerId: number
    paymentMethod: PaymentMethod
    items: {
        productId: number
        quantity: number
    }[]
}