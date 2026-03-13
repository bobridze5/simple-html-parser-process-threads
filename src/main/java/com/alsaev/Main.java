package com.alsaev;

import java.io.IOException;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        int[] threads = {2, 4, 6, 8};

        int i = 0;
        Process[] processes = new Process[PetType.values().length];
        for (PetType type : PetType.values()) {
            try {
                processes[i++] = new ProcessBuilder(
                        "java",
                        "-Dfile.encoding=UTF-8",
                        "-cp",
                        System.getProperty("java.class.path"),
                        "com.alsaev.Worker",
                        type.name(),
                        "8"
                ).inheritIO().start();
            } catch (IOException e) {
                throw new RuntimeException("Увы");
            }

        }

        try {
            for (Process p : processes) p.waitFor();

        } catch (InterruptedException e) {
            e.printStackTrace();
        }


    }


}

/*

https://moyedem.ru/catalog/korm_dlya_sobak_/
https://moyedem.ru/catalog/korm_dlya_koshek/
https://moyedem.ru/catalog/korm_dlya_ryb/

 */