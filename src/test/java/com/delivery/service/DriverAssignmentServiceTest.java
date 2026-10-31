package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Driver;
import com.delivery.domain.DriverStatus;
import com.delivery.persistence.DriverRepository;
import com.delivery.persistence.OrderRepository;

class DriverAssignmentServiceTest {

    private Driver driver(int id, String name,
                          DriverStatus status,
                          double distance, int minutes) {
        return new Driver(id, name, status, distance, minutes);
    }

    @Test
    void testNearestStrategyAssignsNearestAvailableDriver()
            throws SQLException {

        DriverRepository driverRepo = mock(DriverRepository.class);
        OrderRepository orderRepo = mock(OrderRepository.class);

        when(driverRepo.findAvailableDrivers()).thenReturn(List.of(
                driver(1, "Ahmad", DriverStatus.AVAILABLE, 2.5, 8),
                driver(2, "Omar", DriverStatus.AVAILABLE, 1.2, 12),
                driver(3, "Khaled", DriverStatus.AVAILABLE, 4.0, 6)
        ));

        when(orderRepo.assignDriver(10, 2)).thenReturn(true);

        DriverAssignmentService service =
                new DriverAssignmentService(driverRepo, orderRepo);

        int selectedId = service.assignDriver(
                10, new NearestDriverStrategy());

        assertEquals(2, selectedId);
        verify(orderRepo).assignDriver(10, 2);
    }

    @Test
    void testFastestStrategyAssignsFastestAvailableDriver()
            throws SQLException {

        DriverRepository driverRepo = mock(DriverRepository.class);
        OrderRepository orderRepo = mock(OrderRepository.class);

        when(driverRepo.findAvailableDrivers()).thenReturn(List.of(
                driver(1, "Ahmad", DriverStatus.AVAILABLE, 2.5, 8),
                driver(2, "Omar", DriverStatus.AVAILABLE, 1.2, 12),
                driver(3, "Khaled", DriverStatus.AVAILABLE, 4.0, 6)
        ));

        when(orderRepo.assignDriver(10, 3)).thenReturn(true);

        DriverAssignmentService service =
                new DriverAssignmentService(driverRepo, orderRepo);

        int selectedId = service.assignDriver(
                10, new FastestDriverStrategy());

        assertEquals(3, selectedId);
        verify(orderRepo).assignDriver(10, 3);
    }

    @Test
    void testNoAvailableDriverRejectsAssignment()
            throws SQLException {

        DriverRepository driverRepo = mock(DriverRepository.class);
        OrderRepository orderRepo = mock(OrderRepository.class);

        when(driverRepo.findAvailableDrivers())
                .thenReturn(List.of());

        DriverAssignmentService service =
                new DriverAssignmentService(driverRepo, orderRepo);

        assertThrows(IllegalStateException.class,
                () -> service.assignDriver(
                        10, new NearestDriverStrategy()));

        verify(orderRepo, never())
                .assignDriver(anyInt(), anyInt());
    }

    @Test
    void testDatabaseRejectsAssignment()
            throws SQLException {

        DriverRepository driverRepo = mock(DriverRepository.class);
        OrderRepository orderRepo = mock(OrderRepository.class);

        when(driverRepo.findAvailableDrivers()).thenReturn(List.of(
                driver(1, "Ahmad", DriverStatus.AVAILABLE, 2.5, 8)
        ));

        when(orderRepo.assignDriver(10, 1)).thenReturn(false);

        DriverAssignmentService service =
                new DriverAssignmentService(driverRepo, orderRepo);

        assertThrows(IllegalStateException.class,
                () -> service.assignDriver(
                        10, new NearestDriverStrategy()));
    }

    @Test
    void testInvalidOrderIdIsRejected() {

        DriverRepository driverRepo = mock(DriverRepository.class);
        OrderRepository orderRepo = mock(OrderRepository.class);

        DriverAssignmentService service =
                new DriverAssignmentService(driverRepo, orderRepo);

        assertThrows(IllegalArgumentException.class,
                () -> service.assignDriver(
                        0, new NearestDriverStrategy()));
    }

    @Test
    void testNullStrategyIsRejected() {

        DriverRepository driverRepo = mock(DriverRepository.class);
        OrderRepository orderRepo = mock(OrderRepository.class);

        DriverAssignmentService service =
                new DriverAssignmentService(driverRepo, orderRepo);

        assertThrows(NullPointerException.class,
                () -> service.assignDriver(10, null));
    }
    

@Test
void testSuccessfulAssignmentPublishesDriverAssignedEvent()
        throws SQLException {

    DriverRepository drivers = mock(DriverRepository.class);
    OrderRepository orders = mock(OrderRepository.class);
    OrderEventPublisher publisher =
            mock(OrderEventPublisher.class);

    Driver driver = new Driver(
            1, "Ahmad", DriverStatus.AVAILABLE, 2.5, 8);

    when(drivers.findAvailableDrivers())
            .thenReturn(List.of(driver));

    when(orders.assignDriver(10, 1))
            .thenReturn(true);

    when(orders.findCustomerIdByOrderId(10))
            .thenReturn(2);

    DriverAssignmentService service =
            new DriverAssignmentService(
                    drivers, orders, publisher);

    int driverId = service.assignDriver(
            10, new NearestDriverStrategy());

    assertEquals(1, driverId);

    verify(publisher, times(1)).publishEvent(
            10, 2, "DRIVER_ASSIGNED");
}

@Test
void testFailedAssignmentDoesNotPublishEvent()
        throws SQLException {

    DriverRepository drivers = mock(DriverRepository.class);
    OrderRepository orders = mock(OrderRepository.class);
    OrderEventPublisher publisher =
            mock(OrderEventPublisher.class);

    Driver driver = new Driver(
            1, "Ahmad", DriverStatus.AVAILABLE, 2.5, 8);

    when(drivers.findAvailableDrivers())
            .thenReturn(List.of(driver));

    when(orders.assignDriver(10, 1))
            .thenReturn(false);

    DriverAssignmentService service =
            new DriverAssignmentService(
                    drivers, orders, publisher);

    assertThrows(IllegalStateException.class,
            () -> service.assignDriver(
                    10, new NearestDriverStrategy()));

    verifyNoInteractions(publisher);
}

}