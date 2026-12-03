<template>
  <div class="right-content">
    <div class="breadcrumb">
      <breadcrumb :breadcrumbData="breadcrumbData" class="ml20" />
    </div>
    <div class="table-content">
      <el-row class="el-align-end">
        <div class="search">
          <el-input
            :placeholder="$t('auditDetail.placeholder')"
            suffix-icon="el-icon-search"
            v-model="searchValue"
            style="width: 350px"
            @change="searchChange"
            @keyup.enter="searchChange"
            maxlength="100"
          ></el-input>
        </div>
      </el-row>
      <el-row class="zekun-table">
        <zekun-table
          :tableInfo="{ tableData, columnData, loading, pageData }"
          @pageChange="handlePageChange($event)"
          @pageSizeChange="handlePageSizeChange($event)"
          @tableSearch="tableSearch($event)"
          @hideSearch="hideSearch($event)"
      /></el-row>
    </div>
  </div>
</template>
<script>
import { mixins } from '@/components/mixins';
import ZekunTable from '@/components/common/ZekunTable.vue';
import Breadcrumb from '@/components/common/Breadcrumb.vue';
import { queryAuditAppList } from '@/api';
import { APP_STATUS, FILTER_TYPE, APPROVE_STATUS_I18N } from '@/constants';

const breadcrumbData = [
  { path: '', name: 'headerBar.operationManagement' },
  {
    path: '',
    name: 'leftSider.auditManagement'
  },
  {
    path: '/page/management/auditManagement/audit/Audit',
    name: 'leftSider.audit'
  }
];
export default {
  name: 'Audit',
  mixins: [mixins],
  components: {
    ZekunTable,
    Breadcrumb
  },
  data() {
    return {
      columnData: [],
      searchValue: '',
      breadcrumbData,
      APP_STATUS,
      FILTER_TYPE
    };
  },
  methods: {
    /**
     * 更改pageSize
     */
    handlePageSizeChange(val) {
      this.handleSizeChangeMixin(val, queryAuditAppList);
    },
    /**
     * 更改当前页
     */
    handlePageChange(val) {
      this.handleCurrentChangeMixin(val, queryAuditAppList);
    },
    /**
     * 模糊匹配
     */
    searchChange() {
      this.param = { searchValue: this.searchValue.trim() };
      this.tableDataFilter();
    },
    /**
     * 获取表格表头设置数据
     */
    tableDataFilter() {
      this.tableDataFilterMixin(queryAuditAppList);
    },
    viewDetail(val) {
      this.$router.push({
        path: `/page/management/auditManagement/audit/detail/${val.mappId}`
      });
    },
    getColumnData() {
      return [
        {
          prop: 'userName',
          i18n: 'versionManagement.accountName',
          minWidth: '100px',
          align: 'left',
          type: 'label',
          filter: { type: this.FILTER_TYPE.INPUT }
        },
        {
          prop: 'mappName',
          i18n: 'appManagement.appName',
          minWidth: '100px',
          align: 'left',
          type: 'label',
          filter: { type: this.FILTER_TYPE.INPUT }
        },
        {
          prop: 'mappId',
          i18n: 'appManagement.appId',
          minWidth: '100px',
          align: 'left',
          type: 'label',
          filter: { type: this.FILTER_TYPE.INPUT }
        },
        {
          prop: 'onlineVersion',
          i18n: 'versionManagement.onlineVersion',
          minWidth: '50px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'auditVersion',
          i18n: 'auditDetail.version',
          minWidth: '50px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'approveStatus',
          i18n: 'auditDetail.auditStatus',
          minWidth: '50px',
          align: 'left',
          type: 'label',
          option: APPROVE_STATUS_I18N
        },
        {
          prop: 'createTime',
          i18n: 'versionManagement.auditDate',
          minWidth: '100px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'operate',
          i18n: 'public.action',
          align: 'left',
          type: 'operate',
          minWidth: '150px',
          operationList: [
            {
              prop: 'view',
              i18n: 'versionManagement.audit',
              minWidth: '200px',
              callback: value => this.viewDetail(value),
              type: 'button',
              visible: value => {
                return true;
              },
              disabled: value => false
            }
          ]
        }
      ];
    }
  },
  created() {
    this.tableRefresh(queryAuditAppList);
    this.columnData = this.getColumnData().map(item => {
      return { ...item, searchValue: '', searchTempValue: '' };
    });
  }
};
</script>
<style>
.mini-app-name {
  white-space: pre;
}
</style>
