<template>
  <div class="image-upload">
    <div class="upload-col">
      <el-upload
        :show-file-list="false"
        action="#"
        :on-change="getImg"
        list-type="picture"
        :auto-upload="false"
        accept=".jpg,.png"
      >
        <el-button size="small">{{
          $t(imageSelected ? 'public.changeLogo' : 'public.uploadImg')
        }}</el-button>
      </el-upload>
      <img v-if="imageSelected" :src="appLogo" class="selectImg" />
      <div v-else class="image-import-icon"></div>
    </div>
    <div class="image-preview upload-col">
      <div class="image-preview-title">{{ $t('public.imgPreview') }}</div>
      <div class="image-preview-img">
        <img :src="appLogo" class="rectangleImg" @error="imgError($event)" />
        <img class="circularImg" :src="appLogo" @error="imgError($event)" />
      </div>
    </div>
  </div>
</template>
<script>
import { formatLogoPath } from '@/utils';
export default {
  emits: ['handleImg'],
  name: 'ImageEditor',
  props: ['file'],
  data() {
    return {
      appLogo: '',
      imageSelected: false
    };
  },
  methods: {
    formatLogoPath,
    getImg(file) {
      this.appLogo = URL.createObjectURL(file.raw);
      this.imageSelected = true;
      this.$emit('handleImg', file);
    },
    imgError(event) {
      let img = event.srcElement;
      img.src = this.formatLogoPath('assets/images/image-blank.png');
      img.onerror = null;
    }
  },
  created() {
    if (this.file) {
      this.appLogo = this.file.raw
        ? URL.createObjectURL(this.file.raw)
        : this.file;
      this.imageSelected = true;
    }
  }
};
</script>
<style scoped>
.image-upload {
  display: flex;
  justify-content: flex-start;
}
.image-preview {
  border-radius: 2px;
  margin-left: 30px;
}

.upload-col {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.image-preview-title {
  font-size: 12px;
  width: auto;
  margin-bottom: 10px;
}

.image-preview-img {
  width: 254px;
  height: 100px;
  background: #f7f7f7;
  border-radius: 2px;
}

.image-preview-img .rectangleImg {
  margin-top: 10px;
  width: 80px;
  height: 80px;
  border-radius: 8px;
  margin-left: 26px;
  background-color: #ffffff;
}

.image-preview-img .circularImg {
  margin-top: 10px;
  width: 80px;
  height: 80px;
  border-radius: 40px;
  margin-left: 42px;
  background-color: #ffffff;
}
.image-import-icon {
  width: 100px;
  height: 100px;
  border: 1px solid #cccccc;
  box-sizing: border-box;
  border-radius: 2px;
  text-align: center;
  align-items: center;
  line-height: 118px;
}
.selectImg {
  display: block;
  width: 100px;
  height: 100px;
  border: 1px solid #cccccc;
  border-radius: 2px;
}
</style>
<style>
.image-upload .el-upload {
  display: inline-block;
  text-align: left !important;
  cursor: pointer;
  outline: 0;
}
</style>
