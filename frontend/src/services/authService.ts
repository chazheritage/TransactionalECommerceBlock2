import { apiRequest } from './api'

export interface AuthResponse {
    message: string
    username: string
    customerId: number | null
}

export function createAuthorizationHeader(
    username: string,
    password: string,
): string {
    return `Basic ${btoa(`${username}:${password}`)}`
}

export async function authenticate(
    authorization: string,
): Promise<AuthResponse> {
    return apiRequest<AuthResponse>(
        '/auth/me',
        { method: 'GET' },
        authorization,
    )
}