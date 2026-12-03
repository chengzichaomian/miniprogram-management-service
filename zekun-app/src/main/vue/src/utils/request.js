import axios from 'axios';
import { getLocale } from './index';
import router from '../router';
import { app } from '@/main';
import { i18n } from '@/utils/install';
export const axiosInstance = axios.create({
  baseURL: '',
  timeout: 5000
});
export const uploadAxiosInstance = axios.create({
  baseURL: '',
  timeout: window.uploadConfig?.timeout
});
function axiosHandle(instance) {
  instance.interceptors.request.use(
    config => {
      config.headers['lang'] = getLocale();
      config.headers['csrf-token'] =
        app.config.globalProperties.$store.csrfToken || '';
      return config;
    },
    error => {
      return Promise.reject(error);
    }
  );

  instance.interceptors.response.use(
    response => {
      if (response.status >= 200 && response.status < 300) {
        if (isRedirectUrl(response)) {
          return Promise.resolve();
        }
        return Promise.resolve(response);
      } else {
        if (isRedirectUrl(response)) {
          return Promise.resolve();
        }
        return Promise.reject(response);
      }
    },
    error => {
      if (isRedirectUrl(error.response)) {
        return Promise.resolve();
      }
      app.config.globalProperties.$message.closeAll();
      app.config.globalProperties.$message({
        message:
          error.response?.data.message || i18n.global.t('public.serverError'),
        center: true,
        showClose: true,
        duration: 6000,
        type: 'error'
      });
      if (error.response?.status) {
        return Promise.reject(error.response?.data.message);
      }
      return Promise.resolve();
    }
  );
}

function isRedirectUrl(res) {
  if (res.data.code === 401 || res.data.type === 'AUTH_FAILED') {
    let timeMessage = app.config.globalProperties.$message({
      message: i18n.global.t('public.authFailed', { time: 2 }),
      center: true,
      showClose: true,
      duration: 2000,
      type: 'error'
    });

    for (let i = 2; i > 0; i--) {
      setTimeout(() => {
        timeMessage.message = i18n.global.t('public.authFailed', { time: i });
      }, (2 - i) * 1000);
    }
    setTimeout(() => {
      const reLoginUrl =
        app.config.globalProperties.$cookies.get('login-url') ||
        app.config.globalProperties.$loginUrl;
      if (reLoginUrl) {
        window.location.href = wrapRedirectUrl(reLoginUrl);
      } else {
        router.push('/accessDenied');
      }
    }, 2000);
    return true;
  }
  return false;
}
function wrapRedirectUrl(prefix) {
  // 独立部署的管理端：登录跳转直接使用配置的登录地址
  return prefix;
}
axiosHandle(axiosInstance);
axiosHandle(uploadAxiosInstance);
