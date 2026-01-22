<template>
  <div class="page">
    <!-- 左侧对话区 -->
    <div class="chat-panel">
      <h2>交通大模型</h2>

      <!-- 消息列表 -->
      <div class="msg-list">
        <div v-for="(m,i) in messages" :key="i" :class="['msg', m.role]">
          <span class="avatar">{{ m.role === 'user' ? '我' : 'AI' }}</span>
          <span class="bubble" v-html="renderMarkdown(m.content)"></span>
        </div>
      </div>

      <!-- 输入区 -->
      <div class="input-box">
        <el-input
          v-model="question"
          placeholder="请输入问题..."
          @keyup.enter="send"
          clearable
        >
          <template #append>
            <el-button
              type="primary"
              :loading="loading"
              @click="send"
              class="send-button"
            >
              发送
            </el-button>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 右侧图片区 -->
    <div class="img-panel">
      <h3>上传道路图片</h3>
      <el-upload
        class="upload-card"
        drag
        accept="image/*"
        :show-file-list="false"
        :before-upload="beforeUpload"
      >
        <img v-if="imageUrl" :src="imageUrl" class="preview" />
        <div v-else>
          <el-icon size="48"><UploadFilled /></el-icon>
          <p>点击或拖拽上传</p>
        </div>
      </el-upload>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'
import { sendChat } from '@/api/index'
import { marked } from 'marked'

const messages = ref([])
const question = ref('')
const imageUrl = ref('')
const loading = ref(false)

function beforeUpload(file) {
  const reader = new FileReader()
  reader.onload = e => (imageUrl.value = e.target.result)
  reader.readAsDataURL(file)
  return false
}

function renderMarkdown(content) {
  marked.setOptions({
    sanitize: true // 防止XSS攻击
  })
  return marked(content)
}

async function send() {
  if (!question.value.trim()) return
  loading.value = true
  messages.value.push({ role: 'user', content: question.value })
  try {
    const reply = await sendChat(question.value, imageUrl.value)
    messages.value.push({ role: 'assistant', content: reply })
  } finally {
    loading.value = false
    question.value = ''
  }
}
</script>

<style scoped>
/* 全局底色 */
.page {
  display: flex;
  height: 100vh;
  background: #0f172a;
  color: #e2e8f0;
  font-family: 'PingFang SC', sans-serif;
}

/* 左右面板 */
.chat-panel,
.img-panel {
  flex: 1;
  padding: 24px;
  display: flex;
  flex-direction: column;
}

/* 标题 */
h2, h3 {
  margin: 0 0 16px;
  color: #38bdf8;
}

/* 消息列表 */
.msg-list {
  flex: 1;
  overflow-y: auto;
  margin-bottom: 16px;
}
.msg {
  display: flex;
  align-items: flex-start;
  margin-bottom: 12px;
}
.msg .avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: 2px solid #fff;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-right: 8px;
  color: #fff;
  background-color: #333; /* 增加背景色以提高对比度 */
}
.msg .bubble {
  max-width: 60%;
  padding: 8px 12px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.4;
}
.msg.user {
  justify-content: flex-end;
  align-items: flex-end;
}
.msg.user .avatar {
  order: 1;
  margin-right: 0;
  margin-left: 8px;
}
.msg.user .bubble {
  background: #1e293b;
  color: #e2e8f0;
}
.msg.assistant {
  justify-content: flex-start;
  align-items: flex-start;
}
.msg.assistant .bubble {
  background: #0ea5e9;
  color: #fff;
}

/* 输入框 */
.input-box .el-input {
  border-radius: 999px;
  overflow: hidden;
}
.send-button {
  background: linear-gradient(135deg, #0ea5e9 0%, #0284c7 100%);
  border: none;
  border-radius: 999px;
  color: #fff !important; /* 发送按钮字体颜色改为白色 */
}

/* 上传卡片 */
.upload-card {
  flex: 1;
  border-radius: 16px;
  background: #1e293b;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all .3s;
}
.upload-card:hover {
  box-shadow: 0 8px 24px rgba(56, 189, 248, .25);
}
.upload-card .preview {
  max-width: 100%;
  max-height: 100%;
  border-radius: 12px;
}
.upload-card p {
  margin-top: 8px;
  color: #64748b;
}
</style>