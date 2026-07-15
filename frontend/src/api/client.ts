import axios from "axios";

export type ApiFieldError = {
  field: string;
  message: string;
};

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
});

export function getApiErrorMessage(error: unknown, fallback: string) {
  if (axios.isAxiosError(error)) {
    return error.response?.data?.message || fallback;
  }
  return fallback;
}

export function getApiFieldErrors(error: unknown): Record<string, string> {
  if (!axios.isAxiosError(error)) {
    return {};
  }

  const fieldErrors = error.response?.data?.fieldErrors as
    | ApiFieldError[]
    | undefined;
  return (fieldErrors || []).reduce<Record<string, string>>(
    (errors, fieldError) => {
      errors[fieldError.field] = fieldError.message;
      return errors;
    },
    {},
  );
}
