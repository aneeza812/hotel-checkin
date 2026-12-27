package com.aneezamaroof.hotel.repository;

import java.util.List;

import com.aneezamaroof.hotel.model.Room;

public interface RoomRepository {

	List<Room> findAll();

	Room findByNumber(String number);

	void save(Room room);

	void delete(String number);
}