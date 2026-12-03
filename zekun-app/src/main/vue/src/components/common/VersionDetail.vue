<template>
  <div>
    <el-card class="box-card" shadow="never">
      <template v-slot:header>
        <div class="clearfix">
          <span class="card-header">{{ $t(displayContent.versionType) }}</span>
        </div>
      </template>
      <template v-if="!versionInfo || versionInfo.length === 0">
        <div class="empty">{{ $t('versionManagement.emptyDesc') }}</div>
      </template>
      <template v-else>
        <el-row v-for="(item, index) in versionInfo" :key="item.version">
          <div class="version-detail">
            <div class="mr80" style="width:100px">
              <div class="primary-title">
                {{ $t('versionManagement.version') }}
              </div>
              <div class="mt20 version" :title="item.version">
                {{ item.version }}
              </div>
              <div class="mt20" v-if="item.approveStatus || item.versionStatus">
                <el-tag
                  type="warning"
                  v-if="item.approveStatus === APPROVE_STATUS.NEW"
                  >{{ $t('versionManagement.inReview') }}
                </el-tag>
                <el-tag
                  type="success"
                  v-if="
                    item.approveStatus === APPROVE_STATUS.FINISH &&
                      item.passFlag === PASS_FLAG.Y
                  "
                  >{{ $t('versionManagement.Approved') }}
                </el-tag>
                <el-tag
                  type="danger"
                  v-if="
                    item.approveStatus === APPROVE_STATUS.FINISH &&
                      item.passFlag === PASS_FLAG.N
                  "
                  >{{ $t('versionManagement.Rejected') }}
                </el-tag>
                <el-tag
                  v-if="item.versionStatus === 'TRIAL'"
                  @click="viewQrcode(item)"
                  class="trial"
                  >{{ $t('versionManagement.trial') }}
                </el-tag>
              </div>
            </div>
            <div class="content-layout">
              <div class="mr20 primary-title">
                <div class="mb10">{{ $t('versionManagement.publisher') }}</div>
                <div class="mb10">{{ $t(displayContent.date) }}</div>
                <div class="mb10">
                  {{ $t('appletList.versionDesc') }}
                </div>
              </div>
              <div class="mr20 line-height">
                <el-tooltip
                  :content="item.accountName"
                  placement="right"
                  effect="light"
                >
                  <div class="mb10 min-height">
                    {{ item.accountName }}
                  </div>
                </el-tooltip>
                <el-tooltip
                  :content="formatDate(item.date)"
                  placement="right"
                  effect="light"
                >
                  <div class="mb10 min-height">
                    {{ formatDate(item.date) }}
                  </div>
                </el-tooltip>

                <el-tooltip placement="right-start" effect="light">
                  <template #content >
                    <div class="tooltip-desc">{{ item.desc }}</div>
                  </template>
                  <div class="mb10 min-height test">
                    {{ textLengthCheck(item.desc) }}
                  </div>
                </el-tooltip>
              </div>
            </div>
            <div
              class="operation"
              v-if="item.operationList && item.operationList.length > 0"
            >
              <el-dropdown
                split-button
                type="primary"
                @command="handleCommand($event, item)"
                style="margin-left:15px"
              >
                {{ $t('public.action') }}
                <template v-slot:dropdown>
                  <el-dropdown-menu>
                    <template
                      v-for="command in item.operationList"
                      :key="command.prop"
                    >
                      <el-dropdown-item
                        :command="command.prop"
                        v-if="command.visible(item)"
                        >{{ $t(command.i18n) }}</el-dropdown-item
                      >
                    </template>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
          <el-divider
            v-if="versionInfo && index != versionInfo.length - 1"
          ></el-divider>
        </el-row>
      </template>
    </el-card>
  </div>
</template>
<script>
import { formatDate } from '@/utils';
import { APPROVE_STATUS, PASS_FLAG } from '@/constants';
import { mixins } from '@/components/mixins';
export default {
  emits: ['handleOperate', 'viewQrcode'],
  name: 'VersionDetail',
  props: {
    displayContent: Object,
    versionInfo: Array
  },
  mixins: [mixins],
  data() {
    return {
      APPROVE_STATUS,
      PASS_FLAG
    };
  },
  methods: {
    formatDate,
    // 处理操作
    handleCommand(command, version) {
      this.$emit('handleOperate', { ...version, command });
    },
    viewQrcode(value) {
      this.$emit('viewQrcode', value);
    }
  }
};
</script>
<style scoped>
.tooltip-desc{
  max-width:800px;
}
.box-card {
  height: 100%;
  opacity: 1;
  background-color: #ffffff;
  border-radius: 0px 4px 4px 0px;
  margin-bottom: 20px;
}
.version-detail {
  display: flex;
  justify-content: flex-start;
  margin: 5px 40px 5px 10px;
  flex-grow: 1;
}
.line-height {
  line-height: 22px;
}
.min-height {
  min-height: 22px;
  text-overflow: ellipsis;
  overflow: hidden;
  max-width: 600px;
}
.operation {
  margin-left: auto;
}
.content-layout {
  display: flex;
  justify-content: flex-start;
}
.primary-title {
  color: rgb(177, 174, 174);
  line-height: 22px;
  white-space: nowrap;
}
.version {
  font-size: 20px;
  text-overflow: ellipsis;
  overflow: hidden;
}
.empty {
  height: 60px;
  line-height: 60px;
  text-align: center;
}
.trial {
  cursor: pointer;
}
</style>
