package com.alsaev;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try (
                ProcessInitiator<PetType> initiator = ProcessInitiator.<PetType>builder()
                        .setEnumClass(PetType.class)
                        .setWorkerClass(ProcessWorker.class)
                        .setCountThreads(8)
                        .setShowLogs(false)
                        .build()
        ) {

            initiator.start();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }

    }


}

/*

https://moyedem.ru/catalog/korm_dlya_sobak_/
https://moyedem.ru/catalog/korm_dlya_koshek/
https://moyedem.ru/catalog/korm_dlya_ryb/

 */