<template>
  <el-config-provider :locale="$i18n.messages[$i18n.locale]">
    <div id="app">
      <router-view v-if="isRouterAlive"></router-view>
    </div>
  </el-config-provider>
</template>
<script>
export default {
  name: 'App',
  provide() {
    return {
      reload: this.reload
    };
  },
  data() {
    return {
      isRouterAlive: true
    };
  },
  methods: {
    reload() {
      this.isRouterAlive = false;
      this.$nextTick(function() {
        this.isRouterAlive = true;
      });
    }
  }
};
</script>
