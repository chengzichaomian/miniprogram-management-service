<template>
  <div>
    <div class="breadcrumb">
      <breadcrumb :breadcrumbData="breadcrumbData" class="ml20" />
    </div>
    <div class="audit-content">
      <el-card class="box-card1" shadow="never">
        <template v-slot:header>
          <div class="clearfix">
            <span class="card-header">{{
              $t('versionManagement.basicInfo')
            }}</span>
          </div>
        </template>
        <div class="basic-info">
          <el-form
            :model="form"
            label-position="right"
            label-width="160px"
            ref="form"
            :rules="rules"
          >
            <el-row>
              <el-col :span="10">
                <el-form-item
                  :label="$t('appManagement.appName')"
                  prop="mappName"
                >
                  {{ form.mappName }}
                </el-form-item>
              </el-col>
              <el-col :span="14">
                <el-form-item :label="$t('appManagement.appId')" prop="mappId">
                  {{ form.mappId }}
                </el-form-item>
              </el-col>
            </el-row>
            <el-row>
              <el-col :span="10">
                <el-form-item
                  :label="$t('versionManagement.version')"
                  prop="version"
                >
                  {{ form.version }}
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item
                  :label="$t('public.remark')"
                  prop="approveVersionDesc"
                >
                  <div class="el-grow-item">
                    <el-input
                      type="textarea"
                      :rows="3"
                      :placeholder="$t('public.placeholder')"
                      v-model="form.approveVersionDesc"
                      :maxlength="2000 - descEnterNum"
                      @input="handleValue"
                      resize="none"
                    >
                    </el-input>
                    <span class="textareaNum">{{
                      form.approveVersionDesc.length + descEnterNum + '/2000'
                    }}</span>
                  </div>
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </div>
      </el-card>
      <el-card class="box-card2" shadow="never">
        <template v-slot:header>
          <div class="clearfix">
            <span class="card-header">{{
              $t('versionManagement.auditMaterials')
            }}</span>
          </div>
        </template>
        <div style="margin: 0 10px 10px 10px">
          {{ $t('versionManagement.uploadImage', uploadImgTextParam) }}
        </div>
        <el-upload
          class="upload-resource"
          action="#"
          list-type="picture-card"
          accept=".jpg,.png"
          :limit="uploadImgTextParam.maxImgNumber"
          :on-change="getFileList"
          :on-exceed="exceed"
          :on-preview="handlePictureCardPreview"
          :on-remove="handleRemove"
          :auto-upload="false"
          :file-list="fileList"
          :multiple="true"
          ref="upload"
          @click="resetFlag"
        >
          <el-icon>
            <el-icon-plus />
          </el-icon>
        </el-upload>
        <el-dialog v-model="dialogVisible">
          <img
            :src="dialogImageUrl"
            alt=""
            class="preview"
            :title="dialogImageName"
          />
        </el-dialog>
      </el-card>
      <div class="footer">
        <el-button @click="goBack">{{ $t('public.goBack') }}</el-button>
        <el-button type="primary" @click="aduit('form')">{{
          $t('versionManagement.submitBtn')
        }}</el-button>
      </div>
    </div>
    <el-dialog
      :title="$t('public.tip')"
      v-model="auditTipsDialogVisible"
      width="600px"
      :before-close="closeAuditTipsDialog"
    >
      <div class="confirmContent">
        <span>{{ $t('versionManagement.auditTip') }}</span>
        <span>{{ $t('versionManagement.auditContent1') }}</span>
        <span>{{ $t('versionManagement.auditContent2') }}</span>
        <div class="checkbox-display">
          <el-checkbox v-model="autoRelease">
            <span style="font-size: 16px; color: #999990">{{
              $t('versionManagement.autoRelease')
            }}</span>
          </el-checkbox>
        </div>
      </div>
      <template v-slot:footer>
        <span class="dialog-footer">
          <el-button :disabled="loading" @click="closeAuditTipsDialog">{{
            $t('public.cancel')
          }}</el-button>
          <el-button type="primary" @click="submitAudit()" :loading="loading">{{
            $t('public.confirm')
          }}</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>
<script>
import Breadcrumb from '@/components/common/Breadcrumb.vue';
import { mixins } from '@/components/mixins';
import { auditVersion, queryVersions } from '@/api';

export default {
  name: 'AuditOperation',
  mixins: [mixins],
  components: {
    Breadcrumb
  },
  data() {
    return {
      uploadImgTextParam: {
        maxImgNumber:
          this.$store.configInfo.miniAppConfigInfo.maxResourceQuantity,
        pictureSize: this.bytesToMB(
          this.$store.configInfo.miniAppConfigInfo.pictureSize,
          2
        )
      },
      loading: false,
      breadcrumbData: [],
      form: {
        mappId: '',
        mappName: '',
        version: '',
        approveVersionDesc: ''
      },
      autoRelease: false,
      fileList: [],
      mappId: '',
      mappVersionId: '',
      dialogVisible: false,
      dialogImageUrl: '',
      dialogImageName: '',
      auditTipsDialogVisible: false,
      validFlag: true
    };
  },
  methods: {
    resetFlag() {
      this.validFlag = true;
    },
    exceed() {
      this.$message({
        message: this.$t('versionManagement.imageUploadTip', {
          maxImgNumber:
            this.$store.configInfo.miniAppConfigInfo.maxResourceQuantity
        }),
        type: 'warning'
      });
    },
    handleRemove(file, fileList) {
      this.fileList = fileList;
    },
    getFileList(file) {
      if (!this.validFlag) {
        this.$refs.upload.handleRemove(file);
        return;
      }
      const repeatImage = this.fileList?.some(item => item.name === file.name);
      const isJPGorPNG =
        file.raw.type === 'image/jpeg' || file.raw.type === 'image/png';
      const isLtSize =
        file.raw.size > this.$store.configInfo.miniAppConfigInfo.pictureSize;
      if (repeatImage || !isJPGorPNG || isLtSize) {
        this.validFlag = false;
        this.$message({
          message: this.$t(
            `versionManagement.${
              repeatImage
                ? 'repeatImage'
                : !isJPGorPNG
                ? 'unSupportImageType'
                : 'imageSize'
            }`,
            {
              imageName: file.name,
              pictureSize: this.uploadImgTextParam.pictureSize
            }
          ),
          type: 'warning'
        });
        this.$refs.upload.handleRemove(file);
        this.$refs.upload.abort();
        return;
      }
      this.validFlag = true;
      this.fileList.push(file);
    },
    handlePictureCardPreview(file) {
      this.dialogImageUrl = file.url;
      this.dialogImageName = file.name;
      this.dialogVisible = true;
    },
    setBreadcrumbData() {
      this.breadcrumbData = [
        { path: '', name: 'headerBar.miniApp' },
        { path: '', name: 'leftSider.management' },
        {
          path: `/miniprogram/${this.mappId}/management/version`,
          name: 'leftSider.version'
        },
        { path: '', name: 'versionManagement.auditOperation' }
      ];
    },
    aduit(formName) {
      this.$refs[formName].validate(valid => {
        if (!valid) {
          return;
        }
        this.auditTipsDialogVisible = true;
      });
    },
    closeAuditTipsDialog() {
      this.autoRelease = false;
      this.auditTipsDialogVisible = false;
    },
    submitAudit() {
      this.loading = true;
      const formData = new FormData();
      this.fileList.forEach(item => {
        formData.append('file', item?.raw);
      });
      formData.append('mappVersionId', this.mappVersionId);
      formData.append('approveVersionDesc', this.form.approveVersionDesc);
      formData.append('mappId', this.form.mappId);
      formData.append('autoReleaseFlag', this.autoRelease ? 'Y' : 'N');
      formData.append('changeLog', 'test');
      auditVersion(formData)
        .then(resp => {
          this.loading = false;
          if (resp.data.type === 'SUCCESS') {
            this.$message({
              message: this.$t('public.operateSuccess'),
              type: 'success'
            });
            this.goBack();
            return;
          }
          this.$message({
            message: resp.data?.message,
            type: 'error'
          });
        })
        .catch(error => {
          this.loading = false;
        });
    },
    goBack() {
      this.$router.push({
        path: `/miniprogram/${this.mappId}/management/version`
      });
    },
    initAuditInfo() {
      this.mappId = this.$route.params?.appId;
      this.mappVersionId = this.$route.params?.mappVersionId;
      this.setBreadcrumbData();
      queryVersions({ mappId: this.mappId }).then(resp => {
        if (resp.data.type === 'SUCCESS') {
          const developVersion = resp.data.data?.developVersions?.filter(
            item => item.mappVersionId === this.mappVersionId
          );
          if (developVersion && developVersion.length) {
            this.form.mappName = developVersion[0].mappName;
            this.form.mappId = developVersion[0].mappId;
            this.form.version = developVersion[0].version;
            this.clearValidate();
          }
          return;
        }
        // 其他情况
        this.$message({
          message: resp.data.message,
          type: 'error'
        });
      });
    }
  },
  created() {
    this.initAuditInfo();
  },
  computed: {
    rules() {
      return {
        approveVersionDesc: [
          this.textareaValidator(this.form.approveVersionDesc)
        ]
      };
    }
  }
};
</script>
<style scoped>
.audit-content {
  padding: 20px;
  background-color: #ffffff;
  margin: 20px;
  height: 850px;
}
.version-box {
  padding: 20px;
}
.version-title {
  display: flex;
  justify-content: flex-start;
}
.box-card1 {
  height: 300px;
  overflow: auto;
}
.box-card2 {
  margin: 20px 0 20px 0;
  height: 450px;
}
.basic-info {
  margin-left: 10px;
}
.el-upload__tip {
  margin-bottom: 10px;
  font-size: 16px;
}
.footer {
  float: right;
  margin-top: 8px;
}
.preview {
  width: 100%;
  height: 800px;
}
.upload-resource {
  height: 350px;
  overflow: auto;
  margin-left: 8px;
}
.checkbox-display {
  display: inline-block;
}
</style>
