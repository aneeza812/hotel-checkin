package com.aneezamaroof.hotel.view.swing;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.MongoDBContainer;

import com.aneezamaroof.hotel.controller.HotelController;
import com.aneezamaroof.hotel.model.Guest;
import com.aneezamaroof.hotel.model.Room;
import com.aneezamaroof.hotel.mongo.MongoTransactionManager;
import com.aneezamaroof.hotel.transaction.TransactionManager;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

@RunWith(GUITestRunner.class)
public class HotelSwingViewIT extends AssertJSwingJUnitTestCase {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");

	private static final String HOTEL_DB_NAME = "hotel";
	private static final String GUEST_COLLECTION_NAME = "guest";
	private static final String ROOM_COLLECTION_NAME = "room";

	private MongoClient client;
	private TransactionManager transactionManager;
	private HotelController hotelController;
	private HotelSwingView hotelSwingView;
	private FrameFixture window;

	@Override
	protected void onSetUp() {
		client = MongoClients.create(mongo.getConnectionString());
		MongoDatabase database = client.getDatabase(HOTEL_DB_NAME);
		database.drop();
		database.createCollection(GUEST_COLLECTION_NAME);
		database.createCollection(ROOM_COLLECTION_NAME);
		transactionManager = new MongoTransactionManager(client, HOTEL_DB_NAME, GUEST_COLLECTION_NAME, ROOM_COLLECTION_NAME);
		GuiActionRunner.execute(() -> {
			hotelSwingView = new HotelSwingView();
			hotelController = new HotelController(hotelSwingView, transactionManager);
			hotelSwingView.setHotelController(hotelController);
			return hotelSwingView;
		});
		window = new FrameFixture(robot(), hotelSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() {
		client.close();
	}

	@Test
	@GUITest
	public void testAllGuestsAndAllRooms() {
		saveGuest(new Guest("1", "Alice"));
		saveRoom(new Room("101", null));
		loadListsFromDatabase();
		assertThat(window.list("guestList").contents()).containsExactly("1 - Alice");
		assertThat(window.list("roomList").contents()).containsExactly("101 - free");
	}

	@Test
	@GUITest
	public void testAddGuestButtonSuccess() {
		window.textBox("guestIdTextBox").enterText("1");
		window.textBox("guestNameTextBox").enterText("Alice");
		window.button(JButtonMatcher.withText("Add guest")).click();
		assertThat(window.list("guestList").contents()).containsExactly("1 - Alice");
		assertThat(findGuest("1")).isEqualTo(new Guest("1", "Alice"));
	}

	@Test
	@GUITest
	public void testAddGuestButtonError() {
		saveGuest(new Guest("1", "Bob"));
		window.textBox("guestIdTextBox").enterText("1");
		window.textBox("guestNameTextBox").enterText("Alice");
		window.button(JButtonMatcher.withText("Add guest")).click();
		assertThat(window.list("guestList").contents()).isEmpty();
		window.label("errorMessageLabel").requireText("Already existing guest with id 1: 1 - Bob");
	}

	@Test
	@GUITest
	public void testCheckInButtonSuccess() {
		saveGuest(new Guest("1", "Alice"));
		saveRoom(new Room("101", null));
		loadListsFromDatabase();
		window.list("guestList").selectItem(0);
		window.list("roomList").selectItem(0);
		window.button(JButtonMatcher.withText("Check in")).click();
		assertThat(window.list("guestList").contents()).containsExactly("1 - Alice [101]");
		assertThat(window.list("roomList").contents()).containsExactly("101 - guest 1");
		assertThat(findGuest("1")).isEqualTo(new Guest("1", "Alice", asList("101")));
		assertThat(findRoom("101")).isEqualTo(new Room("101", "1"));
	}

	@Test
	@GUITest
	public void testCheckInButtonErrorWhenRoomIsOccupied() {
		saveGuest(new Guest("1", "Alice"));
		saveGuest(new Guest("2", "Bob", asList("101")));
		saveRoom(new Room("101", "2"));
		loadListsFromDatabase();
		window.list("guestList").selectItem(0);
		window.list("roomList").selectItem(0);
		window.button(JButtonMatcher.withText("Check in")).click();
		window.label("errorMessageLabel").requireText("Room 101 is occupied: 101 - guest 2");
		assertThat(findGuest("1")).isEqualTo(new Guest("1", "Alice"));
		assertThat(findRoom("101")).isEqualTo(new Room("101", "2"));
	}

	@Test
	@GUITest
	public void testCheckOutButtonSuccess() {
		saveGuest(new Guest("1", "Alice", asList("101")));
		saveRoom(new Room("101", "1"));
		loadListsFromDatabase();
		window.list("guestList").selectItem(0);
		window.list("roomList").selectItem(0);
		window.button(JButtonMatcher.withText("Check out")).click();
		assertThat(window.list("guestList").contents()).containsExactly("1 - Alice");
		assertThat(window.list("roomList").contents()).containsExactly("101 - free");
		assertThat(findGuest("1")).isEqualTo(new Guest("1", "Alice"));
		assertThat(findRoom("101")).isEqualTo(new Room("101", null));
	}

	private void loadListsFromDatabase() {
		GuiActionRunner.execute(() -> {
			hotelController.allGuests();
			hotelController.allRooms();
		});
	}

	private void saveGuest(Guest guest) {
		transactionManager.doInTransaction((guestRepository, roomRepository) -> {
			guestRepository.save(guest);
			return null;
		});
	}

	private void saveRoom(Room room) {
		transactionManager.doInTransaction((guestRepository, roomRepository) -> {
			roomRepository.save(room);
			return null;
		});
	}

	private Guest findGuest(String id) {
		return transactionManager.doInTransaction((guestRepository, roomRepository) -> guestRepository.findById(id));
	}

	private Room findRoom(String number) {
		return transactionManager.doInTransaction((guestRepository, roomRepository) -> roomRepository.findByNumber(number));
	}
}