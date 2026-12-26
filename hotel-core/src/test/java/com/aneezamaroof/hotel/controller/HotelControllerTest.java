package com.aneezamaroof.hotel.controller;

import static java.util.Arrays.asList;
import static org.mockito.AdditionalAnswers.answer;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.ignoreStubs;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.InOrder;

import com.aneezamaroof.hotel.model.Guest;
import com.aneezamaroof.hotel.repository.GuestRepository;
import com.aneezamaroof.hotel.repository.RoomRepository;
import com.aneezamaroof.hotel.transaction.TransactionCode;
import com.aneezamaroof.hotel.transaction.TransactionManager;
import com.aneezamaroof.hotel.view.HotelView;

public class HotelControllerTest {

	@Mock
	private GuestRepository guestRepository;

	@Mock
	private RoomRepository roomRepository;

	@Mock
	private HotelView hotelView;

	@Mock
	private TransactionManager transactionManager;

	@InjectMocks
	private HotelController hotelController;

	private AutoCloseable closeable;

	@Before
	public void setup() {
		closeable = MockitoAnnotations.openMocks(this);
		when(transactionManager.doInTransaction(any()))
			.thenAnswer(answer((TransactionCode<?> code) -> code.apply(guestRepository, roomRepository)));
	}

	@After
	public void releaseMocks() throws Exception {
		closeable.close();
	}

	@Test
	public void testAllGuests() {
		List<Guest> guests = asList(new Guest("1", "Alice"));
		when(guestRepository.findAll()).thenReturn(guests);
		hotelController.allGuests();
		verify(hotelView).showAllGuests(guests);
	}
	
	@Test
	public void testNewGuestWhenGuestDoesNotAlreadyExist() {
		Guest guest = new Guest("1", "Alice");
		when(guestRepository.findById("1")).thenReturn(null);
		hotelController.newGuest(guest);
		InOrder inOrder = inOrder(guestRepository, hotelView);
		inOrder.verify(guestRepository).save(guest);
		inOrder.verify(hotelView).guestAdded(guest);
	}
	
	@Test
	public void testNewGuestWhenGuestAlreadyExists() {
		Guest guestToAdd = new Guest("1", "Alice");
		Guest existingGuest = new Guest("1", "Bob");
		when(guestRepository.findById("1")).thenReturn(existingGuest);
		hotelController.newGuest(guestToAdd);
		verify(hotelView).showError("Already existing guest with id 1", existingGuest);
		verifyNoMoreInteractions(ignoreStubs(guestRepository));
	}
	
	@Test
	public void testDeleteGuestWhenGuestExists() {
		Guest guestToDelete = new Guest("1", "Alice");
		when(guestRepository.findById("1")).thenReturn(guestToDelete);
		hotelController.deleteGuest(guestToDelete);
		InOrder inOrder = inOrder(guestRepository, hotelView);
		inOrder.verify(guestRepository).delete("1");
		inOrder.verify(hotelView).guestRemoved(guestToDelete);
	}
	
	@Test
	public void testDeleteGuestWhenGuestDoesNotExist() {
		Guest guest = new Guest("1", "Alice");
		when(guestRepository.findById("1")).thenReturn(null);
		hotelController.deleteGuest(guest);
		verify(hotelView).showError("No existing guest with id 1", guest);
		verifyNoMoreInteractions(ignoreStubs(guestRepository));
	}
}