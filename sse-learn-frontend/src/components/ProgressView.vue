<script setup lang="ts">
import { ref } from 'vue'

const progressPercent = ref(0)
const isProcessing = ref(false)

const startProgress = () => {
    progressPercent.value = 0
    isProcessing.value = true

    // sseエンドポイントに接続
    const eventSource = new EventSource('http://localhost:8080/api/progress')

    // サーバから受け取るたびに呼ばれる処理
    eventSource.onmessage = (event) => {
        progressPercent.value = event.data

        // 自動再接続を止める条件を満たしたらClose
        if (progressPercent.value === 100) {
            eventSource.close()
            isProcessing.value = false
        }
    }

    // 防御
    eventSource.onerror = (error) => {
        console.error('SSE通信エラー: ', error)
        eventSource.close()
        isProcessing.value = false
    }
}
</script>

<template>
  <section id="center">
  <div style="padding: 20px;">
    <h2>バックエンド処理の進捗</h2>
    <progress :value="progressPercent" max="100" style="width: 300px;"></progress>
    <span style="margin-bottom: 3rem;">{{ progressPercent }}%</span>
    <button @click="startProgress" :disabled="isProcessing">処理開始</button>
  </div>
  </section>
</template>