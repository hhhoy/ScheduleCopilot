import request from '@/utils/request'

export interface RegisterParams {
  username: string
  email: string
  password: string
}

export interface RegisterResult {
  userId: number
}

export interface LoginParams {
  username: string
  password: string
}

export interface LoginResult {
  token: string
  userId: number
  username: string
  email: string
}

export const authApi = {
  register: (data: RegisterParams) =>
    request.post<any, RegisterResult>('/auth/register', data),

  login: (data: LoginParams) =>
    request.post<any, LoginResult>('/auth/login', data),
}
