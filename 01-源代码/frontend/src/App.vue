<template>
  <router-view />
</template>

<style>
:root {
  --tpt-deep: #001529;
  --tpt-deep-soft: #0b2946;
  --tpt-primary: #409eff;
  --tpt-primary-strong: #337ecc;
  --tpt-paper: #f0f2f5;
  --tpt-surface: #ffffff;
  --tpt-ink: #263445;
  --tpt-muted: #7b8c9e;
  --tpt-line: #dfe7ef;
  --tpt-serif: 'Noto Serif SC', 'Source Han Serif SC', 'Songti SC', SimSun, serif;

  --el-color-primary: #409eff;
  --el-color-primary-light-3: #79bbff;
  --el-color-primary-light-5: #a0cfff;
  --el-color-primary-light-7: #c6e2ff;
  --el-color-primary-light-8: #d9ecff;
  --el-color-primary-light-9: #ecf5ff;
  --el-color-primary-dark-2: #337ecc;
  --el-text-color-primary: #263445;
  --el-text-color-regular: #495c70;
  --el-text-color-secondary: #7b8c9e;
  --el-text-color-placeholder: #a5b2c0;
  --el-border-color: #d7e1eb;
  --el-border-color-light: #e4ebf2;
  --el-border-color-lighter: #ebf0f5;
  --el-border-color-extra-light: #f2f6fa;
  --el-fill-color-light: #f4f8fb;
  --el-fill-color-lighter: #f8fafc;
  --el-fill-color-extra-light: #fbfdff;
  --el-fill-color-blank: #ffffff;
  --el-bg-color: #ffffff;
  --el-bg-color-overlay: #ffffff;
  --el-border-radius-base: 8px;
  --el-border-radius-small: 6px;
  --el-table-header-bg-color: #eef4fa;
  --el-table-header-text-color: #566b7f;
  --el-table-row-hover-bg-color: #f4f9fd;
  --el-table-border-color: #e6edf4;
  --el-table-bg-color: #ffffff;
  --el-table-tr-bg-color: #ffffff;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  font-family: 'Helvetica Neue', 'PingFang SC', 'Microsoft YaHei', 'Noto Sans SC', Arial, sans-serif;
  color: var(--tpt-ink);
  background: var(--tpt-paper);
  -webkit-font-smoothing: antialiased;
  text-rendering: optimizeLegibility;
}

body {
  min-width: 320px;
  font-size: 14px;
}

::selection {
  color: #183b59;
  background: #cfe4f8;
}

::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: transparent;
}

::-webkit-scrollbar-thumb {
  border: 2px solid transparent;
  border-radius: 999px;
  background: #bccad8;
  background-clip: padding-box;
}

.page-card {
  margin: 20px 24px;
  padding: 24px 26px;
  border: 1px solid var(--tpt-line);
  border-radius: 18px;
  background: var(--tpt-surface);
  box-shadow: 0 14px 34px rgba(22, 51, 79, 0.06), 0 1px 2px rgba(22, 51, 79, 0.04);
}

.page-card h2,
.page-card h3 {
  color: var(--tpt-ink);
}

.page-card h3 {
  margin-bottom: 12px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.1px;
}

.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 18px;
  flex-wrap: wrap;
  align-items: center;
}

.rich-html img {
  max-width: 100%;
}

.rich-html table {
  border-collapse: collapse;
}

.rich-html table td, .rich-html table th {
  border: 1px solid #ddd;
  padding: 4px 8px;
}

.el-button {
  font-weight: 500;
}

.el-input__wrapper,
.el-select__wrapper,
.el-textarea__inner {
  background-color: #ffffff;
}

.el-input__wrapper.is-focus,
.el-select__wrapper.is-focused,
.el-textarea__inner:focus {
  box-shadow: 0 0 0 1px var(--tpt-primary) inset, 0 0 0 3px rgba(64, 158, 255, 0.12);
}

.el-table {
  --el-table-border-color: #e6edf4;
  --el-table-header-bg-color: #eef4fa;
  border-radius: 12px;
  color: #3e5368;
}

.el-table th.el-table__cell {
  color: #566b7f;
  font-weight: 600;
  letter-spacing: 0.2px;
  background: #eef4fa;
}

.el-table td.el-table__cell {
  border-bottom-color: #edf2f7;
}

.el-table__inner-wrapper::before {
  display: none;
}

.el-tag {
  border-radius: 6px;
  font-weight: 500;
}

.el-tabs__item {
  font-weight: 500;
}

.el-dialog {
  overflow: hidden;
  border-radius: 18px;
  box-shadow: 0 28px 80px rgba(17, 39, 61, 0.24);
}

.el-dialog__header {
  margin-right: 0;
  padding-bottom: 14px;
  border-bottom: 1px solid #e5edf5;
}

.el-dialog__title {
  color: #18314a;
  font-family: var(--tpt-serif);
  font-weight: 700;
}

.el-message-box {
  border-radius: 18px;
}

.el-dropdown-menu {
  padding: 6px;
  border-radius: 12px;
}

.el-dropdown-menu__item {
  border-radius: 7px;
}
</style>
