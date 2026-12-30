const API_BASE_URL = '/api'

export class ApiError extends Error {
    status: number

    constructor(message: string, status: number) {
        super(message)
        this.name = 'ApiError'
        this.status = status
    }
}

export async function apiRequest<T>(
    endpoint: string,
    options: RequestInit = {},
    authorization?: string,
): Promise<T> {
    const headers = new Headers(options.headers)

    if (authorization) {
        headers.set('Authorization', authorization)
    }

    if (options.body && !headers.has('Content-Type')) {
        headers.set('Content-Type', 'application/json')
    }

    headers.set('Accept', 'application/json')

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...options,
        headers,
    })

    if (!response.ok) {
        let message = `Request failed (${response.status})`

        try {
            const errorBody = await response.json()
            message = errorBody.error || errorBody.message || message
        } catch {
            // Keep the default message if the response has no JSON body.
        }

        throw new ApiError(message, response.status)
    }

    if (response.status === 204) {
        return undefined as T
    }

    return response.json() as Promise<T>
}