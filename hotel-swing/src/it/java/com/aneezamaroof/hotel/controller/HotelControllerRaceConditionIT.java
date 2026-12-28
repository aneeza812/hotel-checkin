package com.aneezamaroof.hotel.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MongoDBContainer;

import com.aneezamaroof.hotel.model.Guest;
import com.aneezamaroof.hotel.model.Room;
import com.aneezamaroof.hotel.mongo.MongoTransactionManager;
import com.aneezamaroof.hotel.transaction.TransactionManager;
import com.aneezamaroof.hotel.view.HotelView;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class HotelControllerRaceConditionIT {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");

	private static final String HOTEL_DB_NAME = "hotel";
	private static final String GUEST_COLLECTION_NAME = "guest";
	private static final String ROOM_COLLECTION_NAME = "room";
	private static final int THREADS = 10;

	private MongoClient client;
	private TransactionManager transactionManager;
	private HotelController hotelController;

	@Before
	public void setup() {
		client = MongoClients.create(mongo.getConnectionString());
		MongoDatabase database = client.getDatabase(HOTEL_DB_NAME);
		database.drop();
		database.createCollection(GUEST_COLLECTION_NAME);
		database.createCollection(ROOM_COLLECTION_NAME);
		transactionManager = new MongoTransactionManager(client, HOTEL_DB_NAME, GUEST_COLLECTION_NAME, ROOM_COLLECTION_NAME);
		hotelController = new HotelController(mock(HotelView.class), transactionManager);
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void testNewGuestConcurrentlyAddsTheGuestOnlyOnce() throws InterruptedException {
		List<Thread> threads = new ArrayList<>();
		for (int i = 0; i < THREADS; i++) {
			threads.add(new Thread(() -> hotelController.newGuest(new Guest("1", "Alice"))));
		}
		runAllAndWait(threads);
		assertThat(allGuests()).containsExactly(new Guest("1", "Alice"));
	}

	@Test
	public void testCheckInConcurrentlyGivesTheRoomToOnlyOneGuest() throws InterruptedException {
		Room room = new Room("101", null);
		transactionManager.doInTransaction((guestRepository, roomRepository) -> {
			roomRepository.save(room);
			for (int i = 0; i < THREADS; i++) {
				guestRepository.save(new Guest("" + i, "Guest " + i));
			}
			return null;
		});
		List<Thread> threads = new ArrayList<>();
		for (int i = 0; i < THREADS; i++) {
			Guest guest = new Guest("" + i, "Guest " + i);
			threads.add(new Thread(() -> hotelController.checkIn(guest, room)));
		}
		runAllAndWait(threads);
		Room storedRoom = transactionManager.doInTransaction(
			(guestRepository, roomRepository) -> roomRepository.findByNumber("101"));
		List<String> guestsWithTheRoom = allGuests().stream()
			.filter(g -> g.getRoomNumbers().contains("101"))
			.map(Guest::getId)
			.collect(Collectors.toList());
		assertThat(guestsWithTheRoom).containsExactly(storedRoom.getGuestId());
	}

	private void runAllAndWait(List<Thread> threads) throws InterruptedException {
		for (Thread thread : threads) {
			thread.start();
		}
		for (Thread thread : threads) {
			thread.join();
		}
	}

	private List<Guest> allGuests() {
		return transactionManager.doInTransaction((guestRepository, roomRepository) -> guestRepository.findAll());
	}
}