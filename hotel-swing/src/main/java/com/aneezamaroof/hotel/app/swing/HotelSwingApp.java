package com.aneezamaroof.hotel.app.swing;

import java.awt.EventQueue;
import java.util.concurrent.Callable;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.aneezamaroof.hotel.controller.HotelController;
import com.aneezamaroof.hotel.mongo.MongoTransactionManager;
import com.aneezamaroof.hotel.transaction.TransactionManager;
import com.aneezamaroof.hotel.view.swing.HotelSwingView;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(mixinStandardHelpOptions = true)
public class HotelSwingApp implements Callable<Void> {

	@Option(names = { "--mongo-host" }, description = "MongoDB host address")
	private String mongoHost = "localhost";

	@Option(names = { "--mongo-port" }, description = "MongoDB host port")
	private int mongoPort = 27017;

	@Option(names = { "--db-name" }, description = "Database name")
	private String databaseName = "hotel";

	@Option(names = { "--db-guest-collection" }, description = "Guest collection name")
	private String guestCollectionName = "guest";

	@Option(names = { "--db-room-collection" }, description = "Room collection name")
	private String roomCollectionName = "room";

	public static void main(String[] args) {
		new CommandLine(new HotelSwingApp()).execute(args);
	}

	@Override
	public Void call() throws Exception {
		EventQueue.invokeLater(() -> {
			try {
				MongoClient client = MongoClients.create("mongodb://" + mongoHost + ":" + mongoPort);
				TransactionManager transactionManager = new MongoTransactionManager(client, databaseName,
					guestCollectionName, roomCollectionName);
				HotelSwingView hotelSwingView = new HotelSwingView();
				HotelController hotelController = new HotelController(hotelSwingView, transactionManager);
				hotelSwingView.setHotelController(hotelController);
				hotelSwingView.setVisible(true);
				hotelController.allGuests();
				hotelController.allRooms();
			} catch (Exception e) {
				Logger.getLogger(getClass().getName()).log(Level.SEVERE, "Exception", e);
			}
		});
		return null;
	}
}