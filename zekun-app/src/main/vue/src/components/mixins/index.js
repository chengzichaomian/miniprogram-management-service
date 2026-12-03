import { MENU_ICON, FILTER_TYPE, COMMA } from '@/constants';

export const mixins = {
  data() {
    return {
      descEnterNum: 0,
      loading: false,
      tableData: [],
      pageData: {
        page: 1,
        pageSize: 10,
        pageOption: [10, 20, 50],
        total: 0
      },
      filterParams: {},
      MENU_ICON,
      FILTER_TYPE,
      COMMA
    };
  },
  methods: {

    /**
     * 检查文本最大长度，超出进行缩略处理
     * @param {String} value
     * @param {Number} maxLen
     */
    textLengthCheck(value, maxLen = 300) {
      if (!value) {
        return '';
      }
      if (value.length > maxLen) {
        return value.slice(0, maxLen) + '...';
      }
      return value;
    },

    /**
     * 指定精度进行字节转换为MB
     * @param {Number} Size
     * @param {Number} fractionDigits
     */
    bytesToMB(Size, fractionDigits) {
      return parseFloat((Size / 1048576).toFixed(fractionDigits));
    },

    /**
     * 比较对象是否相同
     * @param {Object} obj1
     * @param {Object} obj2
     */
    isDifferentObj(obj1, obj2) {
      return Object.keys(obj1).some(keys => obj2[keys] !== obj1[keys]);
    },

    /**
     * 计算换行符个数
     * @param  val
     */
    handleValue(val) {
      this.clearValidate();
      let str = JSON.stringify(val);
      this.descEnterNum = str.split('\\n').length - 1;
    },

    /**
     * 切换pageSize
     * @param {*页数} val
     * @param {*接口} API
     */
    handleSizeChangeMixin(val, API) {
      this.pageData.pageSize = val;
      this.tableRefresh(API, this.filterParams);
    },

    /**
     *切换当前页
     * @param {*} val
     * @param {*} API
     */
    handleCurrentChangeMixin(val, API) {
      this.pageData.page = val;
      this.tableRefresh(API, this.filterParams);
    },

    requiredRule(condition) {
      return {
        required: typeof condition === 'function' ? condition() : true,
        message: this.$t('rule.required'),
        trigger: ['blur', 'change']
      };
    },

    patternRule(pattern, message) {
      return {
        pattern: pattern,
        message: message,
        trigger: ['blur', 'change']
      };
    },

    // 解决初始化或切换select校验问题
    clearValidate() {
      this.$nextTick(() => {
        this.$refs['form']?.clearValidate();
      });
    },

    /**
     * 查询表格列表
     * @param {*} API
     * @param {*} tableParams
     */
    tableRefresh(API, tableParams) {
      let params = tableParams;
      this.loading = true;
      this.filterParams = params;
      params = Object.assign(params || {}, {
        page: this.pageData?.page || 1,
        pageSize: this.pageData?.pageSize || 10
      });
      // 删除空key
      Object.keys(params).forEach(item => {
        if (item === '') {
          delete params[item];
        }
      });
      return API(params).then(
        rsp =>
          new Promise(resolve => {
            this.loading = false;
            if (rsp.data.type !== 'SUCCESS') {
              this.$message({
                message: rsp.data.message,
                type: 'error'
              });
              return;
            }
            this.tableData = rsp.data.data.entries;
            this.pageData.total = rsp.data.data.pagination.entryCount;
            this.pageData.page = rsp.data.data.pagination.page;
            this.pageData.pageSize = rsp.data.data.pagination.pageSize;
            if (rsp.data.data.entries.length === 0 && this.pageData.page > 1) {
              this.pageData.page = this.pageData.page - 1;
              this.tableRefresh(API, this.filterParams);
            }
            resolve(rsp.data.data.entries);
          }),
        err => {
          this.loading = false;
        }
      );
    },

    /**
     * 处理导航栏
     * @param {路径} basePath
     * @param {父菜单} parentName
     * @param  {...any} args
     */
    handleMenu(basePath, parentName, ...args) {
      const children = [];
      args.forEach(item => {
        children.push({
          name: item,
          path: `${basePath}${parentName}/${item}`
        });
      });
      this.menuData.push({
        name: parentName,
        icon: MENU_ICON.get(parentName),
        path: `${basePath}${parentName}`,
        children: children
      });
    },

    /**
     * 隐藏表头筛选框事件
     * @param {*} item
     */
    hideSearch(item) {
      const columnDataInfo = this.columnData.find(
        subItem => subItem.prop === item.prop
      );
      if (
        columnDataInfo.filter?.type === this.FILTER_TYPE.SELECT &&
        columnDataInfo.searchValue &&
        typeof columnDataInfo.searchValue === 'string' &&
        columnDataInfo.searchValue !== ''
      ) {
        columnDataInfo.searchValue = columnDataInfo.searchValue.split(COMMA);
      }
      // searchValue为string数组时，不应该转换成Number
      columnDataInfo.searchTempValue =
        typeof columnDataInfo.searchValue === 'string'
          ? columnDataInfo.searchValue
          : columnDataInfo.searchValue.map(colItem =>
            isNaN(Number(colItem)) ? colItem : Number(colItem)
          );
    },

    /**
     * 表头筛选事件
     * @param {*} item
     */
    tableSearch(item) {
      const columnDataInfo = this.columnData.find(
        subItem => subItem.prop === item.prop
      );
      columnDataInfo.searchValue = columnDataInfo.searchTempValue;
      if (columnDataInfo.filter?.type === this.FILTER_TYPE.SELECT) {
        columnDataInfo.searchValue = columnDataInfo.searchValue.join();
      }
      this.tableDataFilter();
    },

    /**
     * 筛选表格
     * @param {*} APIFUN
     */
    tableDataFilterMixin(APIFUN) {
      const params = this.getParams(this.param);
      this.tableRefresh(APIFUN, params);
    },

    /**
     * 获取筛选参数
     * @param {*} param
     * @returns
     */
    getParams(param) {
      const params = {};
      this.columnData.forEach(subItem => {
        if (subItem.searchValue) {
          params[subItem.prop] =
            typeof subItem.searchValue === 'string'
              ? subItem.searchValue.trim()
              : subItem.searchValue.join();
        }
      });
      if (param && Object.keys(param).length > 0) {
        Object.assign(params, param);
      }
      return params;
    },

    textareaValidator(textareaText) {
      return {
        validator: (rule, value) => {
          if (textareaText.length + this.descEnterNum > 2000) {
            return Promise.reject(this.$t('public.descOverSize'));
          }
          return Promise.resolve();
        },
        message: this.$t('public.descOverSize'),
        trigger: ['blur', 'change']
      };
    },

    /**
     * buffer转base64
     * @returns
     * @param {Buffer} buffer
     */
    arrayBufferToBase64(buffer) {
      let binary = '';
      let bytes = new Uint8Array(buffer);
      let len = bytes.byteLength;
      for (let i = 0; i < len; i++) {
        binary += String.fromCharCode(bytes[i]);
      }
      return window.btoa(binary);
    }
  }
};
