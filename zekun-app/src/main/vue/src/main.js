import VueCookies from 'vue-cookies';
import ElementUI from 'element-plus';
import 'element-plus/dist/index.css';

import { createApp } from 'vue';
import App from './App.vue';
import { globalProps, elementIcons, i18n } from '@/utils/install';
import router from '@/router';
import '@/css/index.css';

export const app = createApp(App);
app.use(VueCookies);
app.use(ElementUI);
app.use(globalProps);
app.use(elementIcons);
app.use(router);
app.use(i18n);
app.mount('#app');
