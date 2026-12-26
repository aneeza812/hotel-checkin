package com.aneezamaroof.hotel.controller;

import com.aneezamaroof.hotel.model.Guest;
import com.aneezamaroof.hotel.transaction.TransactionManager;
import com.aneezamaroof.hotel.view.HotelView;

public class HotelController {

	private HotelView hotelView;
	private TransactionManager transactionManager;

	public HotelController(HotelView hotelView, TransactionManager transactionManager) {
		this.hotelView = hotelView;
		this.transactionManager = transactionManager;
	}

	public void allGuests() {
		hotelView.showAllGuests(
			transactionManager.doInTransaction(
				(guestRepository, roomRepository) -> guestRepository.findAll()));
	}

	public void newGuest(Guest guest) {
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

	public void deleteGuest(Guest guest) {
		transactionManager.doInTransaction((guestRepository, roomRepository) -> {
			if (guestRepository.findById(guest.getId()) == null) {
				hotelView.showError("No existing guest with id " + guest.getId(), guest);
				return null;
			}
			guestRepository.delete(guest.getId());
			hotelView.guestRemoved(guest);
			return null;
		});
	}
}