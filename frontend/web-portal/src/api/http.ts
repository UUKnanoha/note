export type HttpMethod = "GET" | "POST" | "PUT" | "DELETE";

export type RequestOptions = {
  body?: unknown;
  headers?: Record<string, string>;
};

export async function request<T>(url: string, method: HttpMethod, options?: RequestOptions): Promise<T> {
  const response = await fetch(url, {
    method,
    headers: {
      "Content-Type": "application/json",
      ...(options?.headers ?? {})
    },
    body: options?.body ? JSON.stringify(options.body) : undefined
  });

  if (!response.ok) {
    let message = `Request failed: ${response.status}`;
    try {
      const payload = await response.json();
      if (payload?.message) {
        message = payload.message;
      }
    } catch {
      // Keep default message for non-json responses.
    }
    throw new Error(message);
  }

  return (await response.json()) as T;
}
