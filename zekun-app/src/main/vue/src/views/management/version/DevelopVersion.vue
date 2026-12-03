<template>
  <div>
    <version-detail
      :displayContent="displayContent"
      :versionInfo="versionInfo"
      @handleOperate="handleOperate($event)"
      @viewQrcode="viewQrcode($event)"
    />
    <!-- 二次确认 -->
    <el-dialog
      :title="$t('public.tip')"
      v-model="dialogVisible"
      width="500px"
      :before-close="closeDialog"
    >
      <div class="confirmContent">
        <span v-html="dialogContent"></span>
      </div>
      <template v-slot:footer>
        <span class="dialog-footer">
          <el-button :disabled="loading" @click="closeDialog">{{
            $t('public.cancel')
          }}</el-button>
          <el-button type="primary" @click="confirm" :loading="loading">{{
            $t('public.confirm')
          }}</el-button>
        </span>
      </template>
    </el-dialog>
    <el-dialog
      :title="$t('versionManagement.trial')"
      v-model="qrCodeVisible"
      width="500px"
      :before-close="closeQrCodeDialog"
    >
      <div class="qrcode">
        <img class="qrcode-img" :src="qrImg" />
        <div>{{ $t('versionManagement.trialTip') }}</div>
      </div>
    </el-dialog>
  </div>
</template>
<script>
import VersionDetail from '@/components/common/VersionDetail.vue';
import {
  deleteDevelopVersion,
  setTrialVersion,
  cancelTrialVersion,
  queryQrCodeImg
} from '@/api';

const displayContent = {
  versionType: 'versionManagement.developVersion',
  date: 'versionManagement.createDate'
};
export default {
  emits: ['refresh'],
  name: 'DevelopVersion',
  components: { VersionDetail },
  props: {
    developVersions: Array,
    hasAuditVersion: Boolean
  },
  data() {
    return {
      loading: false,
      displayContent,
      auditTipsDialogVisible: false,
      dialogVisible: false,
      mappVersionId: '',
      version: '',
      operationType: '',
      dialogContent: '',
      mappId: '',
      qrCodeVisible: false,
      qrImg: ''
    };
  },
  methods: {
    handleOperate(value) {
      if (value.command === 'audit') {
        this.audit(value);
      } else if (value.command === 'delete') {
        this.delete(value);
      } else if (value.command === 'setTrial') {
        this.setTrial(value);
      } else {
        this.cancelTrial(value);
      }
    },
    setTrial(value) {
      this.mappId = value.mappId;
      this.mappVersionId = value.mappVersionId;
      this.dialogVisible = true;
      this.operationType = 'SETTRIAL';
      this.dialogContent = this.$t('versionManagement.setTrialTip', {
        version: value.version
      });
    },
    cancelTrial(value) {
      this.mappId = value.mappId;
      this.mappVersionId = value.mappVersionId;
      this.dialogVisible = true;
      this.operationType = 'CANCELTRIAL';
      this.dialogContent = this.$t('versionManagement.cancelTrialTip', {
        version: value.version
      });
    },
    audit(value) {
      const { appId } = this.$route.params;
      this.$router.push({
        path: `/miniprogram/${appId}/management/submit-audit/${value.mappVersionId}`
      });
    },
    delete(value) {
      this.mappVersionId = value.mappVersionId;
      this.version = value.version;
      if (value.versionStatus === 'TRIAL') {
        this.$message({
          type: 'warning',
          message: this.$t('versionManagement.trialDeleteTip', {
            version: value.version
          })
        });
        return;
      }
      this.dialogVisible = true;
      this.operationType = 'DELETE';
      this.dialogContent = this.$t(
        'versionManagement.deleteDevelopVersionTip',
        {
          developVersion: value.version
        }
      );
    },
    confirm() {
      if (this.operationType === 'DELETE') {
        this.confirmDelete();
      }
      if (this.operationType === 'SETTRIAL') {
        this.trialAction(setTrialVersion);
      }
      if (this.operationType === 'CANCELTRIAL') {
        this.trialAction(cancelTrialVersion);
      }
    },
    trialAction(API) {
      this.loading = true;
      API({ mappId: this.mappId, mappVersionId: this.mappVersionId })
        .then(resp => {
          this.loading = false;
          if (resp.data.type === 'SUCCESS') {
            this.$message({
              message: this.$t('public.operateSuccess'),
              type: 'success'
            });
            this.$emit('refresh');
            return;
          }
          this.$message({
            message: resp.data.message,
            type: 'error'
          });
        })
        .catch(error => {
          this.loading = false;
        })
        .finally(() => this.closeDialog());
    },
    confirmDelete() {
      this.loading = true;
      const param = { mappVersionId: this.mappVersionId };
      deleteDevelopVersion(param)
        .then(resp => {
          this.loading = false;
          if (resp.data.type === 'SUCCESS') {
            this.$message({
              message: this.$t('public.operateSuccess'),
              type: 'success'
            });
            this.$emit('refresh');
            return;
          }
          this.$message({
            message: resp.data.message,
            type: 'error'
          });
        })
        .catch(() => {
          this.loading = false;
        })
        .finally(() => {
          this.closeDialog();
        });
    },
    closeDialog() {
      this.dialogVisible = false;
    },
    viewQrcode(value) {
      this.version = value.version;
      this.mappId = value.mappId;
      queryQrCodeImg({
        mappId: this.mappId,
        version: this.version
      }).then(res => {
        if (res.data) {
          this.qrImg = `data:image/jpeg;base64,${this.arrayBufferToBase64(
            res.data
          )}`;
          this.qrCodeVisible = true;
        }
      });
    },
    closeQrCodeDialog() {
      this.qrCodeVisible = false;
    },
    arrayBufferToBase64(buffer) {
      let binary = '';
      let bytes = new Uint8Array(buffer);
      let len = bytes.byteLength;
      for (let i = 0; i < len; i++) {
        binary += String.fromCharCode(bytes[i]);
      }
      return window.btoa(binary);
    }
  },
  computed: {
    versionInfo() {
      const operationList = [
        {
          prop: 'audit',
          i18n: 'versionManagement.submitAudit',
          visible: value => {
            if (!value) {
              return false;
            }
            return !value.hasAuditVersion;
          }
        },
        {
          prop: 'setTrial',
          i18n: 'versionManagement.setAsExper',
          visible: value => {
            if (!value) {
              return false;
            }
            return value.versionStatus === 'DEVELOP';
          }
        },
        {
          prop: 'cancelTrial',
          i18n: 'versionManagement.cancelExper',
          visible: value => {
            if (!value) {
              return false;
            }
            return value.versionStatus === 'TRIAL';
          }
        },
        {
          prop: 'delete',
          i18n: 'public.delete',
          visible: () => {
            return true;
          }
        }
      ];
      return this.developVersions?.map(item => {
        return {
          mappId: item.mappId,
          mappVersionId: item.mappVersionId,
          version: item.version,
          accountName: item.accountName,
          desc: item.versionDesc,
          date: item.createDate,
          versionStatus: item.versionStatus,
          operationList: operationList,
          hasAuditVersion: this.hasAuditVersion
        };
      });
    }
  }
};
</script>
<style scoped>
.qrcode {
  text-align: center;
  margin-bottom: 50px;
}
.qrcode-img {
  height: 186px;
  width: 186px;
  margin: 15px;
}
</style>
