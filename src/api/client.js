import axios from "axios";

const apiClient = axios.create({
  baseURL:
    import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api",
  withCredentials: true,
  headers: {
    Accept: "application/json",
    "Content-Type": "application/json",
  },
});

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const url = error.config?.url || "";
    const isPublicAuthRequest = /^\/auth\/(login|register|logout)$/.test(url);

    if (
      error.response?.status === 401 &&
      !isPublicAuthRequest &&
      typeof window !== "undefined"
    ) {
      window.dispatchEvent(new Event("autokart:unauthorized"));
    }

    return Promise.reject(error);
  },
);

export const getApiErrorMessage = (error, fallback) => {
  const message = error.response?.data?.message;

  if (typeof message === "string" && message.trim()) {
    return message;
  }

  if (!error.response) {
    return "Unable to reach the AutoKart API. Check that the backend is running.";
  }

  return fallback || "The request could not be completed.";
};

export default apiClient;
