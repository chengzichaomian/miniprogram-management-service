<template>
  <div class="tableContainer">
    <el-table
      v-loading="tableInfo.loading"
      element-loading-spinner="el-icon-loading"
      :element-loading-text="$t('public.loading')"
      :data="tableInfo.tableData"
      border
      tooltip-effect="light"
      :height="tableInfo.tableHeight || 'auto'"
      :empty-text="$t('public.emptyText')"
    >
      <template v-for="item in tableInfo.columnData" :key="item.prop">
        <el-table-column
          :prop="item.prop"
          :label="$t(item.i18n)"
          :align="item.align"
          :min-width="item.minWidth"
          :show-overflow-tooltip="true"
          v-if="item.type === 'label'"
        >
          <template v-slot:header="scope">
            <p class="tableHeader" :title="$t(item.i18n)">
              {{ $t(item.i18n) }}
              <el-popover
                v-if="item.filter && item.filter.type === FILTER_TYPE.SELECT"
                placement="bottom-start"
                width="260"
                trigger="click"
                @hide="hideSearch(item, scope)"
              >
                <template v-slot:reference>
                  <el-icon>
                    <el-icon-caret-bottom v-if="item.searchValue" />
                    <el-icon-arrow-down v-else />
                  </el-icon>
                </template>
                <el-select
                  :teleported="false"
                  multiple
                  collapse-tags
                  size="small"
                  :placeholder="$t('public.filterContent')"
                  clearable
                  v-model="item.searchTempValue"
                  @clear="tableSearch(item)"
                  @change="tableSearch(item)"
                  style="width: 233px"
                  filterable
                >
                  <el-option
                    v-for="ele in item.filter.options"
                    :key="ele.value"
                    :label="$t(ele.label)"
                    :value="ele.value"
                  >
                  </el-option>
                </el-select>
              </el-popover>
              <el-popover
                v-if="item.filter && item.filter.type === FILTER_TYPE.INPUT"
                placement="bottom-start"
                width="280"
                trigger="click"
                @hide="hideSearch(item, scope)"
              >
                <template v-slot:reference>
                  <el-icon>
                    <el-icon-caret-bottom v-if="item.searchValue" />
                    <el-icon-arrow-down v-else />
                  </el-icon>
                </template>
                <el-input
                  size="small"
                  :placeholder="$t('public.filterContent')"
                  v-model="item.searchTempValue"
                  clearable
                  @clear="tableSearch(item)"
                  @keyup.enter="tableSearch(item)"
                  width="260"
                  maxlength="100"
                >
                  <template v-slot:append>
                    <el-button
                      icon="el-icon-search"
                      @click="tableSearch(item)"
                    ></el-button>
                  </template>
                </el-input>
              </el-popover>
            </p>
          </template>
          <template v-slot="{ row }">
            <span
              v-if="
                item.filter &&
                item.filter.type === FILTER_TYPE.SELECT &&
                item.filter.options.length !== 0
              "
            >
              {{ $t(labelI18n(item.filter.options, row[item.prop])) }}
            </span>
            <span v-else-if="item.prop === 'createTime'">
              {{ formatDate(row[item.prop]) }}
            </span>
            <div
              class="ratings-wrapper"
              v-else-if="item.prop === 'mappAverageRatings'"
            >
              <span style="margin-right: 10px">{{
                row[item.prop].toFixed(1)
              }}</span>
              <el-rate v-model="row[item.prop]" disabled text-color="#ff9900" />
            </div>
            <div class="ratings-wrapper" v-else-if="item.prop === 'mappRating'">
              <el-rate v-model="row[item.prop]" disabled text-color="#ff9900" />
            </div>
            <span v-else-if="item.option">
              {{ $t(labelI18n(item.option, row[item.prop])) }}
            </span>
            <span v-else-if="item.prop === 'mappName'" class="mini-app-name">
              {{ row[item.prop] }}
            </span>
            <span v-else>
              {{ row[item.prop] }}
            </span>
          </template>
        </el-table-column>
        <el-table-column
          :label="$t(item.i18n)"
          :width="item.minWidth"
          v-if="item.type === 'operate'"
        >
          <template v-slot="scope">
            <template
              v-for="operation in item.operationList"
              :key="operation.prop"
            >
              <el-button
                type="text"
                v-if="
                  operation.visible(scope.row) && operation.type === 'button'
                "
                @click="operation.callback(scope.row)"
                :disabled="operation.disabled(scope.row)"
                >{{ $t(operation.i18n) }}</el-button
              >
              <el-dropdown
                v-if="
                  operation.type === 'dropdown' && operation.visible(scope.row)
                "
                @command="handleCommand($event, scope.row)"
                style="margin-left: 15px"
              >
                <span class="el-dropdown-link">
                  {{ $t('public.more')
                  }}<el-icon style="margin-left: 5px"
                    ><el-icon-arrow-down
                  /></el-icon>
                </span>
                <template v-slot:dropdown>
                  <el-dropdown-menu>
                    <template
                      v-for="command in operation.moreOptions"
                      :key="command.prop"
                    >
                      <el-dropdown-item
                        :command="command.prop"
                        v-if="command.visible(scope.row)"
                        >{{ $t(command.i18n) }}</el-dropdown-item
                      >
                    </template>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
          </template>
        </el-table-column>
      </template>
    </el-table>
    <el-pagination
      v-if="tableInfo.pageData"
      background
      layout="total,sizes,prev, pager, next"
      :total="tableInfo.pageData.total"
      :current-page="tableInfo.pageData.page"
      :page-sizes="tableInfo.pageData.pageOption"
      :page-size="tableInfo.pageData.pageSize"
      style="float: right"
      class="pt-16"
      @current-change="handleCurrentChange"
      @size-change="handleSizeChange"
    />
  </div>
</template>
<script>
import { FILTER_TYPE } from '@/constants';
import { labelI18n, formatDate } from '@/utils';

export default {
  emits: [
    'pageChange',
    'pageSizeChange',
    'dropdownCommand',
    'tableSearch',
    'hideSearch'
  ],
  name: 'ZekunTable',
  props: {
    tableInfo: Object
  },
  data() {
    return {
      FILTER_TYPE
    };
  },
  methods: {
    formatDate,
    labelI18n,
    handleCurrentChange(page) {
      this.$emit('pageChange', page);
    },
    handleSizeChange(page) {
      this.$emit('pageSizeChange', page);
    },
    handleCommand(command, rowData) {
      this.$emit('dropdownCommand', { ...rowData, command });
    },
    tableSearch(data) {
      this.$emit('tableSearch', data);
    },
    hideSearch(data) {
      this.$emit('hideSearch', data);
    }
  }
};
</script>
<style scoped>
.ratings-wrapper {
  display: flex;
  align-items: center;
  color: #f7ba2a;
  font-weight: bold;
}
</style>
