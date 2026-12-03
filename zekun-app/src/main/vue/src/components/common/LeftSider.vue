<template>
  <div class="sidebar">
    <el-menu
      mode="vertical"
      :default-active="activeMenu"
      text-color="#333333"
      active-text-color="#333333"
      class="sidebar-el-menu"
      :collapse="$store.collapse"
    >
      <div class="sidebar-top">
        <template v-for="data in menuData" :key="data.path">
          <el-menu-item
            v-if="data.children.length === 0"
            :index="data.path"
            @click="goToPage(data.path)"
          >
            <img :src="formatLogoPath(data.icon)" height="18" width="18" />
            <template v-slot:title>
              <span style="margin-left: 6px">
                {{ $t(`leftSider.${data.name}`) }}</span
              >
            </template>
          </el-menu-item>
          <el-sub-menu v-if="data.children.length > 0" :index="data.path">
            <template v-slot:title>
              <img :src="formatLogoPath(data.icon)" height="18" width="18" />
              <span v-show="!$store.collapse" style="margin-left: 6px">
                {{ $t(`leftSider.${data.name}`) }}</span
              >
            </template>
            <el-menu-item
              v-for="(subItem, subIndex) in data.children"
              :index="subItem.path"
              :key="subIndex"
              @click="goToPage(subItem.path)"
              ><template v-slot:title>
                <span> {{ $t(`leftSider.${subItem.name}`) }}</span>
              </template>
            </el-menu-item>
          </el-sub-menu>
        </template>
      </div>
      <ElButton class="el-button side-right-button" @click="collapseChange">
        <el-icon v-show="!$store.collapse">
          <el-icon-arrow-left />
        </el-icon>
        <el-icon v-show="$store.collapse">
          <el-icon-arrow-right />
        </el-icon>
      </ElButton>
    </el-menu>
  </div>
</template>
<script>
import { mutations } from '../../store';
import { formatLogoPath } from '../../utils';
export default {
  props: {
    menuData: Array
  },
  computed: {
    activeMenu() {
      let path = this.$route?.path;
      if (path.indexOf('detail') !== -1) {
        path = path.split('/detail')[0];
      }
      if (path.indexOf('submit-audit') !== -1) {
        path = path.split('/submit-audit')[0];
      }
      return path;
    }
  },
  methods: {
    formatLogoPath,
    collapseChange() {
      mutations.setCollapse(!this.$store.collapse);
    },
    goToPage(path) {
      if (this.$route.path !== path) {
        this.$router.push(path);
      }
    }
  }
};
</script>
<style scoped>
.sidebar-top {
  height: 100%;
  background-color: #ffffff;
}
.sidebar {
  display: block;
  position: absolute;
  left: 0;
  top: 0px;
  bottom: 0;
  background-color: #ffffff;
}
.sidebar ul {
  min-height: 100%;
  height: fit-content;
  background-color: #ffffff;
}
.sidebar-el-menu:not(.el-menu--collapse) {
  width: 250px;
  background-color: #ffffff;
}
.el-menu-item {
  background-color: #ffffff !important;
}

.el-button {
  padding: 12px 0;
}

.el-button:hover {
  background: #66b1ff;
  color: white;
}
.submenu .el-submenu__title {
  background-color: #ffffff !important;
}
.sidebar .el-submenu .el-menu-item.is-active {
  color: #333333 !important;
  background-color: #ebebeb !important;
}
.sidebar .el-submenu .el-submenu__title.is-active {
  color: #333333 !important;
  background-color: #ebebeb !important;
}
.sidebar .el-menu-item.is-active {
  color: #333333 !important;
  background-color: #ebebeb !important;
}
.sidebar .el-menu-item.is-active::after {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  border-right: 3px solid #1890ff;
  transform: scaleY(0.0001);
  opacity: 0;
  transition: transform 0.15s cubic-bezier(0.215, 0.61, 0.355, 1),
    opacity 0.15s cubic-bezier(0.215, 0.61, 0.355, 1);
  content: '';
}
.sider-bottom {
  margin: 15% 0 0 0;
  width: auto;
  cursor: pointer;
  font-size: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
}
.side-right-button {
  position: absolute;
  top: 50%;
  right: -11px;
  z-index: 999;
  font-size: 10px;
  border: 0px solid #dcdfe6;
  border-radius: 0 4px 4px 0;
}
</style>
