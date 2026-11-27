package com.healthcare.interfaces;

public interface Bookable {
    boolean isAvailable();
    void book();
    void cancel();
}
