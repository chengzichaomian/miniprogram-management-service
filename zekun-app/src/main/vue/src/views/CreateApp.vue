<template>
  <div>
    <el-dialog
      append-to-body
      :close-on-click-modal="false"
      v-model="dialogVisible"
      :before-close="handleClose"
      :title="$t('appList.addApp')"
      width="700px"
    >
      <div class="dialogContent" v-if="dialogVisible">
        <el-form
          :model="form"
          label-position="right"
          :label-width="labelWidth"
          ref="form"
          :rules="rules"
        >
          <el-form-item
            v-for="param in params"
            :prop="param.prop"
            :key="param.prop"
            style="margin-top: 30px"
            :label="$t(`appList.${param.prop}`)"
          >
            <el-input
              v-if="param.type === 'text'"
              v-model="form[param.prop]"
              :title="form[param.prop]"
              clearable
              :placeholder="$t(param.desc)"
            ></el-input>
            <div v-else-if="param.type === 'textarea'" class="el-grow-item">
              <el-input
                type="textarea"
                :rows="3"
                :placeholder="$t('public.placeholder')"
                v-model="form[param.prop]"
                :maxlength="2000 - descEnterNum"
                :title="form[param.prop]"
                @input="handleValue"
                resize="none"
              >
              </el-input>
              <span class="textareaNum">{{
                form[param.prop].length + descEnterNum + '/2000'
              }}</span>
            </div>
            <el-select
              v-model="form[param.prop]"
              :placeholder="param.placeholder"
              :filterable="param.filter"
              v-else-if="param.type === 'select'"
            >
              <el-option
                v-for="item in param.options"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
              </el-option>
            </el-select>
            <image-editor
              v-else
              @handleImg="handleImg"
              :file="form[param.prop]"
            />
            <span v-if="param.type === 'image'">{{ param.desc }}</span>
          </el-form-item>
        </el-form>
      </div>
      <template v-slot:footer>
        <span class="dialog-footer">
          <el-button :disabled="load" @click="handleClose">{{
            $t('public.cancel')
          }}</el-button>
          <el-button type="primary" @click="confirm('form')" :loading="load">{{
            $t('public.confirm')
          }}</el-button>
        </span>
      </template></el-dialog
    >
  </div>
</template>
<script>
import { mixins } from '@/components/mixins';
import ImageEditor from '@/components/common/ImageEditor.vue';
import { queryHostList } from '@/api';

export default {
  emits: ['handleUpdate', 'closeDialog'],
  name: 'CreateApp',
  components: { ImageEditor },
  mixins: [mixins],
  props: {
    load: false
  },
  data() {
    return {
      dialogVisible: false,
      form: {
        appName: '',
        appLogo: undefined,
        appDesc: ''
      },
      labelWidth: '20%',
      fileList: [],
      maxPictureSize: this.$store.configInfo.miniAppConfigInfo.pictureSize,
      hostAppList: []
    };
  },
  methods: {
    handleClose() {
      this.$emit('closeDialog');
    },
    setDialogVisible(visible) {
      if (!visible) {
        this.$refs.form.resetFields();
      } else {
        this.getHostAppList();
      }
      this.dialogVisible = visible;
    },
    getHostAppList() {
      queryHostList({ page: 1, pageSize: 100 }).then(res => {
        if (res.data.type === 'SUCCESS') {
          this.hostAppList = res.data.data.entries?.map(result => {
            return {
              label: result.hostAppName,
              value: result.hostAppId
            };
          });
        }
      });
    },
    handleImg(file) {
      this.form.appLogo = file;
      this.$refs.form.validateField('appLogo');
    },
    confirm(formName) {
      this.$refs[formName].validate(valid => {
        if (!valid) {
          return;
        }
        this.$emit('handleUpdate', this.form);
      });
    }
  },
  computed: {
    options() {
      return [
        {
          value: 0,
          label: this.$t('appList.common')
        },
        {
          value: 1,
          label: this.$t('appList.client')
        },
        {
          value: 2,
          label: this.$t('appList.browser')
        }
      ];
    },
    rules() {
      return {
        appName: [
          this.requiredRule(),
          this.patternRule(
            /^[a-zA-Z0-9-_\u4e00-\u9fa5]([a-zA-Z0-9-_\u4e00-\u9fa5 ]{0,62}[a-zA-Z0-9-_\u4e00-\u9fa5])?$/,
            this.$t('appList.appNameDesc')
          )
        ],
        appDesc: [this.textareaValidator(this.form.appDesc)],
        appType: [this.requiredRule()],
        hostAppId: [this.requiredRule()],
        appLogo: [
          this.requiredRule(),
          {
            validator: (rule, value) => {
              if (value && value.raw) {
                const isJPGorPNG =
                  value.raw.type === 'image/jpeg' ||
                  value.raw.type === 'image/png';
                const isLtSize =
                  value.raw.size >
                  this.$store.configInfo.miniAppConfigInfo.pictureSize;
                if (!isJPGorPNG) {
                  return Promise.reject(this.$t('rule.imgFormatRequirement'));
                }
                if (isLtSize) {
                  return Promise.reject(
                    this.$t('rule.imgSizeRequirement', {
                      pictureSize: this.bytesToMB(this.maxPictureSize, 2)
                    })
                  );
                }
              }
              return Promise.resolve();
            }
          }
        ]
      };
    },
    params() {
      return [
        {
          prop: 'appName',
          type: 'text',
          desc: this.$t('appList.appNameDesc')
        },
        {
          prop: 'appLogo',
          type: 'image',
          desc: this.$t('appList.appLogoDesc', {
            pictureSize: this.bytesToMB(this.maxPictureSize, 2)
          })
        },
        {
          prop: 'hostAppId',
          type: 'select',
          options: this.hostAppList,
          filter: true,
          placeholder: this.$t('appList.hostappPlaceHolder')
        },
        {
          prop: 'appDesc',
          type: 'textarea'
        }
      ];
    }
  }
};
</script>
<style>
.el-dialog__footer {
  margin-top: 20px;
}
</style>
