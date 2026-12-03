<template>
  <version-detail
    :displayContent="displayContent"
    :versionInfo="versionInfo"
    @handleOperate="handleOperate($event)"
  />
</template>
<script>
import VersionDetail from '@/components/common/VersionDetail.vue';
import { APPROVE_STATUS, PASS_FLAG } from '@/constants';
import { releaseVersion, rollbackVersion, cancelAuditVersion } from '@/api';

const displayContent = {
  versionType: 'versionManagement.auditVersion',
  date: 'versionManagement.auditDate'
};
export default {
  emits: ['refresh'],
  name: 'AuditVersion',
  components: { VersionDetail },
  props: {
    auditVersions: Array
  },
  data() {
    return {
      displayContent
    };
  },
  methods: {
    handleOperate(value) {
      if (value.command === 'comfirmRelease') {
        this.release(value);
      }
      if (value.command === 'backToDevelop') {
        this.backToDevelop(value);
      }
      if (value.command === 'cancelAudit') {
        this.cancelAudit(value);
      }
    },
    release(value) {
      this.$confirm(
        this.$t('versionManagement.releaseTip', { version: value.version }),
        this.$t('public.tip'),
        {
          confirmButtonText: this.$t('public.confirm'),
          cancelButtonText: this.$t('public.cancel'),
          type: 'warning'
        }
      ).then(() => {
        this.comfirmRelease(value);
      });
    },
    comfirmRelease(value) {
      this.operateVersion(releaseVersion, value);
    },
    backToDevelop(value) {
      this.operateVersion(rollbackVersion, value);
    },
    cancelAudit(value) {
      this.operateVersion(cancelAuditVersion, value);
    },
    operateVersion(API, value) {
      API({
        mappId: value.mappId,
        mappVersionId: value.mappVersionId
      }).then(resp => {
        if (resp.data.type === 'SUCCESS') {
          this.$message({
            message: this.$t('public.operateSuccess'),
            type: 'success'
          });
          this.$emit('refresh', value);
          return;
        }
        this.$message({
          message: resp.data.message,
          type: 'error'
        });
      });
    }
  },
  computed: {
    versionInfo() {
      const operationList = [
        {
          prop: 'backToDevelop',
          i18n: 'versionManagement.backToDevelop',
          visible: value => {
            if (!value) {
              return false;
            }
            return (
              value.approveStatus === APPROVE_STATUS.FINISH &&
              value.passFlag === PASS_FLAG.N
            );
          }
        },
        {
          prop: 'comfirmRelease',
          i18n: 'versionManagement.comfirmRelease',
          visible: value => {
            if (!value) {
              return false;
            }
            return (
              value.approveStatus === APPROVE_STATUS.FINISH &&
              value.passFlag === PASS_FLAG.Y
            );
          }
        },
        {
          prop: 'cancelAudit',
          i18n: 'versionManagement.cancelAudit',
          visible: value => {
            if (!value) {
              return false;
            }
            return value.approveStatus === APPROVE_STATUS.NEW;
          }
        }
      ];
      return this.auditVersions?.map(item => {
        return {
          mappId: item.mappId,
          mappVersionId: item.mappVersionId,
          version: item.version,
          accountName: item.accountName,
          desc: item.versionDesc,
          date: item.auditDate,
          operationList: operationList,
          approveStatus: item.approveStatus,
          passFlag: item.passFlag
        };
      });
    }
  }
};
</script>
