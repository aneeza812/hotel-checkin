package com.aneezamaroof.hotel.model;

import java.util.Objects;

public class Room {

	private String number;
	private String guestId;

	public Room(String number, String guestId) {
		this.number = number;
		this.guestId = guestId;
	}

	public String getNumber() {
		return number;
	}

	public String getGuestId() {
		return guestId;
	}

	@Override
	public int hashCode() {
		return Objects.hash(guestId, number);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Room other = (Room) obj;
		return Objects.equals(guestId, other.guestId) && Objects.equals(number, other.number);
	}

	@Override
	public String toString() {
		return "Room [number=" + number + ", guestId=" + guestId + "]";
	}
}