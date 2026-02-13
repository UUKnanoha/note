import { request } from "./http";

export function login(payload: Record<string, unknown>) {
  return request("/api/auth/login", "POST", payload);
}

export function createEvent(payload: Record<string, unknown>) {
  return request("/api/events", "POST", payload);
}

export function submitVote(eventId: string, payload: Record<string, unknown>) {
  return request(`/api/events/${eventId}/vote/submit`, "POST", payload);
}

export function submitTrace(payload: Record<string, unknown>) {
  return request("/api/trace/request", "POST", payload);
}

export function adminDashboard() {
  return request("/api/admin/dashboard", "GET");
}
