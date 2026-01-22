# Vue 3 + Vite

This template should help get you started developing with Vue 3 in Vite. The template uses Vue 3 `<script setup>` SFCs, check out the [script setup docs](https://v3.vuejs.org/api/sfc-script-setup.html#sfc-script-setup) to learn more.

Learn more about IDE Support for Vue in the [Vue Docs Scaling up Guide](https://vuejs.org/guide/scaling-up/tooling.html#ide-support).

# 项目目录结构

```
traffic-ui
├─ src
│  ├─ main.js          # 入口，像 Spring Boot 的 @SpringBootApplication
│  ├─ App.vue          # 根组件，相当于整个页面的“布局模板”
│  ├─ router/index.js  # 路由，URL → 组件 的映射表
│  ├─ stores/index.js  # Pinia 全局状态，类似 Java 的 ThreadLocal
│  ├─ api/index.js     # 所有后端接口封装，像 service 层
│  └─ views            # 页面级组件，一个 .vue 文件就是一个页面
│     ├─ Home.vue
│     └─ Predict.vue
└─ vite.config.js      # Vite 的 application.yml
```