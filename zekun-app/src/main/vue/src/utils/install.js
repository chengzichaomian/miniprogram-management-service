import { store } from '@/store';
import { createI18n } from 'vue-i18n';
import messages from '@/lang';
import {
  ArrowRight as ElIconArrowRight,
  ArrowLeft as ElIconArrowLeft,
  Loading as ElIconLoading,
  CaretBottom as ElIconCaretBottom,
  ArrowDown as ElIconArrowDown,
  Search as ElIconSearch,
  Plus as ElIconPlus,
  Delete as ElIconDelete,
  ZoomIn as ElIconZoomIn,
  Edit as ElIconEdit,
  Warning,
  StarFilled,
  RefreshRight,
  QuestionFilled,
  Bell,
  Plus
} from '@element-plus/icons-vue';

const globalProps = {
  install(app) {
    app.config.globalProperties.$store = store;
    app.config.globalProperties.$loginUrl = '';
  }
};

const i18n = createI18n({
  locale: 'zh_CN',
  messages,
  silentTranslationWarn: true
});

const modifyI18nResults = i18nObj => {
  const _t = i18nObj.global.t;
  i18nObj.global.t = (...params) => {
    let results = _t(...params);
    const format = params[1];
    if (!format || format.constructor !== Object) {
      return results;
    }
    for (let [key, value] of Object.entries(format)) {
      results = results.replace(new RegExp(`{${key}}`, 'g'), value);
    }
    return results;
  };
};

modifyI18nResults(i18n);

const ElementPlusIconComps = {
  ElIconArrowRight,
  ElIconArrowLeft,
  ElIconLoading,
  ElIconCaretBottom,
  ElIconArrowDown,
  ElIconSearch,
  ElIconPlus,
  ElIconDelete,
  ElIconZoomIn,
  ElIconEdit,
  Warning,
  StarFilled,
  RefreshRight,
  QuestionFilled,
  Bell,
  Plus
};

const elementIcons = {
  install(app) {
    for (const [key, component] of Object.entries(ElementPlusIconComps)) {
      app.component(key, component);
    }
  }
};

export { globalProps, i18n, elementIcons };
