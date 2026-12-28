package com.aneezamaroof.hotel.mongo;

import static com.mongodb.client.model.Filters.eq;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;

import com.aneezamaroof.hotel.model.Room;
import com.aneezamaroof.hotel.repository.RoomRepository;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.ReplaceOptions;

public class RoomMongoRepository implements RoomRepository {

	private MongoCollection<Document> roomCollection;
	private ClientSession session;

	public RoomMongoRepository(MongoClient client, ClientSession session, String databaseName, String collectionName) {
		roomCollection = client.getDatabase(databaseName).getCollection(collectionName);
		this.session = session;
	}

	@Override
	public List<Room> findAll() {
		return StreamSupport.stream(roomCollection.find(session).spliterator(), false)
			.map(this::fromDocumentToRoom)
			.collect(Collectors.toList());
	}

	@Override
	public Room findByNumber(String number) {
		Document document = roomCollection.find(session, eq("number", number)).first();
		if (document != null) {
			return fromDocumentToRoom(document);
		}
		return null;
	}

	@Override
	public void save(Room room) {
		roomCollection.replaceOne(session, eq("number", room.getNumber()),
			new Document()
				.append("number", room.getNumber())
				.append("guestId", room.getGuestId()),
			new ReplaceOptions().upsert(true));
	}

	@Override
	public void delete(String number) {
		roomCollection.deleteOne(session, eq("number", number));
	}

	private Room fromDocumentToRoom(Document document) {
		return new Room(document.getString("number"), document.getString("guestId"));
	}
}