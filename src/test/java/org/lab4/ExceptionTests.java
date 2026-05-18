package org.lab4;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExceptionTests {

    @Test
    void shouldThrowInvalidPhoneDataExceptionWhenPriceIsNegative() {
        assertThrows(InvalidPhoneDataException.class, () -> {
            new SmartPhone("Samsung", "S23", -5000, 6.1, "Android");
        });
    }

    @Test
    void shouldThrowPhoneNotFoundExceptionWhenDeletingNonExistingObject() {
        Store store = new Store();
        Phone ghostPhone = new SmartPhone("Apple", "iPhone 99", 100000, 7.0, "iOS");

        // Спроба видалити те, чого немає, має викликати PhoneNotFoundException
        assertThrows(PhoneNotFoundException.class, () -> {
            store.delete(ghostPhone);
        });
    }
}