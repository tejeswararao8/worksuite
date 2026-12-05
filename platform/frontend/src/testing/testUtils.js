import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render } from '@testing-library/react';

/** Renders with a fresh react-query client (no retries, no cache sharing between tests). */
export function renderWithQuery(ui) {
  const client = new QueryClient({ defaultOptions: { queries: { retry: false, gcTime: 0 }, mutations: { retry: false } } });
  return { client, ...render(<QueryClientProvider client={client}>{ui}</QueryClientProvider>) };
}

/** Axios-like rejection carrying a Spring ApiResponse body. */
export const apiError = (status, message) => Object.assign(new Error(message), { response: { status, data: { success: false, message } } });

/** Axios-like success wrapping data in the ApiResponse envelope. */
export const ok = (data) => Promise.resolve({ data: { success: true, data } });
