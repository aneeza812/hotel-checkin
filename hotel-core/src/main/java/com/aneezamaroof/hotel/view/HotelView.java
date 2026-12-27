package com.aneezamaroof.hotel.view;

import java.util.List;

import com.aneezamaroof.hotel.model.Guest;
import com.aneezamaroof.hotel.model.Room;

public interface HotelView {

	void showAllGuests(List<Guest> guests);

	void guestAdded(Guest guest);

	void guestRemoved(Guest guest);

	void showError(String message, Guest guest);

	void showAllRooms(List<Room> rooms);

	void roomAdded(Room room);

	void roomRemoved(Room room);

	void showRoomError(String message, Room room);

	void checkedIn(Guest guest, Room room);

	void checkedOut(Guest guest, Room room);
}