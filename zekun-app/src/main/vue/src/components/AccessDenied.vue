<template>
  <div class="access-denied-page">
    <img src="../assets/images/403.png" height="409" width="409" alt="" />
    <div class="access-denied-text">
      <div class="access-denied-text-title">403</div>
      <div class="access-denied-text-content">
        {{ this.$t('accessDenied.noPermission') }}
      </div>
      <div class="access-denied-text-detail">
        {{ this.$t('accessDenied.detail') }}
      </div>
    </div>
  </div>
</template>
<script>
import { mutations } from '../store';
import { getLocale } from '../utils';

export default {
  name: 'AccessDenied',
  methods: {
    getLocale
  },
  created() {
    this.$i18n.locale = this.getLocale();
    mutations.setLanguage(this.$i18n.locale);
  }
};
</script>
<style scoped>
.access-denied-page {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  height: 100%;
  width: 100%;
}

.access-denied-text {
  display: flex;
  flex-direction: column;
  margin-left: 74px;
}

.access-denied-text-title {
  font-size: 72px;
  font-weight: bolder;
}

.access-denied-text-content {
  font-size: 30px;
  font-weight: bolder;
  margin-top: 52px;
}

.access-denied-text-detail {
  line-height: 28px;
  font-size: 16px;
  margin-top: 19px;
  white-space: pre-line;
}
</style>
