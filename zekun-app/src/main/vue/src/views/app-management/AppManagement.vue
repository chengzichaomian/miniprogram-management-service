<template>
  <div class="right-content">
    <div class="breadcrumb">
      <breadcrumb :breadcrumbData="breadcrumbData" class="ml20" />
    </div>
    <div class="table-content">
      <el-row class="el-align-end">
        <div class="search">
          <el-input
            :placeholder="$t('appManagement.placeholder')"
            suffix-icon="el-icon-search"
            v-model="searchValue"
            :style="{ width: diffStyle }"
            @change="searchChange"
            @keyup.enter="searchChange"
            maxlength="100"
          ></el-input>
        </div>
      </el-row>
      <el-row class="zekun-table">
        <zekun-table
          :tableInfo="{
            tableData,
            columnData,
            loading,
            pageData
          }"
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
import { queryAllApp, inactiveApp, activeApp } from '@/api';
import { APP_STATUS, FILTER_TYPE } from '@/constants';

const breadcrumbData = [
  { path: '', name: 'headerBar.operationManagement' },
  { path: '/page/management/appManagement', name: 'headerBar.appManagement' }
];

export default {
  name: 'AppManagement',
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
  computed: {
    diffStyle() {
      return window.innerWidth === 1920 ? 420 + 'px' : 380 + 'px';
    }
  },
  methods: {
    /**
     * 更改pageSize
     */
    handlePageSizeChange(val) {
      this.handleSizeChangeMixin(val, queryAllApp);
    },
    /**
     * 更改当前页
     */
    handlePageChange(val) {
      this.handleCurrentChangeMixin(val, queryAllApp);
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
      this.tableDataFilterMixin(queryAllApp);
    },
    viewDetail(val) {
      this.$router.push({
        path: `/page/management/appManagement/detail/${val.mappId}`
      });
    },
    inactiveApp(value) {
      this.$confirm(
        this.$t('appManagement.inactiveAppTip', {
          appName: value.mappName
        }),
        this.$t('public.tip'),
        {
          confirmButtonText: this.$t('public.confirm'),
          cancelButtonText: this.$t('public.cancel'),
          type: 'warning'
        }
      ).then(() => {
        inactiveApp({ mappId: value.mappId }).then(resp => {
          if (resp.data.type === 'SUCCESS') {
            this.$message({
              message: this.$t('public.operateSuccess'),
              type: 'success'
            });
            this.tableRefresh(queryAllApp);
            return;
          }
          this.$message({
            message: resp.data.message,
            type: 'error'
          });
        });
      });
    },
    activeApp(value) {
      activeApp({ mappId: value.mappId }).then(resp => {
        if (resp.data.type === 'SUCCESS') {
          this.$message({
            message: this.$t('public.operateSuccess'),
            type: 'success'
          });
          this.tableRefresh(queryAllApp);
          return;
        }
        this.$message({
          message: resp.data.message,
          type: 'error'
        });
      });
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
          type: 'label'
        },
        {
          prop: 'hostAppName',
          i18n: 'appList.hostAppId',
          minWidth: '100px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'status',
          i18n: 'appManagement.appStatus',
          minWidth: '100px',
          align: 'left',
          type: 'label',
          filter: { type: this.FILTER_TYPE.SELECT, options: this.APP_STATUS }
        },
        {
          prop: 'mappAverageRatings',
          i18n: 'appManagement.ratings',
          minWidth: '120px',
          type: 'label'
        },
        {
          prop: 'createTime',
          i18n: 'public.createDate',
          minWidth: '100px',
          align: 'left',
          type: 'label'
        },
        {
          prop: 'operate',
          i18n: 'public.action',
          minWidth: '180px',
          align: 'left',
          type: 'operate',
          operationList: [
            {
              prop: 'view',
              i18n: 'public.view',
              callback: value => this.viewDetail(value),
              disabled: value => false,
              type: 'button',
              visible: value => {
                return true;
              }
            },
            {
              prop: 'inactive',
              i18n: 'public.inactive',
              callback: value => {
                this.inactiveApp(value);
              },
              type: 'button',
              visible: value => {
                return true;
              },
              disabled: value => {
                if (!value) {
                  return false;
                }
                return value.status === 'INACTIVE';
              }
            },
            {
              prop: 'active',
              i18n: 'public.active',
              callback: value => {
                this.activeApp(value);
              },
              type: 'button',
              visible: value => {
                return true;
              },
              disabled: value => {
                if (!value) {
                  return false;
                }
                return value.status === 'ACTIVE';
              }
            }
          ]
        }
      ];
    }
  },
  created() {
    this.tableRefresh(queryAllApp).then(res => {
      this.tableData = this.tableData.map(item => {
        return { ...item, hostAppName: item.hostAppInfo.hostAppName };
      });
    });
    this.columnData = this.getColumnData().map(item => {
      return { ...item, searchValue: '', searchTempValue: '' };
    });
  }
};
</script>
