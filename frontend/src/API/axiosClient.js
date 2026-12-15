import axios from "axios";


export const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL ||
  import.meta.env.VITE_API_URL ||
  "";

const axiosClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000,
  headers: {
    "Content-Type": "application/json",
  },
});

axiosClient.interceptors.request.use(
  (config) => {
    const token =
      sessionStorage.getItem("cityspaceAccessToken") ||
      localStorage.getItem("cityspaceAccessToken") ||
      sessionStorage.getItem("token") ||
      localStorage.getItem("token");

    if (config.data instanceof FormData && config.headers) {
      if (typeof config.headers.delete === "function") {
        config.headers.delete("Content-Type");
      } else {
        delete config.headers["Content-Type"];
      }
    }

    if (token) {
      config.headers = config.headers || {};
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error),
);


axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const isSuppressed404 =
      error.response?.status === 404 && error.config?.suppressNotFoundLog;
    if (import.meta.env.DEV && !isSuppressed404) {
      console.warn(
        `[API Error] ${error.config?.method?.toUpperCase()} ${error.config?.url}:`,
        error.response?.data || error.message,
      );
    }
    return Promise.reject(error);
  },
);

export default axiosClient;
