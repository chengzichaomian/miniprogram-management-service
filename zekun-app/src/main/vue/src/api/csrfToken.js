import { axiosInstance } from '../utils/request';
export const getCsrfToken = () => {
  const path = '/zekun-cloud/api/web/thirds/v1/csrf/fetch';
  return axiosInstance({
    method: 'GET',
    url: path
  });
};