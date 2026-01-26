package com.smart.client.utils;

import java.util.Arrays;
import java.util.Objects;

public record BaseResponseFile(byte[] bytes, String fileName, String mineType) {

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseResponseFile that = (BaseResponseFile) o;
        return Arrays.equals(bytes, that.bytes) && Objects.equals(fileName, that.fileName) && Objects.equals(mineType, that.mineType);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(fileName, mineType);
        result = 31 * result + Arrays.hashCode(bytes);
        return result;
    }

    @Override
    public String toString() {
        return "BaseResponseFile{" +
                "bytes=notShow" +
                ", fileName='" + fileName + '\'' +
                ", mimeType='" + mineType + '\'' +
                '}';
    }
}