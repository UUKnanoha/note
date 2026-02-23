import { request } from "./http";

export function applyCredential(payload: Record<string, unknown>) {
  return request("/ta/credential/apply", "POST", { body: payload });
}

export function issueToken(payload: Record<string, unknown>) {
  return request("/ta/token/issue", "POST", { body: payload });
}

export function executeTrace(payload: Record<string, unknown>) {
  return request("/ta/trace/execute", "POST", { body: payload });
}
