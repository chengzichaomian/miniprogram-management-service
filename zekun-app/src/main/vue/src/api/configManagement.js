import { BASE_CONFIG_URL } from '../constants';
import { axiosInstance } from '../utils/request';

export const updateKeyInfo = () => {
  const path = `${BASE_CONFIG_URL}/updateKeyInfo`;
  return axiosInstance({
    method: 'POST',
    url: path
  });
};
