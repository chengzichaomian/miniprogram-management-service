<template>
  <div>
    <div class="breadcrumb">
      <breadcrumb :breadcrumbData="breadcrumbData" class="ml20" />
      <div class="refresh">
        <el-button
          style="width: 100px"
          @click="queryVersions"
          size="small"
          :loading="loading"
          >{{ $t('public.refresh') }}</el-button
        >
        <el-button
          :disabled="loading"
          style="width: 100px"
          @click="appletUpload"
          size="small"
          >{{ $t('public.upload') }}</el-button
        >
      </div>
    </div>
    <div class="version-content">
      <online-version
        :onlineVersions="onlineVersions"
        @refresh="queryVersions"
      />
      <audit-version :auditVersions="auditVersions" @refresh="queryVersions" />
      <develop-version
        :developVersions="developVersions"
        :hasAuditVersion="auditVersions && auditVersions.length > 0"
        @refresh="queryVersions"
      />
      <offline-version :offlineVersions="offlineVersions" />
    </div>
    <upload-applet
      v-if="isShowUpload"
      @closeDialog="closeDialog"
      @queryVersions="queryVersions"
    ></upload-applet>
  </div>
</template>
<script>
import OnlineVersion from '@/views/management/version/OnlineVersion.vue';
import AuditVersion from '@/views/management/version/AuditVersion.vue';
import DevelopVersion from '@/views/management/version/DevelopVersion.vue';
import OfflineVersion from '@/views/management/version/OfflineVersion.vue';
import Breadcrumb from '@/components/common/Breadcrumb.vue';
import UploadApplet from './UploadApplet';
import { queryVersions } from '@/api';

const breadcrumbData = [
  { path: '', name: 'headerBar.miniApp' },
  { path: '', name: 'leftSider.management' },
  { path: '', name: 'leftSider.version' }
];
export default {
  name: 'VersionManagement',
  components: {
    UploadApplet,
    OnlineVersion,
    AuditVersion,
    DevelopVersion,
    OfflineVersion,
    Breadcrumb
  },
  data() {
    return {
      loading: false,
      breadcrumbData,
      onlineVersions: [],
      offlineVersions: [],
      auditVersions: [],
      developVersions: [],
      isShowUpload: false
    };
  },
  methods: {
    queryVersions() {
      this.loading = true;
      const { appId } = this.$route.params;
      queryVersions({ mappId: appId }).then(
        resp => {
          this.loading = false;
          if (resp.data.type === 'SUCCESS') {
            this.onlineVersions = resp.data.data.releaseVersions;
            this.offlineVersions = resp.data.data.offlineVersions;
            this.auditVersions = resp.data.data.auditVersions;
            this.developVersions = resp.data.data.developVersions;
          } else {
            this.$message({
              message: resp.data.message,
              type: 'error'
            });
          }
        },
        error => {
          this.loading = false;
        }
      );
    },
    appletUpload() {
      this.isShowUpload = true;
    },
    closeDialog() {
      this.isShowUpload = false;
    },
    goRating() {
      const { appId } = this.$route.params;
      this.$router.push(`/miniprogram/${appId}/management/ratings`);
    }
  },
  created() {
    this.queryVersions();
  }
};
</script>
<style scoped>
.version-content {
  margin: 20px;
}
.refresh {
  margin-left: auto;
  margin-right: 20px;
  line-height: 48px;
}
</style>
