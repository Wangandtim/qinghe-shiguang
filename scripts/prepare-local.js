const fs = require('fs')
const path = require('path')
const { spawnSync } = require('child_process')

const root = path.resolve(__dirname, '..')
const database = process.env.DB_NAME || 'wx_jkys_local'
if (!/^[a-zA-Z0-9_]+$/.test(database)) throw new Error('Invalid DB_NAME')

function query(sql, selectDatabase = false) {
  const result = spawnSync('mysql', [
    '--host', process.env.DB_HOST || '127.0.0.1',
    '--port', process.env.DB_PORT || '3306',
    '--user', process.env.DB_USERNAME || 'root',
    '--default-character-set=utf8mb4', '--batch', '--skip-column-names',
    ...(selectDatabase ? ['--database', database] : [])
  ], {
    input: sql, encoding: 'utf8', maxBuffer: 20 * 1024 * 1024,
    env: { ...process.env, MYSQL_PWD: process.env.DB_PASSWORD || '' },
    windowsHide: true
  })
  if (result.error) throw result.error
  if (result.status !== 0) throw new Error(result.stderr)
  return result.stdout.trim()
}

const sql = fs.readFileSync(path.join(root, 'scripts', 'sql', 'schema-demo.sql'), 'utf8')
const exists = query(`SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name='${database}';`) === '1'
if (!exists) query(`CREATE DATABASE \`${database}\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`)
const tables = query(`SELECT table_name FROM information_schema.tables WHERE table_schema='${database}';`).split(/\r?\n/).filter(Boolean)
if (tables.length === 0) {
  query(sql, true)
  console.log(`Imported project data into ${database}.`)
} else {
  const expected = [...sql.matchAll(/CREATE TABLE `([^`]+)`/g)].map(match => match[1])
  const missing = expected.filter(name => !tables.includes(name))
  if (missing.length) throw new Error(`Database ${database} is incomplete (${missing.join(', ')}). Existing data was preserved. Use a new DB_NAME.`)
  console.log(`Using existing ${database}; no data was overwritten.`)
}

query(fs.readFileSync(path.join(root, 'scripts', 'sql', '001-food-categories.sql'), 'utf8'), true)

const materialSqlPath = path.join(root, 'scripts', 'sql', '002-material-library.sql')
const materialSql = fs.existsSync(materialSqlPath) ? fs.readFileSync(materialSqlPath, 'utf8') : ''
const migratePath = path.join(root, 'scripts', 'migrate-material.js')
if (fs.existsSync(migratePath)) {
  const migration = spawnSync(process.execPath, [migratePath], {
    stdio: 'inherit', env: process.env, windowsHide: true
  })
  if (migration.error) {
    console.warn('Material migration warning:', migration.error.message)
  } else if (migration.status !== 0) {
    console.warn('Material migration warning: migration exited with code', migration.status)
  }
}

// Restore original upload filenames from the included source pictures.
const uploadRoot = path.resolve(process.env.UPLOAD_PATH || path.join(root, 'wx_serve', 'data', 'upload'))
const pictures = path.join(root, '健康饮食')
const pictureDirs = [pictures, path.join(pictures, '素材库')]
const importSqlDir = path.join(root, '素材库', '05_项目导入')
const importSql = fs.existsSync(importSqlDir)
  ? fs.readdirSync(importSqlDir).filter(name => name.endsWith('.sql'))
    .map(name => fs.readFileSync(path.join(importSqlDir, name), 'utf8')).join('\n')
  : ''
const pictureSql = sql + '\n' + materialSql + '\n' + importSql
let restored = 0
for (const relative of new Set(pictureSql.match(/\/profile\/[^'"\s\\]+\.(?:png|jpe?g)/gi) || [])) {
  const filename = path.basename(relative)
  const original = filename.replace(/_\d{14}[A-Z]\d+(?=\.)/, '')
  const source = pictureDirs.map(dir => path.join(dir, original)).find(p => fs.existsSync(p))
  const destination = path.resolve(uploadRoot, relative.slice('/profile/'.length))
  if (!destination.startsWith(uploadRoot + path.sep)) throw new Error('Invalid upload path')
  if (!fs.existsSync(destination) && source) {
    fs.mkdirSync(path.dirname(destination), { recursive: true })
    fs.copyFileSync(source, destination)
    restored++
  }
}
console.log(`Restored ${restored} upload pictures.`)
const hero = path.join(uploadRoot, 'ui', 'meal-hero.jpg')
fs.mkdirSync(path.dirname(hero), { recursive: true })
if (!fs.existsSync(hero)) fs.copyFileSync(path.join(root, 'wx_admin', 'src', 'assets', 'images', 'login-background.jpg'), hero)
