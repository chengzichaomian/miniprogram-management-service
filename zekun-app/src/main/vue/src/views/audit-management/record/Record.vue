<template>
  <div class="right-content">
    <div class="breadcrumb">
      <breadcrumb :breadcrumbData="breadcrumbData" class="ml20" />
    </div>
    <div class="table-content">
      <el-row class="el-align-end">
        <div class="search">
          <el-input
            :placeholder="$t('auditDetail.recordPlaceholder')"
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
import { queryAuditRecordList } from '@/api';
import { FILTER_TYPE, AUDIT_STATUS } from '@/constants';

const breadcrumbData = [
  { path: '', name: 'headerBar.operationManagement' },
  {
    path: '',
    name: 'leftSider.auditManagement'
  },
  {
    path: '/page/management/auditManagement/record',
    name: 'leftSider.record'
  }
];
export default {
  name: 'Record',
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
      FILTER_TYPE,
      AUDIT_STATUS
    };
  },
  methods: {
    /**
     * 更改pageSize
     */
    handlePageSizeChange(val) {
      this.handleSizeChangeMixin(val, queryAuditRecordList);
    },
    /**
     * 更改当前页
     */
    handlePageChange(val) {
      this.handleCurrentChangeMixin(val, queryAuditRecordList);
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
      this.tableDataFilterMixin(queryAuditRecordList);
    },
    getColumnData() {
      return [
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
          prop: 'version',
          i18n: 'record.versionInfo',
          minWidth: '50px',
          align: 'left',
          type: 'label',
          filter: { type: this.FILTER_TYPE.INPUT }
        },
        {
          prop: 'passFlag',
          i18n: 'auditDetail.auditStatus',
          minWidth: '50px',
          align: 'left',
          type: 'label',
          option: this.AUDIT_STATUS
        },
        {
          prop: 'createTime',
          i18n: 'public.createDate',
          minWidth: '100px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'approveOpinion',
          i18n: 'auditDetail.auditOpinion',
          minWidth: '100x',
          align: 'left',
          type: 'label'
        }
      ];
    }
  },
  created() {
    this.tableRefresh(queryAuditRecordList);
    this.columnData = this.getColumnData().map(item => {
      return { ...item, searchValue: '', searchTempValue: '' };
    });
  }
};
</script>
