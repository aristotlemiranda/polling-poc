//package com.miranda.probe.sqspoller.service;
//
//
//import org.springframework.boot.context.event.ApplicationReadyEvent;
//import org.springframework.context.event.EventListener;
//import org.springframework.scheduling.annotation.Async;
//import org.springframework.stereotype.Service;
//
//@Service
//public class PollerService {
//    @Async("threadPoolA")
//    public void poll() throws InterruptedException {
//        System.out.println("Polling...");
//        System.out.println("Polling... " + Thread.currentThread().getName());
//        Thread.sleep(1000);
//    }
//}
