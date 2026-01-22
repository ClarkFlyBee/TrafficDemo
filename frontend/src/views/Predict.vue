<template>
    <div>
        <el-select v-model="roadId" placeholder="选择路段" @change="refresh">
            <el-option label="北五环" value="road1"/>
            <el-option label="东三环" value="road2"/>
        </el-select>
        <div ref="chart" style="width:100%;height:400px;"></div>
    </div>
</template>

<script setup>
import {ref, onMounted, onUnmounted} from 'vue'
import * as echarts from 'echarts'
import {getPredict} from '@/api'
import {useRoadStore} from '@/stores'

const roadStore = useRoadStore()
const roadId = ref(roadStore.roadId)
const chart = ref(null)
let myChart, timer

function initChart(){
    myChart = echarts.init(chart.value)
    myChart.setOption({
        title: {text: '实时预测曲线'},
        xAxis: {type: 'time'},
        yAxis: {type: 'value'},
        series: [{type: 'line', smooth: true, data: []}]
    })
}

async function refresh() {
    roadStore.setRoadId(roadId.value)
    const { data } = await getPredict(roadId.value)
    myChart.setOption({
        series: [{data: data.map(d=>[new Date(d.time), d.value])}]
    })
}

onMounted(()=>{
    initChart()
    refresh()
    timer = setInterval(refresh, 5000)
})

onUnmounted(() => clearInterval(timer))
</script>