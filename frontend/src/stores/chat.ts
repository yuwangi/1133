import { defineStore } from 'pinia'
import request from '@/utils/request'
import { ref } from 'vue';

export const useChatStore = defineStore('chat', {
  state: () => ({
    messages: [] as any[],
    isLoading: false
  }),
  actions: {
    async fetchHistory(userId: number) {
      const res = await request.get(`/chat/history/${userId}`)
      // Convert backend format to frontend UI format if needed
      // Backend: { userMessage, aiResponse, createdAt }
      // Frontend needs interleaved messages
      const uiMessages = []
      for (const msg of res) {
        uiMessages.push({ role: 'user', content: msg.userMessage })
        uiMessages.push({ role: 'ai', content: msg.aiResponse })
      }
      this.messages = uiMessages
    },
    
    addMessage(role: 'user' | 'ai', content: string) {
      this.messages.push({ role, content })
    },

    updateLastMessage(content: string) {
      if (this.messages.length > 0) {
        const lastIdx = this.messages.length - 1;
        this.messages[lastIdx] = { 
          ...this.messages[lastIdx], 
          content: content 
        };
        // Explicitly re-assign to trigger array reactivity if needed
        this.messages = [...this.messages];
      }
    }
  }
})
