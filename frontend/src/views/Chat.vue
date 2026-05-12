<script setup lang="ts">
import { ref, onMounted, nextTick, watch } from 'vue'
import { useUserStore } from '@/stores/user'
import { useChatStore } from '@/stores/chat'
import { ElMessage } from 'element-plus'
import { Promotion, SwitchButton, ChatDotRound } from '@element-plus/icons-vue'

const userStore = useUserStore()
const chatStore = useChatStore()

const inputMessage = ref('')
const messagesContainer = ref<HTMLElement | null>(null)
const isTyping = ref(false)

onMounted(async () => {
  if (userStore.user) {
    await chatStore.fetchHistory(userStore.user.id)
    scrollToBottom()
  }
})

const scrollToBottom = async () => {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

watch(() => chatStore.messages.length, scrollToBottom)

const sendMessage = async () => {
  if (!inputMessage.value.trim() || isTyping.value) return

  const message = inputMessage.value
  inputMessage.value = ''
  
  // 1. Add user message
  chatStore.addMessage('user', message)
  scrollToBottom()

  // 2. Prepare AI placeholder
  chatStore.addMessage('ai', '')
  isTyping.value = true

  // 3. Stream request
  try {
    const token = localStorage.getItem('token');
    const response = await fetch('/api/chat/stream', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': `Bearer ${token}` } : {})
      },
      body: JSON.stringify({
        userId: userStore.user.id,
        userMessage: message,
        aiResponse: '' // Placeholder
      })
    })

    console.log('HTTP Status:', response.status);
    if (!response.ok) {
        const errText = await response.text();
        console.error('Fetch Error:', errText);
        let errorMsg = `HTTP Error: ${response.status}`;
        try {
            const errJson = JSON.parse(errText);
            if (errJson.message) {
                errorMsg = errJson.message;
            }
        } catch (e) {
            // Not JSON
        }
        throw new Error(errorMsg);
    }

    if (!response.body) throw new Error('No response body')

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let aiResponseText = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      
      const chunk = decoder.decode(value)
      console.log('Frontend Received Chunk:', chunk)
      
      const lines = chunk.split('\n')
      for (const line of lines) {
         const trimmedLine = line.trim();
         if (!trimmedLine) continue;

         // 1. Try to handle it as JSON
         if (trimmedLine.includes('{')) {
             const jsonStart = trimmedLine.indexOf('{');
             const jsonStr = trimmedLine.substring(jsonStart);
             try {
                 const data = JSON.parse(jsonStr);
                 const content = data.choices?.[0]?.delta?.content || '';
                 if (content) {
                     aiResponseText += content;
                 }
                 continue;
             } catch (e) {
                 // Fall through
             }
         }

         // 2. Handle as plain text SSE (data: content)
         if (trimmedLine.startsWith('data:')) {
             // More robust: only remove the "data:" prefix, keep rest (including leading space if it exists)
             const content = trimmedLine.substring(5);
             if (content.trim() !== '[DONE]') {
                 aiResponseText += content;
             }
         }
      }
      
      // Update the store immediately for each chunk
      chatStore.updateLastMessage(aiResponseText)
      scrollToBottom()
    }

  } catch (error: any) {
    console.error('Frontend Error:', error)
    ElMessage.error(error.message || '发送失败')
    chatStore.updateLastMessage(`错误：${error.message || '无法获取回复'}`)
  } finally {
    isTyping.value = false
  }
}

const handleLogout = () => {
  userStore.logout()
}
</script>

<template>
  <div class="chat-container">
    <aside class="sidebar">
      <div class="logo">
        <el-icon class="logo-icon"><ChatDotRound /></el-icon>
        <span>AI Chat</span>
      </div>
      <div class="user-info" v-if="userStore.user">
        <div class="avatar-circle">{{ userStore.user.username.charAt(0).toUpperCase() }}</div>
        <span class="username">{{ userStore.user.username }}</span>
      </div>
      <div class="menu-bottom">
        <el-button type="danger" text bg @click="handleLogout" class="logout-btn">
          <el-icon ><SwitchButton /></el-icon> 退出登录
        </el-button>
      </div>
    </aside>
    
    <main class="chat-main">
      <div class="chat-header">
        <h2>智能助手</h2>
      </div>
      
      <div class="messages" ref="messagesContainer">
        <div v-if="chatStore.messages.length === 0" class="empty-state">
          <h3>有什么可以帮您的吗？</h3>
          <p>尝试问我一些问题...</p>
        </div>
        
        <div v-for="(msg, index) in chatStore.messages" :key="index" :class="['message-wrapper', msg.role]">
          <div class="avatar">{{ msg.role === 'user' ? '我' : 'AI' }}</div>
          <div class="bubble">
             <div class="content">{{ msg.content }}</div>
             <span class="cursor" v-if="msg.role === 'ai' && index === chatStore.messages.length - 1 && isTyping"></span>
          </div>
        </div>
      </div>
      
      <div class="input-area">
        <div class="input-box">
          <el-input 
            v-model="inputMessage" 
            type="textarea" 
            :autosize="{ minRows: 1, maxRows: 6 }" 
            placeholder="请输入消息..." 
            class="custom-textarea"
            @keyup.enter.prevent="sendMessage"
          />
          <el-button type="primary" circling :loading="isTyping" @click="sendMessage" class="send-btn" :disabled="!inputMessage.trim()">
            <el-icon><Promotion /></el-icon>
          </el-button>
        </div>
        <div class="footer-text">
          AI 生成的内容可能不准确，请核对重要信息。
        </div>
      </div>
    </main>
  </div>
</template>

<style scoped lang="scss">
.chat-container {
  display: flex;
  height: 100vh;
  background-color: #ffffff;
  font-family: 'Inter', sans-serif;
}

.sidebar {
  width: 280px;
  background: #202123;
  color: #ececf1;
  display: flex;
  flex-direction: column;
  padding: 20px;
  transition: all 0.3s ease;
  
  .logo {
    display: flex;
    align-items: center;
    gap: 12px;
    font-size: 20px;
    font-weight: 600;
    margin-bottom: 30px;
    padding: 0 10px;
    
    .logo-icon {
      font-size: 24px;
    }
  }
  
  .user-info {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    background: rgba(255,255,255,0.05);
    border-radius: 10px;
    margin-bottom: auto;
    
    .avatar-circle {
      width: 32px;
      height: 32px;
      background: linear-gradient(135deg, #10a37f, #0d8a6c);
      border-radius: 6px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: bold;
      font-size: 14px;
    }
  }
  
  .menu-bottom {
    margin-top: 20px;
    
    .logout-btn {
      width: 100%;
      justify-content: flex-start;
      gap: 10px;
      i{
        margin-right: 8px;
      }
    }
  }
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;
  background: #ffffff;
}

.chat-header {
  height: 60px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  
  h2 {
    font-size: 16px;
    color: #444;
    font-weight: 500;
  }
}

.messages {
  flex: 1;
  overflow-y: auto;
  padding: 40px 20px;
  padding-bottom: 150px;
  max-width: 900px;
  margin: 0 auto;
  width: 100%;
  
  .empty-state {
    text-align: center;
    margin-top: 100px;
    color: #444;
    
    h3 {
      font-size: 24px;
      margin-bottom: 16px;
    }
    
    p {
      color: #888;
    }
  }
  
  .message-wrapper {
    display: flex;
    margin-bottom: 30px;
    gap: 20px;
    
    &.user {
      flex-direction: row-reverse;
      
      .bubble {
        background-color: #f4f6f8;
        color: #333;
        border-radius: 18px 18px 4px 18px;
      }
      
      .avatar {
        background: #999;
      }
    }
    
    &.ai {
      .bubble {
        background-color: white;
        color: #333;
        // border: 1px solid #e5e5e5;
        border-radius: 18px 18px 18px 4px;
      }
      
      .avatar {
        background: #10a37f;
      }
    }
    
    .avatar {
      width: 36px;
      height: 36px;
      border-radius: 4px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-weight: bold;
      font-size: 12px;
      flex-shrink: 0;
    }
    
    .bubble {
      padding: 12px 18px;
      line-height: 1.6;
      font-size: 16px;
      position: relative;
      max-width: 80%;
      
      .content {
        white-space: pre-wrap;
      }
      
      .cursor {
        display: inline-block;
        width: 6px;
        height: 16px;
        background: #333;
        vertical-align: middle;
        margin-left: 4px;
        animation: blink 1s infinite;
      }
    }
  }
}

@keyframes blink {
  0% { opacity: 1; }
  50% { opacity: 0; }
  100% { opacity: 1; }
}

.input-area {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 30px 20px;
  background: linear-gradient(180deg, rgba(255,255,255,0) 0%, #ffffff 40%);
  display: flex;
  flex-direction: column;
  align-items: center;
  
  .input-box {
    width: 100%;
    max-width: 800px;
    position: relative;
    background: white;
    border-radius: 12px;
    box-shadow: 0 0 15px rgba(0,0,0,0.1);
    border: 1px solid #e5e5e5;
    padding: 8px;
    padding-right: 50px;
    display: flex;
    align-items: flex-end;
    
    :deep(.el-textarea__inner) {
      box-shadow: none;
      border: none;
      background: transparent;
      resize: none;
      padding: 10px;
      font-size: 16px;
      
      &:focus {
        box-shadow: none;
      }
    }
    
    .send-btn {
      position: absolute;
      right: 10px;
      bottom: 10px;
      width: 32px;
      height: 32px;
      border-radius: 6px;
      padding: 0;
      background-color: #10a37f;
      border-color: #10a37f;
      
      &.is-disabled {
        background-color: #ececf1;
        border-color: #ececf1;
        color: #acacbe;
      }
    }
  }
  
  .footer-text {
    font-size: 12px;
    color: #999;
    margin-top: 10px;
  }
}
</style>
