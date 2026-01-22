<template>
  <!-- 整个页面统一布局-->
   <el-container>
    <el-header height="60px">
      <h1>🚦阡陌智算 · 交通时序预测系统</h1>
    </el-header>
    <el-main>
      <!-- 路由出口：根据当前 URL 渲染不同页面 -->
       <router-view/>
    </el-main>
   </el-container>
</template>

<style>
/* 全局样式 */
body {
  margin: 0;
  font-family: "Helvetica Neue", Helvetica, Arial, sans-serif;
}
</style>