<template>
  <div class="container">
    <div class="content-box">
      <router-view />
    </div>
  </div>
</template>
<script>
import { getLocale } from '@/utils';
import { mutations } from '../store';

export default {
  methods: {
    getLocale
  },
  created() {
    this.$i18n.locale = this.getLocale();
    mutations.setLanguage(this.$i18n.locale);
  }
};
</script>
