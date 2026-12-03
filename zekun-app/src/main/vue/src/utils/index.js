import { LOCALE } from '../constants';
import { app } from '@/main';
import moment from 'moment';

export const formatLogoPath = logo => {
  try {
    return logo ? require(`@/${logo}`) : '';
  } catch (e) {
    return '';
  }
};

export const labelI18n = (options, value) => {
  const option = options.find(subItem => subItem.value === value);
  return `${option?.label ?? value ?? ''}`;
};

export const formatDate = time => {
  const format = 'YYYY-MM-DD HH:mm:ss';
  return time ? moment(time).format(format) : '';
};

export const formatDay = time => {
  const format = 'YYYY-MM-DD';
  return time ? moment(time).format(format) : '';
};

export const getLocale = () =>
  app.config.globalProperties.$cookies.get(LOCALE) ||
  sessionStorage.getItem(LOCALE) ||
  'zh_CN';
