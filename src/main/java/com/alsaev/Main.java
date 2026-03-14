package com.alsaev;

import com.alsaev.process.PetProcessWorker;
import com.alsaev.process.PetType;
import com.alsaev.process.ProcessInitiator;
import com.alsaev.utils.Timer;

public class Main {
    public static void main(String[] args) {
        Timer timer = new Timer();
        timer.start();

        try (ProcessInitiator<PetType> initiator = ProcessInitiator.<PetType>builder()
                .setEnumClass(PetType.class)
                .setWorkerClass(PetProcessWorker.class)
                .setCountThreads(8)
                .setShowLogs(true)
                .build()) {

            initiator.start();
        }

        timer.stop();

        System.out.printf("Общее время выполнения: %.3f секунд\n", timer.getDurationSec());
    }

}