package com.alsaev;

public enum PetType {
    DOG("https://moyedem.ru/catalog/korm_dlya_sobak_/", "Собаки"),
    CAT("https://moyedem.ru/catalog/korm_dlya_koshek/", "Кошки"),
    FISH("https://moyedem.ru/catalog/korm_dlya_ryb/", "Рыбы");

    private final String url;
    private final String label;

    PetType(String url, String label) {
        this.url = url;
        this.label = label;
    }

    public String getUrl() {
        return url;
    }

    public String getLabel() {
        return label;
    }
}
