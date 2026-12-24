package dev.diamond.tappaa.web.api.param;


@FunctionalInterface
public interface ApiParamType<T> {
    T decode(String s);
}
