import { apiRequest } from './api'
import type {CheckoutRequest, CheckoutResponse,} from '../types/cart'

export async function submitCheckout(
    request: CheckoutRequest,
    authorization: string,
): Promise<CheckoutResponse> {
    return apiRequest<CheckoutResponse>(
        '/orders/checkout',
        {
            method: 'POST',
            body: JSON.stringify(request),
        },
        authorization,
    )
}