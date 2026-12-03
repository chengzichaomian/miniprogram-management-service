<template>
  <div class="container">
    <div class="breadcrumb">
      <breadcrumb :breadcrumbData="breadcrumbData" class="ml20" />
    </div>
    <div class="table-content">
      <el-row
        style="padding:30px"
        v-if="$store.configInfo.miniAppConfigInfo.signature"
      >
        <el-button
          icon="RefreshRight"
          type="primary"
          @click="updateKeyConfirm"
          >{{ $t('configManagement.updateKey') }}</el-button
        >
        <el-tooltip
          :content="$t('configManagement.updateKeyTip')"
          placement="right-start"
          effect="light"
        >
          <el-icon color="#E6A23C" class="icon-position"
            ><QuestionFilled
          /></el-icon>
        </el-tooltip>
      </el-row>
    </div>
    <div>
      <el-dialog
        v-model="dialogVisible"
        :title="$t('public.tip')"
        width="30%"
        :before-close="handleClose"
      >
        <span>{{ $t('configManagement.confirmContent') }}</span>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="handleClose">{{
              $t('public.cancel')
            }}</el-button>
            <el-button type="primary" @click="confirm">
              {{ $t('public.confirm') }}
            </el-button>
          </span>
        </template>
      </el-dialog>
    </div>
  </div>
</template>
<script>
import { mixins } from '@/components/mixins';
import Breadcrumb from '@/components/common/Breadcrumb.vue';
import { updateKeyInfo } from '@/api';

const breadcrumbData = [
  { path: '', name: 'headerBar.operationManagement' },
  {
    path: '/page/management/configManagement',
    name: 'leftSider.configManagement'
  }
];
export default {
  name: 'ConfigManagement',
  mixins: [mixins],
  components: {
    Breadcrumb
  },
  data() {
    return {
      dialogVisible: false,
      breadcrumbData
    };
  },
  methods: {
    updateKeyConfirm() {
      this.dialogVisible = true;
    },
    handleClose() {
      this.dialogVisible = false;
    },
    confirm() {
      updateKeyInfo()
        .then(rsp => {
          this.dialogVisible = false;
          if (rsp.data.type === 'SUCCESS') {
            this.$message({
              message: this.$t('public.operateSuccess'),
              type: 'success'
            });
            return;
          }
          this.$message({
            message: rsp.data.message,
            type: 'error'
          });
        })
        .catch(() => {
          this.dialogVisible = false;
        });
    }
  }
};
</script>
<style scoped>
.icon-position {
  padding: 8px 0px 8px 8px;
}
</style>
