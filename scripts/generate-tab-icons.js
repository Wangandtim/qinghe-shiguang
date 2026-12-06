const fs = require('fs')
const path = require('path')
const root = path.resolve(__dirname, '..')
const sharp = require(path.join(root, '.local/design-tools/node_modules/sharp'))
const lucide = path.join(root, '.local/design-tools/node_modules/lucide-static')
const output = path.join(root, 'wx_healthy_diet/static/navigation')
const names = ['house', 'notebook-pen', 'sprout', 'messages-square', 'user-round']
async function generate() {
  fs.mkdirSync(output, { recursive: true })
  for (const name of names) {
    const source = fs.readFileSync(path.join(lucide, 'icons', name + '.svg'), 'utf8')
    for (const [state, color] of [['off', '#89957e'], ['on', '#2b684c']]) {
      await sharp(Buffer.from(source.replace(/currentColor/g, color))).resize(72, 72).png().toFile(path.join(output, name + '-' + state + '.png'))
    }
  }
  fs.copyFileSync(path.join(lucide, 'LICENSE'), path.join(output, 'LICENSE.lucide.txt'))
  console.log('Generated 10 navigation icons from Lucide.')
}
generate().catch(error => { console.error(error); process.exitCode = 1 })
