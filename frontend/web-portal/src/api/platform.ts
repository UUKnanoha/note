import { request } from "./http";

export type ApiResponse<T> = {
  success: boolean;
  message: string;
  data: T;
};

export type AuthTokens = {
  userId: number;
  username: string;
  role: string;
  accessToken: string;
  refreshToken: string;
  accessTokenExpiresInSeconds: number;
};

export type TwoFactorSend = {
  message: string;
  devCode: string | null;
  expiresInSeconds: number;
};

export type RegisterPayload = {
  username: string;
  email: string;
  phone?: string;
  password: string;
};

export type LoginPayload = {
  username: string;
  password: string;
};

export type RefreshPayload = {
  refreshToken: string;
};

export type Verify2faPayload = {
  code: string;
};

export type LogoutPayload = {
  refreshToken: string;
};

function authHeaders(accessToken?: string): Record<string, string> {
  if (!accessToken) {
    return {};
  }
  return { Authorization: `Bearer ${accessToken}` };
}

export function register(payload: RegisterPayload) {
  return request<ApiResponse<AuthTokens>>("/api/auth/register", "POST", { body: payload });
}

export function login(payload: LoginPayload) {
  return request<ApiResponse<AuthTokens>>("/api/auth/login", "POST", { body: payload });
}

export function refresh(payload: RefreshPayload) {
  return request<ApiResponse<AuthTokens>>("/api/auth/refresh", "POST", { body: payload });
}

export function logout(payload: LogoutPayload) {
  return request<ApiResponse<null>>("/api/auth/logout", "POST", { body: payload });
}

export function send2fa(accessToken: string) {
  return request<ApiResponse<TwoFactorSend>>("/api/auth/2fa/send", "POST", {
    headers: authHeaders(accessToken)
  });
}

export function verify2fa(accessToken: string, payload: Verify2faPayload) {
  return request<ApiResponse<AuthTokens>>("/api/auth/2fa/verify", "POST", {
    headers: authHeaders(accessToken),
    body: payload
  });
}

export function createEvent(payload: Record<string, unknown>) {
  return request("/api/events", "POST", { body: payload });
}

export function submitVote(eventId: string, payload: Record<string, unknown>) {
  return request(`/api/events/${eventId}/vote/submit`, "POST", { body: payload });
}

export function submitTrace(payload: Record<string, unknown>, accessToken?: string) {
  return request<ApiResponse<null>>("/api/trace/request", "POST", {
    headers: authHeaders(accessToken),
    body: payload
  });
}

export function adminDashboard() {
  return request("/api/admin/dashboard", "GET");
}
