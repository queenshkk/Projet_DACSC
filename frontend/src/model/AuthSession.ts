import { ref } from 'vue'

export const token = ref<string>(
    sessionStorage.getItem('token') || ''
)

export function saveToken(value: string) {
    token.value = value
    sessionStorage.setItem('token', value)
}

export function clearToken() {
    token.value = ''
    sessionStorage.removeItem('token')
}