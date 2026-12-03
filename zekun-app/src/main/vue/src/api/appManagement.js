import { BASE_MANAGER_URL, BASE_SERVICE_URL, BASE_HOSTAPP_URL } from '../constants';
import { axiosInstance } from '../utils/request';

export const queryAllApp = params => {
  const path = `${BASE_MANAGER_URL}/miniapps/list`;
  return axiosInstance({ method: 'POST', url: path, data: params });
};

/**
 * 查询可绑定的宿主应用列表（创建/编辑小程序时选择宿主用）
 */
export const queryHostList = params => {
  const path = `${BASE_HOSTAPP_URL}/queryHostList`;
  return axiosInstance({ method: 'POST', url: path, data: params });
};

export const queryAppBaseDetail = params => {
  const path = `${BASE_MANAGER_URL}/miniapps/queryBase`;
  return axiosInstance({ method: 'POST', url: path, data: params });
};

export const queryAppVersionByID = params => {
  const path = `${BASE_MANAGER_URL}/miniapps/queryVersions`;
  return axiosInstance({ method: 'POST', url: path, data: params });
};
export const queryAppAccountByID = params => {
  const path = `${BASE_MANAGER_URL}/miniapps/queryMembers`;
  return axiosInstance({ method: 'POST', url: path, data: params });
};

export const queryAuditAppList = params => {
  const path = `${BASE_MANAGER_URL}/audit/list`;
  return axiosInstance({ method: 'POST', url: path, data: params });
};

export const auditAppResult = params => {
  const path = `${BASE_MANAGER_URL}/audit/result`;
  return axiosInstance({ method: 'POST', url: path, data: params });
};

export const queryAuditRecordList = params => {
  const path = `${BASE_MANAGER_URL}/record/list`;
  return axiosInstance({ method: 'POST', url: path, data: params });
};
export const inactiveApp = params => {
  const path = `${BASE_MANAGER_URL}/miniapps/inactive`;
  return axiosInstance({ method: 'POST', url: path, data: params });
};
export const activeApp = params => {
  const path = `${BASE_MANAGER_URL}/miniapps/active`;
  return axiosInstance({ method: 'POST', url: path, data: params });
};
