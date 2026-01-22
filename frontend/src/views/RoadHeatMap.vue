<template>
  <div class="wrapper">
    <!-- 1. 表单 -->
    <form class="query-form" @submit.prevent="handleQuery">
      <label>
        开始时间：
        <input type="datetime-local" v-model="startTime" required />
      </label>
      <label>
        结束时间：
        <input type="datetime-local" v-model="endTime" required />
      </label>
      <button type="submit">查看</button>
    </form>

    <!-- 2. 地图容器 -->
    <div ref="mapRoot" class="map-box"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { Map, View } from 'ol'
import TileLayer from 'ol/layer/Tile'
import HeatmapLayer from 'ol/layer/Heatmap'
import VectorSource from 'ol/source/Vector'
import OSM from 'ol/source/OSM'
import { Point } from 'ol/geom'
import { fromLonLat } from 'ol/proj'
import { createEmpty, extend, isEmpty } from 'ol/extent'
import Feature from 'ol/Feature'

import { getTrafficHeat } from '@/api/index.js'

/* --------- 响应式表单数据 --------- */
const startTime = ref('2018-08-21T11:00')
const endTime   = ref('2018-08-21T11:01')

/* --------- OpenLayers 实例 --------- */
const mapRoot = ref(null)
let map = null
let heatLayer = null            // 保存热力图层，方便清除

/* --------- 初始化底图 --------- */
onMounted(() => {
  map = new Map({
    target: mapRoot.value,
    layers: [
      new TileLayer({ source: new OSM() })
    ],
    view: new View({
      center: fromLonLat([116.3, 39.9]), // 默认北京
      zoom: 10
    })
  })
})

onBeforeUnmount(() => map && map.setTarget(null))

/* --------- 点击“查看” --------- */
async function handleQuery () {
  try {
    // 1) 调接口
    function toISOInBeijing(local) {
      // local 形如 2018-08-21T11:00
      const withZone = local + ':00+08:00'        // 拼出东八区偏移
      return new Date(withZone).toISOString()     // 转成 UTC ISO 字符串
    }

    // 使用
    const { data } = await getTrafficHeat(
      toISOInBeijing(startTime.value),
      toISOInBeijing(endTime.value)
    )

    // 2) 清洗数据
    const list = (data || []).map(item => ({
      lng: Number(item.longitude),
      lat: Number(item.latitude),
      value: Number(item.vehicleCnt)
    }))

    if (!list.length) {
      alert('该时间段无数据')
      return
    }

    // 3) 构造热力图层
    const max = Math.max(...list.map(p => p.value)) || 1
    const features = list.map(p =>
      new Feature({
        geometry: new Point(fromLonLat([p.lng, p.lat])),
        weight: p.value / max
      })
    )

    // 如果之前已有热力图，先移除
    if (heatLayer) map.removeLayer(heatLayer)

    heatLayer = new HeatmapLayer({
      source: new VectorSource({ features }),
      radius: 30,
      blur: 25,
      gradient: ['#00ff00', '#ffff00', '#ff0000']
    })
    map.addLayer(heatLayer)

    // 4) 自适应视野
    const extent = createEmpty()
    list.forEach(p => extend(extent, fromLonLat([p.lng, p.lat])))
    if (!isEmpty(extent)) {
      map.getView().fit(extent, { padding: [40, 40, 40, 40], maxZoom: 16 })
    }
  } catch (e) {
    console.error('拉取热力数据失败', e)
  }
}
</script>

<style scoped>
.wrapper {
  display: flex;
  flex-direction: column;
  height: 100vh;
}
.query-form {
  flex: 0 0 auto;
  padding: 8px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  gap: 12px;
}
.map-box {
  flex: 1 1 auto;
}
</style>