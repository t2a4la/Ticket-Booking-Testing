
package edu.course.booking;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BookingManagerTest {

    @Test
    void shouldRejectInvalidTicketQuantity() {
        BookingRequest request = new BookingRequest("C1", "E1", 6, 2500, CustomerType.NEW, 0, false);

       assertFalse(request.isValid());
    }

    @Test
    void shouldRejectBookingWithSixTickets() {
        BookingRequest request = new BookingRequest("C1", "E1", 6, 2500, CustomerType.NEW, 0, false);

       IPaymentGateway paymentGateway = mock(IPaymentGateway.class);
INotificationService notificationService = mock(INotificationService.class);
IEventRepository eventRepository = mock(IEventRepository.class);

BookingManager manager = new BookingManager(
        paymentGateway,
        notificationService,
        eventRepository
);

        assertThrows(IllegalArgumentException.class,
                () -> manager.book(request));
    }
    
    @Test
    void shouldCompleteSuccessfulBooking() {

        BookingRequest request = new BookingRequest("C1", "E1", 2, 2500, CustomerType.NEW, 0, false);

        IPaymentGateway paymentGateway = mock(IPaymentGateway.class);
        INotificationService notificationService = mock(INotificationService.class);
        IEventRepository eventRepository = mock(IEventRepository.class);

        when(eventRepository.isSoldOut("E1")).thenReturn(false);
        when(paymentGateway.processPayment(4750)).thenReturn("TX123");

        BookingManager manager = new BookingManager(
                paymentGateway,
                notificationService,
                eventRepository);

        manager.book(request);

        verify(eventRepository).isSoldOut("E1");
        verify(paymentGateway).processPayment(4750);
        verify(eventRepository).saveBooking(request);
        verify(notificationService).sendBookingConfirmation("C1", "E1");
    }
    @Test
void shouldRejectBookingWhenEventIsSoldOut() {

    BookingRequest request =
            new BookingRequest("C1", "E1", 2, 2500, CustomerType.NEW, 0, false);

    IPaymentGateway paymentGateway = mock(IPaymentGateway.class);
    INotificationService notificationService = mock(INotificationService.class);
    IEventRepository eventRepository = mock(IEventRepository.class);

    when(eventRepository.isSoldOut("E1")).thenReturn(true);

    BookingManager manager = new BookingManager(
            paymentGateway,
            notificationService,
            eventRepository
    );

    assertThrows(IllegalStateException.class,
            () -> manager.book(request));

    verify(eventRepository, times(1)).isSoldOut("E1");

    verifyNoInteractions(
            paymentGateway,
            notificationService
    );

    verify(eventRepository, never()).saveBooking(any());
}

@Test
void shouldRejectBookingWhenPaymentFails() {

        BookingRequest request = new BookingRequest("C1", "E1", 2, 2500, CustomerType.NEW, 0, false);

        IPaymentGateway paymentGateway = mock(IPaymentGateway.class);
        INotificationService notificationService = mock(INotificationService.class);
        IEventRepository eventRepository = mock(IEventRepository.class);

        when(eventRepository.isSoldOut("E1")).thenReturn(false);
        when(paymentGateway.processPayment(4750)).thenReturn(null);

        BookingManager manager = new BookingManager(
                        paymentGateway,
                        notificationService,
                        eventRepository);

        assertThrows(IllegalStateException.class,
                        () -> manager.book(request));

        verify(eventRepository, times(1)).isSoldOut("E1");
        verify(paymentGateway, times(1)).processPayment(4750);

        verify(eventRepository, never()).saveBooking(any());
        verifyNoInteractions(notificationService);
}
@ParameterizedTest
@CsvSource({
    "0, 2500",
    "6, 2500",
    "-1, 2500",
    "2, 0",
    "2, -100"
})
void shouldRejectInvalidBookingData(
        int quantity, int price) {

    BookingRequest request =
            new BookingRequest("C1", "E1", quantity, price, CustomerType.NEW, 0, false);

    IPaymentGateway paymentGateway = mock(IPaymentGateway.class);
    INotificationService notificationService = mock(INotificationService.class);
    IEventRepository eventRepository = mock(IEventRepository.class);

    BookingManager manager = new BookingManager(
            paymentGateway,
            notificationService,
            eventRepository
    );

    assertThrows(IllegalArgumentException.class,
            () -> manager.book(request));

    verifyNoInteractions(
            paymentGateway,
            notificationService,
            eventRepository
    );
}

@ParameterizedTest
@CsvSource({
                "NULL, E1",
                "'', E1",
                "'   ', E1",
                "C1, NULL",
                "C1, ''",
                "C1, '   '"
})
void shouldRejectInvalidCustomerOrEventId(
                String customerId, String eventId) {

        if ("NULL".equals(customerId)) {
                customerId = null;
        }

        if ("NULL".equals(eventId)) {
                eventId = null;
        }

        BookingRequest request = new BookingRequest(customerId, eventId, 2, 2500, CustomerType.NEW, 0, false);

        IPaymentGateway paymentGateway = mock(IPaymentGateway.class);
        INotificationService notificationService = mock(INotificationService.class);
        IEventRepository eventRepository = mock(IEventRepository.class);

        BookingManager manager = new BookingManager(
                        paymentGateway,
                        notificationService,
                        eventRepository);

        assertThrows(IllegalArgumentException.class,
                        () -> manager.book(request));

        verifyNoInteractions(
                        paymentGateway,
                        notificationService,
                        eventRepository);
}

@Test
void shouldReturnTransactionIdAfterSuccessfulBooking() {

        BookingRequest request = new BookingRequest("C1", "E1", 2, 2500, CustomerType.NEW, 0, false);

        IPaymentGateway paymentGateway = mock(IPaymentGateway.class);
        INotificationService notificationService = mock(INotificationService.class);
        IEventRepository eventRepository = mock(IEventRepository.class);

        when(eventRepository.isSoldOut("E1")).thenReturn(false);
        when(paymentGateway.processPayment(4750)).thenReturn("TX123");

        BookingManager manager = new BookingManager(
                        paymentGateway,
                        notificationService,
                        eventRepository);

        BookingResult result = manager.book(request);

        assertNotNull(result);
        assertEquals("TX123", result.getTransactionId());
}

@Test
void shouldApplyDiscountBeforePayment() {

        BookingRequest request = new BookingRequest(
                        "C1", "E1", 2, 2500,
                        CustomerType.NEW, 0, false);

        IPaymentGateway paymentGateway = mock(IPaymentGateway.class);

        INotificationService notificationService = mock(INotificationService.class);

        IEventRepository eventRepository = mock(IEventRepository.class);

        when(eventRepository.isSoldOut("E1"))
                        .thenReturn(false);

        when(paymentGateway.processPayment(4750))
                        .thenReturn("TX123");

        BookingManager manager = new BookingManager(
                        paymentGateway,
                        notificationService,
                        eventRepository);

        manager.book(request);

        verify(paymentGateway).processPayment(4750);
}
}
