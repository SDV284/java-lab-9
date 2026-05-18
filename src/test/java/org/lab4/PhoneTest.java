package org.lab4;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PhoneTest {

    @Test
    void testUuidIsGenerated() {
        Phone phone = new SmartPhone("Apple", "iPhone", 1000, 6.1, "iOS");
        assertNotNull(phone.getUuid()); // Перевірка, що ID створився
    }
}