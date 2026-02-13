import { request } from "./http";

export function applyCredential(payload: Record<string, unknown>) {
  return request("/ta/credential/apply", "POST", payload);
}

export function issueToken(payload: Record<string, unknown>) {
  return request("/ta/token/issue", "POST", payload);
}

export function executeTrace(payload: Record<string, unknown>) {
  return request("/ta/trace/execute", "POST", payload);
}
