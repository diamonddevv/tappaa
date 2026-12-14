package dev.diamond.tappaa.web.api;

import java.util.UUID;

public interface ApiParamType<T> {

    ApiParamType<String> STRING = new ApiParamType<String>() {
        @Override
        public String encode(String s) {
            return s;
        }

        @Override
        public String decode(String s) {
            return s;
        }
    };
    ApiParamType<Integer> INT = new ApiParamType<Integer>() {
        @Override
        public String encode(Integer integer) {
            return String.valueOf(integer);
        }

        @Override
        public Integer decode(String s) {
            return Integer.valueOf(s);
        }
    };
    ApiParamType<Boolean> BOOL = new ApiParamType<>() {
        @Override
        public String encode(Boolean aBoolean) {
            return String.valueOf(aBoolean);
        }

        @Override
        public Boolean decode(String s) {
            return Boolean.valueOf(s);
        }
    };
    ApiParamType<UUID> UUID = new ApiParamType<UUID>() {
        @Override
        public String encode(UUID uuid) {
            return uuid.toString();
        }

        @Override
        public UUID decode(String s) {
            return java.util.UUID.fromString(s);
        }
    };

    String encode(T t);

    T decode(String s);
}
