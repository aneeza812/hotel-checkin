package com.aneezamaroof.hotel.transaction;

public interface TransactionManager {

	<T> T doInTransaction(TransactionCode<T> code);
}