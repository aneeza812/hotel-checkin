package com.aneezamaroof.hotel.repository;

import java.util.List;

import com.aneezamaroof.hotel.model.Guest;

public interface GuestRepository {

	List<Guest> findAll();

	Guest findById(String id);

	void save(Guest guest);

	void delete(String id);
}