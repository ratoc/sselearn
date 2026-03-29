package com.learn.sse.sselearn.sselearn;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class ProgressController {

    @GetMapping("/api/progress")
    public SseEmitter streamProgress() {
        SseEmitter emitter = new SseEmitter(180_000L);
        ExecutorService executor = Executors.newSingleThreadExecutor();

        executor.execute(() -> {
            try {
                for (int i = 10; i <= 100; i+= 10) {
                    Thread.sleep(1000);
                    // 現在の状態をクライアントに送信
                    emitter.send(i);
                }
                // 完了を通知
                emitter.complete();
            } catch (Exception e) {
                // エラーで終了したことを通知
                emitter.completeWithError(e);
            } finally {
                executor.shutdown();
            }
        });

        return emitter;
    }
}