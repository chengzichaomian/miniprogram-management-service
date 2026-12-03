<template>
  <div>
    <version-detail
      :displayContent="displayContent"
      :versionInfo="versionInfo"
      @handleOperate="handleOperate($event)"
    />
    <el-dialog
      :title="$t('versionManagement.offlineConfirm')"
      v-model="confirmFormVisible"
    >
      <el-form :model="form" :rules="rules" ref="form">
        <el-form-item
          :label="$t('versionManagement.offlineReason')"
          prop="offlineReason"
        >
          <div class="el-grow-item">
            <el-input
              type="textarea"
              :rows="3"
              :placeholder="$t('public.placeholder')"
              v-model="form.offlineReason"
              :maxlength="2000 - descEnterNum"
              @input="handleValue"
              resize="none"
            >
            </el-input>
            <span class="textareaNum">{{
              form.offlineReason.length + descEnterNum + '/2000'
            }}</span>
          </div>
        </el-form-item>
      </el-form>
      <div style="color: red">
      <el-icon><warning /></el-icon>
        {{ $t('versionManagement.offlineTip') }}
      </div>
      <template v-slot:footer>
        <div class="dialog-footer">
          <el-button @click="cancel" :disabled="loading">{{
            $t('public.cancel')
          }}</el-button>
          <el-button
            type="primary"
            @click="confirmOffline('form')"
            :loading="loading"
            >{{ $t('public.confirm') }}</el-button
          >
        </div>
      </template>
    </el-dialog>
  </div>
</template>
<script>
import VersionDetail from '@/components/common/VersionDetail.vue';
import { offlineVersion, backToPreVersion } from '@/api';
import { mixins } from '@/components/mixins';

const displayContent = {
  versionType: 'versionManagement.onlineVersion',
  date: 'versionManagement.onlineDate'
};
export default {
  emits: ['refresh'],
  name: 'OnlineVersion',
  components: { VersionDetail },
  mixins: [mixins],
  props: {
    onlineVersions: Array
  },
  data() {
    return {
      loading: false,
      displayContent,
      confirmFormVisible: false,
      form: {
        offlineReason: ''
      },
      versionData: {}
    };
  },
  methods: {
    cancel() {
      this.confirmFormVisible = false;
      this.form.offlineReason = '';
    },
    handleOperate(value) {
      const fn = this[value.command];
      fn && fn(value);
    },
    backToPre(value) {
      const data = {
        mappVersionId: value.mappVersionId,
        mappId: value.mappId,
        lastVersionId: value.lastVersionId
      };
      this.operateVersion(backToPreVersion, data);
    },
    offline(value) {
      this.versionData.mappVersionId = value.mappVersionId;
      this.versionData.mappId = value.mappId;
      this.confirmFormVisible = true;
    },
    confirmOffline(formName) {
      this.loading = true;
      const data = Object.assign(this.versionData, {
        offlineReason: this.form.offlineReason
      });
      this.$refs[formName].validate(valid => {
        if (valid) {
          this.operateVersion(offlineVersion, data);
        } else {
          this.loading = false;
        }
      });
    },
    operateVersion(API, value) {
      API(value)
        .then(resp => {
          this.loading = false;
          if (resp.data.type === 'SUCCESS') {
            this.$message({
              message: this.$t('public.operateSuccess'),
              type: 'success'
            });
            this.$emit('refresh', value);
            this.confirmFormVisible = false;
            return;
          }
          this.$message({
            message: resp.data.message,
            type: 'error'
          });
        })
        .catch(error => {
          this.loading = false;
        });
    }
  },
  computed: {
    rules() {
      return {
        offlineReason: [this.textareaValidator(this.form.offlineReason)]
      };
    },
    versionInfo() {
      const operationList = [
        {
          prop: 'backToPre',
          i18n: 'versionManagement.backToPre',
          visible: value => {
            return value.backToPreFlag;
          }
        },
        {
          prop: 'offline',
          i18n: 'versionManagement.offline',
          visible: () => {
            return true;
          }
        }
      ];
      return this.onlineVersions?.map(item => {
        return {
          mappId: item.mappId,
          mappVersionId: item.mappVersionId,
          version: item.version,
          accountName: item.accountName,
          desc: item.versionDesc,
          date: item.onlineDate,
          operationList: operationList,
          lastVersionId: item.lastVersionId,
          backToPreFlag: item.lastVersionId?.length ? true : false
        };
      });
    }
  }
};
</script>
