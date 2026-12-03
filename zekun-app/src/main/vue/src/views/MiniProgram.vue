<template>
  <div class="wrapper">
    <div class="header">
      <div class="backHome" @click="goBack()">
        <el-icon>
          <el-icon-arrow-left />
        </el-icon>
        <span style="margin-left: 10px">{{ $t('public.backHome') }}</span>
      </div>
      <div class="headerLogo">
        <div class="headerLogoIcon">
          <img :src="appInfo.mappLogo" />
        </div>
        <span class="appName" :title="appInfo.mappName">
          {{ appInfo.mappName }}
        </span>
        <span class="appId">ID: {{ appInfo.mappId }}</span>
     
      </div>
    </div>
    <div class="main">
      <left-sider :menuData="menuData" />
      <div
        class="miniProgram-box"
        :class="{ 'content-collapse': $store.collapse }"
      >
        <div class="miniProgram-content">
          <router-view />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import LeftSider from '@/components/common/LeftSider.vue';
import { getLocale } from '@/utils';
import { mixins } from '@/components/mixins';
import { queryAppById } from '@/api';
import { store } from '../store';
export default {
  name: 'MiniProgram',
  mixins: [mixins],
  components: { LeftSider },
  data() {
    return { appInfo: {}, menuData: [], hasTitle: false, mappId: '' };
  },
  methods: {
    getLocale,
    getMenuData() {
      const basePath = `/miniprogram/${this.mappId}/`;
      this.handleMenu(basePath, 'management', 'version', 'ratings');
      this.handleMenu(basePath, 'settings', 'basicInfo', 'functionality');
    },
    goBack() {
      const path =
        this.$store.accountType === 'ADMIN'
          ? '/page/management/home'
          : '/page/applist';
      this.$router.push(path);
    }
  },
  created() {
    this.mappId = this.$route.params?.appId;
    this.getMenuData();
    this.$i18n.locale = this.getLocale();
    queryAppById({ mappId: this.mappId }).then(resp => {
      if (resp.data.type === 'SUCCESS') {
        this.appInfo = {
          mappName: resp.data.data?.mappName,
          mappId: this.mappId,
          mappLogo: resp.data.data?.mappLogo
        };
      } else {
        this.$message({ message: resp.data?.message, type: 'error' });
      }
    });
  }
};
</script>

<style scoped>
.headerLogo {
  display: flex;
  justify-content: flex-start;
  white-space: nowrap;
  flex: 1;
  width: 0;
  min-width: 0;
}
.headerLogo .appName {
  margin: 17px 10px 0 0;
  font-family: MicrosoftYaHei;
  font-size: 20px;
  letter-spacing: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: pre;
  flex-shrink: 0;
}
.headerLogo .appId {
  margin: 23px 10px 0 0;
  font-family: MicrosoftYaHei;
  font-size: 14px;
  letter-spacing: 0;
  text-overflow: ellipsis;
  white-space: nowrap;
  overflow: hidden;
  width: 0;
  min-width: 0;
  flex: 1;
}
.headerLogoIcon {
  margin: 10px;
  margin-left: 20px;
}
.headerLogoIcon img {
  height: 34px;
}
.main {
  position: absolute;
  height: 94%;
  margin: 0px auto;
  width: 100%;
}
.header-operation {
  display: flex;
  margin-right: 60px;
  align-items: center;
}
.refresh {
  margin-left: 10px;
}
.backHome {
  font-size: 18px;
  margin-left: 23px;
  width: 250px;
  cursor: pointer;
  line-height: 60px;
  min-width: 100px;
}
.notify-wrap {
  flex-shrink: 0;
  justify-content: flex-end;
  display: flex;
  padding-right: 32px;
  padding-top: 14px;
  width: 50px;
}
.header {
  justify-content: left;
}
</style>
