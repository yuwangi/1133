<script setup lang="ts">
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock, Message, ArrowRight } from '@element-plus/icons-vue'

const isLogin = ref(true)
const form = ref({
  username: '',
  password: ''
})
const userStore = useUserStore()
const loading = ref(false)

const handleSubmit = async () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    if (isLogin.value) {
      await userStore.login(form.value)
      ElMessage.success('登录成功')
    } else {
      await userStore.register(form.value)
      ElMessage.success('注册成功，请登录')
      isLogin.value = true
    }
  } catch (e) {
    // Error handled in request interceptor
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-container">
    <div class="login-card">
      <!-- Left Side: Brand & Visuals -->
      <div class="brand-side">
        <div class="brand-overlay"></div>
        <div class="brand-content">
          <div class="logo-wrapper">
            <div class="logo-icon">
              <el-icon><Message /></el-icon>
            </div>
            <h1>AI Chat</h1>
          </div>
          <p class="tagline">探索人工智能的无限可能，开启您的智能对话之旅。</p>
          <div class="features">
            <div class="feature-item">
              <div class="dot"></div>
              <span>流式响应，毫秒级即时反馈</span>
            </div>
            <div class="feature-item">
              <div class="dot"></div>
              <span>历史记录，随时随地查阅</span>
            </div>
            <div class="feature-item">
              <div class="dot"></div>
              <span>智能引擎，精准理解您的需求</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Right Side: Form -->
      <div class="form-side">
        <transition name="fade-slide" mode="out-in">
          <div :key="isLogin ? 'login' : 'register'" class="form-wrapper">
            <div class="header">
              <h2>{{ isLogin ? '登录' : '注册' }}</h2>
              <p>{{ isLogin ? '欢迎回来，请输入您的凭据' : '创建一个新账户，开始体验' }}</p>
            </div>
            
            <el-form :model="form" class="custom-form" @submit.prevent>
              <el-form-item>
                <div class="input-label">用户名</div>
                <el-input 
                  v-model="form.username" 
                  placeholder="请输入您的用户名" 
                  size="large" 
                  :prefix-icon="User"
                  class="premium-input"
                />
              </el-form-item>
              
              <el-form-item>
                <div class="input-label">密码</div>
                <el-input 
                  v-model="form.password" 
                  type="password" 
                  placeholder="请输入您的密码" 
                  size="large" 
                  show-password 
                  :prefix-icon="Lock"
                  class="premium-input"
                  @keyup.enter="handleSubmit"
                />
              </el-form-item>
              
              <el-button 
                type="primary" 
                class="submit-btn" 
                size="large" 
                :loading="loading" 
                @click="handleSubmit"
              >
                {{ isLogin ? '登 录' : '创建账户' }}
                <el-icon class="btn-icon"><ArrowRight /></el-icon>
              </el-button>
            </el-form>
            
            <div class="footer">
              <span>{{ isLogin ? '还没有账号？' : '已有账号？' }}</span>
              <button @click="isLogin = !isLogin" class="toggle-btn">
                {{ isLogin ? '立即注册' : '返回登录' }}
              </button>
            </div>
          </div>
        </transition>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap');

.login-container {
  height: 100vh;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f8fafc;
  font-family: 'Inter', system-ui, -apple-system, sans-serif;
  overflow: hidden;
}

.login-card {
  width: 1000px;
  max-width: 95vw;
  height: 640px;
  background: white;
  border-radius: 24px;
  display: flex;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  position: relative;
  
  @media (max-width: 768px) {
    flex-direction: column;
    height: auto;
    min-height: 90vh;
  }
}

.brand-side {
  flex: 1.2;
  position: relative;
  background-image: url('/login_background.png');
  background-size: cover;
  background-position: center;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 60px;
  color: white;
  
  .brand-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: linear-gradient(135deg, rgba(30, 41, 59, 0.4) 0%, rgba(15, 23, 42, 0.8) 100%);
    z-index: 1;
  }
  
  .brand-content {
    position: relative;
    z-index: 2;
  }
  
  .logo-wrapper {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 24px;
    
    .logo-icon {
      width: 48px;
      height: 48px;
      background: rgba(255, 255, 255, 0.2);
      backdrop-filter: blur(10px);
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24px;
      border: 1px solid rgba(255, 255, 255, 0.3);
    }
    
    h1 {
      font-size: 32px;
      font-weight: 700;
      letter-spacing: -0.5px;
    }
  }
  
  .tagline {
    font-size: 20px;
    line-height: 1.6;
    margin-bottom: 48px;
    color: rgba(255, 255, 255, 0.9);
    max-width: 400px;
  }
  
  .features {
    display: flex;
    flex-direction: column;
    gap: 20px;
    
    .feature-item {
      display: flex;
      align-items: center;
      gap: 12px;
      color: rgba(255, 255, 255, 0.8);
      font-size: 16px;
      
      .dot {
        width: 6px;
        height: 6px;
        background: #38bdf8;
        border-radius: 50%;
        box-shadow: 0 0 10px #38bdf8;
      }
    }
  }
  
  @media (max-width: 768px) {
    padding: 40px;
    flex: none;
    height: 250px;
    
    .tagline, .features {
      display: none;
    }
  }
}

.form-side {
  flex: 1;
  background: white;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
  
  @media (max-width: 768px) {
    padding: 40px 24px;
  }
}

.form-wrapper {
  width: 100%;
  max-width: 360px;
  
  .header {
    margin-bottom: 32px;
    
    h2 {
      font-size: 28px;
      font-weight: 700;
      color: #1e293b;
      margin-bottom: 8px;
    }
    
    p {
      color: #64748b;
      font-size: 14px;
    }
  }
}

.custom-form {
  .input-label {
    font-size: 13px;
    font-weight: 600;
    color: #475569;
    margin-bottom: 8px;
  }
  
  .premium-input {
    :deep(.el-input__wrapper) {
      background-color: #f1f5f9;
      box-shadow: none;
      border: 1px solid transparent;
      padding: 4px 12px;
      border-radius: 12px;
      transition: all 0.2s;
      
      &:hover {
        background-color: #e2e8f0;
      }
      
      &.is-focus {
        background-color: white;
        border-color: #3b82f6;
        box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.1);
      }
    }
  }
  
  .el-form-item {
    margin-bottom: 24px;
  }
}

.submit-btn {
  width: 100%;
  height: 52px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border: none;
  margin-top: 12px;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.2);
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 15px rgba(37, 99, 235, 0.3);
  }
  
  &:active {
    transform: translateY(0);
  }
  
  .btn-icon {
    font-size: 18px;
  }
}

.footer {
  margin-top: 32px;
  text-align: center;
  font-size: 14px;
  color: #64748b;
  
  .toggle-btn {
    background: none;
    border: none;
    color: #2563eb;
    font-weight: 600;
    cursor: pointer;
    margin-left: 6px;
    transition: color 0.2s;
    
    &:hover {
      color: #1d4ed8;
      text-decoration: underline;
    }
  }
}

/* Animations */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}
</style>
