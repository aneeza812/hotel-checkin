package com.aneezamaroof.hotel.mongo;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.bson.Document;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MongoDBContainer;

import com.aneezamaroof.hotel.model.Guest;
import com.aneezamaroof.hotel.model.Room;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class MongoTransactionManagerIT {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");

	private static final String HOTEL_DB_NAME = "hotel";
	private static final String GUEST_COLLECTION_NAME = "guest";
	private static final String ROOM_COLLECTION_NAME = "room";

	private MongoClient client;
	private MongoCollection<Document> guestCollection;
	private MongoCollection<Document> roomCollection;
	private MongoTransactionManager transactionManager;

	@Before
	public void setup() {
		client = MongoClients.create(mongo.getConnectionString());
		MongoDatabase database = client.getDatabase(HOTEL_DB_NAME);
		database.drop();
		database.createCollection(GUEST_COLLECTION_NAME);
		database.createCollection(ROOM_COLLECTION_NAME);
		guestCollection = database.getCollection(GUEST_COLLECTION_NAME);
		roomCollection = database.getCollection(ROOM_COLLECTION_NAME);
		transactionManager = new MongoTransactionManager(client, HOTEL_DB_NAME, GUEST_COLLECTION_NAME, ROOM_COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void testCodeIsCommittedAndBothDocumentsAreSaved() {
		transactionManager.doInTransaction((guestRepository, roomRepository) -> {
			guestRepository.save(new Guest("1", "Alice", asList("101")));
			roomRepository.save(new Room("101", "1"));
			return null;
		});
		assertThat(guestCollection.countDocuments()).isEqualTo(1);
		assertThat(roomCollection.countDocuments()).isEqualTo(1);
	}

	@Test
	public void testReturnsTheValueOfTheCode() {
		guestCollection.insertOne(new Document().append("id", "1").append("name", "Alice").append("roomNumbers", asList()));
		Guest result = transactionManager.doInTransaction(
			(guestRepository, roomRepository) -> guestRepository.findById("1"));
		assertThat(result).isEqualTo(new Guest("1", "Alice"));
	}

	@Test
	public void testExceptionRollsBackEverythingAndIsRethrown() {
		RuntimeException exception = new RuntimeException("failure inside the transaction");
		assertThatThrownBy(() -> transactionManager.doInTransaction((guestRepository, roomRepository) -> {
			guestRepository.save(new Guest("1", "Alice", asList("101")));
			roomRepository.save(new Room("101", "1"));
			throw exception;
		})).isSameAs(exception);
		assertThat(guestCollection.countDocuments()).isZero();
		assertThat(roomCollection.countDocuments()).isZero();
	}
}