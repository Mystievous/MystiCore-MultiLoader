package com.starseekstudios.mysticore.platform.services.item.data;

public interface DataConverter<T, N> {
    N encode(T value);

    T decode(N nativeValue);
}
