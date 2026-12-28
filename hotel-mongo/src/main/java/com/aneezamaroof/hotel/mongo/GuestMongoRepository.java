package com.aneezamaroof.hotel.mongo;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static com.mongodb.client.model.Filters.eq;

import org.bson.Document;

import com.aneezamaroof.hotel.model.Guest;
import com.aneezamaroof.hotel.repository.GuestRepository;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.ReplaceOptions;

public class GuestMongoRepository implements GuestRepository {

	private MongoCollection<Document> guestCollection;
	private ClientSession session;

	public GuestMongoRepository(MongoClient client, ClientSession session, String databaseName, String collectionName) {
		guestCollection = client.getDatabase(databaseName).getCollection(collectionName);
		this.session = session;
	}

	@Override
	public List<Guest> findAll() {
		return StreamSupport.stream(guestCollection.find(session).spliterator(), false)
			.map(this::fromDocumentToGuest)
			.collect(Collectors.toList());
	}

	@Override
	public Guest findById(String id) {
		Document document = guestCollection.find(session, eq("id", id)).first();
		if (document != null) {
			return fromDocumentToGuest(document);
		}
		return null;
	}

	@Override
	public void save(Guest guest) {
		guestCollection.replaceOne(session, eq("id", guest.getId()),
			new Document()
				.append("id", guest.getId())
				.append("name", guest.getName())
				.append("roomNumbers", guest.getRoomNumbers()),
			new ReplaceOptions().upsert(true));
	}

	@Override
	public void delete(String id) {
		guestCollection.deleteOne(session, eq("id", id));
	}

	private Guest fromDocumentToGuest(Document document) {
		return new Guest(document.getString("id"), document.getString("name"),
			new ArrayList<>(document.getList("roomNumbers", String.class)));
	}
}