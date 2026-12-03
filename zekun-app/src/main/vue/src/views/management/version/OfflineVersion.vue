<template>
  <version-detail :displayContent="displayContent" :versionInfo="versionInfo" />
</template>
<script>
import VersionDetail from '@/components/common/VersionDetail.vue';

const displayContent = {
  versionType: 'versionManagement.offlineVersion',
  date: 'versionManagement.offlineDate'
};
export default {
  name: 'OfflineVersion',
  components: { VersionDetail },
  props: {
    offlineVersions: Array
  },
  data() {
    return {
      displayContent
    };
  },
  computed: {
    versionInfo() {
      return this.offlineVersions?.map(item => {
        return {
          version: item.version,
          accountName: item.accountName,
          desc: item.versionDesc,
          date: item.offlineDate
        };
      });
    }
  }
};
</script>
