<template>
  <div class="main">
    <left-sider :menuData="menuData" />
    <div class="miniProgram-box" :class="{ 'content-collapse': $store.collapse }">
      <div class="miniProgram-content">
        <router-view />
      </div>
    </div>
  </div>
</template>
<script>
import LeftSider from '@/components/common/LeftSider.vue';
import { mixins } from '@/components/mixins';

/**
 * 管理端外层布局：左侧菜单 + 右侧内容区。
 * 菜单仅暴露小程序运营的核心入口。
 */
export default {
  name: 'AppManagement',
  mixins: [mixins],
  components: { LeftSider },
  data() {
    return {
      menuData: [],
      hasTitle: true
    };
  },
  methods: {
    getMenuData() {
      const basePath = '/page/management/';
      this.handleMenu(basePath, 'home');
      this.handleMenu(basePath, 'auditManagement', 'audit', 'record');
      this.handleMenu(basePath, 'appManagement');
      this.handleMenu(basePath, 'configManagement');
    }
  },
  created() {
    this.getMenuData();
  }
};
</script>

<style scoped>
.web-message {
  border-bottom: 1px solid #f0f2f5;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  position: relative;
  z-index: 100;
  padding: 0 30px 0 20px;
  overflow: hidden;
  background-color: #fff;
  height: 48px;
  display: flex;
  justify-content: right;
  align-items: center;
}
</style>
