<template>
  <el-row>
    <zekun-table
      :tableInfo="{
        tableData,
        columnData,
        loading,
        pageData,
        tableHeight: '400px'
      }"
      @pageChange="handlePageChange($event)"
      @pageSizeChange="handlePageSizeChange($event)"
      @tableSearch="tableSearch($event)"
      @hideSearch="hideSearch($event)"
  /></el-row>
</template>
<script>
import { mixins } from '@/components/mixins';
import ZekunTable from '@/components/common/ZekunTable.vue';
import { queryAppAccountByID } from '@/api';

export default {
  name: 'AppAccountTable',
  mixins: [mixins],
  components: {
    ZekunTable
  },
  data() {
    return {
      columnData: []
    };
  },
  methods: {
    /**
     * 更改pageSize
     */
    handlePageSizeChange(val) {
      this.handleSizeChangeMixin(val, queryAppAccountByID);
    },
    /**
     * 更改当前页
     */
    handlePageChange(val) {
      this.handleCurrentChangeMixin(val, queryAppAccountByID);
    },
    getColumnData() {
      return [
        {
          prop: 'memberAccountName',
          i18n: 'appDetail.accountName',
          minWidth: '100px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'tenantName',
          i18n: 'appDetail.tenantName',
          minWidth: '100px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'memberRole',
          i18n: 'appDetail.memberRule',
          minWidth: '100px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'status',
          i18n: 'appDetail.accountStatus',
          minWidth: '50px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'createTime',
          i18n: 'appDetail.createTime',
          minWidth: '100px',
          align: 'left',
          type: 'label'
        }
      ];
    }
  },
  created() {
    const data = { mappId: this.$route.params?.mappId };
    this.tableRefresh(queryAppAccountByID, data);
    this.columnData = this.getColumnData().map(item => {
      return { ...item, searchValue: '', searchTempValue: '' };
    });
  }
};
</script>
