const API_BASE = (import.meta as any).env?.VITE_API_BASE_URL || '';

export async function apiRequest<T = any>(path: string, options?: RequestInit): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options?.headers || {}) },
    ...options,
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    const msg = data.error || data.message || `HTTP ${res.status}`;
    const err: any = new Error(msg);
    err.status = res.status;
    err.ruleCode = data.ruleCode;
    throw err;
  }
  return data as T;
}
