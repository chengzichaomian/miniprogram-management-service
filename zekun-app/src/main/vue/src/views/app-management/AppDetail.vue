<template>
  <div>
    <div class="breadcrumb">
      <breadcrumb :breadcrumbData="breadcrumbData" class="ml20" />
    </div>
    <el-card class="card-box" shadow="never">
      <template v-slot:header>
        <div class="clearfix">
          <span class="card-header">{{ $t('appDetail.basicInfo') }}</span>
        </div>
      </template>
      <el-form :inline="true" :model="formInline" label-width="150px">
        <el-row>
          <el-col :span="10">
            <el-form-item
              :label="$t('appDetail.appName')"
              :title="formInline.mappName"
            >
              <div class="el-form-item__content">
                {{ formInline.mappName }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="14">
            <el-form-item
              :label="$t('appDetail.appId')"
              :title="formInline.mappId"
            >
              <div class="el-form-item__content">
                {{ formInline.mappId }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="10">
            <el-form-item
              :label="$t('appDetail.appStatus')"
              :title="formInline.status"
            >
              <div class="el-form-item__content">
                {{ $t(labelI18n(APP_STATUS, formInline.status)) }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="14">
            <el-form-item
              :label="$t('appList.hostAppId')"
              :title="formInline.hostAppName"
              class="descFormItem"
            >
              {{ textLengthCheck(formInline.hostAppName, 100) }}
            </el-form-item>
          </el-col>
          <el-row style="width: 100%;">
            <el-col :span="14">
              <el-form-item
                :label="$t('appDetail.appDesc')"
                :title="formInline.mappDesc"
                class="descFormItem"
              >
                {{ textLengthCheck(formInline.mappDesc, 100) }}
              </el-form-item>
            </el-col>
          </el-row>
        </el-row>
      </el-form>
    </el-card>
    <el-card class="card-box" shadow="never">
      <template v-slot:header>
        <div class="clearfix">
          <span class="card-header">{{ $t('appDetail.versionInfo') }}</span>
        </div>
      </template>
      <app-version-table />
    </el-card>
    <el-card class="card-box" shadow="never">
      <template v-slot:header>
        <div class="clearfix">
          <span class="card-header">{{ $t('appDetail.memberInfo') }}</span>
        </div>
      </template>
      <app-account-table />
    </el-card>
  </div>
</template>
<script>
import { mixins } from '@/components/mixins';
import Breadcrumb from '@/components/common/Breadcrumb.vue';
import { queryAppBaseDetail } from '@/api';
import AppVersionTable from './AppVersionTable.vue';
import AppAccountTable from './AppAccountTable.vue';
import { APP_STATUS } from '@/constants';
import { labelI18n } from '@/utils';

const breadcrumbData = [
  { path: '/page/management', name: 'headerBar.operationManagement' },
  { path: '/page/management/appManagement', name: 'headerBar.appManagement' },
  {
    path: '/page/management/appManagement/detail/:mappId',
    name: 'headerBar.detail'
  }
];

export default {
  name: 'AppDetail',
  mixins: [mixins],
  components: {
    AppVersionTable,
    AppAccountTable,
    Breadcrumb
  },
  data() {
    return {
      breadcrumbData,
      formInline: {},
      mappId: '',
      APP_STATUS
    };
  },
  methods: {
    labelI18n
  },
  created() {
    const data = { mappId: this.$route.params?.mappId };
    queryAppBaseDetail(data).then(rsp => {
      if (rsp.data.type === 'SUCCESS') {
        const data = rsp.data.data;
        debugger
        this.formInline = {
          ...data,
          hostAppName: data.hostAppInfo.hostAppName
        };
      } else {
        this.$message({
          message: rsp.data?.message,
          type: 'error'
        });
      }
    });
  }
};
</script>

<style scoped>
.card-box {
  margin: 20px;
}
.el-form-item__content {
  width: 300px;
  text-overflow: ellipsis;
  white-space: nowrap;
  overflow: hidden;
}
.descFormItem >>> .el-form-item__content {
  max-width: 80%;
  word-break: break-word;
}
</style>
