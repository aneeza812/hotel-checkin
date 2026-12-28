package com.aneezamaroof.hotel.controller;

import java.util.ArrayList;
import java.util.List;

import com.aneezamaroof.hotel.model.Guest;
import com.aneezamaroof.hotel.model.Room;
import com.aneezamaroof.hotel.transaction.TransactionManager;
import com.aneezamaroof.hotel.view.HotelView;

public class HotelController {

	private HotelView hotelView;
	private TransactionManager transactionManager;

	public HotelController(HotelView hotelView, TransactionManager transactionManager) {
		this.hotelView = hotelView;
		this.transactionManager = transactionManager;
	}

	public synchronized void allGuests() {
		hotelView.showAllGuests(
			transactionManager.doInTransaction(
				(guestRepository, roomRepository) -> guestRepository.findAll()));
	}

	public synchronized void newGuest(Guest guest) {
		transactionManager.doInTransaction((guestRepository, roomRepository) -> {
			Guest existingGuest = guestRepository.findById(guest.getId());
			if (existingGuest != null) {
				hotelView.showError("Already existing guest with id " + guest.getId(), existingGuest);
				return null;
			}
			guestRepository.save(guest);
			hotelView.guestAdded(guest);
			return null;
		});
	}

	public synchronized void deleteGuest(Guest guest) {
		transactionManager.doInTransaction((guestRepository, roomRepository) -> {
			Guest storedGuest = guestRepository.findById(guest.getId());
			if (storedGuest == null) {
				hotelView.showError("No existing guest with id " + guest.getId(), guest);
				return null;
			}
			if (!storedGuest.getRoomNumbers().isEmpty()) {
				hotelView.showError("Guest " + guest.getId() + " still occupies rooms", storedGuest);
				return null;
			}
			guestRepository.delete(guest.getId());
			hotelView.guestRemoved(guest);
			return null;
		});
	}
	
	public synchronized void allRooms() {
		hotelView.showAllRooms(
				transactionManager.doInTransaction(
					(guestRepository, roomRepository) -> roomRepository.findAll()));	
	}

	public synchronized void newRoom(Room room) {
		transactionManager.doInTransaction((guestRepository, roomRepository) -> {
			Room existingRoom = roomRepository.findByNumber(room.getNumber());
			if (existingRoom != null) {
				hotelView.showRoomError("Already existing room " + room.getNumber(), existingRoom);
				return null;
			}
			roomRepository.save(room);
			hotelView.roomAdded(room);
			return null;
		});
	}

	public synchronized void deleteRoom(Room room) {
		transactionManager.doInTransaction((guestRepository, roomRepository) -> {
			Room storedRoom = roomRepository.findByNumber(room.getNumber());
			if (storedRoom == null) {
				hotelView.showRoomError("No existing room " + room.getNumber(), room);
				return null;
			}
			if (storedRoom.getGuestId() != null) {
				hotelView.showRoomError("Room " + room.getNumber() + " is occupied", storedRoom);
				return null;
			}
			roomRepository.delete(room.getNumber());
			hotelView.roomRemoved(room);
			return null;
		});
	}

	public synchronized void checkIn(Guest guest, Room room) {
		transactionManager.doInTransaction((guestRepository, roomRepository) -> {
			Guest storedGuest = guestRepository.findById(guest.getId());
			Room storedRoom = roomRepository.findByNumber(room.getNumber());
			if (storedGuest == null) {
				hotelView.showError("No existing guest with id " + guest.getId(), guest);
				return null;
			}
			if (storedRoom == null) {
				hotelView.showRoomError("No existing room " + room.getNumber(), room);
				return null;
			}
			if (storedRoom.getGuestId() != null) {
				hotelView.showRoomError("Room " + room.getNumber() + " is occupied", storedRoom);
				return null;
			}
			if (storedGuest.getRoomNumbers().size() >= 2) {
				hotelView.showError("Guest " + guest.getId() + " already has 2 rooms", storedGuest);
				return null;
			}
			Room updatedRoom = new Room(storedRoom.getNumber(), storedGuest.getId());
			List<String> roomNumbers = new ArrayList<>(storedGuest.getRoomNumbers());
			roomNumbers.add(storedRoom.getNumber());
			Guest updatedGuest = new Guest(storedGuest.getId(), storedGuest.getName(), roomNumbers);
			roomRepository.save(updatedRoom);
			guestRepository.save(updatedGuest);
			hotelView.checkedIn(updatedGuest, updatedRoom);
			return null;
		});
	}
	
	public synchronized void checkOut(Guest guest, Room room) {
		transactionManager.doInTransaction((guestRepository, roomRepository) -> {
			Guest storedGuest = guestRepository.findById(guest.getId());
			Room storedRoom = roomRepository.findByNumber(room.getNumber());
			if (!storedGuest.getId().equals(storedRoom.getGuestId())) {
				hotelView.showRoomError("Room " + room.getNumber() + " is not occupied by guest " + guest.getId(), storedRoom);
				return null;
			}
			Room updatedRoom = new Room(storedRoom.getNumber(), null);
			List<String> roomNumbers = new ArrayList<>(storedGuest.getRoomNumbers());
			roomNumbers.remove(storedRoom.getNumber());
			Guest updatedGuest = new Guest(storedGuest.getId(), storedGuest.getName(), roomNumbers);
			roomRepository.save(updatedRoom);
			guestRepository.save(updatedGuest);
			hotelView.checkedOut(updatedGuest, updatedRoom);
			return null;
		});
	}
}