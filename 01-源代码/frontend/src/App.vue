<template>
  <router-view />
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
html, body, #app {
  height: 100%;
  font-family: 'Helvetica Neue', 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  background: #f0f2f5;
}
.page-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin: 16px;
}
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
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
</style>
