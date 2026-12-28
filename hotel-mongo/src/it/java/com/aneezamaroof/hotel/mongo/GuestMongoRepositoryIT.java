package com.aneezamaroof.hotel.mongo;

import static org.assertj.core.api.Assertions.assertThat;
import static java.util.Arrays.asList;

import org.bson.Document;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.aneezamaroof.hotel.model.Guest;

public class GuestMongoRepositoryIT {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");

	private static final String HOTEL_DB_NAME = "hotel";
	private static final String GUEST_COLLECTION_NAME = "guest";

	private MongoClient client;
	private ClientSession session;
	private GuestMongoRepository guestRepository;
	private MongoCollection<Document> guestCollection;

	@Before
	public void setup() {
		client = MongoClients.create(mongo.getConnectionString());
		MongoDatabase database = client.getDatabase(HOTEL_DB_NAME);
		database.drop();
		guestCollection = database.getCollection(GUEST_COLLECTION_NAME);
		session = client.startSession();
		guestRepository = new GuestMongoRepository(client, session, HOTEL_DB_NAME, GUEST_COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		session.close();
		client.close();
	}

	@Test
	public void testFindAllWhenDatabaseIsEmpty() {
		assertThat(guestRepository.findAll()).isEmpty();
	}
	
	@Test
	public void testFindAllWhenDatabaseIsNotEmpty() {
		addTestGuestToDatabase("1", "Alice", asList("101"));
		addTestGuestToDatabase("2", "Bob", asList());
		assertThat(guestRepository.findAll()).containsExactly(
			new Guest("1", "Alice", asList("101")),
			new Guest("2", "Bob", asList()));
	}

	@Test
	public void testFindByIdNotFound() {
		assertThat(guestRepository.findById("1")).isNull();
	}

	@Test
	public void testFindByIdFound() {
		addTestGuestToDatabase("1", "Alice", asList("101"));
		addTestGuestToDatabase("2", "Bob", asList());
		assertThat(guestRepository.findById("2")).isEqualTo(new Guest("2", "Bob", asList()));
	}
	
	@Test
	public void testSaveNewGuest() {
		guestRepository.save(new Guest("1", "Alice", asList("101")));
		assertThat(readAllGuestsFromDatabase()).containsExactly(new Guest("1", "Alice", asList("101")));
	}

	@Test
	public void testSaveExistingGuestReplacesIt() {
		addTestGuestToDatabase("1", "Alice", asList());
		guestRepository.save(new Guest("1", "Alice", asList("101")));
		assertThat(readAllGuestsFromDatabase()).containsExactly(new Guest("1", "Alice", asList("101")));
	}

	@Test
	public void testDelete() {
		addTestGuestToDatabase("1", "Alice", asList());
		addTestGuestToDatabase("2", "Bob", asList());
		guestRepository.delete("1");
		assertThat(readAllGuestsFromDatabase()).containsExactly(new Guest("2", "Bob", asList()));
	}

	private void addTestGuestToDatabase(String id, String name, java.util.List<String> roomNumbers) {
		guestCollection.insertOne(new Document().append("id", id).append("name", name).append("roomNumbers", roomNumbers));
	}
	
	private java.util.List<Guest> readAllGuestsFromDatabase() {
		java.util.List<Guest> guests = new java.util.ArrayList<>();
		for (Document d : guestCollection.find()) {
			guests.add(new Guest(d.getString("id"), d.getString("name"), d.getList("roomNumbers", String.class)));
		}
		return guests;
	}
}