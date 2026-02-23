import axios, { type AxiosError, type AxiosResponse, type InternalAxiosRequestConfig } from "axios";

const TIMEOUT = 1 * 60 * 1000;
axios.defaults.timeout = TIMEOUT;
axios.defaults.baseURL = import.meta.env.VITE_SERVER_API_URL;

const setupAxiosInterceptors = (onUnauthenticated: () => void) => {
    const onRequestSuccess = (config: InternalAxiosRequestConfig) => {
        return config;
    };
    const onResponseSuccess = (response: AxiosResponse) => response;
    const onResponseError = (err: AxiosError) => {
        const status = err.status || (err.response ? err.response.status : 0);
        if (status === 401 || status === 403 || status === 302) {
            onUnauthenticated();
        }
        return Promise.reject(err);
    };
    axios.interceptors.request.use(onRequestSuccess);
    axios.interceptors.response.use(onResponseSuccess, onResponseError);

    const interceptor = axios.interceptors.response.use(onResponseSuccess, onResponseError);

    return () => axios.interceptors.response.eject(interceptor); // return the cleanup function.
};

export default setupAxiosInterceptors;
