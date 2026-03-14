package com.alsaev.process;

import java.io.IOException;

public class ProcessInitiator<E extends Enum<E> & Parsable> implements AutoCloseable {
    private final Process[] processes;
    private final Class<E> enumClass;
    private final int countThreads;
    private final Class<?> workerClass;
    private final boolean showLogs;

    public ProcessInitiator(Builder<E> builder) {
        this.countThreads = builder.countThreads;
        this.enumClass = builder.enumClass;
        this.workerClass = builder.workerClass;
        this.processes = new Process[enumClass.getEnumConstants().length];
        this.showLogs = builder.showLogs;
    }

    public static <E extends Enum<E> & Parsable> Builder<E> builder() {
        return new Builder<>();
    }

    public void start() {
        try {
            int i = 0;
            E[] constants = enumClass.getEnumConstants();

            for (E type : constants) {
                processes[i++] = new ProcessBuilder(
                        "java",
                        "-Dfile.encoding=UTF-8",
                        "-cp",
                        System.getProperty("java.class.path"),
                        workerClass.getName(),
                        type.getLabel(),                // args[0]
                        type.getUrl(),                  // args[1]
                        String.valueOf(countThreads),   // args[2]
                        String.valueOf(showLogs)        // args[3]
                ).inheritIO().start();
            }

            for (Process p : processes) {
                if (p != null) p.waitFor();
            }
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при запуске процессов: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() {
        for (Process p : processes) {
            if (p != null && p.isAlive()) {
                p.destroy();
            }
        }
    }


    public static class Builder<T extends Enum<T> & Parsable> {
        private Class<T> enumClass;
        private int countThreads = 1;
        private Class<?> workerClass;
        private boolean showLogs = true;

        public Builder<T> setEnumClass(Class<T> enumClass) {
            this.enumClass = enumClass;
            return this;
        }

        public Builder<T> setCountThreads(int countThreads) {
            this.countThreads = countThreads;
            return this;
        }

        public Builder<T> setWorkerClass(Class<?> workerClass) {
            this.workerClass = workerClass;
            return this;
        }

        public Builder<T> setShowLogs(boolean showLogs) {
            this.showLogs = showLogs;
            return this;
        }

        public ProcessInitiator<T> build() {
            if (enumClass == null || workerClass == null) {
                throw new IllegalStateException("EnumClass и WorkerClass должны быть заданы");
            }

            return new ProcessInitiator<>(this);
        }
    }
}
