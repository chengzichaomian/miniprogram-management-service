<template>
  <div>
    <el-row class="box-header">
      <div class="left-title">
        <h2 :title="$t('headerBar.appCenter')">
          {{ $t('headerBar.appCenter') }}
        </h2>
      </div>
      <div class="right-title">
        <el-input
          :placeholder="$t('public.appSearchPlaceholder')"
          v-model="searchValue"
          :class="
            screenWidth === 1920 ? 'search-1080input' : 'search-input'
          "
          clearable
          @change="searchChange"
          maxlength="100"
        >
          <template v-slot:append>
            <el-button
              icon="el-icon-search"
              @click="searchChange"
            ></el-button> </template
        ></el-input>
       
      </div>
    </el-row>
    <el-row class="app-list">
      <el-card class="box-card" @click="createApp">
        <div class="create-app">
          <el-icon class="plus-icon"> <el-icon-plus /> </el-icon
          >{{ $t('appList.createApp') }}
        </div>
      </el-card>
      <el-card
        class="box-card"
        v-for="appInfo in tableData"
        :key="appInfo.mappId"
        @click="viewAppDetail(appInfo)"
      >
        <div
          style="float: right"
          v-if="appInfo.ownerAccountId === $store.currentAccountId"
        >
          <el-icon style="position: absolute" :title="$t('public.delete')">
            <el-icon-delete @click.stop="deleteAppPopover(appInfo)" />
          </el-icon>
        </div>
        <div style="float: left">
          <div class="logo-detail">
            <img class="appLogo" :src="appInfo.mappLogo" alt="" />
            <p
              class="text-overhidden"
              style="width: 165px;flex: 1 1 auto;white-space: pre;"
              :title="appInfo.mappName"
            >
              {{ appInfo.mappName }}
            </p>
            <div
              class="ratings"
              :class="appInfo.mappAverageRatings === 5 ? 'full-ratings' : ''"
            >
              <el-icon style="margin-right: 2px;">
                <StarFilled />
              </el-icon>
              <div>
                {{ $t('appRatings.ratings') }}:
                {{ appInfo.mappAverageRatings.toFixed(1) }}
              </div>
            </div>
          </div>
          <p
            class="text-overhidden"
            :title="appInfo.mappId"
            style="margin-left: 50px"
          >
            {{ appInfo.mappId }}
          </p>
          <p style="margin-left: 50px">
            {{
              $t('appList.appStatus', {
                status: $t(labelI18n(RELEASE_STATUS, appInfo.releaseStatus))
              })
            }}
          </p>
          <div style="margin-left: 50px" class="text-overhidden">
            {{ $t('appList.hostAppId') }}:
            {{ appInfo.hostAppInfo.hostAppName }}
          </div>
          <p style="margin-left: 50px">
            {{
              $t('appList.createDate', {
                createDate: formatDay(appInfo.createTime)
              })
            }}
          </p>
        </div>
      </el-card> </el-row
    ><el-row class="pagination el-align-end">
      <el-pagination
        background
        layout="total,sizes, prev, pager, next"
        :total="pageData.total"
        :current-page="pageData.page"
        :page-sizes="pageData.pageOption"
        :page-size="pageData.pageSize"
        class="pagination"
        @current-change="handleCurrentChange"
        @size-change="handleSizeChange"
      />
    </el-row>
    <create-app-modal
      ref="createApp"
      @closeDialog="closeDialog"
      @handleUpdate="confirm($event)"
      :load="loading"
    />
  </div>
</template>
<script>
import CreateAppModal from './CreateApp.vue';
import { getCurrentInstance } from 'vue';
import { queryAllAppInfo, createMiniApp, deleteApp } from '@/api';
import { labelI18n, formatDay } from '@/utils';
import { mixins } from '@/components/mixins';
import { RELEASE_STATUS } from '@/constants';

export default {
  name: 'AppList',
  mixins: [mixins],
  components: { CreateAppModal },
  data() {
    return {
      loading: false,
      screenWidth: window.innerWidth,
      searchValue: '',
      RELEASE_STATUS,
      currentLocale: 'zh'
    };
  },
  methods: {
    labelI18n,
    formatDay,
    handleSizeChange(val) {
      this.handleSizeChangeMixin(val, queryAllAppInfo);
    },
    handleCurrentChange(val) {
      this.handleCurrentChangeMixin(val, queryAllAppInfo);
    },
    /**
     * 根据名称搜索应用
     *
     */
    searchChange() {
      this.tableRefresh(queryAllAppInfo, { mappName: this.searchValue.trim() });
    },
    /**
     * 创建应用
     */
    createApp() {
      this.$nextTick(() => this.setDialogVisible(true));
    },
    /**
     * 打开或关闭添加应用弹框
     */
    setDialogVisible(visible) {
      this.$refs.createApp.setDialogVisible(visible);
    },
    /**
     * 关闭添加应用弹框
     */
    closeDialog() {
      this.$nextTick(() => this.setDialogVisible(false));
    },
    /**
     * 确定添加应用
     */
    confirm(value) {
      this.loading = true;
      const form = new FormData();
      form.append('mappName', value.appName);
      form.append('mappLogo', value.appLogo.raw);
      form.append('mappDesc', value.appDesc);
      form.append('hostAppId', value.hostAppId);
      createMiniApp(form)
        .then(rsp => {
          this.loading = false;
          if (rsp.data?.type === 'SUCCESS') {
            this.$message({
              message: this.$t('public.operateSuccess'),
              type: 'success'
            });
            this.closeDialog();
            this.$router.push({ path: `/miniprogram/${rsp.data.data}/` });
            return;
          }
          this.$message({
            message: rsp.data?.message || '',
            type: 'error'
          });
        })
        .catch(error => {
          this.loading = false;
        });
    },
    /**
     * 查看小程序信息
     */
    viewAppDetail(appInfo) {
      this.$router.push({ path: `/miniprogram/${appInfo.mappId}` });
      sessionStorage.setItem('mappAverageRatings', appInfo.mappAverageRatings);
    },
    confirmDelete(appInfo) {
      deleteApp({ mappId: appInfo.mappId }).then(res => {
        if (res.data.type === 'SUCCESS') {
          this.$message({
            message: this.$t('public.operateSuccess'),
            type: 'success'
          });
          this.tableRefresh(queryAllAppInfo);
          return;
        }
        this.$message({
          message: res.data.message,
          type: 'error'
        });
      });
    },
    deleteAppPopover(appInfo) {
      this.$confirm(
        this.$t('appList.deleteAppTip', { mappName: appInfo.mappName }),
        this.$t('public.tip'),
        {
          confirmButtonText: this.$t('public.confirm'),
          cancelButtonText: this.$t('public.cancel'),
          type: 'warning'
        }
      ).then(() => {
        this.confirmDelete(appInfo);
      });
    },
    editApp(appInfo) {
      this.$store.isFirstLoad = true;
      this.$router.push(`/miniprogram/${appInfo.mappId}/settings/basicInfo`);
    },

    /**
     * 阻止点击穿透
     */
    preventClick() {}
  },
  created() {
    this.pageData.pageOption = [10, 20];
    this.tableRefresh(queryAllAppInfo);
    const app = getCurrentInstance().appContext;
    if (app.config.globalProperties.$store.language) {
      this.currentLocale = app.config.globalProperties.$store.language.slice(
        0,
        2
      );
    }
  }
};
</script>

<style scoped>
.ratings {
  display: flex;
  color: #ffa401;
  align-items: center;
  flex: 0 0 auto;
}

.full-ratings {
  color: #ec4421;
}

.card-endIcon {
  position: absolute;
  top: 8px;
  left: -6px;
  height: 40px;
  width: 40px;
}

.logo-detail {
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
  width: 300px;
}

.box-header {
  padding: 17px 10px 0 10px;
  font-size: 0;
}

.left-title {
  width: 50%;
  display: inline-block;
  text-align: left;
  color: #36383c;
  font-size: 14px;
  vertical-align: top;
}

.left-title h2 {
  font-size: 20px;
  color: #000000;
  letter-spacing: 0;
  margin: 20px 0 17px 0 !important;
  font-weight: normal;
  font-family: MicorsoftYaHei;
}

.right-title {
  height: 64px;
  line-height: 64px;
  display: flex;
  justify-content: flex-end;
  width: 50%;
  text-align: right;
}

.notify-wrap {
  margin: 24px 4px 0 6px;
  line-height: normal;
}

.app-list {
  width: 100%;
  margin-top: 30px;
}

.box-card {
  height: 233px;
  width: 353px;
  margin: 10px;
  float: left;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
}

.box-card >>> .el-card__body {
  position: relative;
}

.search-input {
  width: 40%;
  margin: 24px 4px 0px 0px;
}

.search-1080input {
  width: 50%;
  margin: 24px 4px 0px 0px;
}

.plus-icon {
  margin-right: 10px;
}

.create-app {
  font-size: 20px;
  cursor: pointer;
}

.pagination {
  margin: 20px 4px 20px 0;
  text-align: right;
}

.appLogo {
  width: 40px;
  height: 40px;
  margin-right: 10px;
  flex: 0 0 auto;
}

.card-logo {
  float: left;
  margin-right: 10px;
}
</style>
