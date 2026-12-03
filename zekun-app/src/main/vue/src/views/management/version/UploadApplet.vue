<template>
  <el-dialog
    :close-on-click-modal="false"
    append-to-body
    :title="$t('appletList.title')"
    width="670px"
    v-model="dialogVisible"
    :before-close="handleClose"
  >
    <div class="dialogContent">
      <el-form
        :rules="rules"
        :model="appletFormInfo"
        label-position="right"
        ref="form"
      >
        <el-form-item
          v-for="(item, index) in appletInfo"
          :key="index"
          :label="$t(`appletList.${item.prop}`)"
          label-width="30%"
          :prop="item.prop"
        >
          <el-upload
            v-if="item.type === 'file'"
            action="#"
            accept=".zip"
            :on-change="uploadApplet"
            :file-list="appletFormInfo.file"
            :on-remove="packageRemove"
            :auto-upload="false"
            class="uploadPkg el-grow-item"
          >
            <el-button
              style="margin-bottom:10px"
              v-if="appletFormInfo.file.length === 0"
              >{{ $t('appletList.uploadButton') }}
            </el-button>
          </el-upload>
          <el-input
            v-else-if="item.type === 'text'"
            clearable
            v-model="appletFormInfo[item.prop]"
            :placeholder="item.placeholder"
            maxlength="32"
          >
          </el-input>
          <div v-else class="el-grow-item">
            <el-input
              type="textarea"
              :rows="3"
              :placeholder="item.placeholder"
              v-model="appletFormInfo[item.prop]"
              :maxlength="2000 - descEnterNum"
              @input="handleValue"
              resize="none"
            >
            </el-input>
            <span class="textareaNum">{{
              appletFormInfo[item.prop].length + descEnterNum + '/2000'
            }}</span>
          </div>
        </el-form-item>
      </el-form>
    </div>
    <template v-slot:footer>
      <span class="dialog-footer">
        <el-button :disabled="loading" @click="handleClose">{{
          $t('public.cancel')
        }}</el-button>
        <el-button type="primary" @click="confirm()" :loading="loading">{{
          $t('public.confirm')
        }}</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script>
import { uploadApplet } from '../../../api';
import { mixins } from '@/components/mixins';

export default {
  emits: ['queryVersions', 'closeDialog'],
  name: 'UploadApplet',
  mixins: [mixins],
  data() {
    return {
      loading: false,
      dialogVisible: true,
      appletFormInfo: {
        version: '',
        versionDesc: '',
        file: []
      }
    };
  },
  methods: {
    uploadApplet(file) {
      if (file.name.endsWith('zip')) {
        let filePackage = { name: file.name, fileRaw: file.raw };
        this.appletFormInfo.file.push(filePackage);
        this.$refs.form.validateField('package');
      } else {
        this.$message({
          message: this.$t('appletList.pkgFormatRequirement'),
          type: 'error'
        });
        this.appletFormInfo.file = [];
      }
    },
    confirm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          this.loading = true;
          const form = new FormData();
          form.append('version', this.appletFormInfo.version);
          form.append('file', this.appletFormInfo.file[0].fileRaw);
          form.append('versionDesc', this.appletFormInfo.versionDesc);
          form.append('mappId', this.$route.params.appId);
          uploadApplet(form)
            .then(rsp => {
              this.loading = false;
              if (rsp.data?.type === 'SUCCESS') {
                this.$message({
                  message: this.$t('public.operateSuccess'),
                  type: 'success'
                });
                this.$emit('queryVersions');
                this.handleClose();
                return;
              }
              this.$message({
                message: rsp.data?.message || '',
                type: 'error'
              });
            })
            .catch(() => {
              this.loading = false;
              this.$emit('queryVersions');
            });
        }
      });
    },
    handleClose() {
      this.dialogVisible = false;
      this.$emit('closeDialog');
    },
    packageRemove() {
      this.appletFormInfo.file = [];
    }
  },
  computed: {
    rules() {
      return {
        version: [
          this.requiredRule(),
          this.patternRule(
            /^\d+\.\d+\.\d+$/,
            this.$t('appletList.versionValidator')
          )
        ],
        versionDesc: [
          {
            validator: (rule, value) => {
              if (
                this.appletFormInfo.versionDesc.length + this.descEnterNum >
                2000
              ) {
                return Promise.reject(this.$t('public.descOverSize'));
              }
              return Promise.resolve();
            },
            message: this.$t('public.descOverSize'),
            trigger: ['blur', 'change']
          }
        ],
        package: [
          {
            validator: (rule, value) => {
              if (this.appletFormInfo.file.length === 0) {
                return Promise.reject(this.$t('rule.required'));
              }
              return Promise.resolve();
            },
            message: this.$t('rule.required'),
            trigger: ['change'],
            required: true
          }
        ]
      };
    },
    appletInfo() {
      return [
        {
          prop: 'version',
          type: 'text',
          placeholder: this.$t('appletList.versionPlaceholder')
        },
        {
          prop: 'package',
          type: 'file'
        },
        {
          prop: 'versionDesc',
          type: 'textarea',
          placeholder: this.$t('appletList.versionDescPlaceholder')
        }
      ];
    }
  }
};
</script>
<style scoped>
.uploadPkg>>>.el-upload {
  display: flex;
}
.uploadPkg{
  display: flex;
}
.uploadPkg>>>ul.el-upload-list.el-upload-list--text {
  flex-grow: 1;
}
 
.uploadPkg>>>.el-upload-list {
  margin: 0;
}
</style>
