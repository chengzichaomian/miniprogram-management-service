const md5 = require('md5');
const webpack = require('webpack');

// 一个 JavaScript 命名函数。
function WebpackContentMd5Hash() {}

const fileObj = {};
// 在插件函数的 prototype 上定义一个 `apply` 方法。
// eslint-disable-next-line func-name-matching
WebpackContentMd5Hash.prototype.apply = function md5HashFunc(compiler) {
  // 指定一个挂载到 webpack 自身的事件钩子。
  compiler.hooks.compilation.tap('WebpackContentMd5Hash', compilation => {
    compilation.hooks.processAssets.tapAsync({
      name: 'WebpackContentMd5Hash',
      stage: webpack.Compilation.PROCESS_ASSETS_STAGE_OPTIMIZE,
    }, (_, callback) => {
      compilation.chunks.forEach(chunk => {
        const files = Array.from(chunk.files).map(filename => {
          if (fileObj[filename]) {
            return fileObj[filename];
          }
          const source = compilation.assets[filename].source();
          let md5Hash = md5(source);
          md5Hash = md5Hash.slice(0, 8);
          const [name, suffix] = filename.split('.');
          const newName = `${name}.${md5Hash}.${suffix}`;
          compilation.assets[newName] = compilation.assets[filename];
          delete compilation.assets[filename];
          fileObj[filename] = newName;
          return newName;
        });
        chunk.files = files;
      });
      callback();
    });
  });
};

module.exports = WebpackContentMd5Hash;
