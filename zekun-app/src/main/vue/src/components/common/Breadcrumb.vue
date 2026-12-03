<template>
  <div class="breadcrumb">
    <el-breadcrumb separator-class="el-icon-arrow-right">
      <el-breadcrumb-item
        v-for="(item, index) in breadcrumbData"
        :key="item.name"
        :to="path(item, index)"
        >{{ $t(item.name) }}</el-breadcrumb-item
      >
    </el-breadcrumb>
  </div>
</template>
<script>
export default {
  name: 'Breadcrumb',
  props: {
    breadcrumbData: Array
  },
  methods: {
    path(item, index) {
      return item.path && index !== this.breadcrumbData.length - 1
        ? { path: item.path }
        : '';
    }
  }
};
</script>
