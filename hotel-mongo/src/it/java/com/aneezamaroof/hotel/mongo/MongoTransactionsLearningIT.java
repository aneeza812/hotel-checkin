package com.aneezamaroof.hotel.mongo;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.bson.Document;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.MongoCommandException;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class MongoTransactionsLearningIT {

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");

	private MongoClient client;
	private MongoCollection<Document> collection;

	@Before
	public void setup() {
		client = MongoClients.create(mongo.getConnectionString());
		MongoDatabase database = client.getDatabase("learning");
		database.drop();
		database.createCollection("guests");
		collection = database.getCollection("guests");
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void testCommitMakesWritesVisible() {
		try (ClientSession session = client.startSession()) {
			session.startTransaction();
			collection.insertOne(session, new Document("name", "Alice"));
			assertThat(collection.countDocuments()).isZero();
			session.commitTransaction();
		}
		assertThat(collection.countDocuments()).isEqualTo(1);
	}

	@Test
	public void testAbortDiscardsWrites() {
		try (ClientSession session = client.startSession()) {
			session.startTransaction();
			collection.insertOne(session, new Document("name", "Alice"));
			session.abortTransaction();
		}
		assertThat(collection.countDocuments()).isZero();
	}

	@Test
	public void testClosingSessionWithoutCommitDiscardsWrites() {
		try (ClientSession session = client.startSession()) {
			session.startTransaction();
			collection.insertOne(session, new Document("name", "Alice"));
		}
		assertThat(collection.countDocuments()).isZero();
	}

	@Test
	public void testConcurrentUpdateOfSameDocumentIsWriteConflict() {
		collection.insertOne(new Document("name", "Alice"));
		try (ClientSession first = client.startSession();
				ClientSession second = client.startSession()) {
			first.startTransaction();
			second.startTransaction();
			collection.updateOne(first, eq("name", "Alice"), set("room", 101));
			assertThatThrownBy(() -> collection.updateOne(second, eq("name", "Alice"), set("room", 102)))
				.isInstanceOf(MongoCommandException.class)
				.hasMessageContaining("WriteConflict");
			first.commitTransaction();
		}
		assertThat(collection.find().first().getInteger("room")).isEqualTo(101);
	}
}