<template>
  <router-view />
</template>

<script setup>
</script>

<style>
/* ============ 全局重置 ============ */
*,
*::before,
*::after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

html {
  font-size: 14px;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

html, body, #app {
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto,
    "Helvetica Neue", Arial, "PingFang SC", "Microsoft YaHei", sans-serif;
  color: var(--color-text-primary);
  background: var(--color-bg-page);
}

a {
  color: var(--color-primary);
  text-decoration: none;
}
a:hover {
  color: var(--color-primary-hover);
}

/* ============ 滚动条美化 ============ */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-thumb {
  background: var(--color-fill-3);
  border-radius: 3px;
}
::-webkit-scrollbar-thumb:hover {
  background: var(--color-text-placeholder);
}
::-webkit-scrollbar-track {
  background: transparent;
}

/* ============ Element Plus 覆盖 ============ */

/* 搜索卡片 */
.search-card .el-card__body {
  padding: var(--spacing-md) var(--spacing-md) 0;
}

/* 表格卡片 */
.table-card .el-card__body {
  padding: var(--spacing-md);
}

/* 表格 */
.el-table {
  --el-table-header-bg-color: var(--color-fill-1);
  --el-table-row-hover-bg-color: var(--color-bg-hover);
  --el-table-border-color: var(--color-border);
}
.el-table th.el-table__cell {
  font-weight: 600;
  color: var(--color-text-primary);
  font-size: var(--font-size-sm);
}
.el-table .el-table__cell {
  padding: 10px 0;
}

/* 对话框 */
.el-dialog {
  border-radius: var(--radius-lg);
  --el-dialog-padding-primary: var(--spacing-lg);
}
.el-dialog__header {
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid var(--color-border-light);
  margin-right: 0;
}
.el-dialog__body {
  padding: var(--spacing-lg);
}
.el-dialog__footer {
  padding: var(--spacing-md) var(--spacing-lg);
  border-top: 1px solid var(--color-border-light);
}

/* 分页 */
.el-pagination {
  --el-pagination-button-bg-color: var(--color-bg-white);
}

/* 标签 */
.el-tag {
  border-radius: var(--radius-sm);
}

/* 卡片 */
.el-card {
  border-radius: var(--radius-md);
}

/* 输入框、选择器 */
.el-input__wrapper,
.el-select .el-input__wrapper {
  border-radius: var(--radius-sm);
  transition: border-color var(--transition-fast);
}

/* 左侧菜单 hover */
.el-menu-item:hover,
.el-sub-menu__title:hover {
  color: var(--color-primary) !important;
  background-color: var(--color-primary-bg) !important;
}

/* 响应式 */
@media (max-width: 767px) {
  html {
    font-size: 13px;
  }
}
</style>
