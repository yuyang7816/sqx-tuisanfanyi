var gulp = require('gulp');
var $    = require('gulp-load-plugins')();
var path = require('path');
var del  = require('del');
var spawn = require('child_process').spawn;

var distPath    = path.resolve('./dist');
var version     = ''; // 版本号 YYMMDDHHmm（目录名）
var versionPath = ''; // 版本号路径
var env         = ''; // 运行环境

// 创建版本号(年月日时分)
(function () {
  var d = new Date();
  var yyyy = d.getFullYear().toString();
  var yy = yyyy.slice(2);
  var MM = d.getMonth() + 1 >= 10 ? (d.getMonth() + 1) : '0' + (d.getMonth() + 1);
  var DD = d.getDate() >= 10 ? d.getDate() : '0' + d.getDate();
  var h  = d.getHours() >= 10 ? d.getHours() : '0' + d.getHours();
  var mm = d.getMinutes() >= 10 ? d.getMinutes() : '0' + d.getMinutes();
  version = yy + MM + DD + h + mm;
  versionPath = distPath + '/' + version;
})();

// 编译（显式传 NODE_OPTIONS，避免 OpenSSL/子进程挂起）
gulp.task('build', function (done) {
  var nodeOpts = process.env.NODE_OPTIONS || '';
  if (nodeOpts.indexOf('openssl-legacy-provider') < 0) {
    nodeOpts = (nodeOpts + ' --openssl-legacy-provider').trim();
  }
  if (nodeOpts.indexOf('no-deprecation') < 0) {
    nodeOpts = (nodeOpts + ' --no-deprecation').trim();
  }
  var envOpts = Object.assign({}, process.env, {
    NODE_ENV: 'production',
    NODE_OPTIONS: nodeOpts
  });
  var child = spawn(process.execPath, ['build/build.js'], {
    stdio: 'inherit',
    env: envOpts,
    windowsHide: true
  });
  child.on('error', function (err) {
    done(err);
  });
  child.on('close', function (code) {
    done(code === 0 ? null : new Error('webpack build exited with code ' + code));
  });
});

// 创建版本号目录
gulp.task('create:versionCatalog', function () {
  return gulp.src(distPath + '/static/**/*')
    .pipe(gulp.dest(versionPath + '/static/'));
});

// 替换${versionPath}/static/js/manifest.js window.SITE_CONFIG.cdnUrl占位变量
gulp.task('replace:cdnUrl', function () {
  return gulp.src(versionPath + '/static/js/manifest.js')
    .pipe($.replace(new RegExp('"' + require('./config').build.assetsPublicPath + '"', 'g'), 'window.SITE_CONFIG.cdnUrl + "/"'))
    .pipe(gulp.dest(versionPath + '/static/js/'));
});

// 替换${versionPath}/static/config/index-${env}.js window.SITE_CONFIG['version']配置变量
gulp.task('replace:version', function () {
  return gulp.src(versionPath + '/static/config/index-' + env + '.js')
    .pipe($.replace(/window.SITE_CONFIG\['version'\] = '.*'/g, "window.SITE_CONFIG['version'] = '" + version + "'"))
    .pipe(gulp.dest(versionPath + '/static/config/'));
});

// 合并${versionPath}/static/config/[index-${env}, init].js 至 ${distPath}/config/index.js
gulp.task('concat:config', function () {
  return gulp.src([versionPath + '/static/config/index-' + env + '.js', versionPath + '/static/config/init.js'])
    .pipe($.concat('index.js'))
    .pipe(gulp.dest(distPath + '/config/'));
});

// 清空当前版本目录
gulp.task('clean', function () {
  return del([versionPath]);
});

gulp.task('default', gulp.series(
  function setEnv (done) {
    env = process.env.npm_config_qa ? 'qa' : process.env.npm_config_uat ? 'uat' : 'prod';
    console.log('[build] version dir=' + version + ' env=' + env);
    done();
  },
  'clean',
  'build',
  'create:versionCatalog',
  gulp.parallel('replace:cdnUrl', 'replace:version'),
  'concat:config',
  function cleanup (done) {
    del([distPath + '/static', versionPath + '/static/config']).then(function () {
      console.log('\n  Build complete: ' + distPath);
      console.log('  Version dir: ' + versionPath + '\n');
      done();
    }).catch(done);
  }
));
