package com.aneezamaroof.hotel.controller;

import static java.util.Arrays.asList;
import static org.mockito.AdditionalAnswers.answer;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.aneezamaroof.hotel.model.Guest;
import com.aneezamaroof.hotel.model.Room;
import com.aneezamaroof.hotel.repository.GuestRepository;
import com.aneezamaroof.hotel.repository.RoomRepository;
import com.aneezamaroof.hotel.transaction.TransactionCode;
import com.aneezamaroof.hotel.transaction.TransactionManager;
import com.aneezamaroof.hotel.view.HotelView;

@RunWith(Parameterized.class)
public class HotelControllerCheckInLimitTest {

	@Parameters(name = "{index}: guest with {0} rooms")
	public static Collection<Object[]> data() {
		return asList(new Object[][] {
			{ 0, 1, 0 },
			{ 1, 1, 0 },
			{ 2, 0, 1 }
		});
	}

	@Parameter(0)
	public int roomsAlreadyOccupied;

	@Parameter(1)
	public int expectedCheckIns;

	@Parameter(2)
	public int expectedErrors;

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
	public void testCheckInRespectsTheTwoRoomLimit() {
		List<String> roomNumbers = new ArrayList<>(asList("201", "202").subList(0, roomsAlreadyOccupied));
		Guest guest = new Guest("1", "Alice", roomNumbers);
		Room room = new Room("101", null);
		when(guestRepository.findById("1")).thenReturn(guest);
		when(roomRepository.findByNumber("101")).thenReturn(room);
		hotelController.checkIn(guest, room);
		verify(hotelView, times(expectedCheckIns)).checkedIn(any(), any());
		verify(hotelView, times(expectedErrors)).showError("Guest 1 already has 2 rooms", guest);
	}
}