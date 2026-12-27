package com.aneezamaroof.hotel.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Guest {

	private String id;
	private String name;
	private List<String> roomNumbers;

	public Guest(String id, String name) {
		this(id, name, new ArrayList<>());
	}

	public Guest(String id, String name, List<String> roomNumbers) {
		this.id = id;
		this.name = name;
		this.roomNumbers = roomNumbers;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public List<String> getRoomNumbers() {
		
		return roomNumbers;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, name, roomNumbers);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Guest other = (Guest) obj;
		return Objects.equals(id, other.id) && Objects.equals(name, other.name)
				&& Objects.equals(roomNumbers, other.roomNumbers);
	}

	@Override
	public String toString() {
		return "Guest [id=" + id + ", name=" + name + ", roomNumbers=" + roomNumbers + "]";
	}
}