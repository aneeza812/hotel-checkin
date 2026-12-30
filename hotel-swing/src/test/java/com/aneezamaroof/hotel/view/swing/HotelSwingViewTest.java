package com.aneezamaroof.hotel.view.swing;

import static org.mockito.Mockito.verify;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.assertj.swing.fixture.JButtonFixture;
import org.assertj.swing.fixture.JTextComponentFixture;

import com.aneezamaroof.hotel.model.Guest;
import com.aneezamaroof.hotel.model.Room;
import com.aneezamaroof.hotel.controller.HotelController;

@RunWith(GUITestRunner.class)
public class HotelSwingViewTest extends AssertJSwingJUnitTestCase {

	private FrameFixture window;
	private HotelSwingView hotelSwingView;

	@Mock
	private HotelController hotelController;

	private AutoCloseable closeable;

	@Override
	protected void onSetUp() {
		closeable = MockitoAnnotations.openMocks(this);
		GuiActionRunner.execute(() -> {
			hotelSwingView = new HotelSwingView();
			hotelSwingView.setHotelController(hotelController);
			hotelSwingView.setAlwaysOnTop(true);
			return hotelSwingView;
		});
		window = new FrameFixture(robot(), hotelSwingView);
		window.show();
		window.label("errorMessageLabel").click();
	}

	@Override
	protected void onTearDown() throws Exception {
		closeable.close();
	}

	@Test
	@GUITest
	public void testControlsInitialStates() {
		window.label(JLabelMatcher.withText("Guest id"));
		window.textBox("guestIdTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("Guest name"));
		window.textBox("guestNameTextBox").requireEnabled();
		window.button(JButtonMatcher.withText("Add guest")).requireDisabled();
		window.list("guestList");
		window.button(JButtonMatcher.withText("Delete guest")).requireDisabled();
		window.label(JLabelMatcher.withText("Room number"));
		window.textBox("roomNumberTextBox").requireEnabled();
		window.button(JButtonMatcher.withText("Add room")).requireDisabled();
		window.list("roomList");
		window.button(JButtonMatcher.withText("Delete room")).requireDisabled();
		window.button(JButtonMatcher.withText("Check in")).requireDisabled();
		window.button(JButtonMatcher.withText("Check out")).requireDisabled();
		window.label("errorMessageLabel").requireText(" ");
	}
	
	@Test
	@GUITest
	public void testWhenGuestIdAndNameAreNonEmptyThenAddGuestButtonShouldBeEnabled() {
		window.textBox("guestIdTextBox").enterText("1");
		window.textBox("guestNameTextBox").enterText("Alice");
		window.button(JButtonMatcher.withText("Add guest")).requireEnabled();
	}

	@Test
	@GUITest
	public void testWhenEitherGuestIdOrNameAreBlankThenAddGuestButtonShouldBeDisabled() {
		JTextComponentFixture idTextBox = window.textBox("guestIdTextBox");
		JTextComponentFixture nameTextBox = window.textBox("guestNameTextBox");
		idTextBox.enterText("1");
		nameTextBox.enterText(" ");
		window.button(JButtonMatcher.withText("Add guest")).requireDisabled();
		idTextBox.setText("");
		nameTextBox.setText("");
		idTextBox.enterText(" ");
		nameTextBox.enterText("Alice");
		window.button(JButtonMatcher.withText("Add guest")).requireDisabled();
	}

	@Test
	@GUITest
	public void testAddRoomButtonShouldBeEnabledOnlyWhenRoomNumberIsNotBlank() {
		JTextComponentFixture numberTextBox = window.textBox("roomNumberTextBox");
		numberTextBox.enterText(" ");
		window.button(JButtonMatcher.withText("Add room")).requireDisabled();
		numberTextBox.setText("");
		numberTextBox.enterText("101");
		window.button(JButtonMatcher.withText("Add room")).requireEnabled();
	}

	@Test
	@GUITest
	public void testDeleteGuestButtonShouldBeEnabledOnlyWhenAGuestIsSelected() {
		GuiActionRunner.execute(() -> hotelSwingView.getGuestListModel().addElement(new Guest("1", "Alice")));
		window.list("guestList").selectItem(0);
		JButtonFixture deleteButton = window.button(JButtonMatcher.withText("Delete guest"));
		deleteButton.requireEnabled();
		window.list("guestList").clearSelection();
		deleteButton.requireDisabled();
	}

	@Test
	@GUITest
	public void testDeleteRoomButtonShouldBeEnabledOnlyWhenARoomIsSelected() {
		GuiActionRunner.execute(() -> hotelSwingView.getRoomListModel().addElement(new Room("101", null)));
		window.list("roomList").selectItem(0);
		JButtonFixture deleteButton = window.button(JButtonMatcher.withText("Delete room"));
		deleteButton.requireEnabled();
		window.list("roomList").clearSelection();
		deleteButton.requireDisabled();
	}

	@Test
	@GUITest
	public void testCheckInAndCheckOutButtonsShouldBeEnabledOnlyWhenAGuestAndARoomAreSelected() {
		GuiActionRunner.execute(() -> {
			hotelSwingView.getGuestListModel().addElement(new Guest("1", "Alice"));
			hotelSwingView.getRoomListModel().addElement(new Room("101", null));
		});
		window.list("guestList").selectItem(0);
		window.button(JButtonMatcher.withText("Check in")).requireDisabled();
		window.button(JButtonMatcher.withText("Check out")).requireDisabled();
		window.list("roomList").selectItem(0);
		window.button(JButtonMatcher.withText("Check in")).requireEnabled();
		window.button(JButtonMatcher.withText("Check out")).requireEnabled();
		window.list("guestList").clearSelection();
		window.button(JButtonMatcher.withText("Check in")).requireDisabled();
		window.button(JButtonMatcher.withText("Check out")).requireDisabled();
	}
	
	@Test
	@GUITest
	public void testAddGuestButtonShouldDelegateToHotelControllerNewGuest() {
		window.textBox("guestIdTextBox").enterText("1");
		window.textBox("guestNameTextBox").enterText("Alice");
		window.button(JButtonMatcher.withText("Add guest")).click();
		verify(hotelController).newGuest(new Guest("1", "Alice"));
	}

	@Test
	@GUITest
	public void testDeleteGuestButtonShouldDelegateToHotelControllerDeleteGuest() {
		Guest guest1 = new Guest("1", "Alice");
		Guest guest2 = new Guest("2", "Bob");
		GuiActionRunner.execute(() -> {
			hotelSwingView.getGuestListModel().addElement(guest1);
			hotelSwingView.getGuestListModel().addElement(guest2);
		});
		window.list("guestList").selectItem(1);
		window.button(JButtonMatcher.withText("Delete guest")).click();
		verify(hotelController).deleteGuest(guest2);
	}

	@Test
	@GUITest
	public void testAddRoomButtonShouldDelegateToHotelControllerNewRoom() {
		window.textBox("roomNumberTextBox").enterText("101");
		window.button(JButtonMatcher.withText("Add room")).click();
		verify(hotelController).newRoom(new Room("101", null));
	}

	@Test
	@GUITest
	public void testDeleteRoomButtonShouldDelegateToHotelControllerDeleteRoom() {
		Room room1 = new Room("101", null);
		Room room2 = new Room("102", null);
		GuiActionRunner.execute(() -> {
			hotelSwingView.getRoomListModel().addElement(room1);
			hotelSwingView.getRoomListModel().addElement(room2);
		});
		window.list("roomList").selectItem(1);
		window.button(JButtonMatcher.withText("Delete room")).click();
		verify(hotelController).deleteRoom(room2);
	}

	@Test
	@GUITest
	public void testCheckInButtonShouldDelegateToHotelControllerCheckIn() {
		Guest guest = new Guest("1", "Alice");
		Room room = new Room("101", null);
		GuiActionRunner.execute(() -> {
			hotelSwingView.getGuestListModel().addElement(guest);
			hotelSwingView.getRoomListModel().addElement(room);
		});
		window.list("guestList").selectItem(0);
		window.list("roomList").selectItem(0);
		window.button(JButtonMatcher.withText("Check in")).click();
		verify(hotelController).checkIn(guest, room);
	}

	@Test
	@GUITest
	public void testCheckOutButtonShouldDelegateToHotelControllerCheckOut() {
		Guest guest = new Guest("1", "Alice", java.util.Arrays.asList("101"));
		Room room = new Room("101", "1");
		GuiActionRunner.execute(() -> {
			hotelSwingView.getGuestListModel().addElement(guest);
			hotelSwingView.getRoomListModel().addElement(room);
		});
		window.list("guestList").selectItem(0);
		window.list("roomList").selectItem(0);
		window.button(JButtonMatcher.withText("Check out")).click();
		verify(hotelController).checkOut(guest, room);
	}
	
	@Test
	@GUITest
	public void testShowAllGuestsShouldAddGuestDescriptionsToTheList() {
		GuiActionRunner.execute(() -> hotelSwingView.showAllGuests(
			asList(new Guest("1", "Alice"), new Guest("2", "Bob", asList("101")))));
		assertThat(window.list("guestList").contents()).containsExactly("1 - Alice", "2 - Bob [101]");
	}

	@Test
	@GUITest
	public void testShowAllRoomsShouldAddRoomDescriptionsToTheList() {
		GuiActionRunner.execute(() -> hotelSwingView.showAllRooms(
			asList(new Room("101", null), new Room("102", "1"))));
		assertThat(window.list("roomList").contents()).containsExactly("101 - free", "102 - guest 1");
	}

	@Test
	@GUITest
	public void testShowErrorShouldShowTheMessageInTheErrorLabel() {
		GuiActionRunner.execute(() -> hotelSwingView.showError("error message", new Guest("1", "Alice")));
		window.label("errorMessageLabel").requireText("error message: 1 - Alice");
	}

	@Test
	@GUITest
	public void testShowRoomErrorShouldShowTheMessageInTheErrorLabel() {
		GuiActionRunner.execute(() -> hotelSwingView.showRoomError("error message", new Room("101", "1")));
		window.label("errorMessageLabel").requireText("error message: 101 - guest 1");
	}

	@Test
	@GUITest
	public void testGuestAddedShouldAddTheGuestToTheListAndResetTheErrorLabel() {
		Guest guest = new Guest("1", "Alice");
		GuiActionRunner.execute(() -> {
			hotelSwingView.showError("error", guest);
			hotelSwingView.guestAdded(guest);
		});
		assertThat(window.list("guestList").contents()).containsExactly("1 - Alice");
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testGuestRemovedShouldRemoveTheGuestFromTheListAndResetTheErrorLabel() {
		Guest guest1 = new Guest("1", "Alice");
		Guest guest2 = new Guest("2", "Bob");
		GuiActionRunner.execute(() -> {
			hotelSwingView.getGuestListModel().addElement(guest1);
			hotelSwingView.getGuestListModel().addElement(guest2);
			hotelSwingView.showError("error", guest1);
			hotelSwingView.guestRemoved(new Guest("1", "Alice"));
		});
		assertThat(window.list("guestList").contents()).containsExactly("2 - Bob");
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testRoomAddedShouldAddTheRoomToTheListAndResetTheErrorLabel() {
		Room room = new Room("101", null);
		GuiActionRunner.execute(() -> {
			hotelSwingView.showRoomError("error", room);
			hotelSwingView.roomAdded(room);
		});
		assertThat(window.list("roomList").contents()).containsExactly("101 - free");
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testRoomRemovedShouldRemoveTheRoomFromTheListAndResetTheErrorLabel() {
		Room room1 = new Room("101", null);
		Room room2 = new Room("102", null);
		GuiActionRunner.execute(() -> {
			hotelSwingView.getRoomListModel().addElement(room1);
			hotelSwingView.getRoomListModel().addElement(room2);
			hotelSwingView.showRoomError("error", room1);
			hotelSwingView.roomRemoved(new Room("101", null));
		});
		assertThat(window.list("roomList").contents()).containsExactly("102 - free");
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testCheckedInShouldUpdateGuestAndRoomInTheListsAndResetTheErrorLabel() {
		Guest guest = new Guest("1", "Alice");
		Room room = new Room("101", null);
		GuiActionRunner.execute(() -> {
			hotelSwingView.getGuestListModel().addElement(guest);
			hotelSwingView.getRoomListModel().addElement(room);
			hotelSwingView.showError("error", guest);
			hotelSwingView.checkedIn(new Guest("1", "Alice", asList("101")), new Room("101", "1"));
		});
		assertThat(window.list("guestList").contents()).containsExactly("1 - Alice [101]");
		assertThat(window.list("roomList").contents()).containsExactly("101 - guest 1");
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testCheckedOutShouldUpdateGuestAndRoomInTheListsAndResetTheErrorLabel() {
		Guest guest = new Guest("1", "Alice", asList("101"));
		Room room = new Room("101", "1");
		GuiActionRunner.execute(() -> {
			hotelSwingView.getGuestListModel().addElement(guest);
			hotelSwingView.getRoomListModel().addElement(room);
			hotelSwingView.showError("error", guest);
			hotelSwingView.checkedOut(new Guest("1", "Alice"), new Room("101", null));
		});
		assertThat(window.list("guestList").contents()).containsExactly("1 - Alice");
		assertThat(window.list("roomList").contents()).containsExactly("101 - free");
		window.label("errorMessageLabel").requireText(" ");
	}
}