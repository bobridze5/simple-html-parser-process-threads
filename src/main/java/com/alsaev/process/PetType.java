package com.alsaev.process;

public enum PetType implements Parsable {
    DOG("https://moyedem.ru/catalog/korm_dlya_sobak_/", "Собаки"),
    CAT("https://moyedem.ru/catalog/korm_dlya_koshek/", "Кошки"),
    FISH("https://moyedem.ru/catalog/korm_dlya_ryb/", "Рыбы");

    private final String url;
    private final String label;

    PetType(String url, String label) {
        this.url = url;
        this.label = label;
    }

    @Override
    public String getUrl() {
        return url;
    }

    @Override
    public String getLabel() {
        return label;
    }
}
