<template>
  <div>
    <div class="breadcrumb">
      <breadcrumb :breadcrumbData="breadcrumbData" class="ml20" />
    </div>
    <div class="detail-content">
      <el-card class="detail-top" shadow="never">
        <template v-slot:header>
          <div class="clearfix">
            <span class="card-header">{{ $t('leftSider.basicInfo') }}</span>
          </div>
        </template>
        <el-form :inline="true" :model="formInline" label-width="40%">
          <el-form-item :label="$t('versionManagement.accountName')">
            <el-tooltip
              placement="right"
              effect="light"
              :content="formInline.auditVersion"
            >
              {{ formInline.userName }}
            </el-tooltip>
          </el-form-item>
          <el-form-item :label="$t('appList.appName')">
            <el-tooltip
              placement="right"
              effect="light"
              :content="formInline.auditVersion"
            >
              {{ formInline.mappName }}
            </el-tooltip>
          </el-form-item>
          <el-form-item :label="$t('appManagement.appId')">
            <el-tooltip
              placement="right"
              effect="light"
              :content="formInline.auditVersion"
            >
              {{ formInline.mappId }}
            </el-tooltip>
          </el-form-item>
          <el-form-item :label="$t('auditDetail.auditVersion')">
            <el-tooltip
              placement="right"
              effect="light"
              :content="formInline.auditVersion"
            >
              {{ formInline.auditVersion }}
            </el-tooltip>
          </el-form-item>
          <el-form-item :label="$t('versionManagement.autoRelease')">
            {{
              $t(`public.${formInline.autoReleaseFlag === 'Y' ? 'yes' : 'no'}`)
            }}
          </el-form-item>
          <el-form-item
            :label="$t('public.remark')"
            class="descFormItem"
          >
            <el-tooltip placement="bottom" effect="light">
              <template #content>
                <div class="tooltip-desc">
                  {{ formInline.approveVersionDesc }}
                </div>
              </template>
              {{ textLengthCheck(formInline.approveVersionDesc, 250) }}
            </el-tooltip>
          </el-form-item>
        </el-form>
        <div class="qrcode-area">
          <img :src="qrImg" class="audit-qrcode" alt="" />
          <span class="qrcode-text-area">{{ $t('appDetail.QRCode') }}</span>
        </div>
      </el-card>
      <el-card class="detail-mid" shadow="never">
        <template v-slot:header>
          <div class="clearfix">
            <span class="card-header">{{ $t('auditDetail.auditInfo') }}</span>
          </div>
        </template>
        <div v-if="formInline.resourceUrl && formInline.resourceUrl.length > 0">
          <div style="margin: 0px 10px 10px 10px">
            {{ $t('auditDetail.imageInfo') }}
          </div>
          <div
            v-for="item in formInline.resourceUrl"
            :key="item"
            class="image-display"
          >
            <img :src="item" alt="" class="image-content" />
            <span class="preview" @click="preview(item)">
              <span class="zoom-in">
                <el-icon>
                  <el-icon-zoom-in />
                </el-icon>
              </span>
            </span>
          </div>
        </div>
        <div v-else class="empty-tip">
          {{ $t('auditDetail.emptyAuditResource') }}
        </div>
      </el-card>
      <el-card class="detail-bottom" shadow="never">
        <template v-slot:header>
          <div class="clearfix">
            <span class="card-header">{{
              $t('auditDetail.auditOpinion')
            }}</span>
          </div>
        </template>
        <el-form :inline="true" ref="form" :model="form" :rules="rules">
          <el-form-item label="" style="width: 100%" prop="approveOpinion">
            <div class="el-grow-item">
              <el-input
                type="textarea"
                :rows="3"
                :placeholder="$t('auditDetail.auditOpinion')"
                v-model="form.approveOpinion"
                :maxlength="2000 - descEnterNum"
                @input="handleValue"
                resize="none"
              >
              </el-input>
              <span class="textareaNum">{{
                form.approveOpinion.length + descEnterNum + '/2000'
              }}</span>
            </div>
          </el-form-item>
        </el-form>
        <div class="card-footer">
          <span class="dialog-footer">
            <el-button
              :disabled="confirmLoading"
              :loading="cancelLoading"
              @click="handleApprove('form', 'N')"
              >{{ $t('auditDetail.terminateRelease') }}</el-button
            >
            <el-button
              type="primary"
              @click="handleApprove('form', 'Y')"
              :loading="confirmLoading"
              :disabled="cancelLoading"
              >{{ $t('auditDetail.approveRelease') }}</el-button
            >
          </span>
        </div>
      </el-card>
    </div>
    <el-dialog v-model="dialogVisible">
      <img class="big-show" :src="dialogImageUrl" alt="detail" />
    </el-dialog>
  </div>
</template>
<script>
import { mixins } from '@/components/mixins';
import Breadcrumb from '@/components/common/Breadcrumb.vue';
import { queryAuditAppList, auditAppResult } from '@/api';
import { queryQrCodeImg } from '../../../api';

const breadcrumbData = [
  { path: '/page/management', name: 'headerBar.operationManagement' },
  {
    path: '/page/management/auditManagement/audit',
    name: 'leftSider.auditManagement'
  },
  {
    path: '/page/management/auditManagement/record/auditDetail',
    name: 'auditDetail.auditDetail'
  }
];
export default {
  name: 'AuditDetail',
  mixins: [mixins],
  components: {
    Breadcrumb
  },
  data() {
    return {
      confirmLoading: false,
      cancelLoading: false,
      columnData: [],
      breadcrumbData,
      formInline: {},
      form: {
        approveOpinion: ''
      },
      applicationId: '',
      dialogVisible: false,
      dialogImageUrl: '',
      dialogImageName: '',
      versionId: '',
      mappId: '',
      modifyAccountId: '',
      qrImg: ''
    };
  },
  methods: {
    handleApprove(formName, flag) {
      if (flag === 'Y') {
        this.confirmLoading = true;
      } else {
        this.cancelLoading = true;
      }
      this.$refs[formName].validate(valid => {
        if (!valid) {
          this.confirmLoading = false;
          this.cancelLoading = false;
          return;
        }
        const data = {
          mappId: this.mappId,
          mappApplicationId: this.applicationId,
          mappVersionId: this.versionId,
          modifyAccountId: this.modifyAccountId,
          approveOpinion: this.form.approveOpinion,
          passFlag: flag === 'Y' ? 'Y' : 'N'
        };
        auditAppResult(data)
          .then(rsp => {
            this.confirmLoading = false;
            this.cancelLoading = false;
            if (rsp.data.type === 'SUCCESS') {
              this.$message({
                message: this.$t('public.operateSuccess'),
                type: 'success'
              });
              this.$router.push({
                path: `/page/management/auditManagement/audit`
              });
            } else {
              this.$message({
                message: rsp.data?.message,
                type: 'error'
              });
            }
          })
          .catch(() => {
            this.cancelLoading = false;
            this.confirmLoading = false;
          });
      });
    },
    preview(url) {
      this.dialogVisible = true;
      this.dialogImageUrl = url;
    }
  },
  created() {
    const data = { page: 1, pageSize: 10, mappId: this.$route.params?.mappId };
    queryAuditAppList(data).then(rsp => {
      if (rsp.data.type === 'SUCCESS') {
        this.formInline = rsp.data.data?.entries[0];
        this.mappId = rsp.data.data?.entries[0]?.mappId;
        this.applicationId = rsp.data.data?.entries[0]?.mappApplicationId;
        this.versionId = rsp.data.data?.entries[0]?.mappVersionId;
        this.modifyAccountId = rsp.data.data?.entries[0]?.modifyAccountId;
        queryQrCodeImg({
          mappId: this.mappId,
          version: this.formInline.auditVersion
        }).then(res => {
          if (res.data) {
            this.qrImg = `data:image/jpeg;base64,${this.arrayBufferToBase64(
              res.data
            )}`;
          }
        });
      } else {
        this.$message({
          message: rsp.data?.message,
          type: 'error'
        });
      }
    });
  },
  computed: {
    rules() {
      return {
        approveOpinion: [this.textareaValidator(this.form.approveOpinion)]
      };
    }
  }
};
</script>
<style scoped>
.tooltip-desc {
  max-width: 800px;
  word-break: break-all;
}
.big-show {
  width: 100%;
  min-width: 100px;
  min-height: 100px;
}
.qrcode-area {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.qrcode-text-area {
  color: rgb(177, 174, 174);
  height: 32px;
  line-height: 32px;
  font-size: 14px;
}
.text-tip-info {
  color: #3698ff;
  cursor: pointer;
}
.detail-top >>> .el-card__body {
  display: flex;
  flex-direction: row;
  justify-content: center;
}
.detail-bottom {
  margin: 0 20px;
  height: 290px;
}
.el-form-item {
  width: 45%;
  margin-bottom: 22px;
  white-space: nowrap;
}
.el-form-item >>> .el-form-item__content {
  width: 50%;
  overflow: hidden;
  text-overflow: ellipsis;
}

.descFormItem {
  white-space: pre-wrap;
  word-wrap: break-word;
  word-break: break-word;
}

.descFormItem >>> .el-form-item__content {
  max-width: 70%;
  word-break: break-word;
}
.detail-bottom >>> .el-form-item__content {
  width: 100% !important;
}
.detail-mid {
  margin: 0 20px 20px;
}

.detail-top {
  height: auto;
  margin: 20px;
}

.detail-top >>> .el-form-item__label {
  margin-right: 20px;
}

.card-footer {
  margin-top: 20px;
  text-align: right;
  height: 50px;
}

.detail-content {
  margin: 20px 0;
}
.empty-tip {
  height: 60px;
  text-align: center;
  line-height: 60px;
}
.image-content {
  height: 148px;
  width: 148px;
  margin: 10px;
}
.image-display {
  display: inline-block;
  position: relative;
}
.preview {
  position: absolute;
  width: 100%;
  height: 100%;
  left: 0;
  top: 0;
  cursor: default;
  text-align: center;
  color: #fff;
  opacity: 0;
  font-size: 20px;
  background-color: rgba(0, 0, 0, 0.5);
  transition: opacity 0.3s;
}
.preview:hover {
  opacity: 1;
}
.zoom-in {
  position: absolute;
  top: 78px;
  left: 78px;
  cursor: pointer;
}
</style>
