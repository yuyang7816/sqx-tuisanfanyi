'use strict'
/**
 * Durable patches for Node 18 + Webpack 3 stack.
 * Runs before dev/build so npm install does not permanently lose the fix.
 */
const fs = require('fs')
const path = require('path')

function rmDir (dir) {
  if (!fs.existsSync(dir)) return false
  fs.rmSync(dir, { recursive: true, force: true })
  return true
}

// 1) vue-loader prettier: must specify parser (Prettier 1.13+)
const vueLoaderTpl = path.join(
  __dirname,
  '../node_modules/vue-loader/lib/template-compiler/index.js'
)
if (fs.existsSync(vueLoaderTpl)) {
  let src = fs.readFileSync(vueLoaderTpl, 'utf8')
  const from = "prettier.format(code, { semi: false })"
  const to = "prettier.format(code, { semi: false, parser: 'babel' })"
  if (src.includes(from)) {
    fs.writeFileSync(vueLoaderTpl, src.replace(from, to))
    console.log('[patch-deps] vue-loader: prettier parser=babel')
  }
}

// 2) eslint@3 nests shelljs@0.7 which warns on Node 18 circular deps.
//    Remove nested copy so it resolves to root shelljs@0.8.5.
const nestedShelljs = path.join(__dirname, '../node_modules/eslint/node_modules/shelljs')
if (rmDir(nestedShelljs)) {
  console.log('[patch-deps] removed eslint nested shelljs@0.7 (use root 0.8.5)')
}
