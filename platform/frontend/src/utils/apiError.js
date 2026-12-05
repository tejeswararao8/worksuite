/** Normalises an axios error to { status, message } without hiding the original failure. */
export function errorInfo(error) {
  return {
    status: error?.response?.status ?? null,
    message: error?.response?.data?.message || error?.message || '',
  };
}