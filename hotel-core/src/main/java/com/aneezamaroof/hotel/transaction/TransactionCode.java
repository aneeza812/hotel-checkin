package com.aneezamaroof.hotel.transaction;

import java.util.function.BiFunction;

import com.aneezamaroof.hotel.repository.GuestRepository;
import com.aneezamaroof.hotel.repository.RoomRepository;

@FunctionalInterface
public interface TransactionCode<T> extends BiFunction<GuestRepository, RoomRepository, T> {

}