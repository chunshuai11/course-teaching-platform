<template>
  <router-view />
</template>

<style>
:root {
  --tpt-deep: #12372f;
  --tpt-deep-soft: #1d4b3f;
  --tpt-primary: #2c6b5b;
  --tpt-primary-strong: #1f5144;
  --tpt-gold: #c49a5a;
  --tpt-paper: #f3f0e8;
  --tpt-surface: #fffdf8;
  --tpt-ink: #22362e;
  --tpt-muted: #7b8d84;
  --tpt-line: #e7dfd1;
  --tpt-serif: 'Noto Serif SC', 'Source Han Serif SC', 'Songti SC', SimSun, serif;

  --el-color-primary: #2c6b5b;
  --el-color-primary-light-3: #5e9385;
  --el-color-primary-light-5: #91bbae;
  --el-color-primary-light-7: #bdd6ce;
  --el-color-primary-light-8: #d4e3dd;
  --el-color-primary-light-9: #edf5f1;
  --el-color-primary-dark-2: #1f5144;
  --el-color-success: #4e8069;
  --el-color-success-light-3: #719a86;
  --el-color-success-light-5: #95b5a5;
  --el-color-success-light-7: #c0d4ca;
  --el-color-success-light-8: #d7e4dd;
  --el-color-success-light-9: #edf4f0;
  --el-color-success-dark-2: #3b6653;
  --el-color-warning: #b58945;
  --el-color-warning-light-3: #c5a069;
  --el-color-warning-light-5: #d7bc95;
  --el-color-warning-light-7: #e7d5bb;
  --el-color-warning-light-8: #efe3d1;
  --el-color-warning-light-9: #f8f2e8;
  --el-color-warning-dark-2: #906b36;
  --el-color-danger: #b76151;
  --el-color-danger-light-3: #c68275;
  --el-color-danger-light-5: #d6a49b;
  --el-color-danger-light-7: #e6c8c2;
  --el-color-danger-light-8: #eed8d4;
  --el-color-danger-light-9: #f8eeeb;
  --el-color-danger-dark-2: #924c40;
  --el-color-info: #7e9389;
  --el-color-info-light-3: #98aaa1;
  --el-color-info-light-5: #b2c0b9;
  --el-color-info-light-7: #d0dbd6;
  --el-color-info-light-8: #e1e8e5;
  --el-color-info-light-9: #f0f4f2;
  --el-color-info-dark-2: #65766e;
  --el-text-color-primary: #22362e;
  --el-text-color-regular: #44584e;
  --el-text-color-secondary: #7b8d84;
  --el-text-color-placeholder: #a4ada7;
  --el-border-color: #ded6c8;
  --el-border-color-light: #e7dfd2;
  --el-border-color-lighter: #ede6da;
  --el-border-color-extra-light: #f3ede3;
  --el-fill-color-light: #f6f2ea;
  --el-fill-color-lighter: #faf7f1;
  --el-fill-color-extra-light: #fcfaf5;
  --el-fill-color-blank: #fffdf8;
  --el-bg-color: #fffdf8;
  --el-bg-color-overlay: #fffdf8;
  --el-border-radius-base: 8px;
  --el-border-radius-small: 6px;
  --el-table-header-bg-color: #f7f2e8;
  --el-table-header-text-color: #62766b;
  --el-table-row-hover-bg-color: #f5f8f4;
  --el-table-border-color: #ece4d7;
  --el-table-bg-color: #fffdf8;
  --el-table-tr-bg-color: #fffdf8;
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
  color: #183b30;
  background: #cfe2d8;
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
  background: #c9c2b4;
  background-clip: padding-box;
}

.page-card {
  margin: 20px 24px;
  padding: 24px 26px;
  border: 1px solid var(--tpt-line);
  border-radius: 18px;
  background: var(--tpt-surface);
  box-shadow: 0 14px 34px rgba(34, 56, 46, 0.045), 0 1px 2px rgba(34, 56, 46, 0.035);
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

.el-button--primary {
  --el-button-hover-bg-color: var(--tpt-primary-strong);
  --el-button-hover-border-color: var(--tpt-primary-strong);
  --el-button-active-bg-color: #184235;
  --el-button-active-border-color: #184235;
}

.el-input__wrapper,
.el-select__wrapper,
.el-textarea__inner {
  background-color: #fffdf9;
}

.el-input__wrapper.is-focus,
.el-select__wrapper.is-focused,
.el-textarea__inner:focus {
  box-shadow: 0 0 0 1px var(--tpt-primary) inset, 0 0 0 3px rgba(44, 107, 91, 0.1);
}

.el-table {
  --el-table-border-color: #ece4d7;
  --el-table-header-bg-color: #f7f2e8;
  border-radius: 12px;
  color: #3e5147;
}

.el-table th.el-table__cell {
  color: #5d7066;
  font-weight: 600;
  letter-spacing: 0.2px;
  background: #f7f2e8;
}

.el-table td.el-table__cell {
  border-bottom-color: #f0e8dc;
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
  box-shadow: 0 28px 80px rgba(18, 43, 34, 0.24);
}

.el-dialog__header {
  margin-right: 0;
  padding-bottom: 14px;
  border-bottom: 1px solid #ece4d6;
}

.el-dialog__title {
  color: #1f382f;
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
