import { createWebHashHistory, createRouter } from 'vue-router';
import Home from '@/views/Home.vue';
import NotFound from '@/components/NotFound.vue';
import MiniProgram from '@/views/MiniProgram.vue';
import AccessDenied from '@/components/AccessDenied.vue';
import { app } from '@/main';
import { mutations } from '@/store';
import { getCsrfToken } from '@/api';
import { getConfigInfo } from '../api';

const whiteUrlList = ['/accessDenied'];

const TOKEN_EXPIRED_PERIOD = 4 * 60 * 1000;

/**
 * 路由表 —— 保留小程序运营的五个核心页面：
 *   1. 小程序列表      /page/applist
 *   2. 小程序详情      /page/management/appManagement/detail/:mappId
 *   3. 审核管理        /page/management/auditManagement
 *   4. 版本管理        /miniprogram/:appId/management/version
 *   5. 系统配置        /page/management/configManagement
 */
const routes = [
  {
    path: '',
    redirect: '/page'
  },

  {
    path: '/page',
    component: Home,
    children: [
      {
        path: 'applist',
        component: () => import('@/views/AppList.vue')
      },
      {
        path: 'management',
        component: () => import('@/views/AppManagement.vue'),
        redirect: '/page/management/home',
        children: [
          {
            path: 'home',
            component: () => import('@/views/AppList.vue')
          },
          {
            path: 'auditManagement',
            component: () =>
              import('@/views/audit-management/AuditManagement.vue'),
            redirect: '/page/management/auditManagement/audit',
            children: [
              {
                path: 'audit',
                component: () =>
                  import('@/views/audit-management/audit/Audit.vue')
              },
              {
                path: 'record',
                component: () =>
                  import('@/views/audit-management/record/Record.vue')
              },
              {
                path: 'audit/detail/:mappId',
                component: () =>
                  import('@/views/audit-management/audit/AuditDetail.vue')
              }
            ]
          },
          {
            path: 'appManagement',
            component: () => import('@/views/app-management/AppManagement.vue')
          },
          {
            path: 'appManagement/detail/:mappId',
            component: () => import('@/views/app-management/AppDetail.vue')
          },
          {
            path: 'configManagement',
            component: () =>
              import('@/views/config-management/ConfigManagement.vue')
          }
        ]
      }
    ]
  },
  {
    path: '/miniprogram/:appId',
    component: MiniProgram,
    redirect: to => {
      return `/miniprogram/${to.params.appId}/management`;
    },
    children: [
      {
        path: 'management',
        component: () => import('@/views/management/Management.vue'),
        redirect: to => {
          return `/miniprogram/${to.params.appId}/management/version`;
        },
        children: [
          {
            path: 'version',
            component: () =>
              import('@/views/management/version/VersionManagement.vue')
          },
          {
            path: 'submit-audit/:mappVersionId',
            component: () =>
              import('@/views/management/version/AuditOperation.vue')
          }
        ]
      }
    ]
  },
  {
    path: '/accessDenied',
    name: 'AccessDenied',
    component: AccessDenied
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: NotFound
  }
];

const router = createRouter({
  history: createWebHashHistory(process.env.BASE_URL),
  routes
});
router.beforeEach((to, from, next) => {
  if (whiteUrlList.some(url => url === to.fullPath)) {
    next();
  } else if (!app.config.globalProperties.$loginUrl) {
    getConfigInfo().then(resp => {
      if (resp.data.type === 'SUCCESS') {
        let { enterpriseInfo } = resp.data.data;
        app.config.globalProperties.$store.configInfo = resp.data.data;
        app.config.globalProperties.$loginUrl =
          enterpriseInfo.enterpriseLoginUrl;
      } else {
        app.config.globalProperties.$message({
          message: resp.data?.message,
          type: 'error'
        });
        return;
      }
      getCsrfToken().then(res => {
        if (res && res.data.type === 'SUCCESS') {
          mutations.setCsrfToken(res.data.data);
          app.config.globalProperties.$store.authFailed = false;
          next();
        }
      });
    });
  } else {
    getCsrfToken().then(res => {
      if (res.data.type === 'SUCCESS') {
        mutations.setCsrfToken(res.data.data);
        next();
      }
    });
  }
});

setInterval(() => {
  getCsrfToken().then(res => {
    if (res && res.data.type === 'SUCCESS') {
      mutations.setCsrfToken(res.data.data);
      app.config.globalProperties.$store.authFailed = false;
    }
  });
}, TOKEN_EXPIRED_PERIOD);

export default router;
