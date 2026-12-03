const path = require('path');
const HtmlWebpackPlugin = require('html-webpack-plugin');
const WebpackContentMd5Hash = require('./webpack-content-md5-hash');

function resolve(dir) {
  return path.join(__dirname, dir);
}
const plugins = [
  new WebpackContentMd5Hash()
];
const isProd = process.env.NODE_ENV === 'production';
// 本地联调时的后端地址，可通过 VUE_APP_PROXY_TARGET 环境变量覆盖
const proxyTarget = process.env.VUE_APP_PROXY_TARGET || 'http://127.0.0.1:8080';
module.exports = {
  devServer: {
    proxy: {
      '/zekun-cloud': {
        target: proxyTarget,
        ws: false,
        secure: false,
        changeOrigin: true
      }
    }
  },
  publicPath: '/zekun-app/',
  outputDir: '../resources/static/zekun-app',
  productionSourceMap: false,
  configureWebpack: config => {
    if (isProd) {
      config.plugins.forEach(val => {
        if (val instanceof HtmlWebpackPlugin) {
          val.userOptions.template = resolve('index.html');
          val.userOptions.favicon = resolve('public/favicon.ico');
          val.userOptions.title = 'zekun-web';
        }
      });
    }
    return {
      name: 'Zekun Web',
      resolve: {
        alias: isProd
          ? {
              '@': resolve('src'),
              'vue-i18n': 'vue-i18n/dist/vue-i18n.runtime.esm-bundler.js'
            }
          : { '@': resolve('src') }
      },
      performance: {
        hints: false
      },
      plugins: isProd ? plugins : []
    };
  },

  filenameHashing: false,
  lintOnSave: false,
  parallel: require('os').cpus().length > 1
};
