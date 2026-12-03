import { BASE_CONFIG_URL, BASE_SERVICE_URL } from '../constants';
import { axiosInstance } from '../utils/request';

const baseUrl = `${BASE_SERVICE_URL}/miniapps`;
const configUrl = `${BASE_CONFIG_URL}/miniapps`;
export const queryAllAppInfo = params => {
  const queryUrl = `${baseUrl}/list`;
  return axiosInstance({
    method: 'POST',
    url: queryUrl,
    data: params
  });
};

export const getConfigInfo = () => {
  const queryUrl = `${configUrl}/getConfigInfo`;
  return axiosInstance({
    method: 'GET',
    url: queryUrl
  });
};

export const createMiniApp = params => {
  const createUrl = `${baseUrl}/create`;
  return axiosInstance({
    method: 'POST',
    url: createUrl,
    data: params
  });
};

export const queryAppById = params => {
  return axiosInstance({
    method: 'POST',
    url: `${baseUrl}/query`,
    data: params
  });
};

export const deleteApp = params => {
  return axiosInstance({
    method: 'POST',
    url: `${baseUrl}/delete`,
    data: params
  });
};
