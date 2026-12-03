export const LOCALE = 'u-locale';
export const BASE_SERVICE_URL = '/zekun-cloud/api/web/miniapp-service/v1';
export const BASE_MANAGER_URL = '/zekun-cloud/api/web/miniapp-manager/v1';
export const BASE_CONFIG_URL = '/zekun-cloud/api/web/config-management/v1';
export const BASE_HOSTAPP_URL = '/zekun-cloud/api/web/hostapp-manager/v1';
export const MENU_ICON = new Map([
  ['auditManagement', 'assets/images/auditManagement.svg'],
  ['appManagement', 'assets/images/appManagement.svg'],
  ['management', 'assets/images/auditManagement.svg'],
  ['configManagement', 'assets/images/config-management.svg'],
  ['home', 'assets/images/home.svg']
]);

export const APP_STATUS = [
  { label: 'appManagement.active', value: 'ACTIVE' },
  { label: 'appManagement.inactive', value: 'INACTIVE' }
];

export const BUNDLE_STATUS = [
  { label: 'hostapp.disabled', value: 'DISABLED' },
  { label: 'hostapp.enabled', value: 'ENABLED' }
];

export const RELEASE_STATUS = [
  { label: 'appList.released', value: 1 },
  { label: 'appList.unreleased', value: 0 }
];
export const FILTER_TYPE = {
  SELECT: 'select',
  INPUT: 'input'
};

export const AUDIT_STATUS = [
  { label: 'auditDetail.approveRelease', value: 'Y' },
  { label: 'auditDetail.terminateRelease', value: 'N' }
];

export const APPROVE_STATUS_I18N = [
  { label: 'auditDetail.new', value: 'NEW' },
  { label: 'auditDetail.finish', value: 'FINISH' },
  { label: 'auditDetail.cancel', value: 'CANCEL' }
];

export const COMMA = ',';

export const APPROVE_STATUS = {
  NEW: 'NEW',
  FINISH: 'FINISH',
  CANCEL: 'CANCEL'
};

export const PASS_FLAG = {
  Y: 'Y',
  N: 'N'
};
