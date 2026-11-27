'use strict'
// Webpack 3 uses md4; OpenSSL 3 (Node 17+) removed it. Patch before webpack loads.
const crypto = require('crypto')
try {
  crypto.createHash('md4')
} catch (err) {
  const origCreateHash = crypto.createHash
  crypto.createHash = function (algorithm, options) {
    if (algorithm === 'md4') {
      algorithm = 'sha256'
    }
    return origCreateHash.call(this, algorithm, options)
  }
}
