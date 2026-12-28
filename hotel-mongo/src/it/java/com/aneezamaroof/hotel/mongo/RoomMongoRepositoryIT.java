package com.aneezamaroof.hotel.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MongoDBContainer;

import com.aneezamaroof.hotel.model.Room;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class RoomMongoRepositoryIT {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");

	private static final String HOTEL_DB_NAME = "hotel";
	private static final String ROOM_COLLECTION_NAME = "room";

	private MongoClient client;
	private ClientSession session;
	private RoomMongoRepository roomRepository;
	private MongoCollection<Document> roomCollection;

	@Before
	public void setup() {
		client = MongoClients.create(mongo.getConnectionString());
		MongoDatabase database = client.getDatabase(HOTEL_DB_NAME);
		database.drop();
		roomCollection = database.getCollection(ROOM_COLLECTION_NAME);
		session = client.startSession();
		roomRepository = new RoomMongoRepository(client, session, HOTEL_DB_NAME, ROOM_COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		session.close();
		client.close();
	}

	@Test
	public void testFindAllWhenDatabaseIsEmpty() {
		assertThat(roomRepository.findAll()).isEmpty();
	}

	@Test
	public void testFindAllWhenDatabaseIsNotEmpty() {
		addTestRoomToDatabase("101", "1");
		addTestRoomToDatabase("102", null);
		assertThat(roomRepository.findAll()).containsExactly(new Room("101", "1"), new Room("102", null));
	}

	@Test
	public void testFindByNumberNotFound() {
		assertThat(roomRepository.findByNumber("101")).isNull();
	}

	@Test
	public void testFindByNumberFound() {
		addTestRoomToDatabase("101", "1");
		addTestRoomToDatabase("102", null);
		assertThat(roomRepository.findByNumber("102")).isEqualTo(new Room("102", null));
	}

	@Test
	public void testSaveNewRoom() {
		roomRepository.save(new Room("101", null));
		assertThat(readAllRoomsFromDatabase()).containsExactly(new Room("101", null));
	}

	@Test
	public void testSaveExistingRoomReplacesIt() {
		addTestRoomToDatabase("101", null);
		roomRepository.save(new Room("101", "1"));
		assertThat(readAllRoomsFromDatabase()).containsExactly(new Room("101", "1"));
	}

	@Test
	public void testDelete() {
		addTestRoomToDatabase("101", null);
		addTestRoomToDatabase("102", null);
		roomRepository.delete("101");
		assertThat(readAllRoomsFromDatabase()).containsExactly(new Room("102", null));
	}

	private void addTestRoomToDatabase(String number, String guestId) {
		roomCollection.insertOne(new Document().append("number", number).append("guestId", guestId));
	}

	private List<Room> readAllRoomsFromDatabase() {
		List<Room> rooms = new ArrayList<>();
		for (Document d : roomCollection.find()) {
			rooms.add(new Room(d.getString("number"), d.getString("guestId")));
		}
		return rooms;
	}
}