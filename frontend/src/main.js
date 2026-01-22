import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'leaflet/dist/leaflet.css';
import 'leaflet';
import 'leaflet.heat';

const app = createApp(App)
app.use(createPinia())          // 注册 pinia
app.use(router)                 // 注册路由
app.use(ElementPlus)            // 注册 ElementPlus 组件库
app.mount('#app')               // 把根组件渲染到 <div id="app">