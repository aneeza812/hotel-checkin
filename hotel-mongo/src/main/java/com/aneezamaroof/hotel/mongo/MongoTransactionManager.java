package com.aneezamaroof.hotel.mongo;

import com.aneezamaroof.hotel.transaction.TransactionCode;
import com.aneezamaroof.hotel.transaction.TransactionManager;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;

public class MongoTransactionManager implements TransactionManager {

	private MongoClient client;
	private String databaseName;
	private String guestCollectionName;
	private String roomCollectionName;

	public MongoTransactionManager(MongoClient client, String databaseName, String guestCollectionName, String roomCollectionName) {
		this.client = client;
		this.databaseName = databaseName;
		this.guestCollectionName = guestCollectionName;
		this.roomCollectionName = roomCollectionName;
	}

	@Override
	public <T> T doInTransaction(TransactionCode<T> code) {
		try (ClientSession session = client.startSession()) {
			session.startTransaction();
			try {
				T result = code.apply(
					new GuestMongoRepository(client, session, databaseName, guestCollectionName),
					new RoomMongoRepository(client, session, databaseName, roomCollectionName));
				session.commitTransaction();
				return result;
			} catch (RuntimeException e) {
				session.abortTransaction();
				throw e;
			}
		}
	}
}