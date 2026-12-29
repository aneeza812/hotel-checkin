package com.aneezamaroof.hotel.app.swing;

import static com.mongodb.client.model.Filters.eq;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.swing.launcher.ApplicationLauncher.application;

import javax.swing.JFrame;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.finder.WindowFinder;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.bson.Document;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

@RunWith(GUITestRunner.class)
public class HotelSwingAppE2E extends AssertJSwingJUnitTestCase {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");

	private static final String DB_NAME = "test-db";
	private static final String GUEST_COLLECTION_NAME = "test-guest";
	private static final String ROOM_COLLECTION_NAME = "test-room";

	private MongoClient mongoClient;
	private MongoDatabase database;
	private FrameFixture window;

	@Override
	protected void onSetUp() {
		mongoClient = MongoClients.create(mongo.getConnectionString());
		database = mongoClient.getDatabase(DB_NAME);
		database.drop();
		database.createCollection(GUEST_COLLECTION_NAME);
		database.createCollection(ROOM_COLLECTION_NAME);
		addGuestToDatabase("1", "Alice");
		addGuestToDatabase("2", "Bob", "102");
		addRoomToDatabase("101", null);
		addRoomToDatabase("102", "2");
		application("com.aneezamaroof.hotel.app.swing.HotelSwingApp")
			.withArgs(
				"--mongo-host=" + mongo.getHost(),
				"--mongo-port=" + mongo.getFirstMappedPort(),
				"--db-name=" + DB_NAME,
				"--db-guest-collection=" + GUEST_COLLECTION_NAME,
				"--db-room-collection=" + ROOM_COLLECTION_NAME)
			.start();
		window = WindowFinder.findFrame(new GenericTypeMatcher<JFrame>(JFrame.class) {
			@Override
			protected boolean isMatching(JFrame frame) {
				return "Hotel Check-in Manager".equals(frame.getTitle()) && frame.isShowing();
			}
		}).using(robot());
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test
	@GUITest
	public void testOnStartAllDatabaseElementsAreShown() {
		assertThat(window.list("guestList").contents()).containsExactlyInAnyOrder("1 - Alice", "2 - Bob [102]");
		assertThat(window.list("roomList").contents()).containsExactlyInAnyOrder("101 - free", "102 - guest 2");
	}

	@Test
	@GUITest
	public void testAddGuestButtonSuccess() {
		window.textBox("guestIdTextBox").enterText("3");
		window.textBox("guestNameTextBox").enterText("Carol");
		window.button(JButtonMatcher.withText("Add guest")).click();
		assertThat(window.list("guestList").contents()).contains("3 - Carol");
		assertThat(guestFromDatabase("3").getString("name")).isEqualTo("Carol");
	}

	@Test
	@GUITest
	public void testAddGuestButtonError() {
		window.textBox("guestIdTextBox").enterText("1");
		window.textBox("guestNameTextBox").enterText("Someone");
		window.button(JButtonMatcher.withText("Add guest")).click();
		window.label("errorMessageLabel").requireText("Already existing guest with id 1: 1 - Alice");
	}

	@Test
	@GUITest
	public void testCheckInButtonSuccess() {
		window.list("guestList").selectItem("1 - Alice");
		window.list("roomList").selectItem("101 - free");
		window.button(JButtonMatcher.withText("Check in")).click();
		assertThat(window.list("guestList").contents()).contains("1 - Alice [101]");
		assertThat(window.list("roomList").contents()).contains("101 - guest 1");
		assertThat(roomFromDatabase("101").getString("guestId")).isEqualTo("1");
		assertThat(guestFromDatabase("1").getList("roomNumbers", String.class)).containsExactly("101");
	}

	@Test
	@GUITest
	public void testCheckOutButtonSuccess() {
		window.list("guestList").selectItem("2 - Bob [102]");
		window.list("roomList").selectItem("102 - guest 2");
		window.button(JButtonMatcher.withText("Check out")).click();
		assertThat(window.list("guestList").contents()).contains("2 - Bob");
		assertThat(window.list("roomList").contents()).contains("102 - free");
		assertThat(roomFromDatabase("102").getString("guestId")).isNull();
		assertThat(guestFromDatabase("2").getList("roomNumbers", String.class)).isEmpty();
	}

	@Test
	@GUITest
	public void testDeleteRoomButtonErrorWhenOccupied() {
		window.list("roomList").selectItem("102 - guest 2");
		window.button(JButtonMatcher.withText("Delete room")).click();
		window.label("errorMessageLabel").requireText("Room 102 is occupied: 102 - guest 2");
		assertThat(roomFromDatabase("102")).isNotNull();
	}

	private void addGuestToDatabase(String id, String name, String... roomNumbers) {
		database.getCollection(GUEST_COLLECTION_NAME).insertOne(
			new Document().append("id", id).append("name", name).append("roomNumbers", asList(roomNumbers)));
	}

	private void addRoomToDatabase(String number, String guestId) {
		database.getCollection(ROOM_COLLECTION_NAME).insertOne(
			new Document().append("number", number).append("guestId", guestId));
	}

	private Document guestFromDatabase(String id) {
		return database.getCollection(GUEST_COLLECTION_NAME).find(eq("id", id)).first();
	}

	private Document roomFromDatabase(String number) {
		return database.getCollection(ROOM_COLLECTION_NAME).find(eq("number", number)).first();
	}
}