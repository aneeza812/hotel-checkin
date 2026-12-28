package com.aneezamaroof.hotel.view.swing;

import java.awt.Component;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.stream.IntStream;

import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import com.aneezamaroof.hotel.controller.HotelController;
import com.aneezamaroof.hotel.model.Guest;
import com.aneezamaroof.hotel.model.Room;
import com.aneezamaroof.hotel.view.HotelView;

public class HotelSwingView extends JFrame implements HotelView {

	private static final long serialVersionUID = 1L;

	private JTextField guestIdTextBox;
	private JTextField guestNameTextBox;
	private JButton btnAddGuest;
	private DefaultListModel<Guest> guestListModel;
	private JList<Guest> guestList;
	private JButton btnDeleteGuest;
	private JTextField roomNumberTextBox;
	private JButton btnAddRoom;
	private DefaultListModel<Room> roomListModel;
	private JList<Room> roomList;
	private JButton btnDeleteRoom;
	private JButton btnCheckIn;
	private JButton btnCheckOut;
	private JLabel errorMessageLabel;

	private transient HotelController hotelController;

	public HotelSwingView() {
		setTitle("Hotel Check-in Manager");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		JPanel contentPane = new JPanel();
		contentPane.setLayout(new BoxLayout(contentPane, BoxLayout.Y_AXIS));
		setContentPane(contentPane);

		JPanel guestFields = new JPanel();
		guestFields.add(new JLabel("Guest id"));
		guestIdTextBox = new JTextField(5);
		guestIdTextBox.setName("guestIdTextBox");
		guestFields.add(guestIdTextBox);
		guestFields.add(new JLabel("Guest name"));
		guestNameTextBox = new JTextField(10);
		guestNameTextBox.setName("guestNameTextBox");
		guestFields.add(guestNameTextBox);
		btnAddGuest = new JButton("Add guest");
		btnAddGuest.setEnabled(false);
		guestFields.add(btnAddGuest);
		contentPane.add(guestFields);

		guestListModel = new DefaultListModel<>();
		guestList = new JList<>(guestListModel);
		guestList.setName("guestList");
		guestList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		guestList.setCellRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index,
					boolean isSelected, boolean cellHasFocus) {
				return super.getListCellRendererComponent(list, guestDescription((Guest) value), index,
					isSelected, cellHasFocus);
			}
		});
		contentPane.add(new JScrollPane(guestList));

		btnDeleteGuest = new JButton("Delete guest");
		btnDeleteGuest.setEnabled(false);
		JPanel guestButtons = new JPanel();
		guestButtons.add(btnDeleteGuest);
		contentPane.add(guestButtons);

		JPanel roomFields = new JPanel();
		roomFields.add(new JLabel("Room number"));
		roomNumberTextBox = new JTextField(5);
		roomNumberTextBox.setName("roomNumberTextBox");
		roomFields.add(roomNumberTextBox);
		btnAddRoom = new JButton("Add room");
		btnAddRoom.setEnabled(false);
		roomFields.add(btnAddRoom);
		contentPane.add(roomFields);

		roomListModel = new DefaultListModel<>();
		roomList = new JList<>(roomListModel);
		roomList.setName("roomList");
		roomList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		roomList.setCellRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index,
					boolean isSelected, boolean cellHasFocus) {
				return super.getListCellRendererComponent(list, roomDescription((Room) value), index,
					isSelected, cellHasFocus);
			}
		});
		contentPane.add(new JScrollPane(roomList));

		btnDeleteRoom = new JButton("Delete room");
		btnDeleteRoom.setEnabled(false);
		btnCheckIn = new JButton("Check in");
		btnCheckIn.setEnabled(false);
		btnCheckOut = new JButton("Check out");
		btnCheckOut.setEnabled(false);
		JPanel roomButtons = new JPanel();
		roomButtons.add(btnDeleteRoom);
		roomButtons.add(btnCheckIn);
		roomButtons.add(btnCheckOut);
		contentPane.add(roomButtons);

		errorMessageLabel = new JLabel(" ");
		errorMessageLabel.setName("errorMessageLabel");
		JPanel errorPanel = new JPanel();
		errorPanel.add(errorMessageLabel);
		contentPane.add(errorPanel);

		KeyAdapter guestFieldsListener = new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				btnAddGuest.setEnabled(!guestIdTextBox.getText().trim().isEmpty()
					&& !guestNameTextBox.getText().trim().isEmpty());
			}
		};
		guestIdTextBox.addKeyListener(guestFieldsListener);
		guestNameTextBox.addKeyListener(guestFieldsListener);

		roomNumberTextBox.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				btnAddRoom.setEnabled(!roomNumberTextBox.getText().trim().isEmpty());
			}
		});

		guestList.addListSelectionListener(e -> updateSelectionButtons());
		roomList.addListSelectionListener(e -> updateSelectionButtons());

		btnAddGuest.addActionListener(e -> hotelController.newGuest(
			new Guest(guestIdTextBox.getText(), guestNameTextBox.getText())));
		btnDeleteGuest.addActionListener(e -> hotelController.deleteGuest(guestList.getSelectedValue()));
		btnAddRoom.addActionListener(e -> hotelController.newRoom(
			new Room(roomNumberTextBox.getText(), null)));
		btnDeleteRoom.addActionListener(e -> hotelController.deleteRoom(roomList.getSelectedValue()));
		btnCheckIn.addActionListener(e -> hotelController.checkIn(
			guestList.getSelectedValue(), roomList.getSelectedValue()));
		btnCheckOut.addActionListener(e -> hotelController.checkOut(
			guestList.getSelectedValue(), roomList.getSelectedValue()));

		pack();
	}

	private void updateSelectionButtons() {
		boolean guestSelected = guestList.getSelectedIndex() != -1;
		boolean roomSelected = roomList.getSelectedIndex() != -1;
		btnDeleteGuest.setEnabled(guestSelected);
		btnDeleteRoom.setEnabled(roomSelected);
		btnCheckIn.setEnabled(guestSelected && roomSelected);
		btnCheckOut.setEnabled(guestSelected && roomSelected);
	}

	public void setHotelController(HotelController hotelController) {
		this.hotelController = hotelController;
	}

	DefaultListModel<Guest> getGuestListModel() {
		return guestListModel;
	}

	DefaultListModel<Room> getRoomListModel() {
		return roomListModel;
	}

	@Override
	public void showAllGuests(List<Guest> guests) {
		guests.stream().forEach(guestListModel::addElement);
	}

	@Override
	public void guestAdded(Guest guest) {
		guestListModel.addElement(guest);
		resetErrorLabel();
	}

	@Override
	public void guestRemoved(Guest guest) {
		guestListModel.removeElement(guest);
		resetErrorLabel();
	}

	@Override
	public void showError(String message, Guest guest) {
		errorMessageLabel.setText(message + ": " + guestDescription(guest));
	}

	@Override
	public void showAllRooms(List<Room> rooms) {
		rooms.stream().forEach(roomListModel::addElement);
	}

	@Override
	public void roomAdded(Room room) {
		roomListModel.addElement(room);
		resetErrorLabel();
	}

	@Override
	public void roomRemoved(Room room) {
		roomListModel.removeElement(room);
		resetErrorLabel();
	}

	@Override
	public void showRoomError(String message, Room room) {
		errorMessageLabel.setText(message + ": " + roomDescription(room));
	}

	@Override
	public void checkedIn(Guest guest, Room room) {
		replaceGuest(guest);
		replaceRoom(room);
		resetErrorLabel();
	}

	@Override
	public void checkedOut(Guest guest, Room room) {
		replaceGuest(guest);
		replaceRoom(room);
		resetErrorLabel();
	}

	private void replaceGuest(Guest guest) {
		IntStream.range(0, guestListModel.size())
			.filter(i -> guestListModel.get(i).getId().equals(guest.getId()))
			.forEach(i -> guestListModel.set(i, guest));
	}

	private void replaceRoom(Room room) {
		IntStream.range(0, roomListModel.size())
			.filter(i -> roomListModel.get(i).getNumber().equals(room.getNumber()))
			.forEach(i -> roomListModel.set(i, room));
	}

	private void resetErrorLabel() {
		errorMessageLabel.setText(" ");
	}

	private static String guestDescription(Guest guest) {
		String description = guest.getId() + " - " + guest.getName();
		if (!guest.getRoomNumbers().isEmpty()) {
			description += " " + guest.getRoomNumbers();
		}
		return description;
	}

	private static String roomDescription(Room room) {
		return room.getNumber() + " - " + (room.getGuestId() == null ? "free" : "guest " + room.getGuestId());
	}
}