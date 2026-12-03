import { axiosInstance, uploadAxiosInstance } from '../utils/request';
import { BASE_SERVICE_URL } from '../constants';

const baseUrl = `${BASE_SERVICE_URL}/version-management/`;
export const queryVersions = params =>
  axiosInstance({
    method: 'POST',
    url: `${baseUrl}queryVersions`,
    data: params
  });

export const auditVersion = params =>
  uploadAxiosInstance({
    method: 'POST',
    url: `${baseUrl}auditVersion`,
    data: params
  });

export const releaseVersion = params =>
  axiosInstance({
    method: 'POST',
    url: `${baseUrl}releaseVersion`,
    data: params
  });

export const rollbackVersion = params =>
  axiosInstance({
    method: 'POST',
    url: `${baseUrl}rollbackVersion`,
    data: params
  });

export const deleteDevelopVersion = params =>
  axiosInstance({
    method: 'POST',
    url: `${baseUrl}deleteDevelopVersion`,
    data: params
  });

export const offlineVersion = params =>
  axiosInstance({
    method: 'POST',
    url: `${baseUrl}offlineVersion`,
    data: params
  });

export const backToPreVersion = params =>
  axiosInstance({
    method: 'POST',
    url: `${baseUrl}backToPreVersion`,
    data: params
  });
export const cancelAuditVersion = params =>
  axiosInstance({
    method: 'POST',
    url: `${baseUrl}cancelAuditVersion`,
    data: params
  });
export const setTrialVersion = params =>
  axiosInstance({
    method: 'POST',
    url: `${baseUrl}setTrialVersion`,
    data: params
  });
export const cancelTrialVersion = params =>
  axiosInstance({
    method: 'POST',
    url: `${baseUrl}cancelTrialVersion`,
    data: params
  });
export const queryQrCodeImg = params =>
  axiosInstance({
    method: 'POST',
    url: `${baseUrl}queryTrialQrCode`,
    data: params,
    responseType: 'arraybuffer'
  });
export const uploadApplet = params =>
  uploadAxiosInstance({
    method: 'POST',
    url: `${baseUrl}package/upload`,
    data: params
  });
