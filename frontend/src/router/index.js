import { createRouter, createWebHistory } from 'vue-router'
import Home from '@/views/Home.vue'
import Predict from '@/views/Predict.vue'
import ChatAI from '@/views/ChatAI.vue'
import RoadHeatMap from '@/views/RoadHeatMap.vue'

const routes = [
    { path: '/', redirect: '/home' },
    { path: '/home', component: Home },
    { path: '/predict', component: Predict },
    { path: '/chat', component: ChatAI },
    { path: '/map', component: RoadHeatMap }
]

export default createRouter({
    history: createWebHistory(),
    routes
})