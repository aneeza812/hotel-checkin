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
import com.aneezamaroof.hotel.model.Room;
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
	
	@Test
	public void testAllRooms() {
		List<Room> rooms = asList(new Room("101", null));
		when(roomRepository.findAll()).thenReturn(rooms);
		hotelController.allRooms();
		verify(hotelView).showAllRooms(rooms);
	}
	
	@Test
	public void testNewRoomWhenRoomDoesNotAlreadyExist() {
		Room room = new Room("101", null);
		when(roomRepository.findByNumber("101")).thenReturn(null);
		hotelController.newRoom(room);
		InOrder inOrder = inOrder(roomRepository, hotelView);
		inOrder.verify(roomRepository).save(room);
		inOrder.verify(hotelView).roomAdded(room);
	}
	
	@Test
	public void testNewRoomWhenRoomAlreadyExists() {
		Room roomToAdd = new Room("101", null);
		Room existingRoom = new Room("101", "1");
		when(roomRepository.findByNumber("101")).thenReturn(existingRoom);
		hotelController.newRoom(roomToAdd);
		verify(hotelView).showRoomError("Already existing room 101", existingRoom);
		verifyNoMoreInteractions(ignoreStubs(roomRepository));
	}
	
	@Test
	public void testDeleteRoomWhenRoomIsFree() {
		Room roomToDelete = new Room("101", null);
		when(roomRepository.findByNumber("101")).thenReturn(roomToDelete);
		hotelController.deleteRoom(roomToDelete);
		InOrder inOrder = inOrder(roomRepository, hotelView);
		inOrder.verify(roomRepository).delete("101");
		inOrder.verify(hotelView).roomRemoved(roomToDelete);
	}
	
	@Test
	public void testDeleteRoomWhenRoomDoesNotExist() {
		Room room = new Room("101", null);
		when(roomRepository.findByNumber("101")).thenReturn(null);
		hotelController.deleteRoom(room);
		verify(hotelView).showRoomError("No existing room 101", room);
		verifyNoMoreInteractions(ignoreStubs(roomRepository));
	}
	
	@Test
	public void testDeleteRoomWhenRoomIsOccupied() {
		Room roomToDelete = new Room("101", null);
		Room storedRoom = new Room("101", "1");
		when(roomRepository.findByNumber("101")).thenReturn(storedRoom);
		hotelController.deleteRoom(roomToDelete);
		verify(hotelView).showRoomError("Room 101 is occupied", storedRoom);
		verifyNoMoreInteractions(ignoreStubs(roomRepository));
	}
	
	@Test
	public void testCheckInWhenRoomIsFreeAndGuestHasNoRooms() {
		Guest guest = new Guest("1", "Alice");
		Room room = new Room("101", null);
		when(guestRepository.findById("1")).thenReturn(guest);
		when(roomRepository.findByNumber("101")).thenReturn(room);
		hotelController.checkIn(guest, room);
		Guest updatedGuest = new Guest("1", "Alice", asList("101"));
		Room updatedRoom = new Room("101", "1");
		InOrder inOrder = inOrder(roomRepository, guestRepository, hotelView);
		inOrder.verify(roomRepository).save(updatedRoom);
		inOrder.verify(guestRepository).save(updatedGuest);
		inOrder.verify(hotelView).checkedIn(updatedGuest, updatedRoom);
	}
	
	@Test
	public void testCheckInWhenRoomIsOccupied() {
		Guest guest = new Guest("1", "Alice");
		Room room = new Room("101", null);
		Room storedRoom = new Room("101", "2");
		when(guestRepository.findById("1")).thenReturn(guest);
		when(roomRepository.findByNumber("101")).thenReturn(storedRoom);
		hotelController.checkIn(guest, room);
		verify(hotelView).showRoomError("Room 101 is occupied", storedRoom);
		verifyNoMoreInteractions(ignoreStubs(guestRepository, roomRepository));
	}
	
	@Test
	public void testCheckInWhenGuestDoesNotExist() {
		Guest guest = new Guest("1", "Alice");
		Room room = new Room("101", null);
		when(guestRepository.findById("1")).thenReturn(null);
		when(roomRepository.findByNumber("101")).thenReturn(room);
		hotelController.checkIn(guest, room);
		verify(hotelView).showError("No existing guest with id 1", guest);
		verifyNoMoreInteractions(ignoreStubs(guestRepository, roomRepository));
	}
	
	@Test
	public void testCheckInWhenRoomDoesNotExist() {
		Guest guest = new Guest("1", "Alice");
		Room room = new Room("101", null);
		when(guestRepository.findById("1")).thenReturn(guest);
		when(roomRepository.findByNumber("101")).thenReturn(null);
		hotelController.checkIn(guest, room);
		verify(hotelView).showRoomError("No existing room 101", room);
		verifyNoMoreInteractions(ignoreStubs(guestRepository, roomRepository));
	}
	
	@Test
	public void testCheckOutWhenGuestOccupiesTheRoom() {
		Guest guest = new Guest("1", "Alice", asList("101"));
		Room room = new Room("101", "1");
		when(guestRepository.findById("1")).thenReturn(guest);
		when(roomRepository.findByNumber("101")).thenReturn(room);
		hotelController.checkOut(guest, room);
		Guest updatedGuest = new Guest("1", "Alice");
		Room updatedRoom = new Room("101", null);
		InOrder inOrder = inOrder(roomRepository, guestRepository, hotelView);
		inOrder.verify(roomRepository).save(updatedRoom);
		inOrder.verify(guestRepository).save(updatedGuest);
		inOrder.verify(hotelView).checkedOut(updatedGuest, updatedRoom);
	}
	
	@Test
	public void testCheckOutWhenRoomIsNotOccupiedByTheGuest() {
		Guest guest = new Guest("1", "Alice");
		Room room = new Room("101", "2");
		when(guestRepository.findById("1")).thenReturn(guest);
		when(roomRepository.findByNumber("101")).thenReturn(room);
		hotelController.checkOut(guest, room);
		verify(hotelView).showRoomError("Room 101 is not occupied by guest 1", room);
		verifyNoMoreInteractions(ignoreStubs(guestRepository, roomRepository));
	}
	
	@Test
	public void testDeleteGuestWhenGuestStillOccupiesRooms() {
		Guest guestToDelete = new Guest("1", "Alice");
		Guest storedGuest = new Guest("1", "Alice", asList("101"));
		when(guestRepository.findById("1")).thenReturn(storedGuest);
		hotelController.deleteGuest(guestToDelete);
		verify(hotelView).showError("Guest 1 still occupies rooms", storedGuest);
		verifyNoMoreInteractions(ignoreStubs(guestRepository));
	}
}