import { reactive } from 'vue';
// 通过Vue.observable创建一个可响应的对象
export const store = reactive({
  // 'en_US'/'zh_CN'
  language: 'zh_CN',
  csrfToken: '',
  // 登录用户的信息
  userInfo: {
    name: ''
  },
  appInfo: {
    appId: '1'
  },
  collapse: false,
  currentAccountId: '',
  isFirstLoad: false,
  message: ''
});

// 定义 mutations, 修改属性
export const mutations = {
  setLanguage(language) {
    store.language = language;
  },
  setUserInfo(userInfo) {
    store.userInfo = userInfo;
  },
  setCsrfToken(csrfToken) {
    store.csrfToken = csrfToken;
  },
  setCollapse(collapse) {
    store.collapse = collapse;
  }
};
