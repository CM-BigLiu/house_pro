<template>
  <el-container class="admin-layout">
    <!-- 浅色侧边导航 240px，选中项蓝色竖条 -->
    <el-aside width="240px" class="layout-aside">
      <div class="logo-box">
        <div class="logo-mark">代</div>
        <div class="logo-name">
          代老大的房产
          <span>经纪人工作台</span>
        </div>
      </div>
      <el-scrollbar class="menu-scroll">
        <el-menu :default-active="activePath" router class="side-menu">
          <template v-for="m in menus" :key="m.id">
            <!-- 分组（有 children）：二级菜单 -->
            <el-sub-menu v-if="m.children && m.children.length" :index="'group-' + m.id">
              <template #title>
                <el-icon><component :is="iconOf(m.icon)" /></el-icon>
                <span>{{ m.title }}</span>
              </template>
              <el-menu-item v-for="c in m.children" :key="c.id" :index="c.path">
                <el-icon><component :is="iconOf(c.icon)" /></el-icon>
                <span>{{ c.title }}</span>
              </el-menu-item>
            </el-sub-menu>
            <!-- 普通菜单项 -->
            <el-menu-item v-else :index="m.path">
              <el-icon><component :is="iconOf(m.icon)" /></el-icon>
              <span>{{ m.title }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <el-container class="layout-body">
      <!-- 顶栏 60px -->
      <el-header height="60px" class="layout-header">
        <div class="header-title">{{ route.meta.title || '' }}</div>
        <el-dropdown trigger="click" @command="onCommand">
         <div class="user-entry">
            <div class="avatar">{{ avatarText }}</div>
            <span class="name">{{ adminInfo.username || '-' }}</span>
            <el-tag size="small" :type="roleType" effect="light">
              {{ roleLabel }}
            </el-tag>
            <el-icon class="arrow"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  DataAnalysis,
  House,
  OfficeBuilding,
  Calendar,
  Document,
  DocumentAdd,
  MapLocation,
  Camera,
  Key,
  Star,
  ArrowDown,
  SwitchButton,
  User,
  UserFilled,
  Clock,
  List,
  Menu as IconMenu,
  Setting,
  Lock
} from '@element-plus/icons-vue'
import { getAdminInfo, clearAuth, isAdmin, isManager, isSales } from '../utils/auth.js'
import { getMyMenus } from '../api/index.js'

const route = useRoute()
const router = useRouter()

// 图标名 → 组件映射（sys_menu.icon 存 Element Plus 图标名）
const iconMap = {
  DataAnalysis,
  House,
  OfficeBuilding,
  Calendar,
  Document,
  DocumentAdd,
  MapLocation,
  Camera,
  Key,
  Star,
  User,
  UserFilled,
  Clock,
  List,
  Menu: IconMenu,
  Setting,
  Lock
}
const iconOf = (name) => iconMap[name] || Document

// 菜单由后端按角色下发（/api/admin/menu/my）；接口失败时回退到数据看板
const menus = ref([])
onMounted(async () => {
  try {
    menus.value = await getMyMenus()
  } catch (e) {
    menus.value = [{ id: 1, parentId: 0, title: '数据看板', path: '/dashboard', icon: 'DataAnalysis', children: [] }]
  }
})

// 带 query 的菜单路径（如 /customer?type=1）激活时按 path 前缀匹配
const activePath = computed(() => route.fullPath)
const adminInfo = getAdminInfo()
const isAdminRole = isAdmin()
const avatarText = computed(() => (adminInfo.username || 'U').slice(0, 1).toUpperCase())
const roleLabel = computed(() => adminInfo.roleName || (isAdmin() ? '管理员' : isManager() ? '店长' : isSales() ? '业务员' : '经纪人'))
const roleType = computed(() => isAdmin() ? 'danger' : isManager() ? 'warning' : isSales() ? 'primary' : 'info')

async function onCommand(command) {
  if (command !== 'logout') return
  try {
    await ElMessageBox.confirm('确认退出登录？', '提示', {
      type: 'warning',
      confirmButtonText: '退出',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  clearAuth()
  router.replace('/login')
}
</script>

<style lang="less" scoped>
.admin-layout {
  height: 100%;
}

.layout-aside {
  background: var(--pj-bg-card);
  border-right: 1px solid var(--pj-border-color);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.logo-box {
  height: var(--pj-header-height);
  display: flex;
  align-items: center;
  padding: 0 20px;
  border-bottom: 1px solid var(--pj-border-color);
  flex-shrink: 0;

  .logo-mark {
    width: 32px;
    height: 32px;
    border-radius: var(--pj-radius);
    background: var(--pj-primary);
    color: #fff;
    font-size: 18px;
    font-weight: 600;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 10px;
  }

  .logo-name {
    font-size: 16px;
    font-weight: 600;
    color: var(--pj-text-title);
    line-height: 1.2;
    display: flex;
    flex-direction: column;

    span {
      font-size: 12px;
      font-weight: 400;
      color: var(--pj-text-aux);
    }
  }
}

.menu-scroll {
  flex: 1;
}

.side-menu {
  border-right: none;
  padding: 8px 0;

  :deep(.el-sub-menu__title) {
    height: 44px;
    line-height: 44px;
    margin: 2px 0;
    color: var(--pj-text-body);

    &:hover {
      background-color: var(--pj-bg-hover);
      color: var(--pj-primary);
    }
  }

  .el-menu-item {
    height: 44px;
    line-height: 44px;
    margin: 2px 0;
    color: var(--pj-text-body);
    position: relative;

    &:hover {
      background-color: var(--pj-bg-hover);
      color: var(--pj-primary);
    }

    &.is-active {
      color: var(--pj-primary);
      background-color: var(--pj-primary-light);
      font-weight: 500;

      // 选中项蓝色竖条
      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 0;
        bottom: 0;
        width: 3px;
        background: var(--pj-primary);
      }
    }
  }
}

.layout-body {
  flex-direction: column;
}

.layout-header {
  background: var(--pj-bg-card);
  border-bottom: 1px solid var(--pj-border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;

  .header-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--pj-text-title);
  }

  .user-entry {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    outline: none;

    .avatar {
      width: 28px;
      height: 28px;
      border-radius: 50%;
      background: var(--pj-primary);
      color: #fff;
      font-size: 13px;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .name {
      color: var(--pj-text-title);
      font-size: 14px;
    }

    .arrow {
      color: var(--pj-text-aux);
      font-size: 12px;
    }
  }
}

.layout-main {
  background: var(--pj-bg-page);
  padding: 0;
  overflow-y: auto;
}
</style>
