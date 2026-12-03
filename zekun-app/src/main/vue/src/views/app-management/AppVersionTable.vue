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
import { queryAppVersionByID } from '@/api';

export default {
  name: 'AppVersionTable',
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
      this.handleSizeChangeMixin(val, queryAppVersionByID);
    },
    /**
     * 更改当前页
     */
    handlePageChange(val) {
      this.handleCurrentChangeMixin(val, queryAppVersionByID);
    },
    getColumnData() {
      return [
        {
          prop: 'version',
          i18n: 'appDetail.version',
          minWidth: '100px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'versionStatus',
          i18n: 'appDetail.versionStatus',
          minWidth: '50px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'versionDesc',
          i18n: 'appDetail.versionDesc',
          minWidth: '100px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'createTime',
          i18n: 'appDetail.updateTime',
          minWidth: '100px',
          align: 'left',
          type: 'label'
        }
      ];
    }
  },
  created() {
    const data = { mappId: this.$route.params?.mappId };
    this.tableRefresh(queryAppVersionByID, data);
    this.columnData = this.getColumnData().map(item => {
      return { ...item, searchValue: '', searchTempValue: '' };
    });
  }
};
</script>
