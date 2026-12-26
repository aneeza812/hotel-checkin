package com.aneezamaroof.hotel.view;

import java.util.List;

import com.aneezamaroof.hotel.model.Guest;

public interface HotelView {

	void showAllGuests(List<Guest> guests);

	void guestAdded(Guest guest);

	void guestRemoved(Guest guest);

	void showError(String message, Guest guest);
}