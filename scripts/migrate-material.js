const fs = require('fs')
const path = require('path')
const { spawnSync } = require('child_process')

const root = path.resolve(__dirname, '..')
const database = process.env.DB_NAME || 'wx_jkys_local'
if (!/^[a-zA-Z0-9_]+$/.test(database)) {
  console.warn('Material migration warning: invalid DB_NAME')
  process.exit(0)
}

function query(sql, selectDatabase = true) {
  const result = spawnSync('mysql', [
    '--host', process.env.DB_HOST || '127.0.0.1',
    '--port', process.env.DB_PORT || '3306',
    '--user', process.env.DB_USERNAME || 'root',
    '--default-character-set=utf8mb4', '--batch', '--skip-column-names',
    ...(selectDatabase ? ['--database', database] : [])
  ], {
    input: sql, encoding: 'utf8', maxBuffer: 32 * 1024 * 1024,
    env: { ...process.env, MYSQL_PWD: process.env.DB_PASSWORD || '' },
    windowsHide: true
  })
  if (result.error) throw result.error
  if (result.status !== 0) throw new Error(result.stderr || 'mysql command failed')
  return result.stdout.trim()
}

function readSql(name) {
  return fs.readFileSync(path.join(root, 'scripts', 'sql', name), 'utf8')
}

function markerExists(id) {
  return query(`SELECT COUNT(*) FROM sys_migration WHERE id='${id}';`) === '1'
}

// 标记丢失但数据其实已就位时，自愈恢复标记，避免每次启动重试 002 并报 duplicate key
function recoverMaterialMarker() {
  let hasDish = false
  let hasTags = false
  let sentinel = 0
  try {
    hasDish = query(`SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='${database}' AND table_name='wx_dish';`) === '1'
    hasTags = query(`SELECT COUNT(*) FROM information_schema.columns WHERE table_schema='${database}' AND table_name='wx_food' AND column_name='health_tags';`) === '1'
    sentinel = Number(query(`SELECT COUNT(*) FROM wx_food WHERE food_name IN ('藜麦','秋葵','甜椒','芋头','榛子','腰果') AND food_zl LIKE '来源：中国食物成分表%';`))
  } catch (error) {
    return false
  }
  if (hasDish && hasTags && sentinel >= 4) {
    query(`INSERT INTO sys_migration (id, applied_time, note)
      VALUES ('material_library_v1', NOW(), 'recovered: material data already present; marker restored')
      ON DUPLICATE KEY UPDATE note=VALUES(note);`)
    console.log('Material migration marker recovered (existing material data detected; 002 not re-run).')
    return true
  }
  return false
}

function recoverDedupeMarker() {
  try {
    const dup = Number(query(`SELECT COUNT(*) FROM (SELECT food_name FROM wx_food GROUP BY food_name HAVING COUNT(*)>1) t;`))
    const total = Number(query('SELECT COUNT(*) FROM wx_food;'))
    const materialRows = Number(query(`SELECT COUNT(*) FROM wx_food WHERE food_zl LIKE '来源：中国食物成分表%';`))
    if (dup === 0 && total >= 120 && materialRows >= 100) {
      query(`INSERT INTO sys_migration (id, applied_time, note)
        VALUES ('food_dedupe_v1', NOW(), 'recovered: no duplicate food names detected; marker restored')
        ON DUPLICATE KEY UPDATE note=VALUES(note);`)
      console.log('Food dedupe marker recovered (no duplicate food names detected).')
      return true
    }
  } catch (error) {
    console.warn('Material migration warning (dedupe marker recovery skipped):', error.message.trim())
  }
  return false
}

function recoverHealthArticlesMarker() {
  try {
    const exists = query(`SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='${database}' AND table_name='wx_health_article';`) === '1'
    const count = exists ? Number(query(`SELECT COUNT(*) FROM wx_health_article WHERE status='0';`)) : 0
    if (exists && count >= 12) {
      query(`INSERT INTO sys_migration (id, applied_time, note)
        VALUES ('health_articles_v1', NOW(), 'recovered: health article seed already present; marker restored')
        ON DUPLICATE KEY UPDATE note=VALUES(note);`)
      console.log('Health article migration marker recovered (existing seed detected).')
      return true
    }
  } catch (error) {
    console.warn('Migration warning (health article marker recovery skipped):', error.message.trim())
  }
  return false
}

function applyHealthArticlesMigration() {
  try {
    let applied = markerExists('health_articles_v1')
    if (!applied) applied = recoverHealthArticlesMarker()
    if (!applied) {
      console.log('Applying health articles migration (004)...')
      query(readSql('004-health-articles.sql'))
      applied = markerExists('health_articles_v1')
    }
    if (!applied) {
      console.warn('Migration warning: 004 did not set health_articles_v1')
    }
  } catch (error) {
    console.warn('Migration warning (004 skipped):', error.message.trim())
  }
}

function applyHealthArticleAdminMigration() {
  try {
    let applied = markerExists('health_article_admin_v1')
    if (!applied) {
      console.log('Applying health article admin migration (005)...')
      query(readSql('005-health-article-admin.sql'))
      applied = markerExists('health_article_admin_v1')
    }
    if (!applied) {
      console.warn('Migration warning: 005 did not set health_article_admin_v1')
    }
  } catch (error) {
    console.warn('Migration warning (005 skipped):', error.message.trim())
  }
}

function healthArticleCoversReady() {
  try {
    const exists = query(`SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='${database}' AND table_name='wx_health_article';`) === '1'
    if (!exists) return false
    const count = Number(query(`SELECT COUNT(*) FROM wx_health_article
      WHERE cover_image IS NOT NULL AND cover_image <> '' AND cover_image <> 'NULL';`))
    return count >= 12
  } catch (error) {
    return false
  }
}

function recoverHealthArticleCoverMarker() {
  try {
    if (!healthArticleCoversReady()) return false
    query(`INSERT INTO sys_migration (id, applied_time, note)
      VALUES ('health_article_cover_v1', NOW(), 'recovered: 12 health article covers already present; marker restored')
      ON DUPLICATE KEY UPDATE note=VALUES(note);`)
    console.log('Health article cover marker recovered (existing covers detected).')
    return true
  } catch (error) {
    console.warn('Migration warning (health article cover marker recovery skipped):', error.message.trim())
    return false
  }
}

function applyHealthArticleCoverMigration() {
  try {
    let applied = markerExists('health_article_cover_v1')
    if (applied && !healthArticleCoversReady()) {
      console.log('Health article cover marker present but covers incomplete; re-applying 006...')
      applied = false
    }
    if (!applied) applied = recoverHealthArticleCoverMarker()
    if (!applied) {
      console.log('Applying health article cover migration (006)...')
      query(readSql('006-health-article-covers.sql'))
      applied = markerExists('health_article_cover_v1')
    }
    if (!applied) {
      console.warn('Migration warning: 006 did not set health_article_cover_v1')
    }
  } catch (error) {
    console.warn('Migration warning (006 skipped):', error.message.trim())
  }
}

function userProfileColumnsReady() {
  try {
    const columns = Number(query(`SELECT COUNT(*) FROM information_schema.columns
      WHERE table_schema='${database}' AND table_name='wx_userinfo'
        AND column_name IN ('activity_level','fitness_goal','diet_preferences');`))
    return columns === 3
  } catch (error) {
    return false
  }
}

function recoverUserProfileMarker() {
  try {
    if (!userProfileColumnsReady()) return false
    query(`INSERT INTO sys_migration (id, applied_time, note)
      VALUES ('user_profile_v2', NOW(), 'recovered: user profile columns already present; marker restored')
      ON DUPLICATE KEY UPDATE note=VALUES(note);`)
    console.log('User profile migration marker recovered (existing columns detected).')
    return true
  } catch (error) {
    console.warn('Migration warning (user profile marker recovery skipped):', error.message.trim())
    return false
  }
}

function applyUserProfileMigration() {
  try {
    let applied = markerExists('user_profile_v2')
    if (applied && !userProfileColumnsReady()) {
      console.log('User profile marker present but columns incomplete; re-applying 007...')
      applied = false
    }
    if (!applied) applied = recoverUserProfileMarker()
    if (!applied) {
      console.log('Applying user profile migration (007)...')
      query(readSql('007-user-profile-v2.sql'))
      applied = markerExists('user_profile_v2')
    }
    if (!applied) {
      console.warn('Migration warning: 007 did not set user_profile_v2')
    }
  } catch (error) {
    console.warn('Migration warning (007 skipped):', error.message.trim())
  }
}

function mealSeedDishesReady() {
  try {
    const rows = Number(query(`SELECT COUNT(*) FROM wx_dish
      WHERE dish_name IN ('黑椒香煎鸡胸','虾仁蒸蛋','藜麦糙米饭','黑米杂粮饭','陈醋拌木耳','白灼芥蓝','白灼菠菜','白灼西兰花');`))
    return rows === 8
  } catch (error) {
    return false
  }
}

function recoverMealSeedMarkers() {
  try {
    if (!mealSeedDishesReady()) return false
    query(`INSERT INTO sys_migration (id, applied_time, note)
      VALUES ('dinner_dishes_v1', NOW(), 'recovered: 008 dinner dishes already present; marker restored')
      ON DUPLICATE KEY UPDATE note=VALUES(note);
      INSERT INTO sys_migration (id, applied_time, note)
      VALUES ('lunch_fiber_v1', NOW(), 'recovered: 008 lunch fiber dishes already present; marker restored')
      ON DUPLICATE KEY UPDATE note=VALUES(note);`)
    console.log('Meal seed markers recovered (008 rows detected).')
    return true
  } catch (error) {
    console.warn('Migration warning (meal seed marker recovery skipped):', error.message.trim())
    return false
  }
}

function applyMealSeedMigration() {
  try {
    const dinnerApplied = markerExists('dinner_dishes_v1')
    const lunchApplied = markerExists('lunch_fiber_v1')
    const rowsReady = mealSeedDishesReady()
    if (dinnerApplied && lunchApplied && rowsReady) return
    if (rowsReady) {
      recoverMealSeedMarkers()
      return
    }
    console.log('Applying meal seed migration (008)...')
    query(readSql('008-dinner-and-lunch-fiber.sql'))
    const ready = mealSeedDishesReady()
    if (!ready) {
      console.warn('Migration warning: 008 meal seed rows are incomplete')
    }
  } catch (error) {
    console.warn('Migration warning (008 skipped):', error.message.trim())
  }
}

function applyUserLikeMigration() {
  try {
    let applied = markerExists('user_like_v1')
    if (applied && !userLikeTableReady()) {
      console.log('User like marker present but table missing; re-applying 009...')
      applied = false
    }
    if (!applied && userLikeTableReady()) {
      query(`INSERT INTO sys_migration (id, applied_time, note)
        VALUES ('user_like_v1', NOW(), 'recovered: wx_user_like already present; marker restored')
        ON DUPLICATE KEY UPDATE note=VALUES(note);`)
      applied = true
    }
    if (!applied) {
      console.log('Applying user like migration (009)...')
      query(readSql('009-user-like.sql'))
      applied = markerExists('user_like_v1')
    }
    if (!applied) {
      console.warn('Migration warning: 009 did not set user_like_v1')
    }
  } catch (error) {
    console.warn('Migration warning (009 skipped):', error.message.trim())
  }
}

function applyFoodMilkMigration() {
  try {
    if (markerExists('milk_food_v1')) return
    console.log('Applying milk food migration (010)...')
    query(readSql('010-milk-food.sql'))
    if (!markerExists('milk_food_v1')) {
      console.warn('Migration warning: 010 did not set milk_food_v1')
    }
  } catch (error) {
    console.warn('Migration warning (010 skipped):', error.message.trim())
  }
}

function userLikeTableReady() {
  try {
    return Number(query(`SELECT COUNT(*) FROM information_schema.tables
      WHERE table_schema = DATABASE() AND table_name = 'wx_user_like';`)) === 1
  } catch (error) {
    return false
  }
}

function main() {
  try {
    query(`CREATE TABLE IF NOT EXISTS sys_migration (
      id varchar(64) PRIMARY KEY,
      applied_time datetime NOT NULL,
      note varchar(255)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;`)
  } catch (error) {
    console.warn('Material migration warning: cannot initialize sys_migration:', error.message.trim())
    return
  }

  // 004/005 与食材迁移相互独立，先执行，避免 002/003 失败时阻断文章模块。
  applyHealthArticlesMigration()
  applyHealthArticleAdminMigration()
  applyHealthArticleCoverMigration()
  applyUserProfileMigration()
  applyMealSeedMigration()
  applyUserLikeMigration()
  applyFoodMilkMigration()

  let materialApplied = false
  try {
    materialApplied = markerExists('material_library_v1')
    if (!materialApplied) materialApplied = recoverMaterialMarker()
    if (!materialApplied) {
      console.log('Applying material library migration (002)...')
      query(readSql('002-material-library.sql'))
      materialApplied = markerExists('material_library_v1')
    }
  } catch (error) {
    console.warn('Material migration warning (002 skipped):', error.message.trim())
    return
  }

  if (!materialApplied) {
    console.warn('Material migration warning: 002 did not set material_library_v1; 003 skipped')
    return
  }

  try {
    let dedupeApplied = markerExists('food_dedupe_v1')
    if (!dedupeApplied) dedupeApplied = recoverDedupeMarker()
    if (!dedupeApplied) {
      console.log('Applying food dedupe migration (003)...')
      query(readSql('003-merge-duplicate-foods.sql'))
    }
  } catch (error) {
    console.warn('Material migration warning (003 skipped):', error.message.trim())
  }
}

main()
